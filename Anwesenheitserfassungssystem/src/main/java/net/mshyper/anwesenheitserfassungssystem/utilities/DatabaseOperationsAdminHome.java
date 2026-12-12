package net.mshyper.anwesenheitserfassungssystem.utilities;

import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.transaction.Transactional;
import net.mshyper.anwesenheitserfassungssystem.database.entities.*;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.*;
import net.mshyper.anwesenheitserfassungssystem.vaadin.security.SecurityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

/**
 * Die Klasse, die alle Datenbankoperationen beinhaltet,
 * die für die Homepage der Administrationsoberfläche benötigt werden,
 * und die entsprechenden Fehler- sowie Erfolgs-Benachrichtigungen implementiert.
 */
@Component
public class DatabaseOperationsAdminHome {

    /**
     * Das Repository, um die Anwesenheitstabelle der Datenbank abzufragen.
     */
    @Autowired
    private AnwesenheitRepository arep;

    /**
     * Das Repository, um die Kurstabelle der Datenbank abzufragen.
     */
    @Autowired
    private KursRepository krep;

    /**
     * Das Repository, um die Lehrertabelle der Datenbank abzufragen.
     */
    @Autowired
    private LehrerRepository lrep;

    /**
     * Das Repository, um die Rfid-Tabelle der Datenbank abzufragen.
     */
    @Autowired
    private RfidRepository rrep;

    /**
     * Das Repository, um die Schülertabelle der Datenbank abzufragen.
     */
    @Autowired
    private SchuelerRepository srep;

    /**
     * Das Repository, um die Teilnehmertabelle der Datenbank abzufragen.
     */
    @Autowired
    private TeilnehmerRepository trep;

    /**
     * Das Repository, um die Unterrichtstabelle der Datenbank abzufragen.
     */
    @Autowired
    private UnterrichtRepository urep;

    /**
     * Das Repository, um die Unterrichtszeittabelle der Datenbank abzufragen.
     */
    @Autowired
    private UnterrichtszeitRepository uzrep;

    /**
     * Das Repository, um die Vertretungseintragtabelle der Datenbank abzufragen.
     */
    @Autowired
    private VertretungseintragRepository vrep;

    /**
     * Der von Spring gemanagte Security-Service.
     */
    @Autowired
    private SecurityService securityService;



    public DatabaseOperationsAdminHome() {

    }

    /**
     * Eine Methode, die alle Passwörter der Lehrer zurücksetzt, mit Ausnahme der Administratoren.
     */
    @Transactional
    public void deleteAllPasswords(){
        try{
            List<Lehrer> lehrer = lrep.findByPasswordHashIsNotEmptyAndAdminIsFalse();
            for(Lehrer lehrer1 : lehrer){
                lehrer1.setPasswordHash(null);
            }
            lrep.saveAll(lehrer);
            Notification.show("Alle Passwörter wurden erfolgreich gelöscht").setClassName(LumoUtility.TextColor.SUCCESS);
        } catch (Exception e){
            Notification.show("Ein Fehler ist aufgetreten").setClassName(LumoUtility.TextColor.ERROR);
        }


    }

    /**
     * Eine Methode, die Passwörter für alle Lehrer generiert, für die noch kein Passwort gesetzt wurde
     * und eine Datei mit allen Passwörtern zurückgibt.
     * @return {@link StreamResource} mit allen Passwörtern im TXT-Format
     */
    @Transactional
    public StreamResource createPasswords(){
        List<Lehrer> lehrer;

        try {
            lehrer = lrep.findByPasswordHashIsEmpty();
            if(lehrer.isEmpty()){
                Notification.show("Jeder Lehrer hat ein Passwort");
                return null;
            }
            String passwordString = "";
            try{

                for(Lehrer lehrer1 : lehrer){
                    String password = securityService.generatePassword();
                    String passwordHash = securityService.hashPassword(password);

                    try{
                        lehrer1.setPasswordHash(passwordHash);
                        lrep.save(lehrer1);
                        passwordString += lehrer1.getKuerzel() + ";" + lehrer1.getVorname() + " " + lehrer1.getNachname() + ";" + password;
                        passwordString += "\n";

                    } catch (Exception e){

                        Notification.show("Password für " + lehrer1.getKuerzel() + " konnte nicht gespeichert werden");
                    }
                }
                byte[] passwordStringfinal = passwordString.getBytes(StandardCharsets.UTF_8);

                StreamResource passwordData = new StreamResource("Passwörter.txt",
                        () -> new ByteArrayInputStream(passwordStringfinal));
                return passwordData;
            }catch (Exception e){
                Notification.show("Fehler beim Schreiben der Datei");
            }
        } catch (Exception e){
            Notification.show("Fehler bei der Datenbank abfrage");
        }
        return null;
    }

    /**
     * Eine Methode, die alle noch nicht zugewiesenen RFIDs den Schülern ohne RFID zuweist.
     */
    public void autoRfidSchueler(){
        try {
            List<Rfid> rfidList = rrep.findAllUnused();
            List<Schueler> schuelerList =  srep.findByRfidIsEmpty();
            int rfidListeAnzahl = rfidList.size();
            int lehrerListeAnzahl = schuelerList.size();
            int count;
            boolean genugRfids;
            if(rfidListeAnzahl <= lehrerListeAnzahl){
                count = rfidListeAnzahl;
                genugRfids = false;
            } else {
                count = lehrerListeAnzahl;
                genugRfids = true;
            }
            for(int i = 0; i < count; i++){
                Schueler schueler = schuelerList.get(i);
                Rfid rfid = rfidList.get(i);
                schueler.setRfid(rfid);
                srep.save(schueler);

            }
            if(genugRfids){
                Notification.show("Jedem Schüler wurde erfolgreich ein RFID-Tag zugewiesen").setClassName(LumoUtility.TextColor.SUCCESS);
            } else {
                Notification.show("Nicht jedem Schüler konnte ein RFID-Tag zugewiesen werden, zu weniger RFID-Tags").setClassName(LumoUtility.TextColor.WARNING);
            }

        } catch (Exception e){
            Notification.show("Es ist ein Fehler bei der automatischen Zuweisung aufgetreten").setClassName(LumoUtility.TextColor.ERROR);
            System.err.println(e.getMessage());
        }

    }

    /**
     * Eine Methode, die alle noch nicht zugewiesenen RFIDs den Lehrern ohne RFID zuweist.
     */
    public void autoRfidLehrer(){
        try {
            List<Rfid> rfidList = rrep.findAllUnused();
            List<Lehrer> lehrerList =  lrep.findByRfidIsEmpty();
            int rfidListeAnzahl = rfidList.size();
            int lehrerListeAnzahl = lehrerList.size();
            int count;
            boolean genugRfids;
            if(rfidListeAnzahl <= lehrerListeAnzahl){
                count = rfidListeAnzahl;
                genugRfids = false;
            } else {
                count = lehrerListeAnzahl;
                genugRfids = true;
            }
            for(int i = 0; i < count; i++){
                Lehrer lehrer = lehrerList.get(i);
                Rfid rfid = rfidList.get(i);
                lehrer.setRfid(rfid);
                lrep.save(lehrer);

            }
            if(genugRfids){
                Notification.show("Jedem Schüler wurde erfolgreich ein RFID-Tag zugewiesen").setClassName(LumoUtility.TextColor.SUCCESS);
            } else {
                Notification.show("Nicht jedem Schüler konnte ein RFID-Tag zugewiesen werden, zu weniger RFID-Tags").setClassName(LumoUtility.TextColor.WARNING);
            }
        } catch (Exception e){
            Notification.show("Es ist ein Fehler bei der automatischen Zuweisung aufgetreten").setClassName(LumoUtility.TextColor.ERROR);
            System.err.println(e.getMessage());
        }

    }

    /**
     * Eine Methode, die alle Unterrichtseinträge für einen angegebenen Kurs löscht, mit entsprechenden Erfolgs- sowie Fehler-Benachrichtigungen.
     * @param kurs Kurs für den die Unterrichtseinträge gelöscht werden sollen.
     */
    public void deleteUnterrichtByKurs(Kurs kurs){
        try{
            urep.deleteAllByKid(kurs.getId());
            Notification.show("Unterrichtseinträge erfolgreich gelöscht").setClassName(LumoUtility.TextColor.SUCCESS);
        } catch (Exception e){
            Notification.show("Fehler beim löschen der Unterrichtseinträge" + e.getMessage()).setClassName(LumoUtility.TextColor.ERROR);
        }
    }

    /**
     * Eine Methode, die alle Unterrichtseinträge ohne Anwesenheit löscht, mit entsprechenden Erfolgs- sowie Fehler-Benachrichtigungen.
     */
    public void deleteUnterrichtWithoutAnwesenheit(){
        LocalDate date = LocalDate.now();
        try{
            urep.deleteAllWhereAnwesenheitIsNull(date);
            Notification.show("Unterrichtseinträge erfolgreich gelöscht").setClassName(LumoUtility.TextColor.SUCCESS);
        } catch (Exception e){
            Notification.show("Fehler beim Löschen der Unterrichtseinträge").setClassName(LumoUtility.TextColor.ERROR);
        }
    }

    /**
     * Eine Methode, die alle zukünftigen Unterrichtseinträge löscht mit entsprechenden Erfolgs- sowie Fehler-Benachrichtigungen.
     */
    public void deleteUnterrichtInFuture(){
        LocalDate date = LocalDate.now();
        try{
            urep.deleteAllWhereDatumGreaterThan(date);
            Notification.show("Unterrichtseinträge erfolgreich gelöscht").setClassName(LumoUtility.TextColor.SUCCESS);
        } catch (Exception e){
            Notification.show("Fehler beim Löschen der Unterrichtseinträge").setClassName(LumoUtility.TextColor.ERROR);
        }
    }

    /**
     * Eine Methode, die alle Anwesenheitseinträge löscht, mit entsprechenden Erfolgs- sowie Fehler-Benachrichtigungen.
     */
    public void deleteAnwesenheit(){
        try{
            arep.deleteAll();
            Notification.show("Anwesenheit erfolgreich gelöscht").setClassName(LumoUtility.TextColor.SUCCESS);
            arep.flush();
        }catch (Exception e){
            Notification.show("Fehler beim löschen der Anwesenheitstabelle").setClassName(LumoUtility.TextColor.ERROR);
        }
    }

    /**
     * Eine Methode, die alle Anwesenheitseinträge für einen bestimmten Unterricht löscht, mit entsprechenden Erfolgs- sowie Fehler-Benachrichtigungen.
     * @param unterricht Unterricht für den die Anwesenheitseinträge gelöscht werden sollen.
     */
    public void deleteAnwesenheitfuerUnterricht(Unterricht unterricht){
        try{
            arep.deleteAllByUid(unterricht);
            Notification.show("Anwesenheitseinträge erfolgreich gelöscht").setClassName(LumoUtility.TextColor.SUCCESS);
        } catch (Exception e){
            Notification.show("Fehler beim Löschen der Anwesenheitseinträge").setClassName(LumoUtility.TextColor.ERROR);
        }
    }

    /**
     * Eine Methode, die alle Anwesenheitseinträge für einen bestimmten Kurs löscht, mit entsprechenden Erfolgs- sowie Fehler-Benachrichtigungen.
     * @param kurs Kurs für den die Anwesenheitseinträge gelöscht werden sollen.
     */
    public void deleteAnwesenheitFuerKurs(Kurs kurs){
        try{
            arep.deleteAllByKurs(kurs);
            Notification.show("Anwesenheitseinträge erfolgreich gelöscht").setClassName(LumoUtility.TextColor.SUCCESS);
        } catch (Exception e){
            Notification.show("Fehler beim Löschen der Anwesenheitseinträge").setClassName(LumoUtility.TextColor.ERROR);
        }
    }

    /**
     * Eine Methode, die alle Teilnehmereinträge für einen bestimmten Kurs löscht, mit entsprechenden Erfolgs- sowie Fehler-Benachrichtigungen.
     * @param kurs Kurs für den die Teilnehmereinträge gelöscht werden sollen.
     */
    public void deleteTeilnehmerFuerKurs(Kurs kurs){
        try{
            trep.deleteAllByKid(kurs);
            Notification.show("Teilnehmereinträge erfolgreich gelöscht").setClassName(LumoUtility.TextColor.SUCCESS);
        } catch (Exception e){
            Notification.show("Fehler beim Löschen der Teilnehmereinträge").setClassName(LumoUtility.TextColor.ERROR);
        }
    }

    /**
     * Eine Methode, die alle nicht verwendeten Lehrereinträge löscht, mit entsprechenden Erfolgs- sowie Fehler-Benachrichtigungen.
     */
    public void deleteAllLehrerUnused(){
        try{
            lrep.deleteAllUnused();
            Notification.show("Lehrereinträge erfolgreich gelöscht").setClassName(LumoUtility.TextColor.SUCCESS);
        } catch (Exception e){
            e.printStackTrace();
            Notification.show("Fehler beim Löschen der Lehrereinträge").setClassName(LumoUtility.TextColor.ERROR);
        }
    }

    /**
     * Eine Methode, die alle nicht verwendeten Schülereinträge löscht, mit entsprechenden Erfolgs- sowie Fehler-Benachrichtigungen.
     */
    public void deleteAllSchuelerUnused(){
        try{
            srep.deleteAllUnused();
            Notification.show("Schülereinträge erfolgreich gelöscht").setClassName(LumoUtility.TextColor.SUCCESS);
        } catch (Exception e){
            Notification.show("Fehler beim Löschen der Schülereinträge").setClassName(LumoUtility.TextColor.ERROR);
        }
    }

    /**
     * Eine Methode, die alle RFID-Einträge löscht, mit entsprechenden Erfolgs- sowie Fehler-Benachrichtigungen.
     */
    public void deleteRFID(){
        try{
            rrep.deleteAll();
            rrep.flush();
            rrep.resetAutoIncrement();
            Notification.show("RFIDs erfolgreich gelöscht").setClassName(LumoUtility.TextColor.SUCCESS);
        } catch (Exception e){
            Notification.show("Kann nur gelöscht werden, wenn keine Abhängigkeiten mehr vorliegen").setClassName(LumoUtility.TextColor.ERROR);
        }
    }

    /**
     * Eine Methode, die alle Unterrichtszeiten löscht, mit entsprechenden Erfolgs- sowie Fehler-Benachrichtigungen.
     */
    public void deleteUnterrichtszeit(){
        try{
            uzrep.deleteAll();
            Notification.show("Unterrichtszeiten erfolgreich gelöscht").setClassName(LumoUtility.TextColor.SUCCESS);
            uzrep.flush();
        } catch (Exception e){
            Notification.show("Kann nur gelöscht werden, wenn keine Abhängigkeiten mehr vorliegen").setClassName(LumoUtility.TextColor.ERROR);
        }
    }

    /**
     * Eine Methode, die alle Vertretungseinträge löscht, mit entsprechenden Erfolgs- sowie Fehler-Benachrichtigungen.
     */
    public void deleteVertretungseintraege(){
        try{
            vrep.deleteAll();
            Notification.show("Vertretungseinträge erfolgreich gelöscht").setClassName(LumoUtility.TextColor.SUCCESS);
            vrep.flush();
        } catch (Exception e){
            Notification.show("Kann nur gelöscht werden, wenn keine Abhängigkeiten mehr vorliegen").setClassName(LumoUtility.TextColor.ERROR);
        }
    }

    /**
     * Eine Methode, die alle Vertretungseinträge in der Vergangenheit löscht, mit entsprechenden Erfolgs- sowie Fehler-Benachrichtigungen.
     */
    public void deleteVertretungseintraegeInPast(){
        try{
            vrep.deleteAllByDate(LocalDate.now());
            Notification.show("Vertretungseinträge erfolgreich gelöscht").setClassName(LumoUtility.TextColor.SUCCESS);
            vrep.flush();
        } catch (Exception e){
            Notification.show("Kann nur gelöscht werden, wenn keine Abhängigkeiten mehr vorliegen").setClassName(LumoUtility.TextColor.ERROR);
        }
    }

    /**
     * Eine Methode, die die gesamte Datenbank leert, indem sie alle relevanten Tabellen löscht, mit entsprechenden Erfolgs- sowie Fehler-Benachrichtigungen.
     */
    public void deleteAll(){
        deleteAnwesenheit();
        deleteVertretungseintraege();
        deleteUnterricht();
        deleteTeilnehmer();
        deleteKurs();
        deleteLehrer();
        deleteSchueler();
        Notification.show("Die Datenbank wurde vollständig geleert.").setClassName(LumoUtility.TextColor.SUCCESS);
    }

    /**
     * Eine Methode, die alle Unterrichtseinträge löscht, mit entsprechenden Erfolgs- sowie Fehler-Benachrichtigungen.
     */
    public void deleteUnterricht(){
        try{
            urep.deleteAll();
            urep.flush();
            urep.resetAutoIncrement();
            Notification.show("Unterricht erfolgreich gelöscht").setClassName(LumoUtility.TextColor.SUCCESS);
        } catch (Exception e){
            e.printStackTrace();
            Notification.show("Fehler beim Löschen der Unterrichtstabelle").setClassName(LumoUtility.TextColor.ERROR);
        }
    }

    /**
     * Eine Methode, die alle Teilnehmer löscht, mit entsprechenden Erfolgs- sowie Fehler-Benachrichtigungen.
     */
    public void deleteTeilnehmer(){
        try{
            trep.deleteAll();
            Notification.show("Teilnehmer erfolgreich gelöscht").setClassName(LumoUtility.TextColor.SUCCESS);
            trep.flush();
        } catch (Exception e){
            Notification.show("Fehler beim Löschen der Teilnehmertabelle").setClassName(LumoUtility.TextColor.ERROR);
        }
    }

    /**
     * Eine Methode, die alle Kurse löscht, mit entsprechenden Erfolgs- sowie Fehler-Benachrichtigungen.
     */
    public void deleteKurs(){
        try{
            krep.deleteAll();
            krep.flush();
            Notification.show("Kurse erfolgreich gelöscht").setClassName(LumoUtility.TextColor.SUCCESS);
        } catch (Exception e){
            Notification.show("Kann nur gelöscht werden, wenn keine Abhängigkeiten mit einem Unterricht mehr vorliegen").setClassName(LumoUtility.TextColor.ERROR);
        }
    }

    /**
     * Eine Methode, die alle Lehrer löscht, aber Administratoren behält, mit entsprechenden Erfolgs- sowie Fehler-Benachrichtigungen.
     */
    public void deleteLehrer(){
        try{
            List<Lehrer> lehrerList = lrep.findAllByAdminIsTrue();
            lrep.deleteAll();
            lrep.flush();
            lrep.resetAutoIncrement();
            lrep.saveAll(lehrerList);
            Notification.show("Lehrer erfolgreich gelöscht").setClassName(LumoUtility.TextColor.SUCCESS);
        } catch (Exception e){
            Notification.show("Kann nur gelöscht werden, wenn keine Abhängigkeiten vorliegen").setClassName(LumoUtility.TextColor.ERROR);
        }
    }

    /**
     * Eine Methode, die alle Schüler löscht, mit entsprechenden Erfolgs- sowie Fehler-Benachrichtigungen.
     */
    public void deleteSchueler(){
        try{
            srep.deleteAll();
            srep.flush();
            srep.resetAutoIncrement();
            Notification.show("Schüler erfolgreich gelöscht").setClassName(LumoUtility.TextColor.SUCCESS);
        } catch (Exception e){
            Notification.show("Kann nur gelöscht werden, wenn keine Abhängigkeiten mehr vorliegen").setClassName(LumoUtility.TextColor.ERROR);
        }
    }


}
