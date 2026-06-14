import javax.swing.*;
import java.awt.*;

public class AddItemDialog extends JDialog {

    private JTextField nameField = new JTextField();
    private JTextField categoryField = new JTextField();
    private JTextField quantityField = new JTextField();
    private JTextField costField = new JTextField();
    private JTextField priceField = new JTextField();
    private JTextField skuField = new JTextField();
    private JTextField locationField = new JTextField();
    private JTextField descriptionField = new JTextField();

    private InventoryTableUI parent;

    public AddItemDialog(InventoryTableUI parent) {
        super(parent, "Add Inventory Item", true);
        this.parent = parent;

        setSize(400, 450);
        setLocationRelativeTo(parent);

        setLayout(new GridLayout(9, 2, 5, 5));

        buildForm();
        addButtons();

        setVisible(true);
    }

    // =========================
    // FORM FIELDS
    // =========================
    private void buildForm() {

        add(new JLabel("Name:"));
        add(nameField);

        add(new JLabel("Category:"));
        add(categoryField);

        add(new JLabel("Quantity:"));
        add(quantityField);

        add(new JLabel("Cost:"));
        add(costField);

        add(new JLabel("Price:"));
        add(priceField);

        add(new JLabel("SKU:"));
        add(skuField);

        add(new JLabel("Location:"));
        add(locationField);

        add(new JLabel("Description:"));
        add(descriptionField);
    }

    // =========================
    // BUTTONS
    // =========================
    private void addButtons() {

        JButton addButton = new JButton("Add Item");
        JButton cancelButton = new JButton("Cancel");

        addButton.addActionListener(e -> addItem());
        cancelButton.addActionListener(e -> dispose());

        add(addButton);
        add(cancelButton);
    }

    // =========================
    // INSERT INTO DATABASE
    // =========================
    private void addItem() {
        try {
            String name = nameField.getText();
            String category = categoryField.getText();
            int quantity = Integer.parseInt(quantityField.getText());
            double cost = Double.parseDouble(costField.getText());
            double price = Double.parseDouble(priceField.getText());
            String sku = skuField.getText();
            String location = locationField.getText();
            String description = descriptionField.getText();

            InventoryItem item = new InventoryItem(
                    name, category, quantity,
                    cost, price, sku,
                    location, description
            );

            InventoryDAO.addItem(item);

            parent.refreshTable(); // update JTable
            dispose();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Quantity, Cost, and Price must be valid numbers.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}