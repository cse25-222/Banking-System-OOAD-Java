// LoginView.java
package bw.ac.bank.view; import bw.ac.bank.BankingApp; import bw.ac.bank.controller.LoginController; import javafx.geometry.Insets; import javafx.scene.control.*; import javafx.scene.layout.VBox; import javafx.scene.paint.Color;
public class LoginView {
    private VBox root; private BankingApp app; private LoginController controller=new LoginController();
    public LoginView(BankingApp app){this.app=app; build();}
    public LoginView(){this(null);}
    private void build(){
        root=new VBox(10); root.setPadding(new Insets(20));
        Label title=new Label("Banking System - Login"); title.setStyle("-fx-font-size:20px; -fx-font-weight:bold;");
        TextField user=new TextField("admin"); user.setPromptText("Username");
        PasswordField pass=new PasswordField(); pass.setText("admin123"); pass.setPromptText("Password");
        Label msg=new Label(""); msg.setTextFill(Color.RED);
        Button login=new Button("Login");
        login.setOnAction(e->{String res=controller.login(user.getText(),pass.getText()); msg.setText(res); msg.setTextFill(res.startsWith("SUCCESS")?Color.GREEN:Color.RED); if(res.startsWith("SUCCESS") && app!=null) app.showBanking();});
        Label demo=new Label("Demo: admin / admin123");
        root.getChildren().addAll(title,new Label("Username:"),user,new Label("Password:"),pass,login,msg,demo);
    }
    public VBox getView(){return root;}
}