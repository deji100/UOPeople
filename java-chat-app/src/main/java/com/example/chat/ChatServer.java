package com.example.chat;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ChatServer:
 * - Listens for incoming client connections (ServerSocket)
 * - Assigns each client a unique userId
 * - Maintains a list of connected clients
 * - Broadcasts messages to all clients
 */
public class ChatServer {

    private final int port;
    private final AtomicInteger nextUserId = new AtomicInteger(1);

    /**
     * Map of userId -> ClientHandler
     * ConcurrentHashMap supports concurrent access (multiple client threads).
     */
    private final Map<Integer, ClientHandler> clients = new ConcurrentHashMap<>();

    public ChatServer(int port) {
        this.port = port;
    }

    public static void main(String[] args) {
        int port = 5555; // default
        if (args.length == 1) {
            port = Integer.parseInt(args[0]);
        }

        ChatServer server = new ChatServer(port);
        server.start();
    }

    public void start() {
        System.out.println("ChatServer starting on port " + port + " ...");

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("ChatServer is listening. Press CTRL+C to stop.");

            while (true) {
                Socket socket = serverSocket.accept(); // blocking wait
                int userId = nextUserId.getAndIncrement();

                ClientHandler handler = new ClientHandler(userId, socket, this);
                clients.put(userId, handler);

                // Each client handled on its own thread for concurrency.
                new Thread(handler, "client-" + userId).start();
            }

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Broadcast a message to all connected clients.
     */
    public void broadcast(String message) {
        for (ClientHandler client : clients.values()) {
            client.send(message);
        }
    }

    /**
     * Remove a client when they disconnect.
     */
    public void removeClient(int userId) {
        clients.remove(userId);
    }

    /**
     * Create a simple online users list string.
     */
    public String getOnlineUsersList() {
        StringBuilder sb = new StringBuilder();
        sb.append("Online users (").append(clients.size()).append("): ");

        boolean first = true;
        for (ClientHandler client : clients.values()) {
            if (!first) sb.append(", ");
            first = false;
            sb.append(client.getDisplayName()).append("#").append(client.getUserId());
        }
        return sb.toString();
    }
}
