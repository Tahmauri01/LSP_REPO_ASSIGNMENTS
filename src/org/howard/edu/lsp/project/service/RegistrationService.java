package org.howard.edu.lsp.project.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.howard.edu.lsp.project.exception.DuplicateRegistrationException;
import org.howard.edu.lsp.project.exception.EventFullException;
import org.howard.edu.lsp.project.exception.EventNotOpenException;
import org.howard.edu.lsp.project.exception.RegistrationNotFoundException;
import org.howard.edu.lsp.project.model.Attendee;
import org.howard.edu.lsp.project.model.Event;
import org.howard.edu.lsp.project.model.Registration;
import org.howard.edu.lsp.project.repository.Repository;

/**
 * Registers attendees for events, cancels registrations and answers
 * event/attendee queries (functional requirements 8&ndash;11).
 *
 * <p>This class is where the registration business rules live: no duplicate
 * registrations, capacity never exceeded, no registrations for CLOSED or
 * CANCELED events, and canceling a registration frees its seat.</p>
 */
public class RegistrationService {
    
    /** Used to look up events and count seats. */
    private final EventService eventService;
    /** Used to look up attendees. */
    private final AttendeeService attendeeService;
    /** Where registrations are stored. */
    private final Repository<Registration> registrations;
    /** Source of the current time. */
    private final Clock clock;
    /** Next number to try when generating a registration ID. */
    private final AtomicInteger nextNumber = new AtomicInteger(1);

}
