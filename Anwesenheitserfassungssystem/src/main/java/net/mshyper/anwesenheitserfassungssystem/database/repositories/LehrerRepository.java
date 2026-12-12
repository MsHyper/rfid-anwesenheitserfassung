package net.mshyper.anwesenheitserfassungssystem.database.repositories;

import jakarta.transaction.Transactional;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Lehrer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * JPA Repository für die Lehrertabelle.
 */
@Repository
public interface LehrerRepository extends JpaRepository<Lehrer, Integer> {

    /**
     * Datenbankanfrage, die einen Lehrer nach seiner RFID zurückgibt.
     * @param rfid Entsprechende RFID
     * @return Den Lehrer mit der angegebenen RFID, kann null sein
     */
    @Query("SELECT l FROM Lehrer  l WHERE l.rfid.rfid = :rfid")
    Lehrer findByRfid(String rfid);

    /**
     * Datenbankanfrage, die einen Lehrer nach seiner ID zurückgibt.
     * @param id ID des gesuchten Lehrers
     * @return Lehrer der entsprechenden ID, kann null sein
     */
    Lehrer findById(int id);

    /**
     * Datenbankanfrage, die einen Lehrer nach seinem Kürzel zurückgibt.
     * @param kuerzel Kürzel des gesuchten Lehrers
     * @return Lehrer des entsprechenden Kürzels, kann null sein
     */
    Lehrer findByKuerzel(String kuerzel);

    /**
     * Datenbankanfrage, die für die Suche in der Administrationsoberfläche
     * in der Lehrertabelle genutzt wird.
     * @param search Sucheingabe
     * @return Lehrereinträge der Suche entsprechend
     */
    @Query("""
    SELECT l FROM Lehrer l
    WHERE 
        l.vorname LIKE %:search% OR
        l.nachname LIKE %:search% OR
        l.kuerzel LIKE %:search% OR
        CAST(l.id AS string) LIKE %:search%
    """)
    List<Lehrer> search(String search);

    /**
     * Datenbankanfrage, die nach allen Lehrern ohne festgelegtes Passwort filtert, welche keine Administratoren sind.
     * @return Alle Lehrer die kein Administrator sind und kein Passwort haben
     */
    @Query("SELECT l FROM Lehrer l WHERE  l.passwordHash IS NOT NULL AND l.admin = false")
    List<Lehrer> findByPasswordHashIsNotEmptyAndAdminIsFalse();

    /**
     * Datenbankanfrage, die nach allen Lehrern ohne festgelegtes Passwort filtert.
     * @return Alle Lehrer die kein Passwort festgelegt haben
     */
    @Query("SELECT l FROM Lehrer l WHERE  l.passwordHash IS NULL")
    List<Lehrer> findByPasswordHashIsEmpty();

    /**
     * Datenbankanfrage, die nach allen Lehrern ohne festgelegte RFID filtert.
     * @return Alle Lehrer ohne RFID
     */
    @Query("SELECT l FROM Lehrer l WHERE l.rfid IS NULL ")
    List<Lehrer> findByRfidIsEmpty();

    /**
     * Datenbankanfrage, die nach allen Administratoren filtert.
     * @return Alle Administratoren
     */
    @Query("SELECT l FROM Lehrer l WHERE l.admin = true")
    List<Lehrer> findAllByAdminIsTrue();

    /**
     * Datenbankoperation, die alle Lehrer löscht, denen kein Kurs zugewiesen ist.
     */
    @Query(value = """
            DELETE l
            FROM Lehrer l
            LEFT JOIN Kurs k ON l.ID = k.LID
            LEFT JOIN unterricht u ON l.ID = u.LID
            WHERE u.LID IS NULL AND k.LID IS NULL AND l.admin = false
            """, nativeQuery = true)
    @Modifying
    @Transactional
    void deleteAllUnused();

    /**
     * Datenbankoperation, die die AUTO_INCREMENT Sequenz der Lehrertabelle wieder auf 1 zurücksetzt.
     */
    @Query(value = "ALTER TABLE lehrer AUTO_INCREMENT = 1", nativeQuery = true)
    @Modifying
    @Transactional
    void resetAutoIncrement();
}