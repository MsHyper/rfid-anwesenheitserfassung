package net.mshyper.anwesenheitserfassungssystem.vaadin.gridData;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Diese Klasse wird in der Ansicht für einzelnen Schüler zum Erstellen der Tabelle verwendet.
 */
public class SchuelerGridClass {

    /**
     * ID des Unterrichts
     */
    private int uid;

    /**
     * Datum des Unterrichts
     */
    private LocalDate datum;

    /**
     * Anwesenheit des Schülers im entsprechenden Unterricht
     */
    private String anwesenheit;

    /**
     * Verspätung des Schülers im entsprechenden Unterricht
     */
    private String verspaetung;

    /**
     * Der Konstruktor initialisiert jedes Attribut der Klasse, dabei wird die angegebene Verspätung in "-"
     * umformatiert, wenn null übergeben wird.
     * @param uid ID des entsprechenden Unterrichts
     * @param datum Datum des entsprechenden Unterrichts
     * @param anwesenheit Anwesenheit des entsprechenden Schülers in der entsprechenden Unterreichsstunde
     * @param verspaetung Verspätung des entsprechenden Schülers in der entsprechenden Unterreichsstunde, falls er anwesend war.
     */
    public SchuelerGridClass(int uid, LocalDate datum, String anwesenheit, Integer verspaetung) {
        this.uid = uid;
        this.datum = datum;
        this.anwesenheit = anwesenheit;
        if(verspaetung != null) {
            this.verspaetung = verspaetung.toString();
        } else {
            this.verspaetung = "-";
        }

    }

    /**
     * Eine Hilfsmethode, die die Daten der Datenbankabfrage, gespeichert in einer Liste von Objektarrays,
     * in Instanzen dieser Klasse umwandelt.
     * @param schueler Eine Liste mit Objektarrays, die in eine Liste von {@link SchuelerGridClass} umgewandelt werden sollen
     * @return Eine Liste von {@link SchuelerGridClass}, aus den angegebenen Objekten
     */
    public static List<SchuelerGridClass> returnSchulerGridListByObjectList(List<Object[]> schueler) {
        List<SchuelerGridClass> gridData = new ArrayList<SchuelerGridClass>();
        gridData.addAll(
                schueler.stream().map(
                                row -> new SchuelerGridClass(
                                        (Integer) row[0],
                                        ((Date) row[1]).toLocalDate(),
                                        (String) row[2],
                                        (Integer) row[3]
                                ))
                        .collect(Collectors.toList())

        );

        return gridData;
    }

    public int getUid() {
        return uid;
    }

    public void setUid(int uid) {
        this.uid = uid;
    }

    public LocalDate getDatum() {
        return datum;
    }

    public void setDatum(LocalDate datum) {
        this.datum = datum;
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
