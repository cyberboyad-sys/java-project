package com.example.production.ui;

import com.example.production.AppContext;
import com.example.production.model.ProductionLine;
import com.example.production.model.RawMaterial;
import com.example.production.model.Task;
import com.example.production.model.TaskMaterialUsage;
import com.example.production.model.TaskStatus;
import com.example.production.service.InventoryService;
import com.example.production.service.ProductionLineService;
import com.example.production.service.TaskService;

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
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class TaskManagementFrame extends JFrame {

    private final TaskService taskService;
    private final InventoryService inventoryService;
    private final ProductionLineService lineService;
    private final TaskTableModel tableModel;
    private final JTable table;
    private final JComboBox<TaskStatus> statusCombo;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public TaskManagementFrame(AppContext context) {
        super("إدارة المهام");
        this.taskService = context.getTaskService();
        this.inventoryService = context.getInventoryService();
        this.lineService = context.getLineService();
        this.tableModel = new TaskTableModel(taskService);
        this.table = new JTable(tableModel);
        this.statusCombo = new JComboBox<>(TaskStatus.values());
        initUi();
    }

    private void initUi() {
        setSize(1000, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        table.setFillsViewportHeight(true);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("المهام"));

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addButton = new JButton("إضافة مهمة");
        JButton cancelButton = new JButton("إلغاء مهمة");
        JButton updateStatusButton = new JButton("تحديث حالة المهمة");

        bottomPanel.add(new JLabel("الحالة الجديدة:"));
        bottomPanel.add(statusCombo);
        bottomPanel.add(updateStatusButton);
        bottomPanel.add(addButton);
        bottomPanel.add(cancelButton);

        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> onAddTask());
        cancelButton.addActionListener(e -> onCancelTask());
        updateStatusButton.addActionListener(e -> onUpdateStatus());
    }

    private void onAddTask() {
        if (inventoryService.getRawMaterials().isEmpty()) {
            JOptionPane.showMessageDialog(this, "لا توجد مواد خام في المخزون. الرجاء إضافة مواد خام أولاً.", "تنبيه", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (lineService.getLines().isEmpty()) {
            JOptionPane.showMessageDialog(this, "لا توجد خطوط إنتاج. الرجاء إضافة خط إنتاج من واجهة المدير أولاً.", "تنبيه", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // الحقول العامة للمهمة
        JTextField productNameField = new JTextField();
        JTextField producedQtyField = new JTextField();
        JTextField customerField = new JTextField();
        JTextField startDateField = new JTextField("2025-01-01");
        JTextField deliveryDateField = new JTextField("2025-01-10");
        JComboBox<ProductionLine> lineCombo = new JComboBox<>(lineService.getLines().toArray(new ProductionLine[0]));
        JComboBox<TaskStatus> statusComboLocal = new JComboBox<>(TaskStatus.values());
        statusComboLocal.setSelectedItem(TaskStatus.IN_PROGRESS);

        // قائمة المواد الخام المستخدمة في هذه المهمة
        List<TaskMaterialUsage> materials = new ArrayList<>();
        JComboBox<RawMaterial> materialCombo = new JComboBox<>(inventoryService.getRawMaterials().toArray(new RawMaterial[0]));
        JTextField materialQtyField = new JTextField(6);

        AbstractTableModel materialsTableModel = new AbstractTableModel() {
            private final String[] cols = {"المادة الخام", "الكمية المطلوبة"};

            @Override
            public int getRowCount() {
                return materials.size();
            }

            @Override
            public int getColumnCount() {
                return cols.length;
            }

            @Override
            public String getColumnName(int column) {
                return cols[column];
            }

            @Override
            public Object getValueAt(int rowIndex, int columnIndex) {
                TaskMaterialUsage usage = materials.get(rowIndex);
                return switch (columnIndex) {
                    case 0 -> usage.getMaterial() != null ? usage.getMaterial().getName() : "";
                    case 1 -> usage.getQuantity();
                    default -> "";
                };
            }

            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return false;
            }
        };

        JTable materialsTable = new JTable(materialsTableModel);
        JScrollPane materialsScroll = new JScrollPane(materialsTable);
        materialsScroll.setBorder(BorderFactory.createTitledBorder("المواد الخام المستخدمة في المهمة"));

        JButton addMaterialButton = new JButton("إضافة مادة");
        JButton removeMaterialButton = new JButton("حذف مادة محددة");

        addMaterialButton.addActionListener(e -> {
            RawMaterial selected = (RawMaterial) materialCombo.getSelectedItem();
            String qtyStr = materialQtyField.getText().trim();
            if (selected == null || qtyStr.isEmpty()) {
                return;
            }
            try {
                int qty = Integer.parseInt(qtyStr);
                if (qty <= 0) {
                    return;
                }
                // دمج مع نفس المادة إن كانت مضافة سابقاً
                boolean merged = false;
                for (TaskMaterialUsage usage : materials) {
                    if (usage.getMaterial() != null && usage.getMaterial().getId() == selected.getId()) {
                        usage.setQuantity(usage.getQuantity() + qty);
                        merged = true;
                        break;
                    }
                }
                if (!merged) {
                    materials.add(new TaskMaterialUsage(selected, qty));
                }
                materialQtyField.setText("");
                materialsTableModel.fireTableDataChanged();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "الكمية يجب أن تكون رقماً صحيحاً.", "خطأ", JOptionPane.ERROR_MESSAGE);
            }
        });

        removeMaterialButton.addActionListener(e -> {
            int row = materialsTable.getSelectedRow();
            if (row >= 0 && row < materials.size()) {
                materials.remove(row);
                materialsTableModel.fireTableDataChanged();
            }
        });

        JPanel materialsControlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        materialsControlPanel.add(new JLabel("مادة خام:"));
        materialsControlPanel.add(materialCombo);
        materialsControlPanel.add(new JLabel("الكمية:"));
        materialsControlPanel.add(materialQtyField);
        materialsControlPanel.add(addMaterialButton);
        materialsControlPanel.add(removeMaterialButton);

        JPanel materialsPanel = new JPanel(new BorderLayout(5, 5));
        materialsPanel.add(materialsControlPanel, BorderLayout.NORTH);
        materialsPanel.add(materialsScroll, BorderLayout.CENTER);

        JPanel fieldsPanel = new JPanel(new java.awt.GridLayout(0, 2, 5, 5));
        fieldsPanel.add(new JLabel("اسم المنتج المطلوب:"));
        fieldsPanel.add(productNameField);
        fieldsPanel.add(new JLabel("كمية المنتج المصنع:"));
        fieldsPanel.add(producedQtyField);
        fieldsPanel.add(new JLabel("اسم العميل:"));
        fieldsPanel.add(customerField);
        fieldsPanel.add(new JLabel("تاريخ البدء (yyyy-MM-dd):"));
        fieldsPanel.add(startDateField);
        fieldsPanel.add(new JLabel("تاريخ الاستلام (yyyy-MM-dd):"));
        fieldsPanel.add(deliveryDateField);
        fieldsPanel.add(new JLabel("خط الإنتاج:"));
        fieldsPanel.add(lineCombo);
        fieldsPanel.add(new JLabel("الحالة:"));
        fieldsPanel.add(statusComboLocal);

        // ترتيب الحقول والمواد الخام في عمودين لتقليل الارتفاع
        JPanel horizontalPanel = new JPanel(new java.awt.GridLayout(1, 2, 5, 5));
        horizontalPanel.add(fieldsPanel);
        horizontalPanel.add(materialsPanel);

        JPanel mainPanel = new JPanel(new BorderLayout(5, 5));
        mainPanel.add(horizontalPanel, BorderLayout.CENTER);
        mainPanel.setPreferredSize(new java.awt.Dimension(800, 350));

        int option = JOptionPane.showConfirmDialog(this, mainPanel, "إضافة مهمة جديدة", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String productName = productNameField.getText().trim();
            String producedQtyStr = producedQtyField.getText().trim();
            String customer = customerField.getText().trim();
            String startDateStr = startDateField.getText().trim();
            String deliveryDateStr = deliveryDateField.getText().trim();
            ProductionLine line = (ProductionLine) lineCombo.getSelectedItem();
            TaskStatus status = (TaskStatus) statusComboLocal.getSelectedItem();

            if (productName.isEmpty() || producedQtyStr.isEmpty() || customer.isEmpty()
                    || startDateStr.isEmpty() || deliveryDateStr.isEmpty()
                    || line == null || status == null || materials.isEmpty()) {
                JOptionPane.showMessageDialog(this, "الرجاء تعبئة جميع الحقول وإضافة مادة خام واحدة على الأقل.", "تنبيه", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int producedQty = Integer.parseInt(producedQtyStr);
                if (producedQty <= 0) {
                    JOptionPane.showMessageDialog(this, "كمية المنتج المصنع يجب أن تكون رقماً أكبر من صفر.", "خطأ", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                LocalDate start = LocalDate.parse(startDateStr, dateFormatter);
                LocalDate delivery = LocalDate.parse(deliveryDateStr, dateFormatter);
                int id = taskService.generateTaskId();

                Task task = new Task(id, productName, materials, customer, start, delivery, status, line, producedQty);
                try {
                    taskService.addTask(task);
                    tableModel.fireTableDataChanged();
                } catch (IllegalStateException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "خطأ", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "الكميات يجب أن تكون أرقاماً صحيحة.", "خطأ", JOptionPane.ERROR_MESSAGE);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "صيغة التاريخ يجب أن تكون yyyy-MM-dd.", "خطأ", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onCancelTask() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "الرجاء اختيار مهمة أولاً.", "تنبيه", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        Task task = taskService.getTasks().get(modelRow);
        try {
            taskService.changeTaskStatus(task, TaskStatus.CANCELED);
            tableModel.fireTableRowsUpdated(modelRow, modelRow);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "خطأ", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onUpdateStatus() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "الرجاء اختيار مهمة أولاً.", "تنبيه", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        Task task = taskService.getTasks().get(modelRow);
        TaskStatus newStatus = (TaskStatus) statusCombo.getSelectedItem();
        if (newStatus == null) return;

        try {
            taskService.changeTaskStatus(task, newStatus);
            tableModel.fireTableRowsUpdated(modelRow, modelRow);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "خطأ", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class TaskTableModel extends AbstractTableModel {

        private final String[] columns = {
                "رقم المهمة", "المنتج المطلوب", "المواد الخام المستخدمة", "إجمالي كمية المواد الخام",
                "كمية المنتج المصنع", "العميل", "تاريخ البدء", "تاريخ الاستلام", "الحالة", "خط الإنتاج"
        };
        private final TaskService taskService;
        private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        public TaskTableModel(TaskService taskService) {
            this.taskService = taskService;
        }

        @Override
        public int getRowCount() {
            return taskService.getTasks().size();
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
            List<Task> tasks = taskService.getTasks();
            Task task = tasks.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> task.getId();
                case 1 -> task.getProductName();
                case 2 -> {
                    List<TaskMaterialUsage> materials = task.getMaterials();
                    if (materials == null || materials.isEmpty()) {
                        yield "";
                    }
                    if (materials.size() == 1) {
                        TaskMaterialUsage usage = materials.get(0);
                        yield (usage.getMaterial() != null ? usage.getMaterial().getName() : "") +
                                " (" + usage.getQuantity() + ")";
                    }
                    yield materials.size() + " مواد";
                }
                case 3 -> {
                    int total = 0;
                    List<TaskMaterialUsage> materials = task.getMaterials();
                    if (materials != null) {
                        for (TaskMaterialUsage usage : materials) {
                            total += usage.getQuantity();
                        }
                    }
                    yield total;
                }
                case 4 -> task.getProducedQuantity();
                case 5 -> task.getCustomer();
                case 6 -> task.getStartDate() != null ? task.getStartDate().format(formatter) : "";
                case 7 -> task.getDeliveryDate() != null ? task.getDeliveryDate().format(formatter) : "";
                case 8 -> task.getStatus();
                case 9 -> task.getProductionLine() != null ? task.getProductionLine().getName() : "";
                default -> "";
            };
        }

        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) {
            return false;
        }
    }
}


