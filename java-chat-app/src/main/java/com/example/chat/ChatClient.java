package com.example.chat;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * ChatClient:
 * - Connects to ChatServer
 * - Sends a username (HELLO:<username>)
 * - Starts a background reader thread to print incoming messages
 * - Reads user input from console and sends messages to server
 */
public class ChatClient {

    private final String host;
    private final int port;
    private final String username;

    public ChatClient(String host, int port, String username) {
        this.host = host;
        this.port = port;
        this.username = username;
    }

    public static void main(String[] args) {
        // Usage:
        // java com.example.chat.ChatClient <host> <port> <username>
        String host = "127.0.0.1";
        int port = 5555;
        String username = "guest";

        if (args.length >= 1) host = args[0];
        if (args.length >= 2) port = Integer.parseInt(args[1]);
        if (args.length >= 3) username = args[2];

        new ChatClient(host, port, username).start();
    }

    public void start() {
        System.out.println("Connecting to " + host + ":" + port + " as " + username + " ...");

        try (Socket socket = new Socket(host, port);
             BufferedReader serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter serverOut = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             BufferedReader consoleIn = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))
        ) {
            // Send HELLO handshake
            serverOut.println(Protocol.HELLO_PREFIX + username);

            // Start receiver thread: reads server messages and prints them
            Thread receiver = new Thread(() -> receiveLoop(serverIn), "receiver-thread");
            receiver.setDaemon(true);
            receiver.start();

            // Simple text UI instructions
            System.out.println("--------------------------------------------------");
            System.out.println("Type messages and press Enter to send.");
            System.out.println("Commands: " + Protocol.CMD_USERS + " | " + Protocol.CMD_QUIT);
            System.out.println("--------------------------------------------------");

            // Main input loop
            String input;
            while ((input = consoleIn.readLine()) != null) {
                input = input.trim();
                if (input.isEmpty()) continue;

                serverOut.println(input);

                if (Protocol.CMD_QUIT.equalsIgnoreCase(input)) {
                    break;
                }
            }

        } catch (IOException e) {
            System.err.println("Client error: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("Client closed.");
    }

    private void receiveLoop(BufferedReader serverIn) {
        try {
            String line;
            while ((line = serverIn.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException ignored) {
            // Usually occurs when socket closes. No need to spam logs.
        }
    }
}
