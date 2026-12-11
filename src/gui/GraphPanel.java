package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import utils.GraphGenerator;

/**
 * Panel to host and display the performance evaluation graphs.
 * Initially shows an instructive prompt, which is replaced by live JFreeChart widgets.
 */
public class GraphPanel extends JPanel {

    private JPanel centerPanel;
    private JLabel lblPlaceholder;

    public GraphPanel() {
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Title
        JLabel lblTitle = new JLabel("Performance Benchmarking Charts", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(0, 81, 153));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        add(lblTitle, BorderLayout.NORTH);

        // Center Panel (where charts or placeholder goes)
        centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));

        lblPlaceholder = new JLabel(
                "<html><center>No Performance Data Loaded.<br>Click the <b>'Generate Graph'</b> button to run tests on datasets (5, 10, 15, 20 flights) and display charts.</center></html>",
                SwingConstants.CENTER
        );
        lblPlaceholder.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblPlaceholder.setForeground(Color.GRAY);
        centerPanel.add(lblPlaceholder, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    /**
     * Updates the panel with live charts generated from the performance metrics.
     */
    public void displayCharts(GraphGenerator.PerformanceMetrics metrics) {
        centerPanel.removeAll();
        
        // Generate JFreeChart panel
        JPanel chartsContainer = GraphGenerator.generateAndSavePerformanceGraphs(metrics);
        centerPanel.add(chartsContainer, BorderLayout.CENTER);

        // Repaint and revalidate to update GUI
        centerPanel.revalidate();
        centerPanel.repaint();
    }

    /**
     * Resets the graph display to the original placeholder prompt.
     */
    public void reset() {
        centerPanel.removeAll();
        centerPanel.add(lblPlaceholder, BorderLayout.CENTER);
        centerPanel.revalidate();
        centerPanel.repaint();
    }
}
