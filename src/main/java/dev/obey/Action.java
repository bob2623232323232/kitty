package dev.obey;

/** What your player does when a rule fires. */
public enum Action {
    SIT("Sit", false),
    LAY("Lay down", false),
    STAND("Stand up", false),
    COMMAND("Command", true),   // runs any chat command, e.g. "sit" -> /sit
    SAY("Say", true);           // sends a chat message

    public final String label;
    public final boolean needsArg;

    Action(String label, boolean needsArg) {
        this.label = label;
        this.needsArg = needsArg;
    }

    public Action next() {
        Action[] v = values();
        return v[(ordinal() + 1) % v.length];
    }
}
