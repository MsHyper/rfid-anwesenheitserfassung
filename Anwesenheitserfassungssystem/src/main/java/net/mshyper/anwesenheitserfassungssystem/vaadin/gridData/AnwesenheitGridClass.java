package net.mshyper.anwesenheitserfassungssystem.vaadin.gridData;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Diese Klasse wird in der Unterrichtsstundenansicht zum Erstellen der Tabelle verwendet.
 */
public class AnwesenheitGridClass {

    /**
     * ID des Schülers
     */
    private int sid;

    /**
     * Vorname des Schülers
     */
    private String vorname;

    /**
     * Nachname des Schülers
     */
    private String nachname;

    /**
     * Anwesenheit des Schülers im entsprechenden Unterricht (Anwesend, Fehlend).
     */
    private String anwesenheit;

    /**
     * Verspätung des Schülers im entsprechenden Unterricht.
     */
    private String verspaetung;

    /**
     * Der Konstruktor initialisiert jedes Attribut der Klasse, dabei wird die angegebene Verspätung in "-"
     * umformatiert, wenn -1 übergeben wird.
     * @param sid ID des entsprechenden Schülers
     * @param vorname Vorname des entsprechenden Schülers
     * @param nachname Nachname des entsprechenden Schülers
     * @param anwesenheit Anwesenheit des entsprechenden Schülers in der entsprechenden Unterreichsstunde
     * @param verspaetung Verspätung des entsprechenden Schülers in der entsprechenden Unterreichsstunde, falls er anwesend war.
     */
    public AnwesenheitGridClass(int sid, String vorname, String nachname, String anwesenheit, int verspaetung) {
        if(verspaetung == -1){
            this.verspaetung = "-";
        } else {
            this.verspaetung = Integer.toString(verspaetung);
        }
        this.sid = sid;
        this.vorname = vorname;
        this.nachname = nachname;
        this.anwesenheit = anwesenheit;

    }

    /**
     * Eine Hilfsmethode, die die Daten der Datenbankabfrage, gespeichert in einer Liste von Objektarrays,
     * in Instanzen dieser Klasse umwandelt.
     * @param objects Eine Liste mit Objektarrays, die in eine Liste von {@link AnwesenheitGridClass} umgewandelt werden sollen
     * @return Eine Liste von {@link AnwesenheitGridClass}, aus den angegebenen Objekten
     */
    public static List<AnwesenheitGridClass> createListfromObjects(List<Object[]> objects) {
        List<AnwesenheitGridClass> gridData = new ArrayList<AnwesenheitGridClass>();
        gridData.addAll(
                objects
                        .stream()
                        .map(row ->
                                new AnwesenheitGridClass(
                                        (int)   row[0],
                                        (String) row[1],
                                        (String) row[2],
                                        (String) row[3],
                                        (Integer) row[4]))
                        .collect(Collectors.toList()));

        return gridData;
    }

    public int getSid() {
        return sid;
    }

    public void setSid(int sid) {
        this.sid = sid;
    }

    public String getVorname() {
        return vorname;
    }

    public void setVorname(String vorname) {
        this.vorname = vorname;
    }

    public String getNachname() {
        return nachname;
    }

    public void setNachname(String nachname) {
        this.nachname = nachname;
    }

    public String getAnwesenheit() {
        return anwesenheit;
    }

    public void setAnwesenheit(String anwesenheit) {
        this.anwesenheit = anwesenheit;
    }

    public String getVerspaetung() {
        return verspaetung;
    }

    public void setVerspaetung(String verspaetung) {
        this.verspaetung = verspaetung;
    }


}
