package net.mshyper.anwesenheitserfassungssystem.vaadin.components;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Unterricht;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Vertretungseintrag;

import java.util.List;

/**
 * Formular, um einen Vertretungseintrag zu erstellen oder zu bearbeiten.
 */
public class VertretungseintragForm extends AdminForm<Vertretungseintrag> {

    /**
     * Ein Auswahlfeld für den Unterricht des Vertretungseintrags.
     */
    ComboBox<Unterricht> unterricht;

    /**
     * Ein Auswahlfeld für die Vertretungsart des Vertretungseintrags.
     */
    ComboBox<String> vertretungsart;

    /**
     * Ein Feld für die Raumnummer darf null sein
     */
    TextField raumNummer;

    /**
     * Der Konstruktor des Vertretungseintragformulars deklariert die Eingabefelder und konfiguriert den Binder.
     * Außerdem wird noch die {@link ComboBox} für die Unterrichtseinträge konfiguriert.
     * @param unterrichtList Liste aller auswählbaren Unterrichtseinträgen
     */
    public VertretungseintragForm(List<Unterricht> unterrichtList) {

        unterricht = new ComboBox<>("Unterricht");
        unterricht.setItems(unterrichtList);
        unterricht.setItemLabelGenerator(unterricht1 -> {
            return unterricht1.getId() +  " (" + unterricht1.getKid().getKuerzel() + "-" + unterricht1.getDatum().toString() + ")";
        });

        vertretungsart = new ComboBox<>("Vertretungsart");
        String[] vertretungsarten = {"T", "F","R","C","L","A","E"};
        vertretungsart.setItems(vertretungsarten);

        raumNummer = new TextField("Raum Nummer");

        binder = new BeanValidationBinder<>(Vertretungseintrag.class);
        binder.bindInstanceFields(this);

        binder.forField(unterricht).asRequired("Unterricht darf nicht leer sein").bind(Vertretungseintrag::getUnterricht, Vertretungseintrag::setUnterricht);
        binder.forField(vertretungsart).asRequired("Vertretungseintrag darf nicht leer sein").bind(Vertretungseintrag::getVertretungsart, Vertretungseintrag::setVertretungsart);

        add(unterricht, vertretungsart, raumNummer);

        super.createButtonLayout();
    }

    /**
     * Aktiviert die Eingabe des Unterrichts.
     */
    public void enableUnterricht(){
        unterricht.setEnabled(true);
    }

    /**
     * Aktiviert die Eingabe des Unterrichts.
     */
    public void disableUnterricht(){
        unterricht.setEnabled(false);
    }
}
