package data;

import org.bson.Document;
import org.texttechnologylab.data.ParliamentFactory;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Baut aus einem Datenbank-Eintrag ein Speaker- oder Speech-Objekt.
 * Die Feldnamen im Eintrag heißen wie die Methoden in den Interfaces
 * (zum Beispiel getFirstName -> "firstName").
 */
public class ParliamentFactoryImpl implements ParliamentFactory {

    // Felder eines Abgeordneten
    private static final String SPEAKER_NAME = "name";
    private static final String SPEAKER_FIRST_NAME = "firstName";
    private static final String SPEAKER_PROFESSION = "profession";
    private static final String SPEAKER_BIRTHDAY = "birthday";
    private static final String SPEAKER_DEATH = "dateofDeath";
    private static final String SPEAKER_TITLE = "academicTitle";
    private static final String SPEAKER_PARTY = "party";
    private static final String SPEAKER_PERIODS = "periods";

    // Felder einer Rede
    private static final String SPEECH_TEXT = "text";
    private static final String SPEECH_SPEAKER = "speaker";
    private static final String SPEECH_PERIOD = "wp";
    private static final String SPEECH_DATE = "date";
    private static final String SPEECH_PROTOCOL = "protocolID";

    /**
     * Erstellt einen Abgeordneten aus einem Datenbank-Eintrag.
     */
    @Override
    public Speaker getSpeaker(Document bsonDocument) {
        return new SpeakerImpl(
                readId(bsonDocument),
                readString(bsonDocument, SPEAKER_NAME),
                readString(bsonDocument, SPEAKER_FIRST_NAME),
                readString(bsonDocument, SPEAKER_PROFESSION),
                readDate(bsonDocument, SPEAKER_BIRTHDAY),
                readDate(bsonDocument, SPEAKER_DEATH),
                readString(bsonDocument, SPEAKER_TITLE),
                readString(bsonDocument, SPEAKER_PARTY),
                readPeriods(bsonDocument, SPEAKER_PERIODS));
    }

    /**
     * Erstellt eine Rede aus einem Datenbank-Eintrag.
     * Wir nehmen an, dass der Abgeordnete als eigener Eintrag in der Rede steckt.
     */
    @Override
    public Speech getSpeech(Document bsonDocument) {
        Speaker speaker = null;
        Object speakerEntry = bsonDocument.get(SPEECH_SPEAKER);
        if (speakerEntry instanceof Document speakerDocument) {
            speaker = getSpeaker(speakerDocument);
        }

        return new SpeechImpl(
                readId(bsonDocument),
                readString(bsonDocument, SPEECH_TEXT),
                speaker,
                readInt(bsonDocument, SPEECH_PERIOD),
                readDate(bsonDocument, SPEECH_DATE),
                readInt(bsonDocument, SPEECH_PROTOCOL));
    }

    /**
     * Liest die ID. MongoDB nennt sie "_id", manchmal gibt es auch ein Feld "id".
     */
    private String readId(Document document) {
        Object value = document.get("id");
        if (value == null) {
            value = document.get("_id");
        }
        return value == null ? null : value.toString();
    }

    /**
     * Liest ein Feld als Text. Gibt null zurück, wenn es das Feld nicht gibt.
     */
    private String readString(Document document, String key) {
        Object value = document.get(key);
        return value == null ? null : value.toString();
    }

    /**
     * Liest ein Feld als Zahl. Gibt 0 zurück, wenn es das Feld nicht gibt.
     */
    private int readInt(Document document, String key) {
        Object value = document.get(key);
        return value instanceof Number number ? number.intValue() : 0;
    }

    /**
     * Liest ein Datum. Die Datenbank speichert es als Datum oder als Text (yyyy-MM-dd).
     * Gibt null zurück, wenn es kein Datum gibt.
     */
    private Date readDate(Document document, String key) {
        Object value = document.get(key);
        if (value instanceof Date date) {
            return date;
        }
        if (value instanceof String text) {
            try {
                return new SimpleDateFormat("yyyy-MM-dd").parse(text);
            } catch (ParseException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * Liest eine Liste von Wahlperioden und macht daraus eine Menge.
     */
    private Set<Integer> readPeriods(Document document, String key) {
        Set<Integer> periods = new HashSet<>();
        Object value = document.get(key);
        if (value instanceof List<?> list) {
            for (Object entry : list) {
                if (entry instanceof Number number) {
                    periods.add(number.intValue());
                }
            }
        }
        return periods;
    }
}