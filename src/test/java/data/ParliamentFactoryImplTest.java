package data;

import org.bson.Document;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;

import java.sql.Date;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testet ParliamentFactoryImpl.
 * Die Feldnamen sind die aus der echten Datenbank.
 */
class ParliamentFactoryImplTest {

    private final ParliamentFactoryImpl factory = new ParliamentFactoryImpl();

    /**
     * Baut einen vollständigen Eintrag für einen Abgeordneten.
     */
    private Document speakerDocument() {
        return new Document("_id", "1")
                .append("name", "Nachname")
                .append("vorname", "Vorname")
                .append("beruf", "etwas")
                .append("geburtstag", Date.valueOf("1990-08-16"))
                .append("akademischer_titel", "Dr.")
                .append("partei", "SPD")
                .append("perioden", List.of(19, 20));
    }

    @Test
    @DisplayName("Aus einem Eintrag wird ein Abgeordneter")
    void testGetSpeaker() {
        Speaker speaker = factory.getSpeaker(speakerDocument());

        assertNotNull(speaker);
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
    @DisplayName("Fehlende Felder machen keine Fehler")
    void testGetSpeakerWithMissingFields() {
        Speaker speaker = factory.getSpeaker(new Document("_id", "2"));

        assertEquals("2", speaker.getID());
        assertNull(speaker.getName());
        assertNull(speaker.getBirthday());
        assertNotNull(speaker.getPeriods());
        assertTrue(speaker.getPeriods().isEmpty());
    }

    @Test
    @DisplayName("Der Tagesordnungspunkt wird übernommen")
    void testAgendaItem() {
        Document document = new Document("_id", "ID3").append("top", "Einzelplan 06");

        SpeechImpl speech = (SpeechImpl) factory.getSpeech(document);

        assertEquals("Einzelplan 06", speech.getTop());
    }

    @Test
    @DisplayName("Ein Wert, der kein Datum ist, wird zu null")
    void testNoDate() {
        Document document = speakerDocument().append("geburtstag", "kein Datum");

        assertNull(factory.getSpeaker(document).getBirthday());
    }

    @Test
    @DisplayName("Geburtsort und Anrede-Titel werden übernommen")
    void testExtraFields() {
        Document document = speakerDocument()
                .append("geburtsort", "Ort")
                .append("anrede_titel", "Herr");

        SpeakerImpl speaker = (SpeakerImpl) factory.getSpeaker(document);

        assertEquals("Ort", speaker.getBirthplace());
        assertEquals("Herr", speaker.getAnredeTitle());
    }

    @Test
    @DisplayName("Zahlen in den Wahlperioden werden übernommen, der Rest nicht")
    void testPeriodsIgnoreWrongValues() {
        Document document = speakerDocument().append("perioden", Arrays.asList(19, "x", 20));

        assertEquals(Set.of(19, 20), factory.getSpeaker(document).getPeriods());
    }

    @ParameterizedTest
    @ValueSource(strings = {"SPD", "CDU", "BÜNDNIS 90/DIE GRÜNEN"})
    @DisplayName("Die Partei wird übernommen")
    void testParties(String party) {
        Document document = new Document("_id", "1").append("partei", party);

        assertEquals(party, factory.getSpeaker(document).getParty());
    }

    @Test
    @DisplayName("Aus einem Eintrag wird eine Rede, der Abgeordnete hat nur die ID")
    void testGetSpeech() throws Exception {
        Document document = new Document("_id", "ID1")
                .append("content", "Text")
                .append("speaker", "1")
                .append("wp", 20)
                .append("datum", Date.valueOf("2022-03-01"))
                .append("protocolid", 5);

        Speech speech = factory.getSpeech(document);

        assertEquals("ID1", speech.getID());
        assertEquals("Text", speech.getText());
        assertEquals(20, speech.getWP());
        assertEquals(5, speech.getProtocolID());
        assertEquals(Date.valueOf("2022-03-01"), speech.getDate());
        assertNotNull(speech.getSpeaker());
        assertEquals("1", speech.getSpeaker().getID());
        assertNull(speech.getSpeaker().getName());
    }

    @Test
    @DisplayName("Eine Rede ohne Abgeordneten hat null als Abgeordneten")
    void testGetSpeechWithoutSpeaker() {
        Speech speech = factory.getSpeech(new Document("_id", "ID2").append("content", "Text"));

        assertNull(speech.getSpeaker());
        assertEquals(0, speech.getWP());
    }
}