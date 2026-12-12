package net.mshyper.anwesenheitserfassungssystem.database.parser;

import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.transaction.Transactional;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Kurs;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Lehrer;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Unterricht;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Unterrichtszeit;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.KursRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.LehrerRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.UnterrichtRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.UnterrichtszeitRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.*;

/**
 * Teil des Untis-Parsers,
 * Parser für den Stundenplan GPU001.
 */
public class UnterrichtsParser {
    /**
     * Attribut, das die Wochentage der geraden Wochen speichert.
     */
    public static Map<Integer, List<LocalDate>> geradeWochen;
    /**
     * Attribut, das die Wochentage der ungeraden Wochen speichert.
     */
    public static Map<Integer, List<LocalDate>> ungeradeWochen;
    /**
     * Zählt die erfolgreich hinzugefügten Unterrichtseinträge.
     */
    public int countUnterrichtHinzugefuegt;
    /**
     * Zählt, wenn ein Unterricht schon zuvor eingetragen war.
     */
    public int countUnterrichtSchonVorhanden;
    /**
     * Zählt, wenn der unterrichtende Lehrer nicht vorhanden ist.
     */
    public int countNHL;
    /**
     * Zählt, wenn der Kurs des Unterrichts nicht vorhanden ist.
     */
    public int countNHK;
    /**
     * Zählt, wenn eine Unterrichtszeit fehlt.
     */
    private int countNHUZ;
    /**
     * Zählt, wenn Feld 6 oder 4 leer ist.
     */
    private  int countLeer;

    /**
     * Das Repository, um die Lehrertabelle der Datenbank abzufragen.
     */
    private final LehrerRepository lrep;

    /**
     * Das Repository, um die Kurstabelle der Datenbank abzufragen.
     */
    private final KursRepository krep;

    /**
     * Das Repository, um die Unterrichtstabelle der Datenbank abzufragen.
     */
    private final UnterrichtRepository urep;

    /**
     * Das Repository, um die Unterrichtszeittabelle der Datenbank abzufragen.
     */
    private final UnterrichtszeitRepository uzrep;

    /**
     * Ausnahmen für den Import des Unterrichts, damit dopplungen und irrelevant Einträge vermieden werden können.
     */
    public List<String> ausnahmen;

    /**
     * Der Konstruktor für den Unterrichts-Parser.
     * @param urep {@link UnterrichtRepository} zur Abfrage der Unterrichtsdaten
     */
    public UnterrichtsParser(LehrerRepository lrep, KursRepository krep, UnterrichtRepository urep, UnterrichtszeitRepository uzrep, String[] ausnahmen) {
        this.ausnahmen = Arrays.asList(ausnahmen);
        this.uzrep = uzrep;
        this.lrep = lrep;
        this.krep = krep;
        this.urep = urep;

        countUnterrichtHinzugefuegt = 0;
        countUnterrichtSchonVorhanden = 0;
        countNHL = 0;
        countNHK = 0;
        countNHUZ = 0;

    }

    /**
     * Initialisierung der Attribute geradeWoche und ungeradeWoche.
     * Allen Daten werden Wochentage zugewiesen, wenn sie zwischen startDate und endDate liegen,
     * und in die dementsprechende Woche einsortiert.
     * @param startDate
     * @param endDate
     */
    private void datenWochen(LocalDate startDate, LocalDate endDate) {
        endDate = endDate.plusDays(1);

        LocalDate currentDate = startDate;
        WeekFields weeks = WeekFields.of(Locale.getDefault());

        geradeWochen = new HashMap<>();

        ungeradeWochen = new HashMap<>();

        while(currentDate.isBefore(endDate)) {
            int wochenNummer = currentDate.get(weeks.weekOfWeekBasedYear());
            String dayOfWeek = currentDate.getDayOfWeek().toString();
            if(wochenNummer %2 == 0){
                Integer dayID = getDayID(dayOfWeek);
                if(dayID != null){
                    geradeWochen.computeIfAbsent(dayID, k -> new ArrayList<>()).add(currentDate);
                }

            } else {
                Integer dayID = getDayID(dayOfWeek);
                if(dayID != null){
                    ungeradeWochen.computeIfAbsent(dayID, k -> new ArrayList<>()).add(currentDate);
                }
            }
            currentDate = currentDate.plusDays(1);
        }

    }

    /**
     * Das Wochentagesformat des Datentyps LocalDate wird zu Zahlen umgewandelt, um es als ID zu verwenden
     * und es an die Untisdaten anzupassen.
     * @param Wochentag
     * @return 1, 2, 3, 4, 5 oder null entsprechen des Wochentages
     */
    private Integer getDayID(String Wochentag){

        switch (Wochentag){
            case "MONDAY":
                return 1;
            case "TUESDAY":
                return 2;
            case "WEDNESDAY":
                return 3;
            case "THURSDAY":
                return 4;
            case "FRIDAY":
                return 5;
            default:
                return null;
        }

    }


    /**
     * Liest die Stundenplandatei Zeile für Zeile und erstellt daraus Einträge für die Unterrichtstabelle.
     * Außerdem werden unnötiger Einträge entfernt.
     * @param file GPU001
     * @param startDate Ab wann der Unterricht eingetragen werden soll
     * @param endDate Bis wann der Unterricht eingetragen werden soll
     * @param format Angabe des Wochenformats (A und B oder nur eine Woche)
     * @throws IOException
     */
    public void unterrichtsGeneration(File file, LocalDate startDate, LocalDate endDate, boolean format) throws IOException {
        datenWochen(startDate, endDate);

        Map<Integer, List<String[]>> groupedData = new HashMap<>();

        try (BufferedReader br = Files.newBufferedReader(Path.of(file.getPath()), StandardCharsets.UTF_8)) {
            int unterrichtsnummerBefore = -1;
            String fachBefore = "";
            for (String line : br.lines().toList()) {
                char someChar = ';';
                int count = StringUtils.countMatches(line, someChar);

                if(count == 8) {
                    line = line.replaceAll("\"", "");
                    String[] lineArray = line.split(";");
                    if(!ausnahmen.contains(lineArray[1])) {
                        int unterrichtsnummer = Integer.parseInt(lineArray[0]);
                        String fach = lineArray[1];
                        if((unterrichtsnummerBefore == unterrichtsnummer) && (!fachBefore.equals(fach))) {
                            continue;
                        }
                        groupedData.computeIfAbsent(unterrichtsnummer, k -> new ArrayList<>()).add(lineArray);
                        fachBefore = fach;
                        unterrichtsnummerBefore = unterrichtsnummer;

                    }
                } else {
                    Notification.show("Falscher Dateityp").addClassName(
                            LumoUtility.TextColor.ERROR
                    );
                    return;
                }

            }

        } catch (Exception e) {
            Notification.show(e.getMessage());
        }

        try {
            if(format){
                groupedData.forEach((id, value) -> devideWeek(value));
            } else {
                groupedData.forEach((id, value) -> checkEntries(value));
            }
            Notification.show(countUnterrichtHinzugefuegt + " neue Unterrichtsstunden wurden erfolgreich importiert").addClassName(LumoUtility.TextColor.SUCCESS);
            if(countUnterrichtSchonVorhanden > 0){
                Notification.show(countUnterrichtSchonVorhanden + " Unterrichtsstunden waren schon vorhanden").addClassName(LumoUtility.TextColor.ERROR);
            }
            if(countNHL > 0){
                Notification.show(countNHK + " Fehler durch fehlende Kurse in der Datenbank").addClassName(LumoUtility.TextColor.ERROR);
            }
            if(countNHK > 0){
                Notification.show(countNHL + " Fehler durch fehlende Lehrer in der Datenbank").addClassName(LumoUtility.TextColor.ERROR);
            }
            if(countNHUZ > 0){
                Notification.show(countNHUZ + " Fehler durch fehlende Unterrichtszeit in der Datenbank").addClassName(LumoUtility.TextColor.ERROR);
            }
            if(countLeer > 0){
                Notification.show(countLeer + " Fehler durch einen fehlenden Raum oder eine Stunde im Eintrag").addClassName(LumoUtility.TextColor.ERROR);
            }

        } catch (Exception e) {
            Notification.show("Fehler beim Import des Stundenplans").addClassName(LumoUtility.TextColor.ERROR);
        }


    }

    /**
     * Unterricht wird überprüft und für die unterrichtFormatieren Methode vorbereitet.
     * @param data
     */
    public void checkEntries(List<String[]> data){
        Lehrer lehrer;
        lehrer = lrep.findByKuerzel(data.get(0)[2]);
        if(lehrer == null) {
            countNHL++;
            return;
        }
        Kurs kurs;
        kurs = krep.findById(Integer.parseInt(data.get(0)[0]));
        if(kurs == null) {
            countNHK++;
            return;
        }

        for (int i = 0; i < data.size(); i++) {
            int tag = Integer.parseInt(data.get(i)[5]);
            unterrichtFormatieren(lehrer, kurs, data.get(i), tag, false);
            unterrichtFormatieren(lehrer, kurs, data.get(i), tag, true);
        }
    }

    /**
     * Unterricht wird in A und B Woche unterteilt.
     * @param data
     */
    @Transactional
    public void devideWeek(List<String[]> data) {
        String[] before = data.get(0);
        boolean weekswap = false;

        Lehrer lehrer;
        lehrer = lrep.findByKuerzel(data.get(0)[2]);
        if(lehrer == null) {
            countNHL++;
            return;
        }
        Kurs kurs;
        kurs = krep.findById(Integer.parseInt(data.get(0)[0]));
        if(kurs == null) {
            countNHK++;
            return;
        }
        for (int i = 0; i < data.size(); i++) {
            int tagDavor = Integer.parseInt(before[5]);
            int tag = Integer.parseInt(data.get(i)[5]);
            if(i > 0){
                if(!weekswap){
                    if(tagDavor >= tag){
                        if((tagDavor == tag) && (Integer.parseInt(before[6]) < Integer.parseInt(data.get(i)[6]))){
                            unterrichtFormatieren(lehrer, kurs, data.get(i), tag, false);

                        } else{
                            weekswap = true;
                            unterrichtFormatieren(lehrer, kurs, data.get(i), tag, true);

                        }

                    } else {
                        unterrichtFormatieren(lehrer, kurs, data.get(i), tag, false);
                    }
                    before = data.get(i);
                } else {
                    unterrichtFormatieren(lehrer, kurs, data.get(i), tag, true);
                }

            } else {
                unterrichtFormatieren(lehrer, kurs, data.get(i), tag, false);
                before = data.get(i);
            }
        }
    }

    /**
     * Unterricht wird nach Tag und Woche in die Datenbank eingetragen.
     * @param lehrer
     * @param kurs
     * @param unterrichtArray
     * @param tag
     * @param Woche
     */
    @Transactional
    public void unterrichtFormatieren(Lehrer lehrer, Kurs kurs, String[] unterrichtArray, int tag, boolean Woche) {
        ArrayList<LocalDate> datenTage;
        if(!Woche) {
            datenTage = (ArrayList<LocalDate>) ungeradeWochen.get(tag);
        } else {
            datenTage = (ArrayList<LocalDate>) geradeWochen.get(tag);
        }
        if(datenTage == null) {
            return;
        }


        for(LocalDate datum : datenTage){
            Unterrichtszeit uz;
            try {
                uz = uzrep.findById(Integer.parseInt(unterrichtArray[6]));
                if(uz == null) {
                    countNHUZ++;
                } else {
                    Unterricht unterricht = new Unterricht();
                    unterricht.setDatum(datum);
                    unterricht.setLid(lehrer);
                    unterricht.setKid(kurs);
                    unterricht.setUzid(uz);
                    try {
                        unterricht.setRaumNummer(Integer.parseInt(unterrichtArray[4]));
                        try{
                            urep.save(unterricht);
                            countUnterrichtHinzugefuegt++;
                        } catch (DataIntegrityViolationException e){
                            countUnterrichtSchonVorhanden++;
                            System.out.println(lehrer.getKuerzel() +  " " + unterricht.getKid().getKuerzel() +  ":SR");
                            System.err.println(e.getMessage() + ":SR");
                        }
                    } catch (NumberFormatException e) {
                        countLeer++;
                    }
                }
            } catch (NumberFormatException e) {
                countLeer++;
            }

        }

    }
}
