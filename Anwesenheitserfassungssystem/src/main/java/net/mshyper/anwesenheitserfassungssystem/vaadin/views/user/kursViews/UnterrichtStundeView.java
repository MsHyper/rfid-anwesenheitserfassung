package net.mshyper.anwesenheitserfassungssystem.vaadin.views.user.kursViews;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import jakarta.transaction.Transactional;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Unterricht;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.*;
import net.mshyper.anwesenheitserfassungssystem.vaadin.gridData.AnwesenheitGridClass;
import net.mshyper.anwesenheitserfassungssystem.vaadin.gridData.KursSchuelerGridClass;
import net.mshyper.anwesenheitserfassungssystem.vaadin.layout.MainLayout;
import net.mshyper.anwesenheitserfassungssystem.vaadin.security.SecurityService;
import net.mshyper.anwesenheitserfassungssystem.vaadin.views.error.ErrorView;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Weboberfläche, die die Anwesenheit der Schüler in einem einzelnen Unterricht anzeigt.
 * Kann nur vom Kurslehrer aufgerufen werden und ist eine abgeleitete Klasse von {@link AbstractKursView}.
 */
@Route(value = "/unterricht/:unterrichtsId", layout = MainLayout.class)
@PermitAll
public class UnterrichtStundeView extends AbstractKursView<AnwesenheitGridClass>{

    /**
     * Der von der Weboberfläche aufgerufene Unterricht.
     */
    private Unterricht unterricht;

    /**
     * Das Datum des aufgerufenen Unterrichts.
     */
    private H2 date;

    /**
     * Das Repository, um die Unterrichtstabelle der Datenbank abzufragen.
     */
    private final UnterrichtRepository urep;

    /**
     * Ruft den Konstruktor der Elternklasse auf und übergibt die Parameter: securityService trep, arep.
     * Außerdem wird noch urep initialisiert.
     * @param securityService {@link SecurityService} zur Übergabe an den Konstruktor der Elternklasse
     * @param trep {@link TeilnehmerRepository} zur Übergabe an den Konstruktor der Elternklasse
     * @param arep {@link AnwesenheitRepository} zur Übergabe an den Konstruktor der Elternklasse
     * @param urep {@link UnterrichtRepository} zur Abfrage der Unterrichtsdaten
     */
    public UnterrichtStundeView(SecurityService securityService, UnterrichtRepository urep, TeilnehmerRepository trep, AnwesenheitRepository arep) {
        super(securityService, null, trep, arep);
        this.urep = urep;
    }

    /**
     * Deklariert das {@link Grid} Element mit {@link KursSchuelerGridClass} und konfiguriert dessen Spalten.
     */
    @Override
    public void initGrid() {
        this.grid = new Grid<>(AnwesenheitGridClass.class, false);
        this.grid.addColumn(AnwesenheitGridClass::getVorname).setHeader("Vorname").setSortable(true);
        this.grid.addColumn(AnwesenheitGridClass::getNachname).setHeader("Nachname").setSortable(true);
        this.grid.addColumn(AnwesenheitGridClass::getAnwesenheit).setHeader("Anwesenheit").setSortable(true);
        this.grid.addColumn(AnwesenheitGridClass::getVerspaetung).setHeader("Verspätung").setSortable(true);


        this.grid.setSizeFull();
        this.grid.addItemDoubleClickListener(a -> UI.getCurrent().navigate("/kurs/" + kurs.getId() + "/schueler/" + a.getItem().getSid()));
        add(grid);
    }

    /**
     * Ruft die initHeader Methode der Elternklasse auf und fügt den Kurs-Button zu buttons hinzu.
     * Außerdem wird noch die initTeilnehmerAnzahl() Methode aufgerufen.
     */
    @Override
    public void initHeader() {
        super.initHeader();

        date = new H2();
        headline.add(date);

        initTeilnehmerAnzahl();
    }

    /**
     * Lädt die Daten des Kurses und fügt sie in die entsprechenden Elemente der Kopfzeile ein.
     */
    @Override
    protected void loadHeader(){
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        name.setText(kurs.getKuerzel());
        date.setText(unterricht.getDatum().format(dtf)+ " " + unterricht.getUzid().getBeginn().toString() + "-" + unterricht.getUzid().getEnde().toString());
        teilenehmerAnzahl.setText(Integer.toString(trep.countByKid(kurs.getId())));
    }

    /**
     * Befüllt das {@link Grid} Element, indem die Teilnehmertabelle abgefragt wird.
     */
    @Override
    public void loadGrid() {
        List<Object[]> gridData = arep.returnAnwesenheitTabelle(unterricht.getId(), kurs.getId());
        List<AnwesenheitGridClass> gridDataFormatted = AnwesenheitGridClass.createListfromObjects(gridData);
        gridDataFormatted.forEach(u -> System.out.println(u.getNachname()));
        grid.setItems(gridDataFormatted);
        this.grid.getColumns().forEach(col -> col.setAutoWidth(true));
    }

    /**
     * Geänderte Logik im Vergleich zur Elternklasse, um den Kurs zu erhalten und den Nutzer zu authentifizieren.
     * Anstatt krep nach dem Kurs anzufragen, wird stattdessen der entsprechende Unterricht mit urep abgefragt und dessen Kurs genommen.
     * @param event Von Vaadin ausgelöstes {@link BeforeEnterEvent}
     */
    @Override
    @Transactional
    public void beforeEnter(BeforeEnterEvent event) {
        int unterrichtsId = Integer.parseInt(event.getRouteParameters().get("unterrichtsId").get());
        unterricht = urep.findById(unterrichtsId);
        if(unterricht != null){
            kurs = unterricht.getKid();

            if(!securityService.checkViewPermission(kurs)){
                event.forwardTo(ErrorView.class);
            } else {
                titel = kurs.getKuerzel() + " | AES";
                loadHeader();
                loadGrid();
            }
        } else {
            event.rerouteTo(ErrorView.class);
        }

    }
}
