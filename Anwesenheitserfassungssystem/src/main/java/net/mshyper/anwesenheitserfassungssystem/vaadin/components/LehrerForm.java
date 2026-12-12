package net.mshyper.anwesenheitserfassungssystem.vaadin.components;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Lehrer;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Rfid;

import java.util.List;

/**
 * Formular, um einen Lehrereintrag zu erstellen oder zu bearbeiten.
 */
public class LehrerForm extends AdminForm<Lehrer> {
    /**
     * Ein Feld für den Vornamen des Lehrers.
     */
    private TextField vorname;

    /**
     * Ein Feld für den Nachnamen des Lehrers.
     */
    private TextField nachname;

    /**
     * Ein Feld für das Kürzel des Lehrers.
     */
    private TextField kuerzel;

    /**
     * Ein Feld für das Passwort des Lehrers.
     */
    private TextField password;

    /**
     * Ein Auswahlfeld, um festzulegen, ob der Lehrer ein Administrator ist oder nicht.
     */
    private ComboBox<Boolean> admin;

    /**
     * Ein Auswahlfeld für die RFID des Lehrers.
     */
    private ComboBox<Rfid> rfid;

    /**
     * Der Konstruktor des Lehrerformulars, der die Eingabefelder deklariert, sowie den Binder konfiguriert.
     * Außerdem werden noch {@link ComboBox} für die RFIDs und die Adminauswahl konfiguriert.
     * @param rfids Liste aller auswählbaren RFIDs
     */
    public LehrerForm(List<Rfid> rfids) {
        vorname = new TextField("Vorname");
        nachname = new TextField("Nachname");
        kuerzel = new TextField("Kürzel");
        password = new TextField("Password");

        admin = new ComboBox<>("Admin");
        admin.setItems(true, false);

        rfid = new ComboBox<>("Rfid");
        rfid.setItems(rfids);
        rfid.setItemLabelGenerator(rfid1 -> {return rfid1.getId() + "-" + rfid1.getRfid();});

        binder = new BeanValidationBinder<>(Lehrer.class);
        binder.bindInstanceFields(this);
        binder.forField(vorname).asRequired().bind("vorname");
        binder.forField(nachname).asRequired().bind("nachname");
        binder.forField(kuerzel).withValidator(kuerzel -> kuerzel.length() <= 8, "Das Kürzel darf maximal 8 Zeichen lang sein").asRequired().bind("kuerzel");

        add(
                vorname,
                nachname,
                kuerzel,
                password,
                admin,
                rfid
        );
        createButtonLayout();

    }


    public TextField getPassword() {
        return password;
    }



}