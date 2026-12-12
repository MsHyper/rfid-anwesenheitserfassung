package net.mshyper.anwesenheitserfassungssystem.vaadin.gridData;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


/**
 * Diese Klasse wird in der Ansicht für einen Kurs mit allen Schülern zum Erstellen der Tabelle verwendet.
 */
public class KursSchuelerGridClass{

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
     * Anzahl der Anwesenheit des Schülers
     */
    private int anwesenheit;

    /**
     * Anzahl der Verspätungen des Schülers
     */
    private String verspaetungen;

    /**
     * Der Konstruktor initialisiert jedes Attribut der Klasse, dabei wird die angegebene Verspätung in "-"
     * umformatiert, wenn -1 übergeben wird und die Anwesenheit von einem Long in einen Integer umformatiert.
     * @param sid ID des entsprechenden Schülers
     * @param vorname Vorname des entsprechenden Schülers
     * @param nachname Nachname des entsprechenden Schülers
     * @param anwesenheit Anzahl der Anwesenheit des entsprechenden Schülers in einem Kurs
     * @param verspaetungen Anzahl der Verspätungen des entsprechenden Schülers in einem Kurs
     */
    public KursSchuelerGridClass(int sid, String vorname, String nachname, long anwesenheit, long verspaetungen) {
        this.sid = sid;
        this.vorname = vorname;
        this.nachname = nachname;
        this.anwesenheit = (int) anwesenheit;
        if(verspaetungen == -1){
            this.verspaetungen = "-";
        } else {
            this.verspaetungen = String.valueOf(verspaetungen);
        }
    }

    /**
     * Eine Hilfsmethode, die die Daten der Datenbankabfrage, gespeichert in einer Liste von Objektarrays,
     * in Instanzen dieser Klasse umwandelt.
     * @param objects Eine Liste mit Objektarrays, die in eine Liste von {@link KursSchuelerGridClass} umgewandelt werden sollen
     * @return Eine Liste von {@link KursSchuelerGridClass}, aus den angegebenen Objekten
     */
    public static List<KursSchuelerGridClass> returnKursSchuelerGridByObjects(List<Object[]> objects){
        List<KursSchuelerGridClass> gridData = new ArrayList<KursSchuelerGridClass>();
        gridData.addAll(
                objects.stream().map(
                                row -> new KursSchuelerGridClass(
                                        (int) row[0],
                                        (String) row[1],
                                        (String) row[2],
                                        (long) row[3],
                                        (long) row[4]
                                ))
                        .collect(Collectors.toList())

        );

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

    public int getAnwesenheit() {
        return anwesenheit;
    }

    public void setAnwesenheit(int anwesenheit) {
        this.anwesenheit = anwesenheit;
    }

    public String getVerspaetungen() {
        return verspaetungen;
    }

    public void setVerspaetungen(String verspaetungen) {
        this.verspaetungen = verspaetungen;
    }

}
