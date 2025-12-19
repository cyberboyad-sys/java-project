package com.example.production.ui;

import com.example.production.AppContext;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

public class MainMenuFrame extends JFrame {

    private final AppContext context;

    public MainMenuFrame(AppContext context) {
        super("نظام إدارة الإنتاج");
        this.context = context;
        initUi();
    }

    private void initUi() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 300);

        JLabel title = new JLabel("نظام إدارة خطوط الإنتاج", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));

        JButton managerButton = new JButton("واجهة المدير");
        JButton supervisorButton = new JButton("واجهة مشرف الإنتاج");

        managerButton.addActionListener(e -> {
            ManagerDashboardFrame managerFrame = new ManagerDashboardFrame(context);
            managerFrame.setLocationRelativeTo(this);
            managerFrame.setVisible(true);
        });

        supervisorButton.addActionListener(e -> {
            SupervisorDashboardFrame supervisorFrame = new SupervisorDashboardFrame(context);
            supervisorFrame.setLocationRelativeTo(this);
            supervisorFrame.setVisible(true);
        });

        JPanel center = new JPanel(new GridLayout(2, 1, 10, 10));
        center.add(managerButton);
        center.add(supervisorButton);

        add(title, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }
}


