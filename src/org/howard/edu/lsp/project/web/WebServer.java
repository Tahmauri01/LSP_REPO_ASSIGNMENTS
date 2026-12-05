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
}
