// CustomerDAO.java
package bw.ac.bank.dao; import bw.ac.bank.model.Customer; import java.util.List;
public interface CustomerDAO { List<Customer> findAll(); Customer save(Customer c); }
