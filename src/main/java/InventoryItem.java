public class InventoryItem {

    private int id;
    private String name;
    private String category;
    private int quantity;
    private double cost;
    private double price;
    private String sku;
    private String location;
    private String description;

    // =========================
    // Constructors
    // =========================

    public InventoryItem() {}

    public InventoryItem(int id, String name, String category, int quantity,
                         double cost, double price, String sku,
                         String location, String description) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.cost = cost;
        this.price = price;
        this.sku = sku;
        this.location = location;
        this.description = description;
    }

    public InventoryItem(String name, String category, int quantity,
                         double cost, double price, String sku,
                         String location, String description) {
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.cost = cost;
        this.price = price;
        this.sku = sku;
        this.location = location;
        this.description = description;
    }

    // =========================
    // Getters & Setters
    // =========================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getCost() {
        return cost;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // =========================
    // Helper Methods (VERY useful later)
    // =========================

    public double getProfitMargin() {
        return price - cost;
    }

    public double getProfitTotal() {
        return (price - cost) * quantity;
    }

    @Override
    public String toString() {
        return "InventoryItem{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", quantity=" + quantity +
                ", price=" + price +
                '}';
    }
}