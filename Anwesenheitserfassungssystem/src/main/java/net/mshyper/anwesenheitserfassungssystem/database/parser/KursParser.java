package net.mshyper.anwesenheitserfassungssystem.database.parser;

import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.transaction.Transactional;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Kurs;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Lehrer;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.KursRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.LehrerRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.UnterrichtRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
/**
 * Teil des Untis-Parsers,
 * Parser für die Kursdateien GPU002.
 */
public class KursParser {

    /**
     * Das Repository, um die Kurstabelle der Datenbank abzufragen.
     */
    public final KursRepository krep;

    /**
     * Das Repository, um die Lehrertabelle der Datenbank abzufragen.
     */
    public final LehrerRepository lrep;

    /**
     * Ausnahmen für den Import von Kursen, damit dopplungen und irrelevant Einträge vermieden werden können.
     */
    public List<String> ausnahmen;

    /**
     * Der Konstruktor für den Kurs-Parser.
     * @param krep {@link KursRepository} zur Abfrage der Kursdaten
     */
    public KursParser(KursRepository krep, LehrerRepository lrep, String[] ausnahmen) {
        this.ausnahmen = Arrays.asList(ausnahmen);
        this.krep = krep;
        this.lrep = lrep;
    }

    /**
     * Liest die Kursdatei Zeile für Zeile und erstellt daraus Einträge für die Kurstabelle.
     * @param file GPU002
     * @throws IOException
     */
    public void kursParser(File file) throws IOException {
        List<Kurs> kurse = new LinkedList<>();
        int countFehler = 0;
        try (BufferedReader br = Files.newBufferedReader(Path.of(file.getPath()), StandardCharsets.UTF_8)) {
            int idBefore = -1;
            for(String line : br.lines().toList()) {
                char someChar = ';';
                int count = StringUtils.countMatches(line, someChar);

                if(count == 46) {
                    line = line.replaceAll("\"", "");
                    String[] lineArray = line.split(";");
                    Kurs kurs = new Kurs();
                    if(!ausnahmen.contains(lineArray[4])) {
                        Lehrer lehrer = lrep.findByKuerzel(lineArray[5]);
                        if(lehrer != null) {
                            String kuerzel = lineArray[41];
                            if(kuerzel.isEmpty()) {
                                countFehler++;
                                continue;
                            }
                            try {
                                int id = Integer.parseInt(lineArray[0]);
                                if(idBefore == id) {
                                    continue;
                                }
                                kurs.setId(Integer.parseInt(lineArray[0]));
                                kurs.setKuerzel(lineArray[41]);
                                kurs.setLid(lehrer);
                                kurs.setKlasse(lineArray[4]);
                                kurse.add(kurs);
                                idBefore = id;
                            } catch (Exception e) {
                                countFehler++;
                            }


                        } else {
                            Notification.show("Lehrer mit Kürzel " + lineArray[5] + " nicht vorhanden").addClassName(LumoUtility.TextColor.ERROR);
                            countFehler++;
                        }
                    }


                } else {
                    Notification.show("Falscher Datentyp").addClassName(LumoUtility.TextColor.ERROR);
                    return;
                }
            }
        } catch (Exception e){
          Notification.show(e.getMessage());
        }

        try{
            int countKurseHinzugefuegt = 0;
            for(Kurs kurs : kurse) {
                try {
                    krep.save(kurs);
                    countKurseHinzugefuegt++;
                } catch (DataIntegrityViolationException ex) {
                    System.err.println("Search:" + ex.getMessage());
                    countFehler++;
                }
            }
            Notification.show(countKurseHinzugefuegt + " Kurse wurden erfolgreich importiert oder verändert").addClassName(LumoUtility.TextColor.SUCCESS);
            if(countFehler > 0){
                Notification.show( countFehler + " Kurseinträge waren fehlerhaft").addClassName(LumoUtility.TextColor.ERROR);
            }

        } catch (Exception e){
            Notification.show("Fehler beim Import der Kurse").addClassName(LumoUtility.TextColor.ERROR);
        }





    }

}
