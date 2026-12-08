Question 3 – Part C: Justification of Proposed Design

The proposed design fixes each deficiency from Part A while keeping the same behavior.

1. God class → cohesive, single-responsibility classes

The original processReservation() did pricing, discounting, display, storage, notification, and timestamping. In the new design each job has its own class:

Original responsibility	New owner (CRC card)
Hourly rate	Facility subclasses (Classroom, ConferenceRoom, Auditorium)
Discount	RequesterCategory implementations (StudentCategory, FacultyCategory, StandardCategory)
Total calculation	CostCalculator
Confirmation display	ConfirmationPrinter
Saving to reservations.txt	FileReservationRepository
"Sending confirmation"	EmailNotificationService
Timestamp	TimeProvider
Sequencing the steps	ReservationService

Each class now has one reason to change. For example, a new confirmation layout touches only ConfirmationPrinter, and switching to a database touches only the repository. ReservationService only coordinates; it contains no business rules of its own.

2. Public fields → encapsulated domain objects

The six public fields are gone. Requester data is private state of Requester, facility data of Facility, and the result of processing of Reservation. Each is built through a constructor, so it cannot be left half-initialized or changed by outside code mid-process. Reservation keeps the total and time as a real object instead of throwing them away, so other parts of the system can use the result.

3. Missing abstractions → explicit domain model

The CRC cards add the real-world concepts the original left out: Requester, Facility, and Reservation. Behavior now lives with the data it uses. A facility knows its own rate, and a requester (through its category) knows its own discount. This replaces "primitive obsession" with meaningful types and moves the magic numbers into the classes they describe.

4. Type-code conditionals → polymorphism (Open/Closed Principle)

Both if/else-if chains are replaced by polymorphism:

CostCalculator simply calls facility.getHourlyRate() and requester.getDiscountMultiplier(). It never asks which kind of facility or requester it has.
FacilityCatalog uses a lookup table to turn a type name into a Facility, and keeps the original "Unsupported facility type" behavior.

Adding an auditorium-like facility such as Lab, or a requester category such as StaffCategory, means adding a subclass (and registering a facility type in the catalog), not editing the pricing logic. The design is open for extension and closed for modification.

5. Concrete infrastructure → abstractions (Dependency Inversion Principle)

ReservationService depends on the ReservationRepository, NotificationService, and TimeProvider interfaces, not on FileWriter, "reservations.txt", or LocalDateTime.now(). The concrete classes FileReservationRepository and EmailNotificationService are plugged in. This has two benefits:

Flexibility: a DatabaseReservationRepository or SmsNotificationService can be swapped in without touching the reservation logic.
Testability: in unit tests, fake repositories, notifiers, and a fixed-time TimeProvider can be supplied, so cost and processing can be checked without writing files, printing, or depending on the real clock.
6. Presentation mixed with logic → separated

Formatting now lives only in ConfirmationPrinter, and pricing only in CostCalculator and the domain classes. The pricing model can be reused by a web or mobile front end without bringing console output along.

Same behavior as before

The redesign keeps every observable behavior. The rates (50 / 100 / 250) and multipliers (0.50 / 0.75 / 1.0) are unchanged. ReservationService runs the steps in the original order: confirmation, then file record (same name,facility,hours,total format), then the "Sending confirmation to …" message, then "Reservation processed at …". Unknown facility types still raise "Unsupported facility type".

Conclusion

The original class had low cohesion, high coupling, weak encapsulation, and type-code conditionals. The new design is a set of small, cohesive collaborating objects with hidden state, polymorphic behavior, and dependencies on abstractions. It is easier to understand, test, and extend as the university adds facilities, requester categories, storage options, and notification channels.