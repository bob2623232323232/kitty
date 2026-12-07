package dev.obey;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads chat, decides if a picked friend gave an order, and carries it out. */
public final class Obeyer {
    /** Shown in the footer of the screen. */
    public static String last = "Nothing yet";

    private static long lastRun;
    /** Read by the mixins: true while the built-in sit / lay pose is active. */
    public static volatile boolean sitHold, layHold;
    /** Render states of your own player that should be drawn sitting (weak, so they are dropped after the frame). */
    public static final java.util.Set<Object> SELF =
            java.util.Collections.synchronizedSet(java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>()));
    private static boolean wasSneak;
    private static int standTap;

    private Obeyer() {}

    // ---- chat in ----

    /** A normal player chat message (the sender is known for sure). */
    public static void onPlayerChat(String sender, String text) {
        if (sender == null || text == null) return;
        handle(sender, text);
    }

    /** A system line. Plugins format chat this way ("[VIP] Alex: sit"), so look for a picked friend's name. */
    public static void onGameLine(String line) {
        if (!ObeyConfig.enabled || !ObeyConfig.pluginChat || line == null) return;
        for (String friend : new ArrayList<>(ObeyConfig.friends)) {
            String msg = messageFrom(line, friend);
            if (msg != null) {
                handle(friend, msg);
                return;
            }
        }
    }

    /**
     * Returns what {@code name} said if the line looks like "name: text", "[Rank] name > text", "<name> text",
     * "name whispers: text" or "[name -> me] text". Anything between the start and the name must be a tag or
     * a symbol, so somebody else typing "Alex: sit" in their own message is not mistaken for Alex.
     */
    static String messageFrom(String line, String name) {
        String n = Pattern.quote(name);
        Pattern chat = Pattern.compile("^(?:(?:\\[[^\\]]{1,24}\\]|\\([^)]{1,24}\\)|[^\\w\\s]{1,3})\\s*)*" + n
                + "(?![A-Za-z0-9_])\\s*(?:>|:|\u00bb|\u203a|->|\\||whispers(?: to you)?\\s*:?)\\s*(.+)$", Pattern.CASE_INSENSITIVE);
        Matcher m = chat.matcher(line);
        if (m.find()) return m.group(1);
        Pattern dm = Pattern.compile("^\\[\\s*" + n + "\\s*(?:->|\u2192|>)\\s*(?:me|you)\\s*\\]\\s*:?\\s*(.+)$", Pattern.CASE_INSENSITIVE);
        m = dm.matcher(line);
        return m.find() ? m.group(1) : null;
    }

    private static void handle(String sender, String text) {
        Minecraft mc = Minecraft.getInstance();
        if (!ObeyConfig.enabled || mc.player == null || !ObeyConfig.isFriend(sender)) return;
        if (sender.equalsIgnoreCase(mc.player.getName().getString())) return;

        String t = text.trim();
        String prefix = ObeyConfig.prefix == null ? "" : ObeyConfig.prefix.trim();
        if (!prefix.isEmpty()) {
            if (!t.toLowerCase(Locale.ROOT).startsWith(prefix.toLowerCase(Locale.ROOT))) return;
            t = t.substring(prefix.length());
        }
        Rule rule = find(t);
        if (rule == null) return;

        long now = System.currentTimeMillis();
        if (now - lastRun < ObeyConfig.cooldownMs) return;
        lastRun = now;

        final Rule r = rule;
        mc.execute(() -> {
            run(r, sender);
            last = sender + " said \"" + r.phrase + "\" -> " + describe(r);
            if (ObeyConfig.notice && mc.player != null) {
                mc.player.displayClientMessage(Component.literal("Obey: " + sender + " said " + r.phrase + " (" + describe(r) + ")"), true);
            }
        });
    }

    private static String norm(String s) {
        return " " + s.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", " ").trim() + " ";
    }

    /** Longest matching phrase wins, so "stand up" beats "up". */
    private static Rule find(String text) {
        String n = norm(text);
        List<Rule> sorted = new ArrayList<>(ObeyConfig.rules);
        sorted.sort(Comparator.comparingInt((Rule r) -> -r.phrase.length()));
        for (Rule r : sorted) {
            if (!r.on || r.phrase.isBlank()) continue;
            if (n.contains(norm(r.phrase))) return r;
        }
        return null;
    }

    public static String describe(Rule r) {
        return switch (r.action) {
            case COMMAND -> "/" + stripSlash(r.arg);
            case SAY -> "say " + r.arg;
            default -> r.action.label.toLowerCase(Locale.ROOT);
        };
    }

    private static String stripSlash(String s) {
        s = s == null ? "" : s.trim();
        while (s.startsWith("/")) s = s.substring(1);
        return s;
    }

    // ---- doing it ----

    private static boolean send(LocalPlayer p, String cmd) {
        String c = stripSlash(cmd);
        if (c.isEmpty()) return false;
        p.connection.sendCommand(c);
        return true;
    }

    /** Used by the /sit, /lay and /stand commands the mod adds itself: always the built-in pose, never a server command. */
    public static void pose(Action a) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null) return;
        stopPose(p);
        switch (a) {
            case SIT -> sitHold = true;
            case LAY -> layHold = true;
            default -> standTap = 3;
        }
    }

    /** Runs a rule right now. The Test button uses this too. */
    public static void run(Rule r, String who) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null) return;
        switch (r.action) {
            case SIT -> {
                stopPose(p);
                if (!send(p, ObeyConfig.sitCmd)) sitHold = true;
            }
            case LAY -> {
                stopPose(p);
                if (!send(p, ObeyConfig.layCmd)) layHold = true;
            }
            case STAND -> {
                stopPose(p);
                if (!send(p, ObeyConfig.standCmd)) standTap = 3; // a quick tap of sneak gets you up from plugin sits
            }
            case COMMAND -> send(p, r.arg);
            case SAY -> {
                String s = r.arg == null ? "" : r.arg.trim();
                if (s.startsWith("/")) p.connection.sendCommand(stripSlash(s));
                else if (!s.isEmpty()) p.connection.sendChat(s);
            }
        }
    }

    private static void stopPose(LocalPlayer p) {
        sitHold = false;
        layHold = false;
    }

    /** Called at the start of every client tick: holds crouch for the built-in sit / lay poses. */
    public static void tick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null) {
            sitHold = layHold = wasSneak = false;
            standTap = 0;
            return;
        }
        boolean sneak = false;
        if (sitHold || layHold) {
            // the pose ends when you press a movement key yourself
            if (mc.options.keyUp.isDown() || mc.options.keyDown.isDown() || mc.options.keyLeft.isDown()
                    || mc.options.keyRight.isDown() || mc.options.keyJump.isDown()) {
                stopPose(p);
            } else {
                sneak = true;
            }
        }
        if (standTap > 0) {
            sneak = true;
            standTap--;
        }
        if (sneak || wasSneak) {
            mc.options.keyShift.setDown(sneak);
            wasSneak = sneak;
        }
    }
}
