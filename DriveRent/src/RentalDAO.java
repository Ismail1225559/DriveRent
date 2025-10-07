import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RentalDAO {
    // Create a rental (with transaction)
    public void createRental(int clientId, int vehicleId, Date startDate, Date endDate, double price) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // Check if vehicle is available
            String checkSql = "SELECT status FROM vehicles WHERE id = ? FOR UPDATE";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, vehicleId);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && !rs.getString("status").equals("available")) {
                    throw new SQLException("Automjeti nuk është i disponueshëm!");
                }
            }

            // Add the rental
            String insertSql = "INSERT INTO rentals (client_id, vehicle_id, start_date, end_date, total_price, status) VALUES (?, ?, ?, ?, ?, 'active')";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setInt(1, clientId);
                insertStmt.setInt(2, vehicleId);
                insertStmt.setDate(3, startDate);
                insertStmt.setDate(4, endDate);
                insertStmt.setDouble(5, price);
                insertStmt.executeUpdate();
            }

            // Update vehicle status
            String updateSql = "UPDATE vehicles SET status = 'rented' WHERE id = ?";
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setInt(1, vehicleId);
                updateStmt.executeUpdate();
            }

            conn.commit(); // Complete transaction
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    // Complete a rental (with transaction)
    public void completeRental(int rentalId) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // Get vehicle ID from rental
            int vehicleId = 0;
            String getRentalSql = "SELECT vehicle_id FROM rentals WHERE id = ? AND status = 'active'";
            try (PreparedStatement stmt = conn.prepareStatement(getRentalSql)) {
                stmt.setInt(1, rentalId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    vehicleId = rs.getInt("vehicle_id");
                } else {
                    throw new SQLException("Qira nuk u gjet ose nuk është aktive!");
                }
            }

            // Update rental status
            String updateRentalSql = "UPDATE rentals SET status = 'completed' WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(updateRentalSql)) {
                stmt.setInt(1, rentalId);
                stmt.executeUpdate();
            }

            // Update vehicle status back to available
            String updateVehicleSql = "UPDATE vehicles SET status = 'available' WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(updateVehicleSql)) {
                stmt.setInt(1, vehicleId);
                stmt.executeUpdate();
            }

            conn.commit(); // Complete transaction
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    // Get all rentals with client and vehicle information
    public List<Rental> getAllRentals() throws SQLException {
        List<Rental> rentals = new ArrayList<>();

        String sql = "SELECT r.*, " +
                "CONCAT(c.first_name, ' ', c.last_name) AS client_name, " +
                "v.model AS vehicle_model " +
                "FROM rentals r " +
                "JOIN clients c ON r.client_id = c.id " +
                "JOIN vehicles v ON r.vehicle_id = v.id " +
                "ORDER BY r.start_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Rental rental = new Rental();
                rental.setId(rs.getInt("id"));
                rental.setClientId(rs.getInt("client_id"));
                rental.setVehicleId(rs.getInt("vehicle_id"));
                rental.setStartDate(rs.getDate("start_date"));
                rental.setEndDate(rs.getDate("end_date"));
                rental.setTotalPrice(rs.getDouble("total_price"));
                rental.setStatus(rs.getString("status"));
                rental.setClientName(rs.getString("client_name"));
                rental.setVehicleModel(rs.getString("vehicle_model"));

                rentals.add(rental);
            }
        }

        return rentals;
    }
    public void deleteRental(int rentalId) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // Get vehicle ID from rental
            int vehicleId = 0;
            String getRentalSql = "SELECT vehicle_id FROM rentals WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(getRentalSql)) {
                stmt.setInt(1, rentalId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    vehicleId = rs.getInt("vehicle_id");
                } else {
                    throw new SQLException("Qira nuk u gjet!");
                }
            }

            // Delete the rental
            String deleteRentalSql = "DELETE FROM rentals WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteRentalSql)) {
                stmt.setInt(1, rentalId);
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected == 0) {
                    throw new SQLException("Fshirja e qirasë dështoi!");
                }
            }

            // Update vehicle status back to available
            String updateVehicleSql = "UPDATE vehicles SET status = 'available' WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(updateVehicleSql)) {
                stmt.setInt(1, vehicleId);
                stmt.executeUpdate();
            }

            conn.commit(); // Complete transaction
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    // Get rental by ID
    public Rental getRentalById(int rentalId) throws SQLException {
        Rental rental = null;

        String sql = "SELECT r.*, " +
                "CONCAT(c.first_name, ' ', c.last_name) AS client_name, " +
                "v.model AS vehicle_model " +
                "FROM rentals r " +
                "JOIN clients c ON r.client_id = c.id " +
                "JOIN vehicles v ON r.vehicle_id = v.id " +
                "WHERE r.id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, rentalId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    rental = new Rental();
                    rental.setId(rs.getInt("id"));
                    rental.setClientId(rs.getInt("client_id"));
                    rental.setVehicleId(rs.getInt("vehicle_id"));
                    rental.setStartDate(rs.getDate("start_date"));
                    rental.setEndDate(rs.getDate("end_date"));
                    rental.setTotalPrice(rs.getDouble("total_price"));
                    rental.setStatus(rs.getString("status"));
                    rental.setClientName(rs.getString("client_name"));
                    rental.setVehicleModel(rs.getString("vehicle_model"));
                }
            }
        }

        return rental;
    }
}