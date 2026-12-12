package net.mshyper.anwesenheitserfassungssystem.vaadin.views.user.kursViews;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Schueler;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.AnwesenheitRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.KursRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.SchuelerRepository;
import net.mshyper.anwesenheitserfassungssystem.vaadin.gridData.SchuelerGridClass;
import net.mshyper.anwesenheitserfassungssystem.vaadin.layout.MainLayout;
import net.mshyper.anwesenheitserfassungssystem.vaadin.security.SecurityService;
import net.mshyper.anwesenheitserfassungssystem.vaadin.views.error.ErrorView;

import java.time.LocalDate;
import java.util.List;


/**
 * Weboberfläche, die die Anwesenheit eines Schülers in einem Kurs anzeigt.
 * Kann nur vom Kurslehrer aufgerufen werden und ist eine abgeleitete Klasse von {@link AbstractKursView}.
 */
@Route(value = "/kurs/:kid/schueler/:sid", layout = MainLayout.class)
@PermitAll
public class SchuelerView extends AbstractKursView<SchuelerGridClass>{

    /**
     * Der von der Weboberfläche aufgerufene Schüler.
     */
    private Schueler schueler;

    /**
     * {@link H2} Element zum Anzeigen des Schülernamens.
     */
    private H2 schuelerName;

    /**
     * Das Repository, um die Schülertabelle der Datenbank abzufragen.
     */
    private final SchuelerRepository srep;

    /**
     * Ruft den Konstruktor der Elternklasse auf und übergibt die Parameter: securityService, krep, arep.
     * Außerdem wird noch srep initialisiert.
     * @param securityService {@link SecurityService} zur Übergabe an den Konstruktor der Elternklasse
     * @param krep {@link KursRepository} zur Übergabe an den Konstruktor der Elternklasse
     * @param srep {@link SchuelerRepository} zur Abfrage der Schülerdaten
     * @param arep {@link AnwesenheitRepository} zur Übergabe an den Konstruktor der Elternklasse
     */
    public SchuelerView(SecurityService securityService, KursRepository krep, SchuelerRepository srep, AnwesenheitRepository arep) {
        super(securityService, krep, null, arep);
        this.srep = srep;
    }

    /**
     * Deklariert das {@link Grid} Element mit {@link SchuelerGridClass} und konfiguriert dessen Spalten.
     */
    @Override
    public void initGrid(){
        this.grid = new Grid<>(SchuelerGridClass.class, false);
        this.grid.addColumn(SchuelerGridClass::getDatum).setHeader("Datum").setSortable(true);
        this.grid.addColumn(SchuelerGridClass::getAnwesenheit).setHeader("Anwesenheit").setSortable(true);
        this.grid.addColumn(SchuelerGridClass::getVerspaetung).setHeader("Verspätung").setSortable(true);

        this.grid.getColumns().forEach(col -> col.setAutoWidth(true));
        this.grid.setSizeFull();

        this.grid.addItemDoubleClickListener(sGridItem -> UI.getCurrent().navigate("/unterricht/" + sGridItem.getItem().getUid()));
        add(grid);
    }

    /**
     * Ruft die initHeader Methode der Elternklasse auf und fügt den Schülernamen zu headline hinzu.
     */
    @Override
    public void initHeader(){
        super.initHeader();

        schuelerName = new H2();
        headline.add(schuelerName);

    }

    /**
     * Lädt die Daten des Schülers und des Kurses und fügt sie in die entsprechenden Elemente der Kopfzeile ein.
     */
    @Override
    public void loadHeader(){
        name.setText(kurs.getKuerzel());
        schuelerName.setText(schueler.getVorname() + " " + schueler.getNachname());
    }

    /**
     * Befüllt das {@link Grid} Element, indem die Anwesenheitstabelle abgefragt wird.
     */
    @Override
    public void loadGrid() {
        List<Object[]> gridData = arep.returnAnwesenheitTabelleOfSchueler(kurs.getId(), schueler.getId(), LocalDate.now());
        List<SchuelerGridClass> gridDataFormatted = SchuelerGridClass.returnSchulerGridListByObjectList(gridData);
        grid.setItems(gridDataFormatted);
    }

    /**
     * Zusätzlich zur beforeEnter Methode der Basisklasse werden noch die Daten des entsprechenden Schülers geladen und überprüft, ob dieser existiert.
     * @param event Von Vaadin ausgelöstes {@link BeforeEnterEvent}
     */
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        int sid = Integer.valueOf(event.getRouteParameters().get("sid").get());

        schueler = srep.findById(sid);
        if(schueler != null){
            super.beforeEnter(event);
        } else {
            event.rerouteTo(ErrorView.class);
        }
    }
}
