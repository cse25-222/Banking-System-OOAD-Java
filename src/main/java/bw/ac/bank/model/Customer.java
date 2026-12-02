// Customer.java
package bw.ac.bank.model;
public class Customer {
    private int id; private String firstName, surname, address, email, employerName, employerAddress; private boolean employed;
    public Customer(int id, String f, String s, String a, String e, boolean emp, String en, String ea){this.id=id;firstName=f;surname=s;address=a;email=e;employed=emp;employerName=en;employerAddress=ea;}
    public int getId(){return id;} public int getCustomerId(){return id;}
    public String getFirstName(){return firstName;} public String getSurname(){return surname;}
    public String getAddress(){return address;} public String getEmail(){return email;}
    public boolean isEmployed(){return employed;} public boolean getEmployed(){return employed;}
    public String getEmployerName(){return employerName;} public String getEmployerAddress(){return employerAddress;}
    @Override public String toString(){return id+" - "+firstName+" "+surname;}
}