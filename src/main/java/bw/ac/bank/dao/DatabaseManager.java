package bw.ac.bank.dao;

import java.sql.*;
import java.math.BigDecimal;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:banking.db";
    public static Connection getConnection() throws Exception { return DriverManager.getConnection(URL); }

    public static void initDatabase() {
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys=ON");
            st.execute("CREATE TABLE IF NOT EXISTS users (username TEXT PRIMARY KEY, password_hash TEXT, role TEXT)");
            st.execute("CREATE TABLE IF NOT EXISTS customers (id INTEGER PRIMARY KEY AUTOINCREMENT, firstName TEXT, surname TEXT, address TEXT, email TEXT, employed INTEGER, employerName TEXT, employerAddress TEXT)");
            st.execute("CREATE TABLE IF NOT EXISTS accounts (accountNumber TEXT PRIMARY KEY, customerId INTEGER, type TEXT, balance TEXT, status TEXT DEFAULT 'ACTIVE', FOREIGN KEY(customerId) REFERENCES customers(id))");
            st.execute("CREATE TABLE IF NOT EXISTS transactions (id INTEGER PRIMARY KEY AUTOINCREMENT, accountNumber TEXT, type TEXT, amount TEXT, balanceAfter TEXT, timestamp TEXT, reference TEXT)");
            // PHASE 8 migration - safe, keeps data
            if (!hasColumn(conn, "accounts", "status")) st.execute("ALTER TABLE accounts ADD COLUMN status TEXT DEFAULT 'ACTIVE'");
            if (!hasColumn(conn, "transactions", "reference")) st.execute("ALTER TABLE transactions ADD COLUMN reference TEXT");
            st.execute("UPDATE transactions SET reference='REF-' || id WHERE reference IS NULL");
            // seed admin
            String hash = hash("admin123");
            st.execute("INSERT OR IGNORE INTO users VALUES ('admin','" + hash + "','ADMIN')");
            // seed customers if empty
            var rs = st.executeQuery("SELECT COUNT(*) FROM customers");
            if (rs.next() && rs.getInt(1) == 0) {
                String[][] seed = {{"Kagiso","Suping","Gaborone","kagiso@test.com"},{"Neo","Molefe","Gaborone","neo@test.com"},{"Tebogo","Kgosi","Gaborone","tebogo@test.com"},{"Mpho","Dube","Gaborone","mpho@test.com"},{"Keabetswe","Moeti","Gaborone","kea@test.com"}};
                for (String[] s : seed) {
                    PreparedStatement ps = conn.prepareStatement("INSERT INTO customers (firstName,surname,address,email,employed,employerName,employerAddress) VALUES (?,?,?,?,0,'','')");
                    ps.setString(1,s[0]); ps.setString(2,s[1]); ps.setString(3,s[2]); ps.setString(4,s[3]); ps.executeUpdate();
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
    private static boolean hasColumn(Connection conn, String table, String col) throws Exception {
        return conn.getMetaData().getColumns(null, null, table, col).next();
    }
    public static String hash(String pw) {
        try { MessageDigest md = MessageDigest.getInstance("SHA-256"); return HexFormat.of().formatHex(md.digest(pw.getBytes(StandardCharsets.UTF_8))); }
        catch (Exception e) { return pw; }
    }
}