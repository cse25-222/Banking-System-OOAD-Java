// BankingController.java
package bw.ac.bank.controller; import bw.ac.bank.dao.*; import bw.ac.bank.model.*; import java.math.BigDecimal; import java.util.*;
public class BankingController {
    private CustomerDAO customerDAO=new CustomerDAO(){
        private final List<Customer> customers=new ArrayList<>();
        public List<Customer> findAll(){return new ArrayList<>(customers);}
        public Customer save(Customer customer){customers.add(customer); return customer;}
    }; private AccountDAO accountDAO=new AccountDAOImpl(); private TransactionDAO transactionDAO=new TransactionDAO(){
        private final List<Transaction> transactions=new ArrayList<>();
        public List<Transaction> findByAccount(String accountNumber){List<Transaction> result=new ArrayList<>(); for(Transaction transaction:transactions) if(transaction.getAccountNumber().equals(accountNumber)) result.add(transaction); return result;}
        public void save(Transaction transaction){transactions.add(transaction);}
    };
    public List<Customer> getAllCustomers(){return customerDAO.findAll();}
    public List<Customer> searchCustomers(String q){if(q==null||q.isBlank()) return getAllCustomers(); String s=q.toLowerCase(); List<Customer> o=new ArrayList<>(); for(Customer c:getAllCustomers()) if((c.getFirstName()+" "+c.getSurname()).toLowerCase().contains(s)||c.getEmail().toLowerCase().contains(s)) o.add(c); return o;}
    public List<Account> getAllAccounts(){return accountDAO.findAll();}
    public List<Account> getAccountsForCustomer(int id){return accountDAO.findByCustomerId(id);}
    public List<Transaction> getHistory(String acc){return transactionDAO.findByAccount(acc);}
    public String getAccountStatus(String n){return accountDAO.getStatus(n);}
    private boolean isClosed(String n){return "CLOSED".equals(getAccountStatus(n));}
    public String registerCustomer(String f,String s,String addr,String email,boolean emp,String en,String ea){Customer c=new Customer(0,f,s,addr,email,emp,en,ea); customerDAO.save(c); return "Customer registered: "+f+" "+s+" (Employed at "+en+")";}
    public String openAccount(String num,BigDecimal amt,String type){if(num.isBlank()) return "Error: Account number required"; if(accountDAO.findByNumber(num)!=null) return "Error: Account number already exists"; int custId=getAllCustomers().isEmpty()?1:getAllCustomers().get(getAllCustomers().size()-1).getId(); Account a=type.equals("INVESTMENT")?new InvestmentAccount(num,custId,amt):type.equals("CHEQUE")?new ChequeAccount(num,custId,amt):new SavingsAccount(num,custId,amt); accountDAO.save(a); transactionDAO.save(new Transaction(num,"DEPOSIT",amt,amt)); return "Account opened: "+type+" "+num+" Balance: BWP "+amt;}
    public String deposit(String n,BigDecimal a){if(isClosed(n)) return "Error: Account is CLOSED"; if(a.compareTo(BigDecimal.ZERO)<=0) return "Error: Amount must be > 0"; Account acc=accountDAO.findByNumber(n); if(acc==null) return "Error: Account not found"; acc.deposit(a); accountDAO.updateBalance(acc); transactionDAO.save(new Transaction(n,"DEPOSIT",a,acc.getBalance())); return "SUCCESS: Deposited BWP "+a+" | Balance: BWP "+acc.getBalance();}
    public String withdraw(String n,BigDecimal a){if(isClosed(n)) return "Error: Account is CLOSED"; Account acc=accountDAO.findByNumber(n); if(acc==null) return "Error: Account not found"; if(!acc.withdraw(a)) return "Error: Insufficient funds. Balance: BWP "+acc.getBalance(); accountDAO.updateBalance(acc); transactionDAO.save(new Transaction(n,"WITHDRAW",a,acc.getBalance())); return "SUCCESS: Withdrew BWP "+a+" | Balance: BWP "+acc.getBalance();}
    public String transfer(String from,String to,BigDecimal a){if(from.equals(to)) return "Error: Cannot transfer to same account"; if(isClosed(from)||isClosed(to)) return "Error: One account is CLOSED"; Account s=accountDAO.findByNumber(from), d=accountDAO.findByNumber(to); if(s==null||d==null) return "Error: Account not found"; if(!s.withdraw(a)) return "Error: Insufficient funds in source"; d.deposit(a); accountDAO.updateBalance(s); accountDAO.updateBalance(d); transactionDAO.save(new Transaction(from,"TRANSFER_OUT",a,s.getBalance())); transactionDAO.save(new Transaction(to,"TRANSFER_IN",a,d.getBalance())); return "SUCCESS: Transferred BWP "+a+" from "+from+" to "+to;}
    public String applyInterest(String n){Account acc=accountDAO.findByNumber(n); if(acc==null) return "Error: Select account"; BigDecimal intr=acc.calculateInterest(); if(intr.compareTo(BigDecimal.ZERO)<=0) return "Info: No interest for CHEQUE"; BigDecimal before=acc.getBalance(); acc.deposit(intr); accountDAO.updateBalance(acc); transactionDAO.save(new Transaction(n,"INTEREST",intr,acc.getBalance())); return "SUCCESS: Interest BWP "+intr+" | "+before+" -> "+acc.getBalance();}
    public String closeAccount(String n){accountDAO.updateStatus(n,"CLOSED"); return "SUCCESS: Account "+n+" CLOSED";}
}