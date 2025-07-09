package ca.streeteats.innovators.smartfoodtrucktracker.models;


import java.util.List;

public class Order {
    public enum OrderStatus {
        PREPARING("Preparing", "#FFA500"),
        READY("Ready", "#4CAF50"),
        DELIVERED("Delivered", "#1D503A"),
        CANCELLED("Cancelled", "#F44336");

        private final String displayName;
        private final String colorHex;

        OrderStatus(String displayName, String colorHex) {
            this.displayName = displayName;
            this.colorHex = colorHex;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getColorHex() {
            return colorHex;
        }
    }

    private String orderNumber;
    private String truckName;
    private String orderDate;
    private OrderStatus status;
    private List<OrderItem> items;
    private double totalPrice;

    public Order(String orderNumber, String truckName, String orderDate,
                 OrderStatus status, List<OrderItem> items, double totalPrice) {
        this.orderNumber = orderNumber;
        this.truckName = truckName;
        this.orderDate = orderDate;
        this.status = status;
        this.items = items;
        this.totalPrice = totalPrice;
    }

    // Getters
    public String getOrderNumber() { return orderNumber; }
    public String getTruckName() { return truckName; }
    public String getOrderDate() { return orderDate; }
    public OrderStatus getStatus() { return status; }
    public List<OrderItem> getItems() { return items; }
    public double getTotalPrice() { return totalPrice; }
}