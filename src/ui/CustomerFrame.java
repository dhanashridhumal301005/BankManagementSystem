package ui;

import dao.CustomerDAO;
import model.Customer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class CustomerFrame extends JFrame {

    private JTextField txtCustomerId, txtFullName, txtDob, txtMobile, txtEmail, txtAddress, txtIdProof, txtSearch;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch, btnRefresh;
    private JTable customerTable;
    private DefaultTableModel tableModel;
    private final CustomerDAO customerDAO;
    private final DashboardFrame parentDashboard;

    public CustomerFrame(DashboardFrame parentDashboard) {
        this.parentDashboard = parentDashboard;
        this.customerDAO = new CustomerDAO();
        initUI();
        loadCustomers();
    }

    private void initUI() {
        setTitle("Customer Management");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(parentDashboard);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Top Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(43, 108, 176));
        headerPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel lblTitle = new JLabel("Customer Management");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Left Panel: Form Input Fields
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder("Customer Details"));
        formPanel.setPreferredSize(new Dimension(360, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtCustomerId = new JTextField(); txtCustomerId.setEditable(false);
        txtFullName = new JTextField();
        txtDob = new JTextField(); // YYYY-MM-DD
        txtMobile = new JTextField();
        txtEmail = new JTextField();
        txtAddress = new JTextField();
        txtIdProof = new JTextField();

        addFormField(formPanel, gbc, 0, "Customer ID:", txtCustomerId);
        addFormField(formPanel, gbc, 1, "Full Name *:", txtFullName);
        addFormField(formPanel, gbc, 2, "DOB (YYYY-MM-DD) *:", txtDob);
        addFormField(formPanel, gbc, 3, "Mobile Number *:", txtMobile);
        addFormField(formPanel, gbc, 4, "Email:", txtEmail);
        addFormField(formPanel, gbc, 5, "Address:", txtAddress);
        addFormField(formPanel, gbc, 6, "Aadhar / PAN *:", txtIdProof);

        // Form Action Buttons
        JPanel formBtnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        formBtnPanel.setOpaque(false);

        btnAdd = createStyledButton("Add Customer", new Color(56, 161, 105), Color.WHITE);
        btnUpdate = createStyledButton("Update", new Color(43, 108, 176), Color.WHITE);
        btnDelete = createStyledButton("Delete", new Color(229, 62, 62), Color.WHITE);
        btnClear = createStyledButton("Clear", new Color(113, 128, 150), Color.WHITE);

        formBtnPanel.add(btnAdd);
        formBtnPanel.add(btnUpdate);
        formBtnPanel.add(btnDelete);
        formBtnPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        formPanel.add(formBtnPanel, gbc);

        mainPanel.add(formPanel, BorderLayout.WEST);

        // Right Panel: Table + Search Bar
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setOpaque(false);

        // Search Sub-panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Customer"));

        txtSearch = new JTextField(18);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnSearch = createStyledButton("Search", new Color(43, 108, 176), Color.WHITE);
        btnRefresh = createStyledButton("Refresh List", new Color(74, 85, 104), Color.WHITE);

        searchPanel.add(new JLabel("Keyword:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        rightPanel.add(searchPanel, BorderLayout.NORTH);

        // JTable Setup
        String[] columnNames = {"ID", "Full Name", "DOB", "Mobile", "Email", "Aadhar/PAN", "Address"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        customerTable = new JTable(tableModel);
        customerTable.setRowHeight(25);
        customerTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        customerTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane tableScroll = new JScrollPane(customerTable);
        rightPanel.add(tableScroll, BorderLayout.CENTER);

        mainPanel.add(rightPanel, BorderLayout.CENTER);

        add(mainPanel);

        // Attach Event Listeners
        btnAdd.addActionListener(e -> handleAddCustomer());
        btnUpdate.addActionListener(e -> handleUpdateCustomer());
        btnDelete.addActionListener(e -> handleDeleteCustomer());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> handleSearchCustomer());
        btnRefresh.addActionListener(e -> loadCustomers());

        customerTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && customerTable.getSelectedRow() != -1) {
                populateFormFromTable(customerTable.getSelectedRow());
            }
        });
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String labelText, JTextField textField) {
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0.3;
        panel.add(lbl, gbc);

        textField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        textField.setPreferredSize(new Dimension(180, 28));
        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 0.7;
        panel.add(textField, gbc);
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void loadCustomers() {
        try {
            List<Customer> list = customerDAO.getAllCustomers();
            updateTableData(list);
            if (parentDashboard != null) parentDashboard.refreshMetrics();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load customers: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTableData(List<Customer> list) {
        tableModel.setRowCount(0);
        for (Customer c : list) {
            tableModel.addRow(new Object[]{
                    c.getCustomerId(),
                    c.getFullName(),
                    c.getDob(),
                    c.getMobile(),
                    c.getEmail(),
                    c.getIdProof(),
                    c.getAddress()
            });
        }
    }

    private void populateFormFromTable(int row) {
        txtCustomerId.setText(tableModel.getValueAt(row, 0).toString());
        txtFullName.setText(tableModel.getValueAt(row, 1).toString());
        txtDob.setText(tableModel.getValueAt(row, 2).toString());
        txtMobile.setText(tableModel.getValueAt(row, 3).toString());
        txtEmail.setText(tableModel.getValueAt(row, 4).toString());
        txtIdProof.setText(tableModel.getValueAt(row, 5).toString());
        txtAddress.setText(tableModel.getValueAt(row, 6).toString());
    }

    private void clearForm() {
        txtCustomerId.setText("");
        txtFullName.setText("");
        txtDob.setText("");
        txtMobile.setText("");
        txtEmail.setText("");
        txtAddress.setText("");
        txtIdProof.setText("");
        txtSearch.setText("");
        customerTable.clearSelection();
    }

    private void handleAddCustomer() {
        if (!validateInputs()) return;

        Customer c = new Customer(
                txtFullName.getText().trim(),
                txtDob.getText().trim(),
                txtMobile.getText().trim(),
                txtEmail.getText().trim(),
                txtAddress.getText().trim(),
                txtIdProof.getText().trim()
        );

        try {
            if (customerDAO.addCustomer(c)) {
                JOptionPane.showMessageDialog(this, "Customer added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadCustomers();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error adding customer: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdateCustomer() {
        if (txtCustomerId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a customer from the table to update.", "Selection Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateInputs()) return;

        Customer c = new Customer(
                Integer.parseInt(txtCustomerId.getText()),
                txtFullName.getText().trim(),
                txtDob.getText().trim(),
                txtMobile.getText().trim(),
                txtEmail.getText().trim(),
                txtAddress.getText().trim(),
                txtIdProof.getText().trim(),
                null
        );

        try {
            if (customerDAO.updateCustomer(c)) {
                JOptionPane.showMessageDialog(this, "Customer details updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadCustomers();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating customer: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeleteCustomer() {
        if (txtCustomerId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a customer from the table to delete.", "Selection Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Deleting customer will also delete all associated accounts and transactions!\nAre you sure?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int customerId = Integer.parseInt(txtCustomerId.getText());
                if (customerDAO.deleteCustomer(customerId)) {
                    JOptionPane.showMessageDialog(this, "Customer deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearForm();
                    loadCustomers();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error deleting customer: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleSearchCustomer() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            loadCustomers();
            return;
        }
        try {
            List<Customer> list = customerDAO.searchCustomers(keyword);
            updateTableData(list);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Search error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateInputs() {
        if (txtFullName.getText().trim().isEmpty() ||
            txtDob.getText().trim().isEmpty() ||
            txtMobile.getText().trim().isEmpty() ||
            txtIdProof.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all mandatory fields (*)", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Validate DOB Format YYYY-MM-DD
        if (!txtDob.getText().trim().matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this, "DOB must be in YYYY-MM-DD format (e.g. 1995-08-15).", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Validate Mobile Number
        if (!txtMobile.getText().trim().matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, "Mobile number must be exactly 10 digits.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        return true;
    }
}
