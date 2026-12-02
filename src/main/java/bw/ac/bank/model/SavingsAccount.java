package bw.ac.bank.model;

import java.math.BigDecimal;

public class SavingsAccount extends Account implements InterestBearing {
    public SavingsAccount(String accountNumber, BigDecimal balance, String accountType, Customer customer) {
        super(accountNumber, balance, accountType, customer);
        setAccountType("SAVINGS");
    }
    public SavingsAccount(String accountNumber, int customerId, BigDecimal balance) {
        super(accountNumber, customerId, balance, "SAVINGS");
    }
    @Override
    public BigDecimal calculateInterest() {
        return balance.multiply(new BigDecimal("0.05"));
    }

    @Override
    public BigDecimal calculateMonthlyInterest() {
        return calculateInterest().divide(new BigDecimal("12"), java.math.RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal postMonthlyInterest() {
        balance = balance.add(calculateMonthlyInterest());
        return balance;
    }
}