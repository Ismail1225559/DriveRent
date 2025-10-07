public class Vehicle {
    private int id;
    private String model;
    private int year;
    private String vin;
    private String color;
    private int mileage;
    private String status;
    private double pricePerDay;

    public Vehicle() {}

    public Vehicle(String model, int year, String vin, String color, int mileage, String status, double pricePerDay) {
        this.model = model;
        this.year = year;
        this.vin = vin;
        this.color = color;
        this.mileage = mileage;
        this.status = status;
        this.pricePerDay = pricePerDay;
    }

    public Vehicle(int id, String model, int year, String vin, String color, int mileage, String status, double pricePerDay) {
        this(model, year, vin, color, mileage, status, pricePerDay);
        this.id = id;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public String getVin() { return vin; }
    public void setVin(String vin) { this.vin = vin; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public int getMileage() { return mileage; }
    public void setMileage(int mileage) { this.mileage = mileage; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public double getPricePerDay() { return pricePerDay; }
    public void setPricePerDay(double pricePerDay) { this.pricePerDay = pricePerDay; }

    @Override
    public String toString() {
        return "Vehicle [id=" + id + ", model=" + model + ", year=" + year + ", status=" + status + ", price=" + pricePerDay + "]";
    }
}
