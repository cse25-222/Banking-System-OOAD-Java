package bw.ac.bank.dao;
import bw.ac.bank.model.Customer;
import java.sql.*;
import java.util.*;
public class CustomerDAOImpl implements CustomerDAO {
    public List<Customer> findAll() {
        List<Customer> customers = new ArrayList<>();
        try (Connection connection = DatabaseManager.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT * FROM customers")) {
            while (resultSet.next()) {
                customers.add(new Customer(
                    resultSet.getInt("id"),
                    resultSet.getString("firstName"),
                    resultSet.getString("surname"),
                    resultSet.getString("address"),
                    resultSet.getString("email"),
                    resultSet.getInt("employed") == 1,
                    resultSet.getString("employerName"),
                    resultSet.getString("employerAddress")));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return customers;
    }
    public Customer save(Customer cust) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO customers (firstName,surname,address,email,employed,employerName,employerAddress) VALUES (?,?,?,?,?,?,?)")) {
            ps.setString(1, cust.getFirstName());
            ps.setString(2, cust.getSurname());
            ps.setString(3, cust.getAddress());
            ps.setString(4, cust.getEmail());
            ps.setInt(5, cust.isEmployed() ? 1 : 0);
            ps.setString(6, cust.getEmployerName());
            ps.setString(7, cust.getEmployerAddress());
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
        return cust;
    }
}