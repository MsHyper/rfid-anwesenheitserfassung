package net.mshyper.anwesenheitserfassungssystem.vaadin.components;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Anwesenheit;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Schueler;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Unterricht;

import java.util.List;

/**
 * Formular, um einen Anwesenheitseintrag zu erstellen oder zu bearbeiten.
 */
public class AnwesenheitForm extends AdminForm<Anwesenheit> {

    /**
     * Ein Auswahlfeld für den Unterricht des Eintrags.
     */
    private ComboBox<Unterricht> unterricht;

    /**
     * Ein Auswahlfeld für den Schüler des Eintrags.
     */
    private ComboBox<Schueler> schueler;

    /**
     * Ein Feld für die Verspätung des Eintrags.
     */
    private TextField verspaetung;

    /**
     * Der Konstruktor des Anwesenheitsformulars, der die Eingabefelder deklariert, sowie den Binder konfiguriert.
     * Außerdem werden noch {@link ComboBox} für die Schüler- und Unterrichts-Einträge konfiguriert.
     * @param unterrichtList Liste aller auswählbaren Unterrichtseinträge
     * @param schuelers Liste aller auswählbaren Schüler
     */
    public AnwesenheitForm(List<Unterricht> unterrichtList, List<Schueler> schuelers) {
        unterricht = new ComboBox<>("Unterricht");
        schueler = new ComboBox<>("Schüler");
        verspaetung = new TextField("Verspätung");

        binder = new BeanValidationBinder<>(Anwesenheit.class);
        binder.bindInstanceFields(this);

        binder.forField(unterricht).asRequired().bind(Anwesenheit::getUid, Anwesenheit::setUid);
        binder.forField(schueler).asRequired().bind(Anwesenheit::getSid, Anwesenheit::setSid);

        binder.forField(verspaetung).asRequired().withValidator(value -> value.matches("[0-9]\\d*"),
                "Verspätung muss eine positive Zahl sein").bind(Anwesenheit::getVerspaetungString, Anwesenheit::setVerspaetungString);

        unterricht.setItems(unterrichtList);
        schueler.setItems(schuelers);
        unterricht.setItemLabelGenerator(unterricht1 -> {
            return unterricht1.getId() +  " (" + unterricht1.getKid().getKuerzel() + "-" + unterricht1.getDatum().toString() + ")";
        });
        schueler.setItemLabelGenerator(schueler1 -> { return schueler1.getVorname() + " " + schueler1.getNachname();});


        add(unterricht, schueler, verspaetung);
        super.createButtonLayout();

    }

    public void setAnwesenheit(Anwesenheit anwesenheit) {
        binder.setBean(anwesenheit);
    }

    /**
     * Aktiviert die Auswahl des Unterrichts.
     */
    public void enableUnterricht(){
        unterricht.setEnabled(true);
    }

    /**
     * Deaktiviert die Auswahl des Unterrichts.
     */
    public void disableUnterricht(){
        unterricht.setEnabled(false);
    }

    /**
     * Aktiviert die Auswahl des Schülers.
     */
    public void enableSchueler(){
        schueler.setEnabled(true);
    }

    /**
     * Deaktiviert die Auswahl des Schülers.
     */
    public void disableSchueler(){
        schueler.setEnabled(false);
    }

    /**
     * Deaktiviert sowohl die Auswahl des Schülers als auch die Auswahl des Unterrichts.
     */
    public void disablePrimary(){
        disableSchueler();
        disableUnterricht();
    }

    /**
     * Aktiviert sowohl die Auswahl des Schülers als auch die Auswahl des Unterrichts.
     */
    public void enablePrimary(){
        enableSchueler();
        enableUnterricht();
    }
}
