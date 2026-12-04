package sk.upjs.ics;

import javafx.application.Application;
import javafx.stage.Stage;
import sk.upjs.ics.dao.DaoFactory;
import sk.upjs.ics.ui.SceneManager;

public class CryptoEduApp extends Application {

    @Override
    public void start(Stage stage) {
        SceneManager.init(stage);
        stage.show();
        SceneManager.showLogin();
    }

    @Override
    public void stop() {
        DaoFactory.INSTANCE.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
