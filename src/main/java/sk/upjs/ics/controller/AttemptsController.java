package sk.upjs.ics.controller;

import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import sk.upjs.ics.config.I18n;
import sk.upjs.ics.dao.AttemptDao;
import sk.upjs.ics.dao.DaoFactory;
import sk.upjs.ics.entity.Algorithm;
import sk.upjs.ics.entity.Attempt;
import sk.upjs.ics.entity.Challenge;
import sk.upjs.ics.entity.User;
import sk.upjs.ics.service.CatalogService;
import sk.upjs.ics.session.Session;
import sk.upjs.ics.ui.NavItem;
import sk.upjs.ics.ui.SceneManager;
import sk.upjs.ics.ui.UiUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Window 6: my attempts (history with a status filter) + unsolved challenges the user can return to. */
public class AttemptsController {

    public record AttemptRow(Attempt attempt, Challenge challenge, Algorithm algorithm) {
        boolean solved() {
            return Boolean.TRUE.equals(attempt.isSuccessful());          // false / null = unfinished
        }
    }

    public record UnsolvedRow(Challenge challenge, Algorithm algorithm) {
    }

    @FXML private NavbarController navbarController;
    @FXML private ComboBox<String> statusFilterCombo;                  // ALL, SOLVED, UNFINISHED
    @FXML private Label summaryLabel;
    @FXML private TableView<AttemptRow> attemptsTable;
    @FXML private TableColumn<AttemptRow, String> historyDateColumn;
    @FXML private TableColumn<AttemptRow, String> historyAlgorithmColumn;
    @FXML private TableColumn<AttemptRow, String> historyChallengeColumn;
    @FXML private TableColumn<AttemptRow, String> historyDifficultyColumn;
    @FXML private TableColumn<AttemptRow, String> historyTimeColumn;
    @FXML private TableColumn<AttemptRow, String> historyStatusColumn;
    @FXML private Button continueButton;
    @FXML private TableView<UnsolvedRow> unsolvedTable;
    @FXML private TableColumn<UnsolvedRow, String> unsolvedAlgorithmColumn;
    @FXML private TableColumn<UnsolvedRow, String> unsolvedChallengeColumn;
    @FXML private TableColumn<UnsolvedRow, String> unsolvedDifficultyColumn;
    @FXML private TableColumn<UnsolvedRow, String> unsolvedRewardColumn;
    @FXML private Button solveButton;

    private FilteredList<AttemptRow> filtered;

    @FXML
    private void initialize() {
        navbarController.setActive(NavItem.ATTEMPTS);
        User user = Session.refresh();                                      // never show a stale snapshot
        AttemptDao attemptDao = DaoFactory.INSTANCE.getAttemptDao();
        CatalogService catalog = CatalogService.create();
        Map<Long, Challenge> challenges = catalog.challengesById();
        Map<Long, Algorithm> algorithms = catalog.algorithmsById();
        Set<Long> solvedIds = attemptDao.findSolvedChallengeIds(user.id());

        // ---- history
        List<AttemptRow> rows = new ArrayList<>();
        for (Attempt attempt : user.attempts()) {                           // newest first
            Challenge challenge = challenges.get(attempt.challengeId());
            if (challenge != null) {
                rows.add(new AttemptRow(attempt, challenge, algorithms.get(challenge.algorithmId())));
            }
        }
        filtered = new FilteredList<>(FXCollections.observableArrayList(rows));
        attemptsTable.setItems(filtered);

        historyDateColumn.setCellValueFactory(c -> new SimpleStringProperty(UiUtils.formatDate(c.getValue().attempt().attemptDate())));
        historyAlgorithmColumn.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().algorithm() == null ? "" : c.getValue().algorithm().name()));
        historyChallengeColumn.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().challenge().id()));
        historyDifficultyColumn.setCellValueFactory(c -> new SimpleStringProperty(UiUtils.stars(c.getValue().challenge().difficultyLevel())));
        historyTimeColumn.setCellValueFactory(c -> new SimpleStringProperty(UiUtils.formatTime(c.getValue().attempt().timeTakenSeconds())));
        historyStatusColumn.setCellValueFactory(c -> new SimpleStringProperty(
                I18n.get(c.getValue().solved() ? "attempts.status.solved" : "attempts.status.unfinished")));
        historyStatusColumn.setCellFactory(column -> new TableCell<>() {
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

        statusFilterCombo.getItems().addAll("ALL", "SOLVED", "UNFINISHED");
        statusFilterCombo.setConverter(new StringConverter<>() {
            @Override public String toString(String key) {
                return key == null ? "" : I18n.get("attempts.filter." + key.toLowerCase());
            }
            @Override public String fromString(String s) { return "ALL"; }
        });
        statusFilterCombo.valueProperty().addListener((o, a, b) -> applyFilter());
        statusFilterCombo.setValue("ALL");

        long solvedAttempts = rows.stream().filter(AttemptRow::solved).count();
        summaryLabel.setText(I18n.get("attempts.summary", rows.size(), solvedAttempts));

        // "continue" only makes sense for a challenge that is still unsolved
        continueButton.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            AttemptRow selected = attemptsTable.getSelectionModel().getSelectedItem();
            return selected == null || solvedIds.contains(selected.challenge().id());
        }, attemptsTable.getSelectionModel().selectedItemProperty()));

        // ---- unsolved challenges (tried, never solved)
        List<UnsolvedRow> unsolved = new ArrayList<>();
        for (Long id : attemptDao.findUnsolvedChallengeIds(user.id())) {
            Challenge challenge = challenges.get(id);
            if (challenge != null) {
                unsolved.add(new UnsolvedRow(challenge, algorithms.get(challenge.algorithmId())));
            }
        }
        unsolved.sort((x, y) -> Long.compare(x.challenge().id(), y.challenge().id()));
        unsolvedTable.setItems(FXCollections.observableArrayList(unsolved));
        unsolvedAlgorithmColumn.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().algorithm() == null ? "" : c.getValue().algorithm().name()));
        unsolvedChallengeColumn.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().challenge().id()));
        unsolvedDifficultyColumn.setCellValueFactory(c -> new SimpleStringProperty(UiUtils.stars(c.getValue().challenge().difficultyLevel())));
        unsolvedRewardColumn.setCellValueFactory(c -> new SimpleStringProperty(
                I18n.get("challenges.points", c.getValue().challenge().rewardPoints())));
        solveButton.disableProperty().bind(unsolvedTable.getSelectionModel().selectedItemProperty().isNull());
    }

    private void applyFilter() {
        String filter = statusFilterCombo.getValue();
        filtered.setPredicate(row -> switch (filter == null ? "ALL" : filter) {
            case "SOLVED" -> row.solved();
            case "UNFINISHED" -> !row.solved();
            default -> true;
        });
    }

    /** Opens the selected attempt's challenge again - as a NEW attempt. */
    @FXML
    private void onContinue() {
        AttemptRow selected = attemptsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            SceneManager.showChallenge(selected.challenge());
        }
    }

    @FXML
    private void onSolve() {
        UnsolvedRow selected = unsolvedTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            SceneManager.showChallenge(selected.challenge());
        }
    }
}
