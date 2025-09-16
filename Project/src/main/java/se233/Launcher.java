package se233;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import se233.view.MainView;

public class Launcher extends Application {
        @Override
        public void start(Stage primaryStage) {
            MainView root = new MainView();
            Scene scene = new Scene(root, 1000, 600);

            primaryStage.setTitle("Audio Converter");
            primaryStage.setScene(scene);
            primaryStage.show();
        }

        public static void main(String[] args) {
            launch(args);
        }
    }
