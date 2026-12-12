package net.mshyper.anwesenheitserfassungssystem.vaadin.security;

import net.mshyper.anwesenheitserfassungssystem.database.entities.Lehrer;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.LehrerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Eigener {@link UserDetailsService}, um die Lehrertabelle als Benutzer für das Webinterface zu nutzen.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    /**
     * Das Repository, um die Lehrertabelle der Datenbank abzufragen.
     */
    @Autowired
    private LehrerRepository lrep;

    /**
     * Diese Methode implementiert die Logik zum Laden des korrekten Lehrers aus der Datenbank. Hierfür wird das Kürzel als Benutzername für die Anmeldung definiert
     * und der Lehrer anhand des Kürzels gesucht.
     * @param kuerzel Kürzel des entsprechenden Lehrers
     * @return Eine {@link UserDetails} Instanz mit den Daten des Lehrers
     */
    @Override
    public UserDetails loadUserByUsername(String kuerzel){
        Lehrer lehrer = lrep.findByKuerzel(kuerzel);
        if( lehrer == null){
            throw new UsernameNotFoundException(kuerzel);
        }
        UserDetails user = User.builder()
                .username(lehrer.getKuerzel())
                .password(lehrer.getPasswordHash())
                .roles(getRole(lehrer))
                .build();
        return user;
    }

    /**
     * Hilfsmethode, um die Administratorspalte, in ein von {@link UserDetails} akzeptiertes Format, umzuwandeln.
     * @param lehrer Die entsprechende {@link Lehrer} Instanz
     * @return Die Rolle des Lehrers im Format von {@link UserDetails}
     */
    private String getRole(Lehrer lehrer){
        if(lehrer.getAdmin()){
            return "ADMIN";
        } else {
            return "USER";
        }
    }
}
