package com.example.production.ui;

import com.example.production.AppContext;
import com.example.production.model.FinishedProduct;
import com.example.production.service.InventoryService;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.util.List;

public class FinishedProductInventoryFrame extends JFrame {

    private final InventoryService inventoryService;
    private final FinishedProductTableModel tableModel;

    public FinishedProductInventoryFrame(AppContext context) {
        super("مخزون المنتجات المصنعة");
        this.inventoryService = context.getInventoryService();
        this.tableModel = new FinishedProductTableModel(inventoryService);
        initUi();
    }

    private void initUi() {
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTable table = new JTable(tableModel);
        table.setFillsViewportHeight(true);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("المنتجات المصنعة"));

        add(scrollPane, BorderLayout.CENTER);
    }

    private static class FinishedProductTableModel extends AbstractTableModel {

        private final String[] columns = {"رقم", "اسم المنتج", "الكمية"};
        private final InventoryService inventoryService;

        public FinishedProductTableModel(InventoryService inventoryService) {
            this.inventoryService = inventoryService;
        }

        @Override
        public int getRowCount() {
            return inventoryService.getFinishedProducts().size();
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
            List<FinishedProduct> list = inventoryService.getFinishedProducts();
            FinishedProduct product = list.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> product.getId();
                case 1 -> product.getName();
                case 2 -> product.getQuantity();
                default -> "";
            };
        }

        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) {
            return false;
        }
    }
}


