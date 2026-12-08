package Server;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ServerLauncher {

    private static final int PORT_NUMBER = 12345;

    public static void main(String[] args) {
            new MyServer().start(PORT_NUMBER);
        }
}
