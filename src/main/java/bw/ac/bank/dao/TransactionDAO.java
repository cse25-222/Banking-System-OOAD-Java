// TransactionDAO.java
package bw.ac.bank.dao; import bw.ac.bank.model.Transaction; import java.util.List;
public interface TransactionDAO { void save(Transaction t); List<Transaction> findByAccount(String acc); }
