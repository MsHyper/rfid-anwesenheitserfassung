package net.mshyper.anwesenheitserfassungssystem.vaadin.components;

import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.converter.StringToIntegerConverter;
import net.mshyper.anwesenheitserfassungssystem.database.entities.*;

import java.time.Duration;
/**
 * Formular, um einen Unterrichtszeiteintrag zu erstellen oder zu bearbeiten.
 */
public class UnterrichtszeitForm extends AdminForm<Unterrichtszeit> {

    /**
     * Ein Feld für die ID der Unterrichtzeit.
     */
    private TextField id;

    /**
     * Ein Feld für die Anfangszeit der Unterrichtszeit.
     */
    private TimePicker beginn;

    /**
     * Ein Feld für die Endzeit der Unterrichtszeit.
     */
    private TimePicker ende;


    /**
     * Der Konstruktor des Unterrichtszeitformulars deklariert die Eingabefelder und konfiguriert den Binder.
     */
    public UnterrichtszeitForm() {
        id = new TextField("Stunde");
        beginn = new TimePicker("Beginn");
        ende = new TimePicker("Ende");

        beginn.setStep(Duration.ofMinutes(5));
        ende.setStep(Duration.ofMinutes(5));
        beginn.setAutoOpen(false);
        ende.setAutoOpen(false);


        binder = new BeanValidationBinder<>(Unterrichtszeit.class);
        binder.bindInstanceFields(this);
        binder.forField(id).asRequired("Gebe eine ID an").withNullRepresentation("").withConverter(new StringToIntegerConverter("ID muss eine Nummer sein")).bind(Unterrichtszeit::getId, Unterrichtszeit::setId);
        binder.forField(beginn).asRequired().bind("beginn");
        binder.forField(ende).asRequired().bind("ende");

        add(
                id,
                beginn,
                ende
        );
        createButtonLayout();

    }

    /**
     * Aktiviert die Eingabe der ID.
     */
    public void enableId(){
        id.setEnabled(true);
    }

    /**
     * Deaktiviert die Eingabe der ID.
     */
    public void disableId(){
        id.setEnabled(false);
    }
}
