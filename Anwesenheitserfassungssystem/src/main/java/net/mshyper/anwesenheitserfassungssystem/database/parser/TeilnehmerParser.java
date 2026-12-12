package net.mshyper.anwesenheitserfassungssystem.database.parser;

import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.transaction.Transactional;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Kurs;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Schueler;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Teilnehmer;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.KursRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.SchuelerRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.TeilnehmerRepository;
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
 * Parser für die Kurswahldaten GPU015.
 */
public class TeilnehmerParser {

    /**
     * Das Repository, um die Teilnehmertabelle der Datenbank abzufragen.
     */
    private TeilnehmerRepository trep;

    /**
     * Das Repository, um die Schülertabelle der Datenbank abzufragen.
     */
    private SchuelerRepository srep;

    /**
     * Das Repository, um die Kurstabelle der Datenbank abzufragen.
     */
    private KursRepository krep;

    /**
     * Der Konstruktor für den Teilnehmer-Parser.
     * @param trep {@link TeilnehmerRepository} zur Abfrage der Teilnehmerdaten
     */
    public TeilnehmerParser(TeilnehmerRepository trep, SchuelerRepository srep, KursRepository krep) {
        this.trep = trep;
        this.srep = srep;
        this.krep = krep;
    }

    /**
     * Liest die Kurswahldatei Zeile für Zeile und erstellt daraus Einträge für die Teilnehmer Tabelle.
     * @param file GPU015
     * @throws IOException
     */
    public void teilnehmerParser(File file) throws IOException {
        int countFehler = 0;
        LinkedList<Teilnehmer> teilnehmer = new LinkedList<>();
        try (BufferedReader br = Files.newBufferedReader(Path.of(file.getPath()), StandardCharsets.UTF_8)) {
            for(String line : br.lines().toList()) {

                char someChar = ';';
                int count = StringUtils.countMatches(line, someChar);

                if(count == 13) {
                    line = line.replaceAll("\"", "");
                    String[] lineArray = line.split(";");
                    Teilnehmer teilnehmer1 = new Teilnehmer();
                    Kurs kurs;
                    kurs = krep.findById(Integer.parseInt(lineArray[1]));
                    Schueler schueler;
                    schueler = srep.findByUntisname(lineArray[0]);
                    if((kurs != null) && (schueler != null)) {
                        teilnehmer1.setKid(kurs);
                        teilnehmer1.setSid(schueler);
                        teilnehmer.add(teilnehmer1);
                    } else {
                        countFehler++;
                    }
                } else {
                    Notification.show("Falscher Dateityp").addClassName(
                            LumoUtility.TextColor.ERROR
                    );
                    return;
                }
            }
        }
        try{
            int countTeilnehmerHinzugefuegt = 0;
            for(Teilnehmer teilnehmer1 : teilnehmer) {
                try {
                    trep.save(teilnehmer1);
                    countTeilnehmerHinzugefuegt++;
                } catch (DataIntegrityViolationException ex) {
                    countFehler++;
                }
            }
            Notification.show(countTeilnehmerHinzugefuegt + " neue Teilnehmer wurden erfolgreich importiert oder waren schon vorhanden").addClassName(LumoUtility.TextColor.SUCCESS);
            if(countFehler > 0) {
                Notification.show(countFehler + " Teilnehmereinträge hatten keinen passenden Kurs oder Schüler").addClassName(LumoUtility.TextColor.ERROR);
            }

        } catch (Exception e){
            Notification.show("Fehler beim Import der Teilnehmer").addClassName(LumoUtility.TextColor.ERROR);
        }

    }


}
