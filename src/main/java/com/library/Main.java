package com.library;

import com.library.gui.MainFrame;

import javax.swing.*;

/**
 * Entry point for the Library Management System desktop application.
 */
public class Main {
    /**
     * Prefers the Nimbus look-and-feel (ships with the JDK, looks modern),
     * falling back to the platform look-and-feel and finally the default.
     */
    private static void installLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // fall back to the default look and feel
        }
    }

    public static void main(String[] args) {
        installLookAndFeel();
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
