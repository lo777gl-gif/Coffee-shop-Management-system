package config;

public class DatabaseConfig {
    private static DatabaseConfig instance;
    public final String url = "jdbc:postgresql://localhost:5432/projectdb";
    public final String username = "postgres";
    public final String password = "1978";

    private DatabaseConfig() {}

    /**
     * Singleton pattern implementation for Database
     * @return instance of DatabaseConfig
     */
    public static DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }
}