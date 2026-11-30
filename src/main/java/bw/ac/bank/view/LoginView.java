package bw.ac.bank.view;

import bw.ac.bank.controller.LoginController;
import bw.ac.bank.BankingApp;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class LoginView {

    private VBox root;
    private TextField usernameField;
    private PasswordField passwordField;
    private Label messageLabel;
    private LoginController controller = new LoginController();
    private BankingApp app;

    public LoginView(BankingApp app) {
        this.app = app;
        root = new VBox(12);
        root.setPadding(new Insets(25));

        Label title = new Label("Banking System - Login");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Label sub = new Label("CSE202 OOAD - Gaborone Branch");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: #555555;");

        usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setText("admin");

        passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setText("admin123");

        Button loginBtn = new Button("Login");
        loginBtn.setDefaultButton(true);
        loginBtn.setOnAction(e -> doLogin());

        messageLabel = new Label("");
        messageLabel.setTextFill(Color.RED);
        messageLabel.setWrapText(true);

        Label demo = new Label("Demo: admin / admin123");
        demo.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        root.getChildren().addAll(title, sub, new Label("Username:"), usernameField, new Label("Password:"), passwordField, loginBtn, messageLabel, demo);
    }

    // Constructor for backwards compatibility if BankingApp uses no-arg
    public LoginView() {
        this(null);
    }

    private void doLogin() {
        String result = controller.login(usernameField.getText(), passwordField.getText());
        messageLabel.setText(result);
        if (result.startsWith("SUCCESS")) {
            messageLabel.setTextFill(Color.GREEN);
            if (app != null) {
                app.showBanking();
            }
        } else {
            messageLabel.setTextFill(Color.RED);
        }
    }

    public VBox getView() {
        return root;
    }
}