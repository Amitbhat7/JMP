import ui.MainFrame;

import javax.swing.*;

/**
 * Main application entry point for the Student Management System.
 * Initializes the modern Look & Feel and launches the main window on the EDT.
 */
public class Main {

    public static void main(String[] args) {
        // Set Look and Feel
        setupLookAndFeel();

        // Launch UI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                MainFrame frame = new MainFrame();
                frame.setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Fatal error launching Student Management System:\n" + e.getMessage(),
                        "Launch Error",
                        JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        });
    }

    /**
     * Initializes FlatLaf modern UI if available on the classpath,
     * otherwise falls back seamlessly to the Native System Look & Feel.
     */
    private static void setupLookAndFeel() {
        boolean flatLafLoaded = false;
        try {
            Class<?> flatLafClass = Class.forName("com.formdev.flatlaf.FlatLightLaf");
            flatLafClass.getMethod("setup").invoke(null);
            flatLafLoaded = true;
        } catch (Throwable ignored) {
            // FlatLaf not present or failed to initialize
        }

        if (!flatLafLoaded) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }

        // Set global UI properties for high DPI and crisp text rendering
        System.setProperty("sun.java2d.uiScale.enabled", "true");
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
    }
}
