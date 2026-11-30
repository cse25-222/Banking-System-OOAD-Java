package bw.ac.bank.dao;

import bw.ac.bank.model.Account;
import bw.ac.bank.model.Customer;
import java.util.List;

public interface AccountDAO {
    void save(Account account);
    void updateBalance(Account account);
    List<Account> findAll(List<Customer> customers);
    Account findByNumber(String accountNumber, List<Customer> customers);
}