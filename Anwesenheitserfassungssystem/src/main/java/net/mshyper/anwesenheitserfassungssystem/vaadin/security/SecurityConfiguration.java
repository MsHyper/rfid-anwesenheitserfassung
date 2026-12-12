package net.mshyper.anwesenheitserfassungssystem.vaadin.security;

import com.vaadin.flow.spring.security.VaadinWebSecurity;
import net.mshyper.anwesenheitserfassungssystem.vaadin.views.LoginView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.Http403ForbiddenEntryPoint;

/**
 * Diese Klasse konfiguriert die Spring Security für die Anwendung und verknüpft diese mit der Vaadin Weboberfläche.
 */
@EnableWebSecurity
@Configuration
public class SecurityConfiguration extends VaadinWebSecurity {


    @Autowired
    private final CustomUserDetailsService userDetailsService;


    /**
     * Konstruktor, der die Benutzerverwaltung initialisiert.
     * @param userDetailsService Der {@link CustomUserDetailsService} zur Verwaltung der Benutzer
     */
    public SecurityConfiguration(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    /**
     * Konfiguriert die Sicherheitsrichtlinien für HTTP-Anfragen.
     * Entfernt die Authentifizierung von den /api/** Pfaden.
     * Konfiguriert {@link LoginView} als Login-Formular für die Weboberfläche.
     *
     * @param http {@link HttpSecurity} von Spring verwaltet zu Konfiguration der HTTP-Security
     * @throws Exception Falls ein Fehler in der Konfiguration auftritt
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("api/**")
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/**")
                .permitAll()
            );

        super.configure(http);
        setLoginView(http, LoginView.class);

    }

    /**
     * Erstellt einen von Spring verwalteten Passwort-Encoder.
     * @return Ein Passwort-Encoder, mit Bcrypt-Verschlüsselungsverfahren
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Konfiguriert den {@link DaoAuthenticationProvider} mit
     * dem {@link CustomUserDetailsService} und dem {@link PasswordEncoder}
     * der passwordEncoder() Methode.
     * @return Einen konfigurierten {@link DaoAuthenticationProvider}
     */
    @Bean
    public DaoAuthenticationProvider customAuthProvider() {
        DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider();
        daoAuthenticationProvider.setUserDetailsService(userDetailsService);
        daoAuthenticationProvider.setPasswordEncoder(passwordEncoder());
        return daoAuthenticationProvider;
    }

}
