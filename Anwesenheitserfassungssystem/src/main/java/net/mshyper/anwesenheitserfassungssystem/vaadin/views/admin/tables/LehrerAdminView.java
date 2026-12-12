package net.mshyper.anwesenheitserfassungssystem.vaadin.views.admin.tables;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Lehrer;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Rfid;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.*;
import net.mshyper.anwesenheitserfassungssystem.vaadin.components.LehrerForm;
import net.mshyper.anwesenheitserfassungssystem.vaadin.layout.AdminLayout;
import net.mshyper.anwesenheitserfassungssystem.vaadin.security.SecurityService;
import org.springframework.dao.DataIntegrityViolationException;

/**
 * Eine von {@link TableAdminView} abgeleitete Klasse, die ein Webinterface zum Bearbeiten der Tabelle von {@link Rfid} erstellt.
 * Kann nur von Administratoren aufgerufen werden.
 */
@Route(value = "/admin/lehrer", layout = AdminLayout.class)
@RolesAllowed("ADMIN")
public class LehrerAdminView extends TableAdminView<Lehrer, LehrerForm> {

    /**
     * Das Repository, um die Lehrertabelle der Datenbank abzufragen.
     */
    private LehrerRepository lrep;

    /**
     * Der von Spring gemanagte Security-Service.
     */
    private SecurityService securityService;

    /**
     * Der Konstruktor ruft den Konstruktor von {@link TableAdminView} auf
     * und übergibt einen {@link java.util.function.Supplier} zum Erstellen von {@link Lehrer}
     * sowie das Formular {@link LehrerForm}.
     * Außerdem wird lrep und securityService initialisiert sowie das {@link Grid} befüllt.
     * @param lrep {@link LehrerRepository} zur Abfrage der Lehrerdaten
     * @param rrep {@link RfidRepository} zur Abfrage der RFID-Daten
     * @param securityService {@link SecurityService} zur Generierung von Passwörtern
     */
    public LehrerAdminView(LehrerRepository lrep, RfidRepository rrep, SecurityService securityService) {
        super(() -> new Lehrer(), new LehrerForm(rrep.findAllUnused()));
        this.lrep = lrep;
        this.securityService = securityService;
        updateGrid();
    }

    /**
     * Initialisiert das {@link Grid} mit {@link Lehrer} und konfiguriert es.
     */
    @Override
    protected void initGrid() {
        grid = new Grid<>(Lehrer.class);
        grid.setColumns("id", "vorname", "nachname", "kuerzel", "admin");
        grid.getColumns().get(0).setHeader("Id");
        grid.getColumns().get(3).setHeader("Kürzel");
        grid.addColumn(lehrer1 -> {
            Rfid rfid;
            rfid = lehrer1.getRfid();
            if(rfid == null) {
                return  "";
            }
            return rfid.getRfid();

        }).setHeader("Rfid").setSortable(true);
        grid.getColumns().forEach(col -> col.setAutoWidth(true));
        grid.setSizeFull();
    }

    /**
     * Diese Methode konfiguriert die Button-Logik für die Instanz von {@link LehrerForm}.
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
                form.getBinder().writeBean(this.object);
                if(form.getPassword().getValue() != "") {
                    String passwordHash = securityService.hashPassword(form.getPassword().getValue());
                    object.setPasswordHash(passwordHash);
                    form.getPassword().clear();
                }
                try {
                    lrep.save(object);
                    updateGrid();
                    clearForm();
                    Notification.show("Lehrer wurde erfolgreich gespeichert").addClassName(LumoUtility.TextColor.SUCCESS);
                } catch (DataIntegrityViolationException e) {
                    Notification.show("Doppelter Eintrag").addClassName(LumoUtility.TextColor.ERROR);
                }


            } catch (ValidationException e) {
                Notification.show("Bitte gebe gültige Daten ein").addClassName(LumoUtility.TextColor.ERROR);
            }
        });

        form.getDelete().addClickListener(event -> {
            if(this.object.getId() != null) {
                try {
                    lrep.delete(this.object);
                    updateGrid();
                    clearForm();
                    Notification.show("Lehrer erfolgreich gelöscht, falls ein passender Eintrag vorhanden war").addClassName(LumoUtility.TextColor.SUCCESS);
                } catch (DataIntegrityViolationException e){
                    Notification.show("Der Lehrer hat noch eine Verknüpfung mit einem Kurs oder Unterricht").addClassName(LumoUtility.TextColor.ERROR);
                }
            } else {
                Notification.show("Es wurde kein Lehrer  ausgewählt").addClassName(LumoUtility.TextColor.ERROR);
            }
        });

    }

    /**
     * Aktualisiert das {@link Grid}, indem die Lehrereinträge aus der Datenbank geladen werden.
     * Falls search nicht leer ist, wird nur nach passenden Einträgen gefiltert.
     */
    @Override
    protected void updateGrid() {
        if(search == null || search.isEmpty()){
            grid.setItems(lrep.findAll());
        } else {
            grid.setItems(lrep.search(search.getValue()));
        }
    }

}
