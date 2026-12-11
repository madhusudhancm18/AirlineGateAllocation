package utils;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.swing.JPanel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import algorithms.BranchAndBoundAlgorithm;
import algorithms.GreedyAlgorithm;
import model.Flight;

/**
 * Utility class to run performance evaluations and generate comparison charts using JFreeChart.
 */
public class GraphGenerator {

    /**
     * Performance data container.
     */
    public static class PerformanceMetrics {
        public final int[] sizes = {5, 10, 15, 20};
        public final double[] greedyTime = new double[4]; // in microseconds
        public final double[] bbTime = new double[4];     // in microseconds
        public final int[] greedyGates = new int[4];
        public final int[] bbGates = new int[4];
    }

    /**
     * Runs performance tests on generated flight datasets and produces comparison charts.
     *
     * @param metrics the container to write test results to
     * @return a JPanel displaying the generated charts side by side
     */
    public static JPanel generateAndSavePerformanceGraphs(PerformanceMetrics metrics) {
        // Run tests for sizes 5, 10, 15, 20
        GreedyAlgorithm greedyAlg = new GreedyAlgorithm();
        BranchAndBoundAlgorithm bbAlg = new BranchAndBoundAlgorithm();

        for (int i = 0; i < metrics.sizes.length; i++) {
            int size = metrics.sizes[i];
            // Generate a dataset of size
            List<Flight> dataset = FlightGenerator.generateRandomFlights(size);

            // Warm up and run Greedy
            GreedyAlgorithm.Result gr = greedyAlg.solve(dataset);
            metrics.greedyTime[i] = gr.getExecutionTimeNs() / 1000.0; // convert to microseconds
            metrics.greedyGates[i] = gr.getGatesUsed();

            // Run B&B
            BranchAndBoundAlgorithm.Result bbr = bbAlg.solve(dataset);
            metrics.bbTime[i] = bbr.getExecutionTimeNs() / 1000.0; // convert to microseconds
            metrics.bbGates[i] = bbr.getGatesUsed();
        }

        // Create datasets for JFreeChart
        DefaultCategoryDataset timeDataset = new DefaultCategoryDataset();
        DefaultCategoryDataset gateDataset = new DefaultCategoryDataset();

        for (int i = 0; i < metrics.sizes.length; i++) {
            String sizeLabel = String.valueOf(metrics.sizes[i]);
            
            timeDataset.addValue(metrics.greedyTime[i], "Greedy (μs)", sizeLabel);
            timeDataset.addValue(metrics.bbTime[i], "Branch & Bound (μs)", sizeLabel);

            gateDataset.addValue(metrics.greedyGates[i], "Greedy", sizeLabel);
            gateDataset.addValue(metrics.bbGates[i], "Branch & Bound", sizeLabel);
        }

        // Create Charts
        JFreeChart timeChart = ChartFactory.createLineChart(
                "Execution Time Comparison",
                "Number of Flights",
                "Execution Time (Microseconds)",
                timeDataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );
        timeChart.setBackgroundPaint(Color.WHITE);

        JFreeChart gateChart = ChartFactory.createBarChart(
                "Gate Utilization Comparison",
                "Number of Flights",
                "Gates Used",
                gateDataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );
        gateChart.setBackgroundPaint(Color.WHITE);

        // Save Charts as PNGs
        try {
            File imagesDir = new File("resources/images");
            if (!imagesDir.exists()) {
                imagesDir.mkdirs();
            }
            ChartUtils.saveChartAsPNG(new File(imagesDir, "execution_time_chart.png"), timeChart, 500, 350);
            ChartUtils.saveChartAsPNG(new File(imagesDir, "gate_utilization_chart.png"), gateChart, 500, 350);
        } catch (IOException e) {
            System.err.println("Error saving performance charts: " + e.getMessage());
        }

        // Display charts in JPanels
        JPanel panel = new JPanel(new GridLayout(1, 2, 15, 0));
        panel.setBackground(Color.WHITE);

        ChartPanel timeChartPanel = new ChartPanel(timeChart);
        timeChartPanel.setPreferredSize(new Dimension(500, 350));
        timeChartPanel.setBackground(Color.WHITE);

        ChartPanel gateChartPanel = new ChartPanel(gateChart);
        gateChartPanel.setPreferredSize(new Dimension(500, 350));
        gateChartPanel.setBackground(Color.WHITE);

        panel.add(timeChartPanel);
        panel.add(gateChartPanel);

        return panel;
    }
}
