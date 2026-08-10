package ui;

import service.BankService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class DashboardFrame extends JFrame {

    private JLabel lblTotalCustomers;
    private JLabel lblTotalAccounts;
    private final BankService bankService;

    public DashboardFrame() {
        this.bankService = new BankService();
        initUI();
        refreshMetrics();
    }

    private void initUI() {
        setTitle("Bank Management System - Dashboard");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(new EmptyBorder(15, 20, 20, 20));

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(26, 54, 93)); // Navy
        headerPanel.setBorder(new EmptyBorder(15, 25, 15, 25));

        JLabel lblHeading = new JLabel("BANK MANAGEMENT SYSTEM");
        lblHeading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblHeading.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Dashboard Overview & Quick Operations");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(new Color(203, 213, 225));

        JPanel titleGrp = new JPanel(new GridLayout(2, 1, 0, 3));
        titleGrp.setOpaque(false);
        titleGrp.add(lblHeading);
        titleGrp.add(lblSub);

        JButton btnLogout = createStyledButton("Logout", new Color(229, 62, 62), Color.WHITE);
        btnLogout.setPreferredSize(new Dimension(100, 35));
        btnLogout.addActionListener(e -> {
            int option = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (option == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });

        headerPanel.add(titleGrp, BorderLayout.WEST);
        headerPanel.add(btnLogout, BorderLayout.EAST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Center Content Panel: Stats + Grid Buttons
        JPanel centerPanel = new JPanel(new BorderLayout(15, 20));
        centerPanel.setOpaque(false);

        // Stat Cards Panel
        JPanel statsPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        statsPanel.setOpaque(false);

        // Customer Stat Card
        JPanel cardCustomers = createStatCard("Total Customers", "0", new Color(43, 108, 176));
        lblTotalCustomers = (JLabel) cardCustomers.getClientProperty("valueLabel");
        statsPanel.add(cardCustomers);

        // Account Stat Card
        JPanel cardAccounts = createStatCard("Total Active Accounts", "0", new Color(56, 161, 105));
        lblTotalAccounts = (JLabel) cardAccounts.getClientProperty("valueLabel");
        statsPanel.add(cardAccounts);

        centerPanel.add(statsPanel, BorderLayout.NORTH);

        // Menu Options Grid Panel
        JPanel gridPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        gridPanel.setOpaque(false);

        JButton btnCustomerMgmt = createMenuButton("Customer Management", "Manage & view bank customers", new Color(43, 108, 176));
        JButton btnAccountMgmt = createMenuButton("Account Management", "Create & view accounts", new Color(56, 161, 105));
        JButton btnDeposit = createMenuButton("Deposit Money", "Add funds into an account", new Color(214, 158, 46));
        JButton btnWithdraw = createMenuButton("Withdraw Money", "Withdraw cash safely", new Color(221, 107, 32));
        JButton btnTransfer = createMenuButton("Transfer Funds", "Transfer money between accounts", new Color(128, 90, 213));
        JButton btnTransactions = createMenuButton("Transaction History", "View all bank audit logs", new Color(49, 151, 149));

        gridPanel.add(btnCustomerMgmt);
        gridPanel.add(btnAccountMgmt);
        gridPanel.add(btnDeposit);
        gridPanel.add(btnWithdraw);
        gridPanel.add(btnTransfer);
        gridPanel.add(btnTransactions);

        centerPanel.add(gridPanel, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);

        // Action Listeners for Frame Navigation
        btnCustomerMgmt.addActionListener(e -> openFrame(new CustomerFrame(this)));
        btnAccountMgmt.addActionListener(e -> openFrame(new AccountFrame(this)));
        btnDeposit.addActionListener(e -> openFrame(new DepositFrame(this)));
        btnWithdraw.addActionListener(e -> openFrame(new WithdrawFrame(this)));
        btnTransfer.addActionListener(e -> openFrame(new TransferFrame(this)));
        btnTransactions.addActionListener(e -> openFrame(new TransactionFrame(this)));
    }

    private void openFrame(JFrame frame) {
        frame.setVisible(true);
    }

    public void refreshMetrics() {
        try {
            int customersCount = bankService.getTotalCustomers();
            int accountsCount = bankService.getTotalAccounts();
            lblTotalCustomers.setText(String.valueOf(customersCount));
            lblTotalAccounts.setText(String.valueOf(accountsCount));
        } catch (Exception e) {
            lblTotalCustomers.setText("N/A");
            lblTotalAccounts.setText("N/A");
        }
    }

    private JPanel createStatCard(String title, String initialVal, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(226, 232, 240), 1, true),
                new EmptyBorder(15, 20, 15, 20)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitle.setForeground(new Color(113, 128, 150));

        JLabel lblValue = new JLabel(initialVal);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblValue.setForeground(accentColor);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        card.putClientProperty("valueLabel", lblValue);

        return card;
    }

    private JButton createMenuButton(String title, String subtitle, Color color) {
        JButton btn = new JButton("<html><center><font size='4'><b>" + title + "</b></font><br><font size='2' color='#718096'>" + subtitle + "</font></center></html>");
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setBackground(Color.WHITE);
        btn.setForeground(new Color(45, 55, 72));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(color, 2, true),
                new EmptyBorder(10, 10, 10, 10)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
