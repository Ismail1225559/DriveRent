import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class RentalManagementPanel extends JPanel {
    private final JTable rentalTable;
    private final DefaultTableModel tableModel;
    private final RentalDAO rentalDAO;
    private final VehicleDAO vehicleDAO;
    private final ClientDAO clientDAO;

    // Price per day (could be moved to vehicle class or a pricing table)
    private static final double BASE_PRICE_PER_DAY = 25.0;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public RentalManagementPanel() {
        rentalDAO = new RentalDAO();
        vehicleDAO = new VehicleDAO();
        clientDAO = new ClientDAO(); // Assumes you have a ClientDAO class

        setLayout(new BorderLayout());

        // Create the table model with column names
        String[] columnNames = {"ID", "Klienti", "Automjeti", "Data e Fillimit", "Data e Mbarimit", "Cmimi Total", "Statusi"};
        tableModel = new DefaultTableModel(columnNames, 0);
        rentalTable = new JTable(tableModel);

        // Scrollable table
        JScrollPane scrollPane = new JScrollPane(rentalTable);
        add(scrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addRentalBtn = new JButton("Qira e Re");
        JButton completeRentalBtn = new JButton("Përfundo Qiranë");
        JButton deleteRentalBtn = new JButton("Fshi Qiranë");
        buttonPanel.add(deleteRentalBtn);
        JButton refreshBtn = new JButton("Rifresko");

        buttonPanel.add(addRentalBtn);
        buttonPanel.add(completeRentalBtn);
        buttonPanel.add(refreshBtn);

        add(buttonPanel, BorderLayout.SOUTH);

        // Add action listeners
        addRentalBtn.addActionListener(this::showAddRentalDialog);
        completeRentalBtn.addActionListener(this::completeRental);
        refreshBtn.addActionListener(e -> loadRentals());
        deleteRentalBtn.addActionListener(this::deleteRental);

        // Load rentals when panel is created
        loadRentals();
    }
    private void deleteRental(ActionEvent e) {
        int selectedRow = rentalTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Ju lutem zgjidhni një qira për ta fshirë.");
            return;
        }

        int rentalId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String clientName = (String) tableModel.getValueAt(selectedRow, 1);
        String vehicleModel = (String) tableModel.getValueAt(selectedRow, 2);
        String status = (String) tableModel.getValueAt(selectedRow, 6);

        // Modified logic for completed rentals
        String confirmMessage = "A jeni i sigurt që dëshironi të fshini qiranë e " + clientName +
                " për automjetin " + vehicleModel + "?";

        // Special confirmation for completed rentals
        if ("completed".equals(status)) {
            confirmMessage = "Kjo qira është e përfunduar. A jeni i sigurt që dëshironi ta fshini?";
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                confirmMessage,
                "Konfirmo Fshirjen", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                rentalDAO.deleteRental(rentalId);
                JOptionPane.showMessageDialog(this, "Qira u fshi me sukses!");
                loadRentals();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Gabim gjatë fshirjes së qirasë: " + ex.getMessage(),
                        "Gabim", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }

    private void loadRentals() {
        // Clear the table
        tableModel.setRowCount(0);

        try {
            // You'll need to implement getAllRentals() in your RentalDAO
            List<Rental> rentals = rentalDAO.getAllRentals();
            for (Rental rental : rentals) {
                Object[] row = {
                        rental.getId(),
                        rental.getClientName(),
                        rental.getVehicleModel(),
                        rental.getStartDate(),
                        rental.getEndDate(),
                        rental.getTotalPrice(),
                        rental.getStatus()

                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gabim gjatë ngarkimit të qirave: " + e.getMessage(),
                    "Gabim", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void showAddRentalDialog(ActionEvent e) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Shto Qira të Re", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Client selection
        JComboBox<ClientItem> clientCombo = new JComboBox<>();
        try {
            List<Client> clients = clientDAO.getAllClients();
            for (Client client : clients) {
                clientCombo.addItem(new ClientItem(client));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gabim gjatë leximit të klientëve: " + ex.getMessage());
        }

        // Vehicle selection (only available vehicles)
        JComboBox<VehicleItem> vehicleCombo = new JComboBox<>();
        try {
            List<Vehicle> vehicles = vehicleDAO.getAllVehicles();
            for (Vehicle vehicle : vehicles) {
                if ("available".equals(vehicle.getStatus())) {
                    vehicleCombo.addItem(new VehicleItem(vehicle));
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gabim gjatë leximit të automjeteve: " + ex.getMessage());
        }

        // Date fields - using text fields with format instructions
        JTextField startDateField = new JTextField(LocalDate.now().format(DATE_FORMATTER), 10);
        JTextField endDateField = new JTextField(LocalDate.now().plusDays(1).format(DATE_FORMATTER), 10);

        // Date format helper labels
        JLabel startDateFormatLabel = new JLabel("(YYYY-MM-DD)");
        startDateFormatLabel.setFont(new Font("Arial", Font.ITALIC, 10));

        JLabel endDateFormatLabel = new JLabel("(YYYY-MM-DD)");
        endDateFormatLabel.setFont(new Font("Arial", Font.ITALIC, 10));

        // Price field (calculated based on days)
        JTextField priceField = new JTextField(10);
        priceField.setEditable(false);

        // Days field
        JTextField daysField = new JTextField("1", 5);
        daysField.setEditable(false);

        // Calculate button
        JButton calculateButton = new JButton("Llogarit");
        calculateButton.addActionListener(actionEvent -> {
            try {
                LocalDate startDate = LocalDate.parse(startDateField.getText(), DATE_FORMATTER);
                LocalDate endDate = LocalDate.parse(endDateField.getText(), DATE_FORMATTER);

                if (endDate.isBefore(startDate)) {
                    JOptionPane.showMessageDialog(formPanel, "Data e mbarimit duhet të jetë pas datës së fillimit!");
                    endDateField.setText(startDate.plusDays(1).format(DATE_FORMATTER));
                    endDate = startDate.plusDays(1);
                }

                long days = ChronoUnit.DAYS.between(startDate, endDate);
                if (days == 0) days = 1; // Minimum one day rental

                double dailyRate = BASE_PRICE_PER_DAY; // Remove this default

                if (vehicleCombo.getSelectedItem() != null) {
                    Vehicle vehicle = ((VehicleItem)vehicleCombo.getSelectedItem()).getVehicle();
                    // Use the vehicle's price instead of a fixed value
                    dailyRate = vehicle.getPricePerDay();

                    // If for some reason the price is 0 or not set, use a default
                    if (dailyRate <= 0) {
                        // Fall back to your class-based pricing
                        if (vehicle.getYear() >= 2020) {
                            dailyRate = 35.0;
                        } else {
                            dailyRate = BASE_PRICE_PER_DAY;
                        }
                    }
                }

                double totalPrice = days * dailyRate;

                daysField.setText(String.valueOf(days));
                priceField.setText(String.format("%.2f", totalPrice));
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(formPanel,
                        "Format i gabuar i datës. Ju lutem përdorni formatin YYYY-MM-DD.",
                        "Gabim", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Calculate initial price
        calculateButton.doClick();

        // Add all components to the form
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Klienti:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        formPanel.add(clientCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Automjeti:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        formPanel.add(vehicleCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Data e fillimit:"), gbc);
        gbc.gridx = 1;
        formPanel.add(startDateField, gbc);
        gbc.gridx = 2;
        formPanel.add(startDateFormatLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Data e mbarimit:"), gbc);
        gbc.gridx = 1;
        formPanel.add(endDateField, gbc);
        gbc.gridx = 2;
        formPanel.add(endDateFormatLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel(""), gbc);
        gbc.gridx = 1;
        formPanel.add(calculateButton, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Numri i ditëve:"), gbc);
        gbc.gridx = 1;
        formPanel.add(daysField, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(new JLabel("Çmimi total:"), gbc);
        gbc.gridx = 1;
        formPanel.add(priceField, gbc);

        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Ruaj");
        JButton cancelButton = new JButton("Anulo");

        saveButton.addActionListener(evt -> {
            if (clientCombo.getSelectedItem() == null || vehicleCombo.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(dialog, "Ju lutem zgjidhni një klient dhe një automjet.");
                return;
            }

            if (startDateField.getText().isEmpty() || endDateField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Ju lutem vendosni datat e qirasë.");
                return;
            }

            try {
                LocalDate startDate = LocalDate.parse(startDateField.getText(), DATE_FORMATTER);
                LocalDate endDate = LocalDate.parse(endDateField.getText(), DATE_FORMATTER);

                if (endDate.isBefore(startDate)) {
                    JOptionPane.showMessageDialog(dialog, "Data e mbarimit duhet të jetë pas datës së fillimit!");
                    return;
                }

                int clientId = ((ClientItem) clientCombo.getSelectedItem()).getClient().getId();
                int vehicleId = ((VehicleItem) vehicleCombo.getSelectedItem()).getVehicle().getId();

                Date sqlStartDate = Date.valueOf(startDate);
                Date sqlEndDate = Date.valueOf(endDate);
                double price = Double.parseDouble(priceField.getText());

                rentalDAO.createRental(clientId, vehicleId, sqlStartDate, sqlEndDate, price);
                JOptionPane.showMessageDialog(dialog, "Qira u krijua me sukses!");
                dialog.dispose();
                loadRentals();
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Format i gabuar i datës. Ju lutem përdorni formatin YYYY-MM-DD.",
                        "Gabim", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Gabim gjatë krijimit të qirasë: " + ex.getMessage(),
                        "Gabim", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        cancelButton.addActionListener(evt -> dialog.dispose());

        buttonsPanel.add(saveButton);
        buttonsPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonsPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void completeRental(ActionEvent e) {
        int selectedRow = rentalTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Ju lutem zgjidhni një qira për ta përfunduar.");
            return;
        }

        int rentalId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String clientName = (String) tableModel.getValueAt(selectedRow, 1);
        String vehicleModel = (String) tableModel.getValueAt(selectedRow, 2);

        int confirm = JOptionPane.showConfirmDialog(this,
                "A jeni i sigurt që dëshironi të përfundoni qiranë e " + clientName +
                        " për automjetin " + vehicleModel + "?",
                "Konfirmo Përfundimin", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                rentalDAO.completeRental(rentalId);
                JOptionPane.showMessageDialog(this, "Qira u përfundua me sukses!");
                loadRentals();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Gabim gjatë përfundimit të qirasë: " + ex.getMessage(),
                        "Gabim", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }

    // Helper classes for combo boxes
    private static class ClientItem {
        private final Client client;

        public ClientItem(Client client) {
            this.client = client;
        }

        public Client getClient() {
            return client;
        }

        @Override
        public String toString() {
            return client.getFirstName() + " " + client.getLastName();
        }
    }
    interface SimpleDocumentListener extends javax.swing.event.DocumentListener {
        void update(javax.swing.event.DocumentEvent e);

        @Override
        default void insertUpdate(javax.swing.event.DocumentEvent e) {
            update(e);
        }

        @Override
        default void removeUpdate(javax.swing.event.DocumentEvent e) {
            update(e);
        }

        @Override
        default void changedUpdate(javax.swing.event.DocumentEvent e) {
            update(e);
        }
    }

    private static class VehicleItem {
        private final Vehicle vehicle;

        public VehicleItem(Vehicle vehicle) {
            this.vehicle = vehicle;
        }

        public Vehicle getVehicle() {
            return vehicle;
        }

        @Override
        public String toString() {
            return vehicle.getModel() + " (" + vehicle.getYear() + ")";
        }
    }
}