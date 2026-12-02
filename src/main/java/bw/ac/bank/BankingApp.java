package bw.ac.bank;

import bw.ac.bank.dao.DatabaseManager;
import bw.ac.bank.view.BankingView;
import bw.ac.bank.view.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.stage.Stage;

public class BankingApp extends Application {
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        DatabaseManager.initDatabase();
        showLogin();
    }

    public void showLogin() {
        // FIXED: was new LoginView() -> null app -> dashboard never opened
        LoginView loginView = new LoginView(this);
        Scene scene = new Scene(loginView.getView(), 520, 380);
        primaryStage.setTitle("Banking System - Login");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public void showBanking() {
        BankingView bankingView = new BankingView(this);
        // PHASE 8: ScrollPane fixes "no scrollbar to show full statements"
        ScrollPane scroll = new ScrollPane(bankingView.getView());
        scroll.setFitToWidth(true);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
        Scene scene = new Scene(scroll, 950, 800);
        primaryStage.setTitle("Banking System - Dashboard");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) { launch(args); }
}