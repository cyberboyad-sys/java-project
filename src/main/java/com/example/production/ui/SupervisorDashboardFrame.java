package com.example.production.ui;

import com.example.production.AppContext;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class SupervisorDashboardFrame extends JFrame {

    private final AppContext context;

    public SupervisorDashboardFrame(AppContext context) {
        super("واجهة مشرف الإنتاج");
        this.context = context;
        initUi();
    }

    private void initUi() {
        setSize(500, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel title = new JLabel("واجهة مشرف الإنتاج", SwingConstants.CENTER);

        JButton rawMaterialsButton = new JButton("إدارة مخزون المواد الخام");
        JButton finishedProductsButton = new JButton("إدارة مخزون المنتجات المصنعة");
        JButton tasksButton = new JButton("إدارة المهام");

        rawMaterialsButton.addActionListener(e -> {
            RawMaterialManagementFrame frame = new RawMaterialManagementFrame(context);
            frame.setLocationRelativeTo(this);
            frame.setVisible(true);
        });

        finishedProductsButton.addActionListener(e -> {
            FinishedProductInventoryFrame frame = new FinishedProductInventoryFrame(context);
            frame.setLocationRelativeTo(this);
            frame.setVisible(true);
        });

        tasksButton.addActionListener(e -> {
            TaskManagementFrame frame = new TaskManagementFrame(context);
            frame.setLocationRelativeTo(this);
            frame.setVisible(true);
        });

        JPanel center = new JPanel(new GridLayout(3, 1, 10, 10));
        center.add(rawMaterialsButton);
        center.add(finishedProductsButton);
        center.add(tasksButton);

        add(title, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }
}


