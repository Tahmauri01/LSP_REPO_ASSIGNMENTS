Question 3 – Part A: Object-Oriented Design Evaluation

ReservationProcessor works, but it breaks several core object-oriented principles and design heuristics. These are the main deficiencies.

1. A "god class" with low cohesion (violates the Single Responsibility Principle)

The single method processReservation() does at least six unrelated jobs:

Works out the hourly rate from facilityType.
Applies a discount from requesterType.
Formats and prints the confirmation (System.out.println("Reservation Confirmation"), etc.).
Saves the reservation to reservations.txt with a FileWriter.
"Sends" the confirmation ("Sending confirmation to " + requesterEmail).
Gets and prints the processing time with LocalDateTime.now().

The class therefore has many reasons to change: a new rate, a new discount rule, a new confirmation layout, a database instead of a text file, real e-mail instead of a print statement. Unrelated responsibilities are tangled together in one method, so a change to one risks breaking the others. It goes against the heuristic that a class should capture one key abstraction.

2. Broken encapsulation and information hiding

All six fields (requesterName, requesterEmail, facilityName, facilityType, requesterType, hours) are public, and there is no constructor. Any client can change them at any time, or leave them unset, before or during processing. The class cannot protect its invariants; for example, nothing ensures that hours is set or that facilityType holds a known value. This breaks the heuristic that all data should be hidden inside its class. It also exposes the internal representation, so clients become coupled to the field names.

3. Missing domain abstractions and the "primitive obsession" smell

The real-world concepts in the problem are a requester, a facility, and a reservation. None of them is modeled as a class. Instead their data is flattened into loose strings and an int inside one "processor" object:

Requester data is requesterName, requesterEmail, and requesterType.
Facility data is facilityName and facilityType.
The reservation itself, including its total and time, is never an object. total is a local variable that is printed and written to a file and then discarded, so no other part of the system can use the result.

Because facilityType and requesterType are plain strings ("CLASSROOM", "STUDENT"), the type system cannot help. The rules tied to each type, the rate and the discount, cannot live with the data they describe. The class is named for an action ("Processor") rather than a thing, a sign of procedural design dressed up as a class.

4. Type-code conditionals instead of polymorphism (violates the Open/Closed Principle)

Two if/else-if chains switch on type codes:

facilityType: CLASSROOM gives 50.0, CONFERENCE_ROOM gives 100.0, AUDITORIUM gives 250.0.
requesterType: STUDENT gives × 0.50, FACULTY gives × 0.75.

Adding a facility (e.g., LAB) or a requester category (e.g., STAFF) means editing processReservation() itself, so the class is not closed for modification. Type-specific behavior that should belong to separate Facility and requester-category classes is centralized in conditionals. Rates and discount factors are also hard-coded magic numbers buried in the logic, not data owned by the objects they describe.

5. Tight coupling to concrete infrastructure (violates the Dependency Inversion Principle)

The business logic depends directly on low-level, concrete details:

java.io.FileWriter and the hard-coded file name "reservations.txt" for storage.
System.out for both the confirmation and the "notification".
LocalDateTime.now() for the time.

No abstractions sit between the reservation rules and these mechanisms. Changing storage (to a database), notification (to real e-mail or SMS), or output (to a web page) means rewriting this class. It also cannot be unit tested on its own: every call writes to a real file, prints to the console, and reads the system clock.

6. Presentation mixed with business logic

The pricing calculation and the console formatting of the confirmation are in the same method. The core domain logic, what a reservation costs, cannot be reused in another interface (a web app, a mobile app, a report) without also getting the println output. Separating the model from its presentation is a basic OO design goal.

Summary

ReservationProcessor is one large procedure. It keeps public data apart from behavior, encodes variation with string type codes and conditionals, and is wired directly to the file system, console, and clock. The result is low cohesion, high coupling, weak encapsulation, and a design that has to be modified rather than extended as the university adds facilities, requester types, storage options, or notification channels.