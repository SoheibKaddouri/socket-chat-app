package com.dev.chatapp;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class Client extends JFrame implements ActionListener, Runnable {

    private JTextField messageField;
    private JTextArea chatArea;
    private JButton sendButton, exitButton;
    private JList<String> userList;
    private DefaultListModel<String> listModel;
    private String username;
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public Client() {
        super("Chat Client");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLayout(new BorderLayout());

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(chatArea);
        add(scrollPane, BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new BorderLayout());
        messageField = new JTextField();
        sendButton = new JButton("Send");
        sendButton.addActionListener(this);
        inputPanel.add(messageField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        add(inputPanel, BorderLayout.SOUTH);

        listModel = new DefaultListModel<>();
        userList = new JList<>(listModel);
        JScrollPane userScrollPane = new JScrollPane(userList);
        userScrollPane.setPreferredSize(new Dimension(150, getHeight()));
        add(userScrollPane, BorderLayout.WEST);

        exitButton = new JButton("Exit Chat");
        exitButton.addActionListener(this);
        JPanel exitPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        exitPanel.add(exitButton);
        add(exitPanel, BorderLayout.NORTH);

        setVisible(true);

        username = JOptionPane.showInputDialog(this, "Enter your username:");
        if (username == null || username.isEmpty()) {
            System.exit(0);
        }

        setTitle("Chat Client - " + username);

        try {
            socket = new Socket("localhost", 12345);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            out.println(username);

            new Thread(this).start();
        } catch (IOException e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == sendButton) {
            String message = messageField.getText();
            if (!message.isEmpty()) {
                String recipient = null;
                if (userList.getSelectedValue() != null && !userList.getSelectedValue().equals(username)) {
                    recipient = userList.getSelectedValue();
                    out.println("/pm " + recipient + " " + message);
                    chatArea.append("You (to " + recipient + "): " + message + "\n");
                } else {
                    out.println(message);
                    chatArea.append("You: " + message + "\n");
                }
                messageField.setText("");
            }
        } else if (e.getSource() == exitButton) {
            try {
                out.println("/exit");
                in.close();
                out.close();
                socket.close();
                System.exit(0);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    @Override
    public void run() {
        try {
            String message;
            while ((message = in.readLine()) != null) {
                if (message.startsWith("USERLIST:")) {
                    String[] users = message.substring("USERLIST:".length()).split(",");
                    listModel.removeAllElements();
                    for (String user : users) {
                        listModel.addElement(user);
                    }
                } else {
                    chatArea.append(message + "\n");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new Client();
    }
}