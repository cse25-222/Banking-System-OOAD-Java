// Transaction.java
package bw.ac.bank.model; import java.math.BigDecimal; import java.time.LocalDateTime; import java.time.format.DateTimeFormatter;
public class Transaction {
    private int id; private String accountNumber, type, timestamp, reference; private BigDecimal amount, balanceAfter;
    public Transaction(String acc,String t,BigDecimal a,BigDecimal b){accountNumber=acc;type=t;amount=a;balanceAfter=b;timestamp=LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));}
    public Transaction(int id,String acc,String t,BigDecimal a,BigDecimal b,String ts,String ref){this.id=id;accountNumber=acc;type=t;amount=a;balanceAfter=b;timestamp=ts;reference=ref;}
    public int getId(){return id;} public String getAccountNumber(){return accountNumber;} public String getType(){return type;}
    public BigDecimal getAmount(){return amount;} public BigDecimal getBalanceAfter(){return balanceAfter;}
    public String getTimestamp(){return timestamp;} public String getReference(){return reference==null?"REF-"+id:reference;}
}