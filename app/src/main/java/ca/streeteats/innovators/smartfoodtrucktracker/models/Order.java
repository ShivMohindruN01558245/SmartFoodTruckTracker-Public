package ca.streeteats.innovators.smartfoodtrucktracker.models;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Order {
    private String orderId;
    private String customerId;
    private String customerName;
    private String customerPhone;
    private String customerEmail;
    private String truckId;
    private String truckName;
    private double totalAmount;
    private String status; // pending, confirmed, preparing, ready, completed, cancelled
    private String paymentMethod;
    private String customerNotes;
    private long orderTime;
    private long estimatedReadyTime;
    private long lastUpdated;
    private List<Map<String, Object>> items;
    private int itemCount;

    // Add OrderStatus enum for backward compatibility
    public enum OrderStatus {
        PENDING("pending"),
        CONFIRMED("confirmed"),
        PREPARING("preparing"),
        READY("ready"),
        DELIVERED("delivered"),
        COMPLETED("completed"),
        CANCELLED("cancelled");

        private final String status;

        OrderStatus(String status) {
            this.status = status;
        }

        public String getStatus() {
            return status;
        }

        @Override
        public String toString() {
            return status;
        }

        // Static method to convert string to enum
        public static OrderStatus fromString(String status) {
            if (status == null) return PENDING;
            switch (status.toLowerCase()) {
                case "pending": return PENDING;
                case "confirmed": return CONFIRMED;
                case "preparing": return PREPARING;
                case "ready": return READY;
                case "delivered": return DELIVERED;
                case "completed": return COMPLETED;
                case "cancelled": return CANCELLED;
                default: return PENDING;
            }
        }
    }

    // Default constructor required for Firestore
    public Order() {}

    // Constructor with OrderStatus enum (for backward compatibility)
    public Order(String orderId, String customerName, String customerPhone, String truckName,
                 OrderStatus status, List<Map<String, Object>> items, double totalAmount) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.truckName = truckName;
        this.status = status.getStatus();
        this.items = items;
        this.totalAmount = totalAmount;
        this.orderTime = System.currentTimeMillis();
    }

    // Additional constructor matching your existing code pattern
    // Order("1234", "Delicious Tacos", "Today, 2:30 PM", OrderStatus, List<OrderItem>, double)
    public Order(String orderId, String truckName, String timeString, OrderStatus status,
                 List items, double totalAmount) {
        this.orderId = orderId;
        this.truckName = truckName;
        this.status = status.getStatus();
        this.totalAmount = totalAmount;
        this.orderTime = System.currentTimeMillis();

        // Convert items to the expected format if needed
        if (items != null) {
            this.items = items;
        }

        // Parse time string or set current time
        // You might want to customize this based on your timeString format
        this.orderTime = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    // Add this method for backward compatibility
    public String getOrderNumber() {
        return orderId;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderId = orderNumber;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName != null ? customerName : "";
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone != null ? customerPhone : "";
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getCustomerEmail() {
        return customerEmail != null ? customerEmail : "";
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getTruckId() {
        return truckId;
    }

    public void setTruckId(String truckId) {
        this.truckId = truckId;
    }

    public String getTruckName() {
        return truckName != null ? truckName : "";
    }

    public void setTruckName(String truckName) {
        this.truckName = truckName;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    // Add getTotalPrice() method for backward compatibility
    public double getTotalPrice() {
        return totalAmount;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalAmount = totalPrice;
    }

    public String getStatus() {
        return status != null ? status : "pending";
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // Add enum-based status methods for backward compatibility
    public OrderStatus getOrderStatus() {
        return OrderStatus.fromString(this.status);
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.status = orderStatus.getStatus();
    }

    public String getPaymentMethod() {
        return paymentMethod != null ? paymentMethod : "";
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getCustomerNotes() {
        return customerNotes != null ? customerNotes : "";
    }

    public void setCustomerNotes(String customerNotes) {
        this.customerNotes = customerNotes;
    }

    public long getOrderTime() {
        return orderTime;
    }

    public void setOrderTime(long orderTime) {
        this.orderTime = orderTime;
    }

    public long getEstimatedReadyTime() {
        return estimatedReadyTime;
    }

    public void setEstimatedReadyTime(long estimatedReadyTime) {
        this.estimatedReadyTime = estimatedReadyTime;
    }

    public long getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(long lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public List<Map<String, Object>> getItems() {
        return items;
    }

    public void setItems(List<Map<String, Object>> items) {
        this.items = items;
    }

    // Add method for backward compatibility with OrderItem objects
    public List<OrderItem> getOrderItems() {
        if (items == null) return new ArrayList<>();

        List<OrderItem> orderItems = new ArrayList<>();
        for (Map<String, Object> itemMap : items) {
            // Extract values with defaults
            String name = itemMap.get("name") != null ? (String) itemMap.get("name") : "";

            int quantity = 1; // default quantity
            if (itemMap.get("quantity") != null) {
                Object qty = itemMap.get("quantity");
                if (qty instanceof Long) {
                    quantity = ((Long) qty).intValue();
                } else if (qty instanceof Integer) {
                    quantity = (Integer) qty;
                }
            }

            double price = 0.0; // default price
            if (itemMap.get("price") != null) {
                Object priceObj = itemMap.get("price");
                if (priceObj instanceof Double) {
                    price = (Double) priceObj;
                } else if (priceObj instanceof Long) {
                    price = ((Long) priceObj).doubleValue();
                } else if (priceObj instanceof Integer) {
                    price = ((Integer) priceObj).doubleValue();
                }
            }

            // Create OrderItem with required parameters
            OrderItem orderItem = new OrderItem(name, quantity, price);
            orderItems.add(orderItem);
        }

        return orderItems;
    }

    public void setOrderItems(List<OrderItem> orderItems) {
        if (orderItems == null) {
            this.items = null;
            return;
        }

        this.items = new ArrayList<>();
        for (OrderItem orderItem : orderItems) {
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("name", orderItem.getItemName());  // Fixed: using getItemName()
            itemMap.put("quantity", orderItem.getQuantity());
            itemMap.put("price", orderItem.getPrice());
            this.items.add(itemMap);
        }
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }

    // Helper methods
    public String getStatusDisplayName() {
        switch (getStatus()) {
            case "pending":
                return "New Order";
            case "confirmed":
                return "Confirmed";
            case "preparing":
                return "Preparing";
            case "ready":
                return "Ready for Pickup";
            case "delivered":
                return "Delivered";
            case "completed":
                return "Completed";
            case "cancelled":
                return "Cancelled";
            default:
                return "Unknown";
        }
    }

    public int getStatusColor() {
        switch (getStatus()) {
            case "pending":
                return android.graphics.Color.parseColor("#FF9800"); // Orange
            case "confirmed":
                return android.graphics.Color.parseColor("#2196F3"); // Blue
            case "preparing":
                return android.graphics.Color.parseColor("#FF5722"); // Deep Orange
            case "ready":
                return android.graphics.Color.parseColor("#4CAF50"); // Green
            case "delivered":
                return android.graphics.Color.parseColor("#8BC34A"); // Light Green
            case "completed":
                return android.graphics.Color.parseColor("#9E9E9E"); // Grey
            case "cancelled":
                return android.graphics.Color.parseColor("#F44336"); // Red
            default:
                return android.graphics.Color.parseColor("#9E9E9E");
        }
    }

    // Additional helper method for formatted order number display
    public String getFormattedOrderNumber() {
        if (orderId != null && orderId.length() >= 8) {
            return "#" + orderId.substring(0, 8).toUpperCase();
        }
        return orderId != null ? "#" + orderId : "#UNKNOWN";
    }

    // Add getOrderDate() method for backward compatibility
    public String getOrderDate() {
        if (orderTime > 0) {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault());
            return sdf.format(new java.util.Date(orderTime));
        }
        return "Unknown Date";
    }

    // Additional date/time formatting methods
    public String getOrderTimeFormatted() {
        if (orderTime > 0) {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault());
            return sdf.format(new java.util.Date(orderTime));
        }
        return "Unknown Time";
    }

    public String getOrderDateTime() {
        if (orderTime > 0) {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MMM dd, yyyy hh:mm a", java.util.Locale.getDefault());
            return sdf.format(new java.util.Date(orderTime));
        }
        return "Unknown Date/Time";
    }
}