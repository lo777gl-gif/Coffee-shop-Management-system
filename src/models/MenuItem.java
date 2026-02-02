package models;

public class MenuItem {
    private int id;
    private String name;
    private String category;
    private double price;
    private boolean isAvailable;

    public MenuItem() {}

    public MenuItem(int id, String name, String category, double price, boolean isAvailable) {
        setId(id);
        setName(name);
        setCategory(category);
        setPrice(price);
        setAvailable(isAvailable);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public boolean isAvailable() { return isAvailable; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setPrice(double price) { this.price = price; }
    public void setAvailable(boolean available) { isAvailable = available; }

    @Override
    public String toString() {
        return id + ": " + name + " - " + category + " - " + price  + "tg - is " + (isAvailable ? "Available" : "not Available");
    }
}