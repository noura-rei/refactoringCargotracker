# Cargo Tracker – Refactoring Project

A software-engineering course project: we took **Eclipse Cargo Tracker**, a cargo-tracking application built with Jakarta EE and Domain-Driven Design, and **refactored it** using design patterns and SOLID principles, backed by unit and integration tests and measured with code-quality tools. We also built a **JavaFX client following the MVC architecture**, connected to the server's REST API.

> Original project: [eclipse-ee4j/cargotracker](https://github.com/eclipse-ee4j/cargotracker) (see its license file). This repository is an educational fork.

---

## 1. Project overview

### 1.1 The application

Cargo Tracker lets a shipping company book cargos, assign them to routes, and follow their progress through handling events (receive, load, unload, customs, claim). It is organised in four layers:

| Package | Role |
|---|---|
| `domain` | Business core: entities (`Cargo`), value objects (`RouteSpecification`), delivery rules, repository interfaces |
| `application` | Use-case services (booking, cargo inspection, handling-event registration) |
| `infrastructure` | Technical details: JPA persistence, external routing service, logging |
| `interfaces` | Web UI, REST API and adapters to the outside world |

### 1.2 What we did

- **Refactored** the four packages (see section 3).
- **Added tests** before and during the refactoring as a safety net.
- **Measured** the result (coverage, static analysis, structural metrics).
- **Built a JavaFX client** (MVC) in `javafx-client/`.

### 1.3 Team

| Member | Work |
|---|---|
| Noura RiahiElidrissi | `domain` and `application` refactoring, unit tests, measurements, JavaFX client |
| _Amina SIDKI _ | `infrastructure` and `interfaces` refactoring, unit tests, measurements |

### 1.4 Repository layout

```
.
├── src/main/java/org/eclipse/cargotracker/   server code (domain, application, infrastructure, interfaces)
├── src/test/java/...                         unit and integration tests
├── javafx-client/                            JavaFX MVC client (separate Maven project)
├── pom.xml                                   server build (Maven)
├── docs/                                     report 
└── README.md
```

---

## 2. Setup and usage

### 2.1 Prerequisites

- **JDK 21.** The project compiles for Java 11, but the build tooling (Spotless / google-java-format, Payara) needs a recent LTS JDK. **Very new JDKs (e.g. 27) fail**, so make sure `java -version` prints 21.
- **Git**.
- **Maven** is *not* required for the server (the Maven Wrapper `mvnw` is included). It is required for the JavaFX client (or use your IDE's Maven support).
- Port **8080** must be free when running the server or the integration tests.

If the terminal still shows another JDK, set it for the current session (adapt the path):

```powershell
$env:JAVA_HOME="C:\path\to\jdk-21"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
java -version
```

### 2.2 Get the code

```bash
git clone <URL-of-this-repository>
cd <repository-folder>
```

### 2.3 Build and run the tests (server)

```bash
# Linux / macOS
./mvnw clean test

# Windows (PowerShell)
.\mvnw clean test
```

- The first run is slow: Maven downloads dependencies and Payara Micro (used by the Arquillian integration tests).
- The build runs **Spotless** (google-java-format) automatically before compiling, so source files may be reformatted.
- Expected result: `BUILD SUCCESS`.

### 2.4 Test coverage report

JaCoCo is configured in `pom.xml`. After `clean test`, open:

```
target/site/jacoco/index.html
```

> Note: the Arquillian integration tests run inside a separate Payara process that JaCoCo does not observe, so only the unit tests count in the report.

### 2.5 Run the server

```bash
./mvnw clean package cargo:run
```

Then open <http://localhost:8080/cargo-tracker>. The Payara profile is active by default. Keep this terminal open while using the client; stop the server with Ctrl-C.

The REST API is under `/cargo-tracker/rest`:

| Endpoint | Purpose |
|---|---|
| `GET /graph-traversal/shortest-path?origin=..&destination=..` | candidate routes between two locations |
| `POST /handling/reports` | register a handling event for a cargo |
| `GET /cargos`, `POST /cargos` | list and book cargos (`CargoResource`, used by the JavaFX client) |

### 2.6 Run the JavaFX client

The client is a **separate Maven project** (JavaFX is a desktop technology and cannot run inside the server's WAR). Requires JDK 21 and Maven.

```bash
cd javafx-client
mvn javafx:run      # start the application (start the server first)
mvn test            # client tests, no server needed
```

The application has four tabs:

| Tab | Backend | What it does |
|---|---|---|
| Book a cargo | in-memory demo (default) or server | choose origin, destination and deadline, then book; booked cargos appear in a table |
| Track a cargo | in-memory demo (default) or server | enter a tracking ID to display the cargo |
| Find routes | **server** | candidate routes between two locations; select a route to see its legs |
| Register event | **server** | report a handling event (sample cargos loaded by the server: `ABC123`, `JKL567`, `DEF789`, `MNO456`) |

Configuration through environment variables:

| Variable | Meaning | Default |
|---|---|---|
| `CARGO_SERVER` | base URL of the REST API | `http://localhost:8080/cargo-tracker/rest` |
| `CARGO_SERVICE` | `rest` to book and track through the server | in-memory demo |

```powershell
$env:CARGO_SERVICE="rest"; mvn javafx:run
```

If the server is not running, the "Find routes" and "Register event" tabs show a clear error message instead of failing. The status bar at the bottom of the window shows which mode is active.

#### Client architecture (MVC)

| Part | Files |
|---|---|
| Model | `CargoSummary`, `CargoListModel` (observable list the view is bound to), `RoutePath`, `RouteLeg`, `HandlingReportRequest` (validates input with the server's rules) |
| View | four FXML files (`book-cargo-view`, `track-cargo-view`, `find-routes-view`, `register-event-view`), no logic |
| Controller | `BookCargoController`, `TrackCargoController`, `FindRoutesController`, `RegisterEventController` |
| Service | interfaces `CargoService`, `RouteService`, `HandlingService`; implementations `InMemoryCargoService`, `RestCargoService`, `RestRouteService`, `RestHandlingService`; `RestClient` (shared HTTP and error handling) |

Design choices: controllers depend only on the service interfaces (dependency inversion); dependencies are injected by `App`, the composition root; service calls run in a `Task` so the window never freezes; lookups return `Optional` instead of `null`; input is validated with the same rules as the server before any network call.

---

## 3. Short report: refactoring approaches

### 3.1 Method

1. Added tests first, so behaviour could be checked after every change.
2. Identified code smells (switch statements, feature envy, duplication, null-related defects).
3. Applied one refactoring at a time, running the full test suite after each one.
4. Measured the result with the same commands on the original (`master`) and the refactored code.

### 3.2 `domain` and `application` packages

| # | Problem (smell) | Technique / pattern | Principle | Result |
|---|---|---|---|---|
| 1 | Four classes (`AbstractSpecification`, `And/Or/NotSpecification`) for three boolean operations; `not(Specification)` ignored the current object | **Specification pattern** as a functional interface with `default` methods | Simplicity | 5 → 1 files in `domain/shared` |
| 2 | Services rebuilt the immutable `RouteSpecification` by hand | **Immutable value object** with `withDestination()` / `withArrivalDeadline()` | DDD value objects | One place to change the structure |
| 3 | `DefaultBookingService` read `Cargo` fields to decide for it (**Feature Envy**) | **Move Method**: `Cargo.changeDestination()` / `changeArrivalDeadline()` | Tell, Don't Ask | Business rule lives in the domain and is testable without a container |
| 4 | Constructor computed `Delivery` before `itinerary` was set (it was `null`) | Fix initialisation order, with a regression test | Valid object state | Removes a fragile hidden dependency |
| 5 | Three `switch` statements on the event type spread over `Delivery` and `Itinerary` (**Switch Statements**, **Shotgun Surgery**) | **Replace Conditional with Polymorphism**: each `HandlingEvent.Type` constant implements `transportStatus()`, `isExpectedBy()`, `nextExpectedActivity()` | Open/Closed | 3 → 0 `switch`; forgetting a case is now a compile error |
| 6 | `NullPointerException` and duplicated lookup when a cargo does not exist | `CargoNotFoundException` (`@ApplicationException(rollback = true)`) and a private `loadCargo()` | Fail Fast, DRY, Single Responsibility | Clear error; service only orchestrates |

Small clean-ups reported by PMD (unnecessary modifiers, redundant null check) were also fixed; they are cosmetic and unrelated to the design work above.


### 3.3 `infrastructure` and `interfaces` packages

| # | Problem (smell) | Technique / pattern | Principle | Result |
|---|---|---|---|---|
| 1 | `ExternalRoutingService` combined HTTP communication, external response translation, domain lookups, route filtering, and REST client lifecycle management | **Adapter / outbound adapter decomposition**: introduced `GraphTraversalClient` and `TransitPathTranslator` | Single Responsibility | HTTP communication is separated from domain-specific route translation |
| 2 | `JmsApplicationEvents` grouped different outbound application events in one class | **Responsibility decomposition**: introduced `JmsCargoEvents`, `JmsHandlingEventRegistrationEvents`, and shared `JmsEventSender` | Single Responsibility | Event-specific publishing responsibilities are separated while reusing the JMS sending mechanism |
| 3 | Inbound log-only JMS consumers repeated message-handling and logging structures | **Template Method pattern**: introduced `AbstractCargoMessageConsumer` to centralize `onMessage` and common exception handling | Single Responsibility, code reuse | Common consumer behavior is centralized; concrete consumers provide their own `logMessage()` implementation |
| 4 | `BookingServiceFacade` exposed unrelated booking, query, and routing operations through one broad contract | **Facade decomposition** into `CargoBookingFacade`, `CargoQueryFacade`, and `CargoRoutingFacade`, with corresponding default implementations | Interface Segregation | Clients can depend on smaller contracts corresponding to their responsibilities |
| 5 | DTO construction and presentation formatting were mixed with facade or web-facing responsibilities | **Assembler pattern**: introduced or reorganized `LegDtoAssembler`, `CargoRouteDtoAssembler`, `CargoStatusDtoAssembler`, and `TrackingEventsDtoAssembler`; extracted `CargoStatusText` | Single Responsibility | DTO construction, date formatting, and status-text presentation are separated from application orchestration |
| 6 | `EventItemReader` mixed line parsing with file iteration; `EventItemWriter` mixed event publishing, lifecycle management, and archive writing | **Responsibility extraction**: introduced `EventLineParser`, `EventArchive`, and `JobFileAppender` | Single Responsibility | Parsing and archive-writing responsibilities are separated, making line parsing easier to test |

The refactoring also introduced `CargoResource`, integrating the REST endpoints with `CargoQueryFacade` and `CargoBookingFacade`. Existing endpoints, validation, HTTP responses, DTOs, and error handling were preserved.

Additional clean-ups included making `CargoStatus` and `TrackingEvents` serializable, removing the unused `CargoRoute.nextLocation` property, and adjusting repository lookup behavior when `NoResultException` occurs.

The changes improve responsibility separation and interface segregation, but do not eliminate all concrete dependencies or coupling to external DTO and JMS APIs.
### 3.4 Testing

- **Integration tests** (Arquillian + Payara Micro): `BookingServiceTest` covers booking, route assignment, destination and deadline changes.
- **Unit tests, no container** (JUnit 5 + AssertJ): `SpecificationTest`, `HandlingEventTypeTest`, `CargoRefactoringTest`, `DefaultBookingServiceTest` (service tested with hand-written fakes).
- **Client tests** (JUnit 5): services, request validation and JSON mapping, plus the REST services tested against a small in-process HTTP server (no real server needed).
- A GitHub Actions workflow runs the build and tests with JDK 21 on every push and pull request; SonarCloud analyses pull requests.


## 4. Full report

The complete report  is in `docs/`.