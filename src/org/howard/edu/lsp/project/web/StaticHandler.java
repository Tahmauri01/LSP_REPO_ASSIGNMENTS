package org.howard.edu.lsp.project.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Serves the single-page web front end ({@code static/index.html}) from the classpath.
 */
public class StaticHandler implements HttpHandler {

    /** The HTML page, loaded once. */
    private final byte[] page;

    /**
     * Loads the page once at start-up.
     *
     * @throws IllegalStateException if the page is missing from the classpath
     */
    public StaticHandler() {
        try (InputStream in = StaticHandler.class.getResourceAsStream("static/index.html")) {
            if (in == null) {
                throw new IllegalStateException("static/index.html not found on the classpath.");
            }
            page = in.readAllBytes();
        } catch (IOException e) {
            throw new IllegalStateException("Could not read static/index.html", e);
        }
    }

    /**
     * Returns the page for {@code /} and 404 for anything else.
     *
     * @param ex the HTTP request and response
     * @throws IOException if the response cannot be written
     */
    @Override
    public void handle(HttpExchange ex) throws IOException {
        boolean root = "/".equals(ex.getRequestURI().getPath()) || "/index.html".equals(ex.getRequestURI().getPath());
        byte[] body = root ? page : "Not found".getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", root ? "text/html; charset=utf-8" : "text/plain");
        ex.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        ex.getResponseHeaders().set("X-Frame-Options", "DENY");
        ex.sendResponseHeaders(root ? 200 : 404, body.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(body);
        }
    }
}
