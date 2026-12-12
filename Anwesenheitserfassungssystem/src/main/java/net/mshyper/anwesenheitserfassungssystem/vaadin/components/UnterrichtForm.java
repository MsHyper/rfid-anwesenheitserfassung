package net.mshyper.anwesenheitserfassungssystem.vaadin.components;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.converter.StringToIntegerConverter;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Kurs;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Lehrer;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Unterricht;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Unterrichtszeit;

import java.util.List;

/**
 * Formular, um einen Unterrichtseintrag zu erstellen oder zu bearbeiten.
 */
public class UnterrichtForm extends AdminForm<Unterricht> {

    /**
     * Ein Auswahlfeld für den Kurs des Unterrichts.
     */
    private ComboBox<Kurs> kkuerzel;

    /**
     * Ein Auswahlfeld für den Lehrer des Unterrichts.
     */
    private ComboBox<Lehrer> lid;

    /**
     * Ein Auswahlfeld für die Unterrichtsstunde des Unterrichts.
     */
    private ComboBox<Unterrichtszeit> uzid;

    /**
     * Ein Auswahlfeld für das Datum des Unterrichts.
     */
    private DatePicker date;

    /**
     * Ein Feld für die Raumnummer des Unterrichts.
     */
    private TextField raumNummer;

    /**
     * Der Konstruktor des Unterrichtsformulars deklariert die Eingabefelder und konfiguriert den Binder.
     * Außerdem werden noch Objekte von {@link ComboBox} für die Lehrer, Kurse sowie Unterrichtszeiten konfiguriert.
     * @param kursList Kursliste aller auswählbaren Kurse
     * @param lehrerList Lehrerliste aller auswählbaren Kurse
     * @param unterrichtszeitList Unterrichtszeitliste aller auswählbaren Kurse
     */
    public UnterrichtForm(List<Kurs> kursList, List<Lehrer> lehrerList, List<Unterrichtszeit> unterrichtszeitList) {
        super();
        this.kkuerzel = new ComboBox<>("Kurs");
        this.lid = new ComboBox<>("Lehrer");
        this.uzid = new ComboBox<Unterrichtszeit>("Unterrichtszeit");
        this.date = new DatePicker("Date");
        this.raumNummer = new TextField("Raum Nummer");

        binder = new BeanValidationBinder<>(Unterricht.class);
        binder.bindInstanceFields(this);

        binder.forField(kkuerzel).asRequired().bind(Unterricht::getKid, Unterricht::setKid);
        binder.forField(lid).asRequired().bind(Unterricht::getLid, Unterricht::setLid);
        binder.forField(uzid).asRequired().bind(Unterricht::getUzid, Unterricht::setUzid);
        binder.forField(date).asRequired().bind(Unterricht::getDatum, Unterricht::setDatum);
        binder.forField(raumNummer).asRequired().withNullRepresentation("").withConverter(new StringToIntegerConverter("Raumnummer muss eine Zahl sein")).bind("raumNummer");

        kkuerzel.setItems(kursList);
        lid.setItems(lehrerList);
        uzid.setItems(unterrichtszeitList);

        kkuerzel.setItemLabelGenerator(Kurs::getKuerzel);
        lid.setItemLabelGenerator(Lehrer::getKuerzel);

        uzid.setItemLabelGenerator(Unterrichtszeit::getIdAsString);

        add(kkuerzel, lid, uzid, date, raumNummer);

        super.createButtonLayout();


    }

}
