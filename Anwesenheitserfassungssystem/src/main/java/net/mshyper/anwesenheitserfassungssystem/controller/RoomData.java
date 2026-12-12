package net.mshyper.anwesenheitserfassungssystem.controller;

import net.mshyper.anwesenheitserfassungssystem.database.entities.Unterricht;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.UnterrichtRepository;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * RestController der die Unterrichtsabfrage bearbeitet.
 */
@RestController
public class RoomData {

    /**
     * Das Repository, um die Unterrichtstabelle der Datenbank abzufragen.
     */
    @Autowired
    private UnterrichtRepository urep;


    /**
     * Sucht in der Datenbank die nächsten Unterrichtsstunden für einen Raum,
     * wenn Unterrichtsstunden für den Tag vorliegen,
     * wird der nächste Block formatiert und als JSON zurückgegeben.
     * @param raum die entsprechende Raumnummer
     * @return JSONObject mit Unterrichtsdaten oder 1, damit der Client verarbeiten kann das keine Daten vorliegen
     * @throws JSONException
     */
    @GetMapping("/api/neachsterUnterricht")
    public String getRoomData(@RequestParam() int raum) throws JSONException {
        LocalDate currentDate =  LocalDate.now();
        LocalTime currentTime = LocalTime.now();
        ArrayList<Unterricht> unterricht = urep.getByDateAndRoomAndTime(currentDate, raum, currentTime);

        String id;
        String result;

        if(!unterricht.isEmpty()){

            Unterricht unterricht1 = unterricht.get(0);
            if(unterricht1.getVertretungseintrag() != null){
            }
            String beginn = returnArduinoTimeString(unterricht1.getDatum(), unterricht1.getUzid().getBeginn());
            String ende = returnArduinoTimeString(unterricht1.getDatum(), unterricht1.getUzid().getEnde());
            if(unterricht.size() > 1){
                Unterricht unterricht2 = unterricht.get(1);
                String beginn2 = returnArduinoTimeString(unterricht1.getDatum(), unterricht.get(1).getUzid().getBeginn());
                if(beginn2.equals(ende) && (unterricht2.getKid() == unterricht1.getKid())){
                    ende = returnArduinoTimeString(unterricht1.getDatum(), unterricht.get(1).getUzid().getEnde());
                    id = unterricht1.getId() + "-" + unterricht2.getId();
                } else {
                    id = String.valueOf(unterricht1.getId());
                }
            } else {
                id = String.valueOf(unterricht1.getId());
            }



            JSONObject jsonObject = new JSONObject();
            jsonObject.put("ID", id);
            jsonObject.put("Kurs", unterricht1.getKid().getKuerzel());
            jsonObject.put("Lehrer", unterricht1.getKid().getLid().getKuerzel());
            jsonObject.put("Beschreibung", unterricht1.getKid().getKlasse());
            jsonObject.put("Beginn", beginn);
            jsonObject.put("Ende", ende);

            result = jsonObject.toString();
        } else {
            result = "-1";
        }

        return result;
    }

    /**
     * Hilfsmethode die eine Datums sowie Zeitangabe in ein von der Arduino Umgebung lesbares String formatiert.
     * @param date Das Datum, das formatiert werden soll
     * @param time Die Uhrzeit die formatiert werden soll
     * @return den formatierten String
     */
    private String returnArduinoTimeString(LocalDate date, LocalTime time){
        ZonedDateTime zonedDateTime = ZonedDateTime.of(date, time, ZoneId.of("CET"));

        return zonedDateTime.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

}
