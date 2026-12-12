package net.mshyper.anwesenheitserfassungssystem.database.parser;

import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.theme.lumo.LumoUtility;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Lehrer;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.LehrerRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.UnterrichtRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedList;

/**
 * Teil des Untis-Parsers,
 * Parser für die Kurswahldaten GPU004.
 */
public class LehrerParser {

    /**
     * Das Repository, um die Lehrertabelle der Datenbank abzufragen.
     */
    private LehrerRepository lrep;

    /**
     * Der Konstruktor für den Lehrer-Parser.
     * @param lrep {@link LehrerRepository} zur Abfrage der Lehrerdaten
     */
    public LehrerParser(LehrerRepository lrep) {
        this.lrep = lrep;
    }

    /**
     * Liest die Lehrerdatei Zeile für Zeile und erstellt daraus Einträge für die Lehrertabelle.
     * @param file GPU004
     * @throws IOException
     */
    public  void lehrerParser(File file) throws IOException {
        LinkedList<Lehrer> lehrers = new LinkedList<>();
        int countFehler = 0;
        try (BufferedReader br = Files.newBufferedReader(Path.of(file.getPath()), StandardCharsets.UTF_8)) {


            for(String line : br.lines().toList()) {

                char someChar = ';';
                int count = StringUtils.countMatches(line, someChar);


                if(count == 44) {
                    line = line.replaceAll("\"", "");
                    String[] lineArray = line.split(";");
                    Lehrer lehrer = new Lehrer();
                    try {
                        lehrer.setKuerzel(lineArray[0]);
                        lehrer.setVorname(lineArray[28]);
                        lehrer.setNachname(lineArray[1]);
                    } catch (Exception e) {
                        countFehler++;
                        continue;
                    }
                    lehrer.setAdmin(false);
                    lehrers.add(lehrer);

                } else {
                    Notification.show("Falscher Dateityp").addClassName(
                            LumoUtility.TextColor.ERROR
                    );
                    return;
                }
            }

        }
        try {
            int countLehrerHinzugefuegt = 0;
            int countLehrerSchonVorhanden = 0;
            for(Lehrer lehrer : lehrers) {
                try {
                    lrep.save(lehrer);
                    countLehrerHinzugefuegt++;
                } catch (DataIntegrityViolationException ex) {
                    countLehrerSchonVorhanden++;
                }
            }
            Notification.show(countLehrerHinzugefuegt + " neue Lehrer wurden erfolgreich importiert").addClassName(LumoUtility.TextColor.SUCCESS);
            if(countLehrerSchonVorhanden > 0) {
                Notification.show(countLehrerSchonVorhanden + " Lehrer waren schon vorhanden").addClassName(LumoUtility.TextColor.ERROR);
            }
            if(countFehler > 0) {
                Notification.show( countFehler+ " Lehrereinträge enthielten ein Fehler und konnten nicht importiert werden").addClassName(LumoUtility.TextColor.ERROR);
            }

        } catch (Exception e) {
            Notification.show("Fehler beim Import der Lehrer").addClassName(LumoUtility.TextColor.ERROR);
        }


    }
}
