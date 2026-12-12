package net.mshyper.anwesenheitserfassungssystem.vaadin.views.admin.tables;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Unterrichtszeit;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.UnterrichtszeitRepository;
import net.mshyper.anwesenheitserfassungssystem.vaadin.components.UnterrichtszeitForm;
import net.mshyper.anwesenheitserfassungssystem.vaadin.layout.AdminLayout;
import org.springframework.dao.DataIntegrityViolationException;

/**
 * Eine von {@link TableAdminView} abgeleitete Klasse, die ein Webinterface zum Bearbeiten der Tabelle von {@link Unterrichtszeit} erstellt.
 * Kann nur von Administratoren aufgerufen werden.
 */
@Route(value = "/admin/unterrichtszeit", layout = AdminLayout.class)
@RolesAllowed("ADMIN")
public class UnterrichtszeitenAdminView extends TableAdminView<Unterrichtszeit, UnterrichtszeitForm> {

    /**
     * Das Repository, um die Unterrichtszeittabelle der Datenbank abzufragen.
     */
    private UnterrichtszeitRepository uzrep;

    /**
     * Der Konstruktor ruft den Konstruktor von {@link TableAdminView} auf
     * und übergibt einen {@link java.util.function.Supplier} zum Erstellen von {@link Unterrichtszeit} Objekten
     * sowie das Formular {@link UnterrichtszeitForm}.
     * Außerdem wird uzrep initialisiert und das {@link Grid} befüllt.
     * @param uzrep {@link UnterrichtszeitRepository} zur Abfrage der Unterrichtsdaten
     */
    public UnterrichtszeitenAdminView(UnterrichtszeitRepository uzrep) {
        super(() -> new Unterrichtszeit(), new UnterrichtszeitForm());
        this.uzrep = uzrep;
        updateGrid();
    }

    /**
     * Initialisiert das {@link Grid} mit {@link Unterrichtszeit} und konfiguriert es.
     */
    @Override
    protected void initGrid() {
        grid = new Grid<>(Unterrichtszeit.class);
        grid.setColumns("id", "beginn", "ende");
        grid.getColumns().get(0).setHeader("Id");
        grid.getColumns().get(1).setHeader("Beginn");
        grid.getColumns().get(2).setHeader("Ende");
        grid.getColumns().forEach(col -> col.setAutoWidth(true));
        grid.setSizeFull();
    }

    /**
     * Aktualisiert das {@link Grid},indem die Unterrichtszeiten aus der Datenbank geladen werden.
     * Falls search nicht leer ist, wird nur nach passenden Einträgen gefiltert.
     */
    @Override
    protected void updateGrid() {
        if(search == null || search.isEmpty()){
            grid.setItems(uzrep.findAll());
        } else {
            grid.setItems(uzrep.search(search.getValue()));
        }

    }

    /**
     * Diese Methode konfiguriert die Button-Logik für die Instanz von {@link UnterrichtszeitForm}.
     */
    @Override
    protected void configureForm() {
        grid.addItemClickListener(event -> {
            populateForm(event.getItem());
            form.disableId();
        });

        form.getClose().addClickListener(event -> {
            clearForm();
        });

        form.getSave().addClickListener(event -> {
            try {
                form.getBinder().writeBean(this.object);
                uzrep.save(object);
                updateGrid();
                clearForm();
                Notification.show("Unterrichtsstunde wurde erfolgreich gespeichert").addClassName(LumoUtility.TextColor.SUCCESS);

            } catch (ValidationException e) {
                Notification.show("Bitte gebe gültige Daten ein").addClassName(LumoUtility.TextColor.ERROR);
            }
        });

        form.getDelete().addClickListener(event -> {
            if(this.object.getId() != null) {
                try{
                    uzrep.delete(this.object);
                    updateGrid();
                    clearForm();
                    Notification.show("Unterrichtszeit erfolgreich gelöscht, falls ein passender Eintrag vorhanden war").addClassName(LumoUtility.TextColor.SUCCESS);
                }catch(DataIntegrityViolationException e){
                    Notification.show("Kein Unterricht darf diese Unterrichtszeit nutzen").addClassName(LumoUtility.TextColor.ERROR);
                }

            } else {
                Notification.show("Es wurde kein RFID ausgewählt").addClassName(LumoUtility.TextColor.ERROR);
            }
        });


    }

    /**
     * Leert das {@link Grid} Objekt und aktiviert das ID-Textfeld.
     */
    @Override
    protected void clearForm(){
        super.clearForm();
        form.enableId();
    }
    
}
