import models.*;
import config.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static String currentUserRole;

    public static void main(String[] args) {

        DatabaseConfig db = DatabaseConfig.getInstance();

        System.out.println("=== Coffee Shop ===");
        System.out.print("Enter your role (admin/customer): ");
        currentUserRole = sc.next().toLowerCase().trim();

        // Check for your role, if not both admin or customer, you'll be viewer
        if (currentUserRole.isEmpty() || (!(currentUserRole.equals("admin")) && !(currentUserRole.equals("customer")))) {
            System.out.println("No role entered. Now you are just viewer");
            currentUserRole = "viewer";
        }

        // main loop where work everything
        while (true) {
            showMainMenu();
            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    if (currentUserRole.equals("admin") || currentUserRole.equals("customer")) { showCustomers(); }
                    else { System.out.println("Access denied! for Admins or Customers."); }
                    break;
                case 2: showMenu(); break;
                case 3:
                    if (currentUserRole.equals("admin") || currentUserRole.equals("customer")) { showOrders(); }
                    else { System.out.println("Access denied! for Admins or Customers."); }
                    break;
                case 4:
                    if (currentUserRole.equals("admin") || currentUserRole.equals("customer")) { createOrder(); }
                    else { System.out.println("Access denied! for Admins or Customers."); }
                    break;
                case 5:
                    if (currentUserRole.equals("admin")) { createCustomer(); }
                    else { System.out.println("Access denied! Admins only."); }
                    break;
                case 6:
                    if (currentUserRole.equals("admin")) { showStatistics(); }
                    else { System.out.println("Access denied! Admins only."); }
                    break;
                case 7:
                    if (currentUserRole.equals("admin") || currentUserRole.equals("customer")) {
                        System.out.print("Enter Order ID for full info: ");
                        getFullOrderDescription(sc.nextInt());
                    }
                    else { System.out.println("Access denied! for Admins or Customers."); }
                    break;
                case 0:
                    System.out.println("Goodbye!");
                    return;
                default: System.out.println("Invalid option!");
            }
        }
    }

    private static void showMainMenu() {
        System.out.println("\n=== Main Menu (Role: " + currentUserRole + ") ===");
        System.out.println("1. View Customers");
        System.out.println("2. View Menu");
        System.out.println("3. View Orders");
        System.out.println("4. Create Order");
        System.out.println("5. Add Customer");
        System.out.println("6. Statistics (Admins only)");
        System.out.println("7. Get Full Order Description");
        System.out.println("0. Exit");
        System.out.println("Select option: ");
    }

    // ========= All information (allowed for admins) =========
    private static void getFullOrderDescription(int orderId) {

        if (orderId > getLastOrderId() || orderId <= 0) {
            System.out.println("Invalid id!");
            return;
        }
        DatabaseConfig db = DatabaseConfig.getInstance();
        String sql = """
            SELECT o.id, c.email, m.name as item_name, oi.quantity
            FROM orders o
            JOIN customers c ON o.customer_id = c.id 
            JOIN order_items oi ON o.id = oi.order_id 
            JOIN menu_items m ON oi.menu_item_id = m.id 
            WHERE o.id = ?
            """;

        try (Connection conn = DriverManager.getConnection(db.url, db.username, db.password);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderId);

            try (ResultSet rs = pstmt.executeQuery()) {
                System.out.println("\n--- Detailed Order Info ---");
                while (rs.next()) {
                    System.out.println("Order ID: " + rs.getInt("id") +
                            " | Customer: " + rs.getString("email") +
                            " | Item: " + rs.getString("item_name") +
                            " | Quantity: " + rs.getInt("quantity"));
                }
            }

        } catch (SQLException e) {
            System.err.println("Ошибка базы данных: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== Show Clients ==========
    private static void showCustomers() {

        System.out.println("\n=== Customers ===");

        DatabaseConfig db = DatabaseConfig.getInstance();
        String sql = "SELECT id, phone, email, loyalty_points FROM customers ORDER BY id";

        try (Connection conn = DriverManager.getConnection(db.url, db.username, db.password);
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Customer customer = new Customer(
                            rs.getInt("id"),
                            rs.getString("phone"),
                            rs.getString("email"),
                            rs.getInt("loyalty_points")
                    );
                    System.out.println(customer);
                }
            }
            System.out.println("\nTotal customers: " + getCount(conn, "customers"));

        } catch (SQLException e) {
            System.err.println("Ошибка базы данных: " + e.getMessage());
            e.printStackTrace();
        }

    }

    // ========== SHOW MENU ==========
    private static void showMenu() {

        System.out.println("\n=== Coffee Shop Menu ===");

        DatabaseConfig db = DatabaseConfig.getInstance();
        String sql = "SELECT id, name, category, price, is_available FROM menu_items WHERE is_available = true ORDER BY id";

        List<MenuItem> menuList = new ArrayList<>();

        try(Connection conn = DriverManager.getConnection(db.url, db.username, db.password);
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            try(ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    MenuItem item = ModelFactory.createMenuItem(rs);
                    menuList.add(item);
                }
            }

            if (menuList.isEmpty()) {
                System.out.println("Menu is empty.");
            } else {
                menuList.forEach(item -> System.out.println(item));
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }

    }

    // ========== SHOW ORDERS ==========
    private static void showOrders() {

        System.out.println("\n=== Recent Orders ===");

        DatabaseConfig db = DatabaseConfig.getInstance();
        String sql = "SELECT o.id, o.customer_id, o.order_time, o.status, o.total_amount, " +
                "c.phone as customer_phone " +
                "FROM orders o " +
                "LEFT JOIN customers c ON o.customer_id = c.id " +
                "ORDER BY o.order_time";

        try(Connection conn = DriverManager.getConnection(db.url, db.username, db.password);
            PreparedStatement pstmt = conn.prepareStatement(sql)) {


            try(ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    System.out.println("Order: " + rs.getInt("id") + " - Customer: " +
                            rs.getInt("customer_id") + ": " +
                            rs.getDouble("total_amount") + " ₸ - " +
                            rs.getString("status"));
                }
            }

            double totalRevenue = getTotalRevenue(conn);
            System.out.println("\nTotal Revenue: " + totalRevenue + "\n");

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }

    }

    // ========== CREATE ORDER ==========
    private static void createOrder() {

        System.out.println("\n=== Create New Order ===");
        showCustomers();
        System.out.println("\nEnter customer ID from whom the order: ");

        int customerId = sc.nextInt();
        if (customerId > getLastCustomerId() || customerId <= 0) {
            System.out.println("Invalid id!");
            return;
        }

        showMenu();

        ArrayList<OrderItem> items = new ArrayList<>();
        double total = 0;

        while (true) {
            System.out.print("\nAdd item (enter 0 to finish): ");
            int itemId = sc.nextInt();
            if (itemId == 0) { break; }
            else if (itemId > getLastItemId() || itemId < 0) {
                System.out.println("invalid input!");
                return;
            }

            System.out.print("Quantity: ");
            int quantity = sc.nextInt();
            if (quantity <= 0) {
                System.out.println("Invalid input!");
                return;
            }
            sc.nextLine();

            double price = getItemPrice(itemId);
            if (price == 0) {
                System.out.println("Item not found!");
                continue;
            }

            OrderItem item = new OrderItem(0, 0, itemId, quantity, price);
            items.add(item);
            total += item.getSubtotal();

            System.out.println("Added: " + quantity + " x item #" + itemId + " = " + item.getSubtotal() + "₸");
            System.out.println("Current total: " + total + "₸");
        }

        if (items.isEmpty()) {
            System.out.println("Order cancelled - no items selected");
            return;
        }

        DatabaseConfig db = DatabaseConfig.getInstance();
        String orderSql = "INSERT INTO orders (customer_id, status, total_amount) VALUES (?, 'new', ?)";
        String itemSql = "INSERT INTO order_items (order_id, menu_item_id, quantity, price_at_time) VALUES (?, ?, ?, ?)";
        String updateSql = "UPDATE customers SET loyalty_points = loyalty_points + ? WHERE id = ?";

        try(Connection conn = DriverManager.getConnection(db.url, db.username, db.password);
            PreparedStatement orderStmt = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {

            conn.setAutoCommit(false);
            orderStmt.setInt(1, customerId);
            orderStmt.setDouble(2, total);
            orderStmt.executeUpdate();

            ResultSet rs = orderStmt.getGeneratedKeys();
            int orderId = 0;
            if (rs.next()) {
                orderId = rs.getInt(1);
            }

            PreparedStatement itemStmt = conn.prepareStatement(itemSql);

            for (OrderItem item : items) {
                itemStmt.setInt(1, orderId);
                itemStmt.setInt(2, item.getMenuItemId());
                itemStmt.setInt(3, item.getQuantity());
                itemStmt.setDouble(4, item.getPriceAtTime());
                itemStmt.addBatch();
            }
            itemStmt.executeBatch();

            int points = (int)(total / 100); // 1 point for every 100 tg

            PreparedStatement updateStmt = conn.prepareStatement(updateSql);
            updateStmt.setInt(1, points);
            updateStmt.setInt(2, customerId);
            updateStmt.executeUpdate();

            conn.commit();

            System.out.println("\nOrder #" + orderId + " created successfully!\n");
            System.out.println("Total: " + total + "₸ | Bonus points added: " + points + "\n");

        } catch (SQLException e) {
            System.out.println("Error creating order: " + e.getMessage());
            e.printStackTrace();
        }

    }

    // ========== CREATE CLIENT ==========
    private static void createCustomer() {
        System.out.println("\n=== Add New Customer ===");

        sc.nextLine();
        System.out.print("Phone number: ");
        String phone = sc.nextLine();
        boolean hasLetter = phone.matches(".*\\p{L}.*");

        System.out.print("Email: ");
        String email = sc.nextLine();

        if (!email.contains("@") || !(phone.startsWith("8") || phone.startsWith("+")) || hasLetter) {
            System.out.println("Validation failed!");
            System.out.println("- Email must contain '@'");
            System.out.println("- Phone must start with '8' or '+'");
            System.out.println("- Phone number contains letter(s)");
            return;
        }

        DatabaseConfig db = DatabaseConfig.getInstance();
        String sql = "INSERT INTO customers (phone, email) VALUES (?, ?)";

        try(Connection conn = DriverManager.getConnection(db.url, db.username, db.password);
            PreparedStatement pstmt =  conn.prepareStatement(sql)) {

            pstmt.setString(1, phone);
            pstmt.setString(2, email);

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error adding customer: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== SHOW STATISTIC ==========
    private static void showStatistics() {
        System.out.println("\n=== Coffee Shop Statistics ===");

        DatabaseConfig db = DatabaseConfig.getInstance();
        String topSql = "SELECT m.name, SUM(oi.quantity) as total_sold " +
                "FROM order_items oi " +
                "JOIN menu_items m ON oi.menu_item_id = m.id " +
                "GROUP BY m.name " +
                "ORDER BY total_sold DESC LIMIT 5";

        try(Connection conn = DriverManager.getConnection(db.url, db.username, db.password);
            PreparedStatement pstmt = conn.prepareStatement(topSql)) {

            int customerCount = getCount(conn, "customers");
            int menuCount = getCount(conn, "menu_items");
            int orderCount = getCount(conn, "orders");
            double revenue = getTotalRevenue(conn);

            System.out.println("Total Customers: " + customerCount);
            System.out.println("Menu Items: " + menuCount);
            System.out.println("Total Orders: " + orderCount);
            System.out.println("Total Revenue: " + revenue + "₸");

            System.out.println("\n=== Top Selling Items ===");

            try(ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    System.out.println(rs.getString("name") + ": " +
                            rs.getInt("total_sold") + " sold");
                }
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== Additional methods ==========
    private static int getCount(Connection conn, String table) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM " + table;
        PreparedStatement pstmt = conn.prepareStatement(sql);
        try(ResultSet rs = pstmt.executeQuery()) {
            return (rs.next() ? rs.getInt("count") : 0);
        }
    }

    private static double getTotalRevenue(Connection conn) throws SQLException {
        String sql = "SELECT SUM(total_amount) as total FROM orders WHERE status != 'cancelled'";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        try(ResultSet rs = pstmt.executeQuery()) {
            return (rs.next() ? rs.getDouble("total") : 0);
        }
    }

    private static double getItemPrice(int itemId) {
        DatabaseConfig db = DatabaseConfig.getInstance();
        String sql = "SELECT price FROM menu_items WHERE id = ? AND is_available = true";

        try(Connection conn = DriverManager.getConnection(db.url, db.username, db.password);
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, itemId);
            try(ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? rs.getDouble("price") : 0;
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }

    private static int getLastCustomerId() {
        DatabaseConfig db = DatabaseConfig.getInstance();
        String sql = "SELECT MAX(id) FROM customers";

        try (Connection conn = DriverManager.getConnection(db.url, db.username, db.password);
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    private static int getLastOrderId() {
        DatabaseConfig db = DatabaseConfig.getInstance();
        String sql = "SELECT MAX(id) FROM orders";

        try (Connection conn = DriverManager.getConnection(db.url, db.username, db.password);
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            try(ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    private static int getLastItemId() {
        DatabaseConfig db = DatabaseConfig.getInstance();
        String sql = "SELECT MAX(id) FROM menu_items";

        try (Connection conn = DriverManager.getConnection(db.url, db.username, db.password);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
             try (ResultSet rs = pstmt.executeQuery()) {
                 if (rs.next()) {
                     return rs.getInt(1);
                 }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }
}