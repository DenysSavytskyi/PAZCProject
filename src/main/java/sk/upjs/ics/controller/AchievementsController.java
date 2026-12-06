package sk.upjs.ics.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import sk.upjs.ics.config.I18n;
import sk.upjs.ics.dao.DaoFactory;
import sk.upjs.ics.entity.Achievement;
import sk.upjs.ics.entity.User;
import sk.upjs.ics.session.Session;
import sk.upjs.ics.ui.NavItem;
import sk.upjs.ics.ui.UiUtils;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Window 7: profile + achievements (unlocked ones with the date, the rest greyed out). */
public class AchievementsController {

    @FXML private NavbarController navbarController;
    @FXML private Label avatarLabel;
    @FXML private Label usernameLabel;
    @FXML private Label memberSinceLabel;
    @FXML private Label totalScoreLabel;
    @FXML private Label unlockedCountLabel;
    @FXML private FlowPane achievementsPane;

    @FXML
    private void initialize() {
        navbarController.setActive(NavItem.ACHIEVEMENTS);
        User user = Session.refresh();
        List<Achievement> all = new ArrayList<>(DaoFactory.INSTANCE.getAchievementDao().findAll());

        // unlocked first (newest first), then the locked ones
        all.sort(Comparator
                .comparing((Achievement a) -> !user.hasAchievement(a))
                .thenComparing(a -> user.hasAchievement(a) ? user.achievements().get(a) : OffsetDateTime.MIN,
                        Comparator.reverseOrder())
                .thenComparing(Achievement::name));

        avatarLabel.setText(user.username().substring(0, 1).toUpperCase());
        usernameLabel.setText(user.username());
        memberSinceLabel.setText(I18n.get("achievements.memberSince", UiUtils.formatDay(user.createdAt())));
        totalScoreLabel.setText(String.valueOf(user.totalScore()));
        unlockedCountLabel.setText(I18n.get("achievements.unlockedCount", user.achievements().size(), all.size()));

        for (Achievement achievement : all) {
            achievementsPane.getChildren().add(createCard(achievement, user));
        }
    }

    private VBox createCard(Achievement achievement, User user) {
        boolean unlocked = user.hasAchievement(achievement);

        Label name = new Label(achievement.name());
        name.getStyleClass().add("section-title");
        name.setWrapText(true);

        Label description = new Label(achievement.description() == null ? "" : achievement.description());
        description.getStyleClass().add("muted");
        description.setWrapText(true);

        Label status = new Label(unlocked
                ? I18n.get("achievements.unlockedAt", UiUtils.formatDay(user.achievements().get(achievement)))
                : I18n.get("achievements.locked"));
        status.getStyleClass().add(unlocked ? "success-label" : "muted");

        VBox card = new VBox(name, description, status);
        card.getStyleClass().add("achievement-card");
        if (!unlocked) {
            card.getStyleClass().add("locked");
        }
        return card;
    }
}
