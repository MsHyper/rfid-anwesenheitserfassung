package net.mshyper.anwesenheitserfassungssystem.vaadin.views.admin.tables;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Anwesenheit;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.AnwesenheitRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.SchuelerRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.UnterrichtRepository;
import net.mshyper.anwesenheitserfassungssystem.vaadin.components.AnwesenheitForm;
import net.mshyper.anwesenheitserfassungssystem.vaadin.layout.AdminLayout;

/**
 * Eine von {@link TableAdminView} abgeleitete Klasse, die ein Webinterface zum Bearbeiten der Tabelle von {@link Anwesenheit} erstellt.
 * Kann nur von Administratoren aufgerufen werden.
 */
@Route(value = "/admin/anwesenheit", layout = AdminLayout.class)
@RolesAllowed("ADMIN")
public class AnwesenheitAdminView extends TableAdminView<Anwesenheit, AnwesenheitForm> {

    /**
     * Das Repository, um die Anwesenheitstabelle der Datenbank abzufragen.
     */
    private final AnwesenheitRepository arep;

    /**
     * {@link Boolean}, um zwischen der unterschiedlichen implementieren Speicherlogik zu unterscheiden.
     */
    private boolean existing;

    /**
     * Der Konstruktor ruft den Konstruktor von {@link TableAdminView} auf
     * und übergibt einen {@link java.util.function.Supplier} zum Erstellen von {@link Anwesenheit sowie das Formular {@link AnwesenheitForm}.
     * Außerdem wird arep initialisiert und das {@link Grid} befüllt.
     * @param arep {@link AnwesenheitRepository} zur Abfrage der Anwesenheitsdaten
     * @param urep {@link UnterrichtRepository} zur Abfrage der Unterrichtsdaten
     * @param srep {@link SchuelerRepository} zur Abfrage der Schülerdaten
     */
    public AnwesenheitAdminView(AnwesenheitRepository arep, UnterrichtRepository urep, SchuelerRepository srep) {
        super(() -> new Anwesenheit(), new AnwesenheitForm(urep.findAll(), srep.findAll()));
        this.arep = arep;
        updateGrid();
    }

    /**
     * Initialisiert das {@link Grid} mit {@link Anwesenheit} und konfiguriert es.
     */
    @Override
    protected void  initGrid(){
        grid = new Grid<>(Anwesenheit.class, false);
        grid.addColumn(anwesenheit -> anwesenheit.getUid().getId()).setHeader("Unterricht-ID").setSortable(true);
        grid.addColumn(anwesenheit -> anwesenheit.getUid().getKid().getKuerzel()).setHeader("Kurs-Kürzel").setSortable(true);
        grid.addColumn(row -> row.getSid().getVorname()).setHeader("Vorname").setSortable(true);
        grid.addColumn(row -> row.getSid().getNachname()).setHeader("Nachname").setSortable(true);
        grid.addColumn(Anwesenheit::getVerspaetung).setHeader("Verspätung").setSortable(true);
        grid.addColumn(anwesenheit -> anwesenheit.getUid().getDatum()).setHeader("Datum").setSortable(true);

        grid.getColumns().forEach(col -> col.setAutoWidth(true));
        grid.setSizeFull();
        grid.asSingleSelect();

    }

    /**
     * Diese Methode konfiguriert die Button-Logik für die Instanz von {@link AnwesenheitForm}.
     */
    @Override
    protected void configureForm(){
        grid.addItemClickListener(event -> {
            populateForm(event.getItem());
            form.disablePrimary();
            existing = true;
        });

        form.getClose().addClickListener(event -> {
            clearForm();
        });

        form.getSave().addClickListener(event -> {

            try {
                form.getBinder().writeBean(object);
                if(existing){
                    arep.updateAnwesenheit(object.getVerspaetung(), object.getSid().getId(), object.getUid().getId());
                } else {
                    arep.save(object);
                }

                clearForm();
                updateGrid();
                Notification.show("Anwesenheit erfolgreich gespeichert").addClassName(LumoUtility.TextColor.SUCCESS);

            } catch (ValidationException e) {
                Notification.show("Bitte gebe gültige Daten ein").addClassName(LumoUtility.TextColor.ERROR);
            }
        });

        form.getDelete().addClickListener(event -> {

            try{
                form.getBinder().writeBean(object);
                arep.delete(this.object);
                updateGrid();
                clearForm();
                Notification.show("Anwesenheit erfolgreich gelöscht, falls ein passender Eintrag vorhanden war").addClassName(LumoUtility.TextColor.SUCCESS);

            } catch (ValidationException e) {
            }


        });
    }

    /**
     * Aktualisiert das {@link Grid}, indem die Anwesenheitseinträge aus der Datenbank geladen werden.
     * Falls search nicht leer ist, wird nur nach passenden Einträgen gefiltert.
     */
    @Override
    protected void updateGrid() {
        if(search == null || search.isEmpty()){
            grid.setItems(arep.findAll());
        } else {
            grid.setItems(arep.search(search.getValue()));
        }

    }

    /**
     * Leert das {@link Grid} Objekt, aktiviert alle deaktivierten Felder und setzt existing auf false.
     */
    @Override
    protected void clearForm(){
        super.clearForm();
        form.enablePrimary();
        existing = false;
    }
}
