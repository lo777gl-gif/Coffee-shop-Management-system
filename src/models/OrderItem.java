package models;

public class OrderItem {
    private int id;
    private int orderId;
    private int menuItemId;
    private int quantity;
    private double priceAtTime;

    public OrderItem() {
        this.quantity = 1;
    }

    public OrderItem(int id, int orderId, int menuItemId, int quantity, double priceAtTime) {
        this();
        setId(id);
        setOrderId(orderId);
        setMenuItemId(menuItemId);
        setQuantity(quantity);
        setPriceAtTime(priceAtTime);
    }

    public int getId() { return id; }
    public int getOrderId() {
        return orderId;
    }
    public int getMenuItemId() {
        return menuItemId;
    }
    public int getQuantity() {
        return quantity;
    }
    public double getPriceAtTime() {
        return priceAtTime;
    }
    public void setId(int id) {
        this.id = id;
    }
    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public void setMenuItemId(int menuItemId) {
        this.menuItemId = menuItemId;
    }
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    public void setPriceAtTime(double priceAtTime) {
        this.priceAtTime = priceAtTime;
    }

    public double getSubtotal() {
        return priceAtTime * quantity;
    }

    public void changeQuantity(int amount) {
        this.quantity += amount;
    }

    @Override
    public String toString() {
        return "OrderItem " + id + ": " + quantity +  "x item for " + getSubtotal() + "₸";
    }
}