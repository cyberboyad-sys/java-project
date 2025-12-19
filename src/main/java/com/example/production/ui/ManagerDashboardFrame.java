package com.example.production.ui;

import com.example.production.AppContext;
import com.example.production.model.LineStatus;
import com.example.production.model.ProductionLine;
import com.example.production.service.ProductionLineService;
import com.example.production.service.ProductionLineService.LinePerformance;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

public class ManagerDashboardFrame extends JFrame {

    private final AppContext context;
    private final ProductionLineService lineService;
    private final LineTableModel tableModel;
    private final JTable table;
    private final JComboBox<LineStatus> statusCombo;

    public ManagerDashboardFrame(AppContext context) {
        super("واجهة المدير - خطوط الإنتاج");
        this.context = context;
        this.lineService = context.getLineService();
        this.tableModel = new LineTableModel(lineService);
        this.table = new JTable(tableModel);
        this.statusCombo = new JComboBox<>(LineStatus.values());
        initUi();
    }

    private void initUi() {
        setSize(800, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("خطوط الإنتاج"));

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton addLineButton = new JButton("إضافة خط إنتاج جديد");
        JButton performanceButton = new JButton("عرض أداء خطوط الإنتاج");
        JButton updateStatusButton = new JButton("تحديث حالة الخط المحدد");

        bottomPanel.add(new JLabel("الحالة الجديدة:"));
        bottomPanel.add(statusCombo);
        bottomPanel.add(updateStatusButton);
        bottomPanel.add(addLineButton);
        bottomPanel.add(performanceButton);

        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        addLineButton.addActionListener(e -> onAddLine());
        performanceButton.addActionListener(e -> onShowPerformance());
        updateStatusButton.addActionListener(e -> onUpdateStatus());
    }

    private void onAddLine() {
        String name = JOptionPane.showInputDialog(this, "اسم خط الإنتاج:", "إضافة خط إنتاج", JOptionPane.PLAIN_MESSAGE);
        if (name == null || name.isBlank()) {
            return;
        }
        int id = lineService.generateLineId();
        ProductionLine line = new ProductionLine(id, name.trim(), LineStatus.STOPPED);
        lineService.addLine(line);
        tableModel.fireTableDataChanged();
        // Persist new production line to the shared data file
        context.getInventoryService().saveToFile();
    }

    private void onShowPerformance() {
        List<ProductionLine> lines = lineService.getLines();
        if (lines.isEmpty()) {
            JOptionPane.showMessageDialog(this, "لا توجد خطوط إنتاج بعد.", "معلومة", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (ProductionLine line : lines) {
            LinePerformance perf = lineService.calculatePerformance(line);
            sb.append(line.getName())
                    .append(" (#").append(line.getId()).append(")")
                    .append(System.lineSeparator())
                    .append("  إجمالي المهام: ").append(perf.getTotalTasks()).append(System.lineSeparator())
                    .append("  مكتملة: ").append(perf.getCompletedTasks()).append(System.lineSeparator())
                    .append("  قيد التنفيذ: ").append(perf.getInProgressTasks()).append(System.lineSeparator())
                    .append("  ملغاة: ").append(perf.getCanceledTasks()).append(System.lineSeparator())
                    .append(System.lineSeparator());
        }

        JOptionPane.showMessageDialog(this, sb.toString(), "أداء خطوط الإنتاج", JOptionPane.INFORMATION_MESSAGE);
    }

    private void onUpdateStatus() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "الرجاء اختيار خط إنتاج أولاً.", "تنبيه", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        ProductionLine line = lineService.getLines().get(modelRow);
        LineStatus newStatus = (LineStatus) statusCombo.getSelectedItem();
        if (newStatus == null) return;

        boolean hasInProgressTask = line.getTasks().stream()
                .anyMatch(t -> t.getStatus().name().equals("IN_PROGRESS"));

        if (hasInProgressTask && newStatus == LineStatus.STOPPED) {
            JOptionPane.showMessageDialog(this,
                    "لا يمكن إيقاف خط الإنتاج لأن لديه مهمة قيد التنفيذ.",
                    "تنبيه",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        line.setStatus(newStatus);
        tableModel.fireTableRowsUpdated(modelRow, modelRow);
        // Persist updated line status
        context.getInventoryService().saveToFile();
    }

    private static class LineTableModel extends AbstractTableModel {

        private final String[] columns = {"رقم الخط", "اسم الخط", "حالة التشغيل", "عدد المهام"};
        private final ProductionLineService lineService;

        public LineTableModel(ProductionLineService lineService) {
            this.lineService = lineService;
        }

        @Override
        public int getRowCount() {
            return lineService.getLines().size();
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
            ProductionLine line = lineService.getLines().get(rowIndex);
            return switch (columnIndex) {
                case 0 -> line.getId();
                case 1 -> line.getName();
                case 2 -> line.getStatus();
                case 3 -> line.getTasks().size();
                default -> "";
            };
        }

        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) {
            return false;
        }
    }
}


