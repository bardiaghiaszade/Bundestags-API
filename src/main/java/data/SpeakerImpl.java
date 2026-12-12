package data;

import org.json.JSONArray;
import org.json.JSONObject;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * Ein Abgeordneter des Bundestages.
 * Die Klasse speichert nur die Daten und kann sich als JSON ausgeben.
 */
public class SpeakerImpl implements Speaker {

    private final String id;
    private final String name;
    private final String firstName;
    private final String profession;
    private final Date birthday;
    private final Date dateOfDeath;
    private final String academicTitle;
    private final String party;
    private final Set<Integer> periods;
    private final List<Speech> speeches = new ArrayList<>();
    // aus Datenbank !!
    private String birthplace;
    private String anredeTitle;

    /**
     * Erstellt einen neuen Abgeordneten.
     */
    public SpeakerImpl(String id, String name, String firstName, String profession,
                       Date birthday, Date dateOfDeath, String academicTitle,
                       String party, Set<Integer> periods) {
        this.id = id;
        this.name = name;
        this.firstName = firstName;
        this.profession = profession;
        this.birthday = birthday;
        this.dateOfDeath = dateOfDeath;
        this.academicTitle = academicTitle;
        this.party = party;
        this.periods = periods;
    }

    /**
     * Fügt dem Abgeordneten eine Rede hinzu.
     */
    public void addSpeech(Speech speech) {
        speeches.add(speech);
    }


    /**
     * Gibt den Geburtsort zurück (nicht im Interface, nur in unserer Klasse).
     */
    public String getBirthplace() {
        return birthplace;
    }

    public void setBirthplace(String birthplace) {
        this.birthplace = birthplace;
    }

    /**
     * Gibt den Anrede-Titel zurück (nicht im Interface, nur in unserer Klasse).
     */
    public String getAnredeTitle() {
        return anredeTitle;
    }

    public void setAnredeTitle(String anredeTitle) {
        this.anredeTitle = anredeTitle;
    }


    @Override
    public String getID() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getFirstName() {
        return firstName;
    }

    @Override
    public String getProfession() {
        return profession;
    }

    @Override
    public Date getBirthday() {
        return birthday;
    }

    @Override
    public Date getDateofDeath() {
        return dateOfDeath;
    }

    @Override
    public String getAcademicTitle() {
        return academicTitle;
    }

    @Override
    public String getParty() {
        return party;
    }

    @Override
    public Set<Integer> getPeriods() {
        return periods;
    }

    @Override
    public List<Speech> getSpeeches() {
        return speeches;
    }

    /**
     * Wandelt den Abgeordneten in JSON um.
     * Von den Reden speichern wir nur die IDs. So gibt es keine Endlosschleife,
     * denn eine Rede kennt ihren Abgeordneten auch wieder.
     */
    @Override
    public JSONObject toJSON() {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("name", name);
        json.put("firstName", firstName);
        json.put("profession", profession);
        json.put("birthday", formatDate(birthday));
        json.put("dateOfDeath", formatDate(dateOfDeath));
        json.put("academicTitle", academicTitle);
        json.put("party", party);
        json.put("periods", new JSONArray(periods));
        json.put("birthplace", birthplace);
        json.put("anredeTitle", anredeTitle);

        JSONArray speechIds = new JSONArray();
        for (Speech speech : speeches) {
            speechIds.put(speech.getID());
        }
        json.put("speeches", speechIds);
        return json;
    }

    /**
     * Gibt das Datum als Text zurück, oder null wenn es kein Datum gibt.
     */
    private String formatDate(Date date) {
        if (date == null) {
            return null;
        }
        return new SimpleDateFormat("yyyy-MM-dd").format(date);
    }

    /**
     * Vergleicht zwei Objekte über ihre ID.
     */
    @Override
    public int compareTo(org.texttechnologylab.data.ParliamentObject other) {
        return id.compareTo(other.getID());
    }

    @Override
    public String toString() {
        return firstName + " " + name + " (" + party + ")";
    }
}