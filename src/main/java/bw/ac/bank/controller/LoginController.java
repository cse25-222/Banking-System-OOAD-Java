package bw.ac.bank.controller;

import bw.ac.bank.dao.DatabaseManager;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HexFormat;

public class LoginController {

    public static String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new RuntimeException("Failed to hash password", e);
        }
    }

    public String login(String username, String password) {
        if (username == null || username.isBlank()) {
            return "Error: Username is required";
        }
        if (password == null || password.isBlank()) {
            return "Error: Password is required";
        }

        String user = username.trim();
        String hashed = hash(password.trim());

        // CRITICAL FIX: Always ensure DB + tables exist before querying.
        // This fixes "no such table: users" even if BankingApp forgets to init.
        DatabaseManager.initDatabase();

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT username, role FROM users WHERE username = ? AND password_hash = ?")) {
            ps.setString(1, user);
            ps.setString(2, hashed);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return "SUCCESS: Welcome, " + user;
            }
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }

        return "Error: Invalid username or password. Try admin / admin123";
    }
}