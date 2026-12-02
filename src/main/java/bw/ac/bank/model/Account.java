package bw.ac.bank.model;

import java.math.BigDecimal;

public abstract class Account {
    protected String accountNumber;
    protected BigDecimal balance;
    protected String accountType;
    protected Customer customer;
    protected int customerId;
    protected String status = "ACTIVE";

    // OLD constructor - your original: (number, balance, type, customer)
    public Account(String accountNumber, BigDecimal balance, String accountType, Customer customer) {
        this.accountNumber = accountNumber;
        this.balance = balance == null ? BigDecimal.ZERO : balance;
        this.accountType = accountType;
        this.customer = customer;
        if (customer != null) this.customerId = customer.getId();
    }

    // NEW constructor - used by new DAO/Controller: (number, customerId, balance, type)
    public Account(String accountNumber, int customerId, BigDecimal balance, String accountType) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.balance = balance == null ? BigDecimal.ZERO : balance;
        this.accountType = accountType;
    }

    public Account() {}

    public String getAccountNumber() { return accountNumber; }
    public BigDecimal getBalance() { return balance; }
    public String getAccountType() { return accountType; }
    public void setAccountType(String t) { this.accountType = t; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer c) { this.customer = c; if (c != null) this.customerId = c.getId(); }
    public int getCustomerId() { return customerId; }
    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }
    public void setBalance(BigDecimal b) { this.balance = b; }

    // Both deposit forms - fixes "deposit(BigDecimal, String) not applicable"
    public void deposit(BigDecimal amount) {
        if (amount != null && amount.compareTo(BigDecimal.ZERO) > 0) balance = balance.add(amount);
    }
    public void deposit(BigDecimal amount, String description) { deposit(amount); }

    // Both withdraw forms - fixes "return type incompatible"
    public boolean withdraw(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) return false;
        if (balance.compareTo(amount) < 0) return false;
        balance = balance.subtract(amount);
        return true;
    }
    public boolean withdraw(BigDecimal amount, String description) { return withdraw(amount); }

    public abstract BigDecimal calculateInterest();
}