package sk.upjs.ics.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import sk.upjs.ics.config.I18n;
import sk.upjs.ics.config.ThemeManager;
import sk.upjs.ics.entity.Algorithm;

import java.io.IOException;
import java.util.function.Consumer;

public final class SceneManager {

    private static Stage stage;
    private static String currentView;
    private static Consumer<Object> currentInitializer = controller -> {
    };

    private SceneManager() {
    }

    public static void init(Stage primaryStage) {
        stage = primaryStage;
        stage.setMinWidth(960);
        stage.setMinHeight(640);
        stage.setTitle(I18n.get("app.title"));
    }

    public static void showLogin() {
        show("login");
    }

    public static void showAlgorithms() {
        show("algorithms");
    }

    public static void showLesson(Algorithm algorithm) {
        show("lesson", controller -> initializeAlgorithmView(controller, algorithm));
    }

    public static void showChallenges(Algorithm algorithm) {
        show("challenges", controller -> initializeAlgorithmView(controller, algorithm));
    }

    public static void reload() {
        if (currentView != null) {
            show(currentView, currentInitializer);
        }
    }

    public static void applyTheme() {
        if (stage != null && stage.getScene() != null) {
            ThemeManager.apply(stage.getScene());
        }
    }

    private static void show(String viewName) {
        show(viewName, controller -> {
        });
    }

    private static void show(String viewName, Consumer<Object> initializeController) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    SceneManager.class.getResource("/fxml/" + viewName + ".fxml"),
                    I18n.bundle());
            Parent root = loader.load();
            double width = stage.getScene() == null ? 1100 : stage.getScene().getWidth();
            double height = stage.getScene() == null ? 720 : stage.getScene().getHeight();
            Scene scene = new Scene(root, width, height);
            ThemeManager.apply(scene);
            stage.setScene(scene);
            stage.setTitle(I18n.get("app.title"));
            currentView = viewName;
            currentInitializer = initializeController;
            initializeController.accept(loader.getController());
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load " + viewName + " view", e);
        }
    }

    private static void initializeAlgorithmView(Object controller, Algorithm algorithm) {
        if (!(controller instanceof AlgorithmInitializable initializable)) {
            throw new IllegalStateException("View controller must implement AlgorithmInitializable");
        }
        initializable.init(algorithm);
    }
}
