package net.mshyper.anwesenheitserfassungssystem.database.repositories;

import jakarta.transaction.Transactional;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Kurs;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Unterricht;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA Repository für die Unterrichttabelle.
 */
@Repository
public interface UnterrichtRepository extends JpaRepository<Unterricht, Integer> {
    /**
     * Datenbankanfrage, die alle Unterrichtsstunden zurückgibt,
     * die am angegebenen Datum nach der angegebenen
     * Uhrzeit in einem bestimmten Raum stattfinden.
     * @param date Das entsprechende Datum
     * @param raum Der entsprechende Raum
     * @param time Die Zeit, vor der der Unterricht nicht enden darf
     * @return Alle Unterrichtsentitäten, die den Parametern entsprechen, kann null sein
     */
    @Query("SELECT u FROM Unterricht u LEFT JOIN u.vertretungseintrag v WHERE u.datum = :date AND COALESCE(v.raumNummer, u.raumNummer) = :raum AND COALESCE(v.vertretungsart, '')  NOT IN ('C', 'L') AND u.uzid.ende >= :time ORDER BY u.uzid.ende ASC")
    ArrayList<Unterricht> getByDateAndRoomAndTime(LocalDate date, Integer raum, LocalTime time);

    /**
     * Datenbankanfrage, die die Unterrichtsstunde zurückgibt, die zur angegebenen UZID, im angegebenen Raum, am angegebenen Datum stattfindet.
     * @param date Das entsprechende Datum
     * @param raum Der entsprechende Raum
     * @param uzid Die entsprechende Unterrichtsstuundenid
     * @return Der dementsprechende Unterricht, kann null sein
     */
    @Query("SELECT u FROM Unterricht u WHERE u.datum = :date AND u.raumNummer = :raum AND u.uzid.id = :uzid")
    Unterricht findByDatumAndAndRaumNummerAndUzid(LocalDate date, int raum, int uzid);

    /**
     * Datenbankanfrage, die die Unterrichtsstunde zurückgibt, die zur angegebenen UZID, im angegebenen Raum, am angegebenen Datum stattfindet.
     * (Mit Inbetrachtnahme der Vertretungseinträge)
     * @param date Das entsprechende Datum
     * @param raum Der entsprechende Raum
     * @param uzid Die entsprechende Unterrichtszeit-ID
     * @return Der dementsprechende Unterricht, kann null sein
     */
    @Query("SELECT u FROM Unterricht u LEFT JOIN u.vertretungseintrag v WHERE u.datum = :date AND COALESCE(v.raumNummer, u.raumNummer) = :raum AND COALESCE(v.vertretungsart, '') NOT IN ('C', 'L') AND u.uzid.id = :uzid")
    Unterricht findByDatumAndAndRaumNummerAndUzidVertretungseintrag(LocalDate date, int raum, int uzid);

    /**
     * Gibt den Unterricht mit der entsprechenden ID zurück.
     * @param id Die entsprechend ID
     * @return Der dazugehörende Unterricht, kann null sein
     */
    @Query
    Unterricht findById(int id);

    /**
     * Datenbankoperation, die alle Unterrichtseinträge eines entsprechenden Kurses bis zu einem bestimmten Datum zurückgibt.
     * @param kurs Der entsprechende Kurs
     * @param datum Das Datum, bis wohin die Unterrichteinträge zurückgegeben werden sollen
     * @return Liste an Unterrichtseinträgen, den Eingaben entsprechend, kann null sein
     */
    @Query("SELECT u FROM Unterricht u WHERE u.kid = :kurs AND u.datum <= :datum")
    List<Unterricht> getByKid(Kurs kurs, LocalDate datum);

    /**
     * Datenbankoperation, die alle Unterrichtseinträge zwischen zwei Daten löscht.
     * @param start Datum vor dem nicht gelöscht werden soll
     * @param end Datum, nachdem nicht gelöscht werden soll
     */
    @Query
    @Transactional
    void deleteByDatumBetween(LocalDate start, LocalDate end);

    /**
     * Datenbankabfrage, die den Unterrichtseintrag entsprechend der Kurs-ID, dem Datum und der UZID zurückgibt.
     * @param datum Das entsprechende Datum
     * @param kid Die entsprechend Kurs-ID
     * @param uzid Die entsprechende Unterrichtszeit-ID
     * @return Der dementsprechende Unterricht, kann null sein
     */
    @Query(value = "SELECT u FROM Unterricht u WHERE u.datum = :datum AND u.kid.id = :kid AND u.uzid.id = :uzid")
    Unterricht findByDatumAndKursAndAndUzid(LocalDate datum, int kid, Integer uzid);

    /**
     * Datenbankanfrage, die für die Suche in der Administrationsoberfläche
     * in der Unterrichtstabelle genutzt wird.
     * @param search Sucheingabe
     * @return Unterrichteinträge, der Suche entsprechend
     */
    @Query("""
        SELECT u FROM Unterricht u
        WHERE 
        CAST(u.id AS string) LIKE %:search% OR
        u.kid.kuerzel LIKE %:search% OR
        u.lid.kuerzel LIKE %:search% OR
        Cast(u.uzid.id AS string) LIKE %:search% OR
        CAST(u.datum AS string) LIKE %:search% OR
        CAST(u.raumNummer AS string) LIKE %:search%
    """)
    List<Unterricht> search(String search);

    /**
     * Löscht alle Einträge der Unterrichtstabelle nach der Kurs-ID.
     * @param kid Entsprechende Kurs-ID
     */
    @Transactional
    @Modifying
    @Query(value = "DELETE u FROM unterricht u WHERE kid = :kid", nativeQuery = true)
    void deleteAllByKid(int kid);

    /**
     * Löscht alle Unterrichtseinträge, bei denen kein Schüler anwesend war
     * und die vor einem angegebenen Datum liegen.
     * @param datum Datum bis wann gelöscht werden soll
     */
    @Transactional
    @Modifying
    @Query(value = "DELETE u FROM Unterricht u LEFT JOIN Anwesenheit a ON u.ID = a.UID WHERE a.UID IS NULL AND u.Datum < :datum", nativeQuery = true)
    void deleteAllWhereAnwesenheitIsNull(LocalDate datum);

    /**
     * Löscht alle Unterrichtseinträge, die nach einem angegebenen Datum stattfinden.
     * @param datum Entsprechendes Datum
     */
    @Transactional
    @Modifying
    @Query(value = "DELETE u FROM Unterricht  u WHERE u.Datum > :datum", nativeQuery = true)
    void deleteAllWhereDatumGreaterThan(LocalDate datum);

    /**
     * Datenbankoperation, die die AUTO_INCREMENT Sequenz der Unterrichttabelle wieder auf 1 zurücksetzt.
     */
    @Query(value = "ALTER TABLE unterricht AUTO_INCREMENT = 1", nativeQuery = true)
    @Modifying
    @Transactional
    void resetAutoIncrement();
}