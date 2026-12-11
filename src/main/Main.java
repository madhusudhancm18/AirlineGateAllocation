package main;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import gui.MainFrame;

/**
 * Entry point for the Airline Flight Scheduling and Gate Allocation System.
 */
public class Main {

    public static void main(String[] args) {
        // Run UI creation on the Event Dispatch Thread for thread safety
        SwingUtilities.invokeLater(() -> {
            try {
                // Set native system Look and Feel for modern native elements
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.out.println("Could not set system Look and Feel: " + e.getMessage());
            }

            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
