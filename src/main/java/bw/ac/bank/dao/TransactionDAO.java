package bw.ac.bank.dao;

import bw.ac.bank.model.Transaction;
import java.util.List;

public interface TransactionDAO {
    void save(Transaction transaction);
    List<Transaction> findByAccount(String accountNumber);
    List<Transaction> findAll();
}
