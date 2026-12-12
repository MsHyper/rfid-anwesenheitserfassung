package net.mshyper.anwesenheitserfassungssystem.vaadin.views.admin.tables;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Teilnehmer;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.KursRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.SchuelerRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.TeilnehmerRepository;
import net.mshyper.anwesenheitserfassungssystem.vaadin.components.TeilnehmerForm;
import net.mshyper.anwesenheitserfassungssystem.vaadin.layout.AdminLayout;
import org.springframework.dao.DataIntegrityViolationException;

/**
 * Eine von {@link TableAdminView} abgeleitete Klasse, die ein Webinterface zum Bearbeiten der Tabelle von {@link Teilnehmer} erstellt.
 * Kann nur von Administratoren aufgerufen werden.
 */
@Route(value = "/admin/teilnehmer", layout = AdminLayout.class)
@RolesAllowed("ADMIN")
public class TeilnehmerAdminView extends TableAdminView< Teilnehmer, TeilnehmerForm> {

    /**
     * Das Repository, um die Teilnehmertabelle der Datenbank abzufragen.
     */
    private TeilnehmerRepository trep;

    /**
     * Der Konstruktor ruft den Konstruktor von {@link TableAdminView} auf
     * und übergibt einen {@link java.util.function.Supplier} zum Erstellen von {@link Teilnehmer}
     * sowie das Formular {@link TeilnehmerForm}.
     * Außerdem wird trep initialisiert und das {@link Grid} befüllt.
     * @param trep {@link TeilnehmerRepository} zur Abfrage der Teilnehmerdaten
     * @param krep {@link KursRepository} zur Abfrage der Kursdaten
     * @param srep {@link SchuelerRepository} zur Abfrage der Schülerdaten
     */
    public TeilnehmerAdminView(TeilnehmerRepository trep, KursRepository krep, SchuelerRepository srep) {
        super(() -> new Teilnehmer(), new TeilnehmerForm(krep.findAll(), srep.findAll()));
        this.trep = trep;
        updateGrid();
    }

    /**
     * Initialisiert das {@link Grid} mit {@link Teilnehmer} und konfiguriert es.
     */
    @Override
    protected void initGrid(){
        grid = new Grid<>(Teilnehmer.class,false);
        grid.addColumn(teilnehmer1 -> { return teilnehmer1.getKid().getId(); }).setHeader("Kurs-ID").setSortable(true);;
        grid.addColumn(teilnehmer1 -> { return teilnehmer1.getKid().getKuerzel(); }).setHeader("Kurs-Kürzel").setSortable(true);;
        grid.addColumn(teilnehmer1 -> { return teilnehmer1.getSid().getVorname() + " " + teilnehmer1.getSid().getNachname(); }).setHeader("Name").setSortable(true);;

        grid.getColumns().forEach(col -> col.setAutoWidth(true));
        grid.setSizeFull();
    }

    /**
     * Diese Methode konfiguriert die Button-Logik für die Instanz von {@link TeilnehmerForm}.
     */
    @Override
    protected void configureForm(){
        grid.addItemClickListener(event -> {
            populateForm(event.getItem());
            form.disablePrimary();
        });

        form.getClose().addClickListener(event -> {
            clearForm();
        });

        form.getSave().addClickListener(event -> {
            try {
                form.getBinder().writeBean(object);
                trep.save(object);
                updateGrid();
                clearForm();
                Notification.show("Teilnehmer erfolgreich gespeichert").addClassName(LumoUtility.TextColor.SUCCESS);

            } catch (ValidationException e) {
                Notification.show("Bitte gebe gültige Daten ein").addClassName(LumoUtility.TextColor.ERROR);
            }
        });

        form.getDelete().addClickListener(event -> {
            try{
                form.getBinder().writeBean(object);
                trep.delete(this.object);
                updateGrid();
                clearForm();
                Notification.show("Teilnehmer erfolgreich gelöscht, falls ein passender Eintrag vorhanden war").addClassName(LumoUtility.TextColor.SUCCESS);
            } catch (ValidationException e) {

            }

        });

    }

    /**
     * Aktualisiert das {@link Grid}, indem die Teilnehmereinträge aus der Datenbank geladen werden.
     * Falls search nicht leer ist, wird nur nach passenden Einträgen gefiltert.
     */
    @Override
    protected void updateGrid() {
        if(search == null || search.isEmpty()){
            grid.setItems(trep.findAll());
        } else {
            grid.setItems(trep.search(search.getValue()));
        }

    }

    /**
     * Leert das {@link Grid} Objekt und aktiviert alle deaktivierten Felder.
     */
    @Override
    protected void clearForm(){
        super.clearForm();
        form.enablePrimary();
    }





}
