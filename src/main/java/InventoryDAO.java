import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryDAO {

    // =========================
    // INSERT ITEM
    // =========================
    public static int addItem(InventoryItem item) {

        String sql = """
                INSERT INTO inventory 
                (name, category, quantity, cost, price, sku, location, description)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = Database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, item.getName());
            stmt.setString(2, item.getCategory());
            stmt.setInt(3, item.getQuantity());
            stmt.setDouble(4, item.getCost());
            stmt.setDouble(5, item.getPrice());
            stmt.setString(6, item.getSku());
            stmt.setString(7, item.getLocation());
            stmt.setString(8, item.getDescription());

            stmt.executeUpdate();

            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                int id = keys.getInt(1);
                item.setId(id);
                return id;
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return -1;
    }

    // =========================
    // GET ITEM BY ID
    // =========================
    public static InventoryItem getItem(int id) {

        String sql = "SELECT * FROM inventory WHERE id = ?";

        try (Connection conn = Database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapRow(rs);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return null;
    }

    // =========================
    // GET ALL ITEMS
    // =========================
    public static List<InventoryItem> getAllItems() {

        String sql = "SELECT * FROM inventory";
        List<InventoryItem> items = new ArrayList<>();

        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                items.add(mapRow(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return items;
    }

    // =========================
    // UPDATE ITEM
    // =========================
    public static void updateItem(InventoryItem item) {

        String sql = """
                UPDATE inventory
                SET name = ?, category = ?, quantity = ?, cost = ?, price = ?,
                    sku = ?, location = ?, description = ?
                WHERE id = ?
                """;

        try (Connection conn = Database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, item.getName());
            stmt.setString(2, item.getCategory());
            stmt.setInt(3, item.getQuantity());
            stmt.setDouble(4, item.getCost());
            stmt.setDouble(5, item.getPrice());
            stmt.setString(6, item.getSku());
            stmt.setString(7, item.getLocation());
            stmt.setString(8, item.getDescription());
            stmt.setInt(9, item.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // =========================
    // DELETE ITEM
    // =========================
    public static void deleteItem(int id) {

        String sql = "DELETE FROM inventory WHERE id = ?";

        try (Connection conn = Database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // =========================
    // SEARCH ITEMS (SmartSearch base)
    // =========================
    public static List<InventoryItem> search(String query) {

        String sql = """
                SELECT * FROM inventory
                WHERE name LIKE ?
                   OR category LIKE ?
                   OR sku LIKE ?
                   OR description LIKE ?
                """;

        List<InventoryItem> results = new ArrayList<>();

        try (Connection conn = Database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String q = "%" + query + "%";

            stmt.setString(1, q);
            stmt.setString(2, q);
            stmt.setString(3, q);
            stmt.setString(4, q);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                results.add(mapRow(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return results;
    }

    // =========================
    // MAPPER (VERY IMPORTANT)
    // =========================
    private static InventoryItem mapRow(ResultSet rs) throws SQLException {

        InventoryItem item = new InventoryItem();

        item.setId(rs.getInt("id"));
        item.setName(rs.getString("name"));
        item.setCategory(rs.getString("category"));
        item.setQuantity(rs.getInt("quantity"));
        item.setCost(rs.getDouble("cost"));
        item.setPrice(rs.getDouble("price"));
        item.setSku(rs.getString("sku"));
        item.setLocation(rs.getString("location"));
        item.setDescription(rs.getString("description"));

        return item;
    }
}