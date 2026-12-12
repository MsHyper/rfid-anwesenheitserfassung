package net.mshyper.anwesenheitserfassungssystem.vaadin.components;

import com.vaadin.flow.component.datepicker.DatePicker;

/**
 * UI-Component für den Vertretungseintrag-Parser, der das Parser Component erweitert.
 */
public class VertretungsParserComponent extends ParserComponent {

    /**
     * Ein Auswahlfeld, um das letzte Datum für den Import Vertretungseinträge zu definieren.
     */
    private DatePicker endDatePicker;

    /**
     * Der Konstruktor führt die initParser Methode aus, um die einzelnen Attribute zu initialisieren und zu konfiguriert.
     * Außerdem wird die Anordnung der einzelnen UI-Components konfiguriert und die Methode für die Button-Logik mit den entsprechenden Suppliern aufgerufen.
     * @param headline Überschrift für den Parser
     * @param paragraph Erklärung für den Parser
     */
    public VertretungsParserComponent(String headline, String paragraph) {
        this.parserID = 6;
        super.initParser(headline, paragraph);

        endDatePicker = new DatePicker();

        buttonSetup(() -> null, () -> endDatePicker.getValue(), () -> null);
        layout.add(this.headline, ph, untisData, endDatePicker, update);
        add(layout);
    }
}
