package rest;

import data.ParliamentFactoryImpl;
import data.SpeakerImpl;
import data.SpeechImpl;
import io.javalin.Javalin;
import org.bson.conversions.Bson;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.texttechnologylab.data.ParliamentService;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Date;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testet RESTHandler.
 * Der Server läuft auf einem freien Port, die Daten kommen aus einem
 * selbst gebauten ParliamentService (ohne Datenbank).
 */
class RESTHandlerTest {

    private static Javalin app;
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    /**
     * Ein ParliamentService mit festen Testdaten. Er fragt keine Datenbank ab.
     */
    private static class FakeService extends ParliamentService {

        private final List<Speaker> speakers;
        private final List<Speech> speeches;

        FakeService() {
            super(new ParliamentFactoryImpl());

            Speaker first = new SpeakerImpl("1", "Nachname 1", "Vorname 1", null,
                    Date.valueOf("1990-08-16"), null, null, "SPD", Set.of(19, 20));
            Speaker second = new SpeakerImpl("2", "Nachname 2", "Vorname 2", null,
                    Date.valueOf("1975-02-03"), null, null, "CDU", Set.of(20));
            speakers = List.of(first, second);

            speeches = List.of(
                    new SpeechImpl("10", "Text 1", first, 20, Date.valueOf("2022-03-01"), 5),
                    new SpeechImpl("11", "Text 2", second, 20, Date.valueOf("2022-03-02"), 6),
                    new SpeechImpl("12", "Text 3", second, 19, Date.valueOf("2018-06-10"), 7));
        }

        @Override
        public List<Speaker> getSpeakers(Bson query, Bson filter, Bson sort) {
            return speakers;
        }

        @Override
        public List<Speech> getSpeeches(Bson query, Bson filter, Bson sort) {
            return speeches;
        }
    }

    /**
     * Startet den Server einmal vor allen Tests (Port 0 = ein freier Port).
     */
    @BeforeAll
    static void startServer() {
        app = new RESTHandler(new FakeService()).start(0);
    }

    /**
     * Stoppt den Server nach allen Tests.
     */
    @AfterAll
    static void stopServer() {
        app.stop();
    }

    /**
     * Schickt eine GET-Anfrage an den Testserver.
     */
    private static HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + app.port() + path))
                .GET()
                .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    /**
     * Schickt eine GET-Anfrage, prüft den Status 200 und gibt die Antwort als JSON-Liste zurück.
     */
    private static JSONArray getArray(String path) throws Exception {
        HttpResponse<String> response = get(path);
        assertEquals(200, response.statusCode());
        return new JSONArray(response.body());
    }

    @Test
    @DisplayName("Alle Abgeordneten")
    void testAllSpeakers() throws Exception {
        assertEquals(2, getArray("/speakers").length());
    }

    @Test
    @DisplayName("Die Antwort ist JSON")
    void testContentType() throws Exception {
        HttpResponse<String> response = get("/speakers");

        assertTrue(response.headers().firstValue("Content-Type").orElse("").startsWith("application/json"));
    }

    @Test
    @DisplayName("Abgeordnete filtern nach Partei (Groß-/Kleinschreibung egal)")
    void testFilterParty() throws Exception {
        assertEquals(1, getArray("/speakers?party=SPD").length());
        assertEquals(1, getArray("/speakers?party=spd").length());
        assertEquals(0, getArray("/speakers?party=FDP").length());
    }

    @Test
    @DisplayName("Abgeordnete filtern nach Name")
    void testFilterName() throws Exception {
        JSONArray result = getArray("/speakers?name=2");

        assertEquals(1, result.length());
        assertEquals("2", result.getJSONObject(0).getString("id"));
    }

    @Test
    @DisplayName("Abgeordnete filtern nach Wahlperiode")
    void testFilterPeriod() throws Exception {
        assertEquals(2, getArray("/speakers?period=20").length());
        assertEquals(1, getArray("/speakers?period=19").length());
    }

    @Test
    @DisplayName("Eine ungültige Wahlperiode gibt den Fehler 400")
    void testInvalidPeriod() throws Exception {
        assertEquals(400, get("/speakers?period=abc").statusCode());
    }

    @Test
    @DisplayName("Einen Abgeordneten über die ID holen")
    void testSpeakerById() throws Exception {
        HttpResponse<String> response = get("/speakers/1");

        assertEquals(200, response.statusCode());
        assertEquals("1", new JSONObject(response.body()).getString("id"));
    }

    @Test
    @DisplayName("Ein unbekannter Abgeordneter gibt den Fehler 404")
    void testSpeakerNotFound() throws Exception {
        HttpResponse<String> response = get("/speakers/999");

        assertEquals(404, response.statusCode());
        assertTrue(new JSONObject(response.body()).has("error"));
    }

    @Test
    @DisplayName("Alle Reden")
    void testAllSpeeches() throws Exception {
        assertEquals(3, getArray("/speeches").length());
    }

    @Test
    @DisplayName("Reden filtern nach Abgeordnetem")
    void testFilterSpeechesBySpeaker() throws Exception {
        assertEquals(2, getArray("/speeches?speakerId=2").length());
        assertEquals(0, getArray("/speeches?speakerId=999").length());
    }

    @Test
    @DisplayName("Reden filtern nach Text (Groß-/Kleinschreibung egal)")
    void testFilterSpeechesByText() throws Exception {
        assertEquals(3, getArray("/speeches?q=text").length());
        assertEquals(1, getArray("/speeches?q=1").length());
    }

    @Test
    @DisplayName("Eine Rede über die ID holen")
    void testSpeechById() throws Exception {
        HttpResponse<String> response = get("/speeches/10");
        JSONObject json = new JSONObject(response.body());

        assertEquals(200, response.statusCode());
        assertEquals("10", json.getString("id"));
        assertEquals("1", json.getString("speakerId"));
    }

    @Test
    @DisplayName("Eine unbekannte Rede gibt den Fehler 404")
    void testSpeechNotFound() throws Exception {
        assertEquals(404, get("/speeches/999").statusCode());
    }

    @Test
    @DisplayName("Die OpenAPI-Beschreibung gibt es unter /openapi")
    void testOpenApi() throws Exception {
        HttpResponse<String> response = get("/openapi");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("/speakers"));
        assertTrue(response.body().contains("/speeches"));
    }
}