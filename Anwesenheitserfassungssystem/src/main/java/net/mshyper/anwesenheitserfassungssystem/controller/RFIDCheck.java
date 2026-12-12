package net.mshyper.anwesenheitserfassungssystem.controller;

import net.mshyper.anwesenheitserfassungssystem.database.entities.*;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.*;
import net.mshyper.anwesenheitserfassungssystem.vaadin.security.SecurityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * RestController der für die Post Anfragen zuständig ist bei denen RFID Karten überprüft werden.
 */
@RestController
public class RFIDCheck {

    /**
     * Der von Spring gemanagte Security-Service.
     */
    @Autowired
    private SecurityService securityService;

    /**
     * Das Repository, um die Unterrichtstabelle der Datenbank abzufragen.
     */
    @Autowired
    private UnterrichtRepository urep;

    /**
     * Das Repository, um die Lehrertabelle der Datenbank abzufragen.
     */
    @Autowired
    private LehrerRepository lrep;

    /**
     * Das Repository, um die Schülertabelle der Datenbank abzufragen.
     */
    @Autowired
    private SchuelerRepository srep;

    /**
     * Das Repository, um die Anwesenheitstabelle der Datenbank abzufragen.
     */
    @Autowired
    private AnwesenheitRepository arep;


    /**
     * Passwort für die Anwesenheitserfassung.
     */
    @Value("${cpass}")
    private String cpass;

    /**
     * Dieser Post-Endpunkt startet den Unterricht,
     * wenn die RFID Karte, die eines Lehrers ist und der Unterricht existiert
     * zudem wird der Raum des Unterrichts erneut gesetzt.
     * @param lehrerData Die Daten des Request-Bodys auf die PersonenData Klasse gemappt
     * @return Wenn die Daten korrekt angegeben wurden, wird das Lehrerkürzel zurückgegeben
     * ansonsten -1, -2, -3 oder -4, Codes die vom Client verarbeitet werden
     */
    @PostMapping("/api/setUnterrichtenderLehrer")
    String setUnterrichtenderLehrer(@RequestBody PersonData lehrerData) {

        if((securityService.checkPassword(lehrerData.getCpass(), cpass))) {


            Lehrer lehrer = lrep.findByRfid(lehrerData.getRfid());


            if (lehrer != null) {
                String[] StringUids = lehrerData.getUid().split("-");

                for (String uid : StringUids) {
                    Unterricht unterricht = urep.findById(Integer.parseInt(uid));
                    if (unterricht != null) {
                        unterricht.setLid(lehrer);
                        int raumNummer;
                        try {
                            raumNummer = Integer.parseInt(lehrerData.getRaum());
                            Unterricht uV = urep.findByDatumAndAndRaumNummerAndUzid(LocalDate.now(), raumNummer, unterricht.getUzid().getId());
                            if(uV != null) {
                                uV.setRaumNummer(unterricht.getRaumNummer());
                                unterricht.setRaumNummer(-1);
                                urep.saveAndFlush(unterricht);
                                unterricht.setRaumNummer(raumNummer);

                                List<Unterricht> uList = new ArrayList<>();
                                uList.add(uV);
                                uList.add(unterricht);
                                urep.saveAll(uList);
                            } else {
                                unterricht.setRaumNummer(raumNummer);
                                urep.save(unterricht);
                            }
                        } catch (Exception e){
                            e.printStackTrace();
                            return "-4";
                        }

                    } else {
                        return "-2";
                    }
                }
                return lehrer.getKuerzel();
            } else {
                return "-1";
            }
        } else {
            return "-3";
        }
    }


    /**
     * Überprüft die Schüler Daten durch seine RFID Karte und trägt den Schüler dementsprechend
     * als anwesend ein.
     * Wenn es sich, um ein RFID Karte eines Lehrers handelt wird der Unterricht beendet.
     * @param schuelerData Die Daten des Request-Bodys, auf die PersonenData Klasse gemappt
     * @return Name des Schülers, falls die RFID Karte zu einem Schüler passt, "1" wenn der
     * Unterricht beendet werden soll, "schon registriert" wenn die Anwesenheit schon erfasst wurde,
     * "RFID existiert nicht" für falsche Daten und "Zugriff verweigert" wenn das Passwort falsch ist
      */
    @PostMapping("/api/setAnwesenheit")
    String setAnwesenheit(@RequestBody PersonData schuelerData) {
        if (securityService.checkPassword(schuelerData.getCpass(), cpass)) {
            Schueler schueler = srep.findByRfid(schuelerData.getRfid());

            String[] StringUids = schuelerData.getUid().split("-");
            LinkedList<Unterricht> unterricht = new LinkedList<>();
            for (String uid : StringUids) {
                Unterricht u = urep.findById(Integer.parseInt(uid));
                if (u != null) {
                    unterricht.add(u);
                }
            }

            if (!unterricht.isEmpty()) {
                if (schueler == null) {
                    Lehrer lehrer = lrep.findByRfid(schuelerData.getRfid());
                    if (lehrer != null) {
                        return "1";
                    } else {
                        return "RFID existiert nicht";
                    }
                }

                if (arep.findBySidAndUid(schueler, unterricht.get(0)) != null) {
                    return "schon registriert";
                }

                int verspaetung = schuelerData.getVerspaetung();
                if(verspaetung < 0){
                    verspaetung = 0;
                }

                if (unterricht.size() == 1) {
                    Anwesenheit anwesenheit = new Anwesenheit();
                    anwesenheit.setUid(unterricht.get(0));
                    anwesenheit.setSid(schueler);

                    anwesenheit.setVerspaetung(verspaetung);
                    arep.save(anwesenheit);

                } else {
                    int maxVerspaetung = (unterricht.get(1).getUzid().getBeginn().toSecondOfDay() - unterricht.get(0).getUzid().getBeginn().toSecondOfDay()) / 60;
                    if (verspaetung >= maxVerspaetung) {

                        Anwesenheit anwesenheit = new Anwesenheit();
                        anwesenheit.setUid(unterricht.get(1));
                        anwesenheit.setSid(schueler);

                        anwesenheit.setVerspaetung(verspaetung - maxVerspaetung);
                        arep.save(anwesenheit);

                    } else {

                        Anwesenheit anwesenheit = new Anwesenheit();
                        anwesenheit.setUid(unterricht.get(0));
                        anwesenheit.setSid(schueler);
                        anwesenheit.setVerspaetung(verspaetung);
                        arep.save(anwesenheit);

                        Anwesenheit anwesenheit2 = new Anwesenheit();
                        anwesenheit2.setUid(unterricht.get(1));
                        anwesenheit2.setSid(schueler);
                        anwesenheit2.setVerspaetung(0);
                        arep.save(anwesenheit2);
                    }
                }
                return schueler.getVorname() + " " + schueler.getNachname();

            } else {
                return "1";
            }

        } else {
            return "Zugriff verweigert";
        }
    }
}
