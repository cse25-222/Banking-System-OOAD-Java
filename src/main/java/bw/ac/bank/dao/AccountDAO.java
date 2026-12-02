// AccountDAO.java
package bw.ac.bank.dao; import bw.ac.bank.model.Account; import java.util.List;
public interface AccountDAO { List<Account> findByCustomerId(int id); List<Account> findAll(); Account findByNumber(String n); void save(Account a); void updateBalance(Account a); void updateStatus(String n,String s); String getStatus(String n); }
