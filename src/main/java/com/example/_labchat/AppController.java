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

    private Client client;

    @FXML
    private void initialize(){
        groupSelect.getItems().add("Global");
        groupSelect.setValue("Global");

        userList.getSelectionModel().selectedItemProperty().addListener((obs, oldUser, newUser) -> {
            if (newUser == null || client == null) return;
            if (newUser.equals(client.getUsername())) return;   // clicked yourself, ignore

            IO.println("Selected: " + newUser);
            // e.g. open a private chat with newUser
        });
    }

    @FXML
    private void updateGroupStatus(){
        String group = groupSelect.getValue();
        if (client == null || group.isBlank()) return;
        client.joinGroup(group);
        globalChatBox.clear();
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
        client.send(groupSelect.getValue()+";", text);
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

}
