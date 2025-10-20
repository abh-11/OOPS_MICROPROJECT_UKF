import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class BANKGUI{

    // ✅ Database connection method
    private static Connection connect() {
        try {
            // Allow overrides via environment variables for safety and flexibility
            String url = System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/bankdb");
            String user = System.getenv().getOrDefault("DB_USER", "root");
            String password = System.getenv().getOrDefault("DB_PASS", "abhisachu@543");

            // Explicitly load the MySQL JDBC driver (safe for older JVMs/drivers)
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException cnfe) {
                // Try legacy driver class name
                try {
                    Class.forName("com.mysql.jdbc.Driver");
                } catch (ClassNotFoundException ignore) {
                    JOptionPane.showMessageDialog(null, "MySQL JDBC Driver not found. Ensure the connector jar is on the classpath.");
                    return null;
                }
            }

            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Database Connection Failed: " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("🏦 Bank Management System");
        frame.setSize(500, 500);
        frame.setLayout(new GridLayout(7, 1, 10, 10));

        JLabel title = new JLabel("WELCOME TO THE BANK", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        frame.add(title);

        JButton createAccBtn = new JButton("Create Account");
        JButton depositBtn = new JButton("Deposit");
        JButton withdrawBtn = new JButton("Withdraw");
        JButton showAllBtn = new JButton("Show All Accounts");
        JButton unblockBtn = new JButton("Unblock Account (Admin)");
        JButton exitBtn = new JButton("Exit");

        frame.add(createAccBtn);
        frame.add(depositBtn);
        frame.add(withdrawBtn);
        frame.add(showAllBtn);
        frame.add(unblockBtn);
        frame.add(exitBtn);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        // ✅ Create Account
        createAccBtn.addActionListener(e -> {
            String name = JOptionPane.showInputDialog("Enter Customer Name:");
            String balanceStr = JOptionPane.showInputDialog("Enter Initial Deposit:");
            String password = JOptionPane.showInputDialog("Set Account Password:");

            if (name == null || balanceStr == null || password == null) return;

            try (Connection con = connect()) {
                if (con == null) return;

                PreparedStatement pst = con.prepareStatement(
                        "INSERT INTO accounts(name, balance, password, status) VALUES(?, ?, ?, 'Active')");
                pst.setString(1, name);
                pst.setDouble(2, Double.parseDouble(balanceStr));
                pst.setString(3, password);
                pst.executeUpdate();

                JOptionPane.showMessageDialog(null, "✅ Account created successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "❌ Error: " + ex.getMessage());
            }
        });

        // ✅ Deposit (3 password attempts)
        depositBtn.addActionListener(e -> {
            String accNo = JOptionPane.showInputDialog("Enter Account Number:");
            if (accNo == null) return;

            try (Connection con = connect()) {
                if (con == null) return;

                PreparedStatement check = con.prepareStatement("SELECT * FROM accounts WHERE account_no=?");
                check.setInt(1, Integer.parseInt(accNo));
                ResultSet rs = check.executeQuery();

                if (!rs.next()) {
                    JOptionPane.showMessageDialog(null, "⚠️ Account not found!");
                    return;
                }

                String correctPass = rs.getString("password");
                String status = rs.getString("status");

                if (status.equals("Blocked")) {
                    JOptionPane.showMessageDialog(null, "🚫 Account is blocked! Contact admin.");
                    return;
                }

                int attempts = 0;
                boolean accessGranted = false;
                while (attempts < 3) {
                    String password = JOptionPane.showInputDialog("Enter Account Password:");
                    if (password == null) return;

                    if (password.equals(correctPass)) {
                        accessGranted = true;
                        break;
                    } else {
                        attempts++;
                        JOptionPane.showMessageDialog(null, "❌ Wrong password! Attempts left: " + (3 - attempts));
                    }
                }

                if (!accessGranted) {
                    PreparedStatement block = con.prepareStatement("UPDATE accounts SET status='Blocked' WHERE account_no=?");
                    block.setInt(1, Integer.parseInt(accNo));
                    block.executeUpdate();
                    JOptionPane.showMessageDialog(null, "🚫 3 Wrong Attempts! Account has been BLOCKED.");
                    return;
                }

                String amountStr = JOptionPane.showInputDialog("Enter Deposit Amount:");
                if (amountStr == null) return;

                PreparedStatement pst = con.prepareStatement(
                        "UPDATE accounts SET balance = balance + ? WHERE account_no = ?");
                pst.setDouble(1, Double.parseDouble(amountStr));
                pst.setInt(2, Integer.parseInt(accNo));
                pst.executeUpdate();
                JOptionPane.showMessageDialog(null, "💰 Deposit Successful!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "❌ Error: " + ex.getMessage());
            }
        });

        // ✅ Withdraw (3 password attempts)
        withdrawBtn.addActionListener(e -> {
            String accNo = JOptionPane.showInputDialog("Enter Account Number:");
            if (accNo == null) return;

            try (Connection con = connect()) {
                if (con == null) return;

                PreparedStatement pst = con.prepareStatement("SELECT balance, password, status FROM accounts WHERE account_no=?");
                pst.setInt(1, Integer.parseInt(accNo));
                ResultSet rs = pst.executeQuery();

                if (!rs.next()) {
                    JOptionPane.showMessageDialog(null, "❌ Account not found!");
                    return;
                }

                String correctPass = rs.getString("password");
                String status = rs.getString("status");
                double balance = rs.getDouble("balance");

                if (status.equals("Blocked")) {
                    JOptionPane.showMessageDialog(null, "🚫 Account is blocked! Contact admin.");
                    return;
                }

                int attempts = 0;
                boolean accessGranted = false;
                while (attempts < 3) {
                    String password = JOptionPane.showInputDialog("Enter Account Password:");
                    if (password == null) return;

                    if (password.equals(correctPass)) {
                        accessGranted = true;
                        break;
                    } else {
                        attempts++;
                        JOptionPane.showMessageDialog(null, "❌ Wrong password! Attempts left: " + (3 - attempts));
                    }
                }

                if (!accessGranted) {
                    PreparedStatement block = con.prepareStatement("UPDATE accounts SET status='Blocked' WHERE account_no=?");
                    block.setInt(1, Integer.parseInt(accNo));
                    block.executeUpdate();
                    JOptionPane.showMessageDialog(null, "🚫 3 Wrong Attempts! Account has been BLOCKED.");
                    return;
                }

                String amountStr = JOptionPane.showInputDialog("Enter Withdrawal Amount:");
                if (amountStr == null) return;

                double amount = Double.parseDouble(amountStr);
                if (balance >= amount) {
                    PreparedStatement update = con.prepareStatement(
                            "UPDATE accounts SET balance = balance - ? WHERE account_no=?");
                    update.setDouble(1, amount);
                    update.setInt(2, Integer.parseInt(accNo));
                    update.executeUpdate();
                    JOptionPane.showMessageDialog(null, "✅ Withdrawal successful!");
                } else {
                    JOptionPane.showMessageDialog(null, "⚠️ Insufficient balance! Account Blocked.");
                    PreparedStatement block = con.prepareStatement("UPDATE accounts SET status='Blocked' WHERE account_no=?");
                    block.setInt(1, Integer.parseInt(accNo));
                    block.executeUpdate();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "❌ Error: " + ex.getMessage());
            }
        });

        // ✅ Show All Accounts
        showAllBtn.addActionListener(e -> {
            try (Connection con = connect()) {
                if (con == null) return;
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT * FROM accounts");

                StringBuilder sb = new StringBuilder("All Accounts:\n\n");
                while (rs.next()) {
                    sb.append("Acc No: ").append(rs.getInt("account_no"))
                            .append(" | Name: ").append(rs.getString("name"))
                            .append(" | Balance: ₹").append(rs.getDouble("balance"))
                            .append(" | Status: ").append(rs.getString("status"))
                            .append("\n");
                }

                JTextArea area = new JTextArea(sb.toString());
                area.setEditable(false);
                JOptionPane.showMessageDialog(null, new JScrollPane(area), "All Accounts", JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "❌ Error: " + ex.getMessage());
            }
        });

        // ✅ Unblock Account (Admin)
        unblockBtn.addActionListener(e -> {
            String password = JOptionPane.showInputDialog("Enter Admin Password:");
            if (password == null || !password.equals("admin123")) {
                JOptionPane.showMessageDialog(null, "🚫 Access Denied!");
                return;
            }

            String accNo = JOptionPane.showInputDialog("Enter Account Number to Unblock:");
            if (accNo == null) return;

            try (Connection con = connect()) {
                if (con == null) return;

                PreparedStatement pst = con.prepareStatement("UPDATE accounts SET status='Active' WHERE account_no=?");
                pst.setInt(1, Integer.parseInt(accNo));
                int rows = pst.executeUpdate();

                if (rows > 0)
                    JOptionPane.showMessageDialog(null, "✅ Account unblocked successfully!");
                else
                    JOptionPane.showMessageDialog(null, "❌ Account not found!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "❌ Error: " + ex.getMessage());
            }
        });

        // ✅ Exit
        exitBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(null, "Thank you for using the Bank System!");
            System.exit(0);
        });
    }
}