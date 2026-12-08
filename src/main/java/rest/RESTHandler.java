package rest;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.bson.Document;
import org.json.JSONArray;
import org.json.JSONObject;
import org.texttechnologylab.data.ParliamentService;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;

import java.util.List;

/**
 * Stellt die Reden und Abgeordneten des Bundestages als REST-API bereit.
 * Alle Antworten sind im JSON-Format.
 */
public class RESTHandler {

    private final ParliamentService service;

    /**
     * Erstellt den Handler. Die Daten kommen aus dem ParliamentService.
     */
    public RESTHandler(ParliamentService service) {
        this.service = service;
    }

    /**
     * Baut den Webserver und legt alle Routen fest.
     * Der Server wird hier noch nicht gestartet (praktisch für Tests).
     */
    public Javalin createApp() {
        Javalin app = Javalin.create();
        app.get("/speakers", this::getSpeakers);
        app.get("/speakers/{id}", this::getSpeaker);
        app.get("/speeches", this::getSpeeches);
        app.get("/speeches/{id}", this::getSpeech);
        return app;
    }

    /**
     * Startet den Webserver auf dem angegebenen Port.
     */
    public void start(int port) {
        createApp().start(port);
    }

    /**
     * Gibt alle Abgeordneten zurück. Optional filtern nach Partei, Name und Wahlperiode.
     */
    private void getSpeakers(Context ctx) {
        String party = ctx.queryParam("party");
        String name = ctx.queryParam("name");
        Integer period = ctx.queryParamAsClass("period", Integer.class).allowNullable().get();

        JSONArray result = new JSONArray();
        for (Speaker speaker : loadSpeakers()) {
            if (party != null && !party.equalsIgnoreCase(speaker.getParty())) {
                continue;
            }
            if (name != null && !contains(speaker.getName(), name)) {
                continue;
            }
            if (period != null && !speaker.getPeriods().contains(period)) {
                continue;
            }
            result.put(speaker.toJSON());
        }
        sendJson(ctx, result.toString());
    }

    /**
     * Gibt einen einzelnen Abgeordneten über seine ID zurück.
     */
    private void getSpeaker(Context ctx) {
        String id = ctx.pathParam("id");
        for (Speaker speaker : loadSpeakers()) {
            if (speaker.getID().equals(id)) {
                sendJson(ctx, speaker.toJSON().toString());
                return;
            }
        }
        sendNotFound(ctx, "Abgeordneter nicht gefunden");
    }

    /**
     * Gibt alle Reden zurück. Optional filtern nach Abgeordnetem, Wahlperiode und Text.
     */
    private void getSpeeches(Context ctx) {
        String speakerId = ctx.queryParam("speakerId");
        String text = ctx.queryParam("q");
        Integer period = ctx.queryParamAsClass("period", Integer.class).allowNullable().get();

        JSONArray result = new JSONArray();
        for (Speech speech : loadSpeeches()) {
            if (speakerId != null
                    && (speech.getSpeaker() == null || !speakerId.equals(speech.getSpeaker().getID()))) {
                continue;
            }
            if (period != null && speech.getWP() != period) {
                continue;
            }
            if (text != null && !contains(speech.getText(), text)) {
                continue;
            }
            result.put(speech.toJSON());
        }
        sendJson(ctx, result.toString());
    }

    /**
     * Gibt eine einzelne Rede über ihre ID zurück.
     */
    private void getSpeech(Context ctx) {
        String id = ctx.pathParam("id");
        for (Speech speech : loadSpeeches()) {
            if (speech.getID().equals(id)) {
                sendJson(ctx, speech.toJSON().toString());
                return;
            }
        }
        sendNotFound(ctx, "Rede nicht gefunden");
    }

    /**
     * Holt alle Abgeordneten aus der Datenbank (leere Abfrage = alles).
     */
    private List<Speaker> loadSpeakers() {
        return service.getSpeakers(new Document(), new Document(), new Document());
    }

    /**
     * Holt alle Reden aus der Datenbank (leere Abfrage = alles).
     */
    private List<Speech> loadSpeeches() {
        return service.getSpeeches(new Document(), new Document(), new Document());
    }

    /**
     * Prüft, ob ein Text einen Suchbegriff enthält (Groß- und Kleinschreibung egal).
     */
    private boolean contains(String text, String part) {
        return text != null && text.toLowerCase().contains(part.toLowerCase());
    }

    /**
     * Schickt einen Text als JSON zurück.
     */
    private void sendJson(Context ctx, String json) {
        ctx.contentType("application/json").result(json);
    }

    /**
     * Schickt den Fehler 404 mit einer kurzen JSON-Nachricht zurück.
     */
    private void sendNotFound(Context ctx, String message) {
        ctx.status(404);
        sendJson(ctx, new JSONObject().put("error", message).toString());
    }
}