import java.sql.Date;

public class Rental {
    private int id;
    private int clientId;
    private int vehicleId;
    private Date startDate;
    private Date endDate;
    private double totalPrice;
    private String status;

    private String clientName;
    private String vehicleModel;

    public Rental() {}

    public Rental(int clientId, int vehicleId, Date startDate, Date endDate, double totalPrice) {
        this.clientId = clientId;
        this.vehicleId = vehicleId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalPrice = totalPrice;
        this.status = "active";
    }

    public Rental(int id, int clientId, int vehicleId, Date startDate, Date endDate, double totalPrice, String status) {
        this(clientId, vehicleId, startDate, endDate, totalPrice);
        this.id = id;
        this.status = status;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }
    public Date getStartDate() { return startDate; }
    public void setStartDate(Date startDate) { this.startDate = startDate; }
    public Date getEndDate() { return endDate; }
    public void setEndDate(Date endDate) { this.endDate = endDate; }
    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }
    public String getVehicleModel() { return vehicleModel; }
    public void setVehicleModel(String vehicleModel) { this.vehicleModel = vehicleModel; }

    @Override
    public String toString() {
        return "Rental [id=" + id + ", client=" + clientName + ", vehicle=" + vehicleModel +
                ", startDate=" + startDate + ", status=" + status + "]";
    }
}
