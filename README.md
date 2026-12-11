# Airline Flight Scheduling and Gate Allocation System

A Java-based application that allocates airport gates to flights using **Greedy Algorithm** and **Branch and Bound Algorithm**. The system provides a graphical interface to manage flights, compare algorithm performance, visualize results, and export scheduling data.

## Project Status

**Status:** Implementation completed; final testing and documentation in progress.

## Overview

Airline airports handle multiple flights arriving and departing at different times. Each flight requires a gate, and two flights with overlapping time intervals cannot use the same gate.

This project implements two algorithmic approaches to allocate gates while minimizing the number of gates required.

## Features

- Add and manage flight details.
- Generate random flight datasets.
- Allocate gates using Greedy Algorithm.
- Allocate gates using Branch and Bound Algorithm.
- Compare execution time and number of gates used.
- Visualize algorithm performance using charts.
- Export flight and allocation details to CSV.
- Interactive Java Swing graphical user interface.

## Algorithms Used

### 1. Greedy Algorithm

- Sorts flights based on arrival time.
- Assigns each flight to the first available gate.
- Creates a new gate when no existing gate is available.
- Provides an efficient solution for interval-based gate allocation.

### 2. Branch and Bound Algorithm

- Uses an initial feasible solution as an upper bound.
- Calculates a lower bound using overlapping flight intervals.
- Uses recursive search and pruning when necessary.
- Avoids exploring solutions that cannot improve the current best result.

**Objective:** Minimize the total number of airport gates required without scheduling overlapping flights at the same gate.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java | Core programming language |
| Java Swing | Graphical user interface |
| JFreeChart 1.5.3 | Performance visualization |
| Git and GitHub | Version control and project hosting |

## Project Structure

```text
AirlineGateAllocation/
│
├── src/
│   ├── algorithms/
│   │   ├── GreedyAlgorithm.java
│   │   └── BranchAndBoundAlgorithm.java
│   │
│   ├── gui/
│   │   ├── AddFlightDialog.java
│   │   ├── GraphPanel.java
│   │   ├── MainFrame.java
│   │   └── ResultPanel.java
│   │
│   ├── main/
│   │   └── Main.java
│   │
│   ├── model/
│   │   ├── Flight.java
│   │   └── Gate.java
│   │
│   └── utils/
│       ├── CSVExporter.java
│       ├── FlightGenerator.java
│       └── GraphGenerator.java
│
├── lib/
│   └── jfreechart-1.5.3.jar
│
├── resources/
│   └── images/
│       ├── execution_time_chart.png
│       └── gate_utilization_chart.png
│
├── README.md
└── .gitignore
```

## Requirements

- Java Development Kit (JDK)
- Windows, Linux, or macOS
- JFreeChart 1.5.3 library (included in the `lib` folder)

## How to Run

### 1. Clone the repository

```bash
git clone https://github.com/madhusudhancm18/AirlineGateAllocation.git
```

### 2. Navigate to the project directory

```bash
cd AirlineGateAllocation
```

### 3. Compile the Java source files

**Windows PowerShell:**

```powershell
New-Item -ItemType Directory -Force -Path bin

$sources = Get-ChildItem .\src -Recurse -Filter *.java |
    ForEach-Object { $_.FullName }

javac -cp "lib\*" -d bin $sources
```

### 4. Run the application

```powershell
java -cp "bin;lib\*" main.Main
```

For Linux or macOS, use `:` instead of `;` in the Java classpath.

## Performance Visualization

### Execution Time Comparison

![Execution Time Chart](resources/images/execution_time_chart.png)

### Gate Utilization Comparison

![Gate Utilization Chart](resources/images/gate_utilization_chart.png)

## Future Enhancements

- Support for overnight flight scheduling.
- More realistic airport scheduling constraints.
- Advanced performance analysis with larger datasets.
- Improved reporting and visualization.

## Author

**Madhu CM**

GitHub: [madhusudhancm18](https://github.com/madhusudhancm18)

## License

This project is developed for academic purposes as part of a Design and Analysis of Algorithms mini project.

The bundled JFreeChart library is distributed under its applicable license. Refer to its official documentation for licensing details.
