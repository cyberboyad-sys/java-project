package com.example.production;

import com.example.production.ui.MainMenuFrame;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppContext context = new AppContext();
            MainMenuFrame frame = new MainMenuFrame(context);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}


