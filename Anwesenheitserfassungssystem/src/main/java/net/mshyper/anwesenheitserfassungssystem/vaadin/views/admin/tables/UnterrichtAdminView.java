package net.mshyper.anwesenheitserfassungssystem.vaadin.views.admin.tables;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Unterricht;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.*;
import net.mshyper.anwesenheitserfassungssystem.vaadin.components.UnterrichtForm;
import net.mshyper.anwesenheitserfassungssystem.vaadin.layout.AdminLayout;
import org.springframework.dao.DataIntegrityViolationException;

/**
 * Eine von {@link TableAdminView} abgeleitete Klasse, die ein Webinterface zum Bearbeiten der Tabelle von {@link Unterricht} erstellt.
 * Kann nur von Administratoren aufgerufen werden.
 */
@Route(value = "/admin/unterricht", layout = AdminLayout.class)
@RolesAllowed("ADMIN")
public class UnterrichtAdminView extends TableAdminView<Unterricht, UnterrichtForm> {

    /**
     * Das Repository, um die Unterrichtstabelle der Datenbank abzufragen.
     */
    private UnterrichtRepository urep;

    /**
     * Der Konstruktor ruft den Konstruktor von {@link TableAdminView} auf
     * und übergibt einen {@link java.util.function.Supplier} zum Erstellen von {@link Unterricht}
     * sowie das Formular {@link UnterrichtForm}.
     * Außerdem wird urep initialisiert und das {@link Grid} befüllt.
     * @param urep {@link UnterrichtRepository} zur Abfrage der Unterrichtsdaten
     * @param lrep {@link LehrerRepository} zur Abfrage der Lehrerdaten
     * @param krep {@link KursRepository} zur Abfrage der Kursdaten
     * @param uzrep {@link UnterrichtszeitRepository} zur Abfrage der Unterrichtszeitdaten
     */
    public UnterrichtAdminView(UnterrichtRepository urep, LehrerRepository lrep, KursRepository krep, UnterrichtszeitRepository uzrep) {
        super(() -> new Unterricht(), new UnterrichtForm(krep.findAll(), lrep.findAll(), uzrep.findAll()));
        this.urep = urep;
        updateGrid();
    }

    /**
     * Initialisiert das {@link Grid} mit {@link Unterricht} und konfiguriert es.
     */
    @Override
    protected void initGrid() {
        grid = new Grid<>(Unterricht.class, false);

        grid.addColumn(Unterricht::getId).setHeader("Id").setSortable(true);;
        grid.addColumn(unterricht -> unterricht.getKid().getKuerzel()).setHeader("Kürzel").setSortable(true);
        grid.addColumn(unterricht -> unterricht.getLid().getKuerzel()).setHeader("Lehrer").setSortable(true);
        grid.addColumn(unterricht -> unterricht.getDatum().toString()).setHeader("Datum").setSortable(true);
        grid.addColumn(Unterricht::getRaumNummer).setHeader("Raumnummer").setSortable(true);
        grid.addColumn(unterricht -> unterricht.getUzid().getId()).setHeader("Uzid").setSortable(true);
        grid.getColumns().forEach(col -> col.setAutoWidth(true));
        grid.setSizeFull();

    }

    /**
     * Diese Methode konfiguriert die Button-Logik für die Instanz von {@link UnterrichtForm}.
     */
    @Override
    protected void configureForm() {
        grid.addItemClickListener(event -> {
           populateForm(event.getItem());
        });

        form.getClose().addClickListener(event -> {
            clearForm();
        });

        form.getSave().addClickListener(event -> {
            try {
                form.getBinder().writeBean(object);
                try {
                    urep.save(object);
                    updateGrid();
                    clearForm();
                    Notification.show("Unterricht erfolgreich gespeichert").addClassName(LumoUtility.TextColor.SUCCESS);
                } catch (DataIntegrityViolationException e){
                    Notification.show("Unterricht kann aufgrund einer Dopplung nicht hinzugefügt werden").addClassName(LumoUtility.TextColor.ERROR);
                }

            } catch (ValidationException e) {
                Notification.show("Bitte gebe gültige Daten ein").addClassName(LumoUtility.TextColor.ERROR);
            }
        });

        form.getDelete().addClickListener(event -> {
            if(this.object.getId() != null){
                urep.delete(this.object);
                updateGrid();
                clearForm();
                Notification.show("Unterricht erfolgreich gelöscht, falls ein passender Eintrag vorhanden war").addClassName(LumoUtility.TextColor.SUCCESS);
            } else {
                Notification.show("Es wurde kein Unterricht ausgewählt").addClassName(LumoUtility.TextColor.ERROR);
            }
        });
    }

    /**
     * Aktualisiert das {@link Grid}, indem die Unterrichtseinträge aus der Datenbank geladen werden.
     * Falls search nicht leer ist, wird nur nach passenden Einträgen gefiltert.
     */
    @Override
    protected void updateGrid() {
        if(search == null || search.isEmpty()){
            grid.setItems(urep.findAll());
        } else {
            grid.setItems(urep.search(search.getValue()));
        }

    }


}
