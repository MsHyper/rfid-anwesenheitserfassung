# AES – Anwesenheitserfassungssystem

AES ist ein RFID-basiertes Anwesenheitserfassungssystem für Schulen, die Untis für Stunden- und Vertretungspläne nutzen. Ich habe es im Rahmen meines Abiturs als Besondere Lernleistung (Ersatz der 5. Prüfungskomponente) entwickelt.

In jedem Raum ist ein kleines Gerät vorgesehen, an dem sich die Schüler mit ihrer RFID-Karte einchecken. Sie werden automatisch dem passenden Unterricht zugeordnet, auf Grundlage der Daten, die über Untis-Exportdateien importiert werden. In der Weboberfläche können Lehrer ihre Kurse und die Anwesenheit ihrer Schüler einsehen.

Eine ausführliche Beschreibung und Dokumentation findest du in der [schriftlichen Ausarbeitung (PDF)](<BLL_Mathis_Singer-(geschwärzt).pdf>).

## Dateien
- [Anwesenheitserfassungssystem](Anwesenheitserfassungssystem/): Serveranwendung
- [Client](Client/): Code, 3D-Modelle, Grafiken und Schaltplan des Clients
- [Datenbank](Datenbank/): Datenbankstruktur und Diagramme
- [JavaDoc](JavaDoc/): JavaDoc zur Serveranwendung
- [Screenshots](<Screenshots-der-Weboberfläche-(geschwärzt)/>): Screenshots der Weboberfläche
- [Untis-Testdaten](<Untis-Testdateien-(anonym)/>): Beispieldaten eines Untis-Exports
- [Dokumentation](<BLL_Mathis_Singer-(geschwärzt).pdf>): Schriftliche Ausarbeitung des Projekts

## Tech-Stack
**Server**
- Java 17
- Spring Boot 3.3 (Web, Data JPA, Security)
- Vaadin 24.5 (Weboberfläche)
- MariaDB
- Maven

**Client**
- ESP32 (Arduino-Framework)
- RFID-Leser MFRC522
- OLED-Display SSD1306
- Bibliotheken: MFRC522, Adafruit GFX/SSD1306, ArduinoJson

**Sonstiges**
- Fritzing (Schaltplan)
- 3D-Druck (Gehäuse, STL-Dateien)
- Untis-Exportdateien (GPU-Formate) als Datenquelle

## Hinweis
Alle personenbezogenen Daten wurden zum Schutz der Privatsphäre geschwärzt oder anonymisiert.