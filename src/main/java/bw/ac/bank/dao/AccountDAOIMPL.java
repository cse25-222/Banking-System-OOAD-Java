package bw.ac.bank.dao;

import bw.ac.bank.model.Account;
import bw.ac.bank.model.ChequeAccount;
import bw.ac.bank.model.Customer;
import bw.ac.bank.model.InvestmentAccount;
import bw.ac.bank.model.SavingsAccount;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class AccountDAOImpl implements AccountDAO {

    @Override
    public void save(Account account) {
        String sql = "INSERT OR REPLACE INTO accounts(accountNumber, customerId, type, balance) VALUES(?,?,?,?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, account.getAccountNumber());
            ps.setLong(2, account.getCustomer().getCustomerId());
            ps.setString(3, account.getAccountType());
            ps.setBigDecimal(4, account.getBalance());
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Failed to save account: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateBalance(Account account) {
        String sql = "UPDATE accounts SET balance = ? WHERE accountNumber = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, account.getBalance());
            ps.setString(2, account.getAccountNumber());
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Failed to update balance: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Account> findAll(List<Customer> customers) {
        List<Account> list = new ArrayList<>();
        String sql = "SELECT accountNumber, customerId, type, balance FROM accounts ORDER BY accountNumber";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Account acc = fromRow(rs, customers);
                if (acc != null) list.add(acc);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load accounts: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Account findByNumber(String accountNumber, List<Customer> customers) {
        String sql = "SELECT accountNumber, customerId, type, balance FROM accounts WHERE accountNumber = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return fromRow(rs, customers);
        } catch (Exception e) {
            throw new RuntimeException("Failed to find account: " + e.getMessage(), e);
        }
        return null;
    }

    private Account fromRow(ResultSet rs, List<Customer> customers) throws Exception {
        String accNo = rs.getString("accountNumber");
        long custId = rs.getLong("customerId");
        String type = rs.getString("type");
        BigDecimal balance = rs.getBigDecimal("balance");
        Customer owner = null;
        for (Customer c : customers) {
            if (c.getCustomerId() == custId) { owner = c; break; }
        }
        if (owner == null) return null;
        Account acc;
        if ("SAVINGS".equalsIgnoreCase(type)) {
            acc = new SavingsAccount(accNo, balance, "Gaborone", owner);
        } else if ("INVESTMENT".equalsIgnoreCase(type)) {
            acc = new InvestmentAccount(accNo, balance, "Gaborone", owner);
        } else if ("CHEQUE".equalsIgnoreCase(type)) {
            acc = new ChequeAccount(accNo, balance, "Gaborone", owner);
        } else {
            return null;
        }
        // Link back to customer without duplicating
        boolean exists = false;
        for (Account a : owner.getAccounts()) {
            if (a.getAccountNumber().equalsIgnoreCase(accNo)) { exists = true; break; }
        }
        if (!exists) owner.addAccount(acc);
        return acc;
    }
}