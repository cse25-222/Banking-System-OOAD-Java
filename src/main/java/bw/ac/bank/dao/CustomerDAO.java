package bw.ac.bank.dao;

import bw.ac.bank.model.Customer;
import java.util.List;

public interface CustomerDAO {
    void save(Customer customer);
    void update(Customer customer);
    List<Customer> findAll();
    Customer findById(long id);
}