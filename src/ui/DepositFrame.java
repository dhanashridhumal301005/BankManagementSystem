package ui;

import dao.AccountDAO;
import model.Account;
import service.BankService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DepositFrame extends JFrame {

    private JTextField txtAccNumber, txtAmount, txtDescription;
    private JLabel lblCustomerName, lblCurrentBalance;
    private JButton btnFetch, btnDeposit, btnCancel;

    private final BankService bankService;
    private final AccountDAO accountDAO;
    private final DashboardFrame parentDashboard;

    public DepositFrame(DashboardFrame parentDashboard) {
        this.parentDashboard = parentDashboard;
        this.bankService = new BankService();
        this.accountDAO = new AccountDAO();
        initUI();
    }

    private void initUI() {
        setTitle("Deposit Funds");
        setSize(480, 420);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(parentDashboard);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(245, 247, 250));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(214, 158, 46)); // Golden Yellow
        headerPanel.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel lblTitle = new JLabel("Deposit Money");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Form Body
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(20, 25, 20, 25));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtAccNumber = new JTextField();
        txtAccNumber.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        btnFetch = new JButton("Verify Account");
        btnFetch.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnFetch.setBackground(new Color(43, 108, 176));
        btnFetch.setForeground(Color.WHITE);
        btnFetch.setFocusPainted(false);

        JPanel accBox = new JPanel(new BorderLayout(5, 0));
        accBox.setOpaque(false);
        accBox.add(txtAccNumber, BorderLayout.CENTER);
        accBox.add(btnFetch, BorderLayout.EAST);

        lblCustomerName = new JLabel("-");
        lblCustomerName.setFont(new Font("Segoe UI", Font.BOLD, 13));

        lblCurrentBalance = new JLabel("₹ 0.00");
        lblCurrentBalance.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblCurrentBalance.setForeground(new Color(56, 161, 105));

        txtAmount = new JTextField();
        txtAmount.setFont(new Font("Segoe UI", Font.BOLD, 14));

        txtDescription = new JTextField("Cash Deposit");
        txtDescription.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        addRow(formPanel, gbc, 0, "Account Number *:", accBox);
        addRow(formPanel, gbc, 1, "Account Holder:", lblCustomerName);
        addRow(formPanel, gbc, 2, "Current Balance:", lblCurrentBalance);
        addRow(formPanel, gbc, 3, "Deposit Amount (₹) *:", txtAmount);
        addRow(formPanel, gbc, 4, "Description / Note:", txtDescription);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnPanel.setOpaque(false);

        btnDeposit = new JButton("Confirm Deposit");
        btnDeposit.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnDeposit.setBackground(new Color(56, 161, 105));
        btnDeposit.setForeground(Color.WHITE);
        btnDeposit.setPreferredSize(new Dimension(150, 36));
        btnDeposit.setFocusPainted(false);

        btnCancel = new JButton("Cancel");
        btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnCancel.setBackground(new Color(226, 232, 240));
        btnCancel.setPreferredSize(new Dimension(100, 36));

        btnPanel.add(btnDeposit);
        btnPanel.add(btnCancel);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        formPanel.add(btnPanel, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        add(mainPanel);

        // Event Handlers
        btnFetch.addActionListener(e -> fetchAccountInfo());
        btnDeposit.addActionListener(e -> handleDeposit());
        btnCancel.addActionListener(e -> dispose());
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent comp) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        panel.add(l, gbc);

        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 0.65;
        panel.add(comp, gbc);
    }

    private boolean fetchAccountInfo() {
        String accNum = txtAccNumber.getText().trim();
        if (accNum.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an Account Number.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        try {
            Account acc = accountDAO.getAccountByNumber(accNum);
            if (acc != null) {
                lblCustomerName.setText(acc.getCustomerName() != null ? acc.getCustomerName() : "Customer ID: " + acc.getCustomerId());
                lblCurrentBalance.setText("₹ " + String.format("%.2f", acc.getBalance()));
                return true;
            } else {
                JOptionPane.showMessageDialog(this, "Account number '" + accNum + "' not found!", "Error", JOptionPane.ERROR_MESSAGE);
                lblCustomerName.setText("-");
                lblCurrentBalance.setText("₹ 0.00");
                return false;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void handleDeposit() {
        String accNum = txtAccNumber.getText().trim();
        if (accNum.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an account number.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(txtAmount.getText().trim());
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Deposit amount must be greater than zero.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid deposit amount.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String desc = txtDescription.getText().trim();

        try {
            if (bankService.depositMoney(accNum, amount, desc)) {
                JOptionPane.showMessageDialog(this, "₹ " + String.format("%.2f", amount) + " successfully deposited into " + accNum + "!", "Deposit Success", JOptionPane.INFORMATION_MESSAGE);
                fetchAccountInfo(); // Refresh updated balance
                txtAmount.setText("");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Deposit failed: " + ex.getMessage(), "Transaction Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
