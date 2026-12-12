package net.mshyper.anwesenheitserfassungssystem.vaadin.views.admin.tables;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Rfid;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Schueler;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.RfidRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.SchuelerRepository;
import net.mshyper.anwesenheitserfassungssystem.vaadin.components.SchuelerForm;
import net.mshyper.anwesenheitserfassungssystem.vaadin.layout.AdminLayout;

import org.springframework.dao.DataIntegrityViolationException;

/**
 * Eine von {@link TableAdminView} abgeleitete Klasse, die ein Webinterface zum Bearbeiten der Tabelle von {@link Schueler} erstellt.
 * Kann nur von Administratoren aufgerufen werden.
 */
@Route(value = "/admin/schueler", layout = AdminLayout.class)
@RolesAllowed("ADMIN")
public class SchuelerAdminView extends TableAdminView< Schueler, SchuelerForm> {

    /**
     * Das Repository, um die Schülertabelle der Datenbank abzufragen.
     */
    private final SchuelerRepository srep;

    /**
     * Der Konstruktor ruft den Konstruktor von {@link TableAdminView} auf
     * und übergibt einen {@link java.util.function.Supplier} zum Erstellen von {@link Schueler}
     * sowie das Formular {@link SchuelerRepository}.
     * Außerdem wird srep initialisiert und das {@link Grid} befüllt.
     * @param srep {@link SchuelerRepository} zur Abfrage der Schülerdaten
     * @param rrep {@link RfidRepository} zur Abfrage der RFID-Daten
     */
    public SchuelerAdminView(SchuelerRepository srep, RfidRepository rrep) {
        super(() -> new Schueler(), new SchuelerForm(rrep.findAllUnused()));
        this.srep = srep;
        updateGrid();
    }

    /**
     * Initialisiert das {@link Grid} mit {@link Schueler} und konfiguriert es.
     */
    @Override
    protected void initGrid() {
        grid = new Grid<>(Schueler.class, false);
        grid.setColumns("id", "vorname", "nachname", "untisname");
        grid.getColumns().get(0).setHeader("Id");
        grid.getColumns().get(1).setHeader("Vorname");
        grid.getColumns().get(2).setHeader("Nachname");
        grid.getColumns().get(3).setHeader("Untisname");

        grid.addColumn(object1 -> {
            Rfid rfid;
            rfid = object1.getRfid();
            if(rfid == null) {
                return  "";
            }
            return rfid.getRfid();

        }).setHeader("Rfid").setSortable(true);;

        grid.getColumns().forEach(col -> col.setAutoWidth(true));
        grid.setSizeFull();

    }

    /**
     * Diese Methode konfiguriert die Button-Logik für die Instanz von {@link SchuelerRepository}.
     */
    @Override
    protected void configureForm(){
        grid.addItemClickListener(event -> {populateForm(event.getItem());});


        form.getClose().addClickListener(event -> {
            clearForm();
        });

        form.getSave().addClickListener(event -> {
            try {
                form.getBinder().writeBean(this.object);
                try {
                    srep.save(this.object);
                    updateGrid();
                    clearForm();
                    Notification.show("Schüler erfolgreich gespeichert").addClassName(LumoUtility.TextColor.SUCCESS);
                }catch (DataIntegrityViolationException e){
                    Notification.show("Doppelter Eintrag").addClassName(LumoUtility.TextColor.ERROR);
                }

            } catch (ValidationException e) {
                Notification.show("Bitte gebe gültige Daten ein").addClassName(LumoUtility.TextColor.ERROR);
            }
        });

        form.getDelete().addClickListener(event -> {
            if(this.object.getId() != null){
                srep.delete(this.object);
                updateGrid();
                clearForm();
                Notification.show("Schüler erfolgreich gelöscht, falls ein passender Eintrag vorhanden war").addClassName(LumoUtility.TextColor.SUCCESS);
            } else {
                Notification.show("Es wurde kein Schüler ausgewählt").addClassName(LumoUtility.TextColor.ERROR);
            }

        });

    }

    /**
     * Aktualisiert das {@link Grid}, indem die Schülereinträge aus der Datenbank geladen werden.
     * Falls search nicht leer ist, wird nur nach passenden Einträgen gefiltert.
     */
    @Override
    protected void updateGrid() {
        if(search == null || search.isEmpty()){
            grid.setItems(srep.findAll());
        } else {
            grid.setItems(srep.search(search.getValue()));
        }

    }


}
