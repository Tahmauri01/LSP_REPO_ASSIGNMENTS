# Howard University Event Registration System

CSCI 363 – Large Scale Programming · Semester Capstone, Option 2

A Java application that lets Howard University Student Affairs create and manage campus events, and lets students find events and register for them. The core is a plain object-oriented Java library that the JUnit 5 tests exercise. A small optional web front end ("Bison Events") sits on top of it so the system can run as a web app, for example on Microsoft Azure App Service.

## Project layout

```
<repo root>/
├── src/org/howard/edu/lsp/project/
│   ├── EventRegistrationSystem.java   entry point: wires repositories + services
│   ├── model/        Event, Attendee, Registration, EventStatus, RegistrationStatus,
│   │                 Identifiable, Validation
│   ├── exception/    RegistrationSystemException and 11 specific subclasses
│   ├── repository/   Repository<T> interface, InMemoryRepository<T>
│   ├── service/      EventService, AttendeeService, RegistrationService
│   └── web/          optional web front end (JDK HTTP server + static/index.html)
├── test/org/howard/edu/lsp/project/   JUnit 5 tests (same package structure)
└── project/
    ├── README.md                this file
    ├── CloudArchitecture.pdf    cloud architecture document (Microsoft Azure)
    ├── LSP_Project.zip          official submission: src/ and test/ for this package only
    └── pom.xml                  Maven build (compiles only the project package)
```

## Requirements

- **Java 17 or newer** (check with `java -version`)
- **Maven 3.8+** to build and run the tests from the command line. Maven downloads JUnit 5 automatically.
  If `mvn` is not recognized, download the binary zip from <https://maven.apache.org/download.cgi>, unzip it, and add its `bin` folder to your `PATH`.
- No other libraries. The application uses only the JDK.

## How to compile and run the tests

All commands are run from the **`project/`** folder (the one containing `pom.xml`), not from `src/`.

```
cd project
mvn test
```

This compiles the 30 source files and 10 test files of `org.howard.edu.lsp.project` (earlier assignments in `src/` are ignored) and runs the JUnit 5 suite. Expected result:

```
Tests run: 74, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### In Eclipse or IntelliJ instead

- **Eclipse:** *File → Import → Existing Maven Projects*, choose the `project` folder, then right-click the project → *Run As → JUnit Test*.
- **IntelliJ:** *File → Open*, choose `project/pom.xml`, *Open as Project*, then right-click the `test` folder → *Run 'All Tests'*.

## How to execute the application

The application runs as a small web server with a browser interface (a GUI is not required by the assignment; it is included to demonstrate the system).

**With Maven** (from `project/`):

```
mvn package -DskipTests
java -jar target/event-registration.jar
```

**Without Maven** (from the repository root). Windows PowerShell:

```
javac -d out (Get-ChildItem -Recurse src\org\howard\edu\lsp\project -Filter *.java).FullName
New-Item out\org\howard\edu\lsp\project\web\static -ItemType Directory -Force | Out-Null
Copy-Item src\org\howard\edu\lsp\project\web\static\index.html out\org\howard\edu\lsp\project\web\static\
java -cp out org.howard.edu.lsp.project.web.WebServer
```

macOS / Linux:

```
javac -d out $(find src/org/howard/edu/lsp/project -name '*.java')
mkdir -p out/org/howard/edu/lsp/project/web/static
cp src/org/howard/edu/lsp/project/web/static/index.html out/org/howard/edu/lsp/project/web/static/
java -cp out org.howard.edu.lsp.project.web.WebServer
```

Then open <http://localhost:8080>. The console prints a generated **staff key**; press **Ctrl+C** to stop the server.

- **Students** browse and search events, sign in with a student ID (a profile is created the first time), register, and cancel registrations under **My events**.
- **Staff** open the **Staff** tab and enter the staff key to create, edit, close and cancel events and see each event's attendee list.

| Setting (environment variable) | Purpose | Default |
|---|---|---|
| `ADMIN_KEY` | Staff key for event management | random key, printed at start-up |
| `PORT` | Port to listen on (Azure also passes `-Dserver.port`) | `8080` |
| `SEED_DEMO_DATA` | Set to `false` to start with no sample events | `true` |

To choose your own staff key in PowerShell: `$env:ADMIN_KEY="bison123"; java -jar target/event-registration.jar`.

Data is held in memory, so it resets when the application restarts. The `Repository` interface is where a database-backed implementation would plug in (see `CloudArchitecture.pdf`).

**Note on `LSP_Project.zip`:** it contains `web/static/index.html` alongside the Java files, because `StaticHandler` serves that page and `WebServerTest` checks it. Removing it would make that test fail.

## How the requirements are met

| # | Requirement | Where |
|---|---|---|
| 1 | Authorized users create events | `EventService.createEvent`; web: staff key required |
| 2 | Retrieve event information | `EventService.getEvent`, `getAllEvents`, `getEventsByStatus` |
| 3 | Modify an event before its date | `EventService.updateEvent` |
| 4 | Close an event | `EventService.closeEvent` → `Event.close` |
| 5 | Cancel an event | `EventService.cancelEvent` → `Event.cancel` |
| 6 | Create attendees | `AttendeeService.createAttendee` |
| 7 | Retrieve attendees | `AttendeeService.getAttendee` |
| 8 | Register (attendee exists, event exists, OPEN, not full, not already registered) | `RegistrationService.register` |
| 9 | Cancel a registration | `RegistrationService.cancelRegistration` |
| 10 | Attendees for an event | `RegistrationService.getAttendeesForEvent` |
| 11 | Events for an attendee | `RegistrationService.getEventsForAttendee` |

### Business rules and their exceptions

| Rule | Exception |
|---|---|
| No duplicate event IDs | `DuplicateEventException` |
| No duplicate attendee IDs | `DuplicateAttendeeException` |
| No attendee registers twice for the same event | `DuplicateRegistrationException` |
| Capacity is never exceeded | `EventFullException` (and `InvalidEventStateException` if an edit would lower capacity below current registrations) |
| CLOSED or CANCELED events accept no registrations | `EventNotOpenException` |
| Canceling a registration frees capacity | seats are always computed from ACTIVE registrations |

Other exceptions: `EventNotFoundException`, `AttendeeNotFoundException`, `RegistrationNotFoundException`, `InvalidInputException` (blank fields, bad email, capacity < 1, past dates), `InvalidEventStateException` (editing after the event date, editing a canceled event, closing a non-OPEN event, canceling twice), `InvalidRegistrationStateException` (canceling a registration twice). All extend `RegistrationSystemException`.

### Design decisions

- **Single responsibility.** Model classes hold data and their own state changes (`Event.close()`, `Registration.cancel()`). Services hold rules that involve several objects. Repositories only store objects. The web package only translates HTTP to service calls.
- **Programming to an interface.** Services depend on `Repository<T>`, not on `InMemoryRepository`, so a database-backed repository can replace it without changing business logic.
- **Encapsulation.** Fields are private; IDs are final; attendees are immutable; registrations link exactly one attendee to one event and can't be re-pointed.
- **Testable time.** A `java.time.Clock` is injected, so rules like "modify only before the event date" are tested at exact boundaries.
- **Thread safety.** `register` and `cancelRegistration` are synchronized, and a test fires 50 concurrent registrations at a 10-seat event to prove capacity holds.

### Assumptions to confirm with the instructor

The spec asks students to check unclear points with the instructor instead of inventing requirements. These are the choices this implementation makes:

1. Canceling an **event** leaves its registrations ACTIVE (attendees still see the event, marked CANCELED). The spec does not say whether they should be canceled automatically.
2. A student who cancels a registration may register again later (only ACTIVE registrations count as "already registered").
3. New events and edited events must be dated in the future.
4. Lowering capacity below the current number of registrations is rejected.
5. Registration IDs are generated by the system (`R-0001`, `R-0002`, …); event and attendee IDs are supplied by the user.

## Test suite

74 test runs across 9 test classes (JUnit 5, with `@DisplayName`, `@BeforeEach` and `@ParameterizedTest`):

- `model/` – `EventTest`, `AttendeeTest`, `RegistrationTest`: construction, validation, trimming, state transitions, equality, boundary values (capacity 0/1, start time exactly now)
- `repository/InMemoryRepositoryTest`: add, duplicate, lookup, ordering, filtering, unmodifiable results
- `service/EventServiceTest`, `AttendeeServiceTest`, `RegistrationServiceTest`: every functional requirement and business rule, normal paths and every exception
- `EventRegistrationSystemTest`: full lifecycle and the concurrency test
- `web/WebServerTest`: the HTTP API end to end (status codes, staff key, ownership checks)

## Cloud architecture

`CloudArchitecture.pdf` (in this folder) describes how the system would be hosted on **Microsoft Azure**: Azure App Service running the jar, Azure SQL Database for data, Microsoft Entra ID for sign-in, Key Vault for secrets, Application Insights for monitoring, plus scaling, failure handling and cost. Actual deployment is not required for the assignment.

For reference, the jar could be deployed with the Azure CLI:

```
az group create -n howard-events-rg -l eastus
az appservice plan create -n howard-events-plan -g howard-events-rg --is-linux --sku B1
az webapp create -n <unique-app-name> -g howard-events-rg -p howard-events-plan --runtime "JAVA:17-java17"
az webapp config appsettings set -n <unique-app-name> -g howard-events-rg --settings ADMIN_KEY=<strong-secret>
az webapp deploy -n <unique-app-name> -g howard-events-rg --src-path target/event-registration.jar --type jar
```
