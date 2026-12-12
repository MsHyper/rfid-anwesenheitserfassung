package net.mshyper.anwesenheitserfassungssystem.database.parser;


import net.mshyper.anwesenheitserfassungssystem.database.entities.Unterricht;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Vertretungseintrag;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.UnterrichtRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.VertretungseintragRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.LinkedList;

/**
 * Klasse die eine Cronjob Aufgabe implementiert,
 * um die nicht mehr benötigten Vertretungseinträge zu löschen.
 */
@Component
public class VertretungsplanScheduledTask {

    /**
     * Das Repository, um die Vertretungseintragtabelle der Datenbank abzufragen.
     */
    @Autowired
    public VertretungseintragRepository vrep;

    /**
     * Das Repository, um die Unterrichtstabelle der Datenbank abzufragen.
     */
    @Autowired
    public UnterrichtRepository urep;


    /**
     * Diese Methode wird jeden Tag um 6:00 Morgens ausgeführt
     * und löscht die Vertretungseinträge des vorherigen Tages.
     * Wenn der Vertretungseintrag ein Entfall ist, wird auch der Unterricht gelöscht.
     */
    @Scheduled(cron = "0 0 6 * * *")
    public void entfallEntfernen(){
        LinkedList<Vertretungseintrag> vrList = vrep.findAllByDatumIsBefore(LocalDate.now());
        for(Vertretungseintrag vr : vrList){
            char vertretungsart = vr.getVertretungsart().charAt(0);
            switch(vertretungsart){
                case 'T', 'F', 'R', 'A', 'E':
                    deleteVertretungseintrag(vr);
                    break;
                case 'S':
                    //keine Aktion erforderlich
                    break;
                case 'C', 'L':
                    deleteEntfall(vr);
                    break;
                case 'B':
                    // keine Aktion erforderlich
                    break;
                case '~':
                    // keine Aktion erforderlich
                    break;
                default:
                    // P, W
                    break;
            }
        }
    }

    /**
     * Methode, die sowohl den Vertretungseintrag als auch
     * den entsprechen Unterricht löscht. Wird im Falle eines Entfalls ausgeführt.
     * @param vr Der zu löschende Vertretungseintrag
     */
    public void deleteEntfall(Vertretungseintrag vr){
        try {
            Unterricht unterricht = vr.getUnterricht();
            vrep.delete(vr);
            urep.delete(unterricht);
        }catch(Exception e){
            e.printStackTrace();
        }

    }

    /**
     * Methode, die einen Vertretungseintrag löscht, wird bei allen Eintragungen,
     * die kein Entfall sind ausgeführt.
     * @param vr Der zu löschende Vertretungseintrag
     */
    private void deleteVertretungseintrag(Vertretungseintrag vr){
        try {
            vrep.delete(vr);
        } catch (Exception e){
            e.printStackTrace();
        }

    }

}
