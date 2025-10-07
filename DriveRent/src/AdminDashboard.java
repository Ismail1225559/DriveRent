import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class AdminDashboard extends JFrame {
    private final JPanel contentPanel;
    private final JPanel sidebar;
    private final JButton backButton;
    private final JPanel welcomePanel;
    private VehicleDAO vehicleDAO;
    private RentalDAO rentalDAO;
    private ClientDAO clientDAO;

    public AdminDashboard() {
        vehicleDAO = new VehicleDAO();
        rentalDAO = new RentalDAO();
        clientDAO = new ClientDAO();

        setTitle("DriveRent - Admin Dashboard");
        setSize(1024, 768);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Layout
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Sidebar
        sidebar = new JPanel(new GridLayout(0, 1, 5, 5));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        sidebar.setPreferredSize(new Dimension(200, getHeight()));

        String[] menuItems = {"Flota", "Klientët", "Qirat", "Shkyçu"};
        for (String item : menuItems) {
            JButton button = new JButton(item);
            button.addActionListener(e -> handleMenuClick(item));
            sidebar.add(button);
        }

        // Create welcome panel (main dashboard)
        welcomePanel = createWelcomePanel();

        // Content Panel with header
        JPanel centerPanel = new JPanel(new BorderLayout());

        // Header panel with back button
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        backButton = new JButton("Kthehu në kryefaqe");
        backButton.addActionListener(e -> showWelcomePanel());
        backButton.setVisible(false); // Hide initially

        headerPanel.add(backButton, BorderLayout.WEST);

        // Content area
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.add(welcomePanel, BorderLayout.CENTER);

        centerPanel.add(headerPanel, BorderLayout.NORTH);
        centerPanel.add(contentPanel, BorderLayout.CENTER);

        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private JPanel createWelcomePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel welcomeLabel = new JLabel("Mirësevini në DriveRent Admin Dashboard", JLabel.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        panel.add(welcomeLabel, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        // Fetch real-time values for vehicle and rental counts
        String vehicleCount = getVehicleCount();
        String availableVehicleCount = getAvailableVehicleCount();
        String activeClientCount = getActiveClientCount();
        String rentalCount = getRentalCount();

        // Add some dashboard stats (dynamically populated)
        addStatCard(statsPanel, "Automjete Total", vehicleCount);
        addStatCard(statsPanel, "Automjete të Disponueshme", availableVehicleCount);
        addStatCard(statsPanel, "Klientë Aktivë", activeClientCount);
        addStatCard(statsPanel, "Qira Aktive", rentalCount);

        panel.add(statsPanel, BorderLayout.CENTER);

        return panel;
    }

    private void addStatCard(JPanel container, String title, String value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 36));
        valueLabel.setHorizontalAlignment(JLabel.CENTER);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        container.add(card);
    }

    private String getVehicleCount() {
        try {
            // Get total number of vehicles from the database
            return String.valueOf(vehicleDAO.getAllVehicles().size()); // or a method to get the count directly
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error";  // Return error if query fails
        }
    }

    private String getAvailableVehicleCount() {
        try {
            // Get count of available vehicles (those not rented)
            return String.valueOf(vehicleDAO.getAvailableVehiclesCount()); // Replace with actual method
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error";  // Return error if query fails
        }
    }

    private String getActiveClientCount() {
        try {
            // Get count of active clients (those with at least one active rental)
            return String.valueOf(clientDAO.getActiveClientsCount()); // Replace with actual method
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error";  // Return error if query fails
        }
    }

    private String getRentalCount() {
        try {
            // Get total number of rentals from the database
            return String.valueOf(rentalDAO.getAllRentals().size()); // or a method to get the count directly
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error";  // Return error if query fails
        }
    }

    private void handleMenuClick(String menuItem) {
        // Ndrysho panelin bazuar në zgjedhjen e menu
        if (menuItem.equals("Flota")) {
            showVehicleManagement();
        } else if (menuItem.equals("Klientët")) {
            showClientManagement();
        } else if (menuItem.equals("Qirat")) {
            showRentalManagement();
        } else if (menuItem.equals("Shkyçu")) {
            logout();
        }
    }

    private void showWelcomePanel() {
        updateContentPanel(welcomePanel);
        backButton.setVisible(false);
    }

    private void showVehicleManagement() {
        // Shfaq tabelën e automjeteve dhe butonat CRUD
        JPanel panel = new VehicleManagementPanel();
        updateContentPanel(panel);
        backButton.setVisible(true);
    }

    private void showClientManagement() {
        // Shfaq tabelën e klientëve
        JPanel panel = new ClientManagementPanel();
        updateContentPanel(panel);
        backButton.setVisible(true);
    }

    private void showRentalManagement() {
        // Use our new RentalManagementPanel
        JPanel panel = new RentalManagementPanel();
        updateContentPanel(panel);
        backButton.setVisible(true);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "A jeni i sigurt që dëshironi të dilni?",
                "Konfirmo daljen", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginWindow().setVisible(true);
        }
    }

    private void updateContentPanel(JPanel newPanel) {
        contentPanel.removeAll();
        contentPanel.add(newPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
}
