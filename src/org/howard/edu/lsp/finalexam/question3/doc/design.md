Question 3 – Part B: Proposed Improved Design (CRC Cards)

The redesign keeps all existing behavior: the same rates, the same discounts (any other requester type pays full price), the same confirmation text, the same reservations.txt record format, the same notification message, the same processing timestamp, and the same "Unsupported facility type" error.

Class: Requester

Responsibilities:

Know the requester's name and e-mail address.
Know its requester category.
Give the discount multiplier that applies to it (by asking its category).

Collaborators:

RequesterCategory
Class: RequesterCategory (interface / abstract class)

Responsibilities:

Define the contract for giving a discount multiplier for a type of requester.

Collaborators:

None (implemented by StudentCategory, FacultyCategory, StandardCategory)
Class: StudentCategory (implements RequesterCategory)

Responsibilities:

Give the student discount multiplier (0.50).

Collaborators:

None
Class: FacultyCategory (implements RequesterCategory)

Responsibilities:

Give the faculty discount multiplier (0.75).

Collaborators:

None
Class: StandardCategory (implements RequesterCategory)

Responsibilities:

Give the no-discount multiplier (1.0) for all other requesters, as in the original behavior.

Collaborators:

None
Class: Facility (abstract class)

Responsibilities:

Know the facility's name.
Define the contract for giving the facility's hourly rate.

Collaborators:

None (extended by Classroom, ConferenceRoom, Auditorium)
Class: Classroom (extends Facility)

Responsibilities:

Give the classroom hourly rate (50.0).

Collaborators:

None
Class: ConferenceRoom (extends Facility)

Responsibilities:

Give the conference room hourly rate (100.0).

Collaborators:

None
Class: Auditorium (extends Facility)

Responsibilities:

Give the auditorium hourly rate (250.0).

Collaborators:

None
Class: FacilityCatalog

Responsibilities:

Map facility type names ("CLASSROOM", "CONFERENCE_ROOM", "AUDITORIUM") to the matching Facility class, using a lookup table rather than conditionals.
Create the Facility for a requested type and name.
Reject unknown facility types with "Unsupported facility type".

Collaborators:

Facility (Classroom, ConferenceRoom, Auditorium)
Class: Reservation

Responsibilities:

Know its requester, facility, number of hours, total cost, and processing time.
Protect its own state (private fields, set through a constructor).

Collaborators:

Requester
Facility
Class: CostCalculator

Responsibilities:

Compute the reservation total as facility hourly rate × hours × requester discount multiplier.

Collaborators:

Facility
Requester
Class: ReservationRepository (interface)

Responsibilities:

Define the contract for saving a reservation record.

Collaborators:

Reservation
Class: FileReservationRepository (implements ReservationRepository)

Responsibilities:

Append a reservation to reservations.txt in the format name,facility,hours,total.
Handle file input/output and its errors.

Collaborators:

Reservation
Class: ConfirmationPrinter

Responsibilities:

Format and display the confirmation (header, requester, facility, hours, total).

Collaborators:

Reservation
Class: NotificationService (interface)

Responsibilities:

Define the contract for notifying a requester that a reservation is confirmed.

Collaborators:

Reservation
Class: EmailNotificationService (implements NotificationService)

Responsibilities:

Send (currently display) "Sending confirmation to <email>" for a reservation.

Collaborators:

Reservation
Requester
Class: TimeProvider (interface; default implementation uses the system clock)

Responsibilities:

Give the current date and time used to timestamp a reservation.

Collaborators:

None
Class: ReservationService

Responsibilities:

Coordinate the processing of a reservation request; it holds no pricing, formatting, storage, or notification logic itself.
Get the Facility, compute the cost, and create the Reservation.
In order: ask for the confirmation to be displayed, the record saved, the requester notified, and the processing time reported ("Reservation processed at …").

Collaborators:

FacilityCatalog
Requester
CostCalculator
Reservation
ConfirmationPrinter
ReservationRepository
NotificationService
TimeProvider