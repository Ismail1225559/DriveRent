import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    // Get client by ID
    public Client getClientById(int clientId) throws SQLException {
        Client client = null;
        String sql = "SELECT * FROM clients WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, clientId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    client = new Client();
                    client.setId(rs.getInt("id"));
                    client.setFirstName(rs.getString("first_name"));
                    client.setLastName(rs.getString("last_name"));
                    client.setEmail(rs.getString("email"));
                    client.setPhone(rs.getString("phone"));
                }
            }
        }

        return client;
    }

    // Get all clients
    public List<Client> getAllClients() throws SQLException {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients ORDER BY last_name, first_name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Client client = new Client();
                client.setId(rs.getInt("id"));
                client.setFirstName(rs.getString("first_name"));
                client.setLastName(rs.getString("last_name"));
                client.setEmail(rs.getString("email"));
                client.setPhone(rs.getString("phone"));

                clients.add(client);
            }
        }

        return clients;
    }

    // Add a new client
    // In ClientDAO class
    public int addClient(String firstName, String lastName, String email, String phone) throws SQLException {
        String sql = "INSERT INTO clients (first_name, last_name, email, phone) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setString(3, email);
            stmt.setString(4, phone);

            stmt.executeUpdate();

            // You can fetch the generated ID and set it on a Client object if necessary
        }
        return 0;
    }
    public int addClient(Client client) throws SQLException {
        String sql = "INSERT INTO clients (first_name, last_name, email, phone) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, client.getFirstName());
            stmt.setString(2, client.getLastName());
            stmt.setString(3, client.getEmail());
            stmt.setString(4, client.getPhone());

            int rowsAffected = stmt.executeUpdate();

            // Check if rows were affected and retrieve the generated ID
            if (rowsAffected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1); // Return the generated client ID
                    }
                }
            }
        }
        return -1; // If insertion failed or no ID was generated
    }



    // Update a client
    public boolean updateClient(Client client) throws SQLException {
        String sql = "UPDATE clients SET first_name = ?, last_name = ?, email = ?, " +
                "phone = ?, address = ?, license_number = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, client.getFirstName());
            stmt.setString(2, client.getLastName());
            stmt.setString(3, client.getEmail());
            stmt.setString(4, client.getPhone());
            stmt.setInt(7, client.getId());

            stmt.executeUpdate();
        }
        return true;  // Return true if update is successful
    }

    // Delete a client
    public boolean deleteClient(int clientId) throws SQLException {
        // First check if client has active rentals
        String checkSql = "SELECT COUNT(*) FROM rentals WHERE client_id = ? AND status = 'active'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setInt(1, clientId);

            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new SQLException("Client has active rentals! Cannot delete.");
                }
            }

            // If no active rentals, delete the client
            String deleteSql = "DELETE FROM clients WHERE id = ?";
            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                deleteStmt.setInt(1, clientId);
                deleteStmt.executeUpdate();
            }
        }
        return true;  // Return true if client is deleted successfully
    }
    // In ClientDAO class
    public int getActiveClientsCount() throws SQLException {
        String sql = "SELECT COUNT(DISTINCT client_id) FROM rentals WHERE status = 'active'";  // Assuming 'active' is the rental status
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);  // Return the count of active clients
            }
        }
        return 0;
    }


}
