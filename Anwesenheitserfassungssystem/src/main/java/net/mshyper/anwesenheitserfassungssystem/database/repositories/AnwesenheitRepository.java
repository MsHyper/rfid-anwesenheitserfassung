package net.mshyper.anwesenheitserfassungssystem.database.repositories;

import jakarta.transaction.Transactional;
import net.mshyper.anwesenheitserfassungssystem.database.entities.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * JPA Repository für die Anwesenheitstabelle.
 */
@Repository
public interface AnwesenheitRepository extends JpaRepository<Anwesenheit, AnwesenheitId> {

    /**
     * Sucht in der Datenbank nach Einträgen der Anwesenheitstabelle mit der entsprechenden
     * Unterrichts- und Schüler-Entität.
     * @param sid Schüler die im Anwesenheitseintrag vorhanden sein soll
     * @param uid Unterricht der im Anwesenheitseintrag vorhanden sein soll
     * @return Den entsprechenden Eintrag, falls vorhanden
     */
    Anwesenheit findBySidAndUid(Schueler sid, Unterricht uid);

    /**
     * Datenbankanfrage, die die Verspätung eines bereits vorhandenen Anwesenheitseintrags anpasst.
     * @param verspaetung Neuer Verspätungswert
     * @param sid Schüler-ID der im Anwesenheitseintrag vorhanden sein soll
     * @param uid Unterricht-ID der im Anwesenheitseintrag vorhanden sein soll
     */
    @Query(value = "UPDATE anwesenheit a SET a.verspaetung = :verspaetung WHERE a.sid = :sid AND a.uid = :uid", nativeQuery = true)
    void updateAnwesenheit(int verspaetung, int sid, int uid);

    /**
     * Datenbankanfrage, die die Anwesenheit eines einzelnen Unterrichtes zählt.
     * @param uid Unterricht-ID der im Anwesenheitseintrag vorhanden sein soll
     * @return Anzahl an anwesenden Schülern
     */
    @Query(value = "SELECT COUNT(*) FROM anwesenheit WHERE uid = :uid", nativeQuery = true)
    int countByUid(int uid);

    /**
     * Gibt die Schüler eines Kurses zurück und ob dieser im angegebenen
     * Unterricht anwesend oder fehlend waren. Diese Anfrage wird für die
     * Unterrichtsstundenansicht verwendet.
     * @param kid Kurs-ID die in den Anwesenheitseinträgen vorhanden sein soll
     * @param uid Unterricht-ID die in den Anwesenheitseinträgen vorhanden sein soll
     * @return Schüler des angegebenen Kurses formatiert für die Unterrichtsstundenansicht
     */
    @Query(value = """ 
            SELECT
            s.ID, s.vorname, s.nachname, 'Anwesend', a.Verspaetung
            FROM anwesenheit a
            INNER JOIN schueler s ON a.SID = s.ID WHERE a.UID = :uid
            UNION
            SELECT s.ID, s.vorname, s.nachname, 'Fehlend', -1
            FROM teilnehmer t
            INNER JOIN schueler s ON t.SID = s.ID
            WHERE t.kid = :kid
            AND t.SID NOT IN
            (SELECT SID
            FROM anwesenheit a
            INNER JOIN unterricht u ON a.UID = :uid); 
            """, nativeQuery = true)
    List<Object[]> returnAnwesenheitTabelle(int uid, int kid);

    /**
     * Gibt die Anwesenheit eines einzelnen Schülers,
     * sortiert nach den einzelnen Unterrichtsstunden eines Kurses,
     * zurück. Wird von der Schüler Ansicht zur Darstellung verwendet.
     * @param kid Kurs-ID die in den Anwesenheitseinträgen vorhanden sein soll
     * @param sid Schüler-ID der in den Anwesenheitseinträgen vorhanden sein soll
     * @param datum Das Datum bis wann die einzelnen Unterrichtstunden ausgewählt werden sollen
     * @return Anwesenheit eines einzelnen Schülers für die Schüleransicht formatiert
     */
    @Query(value = """
            SELECT unt.ID, unt.Datum, IF(ass.SID, \"Anwesend\", \"Fehlend\") AS Anwesenheit, ass.Verspaetung AS Verspaetung
            FROM unterricht unt
            LEFT JOIN
            (SELECT a.UID, a.SID, a.Verspaetung FROM anwesenheit a WHERE a.SID = :sid) AS ass
            ON UID = unt.ID
            WHERE unt.kid = :kid AND unt.datum <= :datum
            """, nativeQuery = true)
    List<Object[]> returnAnwesenheitTabelleOfSchueler(Integer kid, int sid, LocalDate datum);

    /**
     * Datenbankanfrage, die für die Suche in der Administrationsoberfläche
     * in der Anwesenheitseinträge genutzt wird.
     * @param search Sucheingabe
     * @return Anwesenheitseinträge der Suche entsprechend
     */
    @Query("""
        SELECT a FROM Anwesenheit a 
        WHERE 
            CAST(a.uid.id AS string) LIKE %:search% OR
            a.uid.kid.kuerzel LIKE %:search% OR
            CONCAT(CONCAT(a.sid.vorname, " "), a.sid.nachname) LIKE %:search% OR
            CAST(a.verspaetung AS string) LIKE %:search% OR 
            CAST(a.uid.datum as string) LIKE %:search%
    """)
    List<Anwesenheit> search(String search);

    /**
     * Datenbankoperation, um alle Einträge eines Unterrichts in der Anwesenheitstabelle zu löschen.
     * @param unterricht Unterricht von dem alle Anwesenheit gelöscht werden sollen
     */
    @Transactional
    @Modifying
    @Query("DELETE FROM Anwesenheit a WHERE a.uid = :unterricht")
    void deleteAllByUid(Unterricht unterricht);

    /**
     * Datenbankoperation, um alle Einträge eines Kurses in der Anwesenheitstabelle zu löschen.
     * @param kurs Kurs von dem alle Anwesenheit gelöscht werden sollen
     */
    @Transactional
    @Modifying
    @Query("DELETE FROM  Anwesenheit a WHERE  a.uid.kid = :kurs")
    void deleteAllByKurs(Kurs kurs);
}
