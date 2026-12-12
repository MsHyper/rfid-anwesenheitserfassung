package net.mshyper.anwesenheitserfassungssystem.vaadin.components;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Rfid;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Schueler;

import java.util.List;

/**
 * Formular, um einen Schülereintrag zu erstellen oder zu bearbeiten.
 */
public class SchuelerForm extends AdminForm<Schueler> {

    /**
     * Ein Feld für den Vornamen des Schülers.
     */
    private TextField vorname;

    /**
     * Ein Feld für den Nachnamen des Schülers.
     */
    private TextField nachname;

    /**
     * Ein Auswahlfeld für die RFID des Schülers.
     */
    private ComboBox<Rfid> rfid;

    /**
     * Ein Feld für den Untisnamen des Schülers, zu identifikation im Parser.
     */
    private TextField untisname;

    /**
     * Der Konstruktor des Schülerformulars deklariert die Eingabefelder und konfiguriert den Binder.
     * Außerdem werden noch die {@link ComboBox} für die RFIDs konfiguriert.
     * @param rfids Liste aller auswählbaren RFIDs
     */
    public SchuelerForm(List<Rfid> rfids) {
        vorname = new TextField("Vorname");
        nachname = new TextField("Nachname");
        rfid = new ComboBox<>("Rfid");
        untisname = new TextField("Untisname");

        rfid.setItems(rfids);
        rfid.setItemLabelGenerator(rfid1 -> {return rfid1.getId() + "-" + rfid1.getRfid();});


        binder = new BeanValidationBinder<>(Schueler.class);
        binder.bindInstanceFields(this);
        binder.forField(vorname).asRequired().bind("vorname");
        binder.forField(nachname).asRequired().bind("nachname");
        binder.forField(untisname).asRequired().bind("untisname");
        add(
                vorname,
                nachname,
                rfid,
                untisname
        );
        super.createButtonLayout();

    }


}
