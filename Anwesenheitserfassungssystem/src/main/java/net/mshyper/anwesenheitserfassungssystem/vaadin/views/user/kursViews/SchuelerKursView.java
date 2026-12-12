package net.mshyper.anwesenheitserfassungssystem.vaadin.views.user.kursViews;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.router.*;
import jakarta.annotation.security.PermitAll;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.KursRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.TeilnehmerRepository;
import net.mshyper.anwesenheitserfassungssystem.vaadin.gridData.KursSchuelerGridClass;
import net.mshyper.anwesenheitserfassungssystem.vaadin.layout.MainLayout;
import net.mshyper.anwesenheitserfassungssystem.vaadin.security.SecurityService;
import java.time.LocalDate;
import java.util.List;

/**
 * Weboberfläche, die alle Schüler eines Kurses anzeigt.
 * Kann nur vom Kurslehrer aufgerufen werden und ist eine abgeleitete Klasse von {@link AbstractKursView}.
 */
@Route(value = "/kurs/:kid/schueler", layout = MainLayout.class)
@PermitAll
public class SchuelerKursView extends AbstractKursView<KursSchuelerGridClass>{

    /**
     * Button zum wechsel auf {@link SchuelerView}.
     */
    public Button kursButton;

    /**
     * Ruft den Konstruktor der Elternklasse auf und übergibt die Parameter: securityService, krep, trep.
     * @param securityService {@link SecurityService} zur Übergabe an den Konstruktor der Elternklasse
     * @param krep {@link KursRepository} zur Übergabe an den Konstruktor der Elternklasse
     * @param trep {@link TeilnehmerRepository} zur Übergabe an den Konstruktor der Elternklasse
     */
    public SchuelerKursView(SecurityService securityService, KursRepository krep, TeilnehmerRepository trep) {
        super(securityService, krep, trep, null);
    }

    /**
     * Deklariert das {@link Grid} Element mit {@link KursSchuelerGridClass} und konfiguriert dessen Spalten.
     */
    @Override
    public void initGrid() {
        this.grid = new Grid<>(KursSchuelerGridClass.class, false);

        this.grid.addColumn(KursSchuelerGridClass::getVorname).setHeader("Vorname").setSortable(true);
        this.grid.addColumn(KursSchuelerGridClass::getNachname).setHeader("Nachname").setSortable(true);
        this.grid.addColumn(KursSchuelerGridClass::getAnwesenheit).setHeader("Anzahl der Anwesenden").setSortable(true);
        this.grid.addColumn(KursSchuelerGridClass::getVerspaetungen).setHeader("Verspätungen").setSortable(true);

        this.grid.getColumns().forEach(col -> col.setAutoWidth(true));
        this.grid.setSizeFull();
        this.grid.addItemDoubleClickListener(k -> UI.getCurrent().navigate("/kurs/" + kurs.getId() + "/schueler/" + k.getItem().getSid()));
    }

    /**
     * Ruft die initHeader Methode der Elternklasse auf und fügt den Kurs-Button zu buttons hinzu.
     * Außerdem wird noch die initTeilnehmerAnzahl() Methode aufgerufen.
     */
    @Override
    public void initHeader() {
        super.initHeader();

        kursButton = new Button("Unterrichtsstunden");
        buttons.add(kursButton);

        H2 schueler = new H2("Schüler");
        headline.add(schueler);

        initTeilnehmerAnzahl();
    }

    /**
     * Lädt die Daten des Kurses und fügt sie in die entsprechenden Elemente der Kopfzeile ein.
     */
    @Override
    protected void loadHeader(){
        kursButton.addClickListener(buttonClickEvent -> {
                    UI.getCurrent().navigate("/kurs/" + kurs.getId());
                }
        );
        name.setText(kurs.getKuerzel());
        teilenehmerAnzahl.setText(Integer.toString(trep.countByKid(kurs.getId())));
    }

    /**
     * Befüllt das {@link Grid} Element, indem die Teilnehmertabelle abgefragt wird.
     */
    @Override
    public void loadGrid() {
        List<Object[]> gridData = trep.findAllTeilnehmerWithAnwesenheit(kurs.getId(), LocalDate.now());
        List<KursSchuelerGridClass> girdDataFormatted = KursSchuelerGridClass.returnKursSchuelerGridByObjects(gridData);
        this.grid.setItems(girdDataFormatted);
        add(this.grid);
    }
}
