import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.List;

public class ClientManagementPanel extends JPanel {
    private final JTable clientTable;
    private final DefaultTableModel tableModel;
    private final ClientDAO clientDAO;

    public ClientManagementPanel() {
        clientDAO = new ClientDAO();
        setLayout(new BorderLayout());

        // Create the table model with column names
        String[] columnNames = {"ID", "Emri", "Mbiemri", "Email", "Telefon"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table cells non-editable
            }
        };

        clientTable = new JTable(tableModel);
        clientTable.getTableHeader().setReorderingAllowed(false);
        clientTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Set ID column width smaller
        clientTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        clientTable.getColumnModel().getColumn(0).setMaxWidth(50);

        // Scrollable table
        JScrollPane scrollPane = new JScrollPane(clientTable);
        add(scrollPane, BorderLayout.CENTER);

        // Create toolbar-like panel for actions
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JButton addBtn = new JButton("Shto Klient");
        JButton editBtn = new JButton("Modifiko Klient");
        JButton deleteBtn = new JButton("Fshij Klient");
        JButton refreshBtn = new JButton("Rifresko");

        actionPanel.add(addBtn);
        actionPanel.add(editBtn);
        actionPanel.add(deleteBtn);
        actionPanel.add(refreshBtn);

        add(actionPanel, BorderLayout.NORTH);

        // Add action listeners
        addBtn.addActionListener(this::addClient);
        editBtn.addActionListener(this::editClient);
        deleteBtn.addActionListener(this::deleteClient);
        refreshBtn.addActionListener(e -> loadClients());

        // Load clients when panel is created
        loadClients();
    }

    private void loadClients() {
        // Clear the table
        tableModel.setRowCount(0);

        try {
            List<Client> clients = clientDAO.getAllClients();
            for (Client client : clients) {
                Object[] row = {
                        client.getId(),
                        client.getFirstName(),
                        client.getLastName(),
                        client.getEmail(),
                        client.getPhone()
                };
                tableModel.addRow(row);
            }

            if (clients.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Nuk ka klientë në bazën e të dhënave.",
                        "Informacion", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gabim gjatë ngarkimit të klientëve: " + e.getMessage(),
                    "Gabim", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void addClient(ActionEvent e) {
        JTextField firstNameField = new JTextField(15);
        JTextField lastNameField = new JTextField(15);
        JTextField emailField = new JTextField(15);
        JTextField phoneField = new JTextField(15);

        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // First row
        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(new JLabel("Emri:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        inputPanel.add(firstNameField, gbc);

        // Second row
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        inputPanel.add(new JLabel("Mbiemri:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        inputPanel.add(lastNameField, gbc);

        // Third row
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        inputPanel.add(new JLabel("Email:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        inputPanel.add(emailField, gbc);

        // Fourth row
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        inputPanel.add(new JLabel("Telefon:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        inputPanel.add(phoneField, gbc);

        // Show dialog
        int result = JOptionPane.showConfirmDialog(this, inputPanel,
                "Shto Klient të ri", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            // Validate fields
            if (firstNameField.getText().trim().isEmpty() ||
                    lastNameField.getText().trim().isEmpty() ||
                    emailField.getText().trim().isEmpty() ||
                    phoneField.getText().trim().isEmpty()) {

                JOptionPane.showMessageDialog(this,
                        "Ju lutem plotësoni të gjitha fushat!",
                        "Gabim Validimi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Create a Client object instead of passing Strings directly
            Client client = new Client();
            client.setFirstName(firstNameField.getText().trim());
            client.setLastName(lastNameField.getText().trim());
            client.setEmail(emailField.getText().trim());
            client.setPhone(phoneField.getText().trim());

            try {
                // Pass the Client object to addClient method
                int generatedId = clientDAO.addClient(client);

                if (generatedId > 0) {
                    JOptionPane.showMessageDialog(this,
                            "Klienti u shtua me sukses! ID e re: " + generatedId,
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    loadClients(); // Reload the table
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Klienti nuk u shtua. ID e re nuk u gjenerua.",
                            "Gabim", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Gabim gjatë shtimit të klientit: " + ex.getMessage(),
                        "Gabim", JOptionPane.ERROR_MESSAGE);
            }
        }
    }





    private void editClient(ActionEvent e) {
        int selectedRow = clientTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Ju lutem zgjidhni një klient për ta modifikuar.",
                    "Gabim", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Get client data from selected row
        int clientId = (int) tableModel.getValueAt(selectedRow, 0);
        String firstName = (String) tableModel.getValueAt(selectedRow, 1);
        String lastName = (String) tableModel.getValueAt(selectedRow, 2);
        String email = (String) tableModel.getValueAt(selectedRow, 3);
        String phone = (String) tableModel.getValueAt(selectedRow, 4);

        // Create edit dialog with pre-filled fields
        JTextField firstNameField = new JTextField(firstName, 15);
        JTextField lastNameField = new JTextField(lastName, 15);
        JTextField emailField = new JTextField(email, 15);
        JTextField phoneField = new JTextField(phone, 15);

        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // ID row (read-only)
        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(new JLabel("ID:"), gbc);

        JTextField idField = new JTextField(String.valueOf(clientId), 5);
        idField.setEditable(false);
        idField.setBackground(Color.LIGHT_GRAY);
        gbc.gridx = 1;
        inputPanel.add(idField, gbc);

        // First name row
        gbc.gridx = 0;
        gbc.gridy = 1;
        inputPanel.add(new JLabel("Emri:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        inputPanel.add(firstNameField, gbc);

        // Last name row
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        inputPanel.add(new JLabel("Mbiemri:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        inputPanel.add(lastNameField, gbc);

        // Email row
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        inputPanel.add(new JLabel("Email:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        inputPanel.add(emailField, gbc);

        // Phone row
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        inputPanel.add(new JLabel("Telefon:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        inputPanel.add(phoneField, gbc);

        // Show dialog
        int result = JOptionPane.showConfirmDialog(this, inputPanel,
                "Modifiko Klientin", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            // Validate fields
            if (firstNameField.getText().trim().isEmpty() ||
                    lastNameField.getText().trim().isEmpty() ||
                    emailField.getText().trim().isEmpty() ||
                    phoneField.getText().trim().isEmpty()) {

                JOptionPane.showMessageDialog(this,
                        "Ju lutem plotësoni të gjitha fushat!",
                        "Gabim Validimi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                Client client = new Client();
                client.setId(clientId);
                client.setFirstName(firstNameField.getText().trim());
                client.setLastName(lastNameField.getText().trim());
                client.setEmail(emailField.getText().trim());
                client.setPhone(phoneField.getText().trim());

                boolean updated = clientDAO.updateClient(client);
                if (updated) {
                    JOptionPane.showMessageDialog(this,
                            "Klienti u përditësua me sukses!",
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    loadClients(); // Reload the table
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Klienti nuk u përditësua.",
                            "Gabim", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Gabim gjatë përditësimit të klientit: " + ex.getMessage(),
                        "Gabim", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }

    private void deleteClient(ActionEvent e) {
        int selectedRow = clientTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Ju lutem zgjidhni një klient për ta fshirë.",
                    "Gabim", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Get client data from selected row
        int clientId = (int) tableModel.getValueAt(selectedRow, 0);
        String firstName = (String) tableModel.getValueAt(selectedRow, 1);
        String lastName = (String) tableModel.getValueAt(selectedRow, 2);

        // Confirm deletion
        int confirm = JOptionPane.showConfirmDialog(this,
                "A jeni i sigurt që dëshironi të fshini klientin: " + firstName + " " + lastName + "?",
                "Konfirmo Fshirjen", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean deleted = clientDAO.deleteClient(clientId);
                if (deleted) {
                    JOptionPane.showMessageDialog(this,
                            "Klienti u fshi me sukses!",
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    loadClients(); // Reload the table
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Klienti nuk u fshi. Mund të ekzistojnë të dhëna të lidhura me të.",
                            "Gabim", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Gabim gjatë fshirjes së klientit: " + ex.getMessage(),
                        "Gabim", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }
}