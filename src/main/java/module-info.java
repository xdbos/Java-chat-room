module com.example._labchat {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example._labchat to javafx.fxml;
    exports com.example._labchat;
}