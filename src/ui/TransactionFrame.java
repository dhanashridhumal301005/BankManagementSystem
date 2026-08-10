package ui;

import dao.TransactionDAO;
import model.Transaction;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class TransactionFrame extends JFrame {

    private JTextField txtSearchAccount;
    private JComboBox<String> cmbTypeFilter;
    private JButton btnSearch, btnRefresh;
    private JTable txTable;
    private DefaultTableModel tableModel;

    private final TransactionDAO transactionDAO;
    private final DashboardFrame parentDashboard;

    public TransactionFrame(DashboardFrame parentDashboard) {
        this.parentDashboard = parentDashboard;
        this.transactionDAO = new TransactionDAO();
        initUI();
        loadTransactions();
    }

    private void initUI() {
        setTitle("Transaction Audit History");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(parentDashboard);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(49, 151, 149)); // Teal Accent
        headerPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel lblTitle = new JLabel("Banking Transaction History");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Filter Bar
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filter Transactions"));

        txtSearchAccount = new JTextField(12);
        cmbTypeFilter = new JComboBox<>(new String[]{"All Types", "Deposit", "Withdrawal", "Transfer Out", "Transfer In"});
        btnSearch = new JButton("Filter");
        btnSearch.setBackground(new Color(43, 108, 176));
        btnSearch.setForeground(Color.WHITE);

        btnRefresh = new JButton("Show All");
        btnRefresh.setBackground(new Color(74, 85, 104));
        btnRefresh.setForeground(Color.WHITE);

        filterPanel.add(new JLabel("Account #:"));
        filterPanel.add(txtSearchAccount);
        filterPanel.add(new JLabel("Transaction Type:"));
        filterPanel.add(cmbTypeFilter);
        filterPanel.add(btnSearch);
        filterPanel.add(btnRefresh);

        mainPanel.add(filterPanel, BorderLayout.NORTH == null ? BorderLayout.NORTH : BorderLayout.CENTER);

        // Table setup
        String[] columnNames = {"Tx ID", "Account #", "Type", "Amount (₹)", "Related Acc", "Description", "Date & Time"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        txTable = new JTable(tableModel);
        txTable.setRowHeight(25);
        txTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        // Layout center split with filter on top of table
        JPanel centerContainer = new JPanel(new BorderLayout(10, 10));
        centerContainer.setOpaque(false);
        centerContainer.add(filterPanel, BorderLayout.NORTH);
        centerContainer.add(new JScrollPane(txTable), BorderLayout.CENTER);

        mainPanel.add(centerContainer, BorderLayout.CENTER);

        add(mainPanel);

        // Handlers
        btnSearch.addActionListener(e -> applyFilter());
        btnRefresh.addActionListener(e -> {
            txtSearchAccount.setText("");
            cmbTypeFilter.setSelectedIndex(0);
            loadTransactions();
        });
    }

    private void loadTransactions() {
        try {
            List<Transaction> list = transactionDAO.getAllTransactions();
            populateTable(list);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading transactions: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void populateTable(List<Transaction> list) {
        tableModel.setRowCount(0);
        for (Transaction t : list) {
            tableModel.addRow(new Object[]{
                    t.getTransactionId(),
                    t.getAccountNumber(),
                    t.getTransactionType(),
                    String.format("%.2f", t.getAmount()),
                    t.getRelatedAccount() != null ? t.getRelatedAccount() : "-",
                    t.getDescription() != null ? t.getDescription() : "",
                    t.getTimestamp() != null ? t.getTimestamp().toString() : "N/A"
            });
        }
    }

    private void applyFilter() {
        String acc = txtSearchAccount.getText().trim().toLowerCase();
        String selectedType = (String) cmbTypeFilter.getSelectedItem();

        try {
            List<Transaction> all = transactionDAO.getAllTransactions();
            List<Transaction> filtered = all.stream().filter(t -> {
                boolean matchAcc = acc.isEmpty() || t.getAccountNumber().toLowerCase().contains(acc);
                boolean matchType = selectedType == null || selectedType.equals("All Types") || t.getTransactionType().equalsIgnoreCase(selectedType);
                return matchAcc && matchType;
            }).toList();
            populateTable(filtered);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Filter error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
