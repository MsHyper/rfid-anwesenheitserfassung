package net.mshyper.anwesenheitserfassungssystem.database.parser;

import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.theme.lumo.LumoUtility;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Schueler;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.SchuelerRepository;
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
import java.util.List;
/**
 * Teil des Untis-Parsers,
 * Parser für die Schülerdatei GPU010.
 */
public class SchuelerParser {

    /**
     * Das Repository, um die Schülertabelle der Datenbank abzufragen.
     */
    private SchuelerRepository srep;

    /**
     * Der Konstruktor für den Schüler-Parser.
     * @param srep {@link SchuelerRepository} zur Abfrage der Schülerdaten
     */
    public SchuelerParser(SchuelerRepository srep) {
        this.srep = srep;
    }

    /**
     * Liest die Schülerdatei Zeile für Zeile und erstellt daraus Einträge für die Schülertabelle.
     * @param file GPU010
     * @throws IOException
     */
    public void schuelerParser(File file) throws IOException {
        List<Schueler> schuelers = new LinkedList<>();
        int countFehler = 0;
        try (BufferedReader br = Files.newBufferedReader(Path.of(file.getPath()), StandardCharsets.UTF_8)) {

            for(String line : br.lines().toList()) {
                char someChar = ';';
                int count = StringUtils.countMatches(line, someChar);

                if(count == 14) {
                    line = line.replaceAll("\"", "");
                    String[] lineArray = line.split(";");
                    Schueler schueler = new Schueler();
                    try {
                        schueler.setVorname(lineArray[7]);
                        schueler.setNachname(lineArray[1]);
                        schueler.setUntisname(lineArray[0]);
                    } catch (Exception e) {
                        countFehler++;
                    }

                    schuelers.add(schueler);
                } else  {
                    Notification.show("Falscher Dateityp").addClassName(
                            LumoUtility.TextColor.ERROR
                    );
                    return;
                }
            }
        }

        try {
            int countSchuelerHinzugefuegt = 0;
            int countSchuelerSchonVorhanden = 0;
            for(Schueler schueler : schuelers) {
                try {
                    srep.save(schueler);
                    countSchuelerHinzugefuegt++;
                } catch (DataIntegrityViolationException ex) {
                    countSchuelerSchonVorhanden++;
                }
            }
            Notification.show(countSchuelerHinzugefuegt + " neue Schüler wurden erfolgreich importiert").addClassName(LumoUtility.TextColor.SUCCESS);
            if(countSchuelerSchonVorhanden > 0) {
                Notification.show(countSchuelerSchonVorhanden + " Schüler waren schon vorhanden").addClassName(LumoUtility.TextColor.ERROR);
            }

            if(countFehler> 0) {
                Notification.show(countFehler + " Schülereinträge enthielten ein Fehler und konnten nicht importiert werden").addClassName(LumoUtility.TextColor.ERROR);
            }
        } catch (Exception e) {
            Notification.show("Fehler beim Import der Schüler").addClassName(LumoUtility.TextColor.ERROR);
        }


    }
}
