package com.dev.chatapp;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Server {

    private ServerSocket serverSocket;
    private Map<String, PrintWriter> clients = new HashMap<>();
    private Set<String> usernames = new HashSet<>();

    public Server(int port) {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("Server started on port " + port);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                new ClientHandler(clientSocket).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void broadcast(String message, String sender) {
        for (PrintWriter client : clients.values()) {
            client.println(sender + ": " + message);
        }
    }

    private void sendPrivateMessage(String message, String sender, String recipient) {
        if (clients.containsKey(recipient)) {
            clients.get(recipient).println(sender + " (private): " + message);
        } else {
            clients.get(sender).println("User " + recipient + " not found.");
        }
    }

    private void updateUserList() {
        StringBuilder userList = new StringBuilder("USERLIST:");
        for (String username : usernames) {
            userList.append(username).append(",");
        }
        if (userList.length() > 9) {
            userList.deleteCharAt(userList.length() - 1);
        }
        for (PrintWriter client : clients.values()) {
            client.println(userList.toString());
        }
    }

    private class ClientHandler extends Thread {

        private Socket clientSocket;
        private BufferedReader in;
        private PrintWriter out;
        private String username;

        public ClientHandler(Socket socket) {
            this.clientSocket = socket;
        }

        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                out = new PrintWriter(clientSocket.getOutputStream(), true);
                username = in.readLine();

                if (username == null || username.trim().isEmpty() || usernames.contains(username)) {
                    out.println("Error: Username is invalid or already taken.");
                    clientSocket.close();
                    return;
                }

                usernames.add(username);
                clients.put(username, out);
                updateUserList();
                broadcast(username + " has joined the chat.", "Server");

                String message;
                while ((message = in.readLine()) != null) {
                    if (message.equals("EXIT") || message.equals("/exit")) {
                        break;
                    } else if (message.startsWith("/pm ")) {
                        String[] parts = message.substring(4).split(" ", 2);
                        if (parts.length == 2) {
                            String recipient = parts[0];
                            String privateMessage = parts[1];
                            sendPrivateMessage(privateMessage, username, recipient);
                        }
                    } else {
                        broadcast(message, username);
                    }
                }

                usernames.remove(username);
                clients.remove(username);
                updateUserList();
                broadcast(username + " has left the chat.", "Server");
                clientSocket.close();

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        new Server(12345);
    }
}