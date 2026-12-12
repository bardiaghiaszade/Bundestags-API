package data;

import org.json.JSONObject;
import org.texttechnologylab.data.ParliamentObject;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Eine Rede im Bundestag.
 * Die Klasse speichert nur die Daten und kann sich als JSON ausgeben.
 */
public class SpeechImpl implements Speech {

    private final String id;
    private final String text;
    private final Speaker speaker;
    private final int wahlperiode;
    private final Date date;
    private final int protocolId;
    private String top;

    /**
     * Erstellt eine neue Rede.
     */
    public SpeechImpl(String id, String text, Speaker speaker,
                      int wahlperiode, Date date, int protocolId) {
        this.id = id;
        this.text = text;
        this.speaker = speaker;
        this.wahlperiode = wahlperiode;
        this.date = date;
        this.protocolId = protocolId;
    }

    /**
     * Gibt top zurück (nicht im Interface, nur in unserer Klasse).
     */
    public String getTop() {
        return top;
    }

    public void setTop(String top) {
        this.top = top;
    }

    @Override
    public String getID() {
        return id;
    }

    @Override
    public String getText() {
        return text;
    }

    @Override
    public Speaker getSpeaker() {
        return speaker;
    }

    @Override
    public int getWP() {
        return wahlperiode;
    }

    @Override
    public Date getDate() {
        return date;
    }

    @Override
    public int getProtocolID() {
        return protocolId;
    }

    /**
     * Wandelt die Rede in JSON um.
     * Vom Abgeordneten speichern wir nur die ID und den Namen.
     * So gibt es keine Endlosschleife.
     */
    @Override
    public JSONObject toJSON() {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("text", text);
        json.put("wahlperiode", wahlperiode);
        json.put("date", date == null ? null : new SimpleDateFormat("yyyy-MM-dd").format(date));
        json.put("protocolId", protocolId);
        json.put("top", top);

        if (speaker != null) {
            json.put("speakerId", speaker.getID());
            if (speaker.getName() != null) {
                json.put("speakerName", speaker.getFirstName() + " " + speaker.getName());
            }
        }

        return json;
    }

    /**
     * Vergleicht zwei Objekte über ihre ID.
     */
    @Override
    public int compareTo(ParliamentObject other) {
        return id.compareTo(other.getID());
    }

    @Override
    public String toString() {
        return "Rede " + id + " (WP " + wahlperiode + ")";
    }
}