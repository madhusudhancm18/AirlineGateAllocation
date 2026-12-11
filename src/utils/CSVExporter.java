package utils;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import model.Flight;
import model.Gate;

/**
 * Utility class to export flight and scheduling data to CSV files.
 */
public class CSVExporter {

    /**
     * Exports a list of flights to a CSV file.
     *
     * @param filepath the destination file path
     * @param flights  the list of flights
     * @throws IOException if writing fails
     */
    public static void exportFlightsToCSV(String filepath, List<Flight> flights) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filepath))) {
            writer.println("Flight Number,Arrival Time,Departure Time");
            for (Flight flight : flights) {
                writer.printf("%s,%d,%d\n",
                        flight.getFlightNumber(),
                        flight.getArrivalTime(),
                        flight.getDepartureTime());
            }
        }
    }

    /**
     * Exports gate allocation results to a CSV file.
     *
     * @param filepath     the destination file path
     * @param algorithm    the name of the algorithm used
     * @param executionTime the execution time (in nanoseconds or milliseconds)
     * @param gates        the list of gates with allocated flights
     * @throws IOException if writing fails
     */
    public static void exportAllocationResultsToCSV(String filepath, String algorithm, String executionTime, List<Gate> gates) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filepath))) {
            writer.printf("Algorithm: %s\n", algorithm);
            writer.printf("Execution Time: %s\n", executionTime);
            writer.printf("Total Gates Used: %d\n\n", gates.size());
            
            writer.println("Gate Number,Flight Number,Arrival Time,Departure Time");
            for (Gate gate : gates) {
                for (Flight flight : gate.getAssignedFlights()) {
                    writer.printf("Gate %d,%s,%d,%d\n",
                            gate.getGateNumber(),
                            flight.getFlightNumber(),
                            flight.getArrivalTime(),
                            flight.getDepartureTime());
                }
            }
        }
    }
}
