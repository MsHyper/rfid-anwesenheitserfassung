package net.mshyper.anwesenheitserfassungssystem.vaadin.views.admin.unitsParser;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import net.mshyper.anwesenheitserfassungssystem.vaadin.components.ParserComponent;
import net.mshyper.anwesenheitserfassungssystem.vaadin.components.UnterrichtParserComponent;
import net.mshyper.anwesenheitserfassungssystem.vaadin.components.VertretungsParserComponent;
import net.mshyper.anwesenheitserfassungssystem.vaadin.layout.AdminLayout;

/**
 * Diese Klasse stellt das Webinterface für den Untis-Parser bereit.
 * Kann nur von Administratoren aufgerufen werden.
 */
@Route(value = "/admin/parser", layout = AdminLayout.class)
@RolesAllowed("ADMIN")
public class ParserView extends VerticalLayout {

    /**
     *  Der Konstruktor deklariert und initialisiert die benötigten UI-Components zum Darstellen der Erklärung des Untis-Parsers sowie jeweils ein {@link ParserComponent} für jede Datei.
     *  Zudem wird noch die Anordnung konfiguriert.
     */
    public ParserView() {
        HorizontalLayout hl = new HorizontalLayout();
        HorizontalLayout hl2 = new HorizontalLayout();
        VerticalLayout vl = new VerticalLayout();

        H1 h1 = new H1("Untis-Parser");
        Paragraph p1 = new Paragraph(
                "Der Untis-Parser nutzt die import/export Datei Formate von Untis," +
                        " um diese Daten in das System zu übernehmen. Hierbei muss eine Reihenfolge eingehalten werden.");

        Paragraph p2 = new Paragraph("1. Lehrer-Parser oder Schüler-Parser");
        Paragraph p3 = new Paragraph("2. Kurs-Parser ");
        Paragraph p4 = new Paragraph("3. Teilnehmer-Parser (Unabhängig von den nächsten Schritten)");
        Paragraph p5 = new Paragraph("4. Unterricht-Parser");
        Paragraph p6 = new Paragraph("5. Ferien-Parser");
        Paragraph p7 = new Paragraph("6. Vertretungs-Parser");

        ParserComponent parser = new ParserComponent("Lehrer-Parser","Benötigte Datei: GPU004", 0);
        ParserComponent parser2 = new ParserComponent("Schüler-Parser", "Benötigte Datei: GPU010", 1);
        ParserComponent parser3 = new ParserComponent("Kurs-Parser", "Benötigte Datei: GPU002",2);
        ParserComponent parser4 = new ParserComponent("Teilnehmer-Parser", "Benötigte Datei: GPU015",3);
        UnterrichtParserComponent parser5 = new UnterrichtParserComponent("Unterricht-Parser", "Benötigte Datei: GPU001");
        ParserComponent parser6 = new ParserComponent("Ferien-Parser", "Benötigte Datei: GPU018",5);
        VertretungsParserComponent parser7 = new VertretungsParserComponent("Vertretungs-Parser", "Benötigte Datei: GPU014");

        hl.add(parser, parser2, parser3, parser4);
        hl2.add(parser5, parser6, parser7);
        hl.setSizeFull();
        hl2.setSizeFull();
        vl.add(p1, p2, p3, p4, p5, p6, p7);
        vl.setSpacing(false);
        vl.setPadding(false);
        add(h1, vl, hl, hl2);
        setSizeFull();
    }




}
