package jmp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import jmp.controller.PlayerController;

import java.util.Objects;

public class Main extends Application {

    private PlayerController controller;

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                Objects.requireNonNull(getClass().getResource("/jmp/view/player.fxml"))
        );

        Scene scene = new Scene(loader.load(), 1000, 620);
        controller = loader.getController();

        stage.setTitle("JMP - Java Music Player");
        stage.setMinWidth(820);
        stage.setMinHeight(520);
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        if (controller != null) {
            controller.shutdown();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}