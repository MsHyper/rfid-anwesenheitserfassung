package net.mshyper.anwesenheitserfassungssystem.database.repositories;

import jakarta.transaction.Transactional;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Schueler;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * JPA Repository für die Schülertabelle.
 */
@Repository
public interface SchuelerRepository extends JpaRepository<Schueler, Integer> {


    /**
     * Datenbankanfrage, die den Schüler mit einer entsprechenden RFID zurückgibt.
     * @param rfid Entsprechende RFID
     * @return {@link Schueler} mit dazugehöriger RFID, kann null sein
     */
    @Query("SELECT s FROM Schueler s WHERE  s.rfid.rfid = :rfid")
    Schueler findByRfid(String rfid);

    /**
     * Datenbankanfrage, die den Schüler mit einer entsprechenden ID zurückgibt.
     * @param id Entsprechend ID
     * @return Schülerentität mit der dazugehörigen ID, kann null sein
     */
    Schueler findById(int id);

    /**
     * Datenbankanfrage, die den Schüler mit einem entsprechenden Untisnamen zurückgibt.
     * @param untisname Entsprechender Untisname
     * @return Die dazugehörige Schülerentität, kann null sein
     */
    Schueler findByUntisname(String untisname);

    /**
     * Datenbankanfrage, die für die Suche in der Administrationsoberfläche in
     * der Schülertabelle genutzt wird.
     * @param search Sucheingabe
     * @return Schülereinträge der Suche entsprechend
     */
    @Query(value = """
    SELECT s FROM Schueler s
    WHERE 
        s.vorname LIKE %:search% OR
        s.nachname LIKE %:search% OR
        s.untisname LIKE %:search% OR
        CAST(s.id AS string) LIKE %:search%
    """)
    List<Schueler> search(String search);


    /**
     * Datenbankanfrage, die alle Schüler ohne eine festgelegte RFID zurückgibt.
     * @return Schüler ohne RFID, kann null sein
     */
    @Query("SELECT s FROM Schueler s WHERE s.rfid IS NULL")
    List<Schueler> findByRfidIsEmpty();

    /**
     * Datenbankoperation, die alle Einträge der Schülertabelle löscht.
     */
    @Transactional
    @Modifying
    @Query(value = """
            DELETE s
            FROM Schueler s
            LEFT JOIN Teilnehmer t ON s.ID = t.SID
            LEFT JOIN Anwesenheit a ON s.ID = a.SID
            WHERE a.SID IS NULL AND t.SID IS NULL
            """, nativeQuery = true)
    void deleteAllUnused();

    /**
     * Datenbankoperation, die die AUTO_INCREMENT Sequenz der Schülertabelle wieder auf 1 zurücksetzt.
     */
    @Query(value = "ALTER TABLE schueler AUTO_INCREMENT = 1", nativeQuery = true)
    @Modifying
    @Transactional
    void resetAutoIncrement();

}