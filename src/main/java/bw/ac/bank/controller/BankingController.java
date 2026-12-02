package bw.ac.bank.controller;

import bw.ac.bank.dao.AccountDAO;
import bw.ac.bank.dao.AccountDAOImpl;
import bw.ac.bank.dao.CustomerDAO;
import bw.ac.bank.dao.DatabaseManager;
import bw.ac.bank.model.Account;
import bw.ac.bank.model.ChequeAccount;
import bw.ac.bank.model.Customer;
import bw.ac.bank.model.InterestBearing;
import bw.ac.bank.model.InvestmentAccount;
import bw.ac.bank.model.SavingsAccount;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class BankingController {

    private List<Customer> customers = new ArrayList<>();
    private List<Account> accounts = new ArrayList<>();
    private Customer currentCustomer;
    private Account currentAccount;

    private CustomerDAO customerDAO = new CustomerDAO() {
        private final List<Customer> storedCustomers = new ArrayList<>();

        @Override
        public List<Customer> findAll() {
            return new ArrayList<>(storedCustomers);
        }

        @Override
        public Customer findById(long customerId) {
            return storedCustomers.stream()
                    .filter(customer -> customer.getCustomerId() == customerId)
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public void save(Customer customer) {
            storedCustomers.add(customer);
        }

        @Override
        public void update(Customer customer) {
            for (int i = 0; i < storedCustomers.size(); i++) {
                if (storedCustomers.get(i).getCustomerId() == customer.getCustomerId()) {
                    storedCustomers.set(i, customer);
                    return;
                }
            }
        }
    };
    private AccountDAO accountDAO = new AccountDAOImpl();
    private long nextCustomerId = 1;

    public BankingController() {
        DatabaseManager.initDatabase();
        customers.addAll(customerDAO.findAll());
        if (!customers.isEmpty()) {
            nextCustomerId = customers.stream().mapToLong(Customer::getCustomerId).max().orElse(0) + 1;
            currentCustomer = customers.get(customers.size() - 1);
        }
    }

    public String registerCustomer(String firstName, String surname, String email) {
        return registerCustomer(firstName, surname, "", email, false, "", "");
    }

    public String registerCustomer(String firstName, String surname, String address, String email, boolean employed, String employerName, String employerAddress) {
        if (firstName == null || firstName.isBlank()) return "Error: First name is required";
        if (surname == null || surname.isBlank()) return "Error: Surname is required";
        Customer c = new Customer(firstName.trim(), surname.trim(), address != null ? address.trim() : "", email != null ? email.trim() : "");
        c.setCustomerId(nextCustomerId++);
        c.setEmployed(employed);
        c.setEmployerName(employerName != null ? employerName.trim() : "");
        c.setEmployerAddress(employerAddress != null ? employerAddress.trim() : "");
        customers.add(c);
        currentCustomer = c;
        customerDAO.save(c);
        return "Customer registered: " + c.getFullName() + (employed ? " (Employed at " + employerName + ")" : "");
    }

    public String openAccount(String type, String accountNumber, String openingAmountStr) {
        if (currentCustomer == null) return "Error: Register a customer first";
        if (accountNumber == null || accountNumber.isBlank()) return "Error: Account number is required";
        if (openingAmountStr == null || openingAmountStr.isBlank()) return "Error: Opening amount is required";
        String accNo = accountNumber.trim();
        for (Account a : accounts) {
            if (a.getAccountNumber().equalsIgnoreCase(accNo)) {
                return "Error: Account number " + accNo + " already exists. Use a different number.";
            }
        }
        BigDecimal opening;
        try {
            opening = new BigDecimal(openingAmountStr.trim());
        } catch (Exception e) {
            return "Error: Invalid opening amount: " + openingAmountStr;
        }
        try {
            Account acc;
            String branch = "Gaborone";
            if (type.equalsIgnoreCase("SAVINGS")) {
                acc = new SavingsAccount(accNo, opening, branch, currentCustomer);
            } else if (type.equalsIgnoreCase("CHEQUE")) {
                acc = new ChequeAccount(accNo, opening, branch, currentCustomer);
            } else if (type.equalsIgnoreCase("INVESTMENT")) {
                acc = new InvestmentAccount(accNo, opening, branch, currentCustomer);
            } else {
                return "Error: Unknown account type: " + type;
            }
            accounts.add(acc);
            currentCustomer.addAccount(acc);
            currentAccount = acc;
            accountDAO.save(acc);
            return "Account opened: " + type + " " + accNo + " Balance: BWP " + acc.getBalance();
        } catch (IllegalArgumentException e) {
            return "Error: " + e.getMessage();
        }
    }

    public String selectAccount(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) return "Error: Select an account";
        for (Account a : accounts) {
            if (a.getAccountNumber().equalsIgnoreCase(accountNumber.trim())) {
                currentAccount = a;
                return "Selected: " + a.getAccountType() + " " + a.getAccountNumber() + " Balance: BWP " + a.getBalance();
            }
        }
        return "Error: Account not found: " + accountNumber;
    }

    public String deposit(String amountStr) {
        if (currentAccount == null) return "Error: Open an account first";
        try {
            BigDecimal amount = new BigDecimal(amountStr.trim());
            currentAccount.deposit(amount);
            accountDAO.save(currentAccount);
            return "Deposited BWP " + amount + ". New balance: BWP " + currentAccount.getBalance();
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    public String withdraw(String amountStr) {
        if (currentAccount == null) return "Error: Open an account first";
        try {
            BigDecimal amount = new BigDecimal(amountStr.trim());
            currentAccount.withdraw(amount);
            accountDAO.save(currentAccount);
            return "Withdrew BWP " + amount + ". New balance: BWP " + currentAccount.getBalance();
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    public String postInterest() {
        if (currentAccount == null) return "Error: Open an account first";
        if (!(currentAccount instanceof InterestBearing)) {
            return "Error: " + currentAccount.getAccountType() + " does not earn interest. Select a SAVINGS or INVESTMENT account.";
        }
        try {
            BigDecimal interest = ((InterestBearing) currentAccount).postMonthlyInterest();
            accountDAO.save(currentAccount);
            return "Interest posted: BWP " + interest + ". New balance: BWP " + currentAccount.getBalance();
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    public String getBalance() {
        if (currentAccount == null) return "Balance: BWP 0.00";
        return "Balance: BWP " + currentAccount.getBalance();
    }

    public String getCurrentAccountLabel() {
        if (currentAccount == null) return "No account selected";
        return "Current: " + currentAccount.getAccountType() + " " + currentAccount.getAccountNumber();
    }

    public List<Customer> getCustomers() { return customers; }
    public List<Account> getAccounts() { return accounts; }
    public Customer getCurrentCustomer() { return currentCustomer; }
    public Account getCurrentAccount() { return currentAccount; }
}