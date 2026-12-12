package net.mshyper.anwesenheitserfassungssystem;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Hauptklasse der Anwendung,
 * initialisiert und startet die Spring Boot-Anwendung.
 */
@SpringBootApplication
@AutoConfiguration
@EnableScheduling
public class AnwesenheitserfassungssystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(AnwesenheitserfassungssystemApplication.class, args);
		System.out.println("Anwendung gestartet");
	}
}
