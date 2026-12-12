package net.mshyper.anwesenheitserfassungssystem.vaadin.components;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import net.mshyper.anwesenheitserfassungssystem.database.entities.*;

import java.util.List;

/**
 * Formular, um einen Teilnehmereintrag zu erstellen oder zu bearbeiten.
 */
public class TeilnehmerForm extends AdminForm<Teilnehmer> {

    /**
     * Ein Auswahlfeld für den Kurs des Teilnehmereintrags.
     */
    private ComboBox<Kurs> kid;

    /**
     * Ein Auswahlfeld für den Schüler des Teilnehmereintrags.
     */
    private ComboBox<Schueler> sid;

    /**
     * Der Konstruktor des Teilnehmerformulars deklariert die Felder und konfiguriert den Binder
     * sowie die Objekte von {@link ComboBox}.
     * @param kursList
     * @param schuelerList
     */
    public TeilnehmerForm(List<Kurs> kursList, List<Schueler> schuelerList) {
        this.kid = new ComboBox<>("Kurs");
        this.sid = new ComboBox<>("Schueler");

        binder = new BeanValidationBinder<>(Teilnehmer.class);
        binder.bindInstanceFields(this);

        kid.setItems(kursList);
        sid.setItems(schuelerList);

        kid.setItemLabelGenerator(Kurs::getKuerzel);
        sid.setItemLabelGenerator(label -> {
            return label.getVorname() + " " +  label.getNachname();
        });
        binder.forField(kid).asRequired().bind("kid");
        binder.forField(sid).asRequired().bind("sid");
        add(kid, sid);
        super.createButtonLayout();

    }

    /**
     * Aktiviert Kurs- sowie Schüler-Eingabefeld.
     */
    public void enablePrimary(){
        enableKurs();
        enableSchueler();
    }


    /**
     * Deaktiviert Kurs- sowie Schüler-Eingabefeld.
     */
    public void disablePrimary(){
        disableKurs();
        disableSchueler();
    }

    /**
     * Deaktiviert die Auswahl des Kurses.
     */
    public void disableKurs(){
        kid.setEnabled(false);
    }

    /**
     * Deaktiviert die Auswahl des Schülers.
     */
    public void disableSchueler(){
        sid.setEnabled(false);
    }

    /**
     * Aktiviert die Auswahl des Kurses.
     */
    public void enableKurs(){
        kid.setEnabled(true);
    }

    /**
     * Aktiviert die Auswahl des Schülers.
     */
    public void enableSchueler(){
        sid.setEnabled(true);
    }

}
