# Queue Simulation

A **multi-server queue simulator** built with JavaFX that models customers arriving at service counters and being dispatched to the optimal queue using configurable strategies.

## Overview

The application simulates a real-world queuing scenario (e.g., supermarket checkouts, bank tellers). Clients arrive at random times, each requiring a random service duration, and are assigned to one of Q server queues. The simulation runs in real-time (1 second = 1 time unit) and logs every state change to the GUI and to `log.txt`.

## Features

- **Configurable parameters**: number of clients, queues, simulation time, arrival/service time ranges
- **Two dispatch strategies** (Strategy Pattern):
  - `SHORTEST_QUEUE` — assigns client to the server with the shortest total waiting time
  - `SHORTEST_TIME` — assigns client to the server with the shortest total waiting time
- **Multi-threaded**: each server runs on its own thread using `BlockingQueue` for thread-safe task processing
- **Real-time GUI**: JavaFX interface with live log output
- **File logging**: all events written to `log.txt`
- **Summary statistics**: average waiting time, average service time, peak hour

## Architecture

```
SimulationFrame (JavaFX GUI)
    └── SimulationManager (main loop, Runnable)
            └── Scheduler (creates servers, dispatches tasks)
                    ├── Strategy (interface)
                    │     ├── ConcreteStrategyQueue
                    │     └── ConcreteStrategyTime
                    └── Server (Runnable, one per queue)
```

| Class | Description |
|---|---|
| `Task` | A client with ID, arrival time, and service time |
| `Server` | A service counter running on its own thread |
| `Scheduler` | Manages servers and dispatches tasks via strategy |
| `Strategy` | Interface for queue selection algorithms |
| `SimulationManager` | Generates tasks, runs the main simulation loop |
| `SimulationFrame` | JavaFX GUI for input and real-time log display |
| `Logger` | Writes log entries to `log.txt` |

## Output Format

Each time step logs the simulation state:

```
Task 4 (arr=14, srv=4) -> Queue 1      # Client 4 arrived at t=14, needs 4 units, assigned to Queue 1
Time 14
Waiting clients: (1,17,2) (3,27,4)     # (ID, arrivalTime, serviceTime) — not yet dispatched
Queue 1: (4,14,4)                       # Queue 1 serving client 4 (4 units remaining)
Queue 2: closed                         # Queue 2 is idle
```

## Prerequisites

- **Java 21+**
- **Maven** (or use the included Maven Wrapper)

## How to Run

```bash
# Compile
./mvnw compile

# Run the JavaFX application
./mvnw javafx:run
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

## Test Files

The repository includes sample output files for verification:

| File | Description |
|---|---|
| `test1.txt` | 4 clients, 2 queues, time limit 60 |
| `test2.txt` | 50 clients, 5 queues, time limit 60 |
| `test3.txt` | Large-scale test |

## Project Structure

```
src/main/java/com/example/.../
├── GUI/
│   └── SimulationFrame.java        # JavaFX application entry point
├── businessLogic/
│   ├── SimulationManager.java      # Main simulation loop
│   ├── Scheduler.java              # Server management & task dispatch
│   ├── Strategy.java               # Strategy interface
│   ├── ConcreteStrategyQueue.java  # Shortest queue strategy
│   ├── ConcreteStrategyTime.java   # Shortest time strategy
│   ├── SelectionPolicy.java        # Strategy enum
│   └── Logger.java                 # File logger
└── model/
    ├── Task.java                   # Client/task model
    └── Server.java                 # Server thread model
```
