import javax.swing.table.DefaultTableModel;

public class InventoryTableModel extends DefaultTableModel {

    public InventoryTableModel() {

        super(new String[]{
                "Row",
                "ID",
                "Name",
                "Category",
                "Quantity",
                "Cost",
                "Price",
                "SKU",
                "Location"
        }, 0);
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return column != 0 && column != 1;
    }
}