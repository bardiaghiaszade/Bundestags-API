package rest;

import data.SpeakerImpl;
import data.SpeechImpl;

import io.javalin.Javalin;
import io.javalin.http.BadRequestResponse;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiContent;
import io.javalin.openapi.OpenApiParam;
import io.javalin.openapi.OpenApiResponse;
import io.javalin.openapi.plugin.OpenApiPlugin;
import io.javalin.openapi.plugin.swagger.SwaggerPlugin;

import org.bson.Document;
import org.json.JSONArray;
import org.json.JSONObject;
import org.texttechnologylab.data.ParliamentService;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;

import java.util.List;

/**
 * Stellt die Reden und Abgeordneten des Bundestages als REST-API bereit.
 * Die Antworten sind JSON. Die OpenAPI-Beschreibung gibt es unter /openapi,
 * die Weboberfläche (Swagger) unter /swagger.
 * und main page ( / ) ist mit /swagger verbunden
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
     * Legt die Routen fest und startet den Webserver auf dem Port.
     */
    public Javalin start(int port) {
        return Javalin.create(config -> {
            config.registerPlugin(new OpenApiPlugin(openApi ->
                    openApi.withDefinitionConfiguration((version, definition) ->
                            definition.info(info -> info.title("Bundestags-API")))));
            config.registerPlugin(new SwaggerPlugin());


            config.routes.get("/", ctx -> ctx.redirect("/swagger"));


            config.routes.get("/speakers", this::getSpeakers);
            config.routes.get("/speakers/{id}", this::getSpeaker);
            config.routes.get("/speeches", this::getSpeeches);
            config.routes.get("/speeches/{id}", this::getSpeech);
        }).start(port);
    }


    //Abgeordneter ----------------------------------------------------------------------------------------------------

    //QueryParam: Um eine Liste von Abgeordneten zu filtern
    //PathParam: Um einen bestimmten Abgeordneten mit seiner ID zu rufen

    /**
     * Alle Abgeordneten. Optional filtern nach Partei, Name und Wahlperiode.
     */
    @OpenApi(
            path = "/speakers",
            methods = HttpMethod.GET,
            summary = "Alle Abgeordneten, optional gefiltert",
            queryParams = {
                    @OpenApiParam(name = "party"),
                    @OpenApiParam(name = "name"),
                    @OpenApiParam(name = "period", type = Integer.class)
            },
            responses = @OpenApiResponse(status = "200", content = @OpenApiContent(from = SpeakerImpl[].class))
    )

    /**
     * Alle Abgeordneten(leere Abfrage = alles)
     */
    private List<Speaker> loadSpeakers() {
        return service.getSpeakers(new Document(), new Document(), new Document());
    }


    public void getSpeakers(Context ctx) {
        String party = ctx.queryParam("party");
        String name = ctx.queryParam("name");
        Integer period = readPeriod(ctx);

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
        ctx.json(result.toString());
    }

    /**
     * Ein Abgeordneter
     */
    @OpenApi(
            path = "/speakers/{id}",
            methods = HttpMethod.GET,
            summary = "Ein Abgeordneter über seine ID",
            pathParams = @OpenApiParam(name = "id"),
            responses = {
                    @OpenApiResponse(status = "200", content = @OpenApiContent(from = SpeakerImpl.class)),
                    @OpenApiResponse(status = "404")
            }
    )
    public void getSpeaker(Context ctx) {
        String id = ctx.pathParam("id");
        for (Speaker speaker : loadSpeakers()) {
            if (speaker.getID().equals(id)) {
                ctx.json(speaker.toJSON().toString());
                return;
            }
        }
        notFound(ctx, "Abgeordneter nicht gefunden");
    }


    //Rede --------------------------------------------------------------------------------------------------------

    //QueryParam: Um eine Liste von Reden zu filtern
    //PathParam: Um eine bestimmte Rede mit ihrer ID zu rufen

    /**
     * Alle Reden. Optional filtern nach Abgeordnetem, Wahlperiode und Text.
     */
    @OpenApi(
            path = "/speeches",
            methods = HttpMethod.GET,
            summary = "Alle Reden, optional gefiltert",
            queryParams = {
                    @OpenApiParam(name = "speakerId"),
                    @OpenApiParam(name = "period", type = Integer.class),
                    @OpenApiParam(name = "q")
            },
            responses = @OpenApiResponse(status = "200", content = @OpenApiContent(from = SpeechImpl[].class))
    )

    /**
     * Alle Reden (leere Abfrage = alles).
     */
    private List<Speech> loadSpeeches() {
        return service.getSpeeches(new Document(), new Document(), new Document());
    }


    public void getSpeeches(Context ctx) {
        String speakerId = ctx.queryParam("speakerId");
        String text = ctx.queryParam("q");
        Integer period = readPeriod(ctx);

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
        ctx.json(result.toString());
    }

    /**
     * Eine Rede
     */
    @OpenApi(
            path = "/speeches/{id}",
            methods = HttpMethod.GET,
            summary = "Eine Rede über ihre ID",
            pathParams = @OpenApiParam(name = "id"),
            responses = {
                    @OpenApiResponse(status = "200", content = @OpenApiContent(from = SpeechImpl.class)),
                    @OpenApiResponse(status = "404")
            }
    )
    public void getSpeech(Context ctx) {
        String id = ctx.pathParam("id");
        for (Speech speech : loadSpeeches()) {
            if (speech.getID().equals(id)) {
                ctx.json(speech.toJSON().toString());
                return;
            }
        }
        notFound(ctx, "Rede nicht gefunden");
    }



    /**
     * Liest die Wahlperiode aus der URL. Gibt null zurück wenn sie fehlt.
     * Wenn es keine Zahl ist kommt der Fehler 400.
     */
    private Integer readPeriod(Context ctx) {
        String text = ctx.queryParam("period");
        if (text == null) {
            return null;
        }
        try {
            return Integer.valueOf(text);
        } catch (NumberFormatException e) {
            throw new BadRequestResponse("period muss eine Zahl sein");
        }
    }

    /**
     * Prüft, ob ein Text einen Suchbegriff enthält (Groß und Kleinschreibung egal).
     */
    private boolean contains(String text, String part) {
        return text != null && text.toLowerCase().contains(part.toLowerCase());
    }

    /**
     * Antwortet mit dem Fehler 404 und einer kurzen JSON-Nachricht.
     */
    private void notFound(Context ctx, String message) {
        ctx.status(HttpStatus.NOT_FOUND);
        ctx.json(new JSONObject().put("error", message).toString());
    }
}