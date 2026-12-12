package net.mshyper.anwesenheitserfassungssystem.database.parser;

import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.transaction.Transactional;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.UnterrichtRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Teil des Untis-Parsers,
 * Parser für die Feriendatei GPU018
 */
public class FerienParser {

    /**
     * Das Repository, um die Unterrichtstabelle der Datenbank abzufragen.
     */
    private final UnterrichtRepository urep;

    /**
     * Der Konstruktor für den Ferien-Parser.
     * @param urep {@link UnterrichtRepository} zur Abfrage der Unterrichtsdaten
     */
    public FerienParser(UnterrichtRepository urep) {
        this.urep = urep;
    }

    /**
     * Liest die Feriendatei Zeile für Zeile und löscht dementsprechend die überflüssigen Einträge in der Unterrichttabelle.
     * @param file GPU018
     * @throws IOException
     */
    public void ferienParser(File file) throws IOException {

        try (BufferedReader br = Files.newBufferedReader(Path.of(file.getPath()), StandardCharsets.UTF_8)) {
            int countFerien = 0;
            for (String line : br.lines().toList()) {
                char someChar = ',';
                int count = StringUtils.countMatches(line, someChar);
                if (count == 4) {
                    line = line.replaceAll("\"", "");
                    String[] lineArray = line.split(",");
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
                    try {
                        LocalDate startDate = LocalDate.parse(lineArray[2], formatter);
                        LocalDate endDate = LocalDate.parse(lineArray[3], formatter);

                        try {
                            urep.deleteByDatumBetween(startDate, endDate);
                            countFerien++;
                        } catch (Exception e) {
                            Notification.show("Fehler in " + line).addClassName(LumoUtility.TextColor.ERROR);
                        }

                    } catch (Exception e) {
                        Notification.show("Fehler in " + line).addClassName(LumoUtility.TextColor.ERROR);
                    }
                } else {
                    Notification.show("Falscher Dateityp").addClassName(
                            LumoUtility.TextColor.ERROR
                    );
                    return;
                }
            }
            Notification.show(countFerien + " Feitertage/Ferien wurden erfolgreich erfasst").addClassName(LumoUtility.TextColor.SUCCESS);
        }

    }

}
