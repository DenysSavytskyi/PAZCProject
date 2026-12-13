package sk.upjs.ics.controller;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import sk.upjs.ics.config.I18n;
import sk.upjs.ics.dao.DaoFactory;
import sk.upjs.ics.entity.*;
import sk.upjs.ics.service.ChallengeService;
import sk.upjs.ics.service.ScoreCalculator;
import sk.upjs.ics.session.Session;
import sk.upjs.ics.ui.Dialogs;
import sk.upjs.ics.ui.Disposable;
import sk.upjs.ics.ui.SceneManager;
import sk.upjs.ics.ui.UiUtils;
import java.util.Map;

import static java.util.stream.Collectors.toMap;

/**
 * Window 5: solving a challenge. Opening it creates a NEW attempt; a running timer measures the time; the
 * estimated points fall with time and with every opened hint. Leaving the window (Exit button, any navigation,
 * closing the application) saves the attempt as unfinished with the time spent.
 * There is deliberately no language switch here (a reload would create another attempt), but all texts are translated.
 */
public class ChallengeController implements Disposable {

    @FXML private Label titleLabel;
    @FXML private Label timerLabel;
    @FXML private Button exitButton;
    @FXML private Label algorithmBadge;
    @FXML private Label difficultyLabel;
    @FXML private TextArea cipherArea;
    @FXML private TextField answerField;
    @FXML private Label feedbackLabel;
    @FXML private Button submitButton;
    @FXML private Label rewardLabel;
    @FXML private Label estimatedLabel;
    @FXML private VBox hintsBox;

    private final ChallengeService challengeService = ChallengeService.create();

    private Challenge challenge;
    private Algorithm algorithm;
    private Attempt attempt;
    private long startNanos;
    private boolean alreadySolved;
    private boolean solved;
    private boolean closed;
    private Timeline timeline;
    private Map<Hint, Boolean> hints;

    public void init(Challenge challenge) {
        this.challenge = challenge;
        User user = Session.current();
        this.algorithm = DaoFactory.INSTANCE.getAlgorithmDao().findById(challenge.algorithmId());
        this.alreadySolved = DaoFactory.INSTANCE.getAttemptDao().findSolvedChallengeIds(user.id()).contains(challenge.id());

        titleLabel.setText(I18n.get("challenge.title", challenge.id(), algorithm.name()));
        algorithmBadge.setText(I18n.get("type." + algorithm.type().name()));
        algorithmBadge.getStyleClass().add("badge-" + algorithm.type().name());
        difficultyLabel.setText(UiUtils.stars(challenge.difficultyLevel()));
        cipherArea.setText(challenge.cipherText());
        rewardLabel.setText(String.valueOf(challenge.rewardPoints()));
        hints = challengeService.availableHints(challenge);
        buildHints();

        try {
            attempt = challengeService.start(user, challenge);      // a NEW attempt for every opening
        } catch (RuntimeException e) {
            closed = true;                                          // nothing to save
            Dialogs.error(Dialogs.messageOf(e));
            Platform.runLater(() -> SceneManager.showChallenges(algorithm));
            return;
        }
        startNanos = System.nanoTime();
        tick();
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> tick()));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
        Platform.runLater(() -> answerField.requestFocus());
    }

    private int elapsedSeconds() {
        return (int) ((System.nanoTime() - startNanos) / 1_000_000_000L);
    }

    /** Called every second and after every opened hint. */
    private void tick() {
        int seconds = elapsedSeconds();
        timerLabel.setText(UiUtils.formatTime(seconds));
        estimatedLabel.setText(String.valueOf(ScoreCalculator.calculate(
                challenge.rewardPoints(), challenge.difficultyLevel(), seconds, alreadySolved)));
    }

    /** Rebuilds the hint panel: revealed hints as text, the others as buttons (disabled when the user cannot afford them). */
    private void buildHints() {
        hintsBox.getChildren().clear();
        int totalScore = Session.current().totalScore();
        int number = 1;
        for (Map.Entry<Hint, Boolean> entry : hints.entrySet()) {
            Hint hint = entry.getKey();
            if (entry.getValue()) {
                Label element = new Label(hint.hintText());
                element.setWrapText(true);
                element.getStyleClass().add("muted");
                hintsBox.getChildren().add(element);
            } else {
                Button element = new Button(I18n.get("challenge.hint.reveal", number, hint.costPoints()));
                element.setMaxWidth(Double.MAX_VALUE);
                element.setDisable(totalScore < hint.costPoints());
                element.setOnAction(event -> reveal(hint));
                hintsBox.getChildren().add(element);
            }
            number++;                                                       // the numbering does not change after a reveal
        }
        if (hintsBox.getChildren().isEmpty()) {
            Label none = new Label(I18n.get("challenge.hint.none"));
            none.getStyleClass().add("muted");
            none.setWrapText(true);
            hintsBox.getChildren().add(none);
        }
    }

    /** A hint is paid from the total score. The Session snapshot is refreshed, otherwise the navbar shows an old score. */
    private void reveal(Hint hint) {
        try {
            DaoFactory.INSTANCE.getUserDao().addScore(Session.current().id(), -hint.costPoints());
            Session.refresh();
            hints.put(hint, true);
        } catch (RuntimeException e) {
            Dialogs.error(Dialogs.messageOf(e));
            return;
        }
        buildHints();
        tick();
    }

    @FXML
    private void onSubmit() {
        if (solved || closed) {
            return;
        }
        String answer = answerField.getText();
        if (answer == null || answer.isBlank()) {
            UiUtils.showMessage(feedbackLabel, I18n.get("challenge.empty"), true);
            return;
        }
        int seconds = elapsedSeconds();
        ChallengeService.SolveResult result;
        try {
            result = challengeService.submit(Session.current(), attempt, challenge, answer, seconds);
        } catch (RuntimeException e) {
            Dialogs.error(Dialogs.messageOf(e));
            return;
        }
        if (!result.correct()) {
            UiUtils.showMessage(feedbackLabel, I18n.get("challenge.wrong"), true);     // the attempt continues
            answerField.selectAll();
            return;
        }
        solved = true;
        timeline.stop();
        Session.refresh();                                          // new score, attempts and achievements
        Dialogs.info(I18n.get("challenge.solved.title"), result.alreadySolved()
                ? I18n.get("challenge.solved.already")
                : I18n.get("challenge.solved.msg", result.points(), UiUtils.formatTime(seconds)));
        Dialogs.achievementsUnlocked(result.newAchievements());
        SceneManager.showChallenges(algorithm);
    }

    @FXML
    private void onExit() {
        if (Dialogs.confirm(I18n.get("challenge.exit.confirm"))) {
            onClose();
            SceneManager.showChallenges(algorithm);
        }
    }

    /** Stops the timer; an unsolved attempt is saved as unfinished with the time spent. Safe to call repeatedly. */
    @Override
    public void onClose() {
        if (closed) {
            return;
        }
        closed = true;
        if (timeline != null) {
            timeline.stop();
        }
        if (!solved && attempt != null) {
            try {
                challengeService.abandon(attempt, elapsedSeconds());
            } catch (RuntimeException ignored) {
                // the database may already be unreachable while the application is closing
            }
        }
    }
}
