package net.mshyper.anwesenheitserfassungssystem.vaadin.views.admin.tables;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Kurs;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.KursRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.LehrerRepository;
import net.mshyper.anwesenheitserfassungssystem.vaadin.components.KursForm;
import net.mshyper.anwesenheitserfassungssystem.vaadin.layout.AdminLayout;

/**
 * Eine von {@link TableAdminView} abgeleitete Klasse, die ein Webinterface zum Bearbeiten der Tabelle von {@link Kurs} erstellt.
 * Kann nur von Administratoren aufgerufen werden.
 */
@Route(value = "/admin/kurse", layout = AdminLayout.class)
@RolesAllowed("ADMIN")
public class KurseAdminView extends TableAdminView<Kurs, KursForm> {

    /**
     * Das Repository, um die Kurstabelle der Datenbank abzufragen.
     */
    private final KursRepository krep;

    /**
     * Der Konstruktor ruft den Konstruktor von {@link TableAdminView} auf
     * und übergibt einen {@link java.util.function.Supplier} zum Erstellen von {@link Kurs} sowie das Formular {@link KursForm}.
     * Außerdem wird krep initialisiert und das {@link Grid} befüllt.
     * @param krep {@link KursRepository} zur Abfrage der Kursdaten
     * @param lrep {@link LehrerRepository} zur Abfrage der Lehrerdaten
     */
    public KurseAdminView(KursRepository krep, LehrerRepository lrep) {
        super(() -> new Kurs(), new KursForm(lrep.findAll()));
        this.krep = krep;
        updateGrid();
    }

    /**
     * Initialisiert das {@link Grid} mit {@link Kurs} und konfiguriert es.
     */
    @Override
    protected void initGrid() {
        grid = new Grid<>(Kurs.class);
        grid.removeColumnByKey("lid");
        grid.getColumns().get(1).setHeader("Klasse");
        grid.getColumns().get(2).setHeader("Kürzel");
        grid.addColumn(kurs -> {
            return kurs.getLid().getKuerzel();
        }).setHeader("Lehrer").setSortable(true);
        grid.getColumns().forEach(col -> col.setAutoWidth(true));
        grid.setSizeFull();
    }

    /**
     * Diese Methode konfiguriert die Button-Logik für die Instanz von {@link KursForm}.
     */
    @Override
    protected void configureForm() {
        grid.addItemClickListener(event -> {
            populateForm(event.getItem());
            form.disableIdField();
        });

        form.getClose().addClickListener(event -> {
            clearForm();
        });

        form.getSave().addClickListener(event -> {
            try {
                form.getBinder().writeBean(this.object);
                krep.save(this.object);
                updateGrid();
                clearForm();
                Notification.show("Kurs erfolgreich gespeichert").addClassName(LumoUtility.TextColor.SUCCESS);
            } catch (ValidationException e) {
                Notification.show("Bitte gebe gültige Daten ein").addClassName(LumoUtility.TextColor.ERROR);
            }
        });

        form.getDelete().addClickListener(event -> {
            if(this.object.getId() != null) {

                krep.delete(this.object);
                updateGrid();
                clearForm();
                Notification.show("Kurs erfolgreich gelöscht, falls ein passender Eintrag vorhanden war").addClassName(LumoUtility.TextColor.SUCCESS);
            } else {
                Notification.show("Bitte gebe eine gültige ID an").addClassName(LumoUtility.TextColor.ERROR);
            }


        });
    }

    /**
     * Aktualisiert das {@link Grid}, indem die Kurseinträge aus der Datenbank geladen werden.
     * Falls search nicht leer ist, wird nur nach passenden Einträgen gefiltert.
     */
    @Override
    protected void updateGrid() {
        if(search == null || search.isEmpty()){
            grid.setItems(krep.findAll());
        } else {
            grid.setItems(krep.search(search.getValue()));
        }
    }

    /**
     * Leert das {@link Grid} Objekt und aktiviert das ID-Feld.
     */
    @Override
    protected void clearForm(){
        super.clearForm();
        form.enableIdField();
    }


}
