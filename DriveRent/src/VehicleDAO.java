import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO {

    public Vehicle getVehicleById(int id) throws SQLException {
        String sql = "SELECT * FROM vehicles WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return extractVehicleFromResultSet(rs);
                }
            }
        }
        return null;
    }

    public void addVehicle(Vehicle vehicle) throws SQLException {
        String sql = "INSERT INTO vehicles (model, year, vin, color, mileage, status, price_per_day) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            setVehicleParams(stmt, vehicle);
            stmt.executeUpdate();
        }
    }

    public List<Vehicle> getAllVehicles() throws SQLException {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM vehicles";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                vehicles.add(extractVehicleFromResultSet(rs));
            }
        }
        return vehicles;
    }

    public void updateVehicleStatus(int vehicleId, String newStatus) throws SQLException {
        String sql = "UPDATE vehicles SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newStatus);
            stmt.setInt(2, vehicleId);
            stmt.executeUpdate();
        }
    }

    public void deleteVehicle(int vehicleId) throws SQLException {
        // Check if vehicle is rented before deleting
        String checkSql = "SELECT COUNT(*) FROM rentals WHERE vehicle_id = ? AND status = 'active'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setInt(1, vehicleId);

            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new SQLException("Vehicle is currently rented! Cannot delete.");
                }
            }

            // If no active rentals, delete the vehicle
            String deleteSql = "DELETE FROM vehicles WHERE id = ?";
            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                deleteStmt.setInt(1, vehicleId);
                deleteStmt.executeUpdate();
            }
        }
    }

    public void updateVehicle(Vehicle vehicle) throws SQLException {
        String sql = "UPDATE vehicles SET model = ?, year = ?, vin = ?, color = ?, mileage = ?, status = ?, price_per_day = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            setVehicleParams(stmt, vehicle);
            stmt.setInt(8, vehicle.getId());
            stmt.executeUpdate();
        }
    }

    private Vehicle extractVehicleFromResultSet(ResultSet rs) throws SQLException {
        Vehicle vehicle = new Vehicle();
        vehicle.setId(rs.getInt("id"));
        vehicle.setModel(rs.getString("model"));
        vehicle.setYear(rs.getInt("year"));
        vehicle.setVin(rs.getString("vin"));
        vehicle.setColor(rs.getString("color"));
        vehicle.setMileage(rs.getInt("mileage"));
        vehicle.setStatus(rs.getString("status"));
        vehicle.setPricePerDay(rs.getDouble("price_per_day"));
        return vehicle;
    }

    private void setVehicleParams(PreparedStatement stmt, Vehicle vehicle) throws SQLException {
        stmt.setString(1, vehicle.getModel());
        stmt.setInt(2, vehicle.getYear());
        stmt.setString(3, vehicle.getVin());
        stmt.setString(4, vehicle.getColor());
        stmt.setInt(5, vehicle.getMileage());
        stmt.setString(6, vehicle.getStatus());
        stmt.setDouble(7, vehicle.getPricePerDay());
    }
    // In VehicleDAO class
    public int getAvailableVehiclesCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM vehicles WHERE status != 'rented'";  // Assuming 'rented' is the status when a vehicle is not available
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);  // Return the count of available vehicles
            }
        }
        return 0;
    }

}
