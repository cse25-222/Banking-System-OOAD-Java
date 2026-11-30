package bw.ac.bank;

import bw.ac.bank.dao.DatabaseManager;
import bw.ac.bank.view.BankingView;
import bw.ac.bank.view.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class BankingApp extends Application {

    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        // CRITICAL: Create DB + tables + seed admin BEFORE anything else
        DatabaseManager.initDatabase();
        showLogin();
    }

    public void showLogin() {
        LoginView loginView = new LoginView(this);
        Scene scene = new Scene(loginView.getView(), 520, 380);
        primaryStage.setTitle("Banking System - Login");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public void showBanking() {
        BankingView bankingView = new BankingView();
        Scene scene = new Scene(bankingView.getView(), 900, 700);
        primaryStage.setTitle("Banking System - Dashboard");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}