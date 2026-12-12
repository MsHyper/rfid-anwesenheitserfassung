package net.mshyper.anwesenheitserfassungssystem.vaadin.security;

import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.transaction.Transactional;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Kurs;
import org.passay.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Diese Klasse erstellt Methoden, um verschiedene Aktionen der Spring-Security in der Anwendung zu verwenden.
 */
@Component
public class SecurityService {

    /**
     * Von Spring Security verwaltete {@link AuthenticationContext}.
     */
    private final AuthenticationContext authenticationContext;

    /**
     * Von Spring Security verwaltete {@link PasswordEncoder}.
     */
    private final PasswordEncoder passwordEncoder;

    /**
     * Der Konstruktor initialisiert die Attribute passwordEncoder und authenticationContext.
     * @param authenticationContext Von Spring Security verwaltete {@link AuthenticationContext}
     * @param passwordEncoder Von Spring Security verwaltete {@link PasswordEncoder}
     */
    public SecurityService(AuthenticationContext authenticationContext, PasswordEncoder passwordEncoder) {
        this.authenticationContext = authenticationContext;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Methode, die die {@link UserDetails} Instanz des aktuell angemeldeten Benutzers zurückgibt.
     * @return {@link UserDetails} Instanz des aktuell angemeldeten Nutzers
     */
    public UserDetails getAuthenticatedUser() {
        return authenticationContext.getAuthenticatedUser(UserDetails.class).get();
    }

    /**
     * Diese Methode meldet den aktuell angemeldeten Benutzer ab.
     */
    public void logout() {
        authenticationContext.logout();
    }

    /**
     * Diese Methode verschlüsselt einen String mit dem von Spring Security
     * verwalteten Passwort-Encoder.
     * @param password Ein {@link String} der verschlüsselt werden soll
     * @return Den verschlüsselten {@link String}
     */
    public String hashPassword(String password) {
        return passwordEncoder.encode(password);
    }

    /**
     * Überprüft ein Passwort auf eine Übereinstimmung mit einem schon vorher verschlüsselten Passwort.
     * @param password Nicht verschlüsseltes Passwort
     * @param hashedPassword Verschlüsseltes Passwort
     * @return True, wenn die Passwörter identisch sind; false, wenn die Passwörter unterschiedlich sind
     */
    public boolean checkPassword(String password, String hashedPassword) {
        return passwordEncoder.matches(password, hashedPassword);
    }

    /**
     * Überprüft den angemeldeten Lehrer, ob dieser der Lehrer eines angegebenen Kurses ist und damit die Berechtigungen zum Ansehen des Kurses hat.
     * @param kurs Der entsprechende Kurs
     * @return True, wenn er der Kurslehrer ist; false, wenn er es nicht der Kurslehrer ist
     */
    @Transactional
    public boolean checkViewPermission(Kurs kurs) {
        String userWithPermission = kurs.getLid().getKuerzel();
        String username = getAuthenticatedUser().getUsername();
        return username.equals(userWithPermission);
    }

    /**
     * Diese Methode generiert ein sicheres Passwort, dazu wird die Passay Bibliothek verwendet.
     *
     * Konfiguration des Passworts:
     * - 4 Kleinbuchstaben
     * - 2 Großbuchstaben
     * - 2 Zahlen
     *
     * @return Ein Passwort entsprechend der Konfiguration
     */
    public String generatePassword() {
        CharacterData kleinBuchstaben = GermanCharacterData.LowerCase;
        CharacterRule kleinBuchstabenRegeln = new CharacterRule(kleinBuchstaben);
        kleinBuchstabenRegeln.setNumberOfCharacters(4);

        CharacterData großBuchstaben = GermanCharacterData.UpperCase;
        CharacterRule großBuchstabenRegeln = new CharacterRule(großBuchstaben);
        großBuchstabenRegeln.setNumberOfCharacters(2);

        PasswordGenerator generator = new PasswordGenerator();
        CharacterData zahlen = EnglishCharacterData.Digit;
        CharacterRule zahlenRegeln = new CharacterRule(zahlen);
        zahlenRegeln.setNumberOfCharacters(2);

        String password = generator.generatePassword(8, kleinBuchstabenRegeln, großBuchstabenRegeln, zahlenRegeln);

        return password;
    }

}
