package sk.upjs.ics.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import sk.upjs.ics.config.I18n;
import sk.upjs.ics.dao.DaoFactory;
import sk.upjs.ics.entity.Algorithm;
import sk.upjs.ics.entity.AlgorithmType;
import sk.upjs.ics.ui.NavItem;
import sk.upjs.ics.ui.SceneManager;
import sk.upjs.ics.ui.UiUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Window 2: algorithm menu - live search by name, filter by type, sorting. */
public class AlgorithmsController {

    private static final String ALL = "ALL";                 // the "all types" entry of the type filter

    @FXML private NavbarController navbarController;
    @FXML private TextField searchField;
    @FXML private ComboBox<Object> typeCombo;                 // ALL or an AlgorithmType
    @FXML private ComboBox<String> sortCombo;                 // "name" or "type"
    @FXML private Label resultCountLabel;
    @FXML private FlowPane cardsPane;
    @FXML private Label emptyLabel;

    private FilteredList<Algorithm> filtered;
    private SortedList<Algorithm> sorted;

    @FXML
    private void initialize() {
        navbarController.setActive(NavItem.ALGORITHMS);

        ObservableList<Algorithm> all = FXCollections.observableArrayList(DaoFactory.INSTANCE.getAlgorithmDao().findAll());
        filtered = new FilteredList<>(all);
        sorted = new SortedList<>(filtered);

        typeCombo.getItems().add(ALL);
        typeCombo.getItems().addAll((Object[]) AlgorithmType.values());
        typeCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Object o) {
                return o instanceof AlgorithmType t ? I18n.get("type." + t.name()) : I18n.get("filter.all");
            }
            @Override public Object fromString(String s) { return ALL; }
        });
        typeCombo.setValue(ALL);

        sortCombo.getItems().addAll("name", "type");
        sortCombo.setConverter(new StringConverter<>() {
            @Override public String toString(String key) { return key == null ? "" : I18n.get("sort." + key); }
            @Override public String fromString(String s) { return "name"; }
        });
        sortCombo.setValue("name");

        searchField.textProperty().addListener((o, a, b) -> refresh());
        typeCombo.valueProperty().addListener((o, a, b) -> refresh());
        sortCombo.valueProperty().addListener((o, a, b) -> refresh());
        refresh();
    }

    private void refresh() {
        String text = searchField.getText() == null ? "" : searchField.getText().strip().toLowerCase(Locale.ROOT);
        Object type = typeCombo.getValue();
        filtered.setPredicate(a -> a.name().toLowerCase(Locale.ROOT).contains(text)
                && (!(type instanceof AlgorithmType t) || a.type() == t));
        Comparator<Algorithm> byName = Comparator.comparing(a -> a.name().toLowerCase(Locale.ROOT));
        sorted.setComparator("type".equals(sortCombo.getValue())
                ? Comparator.comparing(Algorithm::type).thenComparing(byName)
                : byName);

        cardsPane.getChildren().clear();
        for (Algorithm algorithm : sorted) {
            cardsPane.getChildren().add(createCard(algorithm));
        }
        resultCountLabel.setText(I18n.get("algorithms.count", sorted.size()));
        UiUtils.setShown(emptyLabel, sorted.isEmpty());
    }

    private VBox createCard(Algorithm algorithm) {
        Label name = new Label(algorithm.name());
        name.getStyleClass().add("section-title");
        name.setWrapText(true);

        Label badge = new Label(I18n.get("type." + algorithm.type().name()));
        badge.getStyleClass().addAll("badge", "badge-" + algorithm.type().name());

        Label description = new Label(I18n.get("type." + algorithm.type().name() + ".desc"));
        description.getStyleClass().add("muted");
        description.setWrapText(true);

        VBox card = new VBox(name, badge, description);
        card.getStyleClass().add("algorithm-card");
        card.setOnMouseClicked(event -> open(algorithm));
        return card;
    }

    /** A lesson exists -> open it, otherwise go straight to the challenges. */
    private void open(Algorithm algorithm) {
        List<?> lessons = DaoFactory.INSTANCE.getLessonDao().findByAlgorithmId(algorithm.id());
        if (lessons.isEmpty()) {
            SceneManager.showChallenges(algorithm);
        } else {
            SceneManager.showLesson(algorithm);
        }
    }
}
