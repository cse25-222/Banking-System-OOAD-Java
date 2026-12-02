package bw.ac.bank.model;
public class Customer {
    private int id;
    private String firstName, surname, address, email, employerName, employerAddress;
    private boolean employed;
    public Customer(int id, String f, String s, String a, String e, boolean emp, String en, String ea) {
        this.id = id; firstName = f; surname = s; address = a; email = e; employed = emp; employerName = en; employerAddress = ea;
    }
    public Customer() {}
    public int getId() { return id; }
    public int getCustomerId() { return id; }
    public void setId(int id) { this.id = id; }
    public void setCustomerId(int id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String f) { firstName = f; }
    public String getSurname() { return surname; }
    public void setSurname(String s) { surname = s; }
    public String getAddress() { return address; }
    public void setAddress(String a) { address = a; }
    public String getEmail() { return email; }
    public void setEmail(String e) { email = e; }
    public boolean isEmployed() { return employed; }
    public boolean getEmployed() { return employed; }
    public void setEmployed(boolean emp) { employed = emp; }
    public String getEmployerName() { return employerName; }
    public void setEmployerName(String en) { employerName = en; }
    public String getEmployerAddress() { return employerAddress; }
    public void setEmployerAddress(String ea) { employerAddress = ea; }
    @Override public String toString() { return id + " - " + firstName + " " + surname; }
}