package config;

public class DatabaseConfig {
    // 1. Статическая переменная для хранения единственного экземпляра
    private static DatabaseConfig instance;

    // 2. Данные для подключения (инкапсулированы в классе)
    public final String url = "jdbc:postgresql://localhost:5432/projectdb";
    public final String username = "postgres";
    public final String password = "1978";

    // 3. ПРИВАТНЫЙ конструктор
    private DatabaseConfig() {}

    // 4. Глобальная точка доступа
    public static DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }
}