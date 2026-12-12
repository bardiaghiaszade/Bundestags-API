package data;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testet SpeakerImpl.
 */
class SpeakerImplTest {

    private SpeakerImpl speaker;
    private SpeechImpl speech;

    /**
     * Baut vor jedem Test einen frischen Abgeordneten mit einer Rede.
     */
    @BeforeEach
    void setUp() {
        speaker = new SpeakerImpl("1", "Nachname", "Vorname", "etwas",
                Date.valueOf("1990-08-16"), null, "Dr.", "SPD", Set.of(19, 20));
        speech = new SpeechImpl("10", "Text", speaker, 20, Date.valueOf("2022-03-01"), 5);
        speaker.addSpeech(speech);
    }

    @Test
    @DisplayName("Die Getter geben die Daten zurück")
    void testGetters() {
        assertEquals("1", speaker.getID());
        assertEquals("Nachname", speaker.getName());
        assertEquals("Vorname", speaker.getFirstName());
        assertEquals("etwas", speaker.getProfession());
        assertEquals("Dr.", speaker.getAcademicTitle());
        assertEquals("SPD", speaker.getParty());
        assertEquals(Set.of(19, 20), speaker.getPeriods());
        assertEquals(Date.valueOf("1990-08-16"), speaker.getBirthday());
        assertNull(speaker.getDateofDeath());
    }

    @Test
    @DisplayName("addSpeech fügt eine Rede hinzu")
    void testAddSpeech() {
        assertEquals(1, speaker.getSpeeches().size());
        assertSame(speech, speaker.getSpeeches().get(0));
    }

    @Test
    @DisplayName("toJSON enthält die Daten des Abgeordneten")
    void testToJson() {
        JSONObject json = speaker.toJSON();

        assertEquals("1", json.getString("id"));
        assertEquals("Nachname", json.getString("name"));
        assertEquals("Vorname", json.getString("firstName"));
        assertEquals("SPD", json.getString("party"));
        assertEquals("1990-08-16", json.getString("birthday"));
        assertEquals(2, json.getJSONArray("periods").length());
    }

    @Test
    @DisplayName("Ein fehlendes Datum steht nicht im JSON")
    void testToJsonWithoutDate() {
        assertFalse(speaker.toJSON().has("dateOfDeath"));
    }

    @Test
    @DisplayName("Geburtsort und Anrede-Titel können gesetzt werden")
    void testExtraFields() {
        speaker.setBirthplace("Ort");
        speaker.setAnredeTitle("Herr");

        assertEquals("Ort", speaker.getBirthplace());
        assertEquals("Herr", speaker.getAnredeTitle());
    }

    @Test
    @DisplayName("toJSON enthält Geburtsort und Anrede-Titel")
    void testToJsonExtraFields() {
        speaker.setBirthplace("Ort");
        speaker.setAnredeTitle("Herr");
        JSONObject json = speaker.toJSON();

        assertEquals("Ort", json.getString("birthplace"));
        assertEquals("Herr", json.getString("anredeTitle"));
    }
    
    @Test
    @DisplayName("toJSON schreibt von den Reden nur die IDs")
    void testToJsonSpeechIds() {
        JSONArray speechIds = speaker.toJSON().getJSONArray("speeches");

        assertEquals(1, speechIds.length());
        assertEquals("10", speechIds.getString(0));
    }

    @Test
    @DisplayName("compareTo vergleicht über die ID")
    void testCompareTo() {
        SpeakerImpl other = new SpeakerImpl("2", null, null, null, null, null, null, null, Set.of());

        assertTrue(speaker.compareTo(other) < 0);
        assertTrue(other.compareTo(speaker) > 0);
        assertEquals(0, speaker.compareTo(speaker));
    }

    @Test
    @DisplayName("toString zeigt Name und Partei")
    void testToString() {
        assertEquals("Vorname Nachname (SPD)", speaker.toString());
    }
}