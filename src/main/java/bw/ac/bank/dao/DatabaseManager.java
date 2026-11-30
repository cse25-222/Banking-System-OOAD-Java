package bw.ac.bank.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:banking.db";

    public static Connection getConnection() throws Exception {
        Connection conn = DriverManager.getConnection(URL);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    public static void initDatabase() {
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS customers(" +
                "id INTEGER PRIMARY KEY, " +
                "firstName TEXT NOT NULL, " +
                "surname TEXT NOT NULL, " +
                "address TEXT, " +
                "email TEXT, " +
                "employed INTEGER NOT NULL DEFAULT 0, " +
                "employerName TEXT, " +
                "employerAddress TEXT)");

            st.execute("CREATE TABLE IF NOT EXISTS accounts(" +
                "accountNumber TEXT PRIMARY KEY, " +
                "customerId INTEGER NOT NULL, " +
                "type TEXT NOT NULL, " +
                "balance DECIMAL NOT NULL DEFAULT 0, " +
                "FOREIGN KEY(customerId) REFERENCES customers(id))");

            st.execute("CREATE TABLE IF NOT EXISTS transactions(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "accountNumber TEXT NOT NULL, " +
                "type TEXT NOT NULL, " +
                "amount DECIMAL NOT NULL, " +
                "balanceAfter DECIMAL NOT NULL, " +
                "timestamp TEXT NOT NULL, " +
                "FOREIGN KEY(accountNumber) REFERENCES accounts(accountNumber))");

            st.execute("CREATE TABLE IF NOT EXISTS users(" +
                "username TEXT PRIMARY KEY, " +
                "password_hash TEXT NOT NULL, " +
                "role TEXT NOT NULL)");

            // SHA-256 of "admin123"
            st.execute("INSERT OR IGNORE INTO users(username, password_hash, role) VALUES('admin','240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9','ADMIN')");

            st.execute("INSERT OR IGNORE INTO customers(id, firstName, surname, address, email, employed, employerName, employerAddress) VALUES(1,'Kagiso','Suping','Gaborone','kagiso@test.com',1,'Bank of Botswana','CBD, Gaborone')");
            st.execute("INSERT OR IGNORE INTO customers(id, firstName, surname, address, email, employed, employerName, employerAddress) VALUES(2,'Neo','Molefe','Gaborone','neo@test.com',1,'BTC','CBD, Gaborone')");
            st.execute("INSERT OR IGNORE INTO customers(id, firstName, surname, address, email, employed, employerName, employerAddress) VALUES(3,'Tebogo','Kgosi','Gaborone','tebogo@test.com',0,'','')");
            st.execute("INSERT OR IGNORE INTO customers(id, firstName, surname, address, email, employed, employerName, employerAddress) VALUES(4,'Mpho','Dube','Gaborone','mpho@test.com',1,'Debswana','CBD, Gaborone')");
            st.execute("INSERT OR IGNORE INTO customers(id, firstName, surname, address, email, employed, employerName, employerAddress) VALUES(5,'Keabetswe','Moeti','Gaborone','kea@test.com',0,'','')");
            st.execute("INSERT OR IGNORE INTO customers(id, firstName, surname, address, email, employed, employerName, employerAddress) VALUES(6,'Thabo','Sebego','Gaborone','thabo@test.com',1,'BPC','CBD, Gaborone')");
            st.execute("INSERT OR IGNORE INTO customers(id, firstName, surname, address, email, employed, employerName, employerAddress) VALUES(7,'Lesego','Tau','Gaborone','lesego@test.com',1,'Ministry of Finance','CBD, Gaborone')");
            st.execute("INSERT OR IGNORE INTO customers(id, firstName, surname, address, email, employed, employerName, employerAddress) VALUES(8,'Boipelo','Kgosana','Gaborone','boipelo@test.com',0,'','')");
            st.execute("INSERT OR IGNORE INTO customers(id, firstName, surname, address, email, employed, employerName, employerAddress) VALUES(9,'Kabelo','Motsumi','Gaborone','kabelo@test.com',1,'First National Bank','CBD, Gaborone')");
            st.execute("INSERT OR IGNORE INTO customers(id, firstName, surname, address, email, employed, employerName, employerAddress) VALUES(10,'Oratile','Gaongalelwe','Gaborone','ora@test.com',1,'Orange Botswana','CBD, Gaborone')");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}