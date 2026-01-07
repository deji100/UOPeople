package com.example.chat;

/**
 * Small protocol helper constants so we don't hardcode strings everywhere.
 * This keeps the code readable and easier to maintain.
 */
public final class Protocol {
    private Protocol() {}

    // Client sends this first (a single line): "HELLO:<username>"
    public static final String HELLO_PREFIX = "HELLO:";

    // Server replies with: "WELCOME:<userId>:<username>"
    public static final String WELCOME_PREFIX = "WELCOME:";

    // Client can send "/users" to request online list.
    public static final String CMD_USERS = "/users";

    // Client can send "/quit" to disconnect gracefully.
    public static final String CMD_QUIT = "/quit";

    // Server emits system messages using this prefix (optional, just for UI clarity)
    public static final String SYS_PREFIX = "[SERVER] ";
}
