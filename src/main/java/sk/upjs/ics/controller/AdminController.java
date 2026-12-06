package sk.upjs.ics.controller;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import sk.upjs.ics.achievement.AchievementCriterionFactory;
import sk.upjs.ics.config.I18n;
import sk.upjs.ics.dao.DaoFactory;
import sk.upjs.ics.entity.*;
import sk.upjs.ics.service.AdminService;
import sk.upjs.ics.session.Session;
import sk.upjs.ics.ui.Dialogs;
import sk.upjs.ics.ui.NavItem;
import sk.upjs.ics.ui.SceneManager;
import sk.upjs.ics.ui.UiUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Window 8: administration of algorithms, lessons, challenges (+ hints) and achievements.
 * Reading goes through the DAOs, every WRITE goes through AdminService (admin check + validation).
 * Schema of every tab: select a row -> the form is filled; New clears; Save creates or updates; Delete asks first.
 */
public class AdminController {

    private static final int MAX_NAME = 30;

    private final AdminService admin = AdminService.create();
    private Map<Long, Algorithm> algorithmsById = new HashMap<>();

    @FXML private NavbarController navbarController;

    // ---- algorithms
    @FXML private TableView<Algorithm> algorithmTable;
    @FXML private TableColumn<Algorithm, String> algIdColumn;
    @FXML private TableColumn<Algorithm, String> algNameColumn;
    @FXML private TableColumn<Algorithm, String> algTypeColumn;
    @FXML private TextField algNameField;
    @FXML private ComboBox<AlgorithmType> algTypeCombo;
    @FXML private Label algStatusLabel;

    // ---- lessons
    @FXML private TableView<Lesson> lessonTable;
    @FXML private TableColumn<Lesson, String> lessonIdColumn;
    @FXML private TableColumn<Lesson, String> lessonAlgorithmColumn;
    @FXML private TableColumn<Lesson, String> lessonTitleColumn;
    @FXML private ComboBox<Algorithm> lessonAlgorithmCombo;
    @FXML private TextField lessonTitleField;
    @FXML private TextArea lessonContentArea;
    @FXML private Label lessonStatusLabel;

    // ---- challenges + hints
    @FXML private TableView<Challenge> challengeTable;
    @FXML private TableColumn<Challenge, String> chIdColumn;
    @FXML private TableColumn<Challenge, String> chAlgorithmColumn;
    @FXML private TableColumn<Challenge, String> chDifficultyColumn;
    @FXML private TableColumn<Challenge, String> chRewardColumn;
    @FXML private ComboBox<Algorithm> chAlgorithmCombo;
    @FXML private TextArea chCipherArea;
    @FXML private TextArea chPlainArea;
    @FXML private Spinner<Integer> chDifficultySpinner;
    @FXML private Spinner<Integer> chRewardSpinner;
    @FXML private Label challengeStatusLabel;
    @FXML private ListView<Hint> hintList;
    @FXML private TextField hintTextField;
    @FXML private Spinner<Integer> hintCostSpinner;

    // ---- achievements
    @FXML private TableView<Achievement> achievementTable;
    @FXML private TableColumn<Achievement, String> achIdColumn;
    @FXML private TableColumn<Achievement, String> achNameColumn;
    @FXML private TableColumn<Achievement, String> achCriteriaColumn;
    @FXML private TextField achNameField;
    @FXML private TextArea achDescriptionArea;
    @FXML private ComboBox<String> achTemplateCombo;
    @FXML private TextArea achCriteriaArea;
    @FXML private Label achStatusLabel;

    @FXML
    private void initialize() {
        if (!Session.isAdmin()) {                               // defence in depth: the button is hidden anyway
            Platform.runLater(SceneManager::showAlgorithms);
            return;
        }
        navbarController.setActive(NavItem.ADMIN);
        setupAlgorithmTab();
        setupLessonTab();
        setupChallengeTab();
        setupAchievementTab();
        reloadAll();
    }

    // =====================================================================================================
    //  common helpers
    // =====================================================================================================

    /** Runs a write operation and reports success or the translated error under the form. */
    private void execute(Label status, String successKey, Runnable action) {
        try {
            action.run();
            UiUtils.showMessage(status, I18n.get(successKey), false);
        } catch (RuntimeException e) {
            UiUtils.showMessage(status, Dialogs.messageOf(e), true);
        }
    }

    private static String text(javafx.scene.control.TextInputControl control) {
        String value = control.getText();
        return value == null ? "" : value.strip();
    }

    private static int readInt(Spinner<Integer> spinner) {
        try {
            return Integer.parseInt(spinner.getEditor().getText().strip());     // the typed value, even if not committed
        } catch (RuntimeException e) {
            Integer value = spinner.getValue();
            return value == null ? 0 : value;
        }
    }

    private static void setInt(Spinner<Integer> spinner, int value) {
        spinner.getValueFactory().setValue(value);
    }

    private static <T> void select(TableView<T> table, Long id, Function<T, Long> idOf) {
        for (T item : table.getItems()) {
            if (idOf.apply(item).equals(id)) {
                table.getSelectionModel().select(item);
                return;
            }
        }
    }

    private static StringConverter<Algorithm> algorithmConverter() {
        return new StringConverter<>() {
            @Override public String toString(Algorithm a) { return a == null ? "" : a.name(); }
            @Override public Algorithm fromString(String s) { return null; }
        };
    }

    private String algorithmName(Long algorithmId) {
        Algorithm a = algorithmsById.get(algorithmId);
        return a == null ? "" : a.name();
    }

    private void reloadAll() {
        reloadAlgorithms();
        reloadLessons();
        reloadChallenges();
        reloadAchievements();
    }

    // =====================================================================================================
    //  algorithms
    // =====================================================================================================

    private void setupAlgorithmTab() {
        algIdColumn.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().id())));
        algNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name()));
        algTypeColumn.setCellValueFactory(c -> new SimpleStringProperty(I18n.get("type." + c.getValue().type().name())));
        algTypeCombo.getItems().setAll(AlgorithmType.values());
        algTypeCombo.setConverter(new StringConverter<>() {
            @Override public String toString(AlgorithmType t) { return t == null ? "" : I18n.get("type." + t.name()); }
            @Override public AlgorithmType fromString(String s) { return null; }
        });
        algorithmTable.getSelectionModel().selectedItemProperty().addListener((o, old, a) -> {
            if (a != null) {
                algNameField.setText(a.name());
                algTypeCombo.setValue(a.type());
                UiUtils.hideMessage(algStatusLabel);
            }
        });
    }

    private void reloadAlgorithms() {
        List<Algorithm> algorithms = DaoFactory.INSTANCE.getAlgorithmDao().findAll();
        algorithmsById = new HashMap<>();
        algorithms.forEach(a -> algorithmsById.put(a.id(), a));
        algorithmTable.setItems(FXCollections.observableArrayList(algorithms));

        Algorithm lessonChoice = lessonAlgorithmCombo.getValue();
        Algorithm challengeChoice = chAlgorithmCombo.getValue();
        lessonAlgorithmCombo.setItems(FXCollections.observableArrayList(algorithms));
        chAlgorithmCombo.setItems(FXCollections.observableArrayList(algorithms));
        lessonAlgorithmCombo.setValue(lessonChoice == null ? null : algorithmsById.get(lessonChoice.id()));
        chAlgorithmCombo.setValue(challengeChoice == null ? null : algorithmsById.get(challengeChoice.id()));
    }

    @FXML
    private void onAlgorithmNew() {
        algorithmTable.getSelectionModel().clearSelection();
        algNameField.clear();
        algTypeCombo.setValue(null);
        UiUtils.hideMessage(algStatusLabel);
    }

    @FXML
    private void onAlgorithmSave() {
        String name = text(algNameField);
        AlgorithmType type = algTypeCombo.getValue();
        if (name.isEmpty() || type == null) {
            UiUtils.showMessage(algStatusLabel, I18n.get("admin.error.required"), true);
            return;
        }
        if (name.length() > MAX_NAME) {
            UiUtils.showMessage(algStatusLabel, I18n.get("admin.error.tooLong"), true);
            return;
        }
        Algorithm selected = algorithmTable.getSelectionModel().getSelectedItem();
        execute(algStatusLabel, "admin.saved", () -> {
            Algorithm saved = selected == null
                    ? admin.createAlgorithm(new Algorithm(null, name, type))
                    : admin.updateAlgorithm(new Algorithm(selected.id(), name, type));
            reloadAll();
            select(algorithmTable, saved.id(), Algorithm::id);
        });
    }

    @FXML
    private void onAlgorithmDelete() {
        Algorithm selected = algorithmTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiUtils.showMessage(algStatusLabel, I18n.get("admin.error.select"), true);
            return;
        }
        if (!Dialogs.confirm(I18n.get("admin.confirmDelete"))) {
            return;
        }
        execute(algStatusLabel, "admin.deleted", () -> {
            admin.deleteAlgorithm(selected);
            reloadAll();
            onAlgorithmNew();
        });
    }

    // =====================================================================================================
    //  lessons
    // =====================================================================================================

    private void setupLessonTab() {
        lessonIdColumn.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().id())));
        lessonAlgorithmColumn.setCellValueFactory(c -> new SimpleStringProperty(algorithmName(c.getValue().algorithmId())));
        lessonTitleColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().title()));
        lessonAlgorithmCombo.setConverter(algorithmConverter());
        lessonTable.getSelectionModel().selectedItemProperty().addListener((o, old, l) -> {
            if (l != null) {
                lessonAlgorithmCombo.setValue(algorithmsById.get(l.algorithmId()));
                lessonTitleField.setText(l.title());
                lessonContentArea.setText(l.contentText());
                UiUtils.hideMessage(lessonStatusLabel);
            }
        });
    }

    private void reloadLessons() {
        lessonTable.setItems(FXCollections.observableArrayList(DaoFactory.INSTANCE.getLessonDao().findAll()));
    }

    @FXML
    private void onLessonNew() {
        lessonTable.getSelectionModel().clearSelection();
        lessonAlgorithmCombo.setValue(null);
        lessonTitleField.clear();
        lessonContentArea.clear();
        UiUtils.hideMessage(lessonStatusLabel);
    }

    @FXML
    private void onLessonSave() {
        Algorithm algorithm = lessonAlgorithmCombo.getValue();
        String title = text(lessonTitleField);
        String content = text(lessonContentArea);
        if (algorithm == null || title.isEmpty() || content.isEmpty()) {
            UiUtils.showMessage(lessonStatusLabel, I18n.get("admin.error.required"), true);
            return;
        }
        if (title.length() > MAX_NAME) {
            UiUtils.showMessage(lessonStatusLabel, I18n.get("admin.error.tooLong"), true);
            return;
        }
        Lesson selected = lessonTable.getSelectionModel().getSelectedItem();
        execute(lessonStatusLabel, "admin.saved", () -> {
            Lesson saved = selected == null
                    ? admin.createLesson(new Lesson(null, algorithm.id(), title, content))
                    : admin.updateLesson(new Lesson(selected.id(), algorithm.id(), title, content));
            reloadLessons();
            select(lessonTable, saved.id(), Lesson::id);
        });
    }

    @FXML
    private void onLessonDelete() {
        Lesson selected = lessonTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiUtils.showMessage(lessonStatusLabel, I18n.get("admin.error.select"), true);
            return;
        }
        if (!Dialogs.confirm(I18n.get("admin.confirmDelete"))) {
            return;
        }
        execute(lessonStatusLabel, "admin.deleted", () -> {
            admin.deleteLesson(selected);
            reloadLessons();
        });
    }

    // =====================================================================================================
    //  challenges + hints
    // =====================================================================================================

    private void setupChallengeTab() {
        chIdColumn.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().id())));
        chAlgorithmColumn.setCellValueFactory(c -> new SimpleStringProperty(algorithmName(c.getValue().algorithmId())));
        chDifficultyColumn.setCellValueFactory(c -> new SimpleStringProperty(UiUtils.stars(c.getValue().difficultyLevel())));
        chRewardColumn.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().rewardPoints())));
        chAlgorithmCombo.setConverter(algorithmConverter());

        challengeTable.getSelectionModel().selectedItemProperty().addListener((o, old, c) -> {
            if (c != null) {
                chAlgorithmCombo.setValue(algorithmsById.get(c.algorithmId()));
                chCipherArea.setText(c.cipherText());
                chPlainArea.setText(c.plainText());
                setInt(chDifficultySpinner, c.difficultyLevel());
                setInt(chRewardSpinner, c.rewardPoints());
                UiUtils.hideMessage(challengeStatusLabel);
            }
            reloadHints();
        });

        hintList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Hint hint, boolean empty) {
                super.updateItem(hint, empty);
                setText(empty || hint == null ? null : "[" + hint.costPoints() + "] " + hint.hintText());
            }
        });
        hintList.getSelectionModel().selectedItemProperty().addListener((o, old, h) -> {
            if (h != null) {
                hintTextField.setText(h.hintText());
                setInt(hintCostSpinner, h.costPoints());
            }
        });
    }

    private void reloadChallenges() {
        challengeTable.setItems(FXCollections.observableArrayList(DaoFactory.INSTANCE.getChallengeDao().findAll()));
    }

    private void reloadHints() {
        Challenge selected = challengeTable.getSelectionModel().getSelectedItem();
        hintList.setItems(FXCollections.observableArrayList(
                selected == null ? List.<Hint>of() : DaoFactory.INSTANCE.getHintDao().findByChallengeId(selected.id())));
    }

    @FXML
    private void onChallengeNew() {
        challengeTable.getSelectionModel().clearSelection();
        chAlgorithmCombo.setValue(null);
        chCipherArea.clear();
        chPlainArea.clear();
        setInt(chDifficultySpinner, 1);
        setInt(chRewardSpinner, 100);
        UiUtils.hideMessage(challengeStatusLabel);
    }

    @FXML
    private void onChallengeSave() {
        Algorithm algorithm = chAlgorithmCombo.getValue();
        String cipher = text(chCipherArea);
        String plain = text(chPlainArea);
        int difficulty = readInt(chDifficultySpinner);
        int reward = readInt(chRewardSpinner);
        if (algorithm == null || cipher.isEmpty() || plain.isEmpty() || difficulty < 1 || difficulty > 5 || reward < 0) {
            UiUtils.showMessage(challengeStatusLabel, I18n.get("admin.error.required"), true);
            return;
        }
        Challenge selected = challengeTable.getSelectionModel().getSelectedItem();
        execute(challengeStatusLabel, "admin.saved", () -> {
            Challenge saved = selected == null
                    ? admin.createChallenge(new Challenge(null, algorithm.id(), cipher, plain, difficulty, reward))
                    : admin.updateChallenge(new Challenge(selected.id(), algorithm.id(), cipher, plain, difficulty, reward));
            reloadChallenges();
            select(challengeTable, saved.id(), Challenge::id);
        });
    }

    @FXML
    private void onChallengeDelete() {
        Challenge selected = challengeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiUtils.showMessage(challengeStatusLabel, I18n.get("admin.error.select"), true);
            return;
        }
        if (!Dialogs.confirm(I18n.get("admin.confirmDelete"))) {
            return;
        }
        execute(challengeStatusLabel, "admin.deleted", () -> {
            admin.deleteChallenge(selected);
            reloadChallenges();
            reloadHints();
        });
    }

    @FXML
    private void onHintAdd() {
        Challenge challenge = challengeTable.getSelectionModel().getSelectedItem();
        String hintText = text(hintTextField);
        int cost = readInt(hintCostSpinner);
        if (challenge == null) {
            UiUtils.showMessage(challengeStatusLabel, I18n.get("admin.error.select"), true);
            return;
        }
        if (hintText.isEmpty() || cost < 0) {
            UiUtils.showMessage(challengeStatusLabel, I18n.get("admin.error.required"), true);
            return;
        }
        execute(challengeStatusLabel, "admin.saved", () -> {
            admin.createHint(new Hint(null, challenge.id(), hintText, cost));
            reloadHints();
            hintTextField.clear();
        });
    }

    @FXML
    private void onHintUpdate() {
        Hint selected = hintList.getSelectionModel().getSelectedItem();
        String hintText = text(hintTextField);
        int cost = readInt(hintCostSpinner);
        if (selected == null) {
            UiUtils.showMessage(challengeStatusLabel, I18n.get("admin.error.select"), true);
            return;
        }
        if (hintText.isEmpty() || cost < 0) {
            UiUtils.showMessage(challengeStatusLabel, I18n.get("admin.error.required"), true);
            return;
        }
        execute(challengeStatusLabel, "admin.saved", () -> {
            admin.updateHint(new Hint(selected.id(), selected.challengeId(), hintText, cost));
            reloadHints();
        });
    }

    @FXML
    private void onHintDelete() {
        Hint selected = hintList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiUtils.showMessage(challengeStatusLabel, I18n.get("admin.error.select"), true);
            return;
        }
        execute(challengeStatusLabel, "admin.deleted", () -> {
            admin.deleteHint(selected);
            reloadHints();
            hintTextField.clear();
        });
    }

    // =====================================================================================================
    //  achievements
    // =====================================================================================================

    private void setupAchievementTab() {
        achIdColumn.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().id())));
        achNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name()));
        achCriteriaColumn.setCellValueFactory(c -> new SimpleStringProperty(AchievementCriterionFactory.typeOf(c.getValue().criteria())));
        achTemplateCombo.getItems().setAll(AchievementCriterionFactory.TEMPLATES.keySet());
        achTemplateCombo.valueProperty().addListener((o, old, type) -> {
            if (type != null) {
                achCriteriaArea.setText(AchievementCriterionFactory.TEMPLATES.get(type));      // a ready-made JSON to edit
            }
        });
        achievementTable.getSelectionModel().selectedItemProperty().addListener((o, old, a) -> {
            if (a != null) {
                achNameField.setText(a.name());
                achDescriptionArea.setText(a.description());
                achCriteriaArea.setText(a.criteria());
                UiUtils.hideMessage(achStatusLabel);
            }
        });
    }

    private void reloadAchievements() {
        achievementTable.setItems(FXCollections.observableArrayList(DaoFactory.INSTANCE.getAchievementDao().findAll()));
    }

    @FXML
    private void onAchievementNew() {
        achievementTable.getSelectionModel().clearSelection();
        achNameField.clear();
        achDescriptionArea.clear();
        achCriteriaArea.clear();
        achTemplateCombo.setValue(null);
        UiUtils.hideMessage(achStatusLabel);
    }

    @FXML
    private void onAchievementSave() {
        String name = text(achNameField);
        String description = text(achDescriptionArea);
        String criteria = text(achCriteriaArea);
        if (name.isEmpty() || criteria.isEmpty()) {
            UiUtils.showMessage(achStatusLabel, I18n.get("admin.error.required"), true);
            return;
        }
        if (name.length() > MAX_NAME) {
            UiUtils.showMessage(achStatusLabel, I18n.get("admin.error.tooLong"), true);
            return;
        }
        Achievement selected = achievementTable.getSelectionModel().getSelectedItem();
        execute(achStatusLabel, "admin.saved", () -> {
            Achievement saved = selected == null
                    ? admin.createAchievement(new Achievement(null, name, description, criteria))   // criteria validated inside
                    : admin.updateAchievement(new Achievement(selected.id(), name, description, criteria));
            reloadAchievements();
            select(achievementTable, saved.id(), Achievement::id);
        });
    }

    @FXML
    private void onAchievementDelete() {
        Achievement selected = achievementTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiUtils.showMessage(achStatusLabel, I18n.get("admin.error.select"), true);
            return;
        }
        if (!Dialogs.confirm(I18n.get("admin.confirmDelete"))) {
            return;
        }
        execute(achStatusLabel, "admin.deleted", () -> {
            admin.deleteAchievement(selected);
            reloadAchievements();
        });
    }
}
