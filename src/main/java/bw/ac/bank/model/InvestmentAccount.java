package bw.ac.bank.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class InvestmentAccount extends Account implements InterestBearing {
    public InvestmentAccount(String accountNumber, BigDecimal balance, String accountType, Customer customer) {
        super(accountNumber, balance, accountType, customer);
        setAccountType("INVESTMENT");
    }
    public InvestmentAccount(String accountNumber, int customerId, BigDecimal balance) {
        super(accountNumber, customerId, balance, "INVESTMENT");
    }
    @Override
    public BigDecimal calculateInterest() {
        return balance.multiply(new BigDecimal("0.08"));
    }

    @Override
    public BigDecimal calculateMonthlyInterest() {
        return calculateInterest().divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal postMonthlyInterest() {
        balance = balance.add(calculateMonthlyInterest());
        return balance;
    }
}