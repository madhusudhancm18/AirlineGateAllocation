package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.TitledBorder;
import model.Gate;

/**
 * Component that displays algorithm execution times, gates utilized, comparison winner,
 * and a scrollable text report detailing gate-by-gate allocations.
 */
public class ResultPanel extends JPanel {

    private JLabel lblGreedyTime;
    private JLabel lblGreedyGates;
    private JLabel lblBBTime;
    private JLabel lblBBGates;
    private JLabel lblWinner;
    private JTextArea txtAllocations;

    private Color bgCardColor = new Color(245, 247, 250);
    private Color textDarkColor = new Color(33, 37, 41);
    private Color accentBlueColor = new Color(0, 102, 204);

    public ResultPanel() {
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(Color.WHITE);

        // Top Metrics Grid
        JPanel metricsGrid = new JPanel(new GridLayout(1, 2, 12, 12));
        metricsGrid.setBackground(Color.WHITE);

        // Greedy Card
        JPanel greedyCard = createMetricCard("Greedy Algorithm", true);
        metricsGrid.add(greedyCard);

        // Branch & Bound Card
        JPanel bbCard = createMetricCard("Branch & Bound Algorithm", false);
        metricsGrid.add(bbCard);

        // Winner Banner Panel
        JPanel winnerPanel = new JPanel(new BorderLayout());
        winnerPanel.setBackground(new Color(230, 242, 255));
        winnerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 215, 255), 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        lblWinner = new JLabel("Winner: N/A (Run algorithms to compare)");
        lblWinner.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblWinner.setForeground(new Color(0, 66, 128));
        lblWinner.setHorizontalAlignment(JLabel.CENTER);
        winnerPanel.add(lblWinner, BorderLayout.CENTER);

        // Top Wrapper
        JPanel topWrapper = new JPanel(new BorderLayout(10, 10));
        topWrapper.setBackground(Color.WHITE);
        topWrapper.add(metricsGrid, BorderLayout.CENTER);
        topWrapper.add(winnerPanel, BorderLayout.SOUTH);

        add(topWrapper, BorderLayout.NORTH);

        // Bottom Gate Allocations Report
        JPanel reportPanel = new JPanel(new BorderLayout());
        reportPanel.setBackground(Color.WHITE);
        reportPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                "Gate Allocation Output Detailed Log",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                accentBlueColor
        ));

        txtAllocations = new JTextArea();
        txtAllocations.setEditable(false);
        txtAllocations.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtAllocations.setText("Run Greedy or Branch & Bound to see gate allocation schedules.");
        txtAllocations.setBackground(new Color(250, 250, 250));
        txtAllocations.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JScrollPane scroll = new JScrollPane(txtAllocations);
        reportPanel.add(scroll, BorderLayout.CENTER);

        add(reportPanel, BorderLayout.CENTER);
    }

    private JPanel createMetricCard(String title, boolean isGreedy) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(bgCardColor);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(218, 224, 233), 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 4, 4, 4);

        // Title
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitle.setForeground(accentBlueColor);
        card.add(lblTitle, gbc);

        gbc.gridwidth = 1;

        // Execution Time
        gbc.gridy = 1;
        gbc.gridx = 0;
        JLabel lblTimeText = new JLabel("Execution Time:");
        lblTimeText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTimeText.setForeground(textDarkColor);
        card.add(lblTimeText, gbc);

        gbc.gridx = 1;
        JLabel lblTime = new JLabel("0.00 μs");
        lblTime.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTime.setForeground(textDarkColor);
        if (isGreedy) {
            lblGreedyTime = lblTime;
        } else {
            lblBBTime = lblTime;
        }
        card.add(lblTime, gbc);

        // Gates Used
        gbc.gridy = 2;
        gbc.gridx = 0;
        JLabel lblGatesText = new JLabel("Gates Used:");
        lblGatesText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblGatesText.setForeground(textDarkColor);
        card.add(lblGatesText, gbc);

        gbc.gridx = 1;
        JLabel lblGates = new JLabel("0");
        lblGates.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblGates.setForeground(textDarkColor);
        if (isGreedy) {
            lblGreedyGates = lblGates;
        } else {
            lblBBGates = lblGates;
        }
        card.add(lblGates, gbc);

        return card;
    }

    /**
     * Updates the UI with Greedy Algorithm execution results.
     */
    public void updateGreedyMetrics(long timeNs, int gatesUsed) {
        lblGreedyTime.setText(String.format("%,.2f μs", timeNs / 1000.0));
        lblGreedyGates.setText(String.valueOf(gatesUsed));
        checkWinner();
    }

    /**
     * Updates the UI with Branch and Bound execution results.
     */
    public void updateBBMetrics(long timeNs, int gatesUsed) {
        lblBBTime.setText(String.format("%,.2f μs", timeNs / 1000.0));
        lblBBGates.setText(String.valueOf(gatesUsed));
        checkWinner();
    }

    /**
     * Determines and displays the winner algorithm.
     */
    private void checkWinner() {
        String greedyTimeStr = lblGreedyTime.getText().replace(" μs", "").replace(",", "");
        String bbTimeStr = lblBBTime.getText().replace(" μs", "").replace(",", "");
        String greedyGatesStr = lblGreedyGates.getText();
        String bbGatesStr = lblBBGates.getText();

        try {
            double tGreedy = Double.parseDouble(greedyTimeStr);
            double tBB = Double.parseDouble(bbTimeStr);
            int gGreedy = Integer.parseInt(greedyGatesStr);
            int gBB = Integer.parseInt(bbGatesStr);

            if (tGreedy == 0.0 || tBB == 0.0) {
                lblWinner.setText("Winner: N/A (Run both algorithms to compare)");
                return;
            }

            if (gBB < gGreedy) {
                // Branch and Bound uses fewer gates - wins on optimality!
                lblWinner.setText("🏆 WINNER: Branch & Bound (Uses fewer gates: " + gBB + " vs " + gGreedy + ")");
            } else if (gGreedy < gBB) {
                lblWinner.setText("🏆 WINNER: Greedy (Uses fewer gates: " + gGreedy + " vs " + gBB + ")");
            } else {
                // Same number of gates - Greedy wins on speed!
                if (tGreedy < tBB) {
                    lblWinner.setText("🏆 WINNER: Greedy (Equal gates: " + gGreedy + ", but " + String.format("%.2f", tBB / tGreedy) + "x faster)");
                } else {
                    lblWinner.setText("🏆 WINNER: Branch & Bound (Equal gates: " + gBB + ", and somehow faster or equal!)");
                }
            }
        } catch (NumberFormatException e) {
            lblWinner.setText("Winner: N/A (Invalid numbers)");
        }
    }

    /**
     * Sets the detailed text log of gate allocations.
     */
    public void setAllocationLog(String algorithmName, List<Gate> gates) {
        StringBuilder sb = new StringBuilder();
        sb.append("=================================================================\n");
        sb.append(" GATE ALLOCATION RESULTS USING: ").append(algorithmName.toUpperCase()).append("\n");
        sb.append("=================================================================\n\n");
        sb.append("Total Gates Allocated: ").append(gates.size()).append("\n\n");

        for (Gate gate : gates) {
            sb.append(String.format("Gate %02d (Total Flights: %d):\n", gate.getGateNumber(), gate.getAssignedFlights().size()));
            for (model.Flight flight : gate.getAssignedFlights()) {
                sb.append(String.format("   ↳ Flight %-8s | Arrival: %02d:00 | Departure: %02d:00 (Duration: %d hr)\n",
                        flight.getFlightNumber(),
                        flight.getArrivalTime(),
                        flight.getDepartureTime(),
                        (flight.getDepartureTime() - flight.getArrivalTime())));
            }
            sb.append("\n");
        }
        txtAllocations.setText(sb.toString());
        txtAllocations.setCaretPosition(0);
    }

    /**
     * Resets metrics displays to default values.
     */
    public void reset() {
        lblGreedyTime.setText("0.00 μs");
        lblGreedyGates.setText("0");
        lblBBTime.setText("0.00 μs");
        lblBBGates.setText("0");
        lblWinner.setText("Winner: N/A (Run algorithms to compare)");
        txtAllocations.setText("Run Greedy or Branch & Bound to see gate allocation schedules.");
    }
}
