package net.mshyper.anwesenheitserfassungssystem.vaadin.components;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.datepicker.DatePicker;
import net.mshyper.anwesenheitserfassungssystem.database.parser.UntisParserManager;


/**
 * UI-Component, für den Unterrichts-Parser, der das Parser Component erweitert.
 */
public class UnterrichtParserComponent extends ParserComponent {

    /**
     * Ein Auswahlfeld, um das Startdatum für den Unterricht-Import auszuwählen.
     */
    private DatePicker startDatePicker;

    /**
     * Ein Auswahlfeld, um das Enddatum für den Unterricht-Import auszuwählen.
     */
    private DatePicker endDatePicker;


    /**
     * Ein Auswahlfeld, um das Format des Stundenplans auszuwählen (A und B oder nur eine Woche).
     */
    private Checkbox aOrB;


    /**
     * Der Konstruktor führt die initParser Methode aus, um die einzelnen Attribute zu initialisieren und zu konfiguriert.
     * Außerdem wird die Anordnung der einzelnen UI-Components konfiguriert und die Methode für die
     * Button-Logik mit den entsprechenden Suppliern aufgerufen.
     * @param headline Überschrift für den Parser
     * @param paragraph Erklärung für den Parser
     */
    public UnterrichtParserComponent(String headline, String paragraph) {
        this.parserID = 4;
        super.initParser(headline, paragraph);

        aOrB = new Checkbox("Unterschiedliche Wochen (A und B)");
        startDatePicker = new DatePicker();
        endDatePicker = new DatePicker();

        buttonSetup(() -> startDatePicker.getValue(), () -> endDatePicker.getValue(), () -> aOrB.getValue());

        layout.add(this.headline, ph, untisData, startDatePicker, endDatePicker, aOrB, update);
        add(layout);

    }

}
