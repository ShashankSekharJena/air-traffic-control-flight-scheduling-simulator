# Air Traffic Control & Flight Scheduling Simulator

An object-oriented desktop simulation system in **Java (JDK 25)** that coordinates incoming landings, outgoing takeoffs, emergency aircraft priority, multi-runway allocation, and audit logging through both a **Java Swing Operations Dashboard** and a **menu-driven Console Interface**.

> **Academic Disclaimer:** This is an educational desktop application built to demonstrate Object-Oriented Programming and the Java Collections Framework. It is not intended for real-world aviation or air traffic control operations.

---

## Problem Statement

Airports operate with limited runway capacity while serving concurrent streams of arriving flights, departing flights, and urgent in-flight emergencies. Without structured scheduling and shared state management:

- Departures can suffer starvation behind continuous arrival traffic.
- High-priority emergency landings may fail to preempt routine operations.
- Duplicate flight objects across separate queues and lists can cause inconsistent status reporting or runway double-allocation.

This simulator solves these challenges with a **single-instance shared-reference backend**, strict validation, an **emergency-first + alternating normal scheduling policy**, and live synchronization across both GUI and CLI views.

---

## Features

- **Flight Registration & Lookup:** Register `LANDING` or `TAKEOFF` flights with case-insensitive duplicate prevention and real-time search by Flight ID.
- **Queue Management:** Separate FIFO queues for normal landings and takeoffs, plus a priority-ordered emergency queue with FIFO tie-breaking for equal urgency levels.
- **Automated Runway Scheduling:** Pre-checks runway availability before polling queues, prioritizes emergencies (`priority > 0`), and alternates between normal landings and takeoffs to prevent starvation.
- **Multi-Runway Allocation & Release:** Manages three runways (`RWY-01`, `RWY-02`, `RWY-03`), ensuring at most one flight per runway at any time and cleanly releasing runways upon completion.
- **Operation History Auditing:** Records timestamped lifecycle events (`REGISTERED`, `LANDING`, `TAKEOFF`, `EMERGENCY`, `STATUS_UPDATED`) in a LIFO `Stack` with non-destructive newest-first viewing and backend undo support.
- **Dual User Interfaces:**
  - **Java Swing Operations Dashboard (`Dashboard.java`):** Dark aviation-themed GUI with live summary cards, tabbed navigation (`Overview`, `Flight Registration`, `Queues`, `Runways`, `History`), quick scheduling/completion controls, and an Event Dispatch Thread (EDT) live clock.
  - **Console Interface (`Main.java`):** 14-option interactive terminal menu backed by the exact same scheduling engine and collections.

---

## Technologies Used

- **Language:** Java (JDK 25 — verified on `25.0.1`)
- **GUI Framework:** Java Swing & AWT (`javax.swing`, `java.awt`)
- **Date/Time API:** `java.time.LocalDateTime`, `java.time.format.DateTimeFormatter`
- **External Dependencies:** None (uses only standard JDK libraries)

---

## Data Structures Used

| Data Structure | Implementing Class | Purpose |
| :--- | :--- | :--- |
| `LinkedList<Flight>` | `FlightManager` | Master registry storing single shared `Flight` references with case-insensitive lookup |
| `Queue<Flight>` (`LinkedList`) | `LandingQueue` | Strict FIFO queue for incoming `LANDING` flights |
| `Queue<Flight>` (`LinkedList`) | `TakeoffQueue` | Strict FIFO queue for outgoing `TAKEOFF` flights |
| `PriorityQueue<Flight>` + `Comparator` | `EmergencyQueue` | Max-priority heap ordering urgent `LANDING` flights (`priority > 0`) with a `HashMap<String, Long>` insertion sequence tie-breaker |
| `ArrayList<Runway>` | `RunwayManager` | Indexed storage for `RWY-01`, `RWY-02`, and `RWY-03` availability and assignment |
| `Stack<String>` | `HistoryManager` | LIFO audit trail with newest-first non-destructive snapshots (`getHistorySnapshot()`) and `undoLatestHistory()` |

---

## Project Architecture

The application follows a layered, shared-reference architecture where `Dashboard` and `Main` instantiate each manager and queue once and share those exact instances across all UI panels and `FlightSchedulingEngine`:

```text
java project 1/
├── .gitignore
├── README.md
└── src/
    └── java_project_1/
        ├── AirTrafficControl/
        │   ├── Flight.java                      # Core flight domain entity & validation
        │   ├── FlightManager.java               # Master LinkedList<Flight> registry
        │   ├── LandingQueue.java                # FIFO Queue<Flight> for landings
        │   ├── TakeoffQueue.java                # FIFO Queue<Flight> for takeoffs
        │   ├── EmergencyQueue.java              # PriorityQueue<Flight> + FIFO tie-breaker
        │   ├── Runway.java                      # Individual runway entity
        │   ├── RunwayManager.java               # ArrayList<Runway> (RWY-01..RWY-03)
        │   ├── HistoryManager.java              # LIFO Stack<String> operation log
        │   ├── FlightSchedulingEngine.java      # Central scheduling & completion engine
        │   ├── Main.java                        # Menu-driven console entry point
        │   ├── Dashboard.java                   # Java Swing GUI entry point
        │   ├── FlightRegistrationPanel.java     # Registration, queue assignment & search panel
        │   ├── QueuePanel.java                  # Live Emergency / Landing / Takeoff queue tables
        │   ├── RunwayPanel.java                 # Live RWY-01..03 status cards
        │   ├── HistoryPanel.java                # Newest-first operation audit table
        │   └── *Test.java                       # 10 standalone backend & Swing EDT test suites
        └── docs/
            ├── Architecture_Diagram.mmd         # Editable Mermaid architecture source
            ├── Architecture_Diagram.png         # Rendered architecture diagram
            ├── Capstone_Project_Report.docx     # Project report (Word)
            └── Capstone_Project_Report.pdf      # Project report (PDF)
```

![System Architecture](src/java_project_1/docs/Architecture_Diagram.png)

---

## Requirements

- **Java Development Kit (JDK):** JDK 25 (or compatible LTS JDK; verified with `javac 25.0.1` and `java 25.0.1`)
- **Operating System:** Windows 10/11, macOS, or Linux with desktop windowing support for Java Swing

---

## Compilation and Execution Instructions

### Option 1: Compile and Run from Source

From the repository root (`java project 1`):

```powershell
# Compile all Java source files into build/classes
javac -d build/classes src/java_project_1/AirTrafficControl/*.java

# Launch the Java Swing Operations Dashboard (GUI)
java -cp build/classes Dashboard

# Or launch the Console Interface (CLI)
java -cp build/classes Main
```

### Option 2: Build and Run a Runnable JAR

From the repository root:

```powershell
# 1. Compile all source files (excluding test classes if packaging app only, or compile all)
javac -d build/classes src/java_project_1/AirTrafficControl/*.java

# 2. Package the runnable JAR with Dashboard as the Main-Class
jar --create --file dist/AirTrafficControlSimulator.jar --main-class Dashboard -C build/classes .

# 3. Launch the Swing application from the JAR
java -jar dist/AirTrafficControlSimulator.jar
```

---

## Testing Information

The project includes 10 standalone test suites (6 backend unit suites and 4 Swing EDT GUI suites) with zero external test framework dependencies.

From the repository root (after compiling to `build/classes`):

```powershell
# Backend unit test suites
java -cp build/classes FlightManagerTest
java -cp build/classes QueueTest
java -cp build/classes EmergencyQueueTest
java -cp build/classes RunwayManagerTest
java -cp build/classes HistoryManagerTest
java -cp build/classes FlightSchedulingEngineTest

# Swing Event Dispatch Thread (EDT) GUI & integration test suites
java -cp build/classes QueuePanelTest
java -cp build/classes RunwayPanelTest
java -cp build/classes HistoryPanelTest
java -cp build/classes DashboardIntegrationTest
```

### Verified Test Coverage (JDK 25.0.1)

| Test Suite | Layer | Result |
| :--- | :--- | :--- |
| `FlightManagerTest` | Backend | 8 test cases passed |
| `QueueTest` | Backend | 8 test cases passed |
| `EmergencyQueueTest` | Backend | 8 test cases passed |
| `RunwayManagerTest` | Backend | 10 test cases passed |
| `HistoryManagerTest` | Backend | 7 test cases passed |
| `FlightSchedulingEngineTest` | Backend | 15 test cases passed |
| `QueuePanelTest` | Swing GUI | 5 test groups passed |
| `RunwayPanelTest` | Swing GUI | 4 test groups passed |
| `HistoryPanelTest` | Swing GUI | 6 test groups passed |
| `DashboardIntegrationTest` | Swing GUI | 6 test groups passed |

---

## Screenshots

> Add screenshots of the running Java Swing application in `docs/screenshots/` and update the links below.

- **Overview Dashboard:** `![Overview Dashboard](docs/screenshots/overview-dashboard.png)` *(Placeholder)*
- **Flight Registration & Search:** `![Flight Registration](docs/screenshots/flight-registration.png)` *(Placeholder)*
- **Active Queues View:** `![Queues View](docs/screenshots/queues-view.png)` *(Placeholder)*
- **Runway Status Cards:** `![Runways View](docs/screenshots/runways-view.png)` *(Placeholder)*
- **Operation History Audit Log:** `![History View](docs/screenshots/history-view.png)` *(Placeholder)*

---

## Limitations and Future Improvements

### Current Limitations
- **In-Memory State Only:** Registered flights, queues, runway states, and history logs are not persisted after application exit.
- **Fixed Runway Count:** `RunwayManager` initializes three static runways (`RWY-01`, `RWY-02`, `RWY-03`).
- **Manual Operation Completion:** Flight scheduling and completion are operator-triggered rather than driven by automated runway occupancy timers.
- **Log-Only Undo:** `HistoryManager.undoLatestHistory()` pops the most recent audit entry without reverting historical runway or flight states.

### Future Improvements
- Add SQLite/PostgreSQL persistence or JSON/CSV export for schedules and audit logs.
- Support configurable runway counts and optional automated simulation timers on the Swing EDT.
- Implement Command-pattern state restoration for full undo/redo across flights and runways.
