package net.mshyper.anwesenheitserfassungssystem.database.parser;

import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.theme.lumo.LumoUtility;

import net.mshyper.anwesenheitserfassungssystem.database.entities.Kurs;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Lehrer;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Unterricht;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Vertretungseintrag;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.*;
import org.apache.commons.lang3.StringUtils;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

/**
 * Teil des Untis-Parsers
 * Parser für die Vertretungseinträgedatei GPU014
 */
public class VertretungsParser {

    /**
     * Das Repository, um die Unterrichtstabelle der Datenbank abzufragen.
     */
    private final UnterrichtRepository urep;

    /**
     * Das Repository, um die Lehrertabelle der Datenbank abzufragen.
     */
    private final LehrerRepository lrep;

    /**
     * Das Repository, um die Unterrichtszeittabelle der Datenbank abzufragen.
     */
    private final UnterrichtszeitRepository uzrep;

    /**
     * Das Repository, um die Kurstabelle der Datenbank abzufragen.
     */
    private final KursRepository krep;

    /**
     * Das Repository, um die Vertretungseintragtabelle der Datenbank abzufragen.
     */
    private final VertretungseintragRepository vrep;

    /**
     * String zum Erstellen der ERROR Datei.
     */
    private String errors;

    /**
     * {@link Instant} zum speichern der aktuellen Bearbeitungszeit.
     */
    private Instant time;

    /**
     * Zähler für die erfassten Einträge.
     */
    private int countVertretungsplanEintragungenErfasst;
    /**
     * Zähler für die Fehler.
     */
    private int countFehler;

    public List<String> ausnahmen;

    /**
     * Der Konstruktor für den Vertretungseintrags-Parser.
     * @param vrep {@link VertretungseintragRepository} Zur Abfrage der Vertretungseintragdaten
     */
    public VertretungsParser(UnterrichtRepository urep, LehrerRepository lrep, UnterrichtszeitRepository uzrep, KursRepository krep, VertretungseintragRepository vrep, String[] ausnahmen) {
        this.ausnahmen = Arrays.asList(ausnahmen);
        this.urep = urep;
        this.lrep = lrep;
        this.uzrep = uzrep;
        this.krep = krep;
        this.vrep = vrep;
        errors = "";
        countVertretungsplanEintragungenErfasst = 0;
        countFehler = 0;
    }

    /**
     * Liest die Vertretungseintragdatei Zeile für Zeile und ruft die
     * entsprechende Methode zum Erstellen des
     * Vertretungseintrags nach der Vertretungsart auf,
     * dabei werden nicht relevante Einträge ignoriert
     * @param file GPU014
     * @param dateBefore Datum bis wann der Vertretungsplan importiert werden soll, nicht null
     */
    public void vertretungsParser(File file, LocalDate dateBefore) {
        this.time = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        dateBefore = dateBefore.plusDays(1);
        String[] lineArray;
        try (BufferedReader br = Files.newBufferedReader(Path.of(file.getPath()), StandardCharsets.UTF_8)) {
            for (String line : br.lines().toList()) {
                char someChar = ';';
                int count = StringUtils.countMatches(line, someChar);

                if (count == 21) {
                    line = line.replaceAll("\"", "");
                    lineArray = line.split(";");

                    if (!ausnahmen.contains(lineArray[14])) {
                        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd");
                        LocalDate datum = LocalDate.parse(lineArray[1], dtf);
                        if(datum.isBefore(dateBefore)) {
                            lineArray[14] = removeDoubleEntries(lineArray[14]);
                            if(lineArray[19].toCharArray().length == 0){
                                errors += Arrays.toString(lineArray) + " Vertretungsart nicht angegeben" + "\n";
                                countFehler++;
                                continue;
                            }
                            char vertretungsart = lineArray[19].charAt(0);



                            switch (vertretungsart) {
                                case 'T':
                                    verlegung(datum, lineArray,  vertretungsart);
                                    break;
                                case 'F':
                                    verlegung(datum, lineArray, vertretungsart);
                                    break;
                                case 'R':
                                    verlegung(datum, lineArray,  vertretungsart);
                                    break;
                                case 'S':
                                    break;
                                case 'P':
                                    break;
                                case 'W':
                                    break;
                                case 'C':
                                    entfall(datum, lineArray, vertretungsart);
                                    break;
                                case 'L':
                                    entfall(datum, lineArray, vertretungsart);
                                    break;
                                case 'A':
                                    neuerUnterricht(datum, lineArray, vertretungsart);
                                    break;
                                case 'B':
                                    break;
                                case '~':
                                    break;
                                case 'E':
                                    neuerUnterricht(datum, lineArray, vertretungsart);
                                    break;
                                default:
                                    // P, W
                                    errors += Arrays.toString(lineArray) + " Vertretungsart nicht definiert" +  "\n";;
                                    countFehler++;
                                    break;
                            }
                        }

                    }

                } else {
                    Notification.show("Falscher Dateityp").addClassName(LumoUtility.TextColor.ERROR);
                    return;
                }


            }
            veralteteEintraegeLoeschen();

            Notification.show(countVertretungsplanEintragungenErfasst + " Vertretungsplaneinträge wurden erfolgreich erfasst").addClassName(LumoUtility.TextColor.SUCCESS);
            if(countFehler > 0){
                showErrorDownloadNotification();
                Notification.show("In " + countFehler + " Zeilen sind Fehler aufgetreten").addClassName(LumoUtility.TextColor.ERROR);
            }



        } catch (Exception e) {
            showErrorDownloadNotification();
            e.printStackTrace();
            Notification.show("Fehler beim Import des Vertretungsplans").addClassName(LumoUtility.TextColor.ERROR);
        }
    }

    /**
     * Diese Methode erstellt einen Entfall in der Vertretungseintragtabelle und
     * überprüft, ob schon ein Eintrag vorhanden ist, sollte dies der Fall sein wird dieser
     * aktualisiert.
     * @param datum  Datum des Unterrichts dem ein Vertretungseintrag hinzugefügt werden soll
     * @param lineArray Zu verarbeitende Zeile von GPU014
     * @param vertretungsart Vertretungsart (C, L)
     */
    public void entfall(LocalDate datum, String[] lineArray, char vertretungsart) {

        try {
            Unterricht unterricht = urep.findByDatumAndKursAndAndUzid(datum, Integer.parseInt(lineArray[4]), Integer.parseInt(lineArray[2]));
            if(unterricht != null) {
                Vertretungseintrag vr = unterricht.getVertretungseintrag();
                if(vr != null){
                    vr.setRaumNummer(null);
                } else {
                    vr = new Vertretungseintrag();
                    vr.setUnterricht(unterricht);
                }
                vr.setVertretungsart(vertretungsart + "");
                vr.setBearbeitungszeit(this.time);
                vrep.save(vr);
                countVertretungsplanEintragungenErfasst++;
            } else {
                errors += Arrays.toString(lineArray) + " Unterricht nicht gefunden" +  "\n";
                countFehler++;
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
            errors += Arrays.toString(lineArray) + " " +  e.getMessage() +  "\n";
            countFehler++;
        }
    }

    /**
     * Diese Methode erstellt einen Eintrag in der Vertretungseintragtabelle
     * für eine Verlegung des Raums. Sollte schon ein Vertretungseintrag vorhanden sein
     * wird dieser aktualisiert.
     * @param datum Datum des Unterrichts dem ein Vertretungseintrag hinzugefügt werden soll
     * @param lineArray Zu verarbeitende Zeile von GPU014
     * @param vertretungsart Vertretungsart (T, F, R)
     */
    public void verlegung(LocalDate datum, String[] lineArray,  char vertretungsart) {
        try {
            Unterricht unterricht;
            Vertretungseintrag vr;
            unterricht = urep.findByDatumAndAndRaumNummerAndUzidVertretungseintrag(datum, Integer.parseInt(lineArray[12]), Integer.parseInt(lineArray[2]));
            if(unterricht != null) {
                vr = unterricht.getVertretungseintrag();
                if((unterricht.getKid().getId() == Integer.parseInt(lineArray[4])) && (vr != null)){
                    vr.setVertretungsart(vertretungsart + "");
                    vr.setRaumNummer(Integer.parseInt(lineArray[12]));
                    vr.setBearbeitungszeit(this.time);
                    vrep.save(vr);
                    countVertretungsplanEintragungenErfasst++;
                    return;
                }
                errors += Arrays.toString(lineArray) + " doppel Belegung des Raums" +  "\n";
                countFehler++;

            } else{
                unterricht = urep.findByDatumAndKursAndAndUzid(datum, Integer.parseInt(lineArray[4]), Integer.parseInt(lineArray[2]));
                if(unterricht != null) {
                    vr = new Vertretungseintrag();
                    vr.setUnterricht(unterricht);

                    vr.setVertretungsart(vertretungsart + "");
                    vr.setRaumNummer(Integer.parseInt(lineArray[12]));
                    vr.setBearbeitungszeit(this.time);
                    vrep.save(vr);
                    countVertretungsplanEintragungenErfasst++;
                } else {
                    errors += Arrays.toString(lineArray) + " Unterricht nicht gefunden" +  "\n";
                    countFehler++;
                }
            }

        } catch (Exception e) {
            System.err.println(e.getMessage());
            errors += Arrays.toString(lineArray) + " " +  e.getMessage() +  ":SR\n";
            countFehler++;

        }

    }

    /**
     * Diese Methode erstellt einen neuen Unterricht und verknüpft ihn mit
     * einem ebenfalls neu erstellten Vertretungseintrag. Sollte der Unterricht schon
     * vorhanden sein und ebenfalls der entsprechende Vertretungseintrag existieren wird
     * dieser nur aktualisiert
     * @param datum Datum des Unterrichts dem ein Vertretungseintrag hinzugefügt werden soll
     * @param lineArray Zu verarbeitende Zeile von GPU014
     * @param vertretungsart Vertretungsart (A, E)
     */
    public void neuerUnterricht(LocalDate datum, String[] lineArray, char vertretungsart) {
        try{
            Unterricht unterricht = urep.findByDatumAndKursAndAndUzid(datum, Integer.parseInt(lineArray[4]), Integer.parseInt(lineArray[2]));
            if(unterricht != null) {
                Vertretungseintrag vr = unterricht.getVertretungseintrag();
                if (vr != null) {
                    int raumNummer = returnRaumnummer(lineArray);
                    if(raumNummer == -1){
                        return;
                    }
                    unterricht.setRaumNummer(raumNummer);
                    vr.setBearbeitungszeit(this.time);
                    urep.save(unterricht);
                    vrep.save(vr);
                    countVertretungsplanEintragungenErfasst++;
                }
                return;
            } else {
                unterricht = new Unterricht();
            }
            String lehrerKuerzel;
            if(!lineArray[5].isBlank()){
                lehrerKuerzel = lineArray[5];
            } else {
                lehrerKuerzel = lineArray[6];
            }
            Lehrer lehrer = lrep.findByKuerzel(lehrerKuerzel);

            if(lehrer == null) {
                    countFehler++;
                    errors += Arrays.toString(lineArray) + " Lehrer nicht gefunden " + "\n";
                    return;
            }

            Kurs kurs = krep.findById(Integer.parseInt(lineArray[4]));
            if(kurs == null){
                countFehler++;
                errors += Arrays.toString(lineArray) + " kein passender Kurs vorhanden" +  "\n";
                return;
            }
            unterricht.setKid(kurs);
            unterricht.setDatum(datum);
            unterricht.setLid(lehrer);
            int raumNummer = returnRaumnummer(lineArray);
            if(raumNummer == -1){
                    return;
            }
            unterricht.setRaumNummer(raumNummer);
            unterricht.setUzid(uzrep.findById(Integer.parseInt(lineArray[2])));

            urep.save(unterricht);

            Vertretungseintrag vr = new Vertretungseintrag();
            vr.setUnterricht(unterricht);
            vr.setVertretungsart(vertretungsart + "");
            vr.setBearbeitungszeit(this.time);
            vrep.save(vr);
            countVertretungsplanEintragungenErfasst++;
        } catch (Exception e){
            System.err.println(e.getMessage());
            e.printStackTrace();
            errors += Arrays.toString(lineArray) + " " +  e.getMessage() +  "\n";
            countFehler++;
        }
    }


    /**
     * Eine Hilfsmethode, die dafür sorgt, dass es keine doppelten Kurszuweisungen gibt.
     * Einerseits, weil meine Anwendung keine doppelte Kurszuweisung unterstützt und weil
     * es einige Kurse doppelt gibt, die ansonsten nicht verarbeitet werden können.
     * Bsp: Exakt gleicher Kurs trotzdem doppelte Zuweisung (Q3-NaWi)
     * 36;"20241210";1;15;15;"BS";;"BIO1";;;;"118";;;"Q3~NaWi";;;1;"Q3~NaWi";C;202412051409; -
     * @param klassen lineArray[14] Klassen
     * @return Die erste Klasse, zweite Klasse ist nicht relevant und wird ignoriert
     */
    private String removeDoubleEntries(String klassen){
        String[] klassenArray = klassen.split("~");
        return klassenArray[0];
    }

    /**
     * Diese Methode löscht Einträge, die nicht mehr in der aktuellen Datei des Parsers
     * vorhanden sind, damit veraltete Daten nicht in der Datenbank bleiben.
     * Dazu wird jeder Eintrag nach seiner letzten Bearbeitungszeit überprüft
     * und gegebenenfalls gelöscht.
     */
    private void veralteteEintraegeLoeschen(){
        LinkedList<Vertretungseintrag> vrList = vrep.findAllBeforeBearbeitungsdate(this.time);
        for(Vertretungseintrag vr : vrList) {
            try {
                char vertretungseintrag = vr.getVertretungsart().toUpperCase().charAt(0);
                Unterricht unterricht;
                switch (vertretungseintrag){
                    case 'A':
                        unterricht = vr.getUnterricht();
                        vrep.delete(vr);
                        urep.delete(unterricht);
                        break;
                    case 'E':
                        unterricht = vr.getUnterricht();
                        vrep.delete(vr);
                        urep.delete(unterricht);
                        break;
                    default:
                        vrep.delete(vr);
                        break;
                }
            } catch (Exception e){
                System.err.println("TT" + e.getMessage());
            }

        }
    }

    /**
     * Diese Methode erstellt eine ErrorNotification mit einem Download Link
     * für eine Datei die alle Fehler beinhaltet die in der Datei aufgetreten sind.
     */
    private void showErrorDownloadNotification(){
        StreamResource file = new StreamResource("Fehler.txt", () -> new ByteArrayInputStream(this.errors.getBytes()));
        Anchor downloadLink = new Anchor(file,"Download Fehler");
        downloadLink.getElement().setAttribute("download", true);

        Notification notification = new Notification(downloadLink);
        notification.setDuration(8000);
        notification.open();
    }

    /**
     * Diese Methode überprüft, ob eine valide Raumnummer vorhanden ist.
     * @param lineArray Eine Zeile aus GPU014
     * @return
     */
    private int returnRaumnummer(String[] lineArray){
        int var = 11;
        int raumNummer = -1;
        if(lineArray[var].isBlank()){
            var++;
        }
        try{
            raumNummer = Integer.parseInt(lineArray[var]);
        } catch (NumberFormatException e) {
            errors += Arrays.toString(lineArray) + " keine valide Raumnummer" +  "\n";
            countFehler++;
        }
        return raumNummer;
    }
}
