package net.mshyper.anwesenheitserfassungssystem.vaadin.views.admin.tables;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import net.mshyper.anwesenheitserfassungssystem.vaadin.components.AdminForm;

import java.util.function.Supplier;

/**
 * Eine abstrakte Klasse, die die Basis Attribute, sowie Methoden für die einzelnen Tabellen der
 * Administrationsoberfläche definiert, initialisiert und konfiguriert.
 * @param <T> Die JPA Entität, deren Tabelle dargestellt werden soll
 * @param <F> Das entsprechende Formular für T, um neue Datenbankeinträge zu erstellen
 */
public abstract class TableAdminView<T, F extends AdminForm<T>> extends VerticalLayout {

    /**
     * Die Tabelle
     */
    protected Grid<T> grid;

    /**
     * Das aktuell ausgewählte Objekt der Klasse T.
     */
    protected T object;


    /**
     * Das Formular zum Bearbeiten und Erstellen von Einträgen.
     */
    protected F form;

    /**
     * Das Textfeld, um in der Tabelle nach Einträgen zu suchen.
     */
    protected TextField search;

    /**
     * Ein Supplier, der den Konstruktor von T aufrufen kann, damit neue Instanzen erstellt werden können.
     */
    private final Supplier<T> supplier;

    /**
     * Der Konstruktor initialisiert form, object und supplier.
     * Zudem werden die Methoden zum Erstellen der einzelnen Components der Weboberfläche aufgerufen und
     * die Anordnung der einzelnen Components festgelegt.
     * @param supplier Ein entsprechender {@link Supplier} der eine Instanz von T erstellen kann
     * @param form Eine abgeleitete Klasse von {@link AdminForm}, die für den Datentyp von T konfiguriert ist
     */
    public TableAdminView(Supplier<T> supplier, F form){
        this.supplier = supplier;
        this.form = form;
        setSizeFull();
        form.setWidth("20%");

        initGrid();
        initFilter();
        configureForm();

        HorizontalLayout content = new HorizontalLayout(grid, form);
        content.setSizeFull();

        add(search, content);

        object = supplier.get();
        form.getBinder().setBean(object);
    }

    /**
     * Konfiguriert das Textfeld search, um mit dessen Inhalt nach Tabelleneinträgen zu suchen.
     */
    protected void initFilter(){
        search = new TextField();
        search.setPlaceholder("Suche");
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(e -> updateGrid());
    }

    /**
     * Diese Methode lehrt das Formular zum Erstellen und Bearbeiten der Datenbankeinträge.
     */
    protected void clearForm(){
        populateForm(null);
    }

    /**
     * Diese Methode befüllt das Formular mit einer angegebenen Instanz von T. Bei null wird eine
     * neue Instanz von T erstellt.
     * @param object Eine Instanz von T oder null
     */
    protected void populateForm(T object){
        if(object == null){
            object =  supplier.get();
        }
        this.object = object;
        form.getBinder().setBean(this.object);
    }

    /**
     * Abstrakte Methode zum Konfigurieren der Button-Logik.
     */
    protected abstract void configureForm();

    /**
     * Abstrakte Methode zum Initialisieren der Tabelle.
     */
    protected abstract void initGrid();

    /**
     * Abstrakte Methode zum Konfigurieren der Logik, um die Tabelle zu befüllen.
     */
    protected abstract void updateGrid();
}
