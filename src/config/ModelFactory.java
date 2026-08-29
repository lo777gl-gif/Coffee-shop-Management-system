package config;
import models.MenuItem;
import java.sql.SQLException;
import java.sql.ResultSet;

public class ModelFactory {
    /**
     *
     * @param rs
     * @return new MenuItem with data from ResultSet
     * @throws SQLException
     */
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
