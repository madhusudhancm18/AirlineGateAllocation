package algorithms;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import model.Flight;
import model.Gate;

/**
 * Branch and Bound Algorithm implementation for the gate allocation problem.
 * Explores all possible allocations, pruning paths that cannot beat the current best solution.
 */
public class BranchAndBoundAlgorithm {

    private List<Flight> flights;
    private int[] bestAssignment;
    private int bestGatesUsed;
    private int lowerBound;

    /**
     * Result class to wrap the allocation details and performance metrics.
     */
    public static class Result {
        private final List<Gate> gates;
        private final long executionTimeNs;

        public Result(List<Gate> gates, long executionTimeNs) {
            this.gates = gates;
            this.executionTimeNs = executionTimeNs;
        }

        public List<Gate> getGates() {
            return gates;
        }

        public int getGatesUsed() {
            return gates.size();
        }

        public long getExecutionTimeNs() {
            return executionTimeNs;
        }
    }

    /**
     * Runs the branch and bound gate allocation algorithm.
     *
     * @param inputFlights the list of flights to allocate
     * @return the result containing gates and performance metrics
     */
    public Result solve(List<Flight> inputFlights) {
        if (inputFlights == null || inputFlights.isEmpty()) {
            return new Result(new ArrayList<>(), 0);
        }

        long startTime = System.nanoTime();

        // Copy and sort flights by arrival time
        this.flights = new ArrayList<>(inputFlights);
        Collections.sort(this.flights);

        int n = flights.size();
        this.bestAssignment = new int[n];
        
        // Step 1: Compute a quick upper bound using a Greedy pass
        GreedyAlgorithm greedy = new GreedyAlgorithm();
        GreedyAlgorithm.Result greedyResult = greedy.solve(this.flights);
        this.bestGatesUsed = greedyResult.getGatesUsed();
        
        // Map greedy's gate assignments as our starting best assignment
        // greedyResult contains Gates. We can map flights to gate indexes.
        List<Gate> greedyGates = greedyResult.getGates();
        for (int i = 0; i < n; i++) {
            Flight f = this.flights.get(i);
            for (int g = 0; g < greedyGates.size(); g++) {
                if (greedyGates.get(g).getAssignedFlights().contains(f)) {
                    this.bestAssignment[i] = g;
                    break;
                }
            }
        }

        // Step 2: Compute lower bound (max overlapping flights at any point)
        this.lowerBound = calculateMaxOverlap(this.flights);

        // Step 3: Run the Branch & Bound search if greedy isn't already at the lower bound
        if (this.bestGatesUsed > this.lowerBound) {
            int[] currentAssignment = new int[n];
            Arrays.fill(currentAssignment, -1);
            search(0, 0, currentAssignment);
        }

        // Step 4: Reconstruct the optimal Gates list from bestAssignment
        List<Gate> optimalGates = new ArrayList<>();
        for (int g = 0; g < this.bestGatesUsed; g++) {
            optimalGates.add(new Gate(g + 1));
        }
        for (int i = 0; i < n; i++) {
            int assignedGateIdx = this.bestAssignment[i];
            optimalGates.get(assignedGateIdx).assignFlight(this.flights.get(i));
        }

        // Clean up empty gates if any (should not occur, but safe practice)
        optimalGates.removeIf(gate -> gate.getAssignedFlights().isEmpty());

        long endTime = System.nanoTime();
        long duration = endTime - startTime;

        return new Result(optimalGates, duration);
    }

    /**
     * Recursive search method with bounding.
     *
     * @param flightIndex       index of the current flight to assign
     * @param currentGatesUsed  number of gates used in the current branch
     * @param currentAssignment the current assignment mapping
     */
    private void search(int flightIndex, int currentGatesUsed, int[] currentAssignment) {
        // Bounding: prune if current gate count already equals or exceeds our best upper bound
        if (currentGatesUsed >= bestGatesUsed) {
            return;
        }

        // Base case: all flights assigned successfully
        if (flightIndex == flights.size()) {
            if (currentGatesUsed < bestGatesUsed) {
                bestGatesUsed = currentGatesUsed;
                bestAssignment = currentAssignment.clone();
            }
            return;
        }

        // Early exit: if we have found a solution matching the lower bound, we can stop searching
        if (bestGatesUsed == lowerBound) {
            return;
        }

        Flight currentFlight = flights.get(flightIndex);

        // Try assigning to existing active gates
        for (int g = 0; g < currentGatesUsed; g++) {
            if (isGateAvailableForFlight(g, currentFlight, currentAssignment, flightIndex)) {
                currentAssignment[flightIndex] = g;
                search(flightIndex + 1, currentGatesUsed, currentAssignment);
                currentAssignment[flightIndex] = -1; // Backtrack
            }
        }

        // Try assigning to a brand new gate
        if (currentGatesUsed + 1 < bestGatesUsed) {
            currentAssignment[flightIndex] = currentGatesUsed;
            search(flightIndex + 1, currentGatesUsed + 1, currentAssignment);
            currentAssignment[flightIndex] = -1; // Backtrack
        }
    }

    /**
     * Checks if a gate is available for a flight (has no overlapping flights assigned to it).
     */
    private boolean isGateAvailableForFlight(int gateId, Flight flight, int[] assignment, int limit) {
        for (int i = 0; i < limit; i++) {
            if (assignment[i] == gateId) {
                if (flights.get(i).overlapsWith(flight)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Helper to compute the maximum number of overlapping flights at any point in time.
     * This acts as the mathematical lower bound (chromatic number of interval graph).
     */
    private int calculateMaxOverlap(List<Flight> sortedFlights) {
        if (sortedFlights.isEmpty()) return 0;

        int n = sortedFlights.size();
        int[] arrivals = new int[n];
        int[] departures = new int[n];

        for (int i = 0; i < n; i++) {
            arrivals[i] = sortedFlights.get(i).getArrivalTime();
            departures[i] = sortedFlights.get(i).getDepartureTime();
        }

        Arrays.sort(arrivals);
        Arrays.sort(departures);

        int gatesNeeded = 0;
        int maxGates = 0;
        int i = 0, j = 0;

        while (i < n && j < n) {
            if (arrivals[i] < departures[j]) {
                gatesNeeded++;
                if (gatesNeeded > maxGates) {
                    maxGates = gatesNeeded;
                }
                i++;
            } else {
                gatesNeeded--;
                j++;
            }
        }

        return maxGates;
    }
}
