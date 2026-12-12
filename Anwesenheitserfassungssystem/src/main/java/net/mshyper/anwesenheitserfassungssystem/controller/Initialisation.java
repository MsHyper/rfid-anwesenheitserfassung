package net.mshyper.anwesenheitserfassungssystem.controller;


import com.vaadin.flow.server.PWA;
import net.mshyper.anwesenheitserfassungssystem.vaadin.security.SecurityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;


/**
 * RestController für die Initialisierung des Clients.
 */
@RestController
public class Initialisation {

    /**
     * Java Record, um die Daten des Request-Bodies zu mappen.
     * @param cpass Das Passwort, für die Authentifikation des Clients
     */
    private record Password(String cpass) {}

    /**
     * Der von Spring gemanagte Security-Service.
     */
    @Autowired
    private SecurityService securityService;

    /**
     * Das Passwort, zur Authentifikation des Clients in application.properties gespeichert.
     */
    @Value("${cpass}")
    private String cpass;

    /**
     * Die Master-RFID, in application.properties gespeichert.
     */
    @Value("${rfidMaster}")
    private String rfidMaster;


    /**
     * Post Endpoint der die Master-RFID-Karte zurückgibt,
     * wenn das von Client angegeben Passwort korrekt ist.
     * @param password {@link Password} Dem Request-Body entsprechend
     * @return Die Master-RFID-Karte, wenn die Authentifizierung erfolgreich war, ansonsten einen leeren String
     */
    @PostMapping("/api/getMasterPassword")
    String getMasterPassword(@RequestBody Password password) {
        if(securityService.checkPassword(password.cpass(), cpass)) {
            return rfidMaster;
        } {
            return "";
        }
    }



}
