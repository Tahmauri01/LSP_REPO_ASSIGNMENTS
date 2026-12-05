package org.howard.edu.lsp.project.service;

import java.util.List;

import org.howard.edu.lsp.project.exception.AttendeeNotFoundException;
import org.howard.edu.lsp.project.exception.DuplicateAttendeeException;
import org.howard.edu.lsp.project.model.Attendee;
import org.howard.edu.lsp.project.repository.Repository;

/**
 * Creates and retrieves attendee records (functional requirements 6&ndash;7).
 */
public class AttendeeService {

    /** Where attendees are stored. */
    private final Repository<Attendee> attendees;

    /**
     * Creates the service.
     *
     * @param attendees where attendees are stored
     */
    public AttendeeService(Repository<Attendee> attendees) {
        this.attendees = attendees;
    }

    /**
     * Creates a new attendee record.
     *
     * @param id unique attendee identifier
     * @param firstName first name
     * @param lastName last name
     * @param email email address
     * @return the new attendee
     * @throws org.howard.edu.lsp.project.exception.InvalidInputException if any value is missing or invalid
     * @throws DuplicateAttendeeException if the identifier is already used
     */
    public Attendee createAttendee(String id, String firstName, String lastName, String email) {
        Attendee attendee = new Attendee(id, firstName, lastName, email);
        if (!attendees.add(attendee)) {
            throw new DuplicateAttendeeException("An attendee with ID " + attendee.getId() + " already exists.");
        }
        return attendee;
    }

    /**
     * Retrieves an attendee by identifier.
     *
     * @param id the attendee identifier
     * @return the attendee
     * @throws AttendeeNotFoundException if no such attendee exists
     */
    public Attendee getAttendee(String id) {
        return attendees.findById(id)
                .orElseThrow(() -> new AttendeeNotFoundException("No attendee found with ID " + id + "."));
    }

    /**
     * Returns every attendee in the order created.
     *
     * @return an unmodifiable list of attendees
     */
    public List<Attendee> getAllAttendees() {
        return attendees.findAll();
    }   
}
