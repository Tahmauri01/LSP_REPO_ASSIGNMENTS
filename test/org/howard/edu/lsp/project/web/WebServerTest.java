package org.howard.edu.lsp.project.web;

import static org.junit.jupiter.api.Assertions.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

import org.howard.edu.lsp.project.EventRegistrationSystem;
import org.junit.jupiter.api.Test;

/**
 * Exercises the optional web API over real HTTP, plus the JSON writer.
 */
class WebServerTest {

    private static final String KEY = "test-key";
    private final HttpClient http = HttpClient.newHttpClient();

    /**
     * Sends a request and returns the response.
     *
     * @param port server port
     * @param method HTTP method
     * @param path path under the server root
     * @param form URL-encoded body, or {@code null}
     * @param admin whether to send the staff key
     * @return the response
     * @throws Exception if the request fails
     */
    private HttpResponse<String> call(int port, String method, String path, String form, boolean admin)
            throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .method(method, form == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(form))
                .header("Content-Type", "application/x-www-form-urlencoded");
        if (admin) {
            b.header("X-Admin-Key", KEY);
        }
        return http.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void endToEndOverHttp() throws Exception {
        EventRegistrationSystem system = new EventRegistrationSystem();
        WebServer server = new WebServer(system, 0, KEY);
        server.start();
        int port = server.getPort();
        try {
            assertEquals(200, call(port, "GET", "/api/health", null, false).statusCode());
            HttpResponse<String> page = call(port, "GET", "/", null, false);
            assertEquals(200, page.statusCode());
            assertTrue(page.body().contains("Bison Events"));
            assertEquals(404, call(port, "GET", "/nope", null, false).statusCode());

            String event = "id=E1&name=Lecture&description=Talk&location=Cramton&dateTime=2099-01-01T10:00&capacity=1";
            assertEquals(401, call(port, "POST", "/api/events", event, false).statusCode(), "staff key required");
            assertEquals(200, call(port, "POST", "/api/events", event, true).statusCode());
            assertEquals(409, call(port, "POST", "/api/events", event, true).statusCode(), "duplicate ID");
            assertEquals(400, call(port, "POST", "/api/events", "id=E2&capacity=x", true).statusCode());

            assertEquals(200, call(port, "POST", "/api/attendees",
                    "id=%4002900001&firstName=Ada&lastName=Smith&email=ada%40howard.edu", false).statusCode());
            assertEquals(200, call(port, "POST", "/api/attendees",
                    "id=B&firstName=Ben&lastName=Jones&email=ben%40howard.edu", false).statusCode());
            assertEquals(404, call(port, "GET", "/api/attendees/ghost", null, false).statusCode());

            HttpResponse<String> reg = call(port, "POST", "/api/registrations", "attendeeId=%4002900001&eventId=E1", false);
            assertEquals(200, reg.statusCode());
            assertTrue(reg.body().contains("\"status\":\"ACTIVE\""));
            assertEquals(409, call(port, "POST", "/api/registrations", "attendeeId=B&eventId=E1", false).statusCode(),
                    "event full");

            HttpResponse<String> list = call(port, "GET", "/api/events", null, false);
            assertTrue(list.body().contains("\"registered\":1"));
            assertTrue(list.body().contains("\"available\":0"));
            assertEquals(401, call(port, "GET", "/api/events/E1/attendees", null, false).statusCode());
            assertTrue(call(port, "GET", "/api/events/E1/attendees", null, true).body().contains("Ada"));

            assertEquals(401, call(port, "POST", "/api/registrations/R-0001/cancel", "attendeeId=B", false).statusCode(),
                    "cannot cancel someone else's registration");
            assertEquals(200, call(port, "POST", "/api/registrations/R-0001/cancel",
                    "attendeeId=%4002900001", false).statusCode());
            assertEquals("[]", call(port, "GET", "/api/attendees/%4002900001/registrations", null, false).body());

            assertEquals(200, call(port, "POST", "/api/events/E1/update",
                    "name=Lecture+2&description=Talk&location=Cramton&dateTime=2099-01-02T10:00&capacity=5", true)
                    .statusCode());
            assertEquals(200, call(port, "POST", "/api/events/E1/close", null, true).statusCode());
            assertEquals(409, call(port, "POST", "/api/registrations", "attendeeId=B&eventId=E1", false).statusCode(),
                    "closed event");
            assertEquals(200, call(port, "POST", "/api/events/E1/cancel", null, true).statusCode());
            assertTrue(call(port, "GET", "/api/events/E1", null, false).body().contains("CANCELED"));
            assertEquals(404, call(port, "POST", "/api/events/E1/explode", null, true).statusCode());
        } finally {
            server.stop();
        }
    }

    @Test
    void demoDataLoads() {
        EventRegistrationSystem system = new EventRegistrationSystem();
        WebServer.seedDemoData(system);
        assertEquals(6, system.events().getAllEvents().size());
        assertEquals(1, system.events().countActiveRegistrations("CODE-NIGHT"));
    }

    @Test
    void jsonEscapesAndNests() {
        Map<String, Object> nested = new java.util.LinkedHashMap<>();
        nested.put("a", java.util.Arrays.asList(1, true, null, "x\"y"));
        assertEquals("{\"a\":[1,true,null,\"x\\\"y\"]}", Json.write(nested));
        assertEquals("\"\\u003cb\\u003e\\n\"", Json.write("<b>\n"));
    }
}
