package com.example.production.ui;

import com.example.production.AppContext;
import com.example.production.model.RawMaterial;
import com.example.production.service.InventoryService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

public class RawMaterialManagementFrame extends JFrame {

    private final InventoryService inventoryService;
    private final RawMaterialTableModel tableModel;
    private final JTable table;
    private final TableRowSorter<RawMaterialTableModel> sorter;
    private final JTextField nameFilterField;
    private final JTextField categoryFilterField;
    private final JComboBox<String> availabilityFilter;

    public RawMaterialManagementFrame(AppContext context) {
        super("إدارة مخزون المواد الخام");
        this.inventoryService = context.getInventoryService();
        this.tableModel = new RawMaterialTableModel(inventoryService);
        this.table = new JTable(tableModel);
        this.sorter = new TableRowSorter<>(tableModel);
        this.nameFilterField = new JTextField(10);
        this.categoryFilterField = new JTextField(10);
        this.availabilityFilter = new JComboBox<>(new String[]{"الكل", "متاح", "نفذ"});
        initUi();
    }

    private void initUi() {
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        table.setFillsViewportHeight(true);
        table.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("المواد الخام"));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filterPanel.setBorder(BorderFactory.createTitledBorder("بحث وتصفية"));
        filterPanel.add(new JLabel("الاسم:"));
        filterPanel.add(nameFilterField);
        filterPanel.add(new JLabel("الفئة:"));
        filterPanel.add(categoryFilterField);
        filterPanel.add(new JLabel("الحالة:"));
        filterPanel.add(availabilityFilter);

        JButton applyFilterButton = new JButton("تطبيق");
        filterPanel.add(applyFilterButton);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addButton = new JButton("إضافة");
        JButton editButton = new JButton("تعديل");
        JButton deleteButton = new JButton("حذف");
        actionPanel.add(addButton);
        actionPanel.add(editButton);
        actionPanel.add(deleteButton);

        add(scrollPane, BorderLayout.CENTER);
        add(filterPanel, BorderLayout.NORTH);
        add(actionPanel, BorderLayout.SOUTH);

        applyFilterButton.addActionListener(e -> applyFilter());
        nameFilterField.addActionListener(e -> applyFilter());
        categoryFilterField.addActionListener(e -> applyFilter());
        availabilityFilter.addActionListener(e -> applyFilter());

        addButton.addActionListener(e -> onAdd());
        editButton.addActionListener(e -> onEdit());
        deleteButton.addActionListener(e -> onDelete());
    }

    private void applyFilter() {
        String nameText = nameFilterField.getText().trim().toLowerCase();
        String categoryText = categoryFilterField.getText().trim().toLowerCase();
        String availability = (String) availabilityFilter.getSelectedItem();

        RowFilter<RawMaterialTableModel, Integer> filter = new RowFilter<>() {
            @Override
            public boolean include(Entry<? extends RawMaterialTableModel, ? extends Integer> entry) {
                String name = entry.getStringValue(1).toLowerCase();
                String category = entry.getStringValue(2).toLowerCase();
                String availabilityValue = entry.getStringValue(4);

                if (!nameText.isEmpty() && !name.contains(nameText)) {
                    return false;
                }
                if (!categoryText.isEmpty() && !category.contains(categoryText)) {
                    return false;
                }
                if ("متاح".equals(availability) && !"متاح".equals(availabilityValue)) {
                    return false;
                }
                if ("نفذ".equals(availability) && !"نفذ".equals(availabilityValue)) {
                    return false;
                }
                return true;
            }
        };

        sorter.setRowFilter(filter);
    }

    private void onAdd() {
        JTextField nameField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField quantityField = new JTextField();

        Object[] message = {
                "الاسم:", nameField,
                "الفئة:", categoryField,
                "الكمية:", quantityField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "إضافة مادة خام", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String category = categoryField.getText().trim();
            String quantityStr = quantityField.getText().trim();
            if (name.isEmpty() || quantityStr.isEmpty()) {
                return;
            }
            try {
                int quantity = Integer.parseInt(quantityStr);
                int id = inventoryService.generateRawMaterialId();
                RawMaterial material = new RawMaterial(id, name, category, quantity);
                inventoryService.addRawMaterial(material);
                tableModel.fireTableDataChanged();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "الكمية يجب أن تكون رقماً صحيحاً.", "خطأ", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onEdit() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "الرجاء اختيار مادة خام أولاً.", "تنبيه", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        RawMaterial material = inventoryService.getRawMaterials().get(modelRow);

        JTextField nameField = new JTextField(material.getName());
        JTextField categoryField = new JTextField(material.getCategory());
        JTextField quantityField = new JTextField(String.valueOf(material.getQuantity()));

        Object[] message = {
                "الاسم:", nameField,
                "الفئة:", categoryField,
                "الكمية:", quantityField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "تعديل مادة خام", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String category = categoryField.getText().trim();
            String quantityStr = quantityField.getText().trim();
            if (name.isEmpty() || quantityStr.isEmpty()) {
                return;
            }
            try {
                int quantity = Integer.parseInt(quantityStr);
                material.setName(name);
                material.setCategory(category);
                material.setQuantity(quantity);
                inventoryService.saveToFile();
                tableModel.fireTableDataChanged();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "الكمية يجب أن تكون رقماً صحيحاً.", "خطأ", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onDelete() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "الرجاء اختيار مادة خام أولاً.", "تنبيه", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "هل أنت متأكد من الحذف؟", "تأكيد", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        RawMaterial material = inventoryService.getRawMaterials().get(modelRow);
        inventoryService.removeRawMaterial(material);
        tableModel.fireTableDataChanged();
    }

    private static class RawMaterialTableModel extends AbstractTableModel {

        private final String[] columns = {"رقم", "الاسم", "الفئة", "الكمية", "الحالة"};
        private final InventoryService inventoryService;

        public RawMaterialTableModel(InventoryService inventoryService) {
            this.inventoryService = inventoryService;
        }

        @Override
        public int getRowCount() {
            return inventoryService.getRawMaterials().size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            List<RawMaterial> list = inventoryService.getRawMaterials();
            RawMaterial material = list.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> material.getId();
                case 1 -> material.getName();
                case 2 -> material.getCategory();
                case 3 -> material.getQuantity();
                case 4 -> material.isAvailable() ? "متاح" : "نفذ";
                default -> "";
            };
        }

        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) {
            return false;
        }
    }
}


