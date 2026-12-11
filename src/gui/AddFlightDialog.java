package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import model.Flight;

/**
 * Modal dialog for inputting and validating new flight records.
 */
public class AddFlightDialog extends JDialog {

    private JTextField txtFlightNo;
    private JComboBox<Integer> comboArrival;
    private JComboBox<Integer> comboDeparture;
    private JButton btnSave;
    private JButton btnCancel;

    private Flight flight = null;
    private boolean confirmed = false;

    public AddFlightDialog(JFrame parent) {
        super(parent, "Add New Flight", true);
        initializeUI();
    }

    private void initializeUI() {
        setSize(400, 300);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());
        setResizable(false);

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(0, 81, 153));
        JLabel lblHeader = new JLabel("Enter Flight Details");
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setFont(lblHeader.getFont().deriveFont(16.0f));
        headerPanel.add(lblHeader);
        add(headerPanel, BorderLayout.NORTH);

        // Input Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);

        // Flight Number
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Flight Number (e.g. AI101):"), gbc);

        gbc.gridx = 1;
        txtFlightNo = new JTextField(12);
        formPanel.add(txtFlightNo, gbc);

        // Arrival Time
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Arrival Time (0-23):"), gbc);

        gbc.gridx = 1;
        Integer[] hours = new Integer[24];
        for (int i = 0; i < 24; i++) hours[i] = i;
        comboArrival = new JComboBox<>(hours);
        comboArrival.setSelectedItem(10); // Default default
        formPanel.add(comboArrival, gbc);

        // Departure Time
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Departure Time (0-23):"), gbc);

        gbc.gridx = 1;
        comboDeparture = new JComboBox<>(hours);
        comboDeparture.setSelectedItem(12); // Default default
        formPanel.add(comboDeparture, gbc);

        add(formPanel, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));

        btnSave = new JButton("Save Flight");
        btnCancel = new JButton("Cancel");

        // Styling Buttons
        btnSave.setBackground(new Color(0, 122, 255));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        btnCancel.setFocusPainted(false);

        btnSave.addActionListener(e -> onSave());
        btnCancel.addActionListener(e -> onCancel());

        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void onSave() {
        String flightNo = txtFlightNo.getText().trim();
        if (flightNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Flight Number cannot be empty.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int arrival = (Integer) comboArrival.getSelectedItem();
        int departure = (Integer) comboDeparture.getSelectedItem();

        if (departure <= arrival) {
            JOptionPane.showMessageDialog(this, "Departure time must be strictly after arrival time.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            flight = new Flight(flightNo, arrival, departure);
            confirmed = true;
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onCancel() {
        confirmed = false;
        dispose();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public Flight getFlight() {
        return flight;
    }
}
