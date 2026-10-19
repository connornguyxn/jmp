package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // Trỏ trực tiếp đến file MainView.fxml nằm trong thư mục resources
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/MainView.fxml"));

        Scene scene = new Scene(fxmlLoader.load(), 1050, 650);

        stage.setTitle("OOP Media Player");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}