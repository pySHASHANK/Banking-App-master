
import javax.swing.*;
import java.awt.*;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

public class BankUI extends JFrame {

    private BankData bankData;
    private List<Account> accounts;
    private String currentUser;

    private JComboBox<Account> accountCombo;
    private JTextField amountField;
    private JButton depositBtn, withdrawBtn, transferBtn, historyBtn, exportBtn;
    private JTextField transferToField;

    public BankUI() {
        setTitle("Banking Application");
        setSize(600,350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8,8));

        // authentication
        currentUser = AuthDialog.showLogin(this);
        if (currentUser == null) {
            // user cancelled login
            System.exit(0);
        }

        bankData = new BankData();
        try {
            accounts = bankData.loadAccounts();
        } catch (Exception e) {
            accounts = new ArrayList<>();
            e.printStackTrace();
        }

        // top
        JLabel title = new JLabel("My Bank - User: " + currentUser, SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        // center UI
        JPanel center = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; center.add(new JLabel("Select Account:"), c);
        accountCombo = new JComboBox<>();
        c.gridx = 1; c.gridy = 0; c.gridwidth = 2; center.add(accountCombo, c);

        c.gridx = 0; c.gridy = 1; c.gridwidth = 1; center.add(new JLabel("Amount:"), c);
        amountField = new JTextField();
        c.gridx = 1; c.gridy = 1; center.add(amountField, c);

        depositBtn = new JButton("Deposit");
        withdrawBtn = new JButton("Withdraw");
        transferBtn = new JButton("Transfer");
        historyBtn = new JButton("Transaction History");
        exportBtn = new JButton("Export CSV");

        c.gridx = 0; c.gridy = 2; center.add(depositBtn, c);
        c.gridx = 1; c.gridy = 2; center.add(withdrawBtn, c);
        c.gridx = 2; c.gridy = 2; center.add(transferBtn, c);

        c.gridx = 0; c.gridy = 3; center.add(historyBtn, c);
        c.gridx = 1; c.gridy = 3; center.add(exportBtn, c);

        c.gridx = 0; c.gridy = 4; center.add(new JLabel("Transfer To (account id):"), c);
        transferToField = new JTextField();
        c.gridx = 1; c.gridy = 4; c.gridwidth = 2; center.add(transferToField, c);

        add(center, BorderLayout.CENTER);

        // wire actions
        depositBtn.addActionListener(e -> doDeposit());
        withdrawBtn.addActionListener(e -> doWithdraw());
        transferBtn.addActionListener(e -> doTransfer());
        historyBtn.addActionListener(e -> showHistory());
        exportBtn.addActionListener(e -> exportCsv());

        refreshAccountsForUser();
    }

    private void refreshAccountsForUser() {
        accountCombo.removeAllItems();
        // show accounts for current user
        boolean found = false;
        for (Account a : accounts) {
            if (currentUser.equals(a.getOwner())) {
                accountCombo.addItem(a);
                found = true;
            }
        }
        if (!found) {
            // create a default savings account for the user
            Account acc = new Account(currentUser, "Savings", 0);
            accounts.add(acc);
            try { bankData.saveAccounts(accounts); } catch (Exception ex) { ex.printStackTrace(); }
            accountCombo.addItem(acc);
        }
    }

    private Account getSelectedAccount() {
        return (Account) accountCombo.getSelectedItem();
    }

    private void doDeposit() {
        try {
            double amt = Double.parseDouble(amountField.getText().trim());
            if (amt <= 0) { JOptionPane.showMessageDialog(this, "Enter a positive amount"); return; }
            Account acc = getSelectedAccount();
            acc.deposit(amt);
            bankData.saveAccounts(accounts);
            try { bankData.appendTransaction(new Transaction(null, acc.getId(), "DEPOSIT", amt)); } catch (Exception ex) { ex.printStackTrace(); }
            JOptionPane.showMessageDialog(this, "Deposited: " + amt);
            repaint();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Invalid amount");
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void doWithdraw() {
        try {
            double amt = Double.parseDouble(amountField.getText().trim());
            Account acc = getSelectedAccount();
            if (acc.withdraw(amt)) {
                bankData.saveAccounts(accounts);
                bankData.appendTransaction(new Transaction(acc.getId(), null, "WITHDRAW", amt));
                JOptionPane.showMessageDialog(this, "Withdrawn: " + amt);
                repaint();
            } else {
                JOptionPane.showMessageDialog(this, "Insufficient balance");
            }
        } catch (NumberFormatException nfe) { JOptionPane.showMessageDialog(this, "Invalid amount"); }
        catch (Exception e) { e.printStackTrace(); }
    }

    private void doTransfer() {
        try {
            double amt = Double.parseDouble(amountField.getText().trim());
            Account from = getSelectedAccount();
            String toId = transferToField.getText().trim();
            if (toId.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter target account id"); return; }
            Account toAcc = null;
            for (Account a : accounts) if (a.getId().startsWith(toId) || a.getId().equals(toId)) toAcc = a;
            if (toAcc == null) {
                JOptionPane.showMessageDialog(this, "Target account not found (try id prefix shown in list)"); return;
            }
            if (from.withdraw(amt)) {
                toAcc.deposit(amt);
                bankData.saveAccounts(accounts);
                bankData.appendTransaction(new Transaction(from.getId(), toAcc.getId(), "TRANSFER", amt));
                JOptionPane.showMessageDialog(this, "Transferred: " + amt);
                repaint();
            } else {
                JOptionPane.showMessageDialog(this, "Insufficient balance");
            }
        } catch (NumberFormatException nfe) { JOptionPane.showMessageDialog(this, "Invalid amount"); }
        catch (Exception e) { e.printStackTrace(); }
    }

    private void showHistory() {
        try {
            Account acc = getSelectedAccount();
            List<Transaction> all = bankData.loadTransactions();
            StringBuilder sb = new StringBuilder();
            for (Transaction t : all) {
                if (acc.getId().equals(t.getFromAccountId()) || acc.getId().equals(t.getToAccountId())) {
                    sb.append(String.format("%s | %s -> %s | %s | %.2f\n", t.getTimestamp(), t.getFromAccountId(), t.getToAccountId(), t.getType(), t.getAmount()));
                }
            }
            if (sb.length() == 0) sb.append("No transactions found for this account.");
            JTextArea area = new JTextArea(sb.toString());
            area.setEditable(false);
            JScrollPane sp = new JScrollPane(area);
            sp.setPreferredSize(new Dimension(500,300));
            JOptionPane.showMessageDialog(this, sp, "Transaction History", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void exportCsv() {
        try {
            Account acc = getSelectedAccount();
            List<Transaction> all = bankData.loadTransactions();
            FileWriter fw = new FileWriter("data/export_" + acc.getId().substring(0,8) + ".csv");
            fw.write("timestamp,type,from,to,amount\n");
            for (Transaction t : all) {
                if (acc.getId().equals(t.getFromAccountId()) || acc.getId().equals(t.getToAccountId())) {
                    fw.write(String.format("%s,%s,%s,%s,%.2f\n", t.getTimestamp(), t.getType(), t.getFromAccountId(), t.getToAccountId(), t.getAmount()));
                }
            }
            fw.close();
            JOptionPane.showMessageDialog(this, "Exported CSV to data/export_" + acc.getId().substring(0,8) + ".csv");
        } catch (Exception e) { e.printStackTrace(); }
    }

}

