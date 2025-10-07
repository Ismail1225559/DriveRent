import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.List;

public class VehicleManagementPanel extends JPanel {
    private JTable vehicleTable;
    private DefaultTableModel tableModel;
    private VehicleDAO vehicleDAO;

    public VehicleManagementPanel() {
        vehicleDAO = new VehicleDAO();
        setLayout(new BorderLayout());

        // Create table model with column names
        String[] columnNames = {"ID", "Model", "Year", "VIN", "Color", "Mileage", "Status", "Price Per Day"};
        tableModel = new DefaultTableModel(columnNames, 0);
        vehicleTable = new JTable(tableModel);

        // Scrollable table
        JScrollPane scrollPane = new JScrollPane(vehicleTable);
        add(scrollPane, BorderLayout.CENTER);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Vehicle");
        JButton editButton = new JButton("Edit Vehicle");
        JButton deleteButton = new JButton("Delete Vehicle");
        JButton refreshButton = new JButton("Refresh");

        // Add maintenance buttons
        JButton maintenanceButton = new JButton("Send to Maintenance");
        JButton completeMaintenanceButton = new JButton("Complete Maintenance");

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(maintenanceButton);
        buttonPanel.add(completeMaintenanceButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Add action listeners
        addButton.addActionListener(this::showAddVehicleDialog);
        editButton.addActionListener(this::showEditVehicleDialog);
        deleteButton.addActionListener(this::deleteVehicle);
        refreshButton.addActionListener(e -> loadVehicles());
        maintenanceButton.addActionListener(this::sendToMaintenance);
        completeMaintenanceButton.addActionListener(this::completeMaintenance);

        // Load vehicles when panel is created
        loadVehicles();
    }

    private void loadVehicles() {
        tableModel.setRowCount(0);
        try {
            List<Vehicle> vehicles = vehicleDAO.getAllVehicles();
            for (Vehicle vehicle : vehicles) {
                Object[] row = {
                        vehicle.getId(),
                        vehicle.getModel(),
                        vehicle.getYear(),
                        vehicle.getVin(),
                        vehicle.getColor(),
                        vehicle.getMileage(),
                        vehicle.getStatus(),
                        vehicle.getPricePerDay()
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading vehicles: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void sendToMaintenance(ActionEvent e) {
        int selectedRow = vehicleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a vehicle to send to maintenance");
            return;
        }

        int vehicleId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String vehicleModel = (String) tableModel.getValueAt(selectedRow, 1);
        String currentStatus = (String) tableModel.getValueAt(selectedRow, 6);

        if ("maintenance".equalsIgnoreCase(currentStatus)) {
            JOptionPane.showMessageDialog(this, "This vehicle is already in maintenance");
            return;
        }

        if ("rented".equalsIgnoreCase(currentStatus)) {
            JOptionPane.showMessageDialog(this,
                    "This vehicle is currently rented and cannot be sent to maintenance");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to send " + vehicleModel + " to maintenance?",
                "Confirm Maintenance", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                vehicleDAO.updateVehicleStatus(vehicleId, "maintenance");
                JOptionPane.showMessageDialog(this, "Vehicle sent to maintenance successfully!");
                loadVehicles();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error updating vehicle status: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }

    private void completeMaintenance(ActionEvent e) {
        int selectedRow = vehicleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a vehicle to complete maintenance");
            return;
        }

        int vehicleId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String vehicleModel = (String) tableModel.getValueAt(selectedRow, 1);
        String currentStatus = (String) tableModel.getValueAt(selectedRow, 6);

        if (!"maintenance".equalsIgnoreCase(currentStatus)) {
            JOptionPane.showMessageDialog(this, "Only vehicles in maintenance can be completed");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Has maintenance been completed for " + vehicleModel + "?",
                "Confirm Maintenance Completion", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                vehicleDAO.updateVehicleStatus(vehicleId, "available");
                JOptionPane.showMessageDialog(this, "Vehicle maintenance completed successfully!");
                loadVehicles();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error updating vehicle status: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }

    private void showAddVehicleDialog(ActionEvent e) {
        JTextField modelField = new JTextField();
        JTextField yearField = new JTextField();
        JTextField vinField = new JTextField();
        JTextField colorField = new JTextField();
        JTextField mileageField = new JTextField();
        JTextField pricePerDayField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.add(new JLabel("Model:"));
        panel.add(modelField);
        panel.add(new JLabel("Year:"));
        panel.add(yearField);
        panel.add(new JLabel("VIN:"));
        panel.add(vinField);
        panel.add(new JLabel("Color:"));
        panel.add(colorField);
        panel.add(new JLabel("Mileage:"));
        panel.add(mileageField);
        panel.add(new JLabel("Price Per Day:"));
        panel.add(pricePerDayField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Vehicle",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                Vehicle vehicle = new Vehicle();
                vehicle.setModel(modelField.getText());
                vehicle.setYear(Integer.parseInt(yearField.getText()));
                vehicle.setVin(vinField.getText());
                vehicle.setColor(colorField.getText());
                vehicle.setMileage(Integer.parseInt(mileageField.getText()));
                vehicle.setStatus("available");
                vehicle.setPricePerDay(Double.parseDouble(pricePerDayField.getText()));

                vehicleDAO.addVehicle(vehicle);
                loadVehicles();
                JOptionPane.showMessageDialog(this, "Vehicle added successfully.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEditVehicleDialog(ActionEvent e) {
        int selectedRow = vehicleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a vehicle to edit.");
            return;
        }

        int vehicleId = (Integer) tableModel.getValueAt(selectedRow, 0);

        JTextField modelField = new JTextField((String) tableModel.getValueAt(selectedRow, 1));
        JTextField yearField = new JTextField(String.valueOf(tableModel.getValueAt(selectedRow, 2)));
        JTextField vinField = new JTextField((String) tableModel.getValueAt(selectedRow, 3));
        JTextField colorField = new JTextField((String) tableModel.getValueAt(selectedRow, 4));
        JTextField mileageField = new JTextField(String.valueOf(tableModel.getValueAt(selectedRow, 5)));
        JTextField pricePerDayField = new JTextField(String.valueOf(tableModel.getValueAt(selectedRow, 7)));

        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.add(new JLabel("Model:"));
        panel.add(modelField);
        panel.add(new JLabel("Year:"));
        panel.add(yearField);
        panel.add(new JLabel("VIN:"));
        panel.add(vinField);
        panel.add(new JLabel("Color:"));
        panel.add(colorField);
        panel.add(new JLabel("Mileage:"));
        panel.add(mileageField);
        panel.add(new JLabel("Price Per Day:"));
        panel.add(pricePerDayField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Vehicle",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                Vehicle vehicle = new Vehicle();
                vehicle.setId(vehicleId);
                vehicle.setModel(modelField.getText());
                vehicle.setYear(Integer.parseInt(yearField.getText()));
                vehicle.setVin(vinField.getText());
                vehicle.setColor(colorField.getText());
                vehicle.setMileage(Integer.parseInt(mileageField.getText()));
                vehicle.setStatus((String) tableModel.getValueAt(selectedRow, 6));
                vehicle.setPricePerDay(Double.parseDouble(pricePerDayField.getText()));

                vehicleDAO.updateVehicle(vehicle);
                loadVehicles();
                JOptionPane.showMessageDialog(this, "Vehicle updated successfully.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteVehicle(ActionEvent e) {
        int selectedRow = vehicleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a vehicle to delete.");
            return;
        }

        int vehicleId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String vehicleModel = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete vehicle: " + vehicleModel + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                vehicleDAO.deleteVehicle(vehicleId);
                loadVehicles();
                JOptionPane.showMessageDialog(this, "Vehicle deleted successfully.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
