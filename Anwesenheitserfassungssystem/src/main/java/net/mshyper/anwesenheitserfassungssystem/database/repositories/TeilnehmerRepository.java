package net.mshyper.anwesenheitserfassungssystem.database.repositories;

import jakarta.transaction.Transactional;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Kurs;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Teilnehmer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

/**
 * JPA Repository für die Teilnehmertabelle.
 */
@Repository
public interface TeilnehmerRepository extends JpaRepository<Teilnehmer, Teilnehmer> {

  /**
   * Datenbankanfrage, die alle Teilnehmer eines Kurses zählt.
   * @param kid ID des entsprechenden Kurses
   * @return Anzahl an Teilnehmern des angegebenen Kurses
   */
  @Query(value = "SELECT COUNT(*) FROM teilnehmer WHERE KID = :kid", nativeQuery = true)
  int countByKid(int kid);

  /**
   * Datenbankanfrage, die die Teilnehmer eines Kurses zurückgibt und zusätzlich noch
   * die Anwesenheit sowie Verspätungen bis zu einem angegebenen Datum zählt.
   * Dazu wird die Teilnehmertabelle und Anwesenheitstabelle miteinander vereint,
   * damit es zu keinem Fehler kommt, wenn ein Schüler nicht einmal anwesend war.
   * @param kid Die ID des entsprechenden Kurses
   * @param datum Das Datum bis das die Anwesenheit gezählt werden sollen
   * @return Eine Liste mit einem Objekt Array, das ID, Vornamen, Nachnamen, Anzahl der Anwesenheit und Anzahl der Verspätungen eines Schülers im Kurs
   */
  @Query(value = """
          SELECT s.ID, s.vorname, s.nachname, CAST(COUNT(a.SID) AS int) AS Anwesend, CAST(COUNT(NULLIF(a.Verspaetung, 0)) AS int) AS Verspätungen
          FROM anwesenheit a
          INNER JOIN schueler s
          ON s.ID = a.SID
          INNER JOIN unterricht u
          ON a.UID = u.ID
          WHERE u.Kid = :kid
          AND u.Datum <= :datum
          GROUP BY s.ID, s.vorname, s.nachname
          UNION
          SELECT s.ID, s.vorname, s.nachname, CAST(0 AS int) AS Anwesend, CAST(-1 AS int) AS Verspätungen
          FROM teilnehmer t
          INNER JOIN schueler s
          ON s.ID = t.SID
          LEFT JOIN anwesenheit a
          ON s.ID = a.SID
          LEFT JOIN unterricht u
          ON a.UID = u.ID
          AND u.Kid = :kid
          AND u.Datum <= :datum
          WHERE t.kid = :kid
          AND a.SID IS NULL
          """, nativeQuery = true)
  List<Object[]> findAllTeilnehmerWithAnwesenheit(int kid, LocalDate datum);

  /**
   * Datenbankanfrage, die für die Suche in der Administrationsoberfläche in
   * der Teilnehmertabelle genutzt wird.
   * @param search Sucheingabe
   * @return Teilnehmereinträge der Suche entsprechend
   */
  @Query("""
    SELECT t FROM Teilnehmer t
    WHERE 
        t.kid.kuerzel LIKE %:search% OR
        CAST(t.kid.id AS STRING) LIKE %:search% OR
        CONCAT(CONCAT(t.sid.vorname, " "), t.sid.nachname) LIKE %:search% OR
        CAST(t.sid.id AS string) LIKE %:search%
    """)
  List<Teilnehmer> search(String search);

  /**
   * Datenbankoperation, die alle Teilnehmer eines Kurses löscht.
   * @param kurs Entsprechender Kurs
   */
  @Transactional
  @Modifying
  @Query("DELETE FROM Teilnehmer t WHERE t.kid = :kurs")
  void deleteAllByKid(Kurs kurs);





}