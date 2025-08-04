package ca.streeteats.innovators.smartfoodtrucktracker.models;

import java.util.List;

public class OrderModel {
    private String customerName;
    private String truckName;
    private List<String> items;
    private double total;
    private String timestamp;

    public OrderModel() {
        // Firestore needs empty constructor
    }

    public OrderModel(String customerName, String truckName, List<String> items, double total, String timestamp) {
        this.customerName = customerName;
        this.truckName = truckName;
        this.items = items;
        this.total = total;
        this.timestamp = timestamp;
    }

    public String getCustomerName() { return customerName; }
    public String getTruckName() { return truckName; }
    public List<String> getItems() { return items; }
    public double getTotal() { return total; }
    public String getTimestamp() { return timestamp; }
}
