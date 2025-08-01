package ca.streeteats.innovators.smartfoodtrucktracker.models;
public class Feedback {
    private String name;
    private String email;
    private String phone;
    private String comment;
    private String truckName;
    private float rating;

    public Feedback() {} // Required by Firebase

    // Getters and Setters
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getComment() { return comment; }
    public String getTruckName() { return truckName; }
    public float getRating() { return rating; }
}
