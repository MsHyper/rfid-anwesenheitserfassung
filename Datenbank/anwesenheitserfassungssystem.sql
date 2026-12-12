-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Erstellungszeit: 22. Feb 2025 um 15:16
-- Server-Version: 10.4.32-MariaDB
-- PHP-Version: 8.0.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Datenbank: `anwesenheitserfassungssystem`
--

-- --------------------------------------------------------

--
-- Tabellenstruktur für Tabelle `anwesenheit`
--

CREATE TABLE `anwesenheit` (
  `UID` int(11) NOT NULL,
  `SID` int(11) NOT NULL,
  `Verspaetung` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Tabellenstruktur für Tabelle `kurs`
--

CREATE TABLE `kurs` (
  `Kuerzel` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `LID` int(11) NOT NULL,
  `klasse` varchar(255) DEFAULT NULL,
  `KID` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Tabellenstruktur für Tabelle `lehrer`
--

CREATE TABLE `lehrer` (
  `ID` int(11) NOT NULL,
  `vorname` tinytext NOT NULL,
  `nachname` tinytext NOT NULL,
  `Kuerzel` varchar(8) NOT NULL,
  `password_hash` varchar(255) DEFAULT NULL,
  `admin` tinyint(1) NOT NULL DEFAULT 0,
  `rfid` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Daten für Tabelle `lehrer`
--

INSERT INTO `lehrer` (`ID`, `vorname`, `nachname`, `Kuerzel`, `password_hash`, `admin`, `rfid`) VALUES
(1, 'Max', 'Mustermann', 'MMu', '$2a$10$GAZ0fTNPsJ/cWjVDQkJ74.hCrOReXuRaEk9r1KSF8qbkXG1eWNmZG', 1, NULL);

-- --------------------------------------------------------

--
-- Tabellenstruktur für Tabelle `rfid`
--

CREATE TABLE `rfid` (
  `id` int(11) NOT NULL,
  `rfid` varchar(10) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Daten für Tabelle `rfid`
--

INSERT INTO `rfid` (`id`, `rfid`) VALUES
(5, '134EC934'),
(12, '23C60C36'),
(3, '3324C730'),
(4, '53795834'),
(7, '63190635'),
(2, '63AAEC35'),
(9, '63E76D36'),
(11, '65A0B190'),
(8, '734FA730'),
(1, 'A3024C35'),
(13, 'DB26ECD5'),
(10, 'E3590935');

-- --------------------------------------------------------

--
-- Tabellenstruktur für Tabelle `schueler`
--

CREATE TABLE `schueler` (
  `ID` int(11) NOT NULL,
  `vorname` tinytext NOT NULL,
  `nachname` tinytext NOT NULL,
  `rfid` int(11) DEFAULT NULL,
  `untisname` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Tabellenstruktur für Tabelle `teilnehmer`
--

CREATE TABLE `teilnehmer` (
  `KID` int(11) NOT NULL,
  `SID` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Tabellenstruktur für Tabelle `unterricht`
--

CREATE TABLE `unterricht` (
  `ID` int(11) NOT NULL,
  `KID` int(11) NOT NULL,
  `LID` int(11) NOT NULL,
  `UZID` int(11) NOT NULL,
  `Datum` date NOT NULL,
  `Raum_Nummer` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Tabellenstruktur für Tabelle `unterrichtszeit`
--

CREATE TABLE `unterrichtszeit` (
  `ID` int(11) NOT NULL,
  `Beginn` time NOT NULL,
  `Ende` time NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Daten für Tabelle `unterrichtszeit`
--

INSERT INTO `unterrichtszeit` (`ID`, `Beginn`, `Ende`) VALUES
(1, '08:00:00', '08:00:00'),
(2, '08:45:00', '09:30:00'),
(3, '08:40:00', '09:50:00'),
(4, '09:50:00', '10:40:00'),
(5, '11:35:00', '12:20:00'),
(6, '12:20:00', '13:05:00'),
(7, '13:35:00', '14:20:00'),
(8, '14:20:00', '15:05:00'),
(9, '15:15:00', '16:00:00'),
(10, '16:00:00', '16:45:00');

-- --------------------------------------------------------

--
-- Tabellenstruktur für Tabelle `vertretungseintrag`
--

CREATE TABLE `vertretungseintrag` (
  `Vertretungsart` varchar(1) NOT NULL,
  `Raum_Nummer` int(11) DEFAULT NULL,
  `UID` int(11) NOT NULL,
  `Bearbeitungszeit` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Indizes der exportierten Tabellen
--

--
-- Indizes für die Tabelle `anwesenheit`
--
ALTER TABLE `anwesenheit`
  ADD PRIMARY KEY (`UID`,`SID`),
  ADD KEY `AnwesenheitSchueler` (`SID`);

--
-- Indizes für die Tabelle `kurs`
--
ALTER TABLE `kurs`
  ADD PRIMARY KEY (`KID`),
  ADD UNIQUE KEY `Kuerzel` (`Kuerzel`),
  ADD KEY `KursLehrer` (`LID`);

--
-- Indizes für die Tabelle `lehrer`
--
ALTER TABLE `lehrer`
  ADD PRIMARY KEY (`ID`),
  ADD UNIQUE KEY `Kuerzel` (`Kuerzel`),
  ADD UNIQUE KEY `rfid_index` (`rfid`) USING BTREE;

--
-- Indizes für die Tabelle `rfid`
--
ALTER TABLE `rfid`
  ADD PRIMARY KEY (`id`) USING BTREE,
  ADD UNIQUE KEY `rfid` (`rfid`);

--
-- Indizes für die Tabelle `schueler`
--
ALTER TABLE `schueler`
  ADD PRIMARY KEY (`ID`),
  ADD UNIQUE KEY `rfid_index` (`rfid`),
  ADD UNIQUE KEY `untisname` (`untisname`);

--
-- Indizes für die Tabelle `teilnehmer`
--
ALTER TABLE `teilnehmer`
  ADD PRIMARY KEY (`KID`,`SID`),
  ADD KEY `Schueler_Constrain` (`SID`);

--
-- Indizes für die Tabelle `unterricht`
--
ALTER TABLE `unterricht`
  ADD PRIMARY KEY (`ID`),
  ADD UNIQUE KEY `KID` (`KID`,`UZID`,`Datum`),
  ADD UNIQUE KEY `UZID` (`UZID`,`Datum`,`Raum_Nummer`),
  ADD KEY `LID` (`LID`),
  ADD KEY `unterrichtszeit` (`UZID`);

--
-- Indizes für die Tabelle `unterrichtszeit`
--
ALTER TABLE `unterrichtszeit`
  ADD PRIMARY KEY (`ID`);

--
-- Indizes für die Tabelle `vertretungseintrag`
--
ALTER TABLE `vertretungseintrag`
  ADD PRIMARY KEY (`UID`),
  ADD UNIQUE KEY `UID` (`UID`);

--
-- AUTO_INCREMENT für exportierte Tabellen
--

--
-- AUTO_INCREMENT für Tabelle `lehrer`
--
ALTER TABLE `lehrer`
  MODIFY `ID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT für Tabelle `rfid`
--
ALTER TABLE `rfid`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=19;

--
-- AUTO_INCREMENT für Tabelle `schueler`
--
ALTER TABLE `schueler`
  MODIFY `ID` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT für Tabelle `unterricht`
--
ALTER TABLE `unterricht`
  MODIFY `ID` int(11) NOT NULL AUTO_INCREMENT;

--
-- Constraints der exportierten Tabellen
--

--
-- Constraints der Tabelle `anwesenheit`
--
ALTER TABLE `anwesenheit`
  ADD CONSTRAINT `AnswesenheitUnterricht` FOREIGN KEY (`UID`) REFERENCES `unterricht` (`ID`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `AnwesenheitSchueler` FOREIGN KEY (`SID`) REFERENCES `schueler` (`ID`) ON DELETE CASCADE;

--
-- Constraints der Tabelle `kurs`
--
ALTER TABLE `kurs`
  ADD CONSTRAINT `KursLehrer` FOREIGN KEY (`LID`) REFERENCES `lehrer` (`ID`);

--
-- Constraints der Tabelle `lehrer`
--
ALTER TABLE `lehrer`
  ADD CONSTRAINT `lehrer_ibfk_1` FOREIGN KEY (`rfid`) REFERENCES `rfid` (`id`);

--
-- Constraints der Tabelle `schueler`
--
ALTER TABLE `schueler`
  ADD CONSTRAINT `schueler_ibfk_1` FOREIGN KEY (`rfid`) REFERENCES `rfid` (`id`);

--
-- Constraints der Tabelle `teilnehmer`
--
ALTER TABLE `teilnehmer`
  ADD CONSTRAINT `FK65osm4s5d1ys3yqiwbdv8cp1d` FOREIGN KEY (`SID`) REFERENCES `schueler` (`ID`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `teilnehmer_ibfk_1` FOREIGN KEY (`KID`) REFERENCES `kurs` (`KID`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints der Tabelle `unterricht`
--
ALTER TABLE `unterricht`
  ADD CONSTRAINT `LID` FOREIGN KEY (`LID`) REFERENCES `lehrer` (`ID`),
  ADD CONSTRAINT `unterricht_ibfk_1` FOREIGN KEY (`KID`) REFERENCES `kurs` (`KID`) ON UPDATE CASCADE,
  ADD CONSTRAINT `unterrichtszeit` FOREIGN KEY (`UZID`) REFERENCES `unterrichtszeit` (`ID`);

--
-- Constraints der Tabelle `vertretungseintrag`
--
ALTER TABLE `vertretungseintrag`
  ADD CONSTRAINT `vertretungseintrag_ibfk_1` FOREIGN KEY (`UID`) REFERENCES `unterricht` (`ID`) ON DELETE CASCADE ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
