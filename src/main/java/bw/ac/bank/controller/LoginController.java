// LoginController.java
package bw.ac.bank.controller; import bw.ac.bank.dao.DatabaseManager; import java.sql.*;
public class LoginController {
    public String login(String user,String pass){
        if(user==null||user.isBlank()) return "Error: Username is required";
        if(pass==null||pass.isBlank()) return "Error: Password is required";
        DatabaseManager.initDatabase();
        try(var c=DatabaseManager.getConnection();var ps=c.prepareStatement("SELECT username,role FROM users WHERE username=? AND password_hash=?")){
            ps.setString(1,user.trim()); ps.setString(2,DatabaseManager.hash(pass));
            var rs=ps.executeQuery(); return rs.next() ? "SUCCESS: Welcome, "+user : "Error: Invalid username or password";
        } catch(Exception e){return "Error: "+e.getMessage();}
    }
}