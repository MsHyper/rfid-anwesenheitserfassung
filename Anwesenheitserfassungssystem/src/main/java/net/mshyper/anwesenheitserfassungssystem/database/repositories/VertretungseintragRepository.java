package net.mshyper.anwesenheitserfassungssystem.database.repositories;

import jakarta.transaction.Transactional;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Vertretungseintrag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;
/**
 * JPA Repository für die Vertretungseintragtabelle.
 */
public interface VertretungseintragRepository extends JpaRepository<Vertretungseintrag, Integer> {

    /**
     * Sucht alle Vertretungseinträge, die mit einem Unterricht verknüpft sind, der
     * vor einem angegebenen Datum stattfindet.
     * @param datum Das Datum vor dem Unterricht stattfinden muss
     * @return Die entsprechenden Vertretungseinträge
     */
    @Query("SELECT v FROM Vertretungseintrag v WHERE v.unterricht.datum < :datum")
    LinkedList<Vertretungseintrag> findAllByDatumIsBefore(LocalDate datum);

    /**
     * Sucht nach allen Vertretungseinträgen, die eine Bearbeitungszeit vor der angegebenen Bearbeitungszeit haben.
     * @param bearbeitungszeit Die Bearbeitungszeit, vor der die Einträge liegen müssen
     * @return Alle Vertretungeinträge, die vor der angegebenen Bearbeitungszeit sind
     */
    @Query("SELECT v FROM Vertretungseintrag v WHERE v.bearbeitungszeit < :bearbeitungszeit")
    LinkedList<Vertretungseintrag> findAllBeforeBearbeitungsdate(Instant bearbeitungszeit);


    /**
     * Datenbankanfrage, die für die Suche in der Administrationsoberfläche in der Vertretungseintragtabelle genutzt wird.
     * @param search Sucheingabe
     * @return Vertretungseinträge der Suche entsprechend
     */
    @Query( """
        SELECT v FROM Vertretungseintrag v
        WHERE v.unterricht.kid.kuerzel LIKE %:search% OR
        CAST(v.unterricht.uzid.id AS string) LIKE %:search% OR
        CAST(v.unterricht.datum AS string) LIKE %:search% OR
        CAST(v.raumNummer AS string) LIKE %:search% OR
        v.vertretungsart LIKE %:search% 
    """)
   List<Vertretungseintrag> search(String search);

    /**
     * Datenbankoperation, die alle Vertretungseinträge mit einem Unterricht vor einem angegebenen Datum löscht.
     * @param datum Datum, vor dem die Vertretungseinträge gelöscht werden
     */
    @Transactional
    @Modifying
    @Query("DELETE FROM Vertretungseintrag v WHERE v.unterricht.datum < :datum")
    void deleteAllByDate(LocalDate datum);

}