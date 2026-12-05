package org.howard.edu.lsp.project.web;

import java.util.LinkedHashMap;
import java.util.Map;
import org.howard.edu.lsp.project.model.Attendee;
import org.howard.edu.lsp.project.model.Event;
import org.howard.edu.lsp.project.model.Registration;
import org.howard.edu.lsp.project.service.EventService;

/**
 * Converts domain objects into the maps that are sent to the browser as JSON.
 * Keeping this here means the domain classes know nothing about the web.
 */
final class JsonViews {

    /**
     * Prevents instantiation of this utility class.
     */
    private JsonViews() {
    }

    /**
     * Describes an event, including how many seats are taken and left.
     *
     * @param event the event
     * @param events used to count seats
     * @return a JSON-ready map
     */
    static Map<String, Object> event(Event event, EventService events) {
        int registered = events.countActiveRegistrations(event.getId());
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", event.getId());
        m.put("name", event.getName());
        m.put("description", event.getDescription());
        m.put("location", event.getLocation());
        m.put("dateTime", event.getDateTime().toString());
        m.put("capacity", event.getCapacity());
        m.put("status", event.getStatus().name());
        m.put("registered", registered);
        m.put("available", event.getCapacity() - registered);
        return m;
    }

    /**
     * Describes an attendee.
     *
     * @param attendee the attendee
     * @return a JSON-ready map
     */
    static Map<String, Object> attendee(Attendee attendee) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", attendee.getId());
        m.put("firstName", attendee.getFirstName());
        m.put("lastName", attendee.getLastName());
        m.put("email", attendee.getEmail());
        return m;
    }

    /**
     * Describes a registration together with its event.
     *
     * @param registration the registration
     * @param events used to count seats for the embedded event
     * @return a JSON-ready map
     */
    static Map<String, Object> registration(Registration registration, EventService events) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", registration.getId());
        m.put("timestamp", registration.getTimestamp().toString());
        m.put("status", registration.getStatus().name());
        m.put("attendeeId", registration.getAttendee().getId());
        m.put("event", event(registration.getEvent(), events));
        return m;
    }

}
