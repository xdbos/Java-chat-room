package com.example._labchat;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class AppController {

    private static final int PORT_NUMBER = 12345;

    @FXML private TextField username;
    @FXML private TextField groupName;

    @FXML private TextField messageField;
    @FXML private TextArea globalChatBox;

    @FXML private ComboBox<String> groupSelect;

    @FXML private ListView<String> userList;

    @FXML private Button closeDmButton;

    private Client client;

    private String dmTarget = null;   // null = sending to a group

    @FXML
    private void initialize(){
        groupSelect.getItems().add("Global");
        groupSelect.setValue("Global");
        closeDmButton.setVisible(false);

        userList.getSelectionModel().selectedItemProperty().addListener((obs, oldUser, newUser) -> {
            if (newUser == null || client == null) return;
            if (newUser.equals(client.getUsername())) return;   // clicked yourself, ignore

            IO.println("Selected: " + newUser);
            globalChatBox.clear();
            client.openDM(newUser);
            closeDmButton.setVisible(true);
        });
    }

    @FXML
    private void updateGroupStatus(){
        String group = groupSelect.getValue();
        if (client == null || group.isBlank()) return;
        client.joinGroup(group);
        globalChatBox.clear();
        dmTarget = null;
    }

    @FXML
    private void connectToServer(){

        String name = username.getText().trim();
        if (name.isEmpty()) {
            updateGlobalChatBox("Username must not be empty");
            return;
        }
        if (client != null) return; // already connected

        client = new Client(this);
        client.setUsername(name);
        try {
            client.connect("localhost", PORT_NUMBER);
            updateGlobalChatBox("Connected as " + name);
        } catch (IOException e) {
            client = null;
            updateGlobalChatBox("Could not connect: " + e.getMessage());
        }
    }

    @FXML
    void updateGlobalChatBox(String text) {
        globalChatBox.appendText(text + "\n");
    }

    void updateGroupSelect(String text) {
        if (!groupSelect.getItems().contains(text)) {
            groupSelect.getItems().add(text);
        }
    }

    void userListOnlineUpdate(String text) {
        if (!userList.getItems().contains(text)) {
            userList.getItems().add(text);
        }
    }

    void userListOfflineUpdate(String text) {
        if (userList.getItems().contains(text)) {
            userList.getItems().remove(text);
        }
    }
    @FXML
    private void sendMessage() {
        String text = messageField.getText();
        if (client == null || text.isBlank()) return;
        if (dmTarget != null) {
            client.sendDM(dmTarget, text);                     // DM;bob;text
        } else {
            client.send(groupSelect.getValue()+";", text);
        }
        messageField.clear();
    }

    @FXML
    private void createGroup(){
        String groupTitle = groupName.getText().trim();

        if (client == null) return; // already connected

        if (!(groupTitle.isEmpty())) {
            client.createGroup(groupTitle);
        }
    }



    void openPrivateChat(String user) {
        dmTarget = user;
        updateGlobalChatBox("--- Private chat with " + user + " ---");

    }

    @FXML
    private void closeDm() {
        if (dmTarget == null) return;
        globalChatBox.clear();
        updateGlobalChatBox("--- Left private chat with " + dmTarget + " ---");
        groupSelect.setValue("Global");
        client.joinGroup("GLOBAL");

        dmTarget = null;
        userList.getSelectionModel().clearSelection();
        closeDmButton.setVisible(false);
    }




    void receiveGroupMessage(String group, String text) {
        if (dmTarget == null && group.equals(groupSelect.getValue())) {
            updateGlobalChatBox(text);
        }
    }

    void receiveDm(String partner, String text) {
        if (partner.equals(dmTarget)) {
            updateGlobalChatBox(text);
        } else {
            updateGlobalChatBox("[new DM from " + partner + "]");
        }
    }

}
