package config;
import models.MenuItem;
import java.sql.*;

public class ModelFactory {
    public static MenuItem createMenuItem(ResultSet rs) throws SQLException {
        return new MenuItem(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getDouble("price"),
                rs.getBoolean("is_available")
        );
    }
}
