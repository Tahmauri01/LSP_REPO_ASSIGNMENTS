package org.howard.edu.lsp.project.web;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HexFormat;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpServer;

import org.howard.edu.lsp.project.EventRegistrationSystem;

/**
 * Optional web front end for the Event Registration System.
 *
 * <p>Uses the HTTP server built into the JDK, so the application runs as a
 * single jar with no other dependencies &ndash; on a laptop or on Azure App
 * Service (Java SE). Configuration comes from environment variables:</p>
 * <ul>
 *   <li>{@code PORT} (or the {@code server.port} system property that Azure
 *       App Service sets) &ndash; port to listen on (default 8080)</li>
 *   <li>{@code ADMIN_KEY} &ndash; staff key for managing events; if unset, a
 *       random key is generated and printed at start-up</li>
 *   <li>{@code SEED_DEMO_DATA} &ndash; set to {@code false} to start empty</li>
 * </ul>
 */
public final class WebServer {

    /** The underlying JDK HTTP server. */
    private final HttpServer server;

    /**
     * Creates (but does not start) a server.
     *
     * @param system the system to expose
     * @param port the port to listen on; 0 picks a free port
     * @param adminKey the staff key
     * @throws IOException if the port cannot be opened
     */
    public WebServer(EventRegistrationSystem system, int port, String adminKey) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/", new ApiHandler(system, adminKey));
        server.createContext("/", new StaticHandler());
        server.setExecutor(Executors.newFixedThreadPool(16));
    }

    /**
     * Starts accepting requests.
     */
    public void start() {
        server.start();
    }

    /**
     * Stops the server immediately.
     */
    public void stop() {
        server.stop(0);
    }

    /**
     * Returns the port the server is listening on.
     *
     * @return the port
     */
    public int getPort() {
        return server.getAddress().getPort();
    }

    /**
     * Starts the web application.
     *
     * @param args not used
     * @throws IOException if the server cannot start
     */
    public static void main(String[] args) throws IOException {
        // Azure App Service (Java SE) passes its port as -Dserver.port=80;
        // other hosts commonly use a PORT environment variable.
        int port = Integer.parseInt(envOrDefault("PORT", System.getProperty("server.port", "8080")));
        String adminKey = System.getenv("ADMIN_KEY");
        if (adminKey == null || adminKey.isBlank()) {
            byte[] random = new byte[12];
            new SecureRandom().nextBytes(random);
            adminKey = HexFormat.of().formatHex(random);
            System.out.println("ADMIN_KEY not set. Generated staff key for this run: " + adminKey);
        }
        EventRegistrationSystem system = new EventRegistrationSystem();
        if (!"false".equalsIgnoreCase(envOrDefault("SEED_DEMO_DATA", "true"))) {
            seedDemoData(system);
        }
        WebServer web = new WebServer(system, port, adminKey);
        web.start();
        System.out.println("Howard Event Registration running at http://localhost:" + web.getPort());
    }

    /**
     * Reads an environment variable.
     *
     * @param name the variable name
     * @param fallback value used when the variable is unset or blank
     * @return the value
     */
    private static String envOrDefault(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }

    /**
     * Adds a few sample events so the app is not empty on first run. Dates
     * are relative to today so they are always in the future.
     *
     * @param system the system to fill
     */
    static void seedDemoData(EventRegistrationSystem system) {
        LocalDate today = LocalDate.now();
        var events = system.events();
        events.createEvent("YARDFEST", "Homecoming Yardfest",
                "Live performances, food trucks and student organizations on the Yard.",
                "The Yard", at(today.plusDays(9), 13, 0), 500);
        events.createEvent("CAREER-TECH", "Tech Career Fair",
                "Meet recruiters for internships and full-time roles in software, data and cybersecurity.",
                "Blackburn Center Ballroom", at(today.plusDays(14), 10, 0), 250);
        events.createEvent("CODE-NIGHT", "Bison Code Night",
                "Pair-programming session and pizza. Bring a laptop and a project.",
                "Lee Hall, Room 1112", at(today.plusDays(4), 18, 30), 3);
        events.createEvent("CHAPEL-LECTURE", "Andrew Rankin Chapel Lecture",
                "Guest lecture on leadership and service, followed by a reception.",
                "Andrew Rankin Memorial Chapel", at(today.plusDays(21), 11, 0), 120);
        events.createEvent("STUDY-ABROAD", "Study Abroad Info Session",
                "Learn about exchange programs, scholarships and application deadlines.",
                "Founders Library, Browsing Room", at(today.plusDays(6), 15, 0), 40);
        events.createEvent("STEP-SHOW", "Greek Step Show",
                "Annual step show. Registration has closed; tickets were limited.",
                "Burr Gymnasium", at(today.plusDays(11), 19, 0), 800);
        events.closeEvent("STEP-SHOW");

        system.attendees().createAttendee("@02900001", "Jordan", "Ellis", "jordan.ellis@bison.howard.edu");
        system.attendees().createAttendee("@02900002", "Maya", "Brooks", "maya.brooks@bison.howard.edu");
        system.registrations().register("@02900002", "CODE-NIGHT");
        system.registrations().register("@02900001", "YARDFEST");
    }

    /**
     * Combines a date with a clock time.
     *
     * @param date the date
     * @param hour the hour (0&ndash;23)
     * @param minute the minute
     * @return the date-time
     */
    private static LocalDateTime at(LocalDate date, int hour, int minute) {
        return LocalDateTime.of(date, LocalTime.of(hour, minute));
    }

}
