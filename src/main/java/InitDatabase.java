import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class InitDatabase {

    public static void initialize() {

        String sql = """
                CREATE TABLE IF NOT EXISTS inventory (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    category TEXT,
                    quantity INTEGER DEFAULT 0,
                    cost REAL DEFAULT 0.0,
                    price REAL DEFAULT 0.0,
                    sku TEXT,
                    location TEXT,
                    description TEXT
                )
                """;

        String customFieldsSql = """
                CREATE TABLE IF NOT EXISTS inventory_fields (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    item_id INTEGER NOT NULL,
                    field_name TEXT NOT NULL,
                    field_value TEXT,
                    FOREIGN KEY(item_id) REFERENCES inventory(id)
                )
                """;

        try (
                Connection conn = Database.connect();
                Statement stmt = conn.createStatement()
        ) {
            stmt.execute(sql);
            stmt.execute(customFieldsSql);

            System.out.println("Inventory tables created successfully");

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}