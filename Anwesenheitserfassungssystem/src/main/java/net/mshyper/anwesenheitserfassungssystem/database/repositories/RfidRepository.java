package net.mshyper.anwesenheitserfassungssystem.database.repositories;

import jakarta.transaction.Transactional;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Rfid;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA Repository für die RFID-Tabelle.
 */
@Repository
public interface RfidRepository extends JpaRepository<Rfid, String> {

    /**
     * Datenbankanfrage, die alle RFID-Einträge zurückgibt, die
     * nicht einem Schüler oder Lehrer zugewiesen sind.
     * @return Alle ungenutzten RFID Entitäten
     */
    @Query("SELECT r FROM  Rfid r WHERE " +
            " NOT EXISTS (" +
            "    SELECT 1 " +
            "    FROM Schueler s " +
            "    WHERE s.rfid = r" +
            ") \n" +
            "AND NOT EXISTS (" +
            "    SELECT 1 " +
            "    FROM Lehrer l " +
            "    WHERE l.rfid = r" +
            ")")
    List<Rfid> findAllUnused();

    /**
     * Datenbankanfrage, die für die Suche in der Administrationsoberfläche in der RFID-Tabelle genutzt wird.
     * @param search Sucheingabe
     * @return RFID-Einträge der Suche entsprechend
     */
    @Query("""
    SELECT r FROM Rfid r
    WHERE r.rfid LIKE %:search% OR
    Cast(r.id AS String) LIKE %:search% 
    """)
    List<Rfid> search(String search);

    /**
     * Datenbankoperation, die die AUTO_INCREMENT Sequenz der RFID-Tabelle wieder auf 1 zurücksetzt.
     */
    @Query(value = "ALTER TABLE rfid AUTO_INCREMENT = 1", nativeQuery = true)
    @Modifying
    @Transactional
    void resetAutoIncrement();
}