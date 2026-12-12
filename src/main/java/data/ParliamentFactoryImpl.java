package data;

import org.bson.Document;
import org.texttechnologylab.data.ParliamentFactory;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Baut aus einem Datenbank-Eintrag ein Speaker- oder Speech-Objekt.
 */
public class ParliamentFactoryImpl implements ParliamentFactory {

    // Felder eines Abgeordneten
    private static final String SPEAKER_NAME = "name";
    private static final String SPEAKER_FIRST_NAME = "vorname";
    private static final String SPEAKER_PROFESSION = "beruf";
    private static final String SPEAKER_BIRTHDAY = "geburtstag";
    private static final String SPEAKER_TITLE = "akademischer_titel";
    private static final String SPEAKER_PARTY = "partei";
    private static final String SPEAKER_PERIODS = "perioden";
    private static final String SPEAKER_BIRTHPLACE = "geburtsort";
    private static final String SPEAKER_ANREDE_TITLE = "anrede_titel";

    // Felder einer Rede
    private static final String SPEECH_TEXT = "content";
    private static final String SPEECH_SPEAKER = "speaker";
    private static final String SPEECH_PERIOD = "wp";
    private static final String SPEECH_DATE = "datum";
    private static final String SPEECH_PROTOCOL = "protocolid";
    private static final String SPEECH_TOP = "top";

    /**
     * Erstellt einen Abgeordneten aus einem Datenbank-Eintrag.
     * Ein Sterbedatum gibt es in den Einträgen nicht, deshalb ist es immer null.
     */
    @Override
    public Speaker getSpeaker(Document bsonDocument) {
        SpeakerImpl speaker = new SpeakerImpl(
                readString(bsonDocument, "_id"),
                readString(bsonDocument, SPEAKER_NAME),
                readString(bsonDocument, SPEAKER_FIRST_NAME),
                readString(bsonDocument, SPEAKER_PROFESSION),
                readDate(bsonDocument, SPEAKER_BIRTHDAY),
                null,
                readString(bsonDocument, SPEAKER_TITLE),
                readString(bsonDocument, SPEAKER_PARTY),
                readPeriods(bsonDocument, SPEAKER_PERIODS));
        speaker.setBirthplace(readString(bsonDocument, SPEAKER_BIRTHPLACE));
        speaker.setAnredeTitle(readString(bsonDocument, SPEAKER_ANREDE_TITLE));
        return speaker;
    }

    /**
     * Erstellt eine Rede aus einem Datenbank-Eintrag.
     * In der Rede steht nur die ID des Abgeordneten. Darum bekommt die Rede
     * einen Abgeordneten, der nur eine ID hat. Alle anderen Daten sind leer.
     */
    @Override
    public Speech getSpeech(Document bsonDocument) {
        Speaker speaker = null;
        String speakerId = readString(bsonDocument, SPEECH_SPEAKER);
        if (speakerId != null) {
            speaker = new SpeakerImpl(speakerId, null, null, null, null, null, null, null, new HashSet<>());
        }

        SpeechImpl speech = new SpeechImpl(
                readString(bsonDocument, "_id"),
                readString(bsonDocument, SPEECH_TEXT),
                speaker,
                readInt(bsonDocument, SPEECH_PERIOD),
                readDate(bsonDocument, SPEECH_DATE),
                readInt(bsonDocument, SPEECH_PROTOCOL));
        speech.setTop(readString(bsonDocument, SPEECH_TOP));
        return speech;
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
     * Liest ein Datum. Gibt null zurück, wenn es kein Datum gibt.
     */
    private Date readDate(Document document, String key) {
        Object value = document.get(key);
        return value instanceof Date date ? date : null;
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