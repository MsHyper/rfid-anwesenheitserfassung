package net.mshyper.anwesenheitserfassungssystem.vaadin.components;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.converter.StringToIntegerConverter;
import com.vaadin.flow.data.validator.StringLengthValidator;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Kurs;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Lehrer;

import java.util.List;

/**
 * Formular, um einen Kurseintrag zu erstellen oder zu bearbeiten.
 */
public class KursForm extends AdminForm<Kurs> {

    /**
     * Ein Feld für die ID des Kurses.
     */
    private TextField id;

    /**
     * Ein Feld für das Kürzel des Kurses.
     */
    private TextField kuerzel;

    /**
     * Ein Feld für die Klasse des Kurses.
     */
    private TextField klasse;

    /**
     * Ein Auswahlfeld für den Lehrer des Kurses.
     */
    private ComboBox<Lehrer> lehrer;

    /**
     * Der Konstruktor des Kursformulars, der die Eingabefelder deklariert, sowie den Binder konfiguriert.
     * Außerdem noch {@link ComboBox} für die Schüler und die Unterrichtseinträge konfiguriert.
     * @param lehrerList Liste aller auswählbaren Lehrereinträge
     */
    public KursForm(List<Lehrer> lehrerList) {
        this.id = new TextField("Kurs ID (von Untis)");
        this.kuerzel = new TextField("Kürzel");
        this.klasse = new TextField("Klasse");
        lehrer = new ComboBox<>("Lehrer");


        binder = new BeanValidationBinder<>(Kurs.class);
        binder.bindInstanceFields(this);
        binder.forField(lehrer).asRequired().bind(Kurs::getLid, Kurs::setLid);
        binder.forField(id).asRequired().withNullRepresentation("").withConverter(new StringToIntegerConverter("Id muss eine Zahl sein")).bind("id");
        binder.forField(kuerzel).asRequired().withValidator(new StringLengthValidator("Das Kürzel darf maximal 50 Zeichen lang sein", 1, 50)).bind("kuerzel");
        lehrer.setItems(lehrerList);
        lehrer.setItemLabelGenerator(Lehrer::getKuerzel);
        add(
                id,
                kuerzel,
                klasse,
                lehrer
        );
        createButtonLayout();
    }

    /**
     * Aktiviert die Eingabe der ID.
     */
    public void enableIdField(){
        id.setEnabled(true);
    }

    /**
     * Deaktiviert die Eingabe der ID.
     */
    public void disableIdField(){
        id.setEnabled(false);
    }
}

