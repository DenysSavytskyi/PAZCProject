package sk.upjs.ics.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import sk.upjs.ics.config.I18n;
import sk.upjs.ics.dao.DaoFactory;
import sk.upjs.ics.entity.Algorithm;
import sk.upjs.ics.entity.Challenge;
import sk.upjs.ics.session.Session;
import sk.upjs.ics.ui.NavItem;
import sk.upjs.ics.ui.SceneManager;
import sk.upjs.ics.ui.UiUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Window 4: challenges of one algorithm. */
public class ChallengesController {

    /** One table row. */
    public record ChallengeRow(int number, Challenge challenge, boolean solved) {
    }

    @FXML private NavbarController navbarController;
    @FXML private Button backButton;
    @FXML private Label algorithmNameLabel;
    @FXML private Label algorithmTypeBadge;
    @FXML private Button lessonButton;
    @FXML private TableView<ChallengeRow> challengesTable;
    @FXML private TableColumn<ChallengeRow, String> numberColumn;
    @FXML private TableColumn<ChallengeRow, String> difficultyColumn;
    @FXML private TableColumn<ChallengeRow, String> rewardColumn;
    @FXML private TableColumn<ChallengeRow, String> statusColumn;
    @FXML private Button startButton;

    private Algorithm algorithm;

    @FXML
    private void initialize() {
        navbarController.setActive(NavItem.ALGORITHMS);
        numberColumn.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().number()));
        difficultyColumn.setCellValueFactory(c -> new SimpleStringProperty(UiUtils.stars(c.getValue().challenge().difficultyLevel())));
        rewardColumn.setCellValueFactory(c -> new SimpleStringProperty(I18n.get("challenges.points", c.getValue().challenge().rewardPoints())));
        statusColumn.setCellValueFactory(c -> new SimpleStringProperty(
                I18n.get(c.getValue().solved() ? "challenges.status.solved" : "challenges.status.unsolved")));
        statusColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String text, boolean empty) {
                super.updateItem(text, empty);
                getStyleClass().remove("success-label");
                setText(empty ? null : text);
                if (!empty && getTableRow() != null && getTableRow().getItem() != null && getTableRow().getItem().solved()) {
                    getStyleClass().add("success-label");
                }
            }
        });

        startButton.disableProperty().bind(challengesTable.getSelectionModel().selectedItemProperty().isNull());
        challengesTable.setRowFactory(table -> {
            TableRow<ChallengeRow> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    start(row.getItem());
                }
            });
            return row;
        });
    }

    public void init(Algorithm algorithm) {
        this.algorithm = algorithm;
        algorithmNameLabel.setText(algorithm.name());
        algorithmTypeBadge.setText(I18n.get("type." + algorithm.type().name()));
        algorithmTypeBadge.getStyleClass().add("badge-" + algorithm.type().name());

        UiUtils.setShown(lessonButton, !DaoFactory.INSTANCE.getLessonDao().findByAlgorithmId(algorithm.id()).isEmpty());

        Set<Long> solved = DaoFactory.INSTANCE.getAttemptDao().findSolvedChallengeIds(Session.current().id());
        List<ChallengeRow> rows = new ArrayList<>();
        int number = 1;
        for (Challenge challenge : DaoFactory.INSTANCE.getChallengeDao().findByAlgorithmId(algorithm.id())) {
            rows.add(new ChallengeRow(number++, challenge, solved.contains(challenge.id())));
        }
        challengesTable.setItems(FXCollections.observableArrayList(rows));
    }

    @FXML
    private void onStart() {
        ChallengeRow selected = challengesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            start(selected);
        }
    }

    private void start(ChallengeRow row) {
        SceneManager.showChallenge(row.challenge());
    }

    @FXML private void onBack() { SceneManager.showAlgorithms(); }
    @FXML private void onOpenLesson() { SceneManager.showLesson(algorithm); }
}
