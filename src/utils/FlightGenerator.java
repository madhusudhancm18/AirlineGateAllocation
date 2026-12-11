package utils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import model.Flight;

/**
 * Utility class to generate random realistic flight datasets.
 */
public class FlightGenerator {

    private static final String[] AIRLINE_PREFIXES = {"AI", "AA", "DL", "BA", "EK", "SQ", "LH", "AF"};
    private static final Random RANDOM = new Random();

    /**
     * Generates a list of random flights.
     *
     * @param count the number of flights to generate
     * @return a list of generated flights
     */
    public static List<Flight> generateRandomFlights(int count) {
        List<Flight> flights = new ArrayList<>();
        Set<String> generatedNumbers = new HashSet<>();

        for (int i = 0; i < count; i++) {
            String flightNo = generateUniqueFlightNumber(generatedNumbers);
            
            // Random arrival time from 0 to 20
            int arrival = RANDOM.nextInt(21);
            
            // Random duration from 1 to 3 hours
            int duration = RANDOM.nextInt(3) + 1;
            int departure = arrival + duration;

            flights.add(new Flight(flightNo, arrival, departure));
        }

        return flights;
    }

    /**
     * Helper to generate a unique flight number.
     */
    private static String generateUniqueFlightNumber(Set<String> existingNumbers) {
        String prefix = AIRLINE_PREFIXES[RANDOM.nextInt(AIRLINE_PREFIXES.length)];
        while (true) {
            int number = RANDOM.nextInt(900) + 100; // 100 to 999
            String flightNo = prefix + number;
            if (existingNumbers.add(flightNo)) {
                return flightNo;
            }
        }
    }
}
