package org.howard.edu.lsp.project.web;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import org.howard.edu.lsp.project.EventRegistrationSystem;
import org.howard.edu.lsp.project.exception.AttendeeNotFoundException;
import org.howard.edu.lsp.project.exception.EventNotFoundException;
import org.howard.edu.lsp.project.exception.InvalidInputException;
import org.howard.edu.lsp.project.exception.RegistrationNotFoundException;
import org.howard.edu.lsp.project.exception.RegistrationSystemException;
import org.howard.edu.lsp.project.model.Registration;
import org.howard.edu.lsp.project.service.EventService;

/**
 * Handles every request under {@code /api/}: translates HTTP requests into
 * calls on {@link EventRegistrationSystem} and results (or exceptions) into
 * JSON responses.
 *
 * <p>Endpoints that change events, or list who is attending, require the
 * staff key in the {@code X-Admin-Key} header ("authorized users" in
 * requirement 1).</p>
 */
public class ApiHandler implements HttpHandler {

    /** Largest request body accepted, in bytes. */
    private static final int MAX_BODY_BYTES = 64 * 1024;

    /** The system the API operates on. */
    private final EventRegistrationSystem system;
    /** Staff key required for event-management endpoints. */
    private final byte[] adminKey;

    /**
     * Creates the handler.
     *
     * @param system the system to operate on
     * @param adminKey the staff key required for event-management endpoints
     */
    public ApiHandler(EventRegistrationSystem system, String adminKey) {
        this.system = system;
        this.adminKey = adminKey.getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Routes a request and writes the response.
     *
     * @param exchange the HTTP request and response
     * @throws IOException if the response cannot be written
     */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            Object result;
            // One lock around every operation keeps multi-step checks (for
            // example "capacity >= registrations") consistent across threads.
            synchronized (system) {
                result = route(exchange);
            }
            send(exchange, 200, result);
        } catch (UnauthorizedException e) {
            send(exchange, 401, error(e.getMessage()));
        } catch (NotFoundRoute e) {
            send(exchange, 404, error("No such endpoint."));
        } catch (EventNotFoundException | AttendeeNotFoundException | RegistrationNotFoundException e) {
            send(exchange, 404, error(e.getMessage()));
        } catch (InvalidInputException e) {
            send(exchange, 400, error(e.getMessage()));
        } catch (RegistrationSystemException e) {
            send(exchange, 409, error(e.getMessage()));
        } catch (RuntimeException e) {
            System.err.println("Unexpected error handling " + exchange.getRequestURI() + ": " + e);
            send(exchange, 500, error("Something went wrong. Please try again."));
        }
    }

    /**
     * Dispatches a request to the matching operation.
     *
     * @param ex the HTTP exchange
     * @return the object to send back as JSON
     * @throws IOException if the request body cannot be read
     */
    private Object route(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String[] p = ex.getRequestURI().getPath().replaceAll("/+$", "").split("/");
        // p[0] = "", p[1] = "api", p[2] = resource, ...
        int n = p.length;
        boolean get = "GET".equals(method);
        boolean post = "POST".equals(method);
        EventService events = system.events();

        if (n == 3 && get && p[2].equals("health")) {
            return Map.of("status", "UP");
        }
        if (n >= 3 && p[2].equals("events")) {
            if (n == 3 && get) {
                return events.getAllEvents().stream().map(e -> JsonViews.event(e, events)).toList();
            }
            if (n == 3 && post) {
                requireAdmin(ex);
                Map<String, String> f = form(ex);
                return JsonViews.event(events.createEvent(f.get("id"), f.get("name"), f.get("description"),
                        f.get("location"), dateTime(f.get("dateTime")), integer(f.get("capacity"), "Capacity")), events);
            }
            String id = decode(p[3]);
            if (n == 4 && get) {
                return JsonViews.event(events.getEvent(id), events);
            }
            if (n == 5 && get && p[4].equals("attendees")) {
                requireAdmin(ex);
                return system.registrations().getAttendeesForEvent(id).stream().map(JsonViews::attendee).toList();
            }
            if (n == 5 && post) {
                requireAdmin(ex);
                switch (p[4]) {
                    case "update" -> {
                        Map<String, String> f = form(ex);
                        return JsonViews.event(events.updateEvent(id, f.get("name"), f.get("description"),
                                f.get("location"), dateTime(f.get("dateTime")),
                                integer(f.get("capacity"), "Capacity")), events);
                    }
                    case "close" -> {
                        return JsonViews.event(events.closeEvent(id), events);
                    }
                    case "cancel" -> {
                        return JsonViews.event(events.cancelEvent(id), events);
                    }
                    default -> throw new NotFoundRoute();
                }
            }
        }
        if (n >= 3 && p[2].equals("attendees")) {
            if (n == 3 && post) {
                Map<String, String> f = form(ex);
                return JsonViews.attendee(system.attendees().createAttendee(
                        f.get("id"), f.get("firstName"), f.get("lastName"), f.get("email")));
            }
            String id = decode(p[3]);
            if (n == 4 && get) {
                return JsonViews.attendee(system.attendees().getAttendee(id));
            }
            if (n == 5 && get && p[4].equals("registrations")) {
                return system.registrations().getActiveRegistrationsForAttendee(id).stream()
                        .map(r -> JsonViews.registration(r, events)).toList();
            }
        }
        if (n >= 3 && p[2].equals("registrations")) {
            if (n == 3 && post) {
                Map<String, String> f = form(ex);
                return JsonViews.registration(
                        system.registrations().register(f.get("attendeeId"), f.get("eventId")), events);
            }
            if (n == 5 && post && p[4].equals("cancel")) {
                Map<String, String> f = form(ex);
                Registration r = system.registrations().getRegistration(decode(p[3]));
                // Students may cancel only their own registration; staff may cancel any.
                if (!r.getAttendee().getId().equals(f.get("attendeeId")) && !isAdmin(ex)) {
                    throw new UnauthorizedException("You can only cancel your own registrations.");
                }
                return JsonViews.registration(system.registrations().cancelRegistration(r.getId()), events);
            }
        }
        throw new NotFoundRoute();
    }

    /**
     * Checks whether the request carries the correct staff key, using a
     * constant-time comparison.
     *
     * @param ex the HTTP exchange
     * @return {@code true} if the key matches
     */
    private boolean isAdmin(HttpExchange ex) {
        String given = ex.getRequestHeaders().getFirst("X-Admin-Key");
        return given != null && MessageDigest.isEqual(adminKey, given.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Rejects the request unless it carries the correct staff key.
     *
     * @param ex the HTTP exchange
     * @throws UnauthorizedException if the key is missing or wrong
     */
    private void requireAdmin(HttpExchange ex) {
        if (!isAdmin(ex)) {
            throw new UnauthorizedException("A valid staff key is required for this action.");
        }
    }

    /**
     * Reads a URL-encoded form body ({@code a=1&b=2}).
     *
     * @param ex the HTTP exchange
     * @return the decoded fields
     * @throws IOException if the body cannot be read
     */
    private static Map<String, String> form(HttpExchange ex) throws IOException {
        Map<String, String> fields = new HashMap<>();
        try (InputStream in = ex.getRequestBody()) {
            byte[] body = in.readNBytes(MAX_BODY_BYTES + 1);
            if (body.length > MAX_BODY_BYTES) {
                throw new InvalidInputException("Request is too large.");
            }
            for (String pair : new String(body, StandardCharsets.UTF_8).split("&")) {
                if (pair.isEmpty()) {
                    continue;
                }
                int eq = pair.indexOf('=');
                String key = decode(eq < 0 ? pair : pair.substring(0, eq));
                String value = eq < 0 ? "" : decode(pair.substring(eq + 1));
                fields.put(key, value);
            }
        }
        return fields;
    }

    /**
     * URL-decodes a value.
     *
     * @param value the encoded value
     * @return the decoded value
     */
    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    /**
     * Parses an ISO date-time such as {@code 2026-10-24T18:00}.
     *
     * @param value the text, possibly {@code null}
     * @return the date-time, or {@code null} if the value is blank
     * @throws InvalidInputException if the text is not a valid date-time
     */
    private static LocalDateTime dateTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("Date and time '" + value + "' is not valid.");
        }
    }

    /**
     * Parses a whole number.
     *
     * @param value the text
     * @param field the field name used in the error message
     * @return the number
     * @throws InvalidInputException if the text is not a whole number
     */
    private static int integer(String value, String field) {
        try {
            return Integer.parseInt(value == null ? "" : value.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException(field + " must be a whole number.");
        }
    }

    /**
     * Builds an error body.
     *
     * @param message the message to show the user
     * @return a JSON-ready map
     */
    private static Map<String, Object> error(String message) {
        return Map.of("error", message == null ? "Error" : message);
    }

    /**
     * Writes a JSON response.
     *
     * @param ex the HTTP exchange
     * @param status the HTTP status code
     * @param body the object to serialize
     * @throws IOException if the response cannot be written
     */
    private static void send(HttpExchange ex, int status, Object body) throws IOException {
        byte[] bytes = Json.write(body instanceof List<?> || body instanceof Map<?, ?> ? body : Map.of())
                .getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }

    /**
     * Signals that the requested path or method does not match any endpoint.
     */
    private static final class NotFoundRoute extends RuntimeException {
        /** Serialization version. */
        private static final long serialVersionUID = 1L;

        /**
         * Creates the exception.
         */
        NotFoundRoute() {
            super("No such endpoint.");
        }
    }

    /**
     * Signals that the caller is not allowed to perform the operation.
     */
    private static final class UnauthorizedException extends RuntimeException {
        /** Serialization version. */
        private static final long serialVersionUID = 1L;

        /**
         * Creates the exception.
         *
         * @param message the message to show the user
         */
        UnauthorizedException(String message) {
            super(message);
        }
    }
}
