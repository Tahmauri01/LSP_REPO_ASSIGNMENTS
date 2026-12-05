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
public class WebServer {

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

}
