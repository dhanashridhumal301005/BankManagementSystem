package ui;

import dao.AccountDAO;
import model.Account;
import service.BankService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class TransferFrame extends JFrame {

    private JTextField txtFromAcc, txtToAcc, txtAmount, txtDescription;
    private JLabel lblFromHolder, lblFromBalance, lblToHolder;
    private JButton btnVerifyFrom, btnVerifyTo, btnTransfer, btnCancel;

    private final BankService bankService;
    private final AccountDAO accountDAO;
    private final DashboardFrame parentDashboard;

    public TransferFrame(DashboardFrame parentDashboard) {
        this.parentDashboard = parentDashboard;
        this.bankService = new BankService();
        this.accountDAO = new AccountDAO();
        initUI();
    }

    private void initUI() {
        setTitle("Fund Transfer");
        setSize(550, 480);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(parentDashboard);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(245, 247, 250));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(128, 90, 213)); // Purple Accent
        headerPanel.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel lblTitle = new JLabel("Money Transfer (Atomic DB Transaction)");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Form Body
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(15, 25, 15, 25));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtFromAcc = new JTextField();
        btnVerifyFrom = new JButton("Verify");
        btnVerifyFrom.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnVerifyFrom.setBackground(new Color(43, 108, 176));
        btnVerifyFrom.setForeground(Color.WHITE);

        JPanel fromBox = new JPanel(new BorderLayout(5, 0));
        fromBox.setOpaque(false);
        fromBox.add(txtFromAcc, BorderLayout.CENTER);
        fromBox.add(btnVerifyFrom, BorderLayout.EAST);

        lblFromHolder = new JLabel("-");
        lblFromBalance = new JLabel("₹ 0.00");
        lblFromBalance.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblFromBalance.setForeground(new Color(43, 108, 176));

        txtToAcc = new JTextField();
        btnVerifyTo = new JButton("Verify");
        btnVerifyTo.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnVerifyTo.setBackground(new Color(43, 108, 176));
        btnVerifyTo.setForeground(Color.WHITE);

        JPanel toBox = new JPanel(new BorderLayout(5, 0));
        toBox.setOpaque(false);
        toBox.add(txtToAcc, BorderLayout.CENTER);
        toBox.add(btnVerifyTo, BorderLayout.EAST);

        lblToHolder = new JLabel("-");

        txtAmount = new JTextField();
        txtAmount.setFont(new Font("Segoe UI", Font.BOLD, 14));

        txtDescription = new JTextField("Fund Transfer");

        addRow(formPanel, gbc, 0, "Sender Account *:", fromBox);
        addRow(formPanel, gbc, 1, "Sender Holder:", lblFromHolder);
        addRow(formPanel, gbc, 2, "Sender Balance:", lblFromBalance);
        addRow(formPanel, gbc, 3, "Recipient Account *:", toBox);
        addRow(formPanel, gbc, 4, "Recipient Holder:", lblToHolder);
        addRow(formPanel, gbc, 5, "Transfer Amount (₹) *:", txtAmount);
        addRow(formPanel, gbc, 6, "Note / Remark:", txtDescription);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnPanel.setOpaque(false);

        btnTransfer = new JButton("Execute Transfer");
        btnTransfer.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnTransfer.setBackground(new Color(128, 90, 213));
        btnTransfer.setForeground(Color.WHITE);
        btnTransfer.setPreferredSize(new Dimension(160, 36));
        btnTransfer.setFocusPainted(false);

        btnCancel = new JButton("Cancel");
        btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnCancel.setBackground(new Color(226, 232, 240));
        btnCancel.setPreferredSize(new Dimension(100, 36));

        btnPanel.add(btnTransfer);
        btnPanel.add(btnCancel);

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        formPanel.add(btnPanel, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        add(mainPanel);

        // Handlers
        btnVerifyFrom.addActionListener(e -> verifyFromAccount());
        btnVerifyTo.addActionListener(e -> verifyToAccount());
        btnTransfer.addActionListener(e -> handleTransfer());
        btnCancel.addActionListener(e -> dispose());
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent comp) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.38;
        panel.add(l, gbc);

        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 0.62;
        panel.add(comp, gbc);
    }

    private boolean verifyFromAccount() {
        String accNum = txtFromAcc.getText().trim();
        if (accNum.isEmpty()) return false;
        try {
            Account acc = accountDAO.getAccountByNumber(accNum);
            if (acc != null) {
                lblFromHolder.setText(acc.getCustomerName() != null ? acc.getCustomerName() : "ID: " + acc.getCustomerId());
                lblFromBalance.setText("₹ " + String.format("%.2f", acc.getBalance()));
                return true;
            } else {
                JOptionPane.showMessageDialog(this, "Sender account '" + accNum + "' not found!", "Error", JOptionPane.ERROR_MESSAGE);
                lblFromHolder.setText("-");
                lblFromBalance.setText("₹ 0.00");
                return false;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private boolean verifyToAccount() {
        String accNum = txtToAcc.getText().trim();
        if (accNum.isEmpty()) return false;
        try {
            Account acc = accountDAO.getAccountByNumber(accNum);
            if (acc != null) {
                lblToHolder.setText(acc.getCustomerName() != null ? acc.getCustomerName() : "ID: " + acc.getCustomerId());
                return true;
            } else {
                JOptionPane.showMessageDialog(this, "Recipient account '" + accNum + "' not found!", "Error", JOptionPane.ERROR_MESSAGE);
                lblToHolder.setText("-");
                return false;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void handleTransfer() {
        String from = txtFromAcc.getText().trim();
        String to = txtToAcc.getText().trim();

        if (from.isEmpty() || to.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Sender and Recipient Account numbers.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (from.equalsIgnoreCase(to)) {
            JOptionPane.showMessageDialog(this, "Sender and Recipient account cannot be the same!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(txtAmount.getText().trim());
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Transfer amount must be greater than zero.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid transfer amount format.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String note = txtDescription.getText().trim();

        try {
            if (bankService.transferMoney(from, to, amount, note)) {
                JOptionPane.showMessageDialog(this,
                        "Transfer of ₹ " + String.format("%.2f", amount) + " from " + from + " to " + to + " completed successfully!",
                        "Transfer Success", JOptionPane.INFORMATION_MESSAGE);
                verifyFromAccount();
                verifyToAccount();
                txtAmount.setText("");
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Transfer Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Transaction failed and rolled back:\n" + ex.getMessage(), "Database Transaction Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
