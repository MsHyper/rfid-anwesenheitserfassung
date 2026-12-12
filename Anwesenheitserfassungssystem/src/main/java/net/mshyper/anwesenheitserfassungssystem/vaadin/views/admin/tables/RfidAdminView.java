package net.mshyper.anwesenheitserfassungssystem.vaadin.views.admin.tables;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Rfid;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.RfidRepository;
import net.mshyper.anwesenheitserfassungssystem.vaadin.components.RFIDForm;
import net.mshyper.anwesenheitserfassungssystem.vaadin.layout.AdminLayout;
import org.springframework.dao.DataIntegrityViolationException;

/**
 * Eine von {@link TableAdminView} abgeleitete Klasse, die ein Webinterface zum Bearbeiten der Tabelle von {@link Rfid} erstellt.
 * Kann nur von Administratoren aufgerufen werden.
 */
@RolesAllowed("ADMIN")
@Route(value = "/admin/rfid", layout = AdminLayout.class)
public class RfidAdminView extends TableAdminView<Rfid, RFIDForm> {

    /**
     * Das Repository, um die Rfid-Tabelle der Datenbank abzufragen.
     */
    private final RfidRepository rrep;

    /**
     * Der Konstruktor ruft den Konstruktor von {@link TableAdminView} auf
     * und übergibt einen {@link java.util.function.Supplier} zum Erstellen von {@link Rfid} sowie das Formular {@link RFIDForm}.
     * Außerdem wird rrep initialisiert und das {@link Grid} befüllt.
     * @param rrep {@link RfidRepository} zur Abfrage der RFID-Einträge
     */
    public RfidAdminView(RfidRepository rrep) {
        super(() -> new Rfid(), new RFIDForm());
        this.rrep = rrep;
        updateGrid();

    }

    /**
     * Initialisiert das {@link Grid} mit {@link Rfid} und konfiguriert es.
     */
    @Override
    protected void initGrid() {
        grid = new Grid<>(Rfid.class);

        grid.getColumns().forEach(col -> col.setAutoWidth(true));
        grid.setSizeFull();

    }

    /**
     * Diese Methode konfiguriert die Button-Logik für die Instanz von {@link RFIDForm}.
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
                if(this.object == null){
                    this.object = new Rfid();
                }
                form.getBinder().writeBean(object);
                try {
                    rrep.save(object);

                    updateGrid();
                    clearForm();
                    Notification.show("RFID erfolgreich gespeichert").addClassName(LumoUtility.TextColor.SUCCESS);
                } catch (DataIntegrityViolationException e){
                    Notification.show("RFID schon vorhanden").addClassName(LumoUtility.TextColor.ERROR);
                }

            } catch (ValidationException e) {
                Notification.show("Bitte gebe gültige Daten ein").addClassName(LumoUtility.TextColor.ERROR);
            }
        });

        form.getDelete().addClickListener(event -> {
            if(this.object.getId() != null){
                try {
                    rrep.delete(this.object);
                    updateGrid();
                    clearForm();
                    Notification.show("RFID erfolgreich gelöscht, falls ein passender Eintrag vorhanden war").addClassName(LumoUtility.TextColor.SUCCESS);
                } catch (DataIntegrityViolationException e){
                    Notification.show("Kein Schüler oder Lehrer darf diese RFID nutzen").addClassName(LumoUtility.TextColor.ERROR);
                }

            } else {
                Notification.show("Es wurde kein RFID ausgewählt").addClassName(LumoUtility.TextColor.ERROR);
            }
        });
    }

    /**
     * Aktualisiert das {@link Grid}, indem die Rfid-Einträge aus der Datenbank geladen werden.
     * Falls search nicht leer ist, wird nur nach passenden Einträgen gefiltert.
     */
    @Override
    protected void updateGrid() {
        if(search == null || search.isEmpty()){
            grid.setItems(rrep.findAll());
        } else {
            grid.setItems(rrep.search(search.getValue()));
        }

    }

}
