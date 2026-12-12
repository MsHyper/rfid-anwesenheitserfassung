package net.mshyper.anwesenheitserfassungssystem.vaadin.views.admin.tables;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Vertretungseintrag;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.UnterrichtRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.VertretungseintragRepository;
import net.mshyper.anwesenheitserfassungssystem.vaadin.components.VertretungseintragForm;
import net.mshyper.anwesenheitserfassungssystem.vaadin.layout.AdminLayout;
import org.springframework.dao.DataIntegrityViolationException;


import java.time.Instant;

/**
 * Eine von {@link TableAdminView} abgeleitete Klasse, die ein Webinterface zum Bearbeiten der Tabelle von {@link Vertretungseintrag} erstellt.
 * Kann nur von Administratoren aufgerufen werden.
 */
@Route(value = "/admin/vertretungseintrag", layout = AdminLayout.class)
@RolesAllowed("ADMIN")
public class VertretungseintragAdminView extends TableAdminView<Vertretungseintrag, VertretungseintragForm> {

    /**
     * Das Repository, um die Vertretungseintragtabelle der Datenbank abzufragen.
     */
    private final VertretungseintragRepository vrep;

    /**
     * Der Konstruktor ruft den Konstruktor von {@link TableAdminView} auf
     * und übergibt einen {@link java.util.function.Supplier} zum Erstellen von {@link Vertretungseintrag} sowie das Formular {@link VertretungseintragForm}.
     * Außerdem wird vrep initialisiert und das {@link Grid} befüllt.
     * @param vrep {@link VertretungseintragRepository} zur Abfrage der Vertretungseintragdaten
     * @param urep {@link UnterrichtRepository} zur Abfrage der Unterrichtsdaten
     */
    public VertretungseintragAdminView(VertretungseintragRepository vrep, UnterrichtRepository urep) {
        super(() -> new Vertretungseintrag(), new VertretungseintragForm(urep.findAll()));
        this.vrep = vrep;
        updateGrid();
    }

    /**
     * Initialisiert das {@link Grid} mit {@link Vertretungseintrag} und konfiguriert es.
     */
    @Override
    protected void initGrid() {
        grid = new Grid<>(Vertretungseintrag.class, false);
        grid.addColumn(Vertretungseintrag::getVertretungsart).setHeader("Vertretungsart").setSortable(true);
        grid.addColumn(vertretungseintrag -> vertretungseintrag.getUnterricht().getDatum()).setHeader("Datum").setSortable(true);
        grid.addColumn(vertretungseintrag -> vertretungseintrag.getUnterricht().getKid().getKuerzel()).setHeader("Kurs").setSortable(true);
        grid.addColumn(vertretungseintrag -> vertretungseintrag.getUnterricht().getUzid().getId()).setHeader("Stunde").setSortable(true);
        grid.addColumn(Vertretungseintrag::getRaumNummer).setHeader("Raum").setSortable(true);

        grid.getColumns().forEach(col -> col.setAutoWidth(true));
        grid.setSizeFull();
    }

    /**
     * Diese Methode konfiguriert die Button-Logik für die Instanz von {@link VertretungseintragForm}.
     */
    @Override
    protected void configureForm(){
        grid.addItemClickListener(event -> {
            populateForm(event.getItem());
            form.disableUnterricht();
        });

        form.getClose().addClickListener(event -> {
            clearForm();
        });

        form.getSave().addClickListener(event -> {
            try {
                form.getBinder().writeBean(this.object);
                try {

                    this.object.setBearbeitungszeit(Instant.now());

                    vrep.save(object);
                    clearForm();
                    updateGrid();
                    Notification.show("Vertretungseintrag erfolgreich gespeichert").addClassName(LumoUtility.TextColor.SUCCESS);
                } catch (DataIntegrityViolationException e){
                    Notification.show("Bitte geben die Daten vollständig an");
                }

            } catch (ValidationException e) {
                Notification.show("Bitte gebe gültige Daten ein").addClassName(LumoUtility.TextColor.ERROR);
            }
        });

        form.getDelete().addClickListener(event -> {
            if(this.object.getUnterricht() != null){
                vrep.delete(this.object);
                updateGrid();
                clearForm();
                Notification.show("Vertretungseintrag erfolgreich gelöscht, falls ein passender Eintrag vorhanden war").addClassName(LumoUtility.TextColor.SUCCESS);

            } else {
                Notification.show("Bitte gebe einen gültige Unterricht an").addClassName(LumoUtility.TextColor.ERROR);
            }
        });
    }

    /**
     * Aktualisiert das {@link Grid}, indem die Vertretungseinträge aus der Datenbank geladen werden.
     * Falls search nicht leer ist, wird nur nach passenden Einträgen gefiltert.
     */
    @Override
    protected void updateGrid() {
        if(search == null || search.isEmpty()){
            grid.setItems(vrep.findAll());
        } else {
            grid.setItems(vrep.search(search.getValue()));
        }
    }

    /**
     * Leert das {@link Grid} Objekt und aktiviert das Unterrichtfeld.
     */
    @Override
    protected void clearForm(){
        super.clearForm();
        form.enableUnterricht();
    }
    
}
