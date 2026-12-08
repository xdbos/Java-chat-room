package com.example._labchat;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Scanner;

public class Launcher extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        //Scanner scanner = new Scanner(System.in);
        FXMLLoader fxmlLoader = new FXMLLoader(Launcher.class.getResource("chat-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Chat");
        stage.setScene(scene);
        stage.show();
        //new Client().start(PORT_NUMBER, scanner);
    }
    public static void main(String[] args) {
            Application.launch(Launcher.class, args);
        }
}
