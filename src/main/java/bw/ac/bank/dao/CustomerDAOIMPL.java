package bw.ac.bank.dao;

import bw.ac.bank.model.Customer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAOImpl implements CustomerDAO {

    @Override
    public void save(Customer c) {
        String sql = "INSERT OR REPLACE INTO customers(id, firstName, surname, address, email, employed, employerName, employerAddress) VALUES(?,?,?,?,?,?,?,?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, c.getCustomerId());
            ps.setString(2, c.getFirstName());
            ps.setString(3, c.getSurname());
            ps.setString(4, c.getAddress());
            ps.setString(5, c.getEmail());
            ps.setInt(6, c.isEmployed() ? 1 : 0);
            ps.setString(7, c.getEmployerName());
            ps.setString(8, c.getEmployerAddress());
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Failed to save customer: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Customer c) {
        save(c);
    }

    @Override
    public List<Customer> findAll() {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT id, firstName, surname, address, email, employed, employerName, employerAddress FROM customers ORDER BY id";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Customer c = new Customer(rs.getString("firstName"), rs.getString("surname"), rs.getString("address"), rs.getString("email"));
                c.setCustomerId(rs.getLong("id"));
                c.setEmployed(rs.getInt("employed") == 1);
                c.setEmployerName(rs.getString("employerName"));
                c.setEmployerAddress(rs.getString("employerAddress"));
                list.add(c);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load customers: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Customer findById(long id) {
        for (Customer c : findAll()) {
            if (c.getCustomerId() == id) return c;
        }
        return null;
    }
}