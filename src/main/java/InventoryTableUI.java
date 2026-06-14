import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class InventoryTableUI extends JFrame {

    private JTable table;
    private InventoryTableModel model;
    private TableRowSorter<InventoryTableModel> sorter;

    private boolean isUpdating = false;

    public InventoryTableUI() {
        setTitle("InventoryPilot");
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        initMenuBar();
        initSearchBar();
        initTable();
        initBottomBar();
        loadData();

        setVisible(true);
    }

    private void initBottomBar() {

        JPanel bottomPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        JButton addButton = new JButton("Add Item");

        addButton.addActionListener(e -> addEmptyRow());

        bottomPanel.add(addButton);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void initMenuBar() {

        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");

        JMenuItem newItem = new JMenuItem("New Item");
        newItem.addActionListener(e -> addEmptyRow());

        JMenuItem exportCsv = new JMenuItem("Export CSV");
        exportCsv.addActionListener(e -> {

            JFileChooser chooser = new JFileChooser();

            if (chooser.showSaveDialog(this)
                    == JFileChooser.APPROVE_OPTION) {

                CSVManager.exportInventory(
                        chooser.getSelectedFile().getAbsolutePath()
                );
            }
        });

        JMenuItem importCsv = new JMenuItem("Import CSV");
        importCsv.addActionListener(e -> {

            JFileChooser chooser = new JFileChooser();

            if (chooser.showOpenDialog(this)
                    == JFileChooser.APPROVE_OPTION) {

                CSVManager.importInventory(
                        chooser.getSelectedFile().getAbsolutePath()
                );

                refreshTable();
            }
        });

        fileMenu.add(newItem);
        fileMenu.addSeparator();
        fileMenu.add(importCsv);
        fileMenu.add(exportCsv);

        JMenu editMenu = new JMenu("Edit");

        JMenuItem deleteSelected =
                new JMenuItem("Delete Selected Item");

        deleteSelected.addActionListener(e -> {

            int row = table.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please select an item first."
                );
                return;
            }

            int result = JOptionPane.showConfirmDialog(
                    this,
                    "Delete selected item?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (result != JOptionPane.YES_OPTION)
                return;

            int modelRow = table.convertRowIndexToModel(row);

            int id = (int) model.getValueAt(modelRow, 1);

            InventoryDAO.deleteItem(id);

            isUpdating = true;

            model.removeRow(modelRow);

            for (int i = 0; i < model.getRowCount(); i++) {
                model.setValueAt(i + 1, i, 0);
            }

            isUpdating = false;
        });

        editMenu.add(deleteSelected);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);

        setJMenuBar(menuBar);
    }

    private void initSearchBar() {

        JPanel topPanel = new JPanel(new BorderLayout());

        JTextField searchField = new JTextField();
        searchField.setToolTipText("Search inventory...");

        JLabel label = new JLabel(" Search: ");
        label.setFont(label.getFont().deriveFont(Font.BOLD));

        topPanel.add(label, BorderLayout.WEST);
        topPanel.add(searchField, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        searchField.getDocument().addDocumentListener(new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilter(searchField.getText());
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilter(searchField.getText());
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilter(searchField.getText());
            }
        });
    }

    private void applyFilter(String text) {

        if (text == null || text.trim().isEmpty()) {
            sorter.setRowFilter(null);
            return;
        }

        String input = text.trim().toLowerCase();
        String[] tokens = input.split("\\s+");

        sorter.setRowFilter(new RowFilter<InventoryTableModel, Integer>() {

            @Override
            public boolean include(Entry<? extends InventoryTableModel, ? extends Integer> entry) {

                for (String token : tokens) {

                    if (token.isEmpty())
                        continue;

                    boolean matchesToken = false;

                    // =========================
                    // FIELD + COMPARISON SEARCH
                    // =========================
                    if (token.matches(".*(>=|<=|>|<|=).*")) {

                        String operator = null;

                        if (token.contains(">=")) operator = ">=";
                        else if (token.contains("<=")) operator = "<=";
                        else if (token.contains(">")) operator = ">";
                        else if (token.contains("<")) operator = "<";
                        else if (token.contains("=")) operator = "=";

                        if (operator != null) {

                            String[] parts = token.split(java.util.regex.Pattern.quote(operator));
                            if (parts.length != 2)
                                continue;

                            String field = parts[0].trim();
                            String valueStr = parts[1].trim();

                            double value;

                            try {
                                value = Double.parseDouble(valueStr);
                            } catch (Exception e) {
                                continue;
                            }

                            Double fieldValue = null;

                            switch (field) {

                                case "id":
                                    fieldValue = Double.valueOf(entry.getValue(1).toString());
                                    break;

                                case "quantity":
                                    fieldValue = Double.valueOf(entry.getValue(4).toString());
                                    break;

                                case "cost":
                                    fieldValue = Double.valueOf(entry.getValue(5).toString());
                                    break;

                                case "price":
                                    fieldValue = Double.valueOf(entry.getValue(6).toString());
                                    break;

                                default:
                                    fieldValue = null;
                            }

                            if (fieldValue == null)
                                continue;

                            switch (operator) {

                                case ">":
                                    matchesToken = fieldValue > value;
                                    break;
                                case "<":
                                    matchesToken = fieldValue < value;
                                    break;
                                case ">=":
                                    matchesToken = fieldValue >= value;
                                    break;
                                case "<=":
                                    matchesToken = fieldValue <= value;
                                    break;
                                case "=":
                                    matchesToken = fieldValue == value;
                                    break;
                            }

                        }

                    }

                    // =========================
                    // FIELD:TEXT SEARCH
                    // =========================
                    else if (token.contains(":")) {

                        String[] parts = token.split(":", 2);
                        String field = parts[0];
                        String value = parts[1];

                        if (value.isEmpty())
                            continue;

                        switch (field) {

                            case "id":
                                matchesToken = String.valueOf(entry.getValue(1))
                                        .contains(value);
                                break;

                            case "name":
                                matchesToken = entry.getValue(2)
                                        .toString().toLowerCase()
                                        .contains(value);
                                break;

                            case "category":
                                matchesToken = entry.getValue(3)
                                        .toString().toLowerCase()
                                        .contains(value);
                                break;

                            case "sku":
                                matchesToken = entry.getValue(7)
                                        .toString().toLowerCase()
                                        .contains(value);
                                break;

                            case "location":
                                matchesToken = entry.getValue(8)
                                        .toString().toLowerCase()
                                        .contains(value);
                                break;

                            default:
                                matchesToken = false;
                        }

                    }

                    // =========================
                    // GENERAL SEARCH
                    // =========================
                    else {

                        for (int i = 0; i < entry.getValueCount(); i++) {

                            Object value = entry.getValue(i);

                            if (value != null &&
                                    value.toString().toLowerCase().contains(token)) {
                                matchesToken = true;
                                break;
                            }
                        }
                    }

                    // If ANY token fails → exclude row
                    if (!matchesToken)
                        return false;
                }

                return true;
            }
        });
    }

    private void addEmptyRow() {

        isUpdating = true;

        model.addRow(new Object[]{
                model.getRowCount() + 1,
                -1,
                "",
                "",
                0,
                0.0,
                0.0,
                "",
                ""
        });

        isUpdating = false;
    }

    private void initTable() {

        model = new InventoryTableModel();

        table = new JTable(model);
        table.setFillsViewportHeight(true);

        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        add(new JScrollPane(table), BorderLayout.CENTER);

        table.getModel().addTableModelListener(e -> {

            if (isUpdating) return;

            int row = e.getFirstRow();
            int column = e.getColumn();

            if (row < 0 || column < 0) return;

            try {

                int modelRow = table.convertRowIndexToModel(row);

                InventoryItem item =
                        InventoryTableValidator.buildItemFromRow(model, modelRow);

                if (item == null) {

                    int id = (int) model.getValueAt(modelRow, 1);

                    showError("Fields cannot be empty or invalid");
                    revertRowFromDatabase(id);

                    return;
                }

                if (item.getId() == -1) {

                    int newId = InventoryDAO.addItem(item);

                    isUpdating = true;
                    model.setValueAt(newId, modelRow, 1);
                    isUpdating = false;

                } else {

                    InventoryDAO.updateItem(item);
                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    private void loadData() {

        model.setRowCount(0);

        List<InventoryItem> items = InventoryDAO.getAllItems();

        int rowNumber = 1;

        for (InventoryItem item : items) {

            model.addRow(new Object[]{
                    rowNumber++,
                    item.getId(),
                    item.getName(),
                    item.getCategory(),
                    item.getQuantity(),
                    item.getCost(),
                    item.getPrice(),
                    item.getSku(),
                    item.getLocation()
            });
        }
    }

    public void refreshTable() {
        loadData();
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private void revertRowFromDatabase(int id) {

        InventoryItem item = InventoryDAO.getItem(id);

        if (item == null) return;

        isUpdating = true;

        for (int i = 0; i < model.getRowCount(); i++) {

            if ((int) model.getValueAt(i, 1) == id) {

                model.setValueAt(item.getName(), i, 2);
                model.setValueAt(item.getCategory(), i, 3);
                model.setValueAt(item.getQuantity(), i, 4);
                model.setValueAt(item.getCost(), i, 5);
                model.setValueAt(item.getPrice(), i, 6);
                model.setValueAt(item.getSku(), i, 7);
                model.setValueAt(item.getLocation(), i, 8);

                break;
            }
        }

        isUpdating = false;
    }
}