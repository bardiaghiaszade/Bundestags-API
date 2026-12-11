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
 * Die Feldnamen müssen zur Factory passen. Wenn dort etwas geändert wird, hier auch.
 */
class ParliamentFactoryImplTest {

    private final ParliamentFactoryImpl factory = new ParliamentFactoryImpl();

    /**
     * Baut einen vollständigen Eintrag für einen Abgeordneten.
     */
    private Document speakerDocument() {
        return new Document("_id", "1")
                .append("name", "Nachname")
                .append("firstName", "Vorname")
                .append("profession", "etwas")
                .append("birthday", "1990-08-16")
                .append("academicTitle", "Dr.")
                .append("party", "SPD")
                .append("periods", List.of(19, 20));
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
    @DisplayName("Ein Datum kann auch als Datum-Objekt gespeichert sein")
    void testDateAsDateObject() {
        Document document = speakerDocument().append("dateofDeath", Date.valueOf("2020-01-02"));

        assertEquals(Date.valueOf("2020-01-02"), factory.getSpeaker(document).getDateofDeath());
    }

    @Test
    @DisplayName("Ein kaputtes Datum wird zu null")
    void testBrokenDate() {
        Document document = speakerDocument().append("birthday", "kein Datum");

        assertNull(factory.getSpeaker(document).getBirthday());
    }

    @Test
    @DisplayName("Zahlen in den Wahlperioden werden übernommen, der Rest nicht")
    void testPeriodsIgnoreWrongValues() {
        Document document = speakerDocument().append("periods", Arrays.asList(19, "x", 20));

        assertEquals(Set.of(19, 20), factory.getSpeaker(document).getPeriods());
    }

    @ParameterizedTest
    @ValueSource(strings = {"SPD", "CDU", "BÜNDNIS 90/DIE GRÜNEN"})
    @DisplayName("Die Partei wird übernommen")
    void testParties(String party) {
        Document document = new Document("_id", "1").append("party", party);

        assertEquals(party, factory.getSpeaker(document).getParty());
    }

    @Test
    @DisplayName("Aus einem Eintrag wird eine Rede mit Abgeordnetem")
    void testGetSpeech() throws Exception {
        Document document = new Document("_id", "10")
                .append("text", "Text")
                .append("speaker", speakerDocument())
                .append("wp", 20)
                .append("date", "2022-03-01")
                .append("protocolID", 5);

        Speech speech = factory.getSpeech(document);

        assertEquals("10", speech.getID());
        assertEquals("Text", speech.getText());
        assertEquals(20, speech.getWP());
        assertEquals(5, speech.getProtocolID());
        assertEquals(Date.valueOf("2022-03-01"), speech.getDate());
        assertNotNull(speech.getSpeaker());
        assertEquals("Nachname", speech.getSpeaker().getName());
    }

    @Test
    @DisplayName("Eine Rede ohne Abgeordneten hat null als Abgeordneten")
    void testGetSpeechWithoutSpeaker() {
        Speech speech = factory.getSpeech(new Document("_id", "11").append("text", "Text"));

        assertNull(speech.getSpeaker());
        assertEquals(0, speech.getWP());
    }
}