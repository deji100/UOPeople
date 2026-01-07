package com.example.chat;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Handles one client connection.
 * - Reads lines from client
 * - Processes commands (/users, /quit)
 * - Broadcasts normal chat messages to everyone
 */
public class ClientHandler implements Runnable {

    private final int userId;
    private final Socket socket;
    private final ChatServer server;

    private BufferedReader in;
    private PrintWriter out;

    private volatile boolean running = true;
    private String username = "User"; // default until set by HELLO

    public ClientHandler(int userId, Socket socket, ChatServer server) {
        this.userId = userId;
        this.socket = socket;
        this.server = server;
    }

    public int getUserId() {
        return userId;
    }

    public String getDisplayName() {
        return username;
    }

    /**
     * Send a line of text to this client.
     */
    public void send(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    @Override
    public void run() {
        try {
            setupStreams();

            // 1) Expect a HELLO line for username (optional but recommended)
            // If client doesn't send it, we continue with default.
            socket.setSoTimeout(30_000); // 30s timeout for initial handshake
            String firstLine = in.readLine();
            socket.setSoTimeout(0); // remove timeout after handshake

            if (firstLine != null && firstLine.startsWith(Protocol.HELLO_PREFIX)) {
                String proposed = firstLine.substring(Protocol.HELLO_PREFIX.length()).trim();
                if (!proposed.isEmpty()) {
                    username = sanitizeUsername(proposed);
                }
            }

            // 2) Welcome message back to this client
            send(Protocol.WELCOME_PREFIX + userId + ":" + username);

            // 3) Notify everyone
            server.broadcast(Protocol.SYS_PREFIX + username + "#" + userId + " joined the chat.");
            System.out.println(username + "#" + userId + " connected from " + socket.getRemoteSocketAddress());

            // 4) Main loop: read messages and broadcast
            String line;
            while (running && (line = in.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                if (Protocol.CMD_QUIT.equalsIgnoreCase(line)) {
                    running = false;
                    send(Protocol.SYS_PREFIX + "You disconnected.");
                    break;
                }

                if (Protocol.CMD_USERS.equalsIgnoreCase(line)) {
                    send(Protocol.SYS_PREFIX + server.getOnlineUsersList());
                    continue;
                }

                // Normal chat message
                String msg = username + "#" + userId + ": " + line;
                server.broadcast(msg);
            }

        } catch (IOException e) {
            // Common: client closed terminal / network drop
            // Keep logs simple for grading.
            System.err.println("Client " + userId + " disconnected unexpectedly: " + e.getMessage());
        } finally {
            cleanupAndDisconnect();
        }
    }

    private void setupStreams() throws IOException {
        in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
    }

    private void cleanupAndDisconnect() {
        // Remove from server list first to prevent broadcasting to a dead client
        server.removeClient(userId);

        // Broadcast leave event
        server.broadcast(Protocol.SYS_PREFIX + username + "#" + userId + " left the chat.");
        System.out.println(username + "#" + userId + " disconnected.");

        // Close resources
        try { if (in != null) in.close(); } catch (IOException ignored) {}
        if (out != null) out.close();
        try { socket.close(); } catch (IOException ignored) {}
    }

    /**
     * Prevent weird terminal control characters or very long usernames.
     */
    private String sanitizeUsername(String raw) {
        String cleaned = raw.replaceAll("[\\r\\n\\t]", "").trim();
        if (cleaned.length() > 20) cleaned = cleaned.substring(0, 20);
        // allow simple characters (letters, digits, underscore, dash)
        cleaned = cleaned.replaceAll("[^a-zA-Z0-9_-]", "_");
        if (cleaned.isEmpty()) cleaned = "User";
        return cleaned;
    }
}
