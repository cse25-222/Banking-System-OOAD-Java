// BankingView.java - Replace Whole File - Keeps your TitledPanes + Adds All Missing
package bw.ac.bank.view;
import bw.ac.bank.BankingApp; import bw.ac.bank.controller.BankingController; import bw.ac.bank.model.*; import javafx.collections.FXCollections; import javafx.geometry.Insets; import javafx.scene.control.*; import javafx.scene.control.cell.PropertyValueFactory; import javafx.scene.layout.*; import java.math.BigDecimal; import java.util.List;
public class BankingView {
    private VBox root; private BankingController controller=new BankingController(); private BankingApp app;
    private TextField fullNameField=new TextField(), emailField=new TextField(), addressField=new TextField(), employerNameField=new TextField(), employerAddressField=new TextField();
    private CheckBox employedBox=new CheckBox("Employed");
    private TextField accNumberField=new TextField(), openingAmountField=new TextField();
    private ComboBox<String> accTypeBox=new ComboBox<>();
    private ComboBox<String> selectAccountBox=new ComboBox<>(), transferToBox=new ComboBox<>(), filterBox=new ComboBox<>();
    private TextField amountField=new TextField(), transferAmountField=new TextField(), searchField=new TextField();
    private ListView<String> customerListView=new ListView<>(), accountListView=new ListView<>();
    private Label currentLabel=new Label("Current: -"), balanceLabel=new Label("Balance: BWP 0.00"), statusLabel=new Label("Status: ACTIVE"), msgLabel=new Label("");
    private TableView<Transaction> historyTable=new TableView<>(); private TextArea logArea=new TextArea();
    public BankingView(BankingApp app){this.app=app; build();} public BankingView(){this(null);}
    private void build(){
        root=new VBox(10); root.setPadding(new Insets(12));
        Button logout=new Button("Logout"); logout.setOnAction(e->{if(app!=null) app.showLogin();});
        searchField.setPromptText("Search customer by name / email..."); searchField.setPrefWidth(280);
        searchField.textProperty().addListener((o,a,b)->refreshLists(b));
        HBox top=new HBox(10,new Label("Banking System"),logout,searchField);
        // Customer
        GridPane cg=new GridPane(); cg.setHgap(10); cg.setVgap(8); cg.setPadding(new Insets(10));
        fullNameField.setPromptText("e.g. Kagiso Suping"); emailField.setPromptText("e.g. kagiso@test.com"); addressField.setPromptText("e.g. Gaborone"); employerNameField.setPromptText("e.g. Bank of Botswana"); employerAddressField.setPromptText("e.g. CBD, Gaborone");
        Button reg=new Button("Register Customer"); reg.setOnAction(e->registerCustomer());
        cg.add(new Label("Full Name:"),0,0); cg.add(fullNameField,1,0); cg.add(new Label("Email:"),0,1); cg.add(emailField,1,1); cg.add(new Label("Address:"),0,2); cg.add(addressField,1,2); cg.add(employedBox,1,3); cg.add(new Label("Employer Name:"),0,4); cg.add(employerNameField,1,4); cg.add(new Label("Employer Address:"),0,5); cg.add(employerAddressField,1,5); cg.add(reg,1,6);
        TitledPane customerPane=new TitledPane("Customer",cg); customerPane.setExpanded(true);
        // Account
        GridPane ag=new GridPane(); ag.setHgap(10); ag.setVgap(8); ag.setPadding(new Insets(10));
        accNumberField.setPromptText("e.g. ACC001"); openingAmountField.setPromptText("e.g. 1000.00");
        Button open=new Button("Open Account"); open.setOnAction(e->openAccount());
        Button closeBtn=new Button("Close Selected Account"); closeBtn.setOnAction(e->closeAccount());
        ag.add(new Label("Account Number:"),0,0); ag.add(accNumberField,1,0); ag.add(new Label("Opening Amount:"),0,1); ag.add(openingAmountField,1,1); ag.add(new Label("Account Type:"),0,2); ag.add(accTypeBox,1,2); ag.add(open,1,3); ag.add(closeBtn,1,4);
        TitledPane accountPane=new TitledPane("Account",ag); accountPane.setExpanded(false);
        // Transaction
        GridPane tg=new GridPane(); tg.setHgap(10); tg.setVgap(8); tg.setPadding(new Insets(10));
        amountField.setPromptText("e.g. 1000.00"); selectAccountBox.setPromptText("Select account"); selectAccountBox.setOnAction(e->refreshBalance());
        Button dep=new Button("Deposit"); dep.setOnAction(e->doTx("DEPOSIT")); Button wit=new Button("Withdraw"); wit.setOnAction(e->doTx("WITHDRAW")); Button intr=new Button("Post Monthly Interest"); intr.setOnAction(e->doTx("INTEREST"));
        tg.add(new Label("Select Account:"),0,0); tg.add(selectAccountBox,1,0); tg.add(new Label("Amount (BWP):"),0,1); tg.add(amountField,1,1); tg.add(new HBox(8,dep,wit),1,2); tg.add(intr,1,3);
        TitledPane transPane=new TitledPane("Transaction",tg); transPane.setExpanded(true);
        // Transfer - NEW
        GridPane trg=new GridPane(); trg.setHgap(10); trg.setVgap(8); trg.setPadding(new Insets(10));
        transferToBox.setPromptText("Select destination"); transferAmountField.setPromptText("e.g. 500.00");
        Button tr=new Button("Transfer"); tr.setOnAction(e->doTransfer());
        trg.add(new Label("To Account:"),0,0); trg.add(transferToBox,1,0); trg.add(new Label("Amount (BWP):"),0,1); trg.add(transferAmountField,1,1); trg.add(tr,1,2);
        TitledPane transferPane=new TitledPane("Transfer",trg);
        // Lists - NEW
        customerListView.setPrefHeight(120); accountListView.setPrefHeight(120);
        HBox lists=new HBox(10,new VBox(5,new Label("Customers:"),customerListView),new VBox(5,new Label("Accounts:"),accountListView));
        TitledPane listsPane=new TitledPane("Customers & Accounts",lists);
        // Statement - NEW
        TableColumn<Transaction,Integer> cRef=new TableColumn<>("Ref"); cRef.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Transaction,String> cType=new TableColumn<>("Type"); cType.setCellValueFactory(new PropertyValueFactory<>("type"));
        TableColumn<Transaction,BigDecimal> cAmt=new TableColumn<>("Amount"); cAmt.setCellValueFactory(new PropertyValueFactory<>("amount"));
        TableColumn<Transaction,BigDecimal> cBal=new TableColumn<>("Balance After"); cBal.setCellValueFactory(new PropertyValueFactory<>("balanceAfter"));
        TableColumn<Transaction,String> cDate=new TableColumn<>("Date"); cDate.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        historyTable.getColumns().add(cRef); historyTable.getColumns().add(cType); historyTable.getColumns().add(cAmt); historyTable.getColumns().add(cBal); historyTable.getColumns().add(cDate); historyTable.setPrefHeight(220);
        Button refresh=new Button("Refresh Statement"); refresh.setOnAction(e->refreshHistory());
        Button export=new Button("Export Statement"); export.setOnAction(e->exportStatement());
        VBox stmt=new VBox(8,new HBox(8,new Label("Filter:"),filterBox,refresh,export),historyTable);
        TitledPane stmtPane=new TitledPane("Bank Statement - Transaction History",stmt);
        logArea.setPrefHeight(120); logArea.setEditable(false);
        root.getChildren().addAll(top,currentLabel,balanceLabel,statusLabel,msgLabel,customerPane,accountPane,transPane,transferPane,listsPane,stmtPane,new Label("System Log:"),logArea);
        accTypeBox.setItems(FXCollections.observableArrayList("SAVINGS","CHEQUE","INVESTMENT")); accTypeBox.setValue("SAVINGS");
        filterBox.setItems(FXCollections.observableArrayList("ALL","DEPOSIT","WITHDRAW","TRANSFER_IN","TRANSFER_OUT","INTEREST")); filterBox.setValue("ALL"); filterBox.setOnAction(e->refreshHistory());
        refreshLists(""); refreshAccounts(); log("Dashboard loaded.");
    }
    private void registerCustomer(){String full=fullNameField.getText().trim(), email=emailField.getText().trim(); if(full.length()<3||!full.contains(" ")){log("Error: Enter Full Name as First + Surname");return;} if(!email.contains("@")||!email.contains(".")){log("Error: Enter valid email");return;} if(employedBox.isSelected()&&employerNameField.getText().trim().isEmpty()){log("Error: Employer name required if employed");return;} String[] p=full.split(" ",2); log(controller.registerCustomer(p[0],p.length>1?p[1]:"",addressField.getText(),email,employedBox.isSelected(),employerNameField.getText(),employerAddressField.getText())); refreshLists("");}
    private void openAccount(){try{BigDecimal amt=new BigDecimal(openingAmountField.getText().trim()); if(amt.compareTo(BigDecimal.ZERO)<0){log("Error: Opening amount cannot be negative");return;} log(controller.openAccount(accNumberField.getText().trim(),amt,accTypeBox.getValue())); refreshAccounts();}catch(Exception e){log("Error: Enter valid opening amount");}}
    private void doTx(String type){String acc=selectAccountBox.getValue(); if(acc==null){log("Error: Select account");return;} String num=acc.split(" ")[1]; if(type.equals("INTEREST")) log(controller.applyInterest(num)); else{try{BigDecimal amt=new BigDecimal(amountField.getText().trim()); if(amt.compareTo(BigDecimal.ZERO)<=0){log("Error: Amount must be > 0");return;} log(type.equals("DEPOSIT")?controller.deposit(num,amt):controller.withdraw(num,amt));}catch(Exception e){log("Error: Enter valid amount");}} refreshBalance(); refreshHistory(); refreshAccounts();}
    private void doTransfer(){String from=selectAccountBox.getValue(), to=transferToBox.getValue(); if(from==null||to==null){log("Error: Select From and To");return;} String fn=from.split(" ")[1], tn=to.split(" ")[1]; if(fn.equals(tn)){log("Error: Cannot transfer to same account");return;} try{BigDecimal amt=new BigDecimal(transferAmountField.getText().trim()); log(controller.transfer(fn,tn,amt)); refreshBalance(); refreshHistory(); refreshAccounts();}catch(Exception e){log("Error: Enter valid transfer amount");}}
    private void closeAccount(){String acc=selectAccountBox.getValue(); if(acc==null) return; log(controller.closeAccount(acc.split(" ")[1])); refreshAccounts(); refreshBalance();}
    private void refreshLists(String q){List<Customer> cs=controller.searchCustomers(q); customerListView.setItems(FXCollections.observableArrayList(cs.stream().map(c->c.getId()+" - "+c.getFirstName()+" "+c.getSurname()+" | "+c.getEmail()).toList()));}
    private void refreshAccounts(){List<Account> accs=controller.getAllAccounts(); List<String> labels=accs.stream().map(a->a.getAccountType()+" "+a.getAccountNumber()+" | BWP "+a.getBalance()).toList(); selectAccountBox.setItems(FXCollections.observableArrayList(labels)); transferToBox.setItems(FXCollections.observableArrayList(labels)); accountListView.setItems(FXCollections.observableArrayList(labels));}
    private void refreshBalance(){String acc=selectAccountBox.getValue(); if(acc==null) return; String num=acc.split(" ")[1]; Account a=controller.getAllAccounts().stream().filter(x->x.getAccountNumber().equals(num)).findFirst().orElse(null); if(a!=null){currentLabel.setText("Current: "+a.getAccountType()+" "+a.getAccountNumber()); balanceLabel.setText("Balance: BWP "+a.getBalance()); statusLabel.setText("Status: "+controller.getAccountStatus(num));} refreshHistory();}
    private void refreshHistory(){String acc=selectAccountBox.getValue(); if(acc==null) return; String num=acc.split(" ")[1]; List<Transaction> all=controller.getHistory(num); String f=filterBox.getValue(); if(f==null||f.equals("ALL")) historyTable.setItems(FXCollections.observableArrayList(all)); else historyTable.setItems(FXCollections.observableArrayList(all.stream().filter(t->t.getType().equals(f)).toList()));}
    private void exportStatement(){String acc=selectAccountBox.getValue(); if(acc==null) return; try{java.nio.file.Files.writeString(java.nio.file.Path.of("statement-"+acc.split(" ")[1]+".txt"),"BANK STATEMENT - "+acc+"\n"+balanceLabel.getText()+"\n"+historyTable.getItems()); log("SUCCESS: Exported statement-"+acc.split(" ")[1]+".txt");}catch(Exception e){log("Error exporting: "+e.getMessage());}}
    private void log(String s){logArea.appendText(s+"\n"); msgLabel.setText(s);}
    public VBox getView(){return root;}
}