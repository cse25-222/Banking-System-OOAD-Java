package bw.ac.bank.model;

import java.math.BigDecimal;

public class ChequeAccount extends Account implements InterestBearing {
    // OLD
    public ChequeAccount(String accountNumber, BigDecimal balance, String accountType, Customer customer) {
        super(accountNumber, balance, accountType, customer);
        setAccountType("CHEQUE");
    }
    // NEW
    public ChequeAccount(String accountNumber, int customerId, BigDecimal balance) {
        super(accountNumber, customerId, balance, "CHEQUE");
    }
    @Override
    public BigDecimal calculateInterest() { return BigDecimal.ZERO; }

    @Override
    public BigDecimal calculateMonthlyInterest() { return BigDecimal.ZERO; }

    @Override
    public BigDecimal postMonthlyInterest() { return BigDecimal.ZERO; }
}