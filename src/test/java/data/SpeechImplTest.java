package data;

import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testet SpeechImpl.
 */
class SpeechImplTest {

    private SpeakerImpl speaker;
    private SpeechImpl speech;

    /**
     * Baut vor jedem Test eine frische Rede mit einem Abgeordneten.
     */
    @BeforeEach
    void setUp() {
        speaker = new SpeakerImpl("1", "Nachname", "Vorname", null,
                null, null, null, "SPD", Set.of(20));
        speech = new SpeechImpl("10", "Text", speaker, 20, Date.valueOf("2022-03-01"), 5);
    }

    @Test
    @DisplayName("Die Getter geben die Daten zurück")
    void testGetters() {
        assertEquals("10", speech.getID());
        assertEquals("Text", speech.getText());
        assertEquals(20, speech.getWP());
        assertEquals(5, speech.getProtocolID());
        assertEquals(Date.valueOf("2022-03-01"), speech.getDate());
        assertSame(speaker, speech.getSpeaker());
    }

    @Test
    @DisplayName("toJSON enthält die Daten der Rede")
    void testToJson() {
        JSONObject json = speech.toJSON();

        assertEquals("10", json.getString("id"));
        assertEquals("Text", json.getString("text"));
        assertEquals(20, json.getInt("wahlperiode"));
        assertEquals("2022-03-01", json.getString("date"));
        assertEquals(5, json.getInt("protocolId"));
    }

    @Test
    @DisplayName("toJSON enthält vom Abgeordneten nur ID und Namen")
    void testToJsonSpeaker() {
        JSONObject json = speech.toJSON();

        assertEquals("1", json.getString("speakerId"));
        assertEquals("Vorname Nachname", json.getString("speakerName"));
    }

    @Test
    @DisplayName("Ohne Abgeordneten und Datum fehlen die Felder im JSON")
    void testToJsonWithoutSpeaker() {
        SpeechImpl other = new SpeechImpl("11", "Text", null, 20, null, 6);
        JSONObject json = other.toJSON();

        assertFalse(json.has("speakerId"));
        assertFalse(json.has("date"));
    }

    @Test
    @DisplayName("Ein Abgeordneter nur mit ID: kein speakerName im JSON")
    void testToJsonSpeakerWithOnlyId() {
        SpeakerImpl onlyId = new SpeakerImpl("2", null, null, null, null, null, null, null, Set.of());
        SpeechImpl other = new SpeechImpl("11", "Text", onlyId, 20, null, 6);
        JSONObject json = other.toJSON();

        assertEquals("2", json.getString("speakerId"));
        assertFalse(json.has("speakerName"));
    }

    @Test
    @DisplayName("toJSON enthält den Tagesordnungspunkt")
    void testToJsonAgendaItem() {
        speech.setTop("Einzelplan 06");

        assertEquals("Einzelplan 06", speech.toJSON().getString("top"));
    }

    @Test
    @DisplayName("compareTo vergleicht über die ID")
    void testCompareTo() {
        SpeechImpl other = new SpeechImpl("11", "Text", null, 20, null, 6);

        assertTrue(speech.compareTo(other) < 0);
        assertEquals(0, speech.compareTo(speech));
    }
}