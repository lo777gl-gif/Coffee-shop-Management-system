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
        String sql = "SELECT o.id, c.email, m.name as item_name, oi.quantity " +
                "FROM orders o " +
                "JOIN customers c ON o.customer_id = c.id " +
                "JOIN order_items oi ON o.id = oi.order_id " +
                "JOIN menu_items m ON oi.menu_item_id = m.id " +
                "WHERE o.id = ?";

        try (Connection conn = DriverManager.getConnection(db.url, db.username, db.password);
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            ResultSet rs = pstmt.executeQuery();
            System.out.println("\n--- Detailed Order Info ---");
            while (rs.next()) {
                System.out.println("Order ID: " + rs.getInt("id") +
                        " | Customer: " + rs.getString("email") +
                        " | Item: " + rs.getString("item_name") +
                        " | Quantity: " + rs.getInt("quantity"));
            }
        } catch (SQLException e) { System.out.println(e.getMessage()); }
    }

    // ========== Show Clients ==========
    private static void showCustomers() {
        System.out.println("\n=== Customers ===");

        DatabaseConfig db = DatabaseConfig.getInstance();
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DriverManager.getConnection(db.url, db.username, db.password);
            String sql = "SELECT id, phone, email, loyalty_points FROM customers ORDER BY id";
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Customer customer = new Customer(
                        rs.getInt("id"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getInt("loyalty_points")
                );
                System.out.println(customer);
            }

            System.out.println("\nTotal customers: " + getCount(conn, "customers"));

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } finally {

            try {
                if (rs != null) rs.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    // ========== SHOW MENU ==========
    private static void showMenu() {
        DatabaseConfig db = DatabaseConfig.getInstance();
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        System.out.println("\n=== Coffee Shop Menu ===");

        List<MenuItem> menuList = new ArrayList<>();

        try {
            conn = DriverManager.getConnection(db.url, db.username, db.password);
            String sql = "SELECT id, name, category, price, is_available FROM menu_items WHERE is_available = true ORDER BY id";
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                MenuItem item = ModelFactory.createMenuItem(rs);
                menuList.add(item);
            }

            if (menuList.isEmpty()) {
                System.out.println("Menu is empty.");
            } else {
                menuList.forEach(item -> System.out.println(item));
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    // ========== SHOW ORDERS ==========
    private static void showOrders() {
        System.out.println("\n=== Recent Orders ===");

        DatabaseConfig db = DatabaseConfig.getInstance();
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DriverManager.getConnection(db.url, db.username, db.password);
            String sql = "SELECT o.id, o.customer_id, o.order_time, o.status, o.total_amount, " +
                    "c.phone as customer_phone " +
                    "FROM orders o " +
                    "LEFT JOIN customers c ON o.customer_id = c.id " +
                    "ORDER BY o.order_time";
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                System.out.println("Order: " + rs.getInt("id") + " - Customer: " +
                        rs.getInt("customer_id") + ": " +
                        rs.getDouble("total_amount") + " ₸ - " +
                        rs.getString("status"));
            }

            double totalRevenue = getTotalRevenue(conn);
            System.out.println("\nTotal Revenue: " + totalRevenue + "\n");

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }

    }

    // ========== CREATE ORDER ==========
    private static void createOrder() {
        System.out.println("\n=== Create New Order ===");

        showCustomers();
        System.out.println("\nEnter customer ID: ");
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
            else if (itemId > getLastItemId() || itemId <= 0) {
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
        Connection conn = null;
        PreparedStatement orderStmt = null;
        PreparedStatement itemStmt = null;
        PreparedStatement updateStmt = null;
        ResultSet rs = null;

        try {
            conn = DriverManager.getConnection(db.url, db.username, db.password);
            conn.setAutoCommit(false);

            // 1. Создать заказ
            String orderSql = "INSERT INTO orders (customer_id, status, total_amount) VALUES (?, 'new', ?)";
            orderStmt = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS);
            orderStmt.setInt(1, customerId);
            orderStmt.setDouble(2, total);
            orderStmt.executeUpdate();

            rs = orderStmt.getGeneratedKeys();
            int orderId = 0;
            if (rs.next()) {
                orderId = rs.getInt(1);
            }

            String itemSql = "INSERT INTO order_items (order_id, menu_item_id, quantity, price_at_time) VALUES (?, ?, ?, ?)";
            itemStmt = conn.prepareStatement(itemSql);

            for (OrderItem item : items) {
                itemStmt.setInt(1, orderId);
                itemStmt.setInt(2, item.getMenuItemId());
                itemStmt.setInt(3, item.getQuantity());
                itemStmt.setDouble(4, item.getPriceAtTime());
                itemStmt.addBatch();
            }
            itemStmt.executeBatch();

            int points = (int)(total / 100); // 1 point for every 100 tg
            String updateSql = "UPDATE customers SET loyalty_points = loyalty_points + ? WHERE id = ?";
            updateStmt = conn.prepareStatement(updateSql);
            updateStmt.setInt(1, points);
            updateStmt.setInt(2, customerId);
            updateStmt.executeUpdate();

            conn.commit();

            System.out.println("\nOrder #" + orderId + " created successfully!\n");
            System.out.println("Total: " + total + "₸ | Bonus points added: " + points + "\n");

        } catch (SQLException e) {
            System.out.println("Error creating order: " + e.getMessage());
        } finally {

            try {
                if (rs != null) rs.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
            try {
                if (orderStmt != null) orderStmt.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
            try {
                if (itemStmt != null) itemStmt.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
            try {
                if (updateStmt != null) updateStmt.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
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
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DriverManager.getConnection(db.url, db.username, db.password);

            String sql = "INSERT INTO customers (phone, email) VALUES (?, ?)";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, phone);
            stmt.setString(2, email);

            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error adding customer: " + e.getMessage());
        } finally {
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e){
                System.out.println(e.getMessage());
            }
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    // ========== SHOW STATISTIC ==========
    private static void showStatistics() {
        System.out.println("\n=== Coffee Shop Statistics ===");

        DatabaseConfig db = DatabaseConfig.getInstance();
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DriverManager.getConnection(db.url, db.username, db.password);

            int customerCount = getCount(conn, "customers");
            int menuCount = getCount(conn, "menu_items");
            int orderCount = getCount(conn, "orders");
            double revenue = getTotalRevenue(conn);

            System.out.println("Total Customers: " + customerCount);
            System.out.println("Menu Items: " + menuCount);
            System.out.println("Total Orders: " + orderCount);
            System.out.println("Total Revenue: " + revenue + "₸");

            System.out.println("\n=== Top Selling Items ===");
            String topSql = "SELECT m.name, SUM(oi.quantity) as total_sold " +
                    "FROM order_items oi " +
                    "JOIN menu_items m ON oi.menu_item_id = m.id " +
                    "GROUP BY m.name " +
                    "ORDER BY total_sold DESC LIMIT 5";

            stmt = conn.createStatement();
            rs = stmt.executeQuery(topSql);

            while (rs.next()) {
                System.out.println(rs.getString("name") + ": " +
                        rs.getInt("total_sold") + " sold");
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // ========== SOME methods ==========
    private static int getCount(Connection conn, String table) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM " + table;
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        return (rs.next() ? rs.getInt("count") : 0);
    }

    private static double getTotalRevenue(Connection conn) throws SQLException {
        String sql = "SELECT SUM(total_amount) as total FROM orders WHERE status != 'cancelled'";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        return (rs.next() ? rs.getDouble("total") : 0);
    }

    private static double getItemPrice(int itemId) {
        DatabaseConfig db = DatabaseConfig.getInstance();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DriverManager.getConnection(db.url, db.username, db.password);
            String sql = "SELECT price FROM menu_items WHERE id = ? AND is_available = true";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, itemId);
            rs = stmt.executeQuery();
            return rs.next() ? rs.getDouble("price") : 0;
        } catch (SQLException e) {
            return 0;
        } finally {
            try {
                if (rs != null) rs.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }

    }

    private static int getLastCustomerId() {
        DatabaseConfig db = DatabaseConfig.getInstance();
        String sql = "SELECT MAX(id) FROM customers";

        try (Connection conn = DriverManager.getConnection(db.url, db.username, db.password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return 0;
    }

    private static int getLastOrderId() {
        DatabaseConfig db = DatabaseConfig.getInstance();
        String sql = "SELECT MAX(id) FROM orders";

        try (Connection conn = DriverManager.getConnection(db.url, db.username, db.password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return 0;
    }

    private static int getLastItemId() {
        DatabaseConfig db = DatabaseConfig.getInstance();
        String sql = "SELECT MAX(id) FROM menu_items";

        try (Connection conn = DriverManager.getConnection(db.url, db.username, db.password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return 0;
    }
}