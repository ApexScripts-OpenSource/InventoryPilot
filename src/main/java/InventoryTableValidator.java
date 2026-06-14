public class InventoryTableValidator {

    public static InventoryItem buildItemFromRow(
            InventoryTableModel model,
            int row) {

        try {

            int id = (int) model.getValueAt(row, 1);

            String name = safeString(model.getValueAt(row, 2));
            String category = safeString(model.getValueAt(row, 3));
            String sku = safeString(model.getValueAt(row, 7));
            String location = safeString(model.getValueAt(row, 8));

            Integer quantity = parseIntSafe(model.getValueAt(row, 4));
            Double cost = parseDoubleSafe(model.getValueAt(row, 5));
            Double price = parseDoubleSafe(model.getValueAt(row, 6));

            if (name.isEmpty()
                    || quantity == null
                    || cost == null
                    || price == null
                    || quantity < 0
                    || cost < 0
                    || price < 0) {
                return null;
            }

            InventoryItem item = new InventoryItem();

            item.setId(id);
            item.setName(name);
            item.setCategory(category);
            item.setQuantity(quantity);
            item.setCost(cost);
            item.setPrice(price);
            item.setSku(sku);
            item.setLocation(location);

            return item;

        } catch (Exception e) {
            return null;
        }
    }

    private static Integer parseIntSafe(Object value) {

        try {
            if (value == null || value.toString().trim().isEmpty())
                return null;

            return Integer.parseInt(value.toString().trim());

        } catch (Exception e) {
            return null;
        }
    }

    private static Double parseDoubleSafe(Object value) {

        try {
            if (value == null || value.toString().trim().isEmpty())
                return null;

            return Double.parseDouble(value.toString().trim());

        } catch (Exception e) {
            return null;
        }
    }

    private static String safeString(Object value) {
        return value == null ? "" : value.toString().trim();
    }
}