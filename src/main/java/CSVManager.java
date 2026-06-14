import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;

import java.io.FileReader;
import java.io.FileWriter;
import java.util.List;

public class CSVManager {

    public static void exportInventory(String filePath) {

        try (
                CSVWriter writer = new CSVWriter(
                        new FileWriter(filePath))
        ) {

            writer.writeNext(new String[]{
                    "ID",
                    "Name",
                    "Category",
                    "Quantity",
                    "Cost",
                    "Price",
                    "SKU",
                    "Location"
            });

            List<InventoryItem> items =
                    InventoryDAO.getAllItems();

            for (InventoryItem item : items) {

                writer.writeNext(new String[]{
                        String.valueOf(item.getId()),
                        item.getName(),
                        item.getCategory(),
                        String.valueOf(item.getQuantity()),
                        String.valueOf(item.getCost()),
                        String.valueOf(item.getPrice()),
                        item.getSku(),
                        item.getLocation()
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void importInventory(String filePath) {

        try (
                CSVReader reader = new CSVReader(
                        new FileReader(filePath))
        ) {

            String[] row;

            reader.readNext(); // Skip header

            while ((row = reader.readNext()) != null) {

                InventoryItem item = new InventoryItem();

                item.setName(row[1]);
                item.setCategory(row[2]);
                item.setQuantity(Integer.parseInt(row[3]));
                item.setCost(Double.parseDouble(row[4]));
                item.setPrice(Double.parseDouble(row[5]));
                item.setSku(row[6]);
                item.setLocation(row[7]);

                InventoryDAO.addItem(item);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}