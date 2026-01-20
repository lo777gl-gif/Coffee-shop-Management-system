package models;

import java.time.LocalDateTime;

public class Order {
    private int id;
    private int customerId;
    private LocalDateTime orderTime;
    private String status;
    private double totalAmount;

    public Order() {
        this.orderTime = LocalDateTime.now();
        this.status = "new";
        this.totalAmount = 0.0;
    }

    public Order(int id, int customerId, String status, double totalAmount) {
        this();
        setId(id);
        setCustomerId(customerId);
        setStatus(status);
        setTotalAmount(totalAmount);
    }

    public int getId() { return id; }
    public int getCustomerId() { return customerId; }
    public LocalDateTime getOrderTime() { return orderTime; }
    public String getStatus() { return status; }
    public double getTotalAmount() { return totalAmount; }

    public void setId(int id) { this.id = id; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public void setOrderTime(LocalDateTime orderTime) { this.orderTime = orderTime; }
    public void setStatus(String status) { this.status = status; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    @Override
    public String toString() {
        return "Order " + id + " : " + totalAmount + " - " + status;
    }

}