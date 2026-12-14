package com.example._labchat;

import Server.Group;
import javafx.application.Platform;

import java.io.*;
import java.net.Socket;
import java.nio.Buffer;
import java.security.KeyStore;
import java.util.Scanner;

public class Client {

    private final AppController controller;
    private String username;
    private Socket socket;
    private PrintWriter writer;
    private BufferedReader reader;


    public Client(AppController controller) {
        this.controller = controller;
    }


    public void connect(String host, int port) throws IOException {
        socket = new Socket(host, port);
        writer = new PrintWriter(socket.getOutputStream(), true);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        writer.println(username);   // login: first line is the username

        Thread listener = new Thread(this::listen);
        listener.setDaemon(true);   // don't keep the app alive after the window closes
        listener.start();
    }

    private void listen() {
        try {
            for (String line; (line = reader.readLine()) != null; ) {
                String[] parts = line.split(";", 2);          // split only on the FIRST ;
                String type = parts[0];
                String data = parts.length > 1 ? parts[1] : "";

                switch (type) {
                    case "MSG" -> {
                        String[] m = data.split(";", 2);          // "Global" | "bob: hi"
                        if (m.length == 2) {
                            Platform.runLater(() -> controller.receiveGroupMessage(m[0], m[1]));
                        }
                    }

                    case "GROUP" -> Platform.runLater(() -> controller.updateGroupSelect(data));

                    case "ONLINE" -> Platform.runLater(() -> controller.userListOnlineUpdate(data));

                    case "OFFLINE" -> Platform.runLater(() -> controller.userListOfflineUpdate(data));

                    case "DM_OPEN" -> Platform.runLater(() -> controller.openPrivateChat(data));

                    case "DM" -> {
                        String[] dm = data.split(";", 2);         // "bob" | "bob: hi"
                        if (dm.length == 2) {
                            Platform.runLater(() -> controller.receiveDm(dm[0], dm[1]));
                        }
                    }

                    default -> IO.println("Unknown from server: " + line);

                    //add errors later
                }

                //String msg = line;
                //Platform.runLater(() -> controller.updateGlobalChatBox(msg));
            }
        } catch (IOException e) {
            // socket closed
        }
        Platform.runLater(() -> controller.updateGlobalChatBox("Disconnected from server"));
    }

    public void send(String group, String message) {
        if (writer != null){
            writer.println("MSG;"+group+message);
        }
    }

    public void disconnect() {
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {}
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUsername(){
        return this.username;
    }

    public void createGroup(String groupName){
        writer.println("CREATE_GROUP;"+groupName);
    }

    public void joinGroup(String groupName){
            writer.println("JOIN_GROUP;"+groupName);
    }




    public void openDM(String target){
        writer.println("DM_CREATE;"+target);
    }

    public void sendDM(String target, String text){
        writer.println("DM;"+target+";"+text);
    }





}
