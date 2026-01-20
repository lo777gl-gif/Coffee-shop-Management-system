package models;

public class Customer {
    private int id;
    private String phone;
    private String email;
    private int loyaltyPoints;

    public Customer() {}

    public Customer(int id, String phone, String email, int loyaltyPoints) {
        setId(id);
        setPhone(phone);
        setEmail(email);
        setLoyaltyPoints(loyaltyPoints);
    }

    public int getId() { return id; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public int getLoyaltyPoints() { return loyaltyPoints; }

    public void setId(int id) { this.id = id; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public void setLoyaltyPoints(int loyaltyPoints) { this.loyaltyPoints = loyaltyPoints; }

    @Override
    public String toString() {
        return id + ": " + phone + " - " + email + " - " + loyaltyPoints + " points";
    }
}