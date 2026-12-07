import java.util.Scanner;

/**
 * Console-based entry point for the Air Traffic Control & Flight Scheduling Simulator.
 * Integrates Day 1 (FlightManager, LandingQueue, TakeoffQueue, EmergencyQueue, HistoryManager)
 * and Day 2 (RunwayManager, FlightSchedulingEngine) using one shared instance of each component.
 */
public class Main {

    private final FlightManager flightManager;
    private final LandingQueue landingQueue;
    private final TakeoffQueue takeoffQueue;
    private final EmergencyQueue emergencyQueue;
    private final RunwayManager runwayManager;
    private final HistoryManager historyManager;
    private final FlightSchedulingEngine schedulingEngine;
    private final Scanner scanner;

    /**
     * Initializes one shared instance of each manager, queue, scheduling engine, and Scanner.
     */
    public Main() {
        this.flightManager = new FlightManager();
        this.landingQueue = new LandingQueue();
        this.takeoffQueue = new TakeoffQueue();
        this.emergencyQueue = new EmergencyQueue();
        this.runwayManager = new RunwayManager();
        this.historyManager = new HistoryManager();
        this.schedulingEngine = new FlightSchedulingEngine(
                flightManager,
                landingQueue,
                takeoffQueue,
                emergencyQueue,
                runwayManager,
                historyManager);
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        Main app = new Main();
        app.run();
    }

    /**
     * Runs the main console menu loop until the user chooses 0 (Exit).
     */
    public void run() {
        System.out.println("=================================================================");
        System.out.println("   Air Traffic Control & Flight Scheduling Simulator (Day 2)");
        System.out.println("=================================================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readIntInput("Enter your choice: ");

            System.out.println();
            switch (choice) {
                case 1:
                    handleRegisterFlight();
                    break;
                case 2:
                    flightManager.displayAllFlights();
                    break;
                case 3:
                    handleAddLandingRequest();
                    break;
                case 4:
                    handleAddTakeoffRequest();
                    break;
                case 5:
                    handleAddEmergencyRequest();
                    break;
                case 6:
                    schedulingEngine.scheduleNextFlight();
                    break;
                case 7:
                    handleCompleteFlight();
                    break;
                case 8:
                    schedulingEngine.displayRunwayStatus();
                    break;
                case 9:
                    schedulingEngine.displaySchedulingStatus();
                    break;
                case 10:
                    System.out.println(historyManager.viewAllHistory());
                    break;
                case 11:
                    System.out.println("Latest History: " + historyManager.getLatestHistory());
                    break;
                case 12:
                    handleUndoLatestHistory();
                    break;
                case 13:
                    handleSearchFlight();
                    break;
                case 0:
                    running = false;
                    System.out.println("Exiting Air Traffic Control Simulator. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice (" + choice + "). Please select a valid option (0-13).");
            }
            System.out.println();
        }

        scanner.close();
    }

    private void printMenu() {
        System.out.println("-----------------------------------------------------------------");
        System.out.printf("Status -> Registered: %d | Landing Q: %d | Takeoff Q: %d | Emergency Q: %d | Runways Free: %d/%d%n",
                flightManager.getTotalFlights(),
                schedulingEngine.getPendingLandingCount(),
                schedulingEngine.getPendingTakeoffCount(),
                schedulingEngine.getPendingEmergencyCount(),
                runwayManager.getAvailableRunways(),
                runwayManager.getTotalRunways());
        System.out.println("-----------------------------------------------------------------");
        System.out.println("1.  Register a new flight");
        System.out.println("2.  View all registered flights");
        System.out.println("3.  Add a landing request");
        System.out.println("4.  Add a takeoff request");
        System.out.println("5.  Add an emergency landing request");
        System.out.println("6.  Schedule next flight");
        System.out.println("7.  Complete a flight operation");
        System.out.println("8.  Display runway status");
        System.out.println("9.  Display scheduling status");
        System.out.println("10. View operation history");
        System.out.println("11. View latest history entry");
        System.out.println("12. Undo latest history entry");
        System.out.println("13. Search flight by ID");
        System.out.println("0.  Exit");
        System.out.println("-----------------------------------------------------------------");
    }

    private void handleRegisterFlight() {
        System.out.println("--- Register New Flight ---");
        String flightId = readStringInput("Flight ID (e.g., AI101): ");
        String airline = readStringInput("Airline Name: ");
        String origin = readStringInput("Origin: ");
        String destination = readStringInput("Destination: ");
        String flightType = readStringInput("Flight Type (LANDING / TAKEOFF): ");

        try {
            Flight flight = new Flight(flightId, airline, origin, destination, flightType);
            boolean registered = flightManager.registerFlight(flight);

            if (!registered) {
                System.out.println("Error: Flight ID '" + flight.getFlightId() + "' is already registered.");
                return;
            }

            historyManager.addHistory(
                    HistoryManager.OP_REGISTERED,
                    flight.getFlightId(),
                    "Registered " + flight.getFlightType() + " flight ("
                            + flight.getOrigin() + " -> " + flight.getDestination() + ")");

            System.out.println("Success: Registered " + flight);
        } catch (IllegalArgumentException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    private void handleAddLandingRequest() {
        System.out.println("--- Add Landing Request ---");
        String flightId = readStringInput("Enter registered Flight ID: ");
        Flight flight = flightManager.searchFlight(flightId);

        if (flight == null) {
            System.out.println("Error: Flight '" + flightId + "' is not registered. Please register it first.");
            return;
        }

        if (!Flight.STATUS_REGISTERED.equals(flight.getFlightStatus())) {
            System.out.println("Notice: Flight " + flight.getFlightId()
                    + " cannot be queued for landing (current status: " + flight.getFlightStatus() + ").");
            return;
        }

        try {
            boolean added = landingQueue.addLandingRequest(flight);
            if (!added) {
                System.out.println("Notice: Flight " + flight.getFlightId()
                        + " is already waiting in the Landing Queue.");
                return;
            }

            historyManager.addHistory(
                    HistoryManager.OP_LANDING,
                    flight.getFlightId(),
                    "Added to landing queue");

            System.out.println("Success: Flight " + flight.getFlightId() + " added to Landing Queue.");
            landingQueue.displayLandingQueue();
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void handleAddTakeoffRequest() {
        System.out.println("--- Add Takeoff Request ---");
        String flightId = readStringInput("Enter registered Flight ID: ");
        Flight flight = flightManager.searchFlight(flightId);

        if (flight == null) {
            System.out.println("Error: Flight '" + flightId + "' is not registered. Please register it first.");
            return;
        }

        if (!Flight.STATUS_REGISTERED.equals(flight.getFlightStatus())) {
            System.out.println("Notice: Flight " + flight.getFlightId()
                    + " cannot be queued for takeoff (current status: " + flight.getFlightStatus() + ").");
            return;
        }

        try {
            boolean added = takeoffQueue.addTakeoffRequest(flight);
            if (!added) {
                System.out.println("Notice: Flight " + flight.getFlightId()
                        + " is already waiting in the Takeoff Queue.");
                return;
            }

            historyManager.addHistory(
                    HistoryManager.OP_TAKEOFF,
                    flight.getFlightId(),
                    "Added to takeoff queue");

            System.out.println("Success: Flight " + flight.getFlightId() + " added to Takeoff Queue.");
            takeoffQueue.displayTakeoffQueue();
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void handleAddEmergencyRequest() {
        System.out.println("--- Add Emergency Landing Request ---");
        String flightId = readStringInput("Enter registered Flight ID: ");
        Flight flight = flightManager.searchFlight(flightId);

        if (flight == null) {
            System.out.println("Error: Flight '" + flightId + "' is not registered. Please register it first.");
            return;
        }

        if (!Flight.TYPE_LANDING.equals(flight.getFlightType())) {
            System.out.println("Error: Flight " + flight.getFlightId()
                    + " is a " + flight.getFlightType()
                    + " flight. Only LANDING flights can declare an emergency landing.");
            return;
        }

        if (!Flight.STATUS_REGISTERED.equals(flight.getFlightStatus())) {
            System.out.println("Notice: Flight " + flight.getFlightId()
                    + " cannot be added to Emergency Queue (current status: " + flight.getFlightStatus() + ").");
            return;
        }

        int priority = readIntInput("Enter emergency priority (positive integer, higher = more urgent): ");
        if (priority <= 0) {
            System.out.println("Error: Emergency priority must be greater than 0.");
            return;
        }

        int previousPriority = flight.getPriority();
        try {
            flight.setPriority(priority);
            boolean added = emergencyQueue.addEmergency(flight);
            if (!added) {
                flight.setPriority(previousPriority);
                System.out.println("Notice: Flight " + flight.getFlightId()
                        + " is already in the Emergency Queue.");
                return;
            }

            historyManager.addHistory(
                    HistoryManager.OP_EMERGENCY,
                    flight.getFlightId(),
                    "Added to emergency queue with priority " + priority);

            System.out.println("Success: Emergency request registered for Flight " + flight.getFlightId()
                    + " (Priority " + priority + ").");
            emergencyQueue.displayEmergencyQueue();
        } catch (IllegalArgumentException e) {
            flight.setPriority(previousPriority);
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void handleCompleteFlight() {
        System.out.println("--- Complete Flight Operation ---");
        String flightId = readStringInput("Enter Flight ID currently on a runway: ");
        if (flightId.isEmpty()) {
            System.out.println("Error: Flight ID cannot be empty.");
            return;
        }
        schedulingEngine.completeFlight(flightId);
    }

    private void handleUndoLatestHistory() {
        if (historyManager.isEmpty()) {
            System.out.println("Operation history is empty. Nothing to undo.");
            return;
        }

        String removed = historyManager.undoLatestHistory();
        System.out.println("Removed latest history entry: " + removed);
        System.out.println("(Note: Only the history log entry was removed; flight and runway states are unchanged.)");
    }

    private void handleSearchFlight() {
        System.out.println("--- Search Flight by ID ---");
        String flightId = readStringInput("Enter Flight ID to search: ");
        if (flightId.isEmpty()) {
            System.out.println("Error: Flight ID cannot be empty.");
            return;
        }

        Flight found = flightManager.searchFlight(flightId);
        if (found == null) {
            System.out.println("Flight '" + flightId + "' was not found.");
        } else {
            System.out.println("Flight Found: " + found);
        }
    }

    /**
     * Reads a full line from the console without leaving trailing newlines in the buffer.
     */
    private String readStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /**
     * Safely reads an integer from the console, re-prompting until valid numeric input is entered.
     */
    private int readIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number '" + input + "'. Please enter an integer.");
            }
        }
    }
}
