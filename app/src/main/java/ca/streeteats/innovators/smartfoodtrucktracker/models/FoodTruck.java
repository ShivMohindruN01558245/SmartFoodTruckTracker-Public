package ca.streeteats.innovators.smartfoodtrucktracker.models;

public class FoodTruck {
    private String name;
    private String foodType;
    private double latitude;
    private double longitude;
    private boolean isOpen;
    private float rating;
    private float distance;
    private boolean isFavorite;
    private String imageUrl;

    // ✅ NEW FIELD for linking truck to Firestore owner doc
    private String ownerUid;

    public FoodTruck() {
        // Required empty constructor for Firebase
    }

    public FoodTruck(String name, String foodType, double latitude, double longitude,
                     boolean isOpen, float rating, float distance) {
        this.name = name;
        this.foodType = foodType;
        this.latitude = latitude;
        this.longitude = longitude;
        this.isOpen = isOpen;
        this.rating = rating;
        this.distance = distance;
        this.isFavorite = false;
        this.imageUrl = "";
    }

    // Getters
    public String getName() { return name; }
    public String getFoodType() { return foodType; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public boolean isOpen() { return isOpen; }
    public float getRating() { return rating; }
    public float getDistance() { return distance; }
    public boolean isFavorite() { return isFavorite; }
    public String getImageUrl() { return imageUrl; }
    public String getOwnerUid() { return ownerUid; } // ✅

    // Setters
    public void setName(String name) { this.name = name; }
    public void setFoodType(String foodType) { this.foodType = foodType; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public void setOpen(boolean open) { isOpen = open; }
    public void setRating(float rating) { this.rating = rating; }
    public void setDistance(float distance) { this.distance = distance; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setOwnerUid(String ownerUid) { this.ownerUid = ownerUid; } // ✅

    // Formatting methods
    public String getDistanceString() {
        return String.format("%.1f miles away", distance);
    }

    public String getRatingString() {
        return String.format("%.1f", rating);
    }
}
