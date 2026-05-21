# Uber LLD - Plain Java Solution

A concise Low Level Design for an Uber-like ride hailing system in plain Java, focused on clean OOP, extensibility, concurrency safety, and interview-codable structure.

## Functional Requirements Covered

- Riders can request a ride by providing pickup location, drop location, and preferred ride type.
- Riders can choose from available ride types such as `SEDAN`, `SUV`, and `AUTO`.
- System finds nearby available drivers matching the requested ride type.
- Ride request is notified to multiple nearby drivers.
- Drivers can accept or reject ride requests.
- Only one driver can successfully accept a ride request.
- Drivers can start and end an accepted trip.
- Trip status is maintained throughout the lifecycle.
- Riders are notified about important trip status changes.
- Trip history is maintained for both riders and drivers.
- Payments are treated as external and extensible for UPI, Credit Card, PayPal, etc.

## Non-Functional Requirements Covered

- **Modularity:** Clear package separation for entities, services, managers, repositories, strategies, notifications, and payments.
- **Extensibility:** Strategy interfaces support future fare calculation and driver matching algorithms.
- **Maintainability:** Business workflows, state coordination, persistence, and external integrations are separated.
- **Testability:** Dependencies are injected through constructors wherever useful.
- **Concurrency Safety:** Driver allocation and ride acceptance are protected against race conditions.
- **Low Coupling:** Services depend on abstractions like `FareStrategy`, `DriverMatchingStrategy`, `PaymentProcessor`, and `NotificationChannel`.
- **High Cohesion:** Each class has a focused responsibility.

## Project Structure

```text
src/com/uber/lld
├── demo
├── entities
├── enums
├── managers
├── notifications
├── payments
├── repositories
├── services
└── strategies
```

## Core Entities

| Entity | Responsibility | Mutability Decision |
|---|---|---|
| `Rider` | Stores rider profile data | Immutable |
| `Driver` | Stores driver profile and supported ride types | Immutable |
| `Location` | Represents latitude and longitude | Immutable value object |
| `RideRequest` | Represents rider's request before trip creation | Partially mutable for request status and accepted driver |
| `Trip` | Represents accepted ride lifecycle | Partially mutable for status and timestamps |

## Key Enums

| Enum | Purpose |
|---|---|
| `RideType` | Supported ride categories: `SEDAN`, `SUV`, `AUTO` |
| `DriverStatus` | Driver runtime state: `AVAILABLE`, `BUSY`, `OFFLINE` |
| `RideRequestStatus` | Request lifecycle before trip creation |
| `TripStatus` | Trip lifecycle after driver assignment |
| `PaymentMethodType` | Supported external payment method types |

## Repositories

Repositories centralize in-memory data access and keep storage logic out of services and managers.

| Repository | Responsibility |
|---|---|
| `RiderRepository` | Save and fetch riders |
| `DriverRepository` | Save and fetch driver profile data |
| `RideRequestRepository` | Save and fetch ride requests |
| `TripRepository` | Save trips and fetch rider/driver trip history |

## Services

Services handle business workflows and orchestration.

| Service | Key Responsibilities |
|---|---|
| `RideService` | Creates ride requests, triggers driver notification, accepts driver response, creates trips |
| `NotificationService` | Sends rider/driver notifications asynchronously |
| `PaymentService` | Wraps external payment processing |
| `HistoryService` | Provides trip history for riders and drivers |

## Managers

Managers handle internal state, lifecycle, locking, allocation, and resource coordination.

| Manager | Key Responsibilities |
|---|---|
| `DriverAvailabilityManager` | Maintains driver online/offline/busy state, location, and driver-level locking |
| `RideAssignmentManager` | Finds nearby drivers, notifies them, handles first-driver-wins acceptance |
| `TripLifecycleManager` | Starts and ends trips, validates driver permissions, releases drivers after completion |

## Strategies

| Strategy | Purpose |
|---|---|
| `FareStrategy` | Interface for fare calculation |
| `DistanceFareStrategy` | Calculates fare using distance and ride type |
| `DriverMatchingStrategy` | Interface for ranking available drivers |
| `NearestDriverMatchingStrategy` | Ranks drivers by distance from pickup location |

## External Integration Abstractions

| Interface | Purpose |
|---|---|
| `NotificationChannel` | Decouples notification delivery from business logic |
| `PaymentProcessor` | Decouples payment provider logic from trip lifecycle |

## Concurrency Handling

- `DriverAvailabilityManager` uses per-driver `ReentrantLock`.
- Driver reservation is atomic using `tryReserveDriver`.
- `RideRequest.tryAccept()` is synchronized to ensure only one driver accepts a request.
- `Trip.start()` and `Trip.end()` are synchronized to protect lifecycle transitions.
- `NotificationService` uses injected `ExecutorService` for async notifications.
- Demo uses `Executors.newFixedThreadPool(4)` to keep notification concurrency bounded.

## Compensating Transaction

A compensating transaction is used in `RideService.acceptRide()`.

If a driver is reserved successfully but trip creation fails:

1. Driver is released.
2. Ride request is reopened.
3. Exception is propagated.

This keeps allocation state consistent.

## Edge Cases Covered

- Unknown rider cannot request ride.
- Unknown driver cannot come online.
- No nearby driver expires the ride request.
- Busy/offline driver cannot accept a ride.
- Multiple drivers accepting same request results in only one success.
- Only assigned driver can start or end a trip.
- Trip cannot end before it starts.
- Payment failure prevents trip from ending.

## Design Patterns Used

| Pattern | Used In | Why |
|---|---|---|
| Strategy | `FareStrategy`, `DriverMatchingStrategy` | Allows replacing pricing and matching logic |
| Repository | Repository classes | Centralizes data access |
| Dependency Injection | Services/managers constructors | Improves testability and decoupling |
| State Machine | `RideRequestStatus`, `TripStatus` | Controls lifecycle transitions |
| Adapter-like Abstraction | `PaymentProcessor`, `NotificationChannel` | Hides external integration details |
