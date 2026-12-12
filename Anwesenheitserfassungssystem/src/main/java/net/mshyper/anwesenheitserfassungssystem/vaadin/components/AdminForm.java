package net.mshyper.anwesenheitserfassungssystem.vaadin.components;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.data.binder.Binder;

/**
 * Eine abstrakte Klasse, die von allen Tabellen der Administrationsoberfläche als Elternklasse genutzt wird.
 * @param <T> Die JPA Entität, für die das Formular erstellt werden soll.
 */
public abstract class AdminForm<T> extends FormLayout {
    /**
     * Speicher-Button
     */
    private Button save;

    /**
     * Löschen-Button
     */
    private Button delete;

    /**
     * Abbruch-Button
     */
    private Button close;

    /**
     * Binder, um die entsprechende Entität anhand des Formulars zu erstellen.
     */
    protected Binder<T> binder;

    /**
     * Initialisierung der einzelnen Buttons.
     */
    public AdminForm() {
        save = new Button("Speichern");
        delete = new Button("Löschen");
        close = new Button("Abbrechen (neues Element)");

    }

    /**
     * Erstellung der Button-Anordnung und des Aussehens der Buttons.
     */
    protected void createButtonLayout() {
        HorizontalLayout buttonLayout = new HorizontalLayout();
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        close.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        add(
                save,
                delete,
                close
        );

        add(buttonLayout);

    }

    public Binder<T> getBinder() {
        return binder;
    }

    public Button getSave() {
        return save;
    }

    public Button getDelete() {
        return delete;
    }

    public Button getClose() {
        return close;
    }


}
