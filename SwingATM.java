import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*; // import java.util.List and others

class Account {
    private long accountNumber;
    private String holderName;
    private String pin;
    private double balance;
    private LinkedList<String> transactions = new LinkedList<>();
    private static final int MAX_TX = 10;

    public Account(long accNum, String name, String pin, double balance) {
        this.accountNumber = accNum;
        this.holderName = name;
        this.pin = pin;
        this.balance = balance;
        addTransaction("Account created. Balance: " + balance);
    }

    public long getAccountNumber() { return accountNumber; }
    public String getHolderName() { return holderName; }
    public boolean checkPin(String attempt) { return pin.equals(attempt); }
    public double getBalance() { return balance; }

    public void changePin(String newPin) {
        this.pin = newPin;
        addTransaction("PIN changed");
    }

    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit must be positive.");
        balance += amount;
        addTransaction("Deposited: +" + amount + " | Balance: " + balance);
    }

    public void withdraw(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal must be positive.");
        if (amount > balance) throw new IllegalArgumentException("Insufficient funds.");
        balance -= amount;
        addTransaction("Withdrew: -" + amount + " | Balance: " + balance);
    }

    public void sendTransfer(double amount, Account target) {
        if (amount <= 0) throw new IllegalArgumentException("Transfer must be positive.");
        if (amount > balance) throw new IllegalArgumentException("Insufficient funds.");
        balance -= amount;
        target.receiveTransfer(amount, this.accountNumber);
        addTransaction("Sent transfer: -" + amount + " to " + target.getAccountNumber());
    }

    private void receiveTransfer(double amount, long fromAcc) {
        balance += amount;
        addTransaction("Received transfer: +" + amount + " from " + fromAcc);
    }

    public java.util.List<String> getMiniStatement() {
        return Collections.unmodifiableList(transactions);
    }

    private void addTransaction(String tx) {
        transactions.addFirst("[" + new Date() + "] " + tx);
        if (transactions.size() > MAX_TX) transactions.removeLast();
    }
}

public class SwingATM {
    private JFrame frame;
    private Map<Long, Account> accounts = new HashMap<>();
    private Random rnd = new Random();
    private Account loggedInAccount;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SwingATM::new);
    }

    public SwingATM() {
        preloadDemoAccounts();
        showMainMenu();
    }

    private void preloadDemoAccounts() {
        accounts.put(123456L, new Account(123456L, "Alice Sharma", "1111", 5000));
        accounts.put(234567L, new Account(234567L, "Rahul Patil", "2222", 10000));
    }

    private long generateAccountNumber() {
        long acc;
        do { acc = 100000 + rnd.nextInt(900000); }
        while (accounts.containsKey(acc));
        return acc;
    }

    private JButton styledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        return btn;
    }

    private void showMainMenu() {
        frame = new JFrame("ATM Interface");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(300, 200);
        frame.setLayout(new GridLayout(3, 1));

        frame.getContentPane().setBackground(new Color(230, 240, 255));

        JButton createBtn = styledButton("Create Account", new Color(0, 153, 204), Color.WHITE);
        JButton loginBtn = styledButton("Login", new Color(0, 204, 102), Color.WHITE);
        JButton exitBtn = styledButton("Exit", new Color(204, 0, 0), Color.WHITE);

        createBtn.addActionListener(e -> createAccountUI());
        loginBtn.addActionListener(e -> loginUI());
        exitBtn.addActionListener(e -> System.exit(0));

        frame.add(createBtn);
        frame.add(loginBtn);
        frame.add(exitBtn);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void createAccountUI() {
        String name = JOptionPane.showInputDialog(frame, "Enter account holder name:");
        if (name == null || name.trim().isEmpty()) return;

        String pin;
        while (true) {
            pin = JOptionPane.showInputDialog(frame, "Set 4-digit PIN:");
            if (pin == null) return;
            if (pin.matches("\\d{4}")) break;
            JOptionPane.showMessageDialog(frame, "PIN must be exactly 4 digits.");
        }

        double deposit = 0;
        try {
            String depStr = JOptionPane.showInputDialog(frame, "Initial deposit (optional, default 0):");
            if (depStr != null && !depStr.trim().isEmpty()) deposit = Double.parseDouble(depStr);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Invalid deposit, set to 0.");
        }

        long accNum = generateAccountNumber();
        accounts.put(accNum, new Account(accNum, name, pin, deposit));
        JOptionPane.showMessageDialog(frame, "Account created! Number: " + accNum);
    }

    private void loginUI() {
        try {
            String accStr = JOptionPane.showInputDialog(frame, "Enter account number:");
            if (accStr == null || accStr.trim().isEmpty()) return;
            long accNum = Long.parseLong(accStr);
            Account acc = accounts.get(accNum);
            if (acc == null) {
                JOptionPane.showMessageDialog(frame, "Account not found.");
                return;
            }
            String pin = JOptionPane.showInputDialog(frame, "Enter PIN:");
            if (!acc.checkPin(pin)) {
                JOptionPane.showMessageDialog(frame, "Incorrect PIN.");
                return;
            }
            loggedInAccount = acc;
            showAccountMenu();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Invalid input.");
        }
    }

    private void showAccountMenu() {
        JFrame accFrame = new JFrame("Account - " + loggedInAccount.getHolderName());
        accFrame.setSize(400, 300);
        accFrame.setLayout(new GridLayout(7, 1));

        accFrame.getContentPane().setBackground(new Color(245, 255, 245));

        JButton balanceBtn = styledButton("Balance Inquiry", new Color(0, 102, 204), Color.WHITE);
        JButton depositBtn = styledButton("Deposit", new Color(0, 153, 51), Color.WHITE);
        JButton withdrawBtn = styledButton("Withdraw", new Color(255, 153, 0), Color.WHITE);
        JButton transferBtn = styledButton("Transfer", new Color(153, 51, 255), Color.WHITE);
        JButton statementBtn = styledButton("Mini-statement", new Color(0, 204, 204), Color.WHITE);
        JButton pinBtn = styledButton("Change PIN", new Color(204, 102, 0), Color.WHITE);
        JButton logoutBtn = styledButton("Logout", new Color(204, 0, 0), Color.WHITE);

        balanceBtn.addActionListener(e -> JOptionPane.showMessageDialog(accFrame,
                "Current Balance: ₹" + loggedInAccount.getBalance()));

        depositBtn.addActionListener(e -> {
            try {
                String input = JOptionPane.showInputDialog(accFrame, "Enter deposit amount:");
                if(input == null || input.trim().isEmpty()) return;
                double amt = Double.parseDouble(input);
                loggedInAccount.deposit(amt);
                JOptionPane.showMessageDialog(accFrame, "Deposit successful!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(accFrame, "Error: " + ex.getMessage());
            }
        });

        withdrawBtn.addActionListener(e -> {
            try {
                String input = JOptionPane.showInputDialog(accFrame, "Enter withdrawal amount:");
                if(input == null || input.trim().isEmpty()) return;
                double amt = Double.parseDouble(input);
                loggedInAccount.withdraw(amt);
                JOptionPane.showMessageDialog(accFrame, "Withdrawal successful!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(accFrame, "Error: " + ex.getMessage());
            }
        });

        transferBtn.addActionListener(e -> {
            try {
                String targetStr = JOptionPane.showInputDialog(accFrame, "Enter target account number:");
                if(targetStr == null || targetStr.trim().isEmpty()) return;
                long targetNum = Long.parseLong(targetStr);
                Account target = accounts.get(targetNum);
                if (target == null) throw new IllegalArgumentException("Target account not found.");

                String amtStr = JOptionPane.showInputDialog(accFrame, "Enter transfer amount:");
                if(amtStr == null || amtStr.trim().isEmpty()) return;
                double amt = Double.parseDouble(amtStr);

                loggedInAccount.sendTransfer(amt, target);
                JOptionPane.showMessageDialog(accFrame, "Transfer successful!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(accFrame, "Error: " + ex.getMessage());
            }
        });

        statementBtn.addActionListener(e -> {
            StringBuilder sb = new StringBuilder("Mini-statement:\n");
            for (String tx : loggedInAccount.getMiniStatement()) sb.append(tx).append("\n");
            JOptionPane.showMessageDialog(accFrame, sb.toString());
        });

        pinBtn.addActionListener(e -> {
            String oldPin = JOptionPane.showInputDialog(accFrame, "Enter current PIN:");
            if (oldPin == null || !loggedInAccount.checkPin(oldPin)) {
                JOptionPane.showMessageDialog(accFrame, "Incorrect current PIN.");
                return;
            }
            String newPin = JOptionPane.showInputDialog(accFrame, "Enter new 4-digit PIN:");
            if (newPin != null && newPin.matches("\\d{4}")) {
                loggedInAccount.changePin(newPin);
                JOptionPane.showMessageDialog(accFrame, "PIN changed successfully.");
            } else {
                JOptionPane.showMessageDialog(accFrame, "Invalid PIN format.");
            }
        });

        logoutBtn.addActionListener(e -> {
            accFrame.dispose();
            loggedInAccount = null;
        });

        accFrame.add(balanceBtn);
        accFrame.add(depositBtn);
        accFrame.add(withdrawBtn);
        accFrame.add(transferBtn);
        accFrame.add(statementBtn);
        accFrame.add(pinBtn);
        accFrame.add(logoutBtn);

        accFrame.setLocationRelativeTo(null);
        accFrame.setVisible(true);
    }
}
