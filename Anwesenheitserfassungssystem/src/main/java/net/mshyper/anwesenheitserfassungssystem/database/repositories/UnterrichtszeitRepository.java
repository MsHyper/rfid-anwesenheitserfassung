package net.mshyper.anwesenheitserfassungssystem.database.repositories;

import net.mshyper.anwesenheitserfassungssystem.database.entities.Unterrichtszeit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
/**
 * JPA Repository für die Unterrichtszeittabelle.
 */
@Repository
public interface UnterrichtszeitRepository extends JpaRepository<Unterrichtszeit, Integer> {

    /**
     * Datenbankanfrage, die die Unterrichtszeit mit der entsprechenden ID zurückgibt.
     * @param id Entsprechende ID
     * @return Dazugehörige Unterrichtszeitentität
     */
    @Query
    Unterrichtszeit findById(int id);

    /**
     * Datenbankanfrage, die für die Suche in der Administrationsoberfläche
     * in der Unterrichtszeittabelle genutzt wird.
     * @param search Sucheingabe
     * @return Unterrichtszeiteinträge, der Suche entsprechend
     */
    @Query("""
        SELECT u FROM Unterrichtszeit u
        WHERE 
        CAST(u.id AS string) LIKE %:search% OR
        CAST(u.beginn AS string) LIKE %:search% OR
        CAST(u.ende AS string) LIKE %:search%
    """)
    List<Unterrichtszeit> search(String search);

}