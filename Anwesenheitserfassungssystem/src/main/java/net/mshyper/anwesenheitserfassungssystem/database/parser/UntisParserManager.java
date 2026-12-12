package net.mshyper.anwesenheitserfassungssystem.database.parser;

import net.mshyper.anwesenheitserfassungssystem.database.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Diese Klasse verwaltet die Untis-Parser und initialisiert die JPA Repositories.
 */
@Service
public class UntisParserManager {

    /**
     * Das Repository, um die Teilnehmertabelle der Datenbank abzufragen.
     */
    static TeilnehmerRepository trep;

    /**
     * Das Repository, um die Schülertabelle der Datenbank abzufragen.
     */
    static SchuelerRepository srep;

    /**
     * Das Repository, um die Lehrertabelle der Datenbank abzufragen.
     */
    static LehrerRepository lrep;

    /**
     * Das Repository, um die Kurstabelle der Datenbank abzufragen.
     */
    static KursRepository krep;

    /**
     * Das Repository, um die Unterrichtstabelle der Datenbank abzufragen.
     */
    static UnterrichtRepository urep;

    /**
     * Das Repository, um die Unterrichtszeittabelle der Datenbank abzufragen.
     */
    static UnterrichtszeitRepository uzrep;

    /**
     * Das Repository, um die Vertretungseintragtabelle der Datenbank abzufragen.
     */
    static VertretungseintragRepository vrep;

    static String[] ausnahmen;
    /**
     * Konstruktor für UntisParserManger.
     * Initialisierung der JPA Repositories wird von Spring übernommen.
     * @param lrep {@link LehrerRepository} zur Abfrage der Lehrerdaten
     * @param srep {@link SchuelerRepository} zur Abfrage der Schülerdaten
     * @param krep {@link KursRepository} zur Abfrage der Kursdaten
     * @param trep {@link TeilnehmerRepository} zur Abfrage der Teilnehmerdaten
     * @param urep {@link UnterrichtRepository} zur Abfrage der Unterrichtsdaten
     * @param uzrep {@link UnterrichtszeitRepository} zur Abfrage der Unterrichtszeitdaten
     * @param vrep {@link VertretungseintragRepository} zur Abfrage der Vertretungseintragdaten
     */
    @Autowired
    public UntisParserManager(LehrerRepository lrep, SchuelerRepository srep, KursRepository krep, TeilnehmerRepository trep, UnterrichtRepository urep, UnterrichtszeitRepository uzrep, VertretungseintragRepository vrep, @Value("${ausnahmen}") String[] ausnahmen) {
        UntisParserManager.trep = trep;
        UntisParserManager.lrep = lrep;
        UntisParserManager.srep = srep;
        UntisParserManager.krep = krep;
        UntisParserManager.urep = urep;
        UntisParserManager.uzrep = uzrep;
        UntisParserManager.vrep = vrep;
        UntisParserManager.ausnahmen = ausnahmen;


    }

    /**
     * Diese Methode fürt den der ParserID entsprechenden Parser aus.
     * @param file Zu verarbeitende Datei
     * @param parserID Id des entsprechenden Parsers
     * @param startDate Nur für Unterrichtsparser
     * @param endDate Nur für Unterrichtsparser oder Vertretungsparser
     * @param format Nur für Unterrichtsparser
     */
    public static void chooseParser(File file, int parserID, LocalDate startDate, LocalDate endDate, Boolean format) {
        switch (parserID) {
            case 0:
                try {
                    LehrerParser lehrerParser = new LehrerParser(lrep);
                    lehrerParser.lehrerParser(file);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 1:
                try {
                    SchuelerParser schuelerParser = new SchuelerParser(srep);
                    schuelerParser.schuelerParser(file);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 2:
                try {
                    KursParser kursParser = new KursParser(krep, lrep, ausnahmen);
                    kursParser.kursParser(file);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 3:
                try {
                    TeilnehmerParser teilnehmerParser = new TeilnehmerParser(trep, srep, krep);
                    teilnehmerParser.teilnehmerParser(file);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 4:
                try {
                    UnterrichtsParser unterrichtsparser = new UnterrichtsParser(lrep, krep, urep, uzrep, ausnahmen);
                    unterrichtsparser.unterrichtsGeneration(file, startDate, endDate, format);

                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 5:
                try {
                    FerienParser ferienParser = new FerienParser(urep);
                    ferienParser.ferienParser(file);

                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 6:

                VertretungsParser vertretungsParser = new VertretungsParser(urep, lrep, uzrep, krep, vrep, ausnahmen);
                vertretungsParser.vertretungsParser(file, endDate);

                break;
        }

    }

}

