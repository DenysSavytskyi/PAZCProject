package sk.upjs.ics.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import sk.upjs.ics.entity.User;
import sk.upjs.ics.session.Session;
import sk.upjs.ics.ui.NavItem;
import sk.upjs.ics.ui.SceneManager;
import sk.upjs.ics.ui.UiUtils;

public class NavbarController {

    private static final String ACTIVE = "nav-button-active";

    @FXML private Button algorithmsButton;
    @FXML private Button attemptsButton;
    @FXML private Button achievementsButton;
    @FXML private Button adminButton;
    @FXML private Label scoreLabel;
    @FXML private Label usernameLabel;
    @FXML private Button logoutButton;

    @FXML
    private void initialize() {
        if (Session.isLoggedIn()) {
            User user = Session.current();
            usernameLabel.setText(user.username());
            scoreLabel.setText("★ " + user.totalScore());
            UiUtils.setShown(adminButton, Session.isAdmin());
        }
    }

    /** Highlights the button of the window that is open. */
    public void setActive(NavItem item) {
        algorithmsButton.getStyleClass().remove(ACTIVE);
        attemptsButton.getStyleClass().remove(ACTIVE);
        achievementsButton.getStyleClass().remove(ACTIVE);
        adminButton.getStyleClass().remove(ACTIVE);
        switch (item) {
            case ALGORITHMS -> algorithmsButton.getStyleClass().add(ACTIVE);
            case ATTEMPTS -> attemptsButton.getStyleClass().add(ACTIVE);
            case ACHIEVEMENTS -> achievementsButton.getStyleClass().add(ACTIVE);
            case ADMIN -> adminButton.getStyleClass().add(ACTIVE);
            case NONE -> { }
        }
    }

    @FXML private void onAlgorithms() { SceneManager.showAlgorithms(); }
    @FXML private void onAttempts() { SceneManager.showAttempts(); }
    @FXML private void onAchievements() { SceneManager.showAchievements(); }
    @FXML private void onAdmin() { SceneManager.showAdmin(); }

    @FXML
    private void onLogout() {
        Session.clear();
        SceneManager.showLogin();
    }
}
