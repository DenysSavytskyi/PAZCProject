package sk.upjs.ics.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import sk.upjs.ics.config.I18n;
import sk.upjs.ics.dao.DaoFactory;
import sk.upjs.ics.entity.Algorithm;
import sk.upjs.ics.entity.Lesson;
import sk.upjs.ics.ui.NavItem;
import sk.upjs.ics.ui.SceneManager;
import sk.upjs.ics.ui.UiUtils;

import java.util.List;

/** Window 3: reading a lesson. After reading, the user goes back to the menu or on to the challenges. */
public class LessonController {

    @FXML private NavbarController navbarController;
    @FXML private VBox lessonListBox;
    @FXML private ListView<Lesson> lessonList;
    @FXML private Label algorithmNameLabel;
    @FXML private Label algorithmTypeBadge;
    @FXML private Label lessonTitleLabel;
    @FXML private Label contentLabel;
    @FXML private Button backButton;
    @FXML private Button challengesButton;

    private Algorithm algorithm;

    @FXML
    private void initialize() {
        navbarController.setActive(NavItem.ALGORITHMS);
        lessonList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Lesson lesson, boolean empty) {
                super.updateItem(lesson, empty);
                setText(empty || lesson == null ? null : lesson.title());
            }
        });
        lessonList.getSelectionModel().selectedItemProperty().addListener((o, old, lesson) -> showLesson(lesson));
    }

    public void init(Algorithm algorithm) {
        this.algorithm = algorithm;
        algorithmNameLabel.setText(algorithm.name());
        algorithmTypeBadge.setText(I18n.get("type." + algorithm.type().name()));
        algorithmTypeBadge.getStyleClass().add("badge-" + algorithm.type().name());

        List<Lesson> lessons = DaoFactory.INSTANCE.getLessonDao().findByAlgorithmId(algorithm.id());
        lessonList.setItems(FXCollections.observableArrayList(lessons));
        UiUtils.setShown(lessonListBox, lessons.size() > 1);     // a single lesson needs no list
        if (!lessons.isEmpty()) {
            lessonList.getSelectionModel().selectFirst();
        }
    }

    private void showLesson(Lesson lesson) {
        lessonTitleLabel.setText(lesson == null ? "" : lesson.title());
        contentLabel.setText(lesson == null || lesson.contentText() == null ? "" : lesson.contentText());
    }

    @FXML private void onBack() { SceneManager.showAlgorithms(); }
    @FXML private void onGoToChallenges() { SceneManager.showChallenges(algorithm); }
}
