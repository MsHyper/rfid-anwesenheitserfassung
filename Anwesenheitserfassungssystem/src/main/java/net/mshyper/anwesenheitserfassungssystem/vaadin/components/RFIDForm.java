package net.mshyper.anwesenheitserfassungssystem.vaadin.components;

import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import jakarta.validation.constraints.NotNull;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Rfid;


/**
 * Formular, um einen RFID-Eintrag zu erstellen oder zu bearbeiten.
 */
public class RFIDForm extends AdminForm<Rfid> {

    /**
     * Ein Feld zur eingabe der RFID.
     */
    @NotNull
    private TextField rfid;

    /**
     * Der Konstruktor des RFID-Formulars deklariert die Eingabefelder und konfiguriert den Binder.
     */
    public RFIDForm() {
        rfid = new TextField("RFID");

        binder = new BeanValidationBinder<>(Rfid.class);
        binder.bindInstanceFields(this);

        binder.forField(rfid).asRequired().withValidator(rfid -> rfid.length() <= 10, "Die RFID darf nicht länger als 10 Zeichen sein"
        ).bind(Rfid::getRfid, Rfid::setRfid);



        add(rfid);
        super.createButtonLayout();
    }






}
