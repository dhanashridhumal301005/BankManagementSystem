package ui;

import dao.AccountDAO;
import dao.CustomerDAO;
import model.Account;
import model.Customer;
import service.BankService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class AccountFrame extends JFrame {

    private JComboBox<Customer> cmbCustomers;
    private JComboBox<String> cmbAccountType;
    private JTextField txtAccNumber, txtInitialDeposit, txtSearch;
    private JButton btnCreateAccount, btnRefresh, btnSearch;
    private JTable accountsTable;
    private DefaultTableModel tableModel;

    private final AccountDAO accountDAO;
    private final CustomerDAO customerDAO;
    private final BankService bankService;
    private final DashboardFrame parentDashboard;

    public AccountFrame(DashboardFrame parentDashboard) {
        this.parentDashboard = parentDashboard;
        this.accountDAO = new AccountDAO();
        this.customerDAO = new CustomerDAO();
        this.bankService = new BankService();

        initUI();
        loadCustomersDropdown();
        loadAccountsTable();
        generateAccNumber();
    }

    private void initUI() {
        setTitle("Account Management");
        setSize(950, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(parentDashboard);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(56, 161, 105)); // Green Accent
        headerPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel lblTitle = new JLabel("Bank Account Management");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Left Panel: Account Creation Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder("Open New Account"));
        formPanel.setPreferredSize(new Dimension(360, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 8, 10, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbCustomers = new JComboBox<>();
        txtAccNumber = new JTextField(); txtAccNumber.setEditable(false);
        cmbAccountType = new JComboBox<>(new String[]{"Savings", "Current"});
        txtInitialDeposit = new JTextField("0.00");

        addFormField(formPanel, gbc, 0, "Select Customer *:", cmbCustomers);
        addFormField(formPanel, gbc, 1, "Generated Account #:", txtAccNumber);
        addFormField(formPanel, gbc, 2, "Account Type *:", cmbAccountType);
        addFormField(formPanel, gbc, 3, "Initial Deposit (₹) *:", txtInitialDeposit);

        btnCreateAccount = new JButton("Create Account");
        btnCreateAccount.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCreateAccount.setBackground(new Color(56, 161, 105));
        btnCreateAccount.setForeground(Color.WHITE);
        btnCreateAccount.setFocusPainted(false);
        btnCreateAccount.setPreferredSize(new Dimension(200, 38));
        btnCreateAccount.setCursor(new Cursor(Cursor.HAND_CURSOR));

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        formPanel.add(btnCreateAccount, gbc);

        mainPanel.add(formPanel, BorderLayout.WEST);

        // Right Panel: Accounts List Table
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setOpaque(false);

        // Filter / Refresh Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createTitledBorder("Search Accounts"));

        txtSearch = new JTextField(15);
        btnSearch = new JButton("Search");
        btnSearch.setBackground(new Color(43, 108, 176));
        btnSearch.setForeground(Color.WHITE);

        btnRefresh = new JButton("Refresh");
        btnRefresh.setBackground(new Color(74, 85, 104));
        btnRefresh.setForeground(Color.WHITE);

        filterPanel.add(new JLabel("Account / Customer Name:"));
        filterPanel.add(txtSearch);
        filterPanel.add(btnSearch);
        filterPanel.add(btnRefresh);

        rightPanel.add(filterPanel, BorderLayout.NORTH);

        // Table
        String[] columnNames = {"Acc ID", "Account Number", "Customer Name", "Type", "Balance (₹)", "Created Date"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        accountsTable = new JTable(tableModel);
        accountsTable.setRowHeight(25);
        accountsTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        accountsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        rightPanel.add(new JScrollPane(accountsTable), BorderLayout.CENTER);

        mainPanel.add(rightPanel, BorderLayout.CENTER);

        add(mainPanel);

        // Handlers
        btnCreateAccount.addActionListener(e -> handleCreateAccount());
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadAccountsTable();
            generateAccNumber();
        });
        btnSearch.addActionListener(e -> handleSearch());
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent comp) {
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0.35;
        panel.add(lbl, gbc);

        comp.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comp.setPreferredSize(new Dimension(180, 30));
        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 0.65;
        panel.add(comp, gbc);
    }

    private void loadCustomersDropdown() {
        try {
            cmbCustomers.removeAllItems();
            List<Customer> customers = customerDAO.getAllCustomers();
            for (Customer c : customers) {
                cmbCustomers.addItem(c);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load customers: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generateAccNumber() {
        try {
            txtAccNumber.setText(accountDAO.generateNextAccountNumber());
        } catch (SQLException ex) {
            txtAccNumber.setText("ACC1001");
        }
    }

    private void loadAccountsTable() {
        try {
            List<Account> accounts = accountDAO.getAllAccounts();
            populateTable(accounts);
            if (parentDashboard != null) parentDashboard.refreshMetrics();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load accounts: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void populateTable(List<Account> accounts) {
        tableModel.setRowCount(0);
        for (Account a : accounts) {
            tableModel.addRow(new Object[]{
                    a.getAccountId(),
                    a.getAccountNumber(),
                    a.getCustomerName() != null ? a.getCustomerName() : "ID: " + a.getCustomerId(),
                    a.getAccountType(),
                    String.format("%.2f", a.getBalance()),
                    a.getCreatedAt() != null ? a.getCreatedAt().toString().substring(0, 10) : "N/A"
            });
        }
    }

    private void handleCreateAccount() {
        Customer selectedCustomer = (Customer) cmbCustomers.getSelectedItem();
        if (selectedCustomer == null) {
            JOptionPane.showMessageDialog(this, "Please select or create a customer first!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String accNum = txtAccNumber.getText().trim();
        String accType = (String) cmbAccountType.getSelectedItem();
        double initialDeposit;

        try {
            initialDeposit = Double.parseDouble(txtInitialDeposit.getText().trim());
            if (initialDeposit < 0) {
                JOptionPane.showMessageDialog(this, "Initial deposit cannot be negative.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid deposit amount format.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Account acc = new Account(0, accNum, selectedCustomer.getCustomerId(), accType, initialDeposit, null);

        try {
            if (accountDAO.createAccount(acc)) {
                // If initial deposit > 0, log it in bank service deposit log
                if (initialDeposit > 0) {
                    bankService.depositMoney(accNum, initialDeposit, "Initial Account Opening Deposit");
                }
                JOptionPane.showMessageDialog(this, "Account " + accNum + " created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                txtInitialDeposit.setText("0.00");
                generateAccNumber();
                loadAccountsTable();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Account creation failed: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSearch() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            loadAccountsTable();
            return;
        }
        try {
            List<Account> all = accountDAO.getAllAccounts();
            List<Account> filtered = all.stream().filter(a ->
                    a.getAccountNumber().toLowerCase().contains(keyword) ||
                    (a.getCustomerName() != null && a.getCustomerName().toLowerCase().contains(keyword))
            ).toList();
            populateTable(filtered);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Search error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
