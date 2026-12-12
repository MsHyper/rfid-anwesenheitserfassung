package net.mshyper.anwesenheitserfassungssystem.vaadin.views.user.kursViews;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.*;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.PermitAll;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Unterricht;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.AnwesenheitRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.KursRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.TeilnehmerRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.UnterrichtRepository;
import net.mshyper.anwesenheitserfassungssystem.vaadin.layout.MainLayout;
import net.mshyper.anwesenheitserfassungssystem.vaadin.security.SecurityService;

import java.time.LocalDate;
import java.util.List;

/**
 * Weboberfläche für einen Kurs zum Ansehen der verschiedenen Unterrichtsstunden.
 * Kann nur vom Kurslehrer aufgerufen werden und ist eine abgeleitete Klasse von {@link AbstractKursView}.
 */
@Route(value = "/kurs/:kid", layout = MainLayout.class)
@PermitAll
public class KursView extends AbstractKursView<Unterricht> {

    /**
     * Button zum wechsel auf {@link SchuelerView}.
     */
    private Button schuelerButton;

    /**
     * Das Repository, um die Unterrichtstabelle der Datenbank abzufragen.
     */
    private final UnterrichtRepository urep;

    /**
     * Ruft den Konstruktor der Elternklasse auf und übergibt die Parameter: securityService, krep, trep, arep.
     * Außerdem wird noch urep initialisiert.
     * @param krep {@link KursRepository} zur Übergabe an den Konstruktor der Elternklasse
     * @param securityService {@link SecurityService} zur Übergabe an den Konstruktor der Elternklasse
     * @param trep {@link TeilnehmerRepository} zur Übergabe an den Konstruktor der Elternklasse
     * @param arep {@link AnwesenheitRepository} zur Übergabe an den Konstruktor der Elternklasse
     * @param urep {@link UnterrichtRepository} zur Abfrage der Unterrichtsdaten
     */
    public KursView(KursRepository krep, SecurityService securityService, TeilnehmerRepository trep, AnwesenheitRepository arep, UnterrichtRepository urep) {
        super(securityService, krep, trep, arep);
        this.urep = urep;
    }

    /**
     * Deklariert das {@link Grid} Element mit {@link Unterricht} und konfiguriert dessen Spalten.
     */
    @Override
    protected void initGrid() {
        this.grid = new Grid<>(Unterricht.class, false);

        this.grid.addColumn(Unterricht::getDatum).setHeader("Datum").setSortable(true);
        this.grid.addColumn(unterricht -> unterricht.getLid().getKuerzel()).setHeader("Lehrer").setSortable(true);
        this.grid.addColumn(unterricht -> arep.countByUid(unterricht.getId())).setHeader("Anwesende Schüler").setSortable(true);
        this.grid.addColumn(unterricht -> (trep.countByKid(this.kurs.getId()) - arep.countByUid(unterricht.getId()))).setHeader("Fehlende Schüler").setSortable(true);

        this.grid.getColumns().forEach(col -> col.setAutoWidth(true));
        this.grid.setSizeFull();

        this.grid.addItemDoubleClickListener(unterrichtItemDoubleClickEvent -> UI.getCurrent().navigate("/unterricht/"  + unterrichtItemDoubleClickEvent.getItem().getId()) );
        add(grid);
    }

    /**
     * Ruft die initHeader Methode der Elternklasse auf und fügt den Schüler-Button zu buttons hinzu.
     * Außerdem wird noch die initTeilnehmerAnzahl() Methode aufgerufen.
     */
    @Override
    public void initHeader() {
        super.initHeader();

        schuelerButton = new Button("Schüleransicht");
        buttons.add(schuelerButton);

        initTeilnehmerAnzahl();
    }

    /**
     * Lädt die Daten des Kurses und fügt sie in die entsprechenden Elemente der Kopfzeile ein.
     */
    @Override
    protected void loadHeader(){
        schuelerButton.addClickListener(buttonClickEvent -> {
                    UI.getCurrent().navigate("/kurs/" + kurs.getId() + "/schueler");
                }
        );
        teilenehmerAnzahl.setText(Integer.toString(trep.countByKid(kurs.getId())));
        name.setText(kurs.getKuerzel());
    }

    /**
     * Befüllt das {@link Grid} Element, indem die Unterrichtstabelle abgefragt wird.
     */
    @Override
    protected void loadGrid() {
        List<Unterricht> unterrichtKurs = urep.getByKid(this.kurs, LocalDate.now());
        grid.setItems(unterrichtKurs);
    }
}
