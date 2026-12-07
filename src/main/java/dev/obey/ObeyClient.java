package dev.obey;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

/** Obey: pick friends, and when they say sit / lay down / jump ... in chat, you do it. Open the panel with O. */
public class ObeyClient implements ClientModInitializer {
    public static KeyMapping OPEN;

    @Override
    public void onInitializeClient() {
        ObeyConfig.load();
        Theme.apply(ObeyConfig.theme);

        OPEN = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.obey.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O, KeyMapping.Category.MISC));

        // Normal chat: the sender is known for sure.
        ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signed, sender, params, time) -> {
            String text = signed != null ? signed.signedContent() : message.getString();
            if (sender != null) {
                Obeyer.onPlayerChat(sender.name(), text);
            } else {
                Obeyer.onGameLine(message.getString());
            }
            return true;
        });

        // Chat formatted by server plugins arrives as a system line.
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            if (!overlay) Obeyer.onGameLine(message.getString());
            return true;
        });

        // /sit, /lay and /stand work on any server, because the mod handles them itself.
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("sit").executes(ctx -> {
                Obeyer.pose(Action.SIT);
                return 1;
            }));
            dispatcher.register(ClientCommandManager.literal("lay").executes(ctx -> {
                Obeyer.pose(Action.LAY);
                return 1;
            }));
            dispatcher.register(ClientCommandManager.literal("stand").executes(ctx -> {
                Obeyer.pose(Action.STAND);
                return 1;
            }));
        });

        ClientTickEvents.START_CLIENT_TICK.register(Obeyer::tick);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (OPEN.consumeClick()) {
                mc.setScreen(new ObeyScreen(mc.screen));
            }
        });
    }
}
