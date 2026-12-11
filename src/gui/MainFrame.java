package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import algorithms.BranchAndBoundAlgorithm;
import algorithms.GreedyAlgorithm;
import model.Flight;
import model.Gate;
import utils.CSVExporter;
import utils.FlightGenerator;
import utils.GraphGenerator;

/**
 * Main Frame of the application. Integrates all panels, tables, menus, controls,
 * and background timers to present a modern airline gate scheduling system.
 */
public class MainFrame extends JFrame {

    private List<Flight> flightsList;
    private DefaultTableModel tableModel;
    private JTable flightTable;
    private TableRowSorter<DefaultTableModel> tableSorter;

    // GUI panels
    private ResultPanel resultPanel;
    private GraphPanel graphPanel;
    private JTabbedPane rightTabbedPane;

    // Controls
    private JTextField txtFlightNo;
    private JComboBox<Integer> comboArrival;
    private JComboBox<Integer> comboDeparture;
    private JTextField txtSearch;
    private JCheckBox chkDarkTheme;

    // Status bar components
    private JLabel lblStatus;
    private JLabel lblTime;

    // State
    private boolean isDarkTheme = false;
    private GreedyAlgorithm.Result lastGreedyResult = null;
    private BranchAndBoundAlgorithm.Result lastBBResult = null;

    public MainFrame() {
        super("Airline Flight Scheduling and Gate Allocation System");
        flightsList = new ArrayList<>();
        initializeUI();
        loadSampleFlights();
        startClock();
    }

    private void initializeUI() {
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. Menu Bar
        setJMenuBar(createMenuBar());

        // 2. Header Panel
        add(createHeaderPanel(), BorderLayout.NORTH);

        // 3. Main Center Split Pane (Left: Controls & Table, Right: Tabs)
        JPanel leftPanel = createLeftPanel();
        JPanel rightPanel = createRightPanel();

        JSplitPane mainSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        mainSplitPane.setDividerLocation(550);
        mainSplitPane.setContinuousLayout(true);
        mainSplitPane.setBorder(BorderFactory.createEmptyBorder());
        add(mainSplitPane, BorderLayout.CENTER);

        // 4. Status Bar
        add(createStatusBar(), BorderLayout.SOUTH);

        // Set tooltips
        setToolTips();
    }

    // --- Header ---
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(0, 51, 102), getWidth(), 0, new Color(0, 102, 204));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        header.setLayout(new BorderLayout());
        header.setPreferredSize(new Dimension(getWidth(), 70));

        JLabel titleLabel = new JLabel(" ✈ Airline Flight Scheduling and Gate Allocation System", SwingConstants.LEFT);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        header.add(titleLabel, BorderLayout.CENTER);

        JLabel subTitleLabel = new JLabel("DAA Mini Project  ", SwingConstants.RIGHT);
        subTitleLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        subTitleLabel.setForeground(new Color(200, 220, 255));
        subTitleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));
        header.add(subTitleLabel, BorderLayout.EAST);

        return header;
    }

    // --- Left Panel (Controls + Table) ---
    private JPanel createLeftPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Add Flight Input Panel
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                "Flight Information Input Panel",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                new Color(0, 81, 153)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Flight Number
        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(new JLabel("Flight No:"), gbc);
        gbc.gridx = 1;
        txtFlightNo = new JTextField(8);
        inputPanel.add(txtFlightNo, gbc);

        // Arrival Time
        gbc.gridx = 2;
        inputPanel.add(new JLabel("Arrival Hr:"), gbc);
        gbc.gridx = 3;
        Integer[] hours = new Integer[24];
        for (int i = 0; i < 24; i++) hours[i] = i;
        comboArrival = new JComboBox<>(hours);
        comboArrival.setSelectedItem(10);
        inputPanel.add(comboArrival, gbc);

        // Departure Time
        gbc.gridx = 4;
        inputPanel.add(new JLabel("Departure Hr:"), gbc);
        gbc.gridx = 5;
        comboDeparture = new JComboBox<>(hours);
        comboDeparture.setSelectedItem(12);
        inputPanel.add(comboDeparture, gbc);

        // Buttons row
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 6;
        JPanel inputButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        JButton btnAdd = new JButton("Add Flight");
        JButton btnDelete = new JButton("Delete Selected");
        JButton btnClear = new JButton("Clear All");
        JButton btnGenerateRandom = new JButton("Generate Random (15)");

        // Theme checkbox
        chkDarkTheme = new JCheckBox("Dark Mode");
        chkDarkTheme.setFocusPainted(false);
        chkDarkTheme.addActionListener(e -> toggleTheme());

        // Stylings
        btnAdd.setBackground(new Color(40, 167, 69));
        btnAdd.setForeground(new Color(40, 167, 69));
        btnDelete.setBackground(new Color(220, 53, 69));
        btnDelete.setForeground(new Color(220, 53, 69));
        btnClear.setBackground(new Color(108, 117, 125));
        btnClear.setForeground(new Color(108, 117, 125));
        btnGenerateRandom.setBackground(new Color(23, 162, 184));
        btnGenerateRandom.setForeground(new Color(23, 162, 184));

        btnAdd.setFocusPainted(false);
        btnDelete.setFocusPainted(false);
        btnClear.setFocusPainted(false);
        btnGenerateRandom.setFocusPainted(false);

        btnAdd.addActionListener(e -> addFlightFromInput());
        btnDelete.addActionListener(e -> deleteSelectedFlight());
        btnClear.addActionListener(e -> clearAllFlights());
        btnGenerateRandom.addActionListener(e -> generateRandomDataset(15));

        inputButtons.add(btnAdd);
        inputButtons.add(btnDelete);
        inputButtons.add(btnClear);
        inputButtons.add(btnGenerateRandom);
        inputButtons.add(chkDarkTheme);
        inputPanel.add(inputButtons, gbc);

        panel.add(inputPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Search and Sort Panel
        JPanel searchSortPanel = new JPanel(new BorderLayout(5, 5));
        searchSortPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        
        JPanel searchContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        searchContainer.add(new JLabel("Search: "));
        txtSearch = new JTextField(15);
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filterTable(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filterTable(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filterTable(); }
        });
        searchContainer.add(txtSearch);
        searchSortPanel.add(searchContainer, BorderLayout.WEST);

        JPanel sortContainer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        JButton btnSortArrival = new JButton("Sort by Arrival");
        JButton btnSortNo = new JButton("Sort by Number");
        btnSortArrival.addActionListener(e -> sortFlights(true));
        btnSortNo.addActionListener(e -> sortFlights(false));
        sortContainer.add(btnSortArrival);
        sortContainer.add(btnSortNo);
        searchSortPanel.add(sortContainer, BorderLayout.EAST);

        panel.add(searchSortPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));

        // Table Panel
        tableModel = new DefaultTableModel(new Object[]{"Flight Number", "Arrival Time", "Departure Time"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        flightTable = new JTable(tableModel);
        flightTable.setFillsViewportHeight(true);
        flightTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        flightTable.setRowHeight(22);
        
        tableSorter = new TableRowSorter<>(tableModel);
        flightTable.setRowSorter(tableSorter);

        JScrollPane tableScroll = new JScrollPane(flightTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                "Flight List Table",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                new Color(0, 81, 153)
        ));
        panel.add(tableScroll);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Algorithms Action Control Panel
        JPanel algPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        algPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                "Algorithm Execution Controls",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                new Color(0, 81, 153)
        ));
        algPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JButton btnRunGreedy = new JButton("Run Greedy Algorithm");
        JButton btnRunBB = new JButton("Run Branch & Bound");
        JButton btnCompare = new JButton("Compare Algorithms");
        JButton btnGenGraph = new JButton("Generate Graphs");
        JButton btnExport = new JButton("Export CSV");
        JButton btnReset = new JButton("Reset App");

        btnRunGreedy.setBackground(new Color(0, 122, 255));
        btnRunGreedy.setForeground(new Color(0, 102, 204));
        btnRunBB.setBackground(new Color(102, 51, 153));
        btnRunBB.setForeground(new Color(102, 51, 153));
        btnCompare.setBackground(new Color(255, 128, 0));
        btnCompare.setForeground(new Color(204, 102, 0));
        
        btnRunGreedy.setFocusPainted(false);
        btnRunBB.setFocusPainted(false);
        btnCompare.setFocusPainted(false);
        btnGenGraph.setFocusPainted(false);
        btnExport.setFocusPainted(false);
        btnReset.setFocusPainted(false);

        btnRunGreedy.addActionListener(e -> runGreedy());
        btnRunBB.addActionListener(e -> runBranchAndBound());
        btnCompare.addActionListener(e -> runComparison());
        btnGenGraph.addActionListener(e -> generatePerformanceGraph());
        btnExport.addActionListener(e -> exportToCSV());
        btnReset.addActionListener(e -> resetApplication());

        algPanel.add(btnRunGreedy);
        algPanel.add(btnRunBB);
        algPanel.add(btnCompare);
        algPanel.add(btnGenGraph);
        algPanel.add(btnExport);
        algPanel.add(btnReset);

        panel.add(algPanel);

        return panel;
    }

    // --- Right Panel (Tabs) ---
    private JPanel createRightPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 10));

        rightTabbedPane = new JTabbedPane();
        rightTabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 12));

        resultPanel = new ResultPanel();
        graphPanel = new GraphPanel();

        rightTabbedPane.addTab("Scheduling Results", resultPanel);
        rightTabbedPane.addTab("Performance Comparison Graphs", graphPanel);

        panel.add(rightTabbedPane, BorderLayout.CENTER);
        return panel;
    }

    // --- Status Bar ---
    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setPreferredSize(new Dimension(getWidth(), 25));
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));

        lblStatus = new JLabel(" Ready");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        JLabel lblProject = new JLabel("Airline Flight Scheduling & Gate Allocation Mini Project  ");
        lblProject.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblProject.setHorizontalAlignment(JLabel.CENTER);

        lblTime = new JLabel("Time: --:--:--  ");
        lblTime.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        bar.add(lblStatus, BorderLayout.WEST);
        bar.add(lblProject, BorderLayout.CENTER);
        bar.add(lblTime, BorderLayout.EAST);

        return bar;
    }

    // --- Menu Bar ---
    private JMenuBar createMenuBar() {
        JMenuBar mb = new JMenuBar();

        // File Menu
        JMenu mFile = new JMenu("File");
        mFile.setMnemonic(KeyEvent.VK_F);

        JMenuItem miNew = new JMenuItem("New (Add Flight)", KeyEvent.VK_N);
        miNew.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, ActionEvent.CTRL_MASK));
        miNew.addActionListener(e -> {
            AddFlightDialog dialog = new AddFlightDialog(this);
            dialog.setVisible(true);
            if (dialog.isConfirmed() && dialog.getFlight() != null) {
                addFlight(dialog.getFlight());
            }
        });

        JMenuItem miSave = new JMenuItem("Save List...", KeyEvent.VK_S);
        miSave.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.CTRL_MASK));
        miSave.addActionListener(e -> saveFlightList());

        JMenuItem miExport = new JMenuItem("Export CSV...", KeyEvent.VK_E);
        miExport.addActionListener(e -> exportToCSV());

        JMenuItem miExit = new JMenuItem("Exit", KeyEvent.VK_Q);
        miExit.addActionListener(e -> exitApp());

        mFile.add(miNew);
        mFile.add(miSave);
        mFile.add(miExport);
        mFile.addSeparator();
        mFile.add(miExit);

        // Algorithms Menu
        JMenu mAlg = new JMenu("Algorithms");
        mAlg.setMnemonic(KeyEvent.VK_A);

        JMenuItem miGreedy = new JMenuItem("Run Greedy");
        miGreedy.addActionListener(e -> runGreedy());

        JMenuItem miBB = new JMenuItem("Run Branch and Bound");
        miBB.addActionListener(e -> runBranchAndBound());

        JMenuItem miCompare = new JMenuItem("Compare Both");
        miCompare.addActionListener(e -> runComparison());

        mAlg.add(miGreedy);
        mAlg.add(miBB);
        mAlg.addSeparator();
        mAlg.add(miCompare);

        // Help Menu
        JMenu mHelp = new JMenu("Help");
        mHelp.setMnemonic(KeyEvent.VK_H);

        JMenuItem miAbout = new JMenuItem("About", KeyEvent.VK_B);
        miAbout.addActionListener(e -> showAboutDialog());

        mHelp.add(miAbout);

        mb.add(mFile);
        mb.add(mAlg);
        mb.add(mHelp);

        return mb;
    }

    // --- Controller Actions & Core Logic ---

    private void loadSampleFlights() {
        // AI101 10 12
        // AI102 11 13
        // AI103 12 14
        // AI104 13 15
        // AI105 14 16
        addFlight(new Flight("AI101", 10, 12));
        addFlight(new Flight("AI102", 11, 13));
        addFlight(new Flight("AI103", 12, 14));
        addFlight(new Flight("AI104", 13, 15));
        addFlight(new Flight("AI105", 14, 16));
        updateStatus("Sample flights loaded successfully.");
    }

    private void addFlight(Flight f) {
        if (flightsList.contains(f)) {
            JOptionPane.showMessageDialog(this, "Flight Number " + f.getFlightNumber() + " already exists in the schedule.", "Duplicate Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        flightsList.add(f);
        tableModel.addRow(new Object[]{f.getFlightNumber(), f.getArrivalTime() + ":00", f.getDepartureTime() + ":00"});
        updateStatus("Flight " + f.getFlightNumber() + " added.");
    }

    private void addFlightFromInput() {
        String flightNo = txtFlightNo.getText().trim();
        if (flightNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a valid Flight Number.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int arrival = (Integer) comboArrival.getSelectedItem();
        int departure = (Integer) comboDeparture.getSelectedItem();

        if (departure <= arrival) {
            JOptionPane.showMessageDialog(this, "Departure time must be strictly after arrival time.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Flight f = new Flight(flightNo, arrival, departure);
            addFlight(f);
            txtFlightNo.setText("");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedFlight() {
        int selectedRow = flightTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a flight row in the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Convert sorter index to model index
        int modelRow = flightTable.convertRowIndexToModel(selectedRow);
        String flightNo = (String) tableModel.getValueAt(modelRow, 0);

        int choice = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to delete Flight " + flightNo + "?", 
                "Confirm Deletion", 
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            flightsList.removeIf(f -> f.getFlightNumber().equals(flightNo));
            tableModel.removeRow(modelRow);
            updateStatus("Flight " + flightNo + " deleted.");
            clearAllocationResults();
        }
    }

    private void clearAllFlights() {
        if (flightsList.isEmpty()) return;

        int choice = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to clear all flights from the schedule?", 
                "Confirm Clear All", 
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            flightsList.clear();
            tableModel.setRowCount(0);
            updateStatus("All flights cleared.");
            clearAllocationResults();
        }
    }

    private void clearAllocationResults() {
        lastGreedyResult = null;
        lastBBResult = null;
        resultPanel.reset();
        graphPanel.reset();
    }

    private void generateRandomDataset(int count) {
        clearAllFlightsNoPrompt();
        List<Flight> randoms = FlightGenerator.generateRandomFlights(count);
        for (Flight f : randoms) {
            addFlight(f);
        }
        updateStatus("Generated " + count + " random flight entries.");
    }

    private void clearAllFlightsNoPrompt() {
        flightsList.clear();
        tableModel.setRowCount(0);
        clearAllocationResults();
    }

    private void filterTable() {
        String query = txtSearch.getText().trim();
        if (query.isEmpty()) {
            tableSorter.setRowFilter(null);
        } else {
            tableSorter.setRowFilter(RowFilter.regexFilter("(?i)" + query, 0));
        }
    }

    private void sortFlights(boolean byArrival) {
        if (flightsList.isEmpty()) return;
        if (byArrival) {
            Collections.sort(flightsList);
        } else {
            flightsList.sort((f1, f2) -> f1.getFlightNumber().compareTo(f2.getFlightNumber()));
        }
        // Refresh table model
        tableModel.setRowCount(0);
        for (Flight f : flightsList) {
            tableModel.addRow(new Object[]{f.getFlightNumber(), f.getArrivalTime() + ":00", f.getDepartureTime() + ":00"});
        }
        updateStatus("Flights sorted by " + (byArrival ? "arrival time" : "flight number") + ".");
    }

    private void runGreedy() {
        if (flightsList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Flight schedule is empty. Please add flights first.", "No Flights", JOptionPane.WARNING_MESSAGE);
            return;
        }
        GreedyAlgorithm greedy = new GreedyAlgorithm();
        lastGreedyResult = greedy.solve(flightsList);
        
        resultPanel.updateGreedyMetrics(lastGreedyResult.getExecutionTimeNs(), lastGreedyResult.getGatesUsed());
        resultPanel.setAllocationLog("Greedy Algorithm", lastGreedyResult.getGates());
        
        rightTabbedPane.setSelectedIndex(0);
        updateStatus("Greedy algorithm executed successfully.");
    }

    private void runBranchAndBound() {
        if (flightsList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Flight schedule is empty. Please add flights first.", "No Flights", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BranchAndBoundAlgorithm bb = new BranchAndBoundAlgorithm();
        lastBBResult = bb.solve(flightsList);

        resultPanel.updateBBMetrics(lastBBResult.getExecutionTimeNs(), lastBBResult.getGatesUsed());
        resultPanel.setAllocationLog("Branch & Bound Algorithm", lastBBResult.getGates());

        rightTabbedPane.setSelectedIndex(0);
        updateStatus("Branch and Bound algorithm executed successfully.");
    }

    private void runComparison() {
        if (flightsList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Flight schedule is empty. Please add flights first.", "No Flights", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        GreedyAlgorithm greedy = new GreedyAlgorithm();
        lastGreedyResult = greedy.solve(flightsList);
        resultPanel.updateGreedyMetrics(lastGreedyResult.getExecutionTimeNs(), lastGreedyResult.getGatesUsed());

        BranchAndBoundAlgorithm bb = new BranchAndBoundAlgorithm();
        lastBBResult = bb.solve(flightsList);
        resultPanel.updateBBMetrics(lastBBResult.getExecutionTimeNs(), lastBBResult.getGatesUsed());

        resultPanel.setAllocationLog("Comparison Mode (B&B Shown)", lastBBResult.getGates());
        rightTabbedPane.setSelectedIndex(0);
        updateStatus("Comparison complete. Both algorithms executed.");
    }

    private void generatePerformanceGraph() {
        // This runs the full benchmarks across sizes 5, 10, 15, 20
        updateStatus("Running performance benchmarks for 5, 10, 15, 20 flights...");
        
        // Run benchmarks and generate graphs
        GraphGenerator.PerformanceMetrics metrics = new GraphGenerator.PerformanceMetrics();
        graphPanel.displayCharts(metrics);
        
        rightTabbedPane.setSelectedIndex(1);
        updateStatus("Performance graphs generated successfully.");
        
        // Show comparison values
        JOptionPane.showMessageDialog(this, 
                String.format("Benchmark Complete!\n\n" +
                        "Results (Greedy vs B&B):\n" +
                        "Size 5:   %d gates (%.1f μs)  vs  %d gates (%.1f μs)\n" +
                        "Size 10:  %d gates (%.1f μs)  vs  %d gates (%.1f μs)\n" +
                        "Size 15:  %d gates (%.1f μs)  vs  %d gates (%.1f μs)\n" +
                        "Size 20:  %d gates (%.1f μs)  vs  %d gates (%.1f μs)\n",
                        metrics.greedyGates[0], metrics.greedyTime[0], metrics.bbGates[0], metrics.bbTime[0],
                        metrics.greedyGates[1], metrics.greedyTime[1], metrics.bbGates[1], metrics.bbTime[1],
                        metrics.greedyGates[2], metrics.greedyTime[2], metrics.bbGates[2], metrics.bbTime[2],
                        metrics.greedyGates[3], metrics.greedyTime[3], metrics.bbGates[3], metrics.bbTime[3]
                ),
                "Benchmark Metrics summary",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void exportToCSV() {
        if (flightsList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There is no flight data to export.", "Export Empty", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Export Flight Allocations");
        fc.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        int userSelection = fc.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fc.getSelectedFile();
            String path = fileToSave.getAbsolutePath();
            if (!path.toLowerCase().endsWith(".csv")) {
                path += ".csv";
            }

            try {
                if (lastBBResult != null) {
                    CSVExporter.exportAllocationResultsToCSV(path, "Branch and Bound", 
                            String.format("%.2f μs", lastBBResult.getExecutionTimeNs() / 1000.0), 
                            lastBBResult.getGates());
                    updateStatus("Exported Branch & Bound results to " + fileToSave.getName());
                } else if (lastGreedyResult != null) {
                    CSVExporter.exportAllocationResultsToCSV(path, "Greedy", 
                            String.format("%.2f μs", lastGreedyResult.getExecutionTimeNs() / 1000.0), 
                            lastGreedyResult.getGates());
                    updateStatus("Exported Greedy results to " + fileToSave.getName());
                } else {
                    // Export raw list
                    CSVExporter.exportFlightsToCSV(path, flightsList);
                    updateStatus("Exported raw flights list to " + fileToSave.getName());
                }
                JOptionPane.showMessageDialog(this, "CSV file exported successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Failed to write CSV: " + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveFlightList() {
        // Save the flights list to a custom CSV file format
        exportToCSV();
    }

    private void resetApplication() {
        int choice = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to reset the application? This clears all data and settings.", 
                "Reset Confirmation", 
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            clearAllFlightsNoPrompt();
            txtFlightNo.setText("");
            txtSearch.setText("");
            comboArrival.setSelectedItem(10);
            comboDeparture.setSelectedItem(12);
            chkDarkTheme.setSelected(false);
            isDarkTheme = false;
            applyTheme(this);
            loadSampleFlights();
            updateStatus("Application reset to default state.");
        }
    }

    private void exitApp() {
        int choice = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to exit the application?", 
                "Exit Application", 
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    // --- Dynamic Clock ---
    private void startClock() {
        Timer timer = new Timer(1000, new ActionListener() {
            private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            @Override
            public void actionPerformed(ActionEvent e) {
                lblTime.setText("Time: " + sdf.format(new Date()) + "  ");
            }
        });
        timer.start();
    }

    private void updateStatus(String status) {
        lblStatus.setText(" Status: " + status);
    }

    // --- Tooltips ---
    private void setToolTips() {
        txtFlightNo.setToolTipText("Enter a unique airline flight number, e.g., AI101");
        comboArrival.setToolTipText("Select the hour the flight arrives (0-23)");
        comboDeparture.setToolTipText("Select the hour the flight departs (0-23)");
        txtSearch.setToolTipText("Type flight number here to filter rows dynamically");
        chkDarkTheme.setToolTipText("Toggle application interface styling between Dark and Light mode");
    }

    // --- Custom Theme System ---
    private void toggleTheme() {
        isDarkTheme = chkDarkTheme.isSelected();
        applyTheme(this);
        revalidate();
        repaint();
        updateStatus("Theme changed to " + (isDarkTheme ? "Dark Mode" : "Light Mode") + ".");
    }

    private void applyTheme(Component comp) {
        Color darkBg = new Color(30, 30, 30);
        Color darkContainerBg = new Color(45, 45, 45);
        Color darkText = new Color(220, 220, 220);

        Color lightBg = Color.WHITE;
        Color lightContainerBg = new Color(240, 240, 240);
        Color lightText = new Color(33, 37, 41);

        if (comp instanceof JFrame || comp instanceof JDialog) {
            comp.setBackground(isDarkTheme ? darkBg : lightBg);
            Container contentPane = null;
            if (comp instanceof JFrame) contentPane = ((JFrame) comp).getContentPane();
            if (comp instanceof JDialog) contentPane = ((JDialog) comp).getContentPane();
            if (contentPane != null) {
                applyThemeToContainer(contentPane, darkBg, darkContainerBg, darkText, lightBg, lightContainerBg, lightText);
            }
        }
    }

    private void applyThemeToContainer(Container container, Color darkBg, Color darkContainerBg, Color darkText,
                                       Color lightBg, Color lightContainerBg, Color lightText) {
        
        container.setBackground(isDarkTheme ? darkBg : lightBg);
        
        for (Component child : container.getComponents()) {
            // Apply recursively first
            if (child instanceof Container) {
                applyThemeToContainer((Container) child, darkBg, darkContainerBg, darkText, lightBg, lightContainerBg, lightText);
            }

            // Apply styling specific to controls
            if (child instanceof JPanel) {
                JPanel jp = (JPanel) child;
                jp.setBackground(isDarkTheme ? darkContainerBg : lightBg);
                // Handle border titles if any
                if (jp.getBorder() instanceof TitledBorder) {
                    TitledBorder tb = (TitledBorder) jp.getBorder();
                    tb.setTitleColor(isDarkTheme ? Color.WHITE : new Color(0, 81, 153));
                }
            } else if (child instanceof JLabel) {
                JLabel jl = (JLabel) child;
                // Don't color the main header label, which should stay white
                if (!jl.getForeground().equals(Color.WHITE)) {
                    jl.setForeground(isDarkTheme ? darkText : lightText);
                }
            } else if (child instanceof JTextField) {
                JTextField jtf = (JTextField) child;
                jtf.setBackground(isDarkTheme ? darkBg : Color.WHITE);
                jtf.setForeground(isDarkTheme ? Color.WHITE : lightText);
                jtf.setCaretColor(isDarkTheme ? Color.WHITE : Color.BLACK);
            } else if (child instanceof JComboBox) {
                JComboBox<?> jcb = (JComboBox<?>) child;
                jcb.setBackground(isDarkTheme ? darkBg : Color.WHITE);
                jcb.setForeground(isDarkTheme ? Color.WHITE : lightText);
            } else if (child instanceof JCheckBox) {
                JCheckBox jc = (JCheckBox) child;
                jc.setBackground(isDarkTheme ? darkContainerBg : lightBg);
                jc.setForeground(isDarkTheme ? darkText : lightText);
            } else if (child instanceof JTable) {
                JTable jt = (JTable) child;
                jt.setBackground(isDarkTheme ? darkBg : Color.WHITE);
                jt.setForeground(isDarkTheme ? Color.WHITE : lightText);
                jt.setGridColor(isDarkTheme ? Color.DARK_GRAY : Color.LIGHT_GRAY);
                jt.getTableHeader().setBackground(isDarkTheme ? darkContainerBg : Color.LIGHT_GRAY);
                jt.getTableHeader().setForeground(isDarkTheme ? Color.WHITE : Color.BLACK);
            } else if (child instanceof JScrollPane) {
                JScrollPane js = (JScrollPane) child;
                js.getViewport().setBackground(isDarkTheme ? darkBg : lightBg);
                if (js.getBorder() instanceof TitledBorder) {
                    TitledBorder tb = (TitledBorder) js.getBorder();
                    tb.setTitleColor(isDarkTheme ? Color.WHITE : new Color(0, 81, 153));
                }
            } else if (child instanceof JButton) {
                JButton jb = (JButton) child;
                if (isDarkTheme) {
                    jb.setBackground(new Color(60, 60, 60));
                    jb.setForeground(Color.WHITE);
                } else {
                    String text = jb.getText();
                    if (text.equals("Add Flight")) {
                        jb.setBackground(new Color(40, 167, 69));
                        jb.setForeground(new Color(40, 167, 69));
                    } else if (text.equals("Delete Selected")) {
                        jb.setBackground(new Color(220, 53, 69));
                        jb.setForeground(new Color(220, 53, 69));
                    } else if (text.equals("Clear All")) {
                        jb.setBackground(new Color(108, 117, 125));
                        jb.setForeground(new Color(108, 117, 125));
                    } else if (text.contains("Random")) {
                        jb.setBackground(new Color(23, 162, 184));
                        jb.setForeground(new Color(23, 162, 184));
                    } else if (text.contains("Greedy")) {
                        jb.setBackground(new Color(0, 122, 255));
                        jb.setForeground(new Color(0, 102, 204));
                    } else if (text.contains("Bound")) {
                        jb.setBackground(new Color(102, 51, 153));
                        jb.setForeground(new Color(102, 51, 153));
                    } else if (text.contains("Compare")) {
                        jb.setBackground(new Color(255, 128, 0));
                        jb.setForeground(new Color(204, 102, 0));
                    } else {
                        jb.setBackground(null);
                        jb.setForeground(Color.BLACK);
                    }
                }
            }
        }
    }

    // --- About Dialog ---
    private void showAboutDialog() {
        JDialog about = new JDialog(this, "About System", true);
        about.setSize(450, 420);
        about.setLocationRelativeTo(this);
        about.setLayout(new BorderLayout());

        JPanel header = new JPanel();
        header.setBackground(new Color(0, 81, 153));
        JLabel title = new JLabel("Airline Flight Scheduling System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        header.add(title);
        about.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.insets = new Insets(4, 4, 4, 4);

        String[][] details = {
            {"Project Name:", "Airline Flight Scheduling and Gate Allocation System"},
            {"Scope:", "Design and Analysis of Algorithms (DAA) Mini Project"},
            {"Department:", "Computer Science and Engineering"},
            {"Algorithms Used:", "1. Greedy Algorithm,  2. Branch and Bound"},
            {"Time Complexities:", ""},
            {"   - Greedy:", "Average/Worst: O(n log n)"},
            {"   - Branch & Bound:", "Worst Case: Exponential / NP-hard SearchSpace"},
            {"Developer:", "Computer Science Student"},
            {"Language:", "Java 17+ (Swing & JFreeChart)"}
        };

        int row = 0;
        for (String[] detail : details) {
            gbc.gridy = row++;
            gbc.gridx = 0;
            JLabel lblKey = new JLabel(detail[0]);
            lblKey.setFont(new Font("Segoe UI", Font.BOLD, 12));
            content.add(lblKey, gbc);

            gbc.gridx = 1;
            JLabel lblVal = new JLabel(detail[1]);
            lblVal.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            content.add(lblVal, gbc);
        }

        about.add(content, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnClose = new JButton("Close");
        btnClose.addActionListener(e -> about.dispose());
        footer.add(btnClose);
        about.add(footer, BorderLayout.SOUTH);

        about.setVisible(true);
    }
}
