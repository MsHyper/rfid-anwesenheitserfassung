package net.mshyper.anwesenheitserfassungssystem.database.repositories;

import net.mshyper.anwesenheitserfassungssystem.database.entities.Kurs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * JPA Repository für die Kurstabelle.
 */
@Repository
public interface KursRepository extends JpaRepository<Kurs, String> {

  /**
   * Datenbankanfrage, die alle Kurse eines Lehrers zurückgibt.
   * @param kuerzel Lehrerkürzel des Lehrers dessen Kurse zurückgegeben werden sollen
   * @return Eine Liste der Kurse die vom angegebenen Lehrer unterrichtet werden
   */
  @Query
  List<Kurs> findAllByLidKuerzel(String kuerzel);

  /**
   * Datenbankanfrage, die den Kurs mit der angegebenen ID zurückgibt.
   * @param id ID des gesuchten Kurses
   * @return Kurs, kann null sein
   */
  @Query
  Kurs findById(int id);

  /**
   * Datenbankanfrage, die für die Suche in der Administrationsoberfläche
   * in der Kurstabelle genutzt wird.
   * @param search Sucheingabe
   * @return Kurseinträge der Suche entsprechend
   */
  @Query("""
    SELECT k FROM Kurs k 
    WHERE 
        k.kuerzel LIKE %:search% OR
        k.klasse LIKE %:search% OR
        CAST(k.id AS string) LIKE %:search% OR
        k.lid.kuerzel LIKE %:search%
    """)
  List<Kurs> search(String search);
}
