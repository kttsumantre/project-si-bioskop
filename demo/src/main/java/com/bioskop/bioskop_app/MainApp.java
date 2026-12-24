package com.bioskop.bioskop_app;

import com.bioskop.bioskop_app.util.Navigator;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        Navigator.start(stage);
    }
    public static void main(String[] args) {
        launch(args);
    }
}
