package sk.upjs.ics.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import sk.upjs.ics.config.I18n;
import sk.upjs.ics.dao.AlgorithmDao;
import sk.upjs.ics.dao.DaoFactory;
import sk.upjs.ics.entity.Algorithm;
import sk.upjs.ics.entity.AlgorithmType;
import sk.upjs.ics.ui.SceneManager;

import java.util.Comparator;
import java.util.Locale;

public final class AlgorithmsController {

    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<AlgorithmType> typeCombo;
    @FXML
    private ComboBox<String> sortCombo;
    @FXML
    private Label resultCountLabel;
    @FXML
    private FlowPane cardsPane;
    @FXML
    private Label emptyLabel;

    private final AlgorithmDao algorithmDao = DaoFactory.INSTANCE.getAlgorithmDao();
    private final ObservableList<Algorithm> algorithms = FXCollections.observableArrayList();
    private FilteredList<Algorithm> filteredAlgorithms;
    private SortedList<Algorithm> sortedAlgorithms;

    @FXML
    private void initialize() {
        configureTypeCombo();
        configureSortCombo();

        algorithms.setAll(algorithmDao.findAll());
        filteredAlgorithms = new FilteredList<>(algorithms);
        sortedAlgorithms = new SortedList<>(filteredAlgorithms);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> updateView());
        typeCombo.valueProperty().addListener((observable, oldValue, newValue) -> updateView());
        sortCombo.valueProperty().addListener((observable, oldValue, newValue) -> updateView());
        updateView();
    }

    private void configureTypeCombo() {
        typeCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(AlgorithmType type) {
                return type == null ? I18n.get("filter.all") : I18n.get("type." + type.name());
            }

            @Override
            public AlgorithmType fromString(String value) {
                return null;
            }
        });
        typeCombo.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(AlgorithmType type, boolean empty) {
                super.updateItem(type, empty);
                setText(empty ? null : typeCombo.getConverter().toString(type));
            }
        });
        typeCombo.getItems().clear();
        typeCombo.getItems().add(null);
        typeCombo.getItems().addAll(AlgorithmType.values());
        typeCombo.getSelectionModel().selectFirst();
    }

    private void configureSortCombo() {
        sortCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(String value) {
                return value == null ? "" : I18n.get("sort." + value);
            }

            @Override
            public String fromString(String value) {
                return null;
            }
        });
        sortCombo.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty ? null : sortCombo.getConverter().toString(value));
            }
        });
        sortCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty ? null : sortCombo.getConverter().toString(value));
            }
        });
        sortCombo.getItems().setAll("name", "type");
        sortCombo.getSelectionModel().select("name");
    }

    private void updateView() {
        String query = searchField.getText() == null
                ? ""
                : searchField.getText().trim().toLowerCase(Locale.ROOT);
        AlgorithmType selectedType = typeCombo.getValue();

        filteredAlgorithms.setPredicate(algorithm ->
                (selectedType == null || algorithm.type() == selectedType)
                        && algorithm.name().toLowerCase(Locale.ROOT).contains(query));

        sortedAlgorithms.setComparator(comparatorFor(sortCombo.getValue()));
        cardsPane.getChildren().setAll(sortedAlgorithms.stream().map(this::createCard).toList());
        resultCountLabel.setText(I18n.get("algorithms.count", sortedAlgorithms.size()));
        emptyLabel.setVisible(sortedAlgorithms.isEmpty());
        emptyLabel.setManaged(sortedAlgorithms.isEmpty());
    }

    private Comparator<Algorithm> comparatorFor(String sortBy) {
        if ("type".equals(sortBy)) {
            return Comparator.comparing(
                    (Algorithm algorithm) -> I18n.get("type." + algorithm.type().name()),
                    String.CASE_INSENSITIVE_ORDER
            ).thenComparing(Algorithm::name, String.CASE_INSENSITIVE_ORDER);
        }
        return Comparator.comparing(Algorithm::name, String.CASE_INSENSITIVE_ORDER);
    }

    private VBox createCard(Algorithm algorithm) {
        VBox card = new VBox(10);
        card.getStyleClass().add("algorithm-card");

        Label name = new Label(algorithm.name());
        name.getStyleClass().add("section-title");
        name.setWrapText(true);

        Label type = new Label(I18n.get("type." + algorithm.type().name()));
        type.getStyleClass().add("badge");
        type.getStyleClass().add("badge-" + algorithm.type().name());

        Label description = new Label(I18n.get("type." + algorithm.type().name() + ".desc"));
        description.getStyleClass().add("muted");
        description.setWrapText(true);

        card.getChildren().addAll(name, type, description);
        card.setAccessibleText(name.getText() + " - " + type.getText());
        Tooltip.install(card, new Tooltip(I18n.get("algorithms.open")));
        card.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 1) {
                openAlgorithm(algorithm);
            }
        });
        return card;
    }

    private void openAlgorithm(Algorithm algorithm) {
        if (DaoFactory.INSTANCE.getLessonDao().findByAlgorithmId(algorithm.id()).isEmpty()) {
            SceneManager.showChallenges(algorithm);
        } else {
            SceneManager.showLesson(algorithm);
        }
    }
}
