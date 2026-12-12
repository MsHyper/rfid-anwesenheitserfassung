package net.mshyper.anwesenheitserfassungssystem.vaadin.views.admin;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Kurs;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Unterricht;
import com.vaadin.flow.component.ClickEvent;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.KursRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.UnterrichtRepository;
import net.mshyper.anwesenheitserfassungssystem.utilities.DatabaseOperationsAdminHome;
import net.mshyper.anwesenheitserfassungssystem.vaadin.layout.AdminLayout;

/**
 * Diese Klasse erstellt die Zuhause-Weboberfläche für die Administrationsoberfläche, welche größere Datenbankoperationen beinhaltet.
 * Kann nur von Administratoren aufgerufen werden.
 */
@Route(value = "/admin", layout = AdminLayout.class)
@RolesAllowed("ADMIN")
public class AdminHome extends VerticalLayout {

    /**
     * {@link Anchor}, zum Erstellen eines Download-Buttons für die Passwortgenerierung.
     */
    private Anchor passwordDownload;

    /**
     * Das Repository, um die Kurstabelle der Datenbank abzufragen.
     */
    private final KursRepository krep;

    /**
     * Das Repository, um die Unterrichtstabelle der Datenbank abzufragen.
     */
    private final UnterrichtRepository urep;

    /**
     * Eine Klasse, die alle Datenbankoperationen für die einzelnen Buttons erhält, jeweils mit Fehlermeldungsimplementierung.
     */
    private final DatabaseOperationsAdminHome dbop;

    /**
     * Der Konstruktor initialisiert urep, krep, und dbop. Es werden die einzelnen Methoden zum Erstellen der
     * einzelnen Buttons für die Datenbankoperationen erstellt und die Anordnung konfiguriert.
     * @param databaseOperationsAdminHome {@link DatabaseOperationsAdminHome} für die Datenbankoperationen
     * @param krep {@link KursRepository} zur Abfrage der Kursdaten
     * @param urep {@link UnterrichtRepository} zur Abfrage der Unterrichtsdaten
     */
    public AdminHome(DatabaseOperationsAdminHome databaseOperationsAdminHome, KursRepository krep, UnterrichtRepository urep) {
        this.urep = urep;
        this.dbop = databaseOperationsAdminHome;
        this.krep = krep;
        setSizeFull();
        Div div = passwords();
        Div div1 = deleteSegment();
        Div div2 = rFIDSegment();
        div.setSizeFull();
        div1.setSizeFull();
        div2.setSizeFull();
        HorizontalLayout hl = new HorizontalLayout();
        hl.setSizeFull();
        hl.add(div, div2);

        add(hl, div1);
    }

    /**
     * Erstellt ein {@link Div} mit den Buttons für das Löschen sowie das Generieren von Passwörtern
     * und konfiguriert das {@link ClickEvent} der Buttons.
     * @return {@link Div} mit den entsprechenden Elementen
     */
    private Div passwords(){
        H3 headline = new H3("Passwort-Operationen");

        Div passwordsSegment = new Div();
        VerticalLayout vl = new VerticalLayout();
        passwordsSegment.add(vl);

        Button delete = new Button("Alle Passwörter löschen");
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_PRIMARY);
        delete.addClickListener(e -> {
            dbop.deleteAllPasswords();
        });

        passwordDownload = new Anchor();
        passwordDownload.setEnabled(false);
        passwordDownload.getElement().setAttribute("download", true);
        passwordDownload.getElement().addEventListener("click", e -> {
            passwordDownload.remove();
            passwordDownload.setEnabled(false);

        });

        Button createPasswords = new Button("Automatisch Passwörter zuweisen");
        createPasswords.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
        createPasswords.addClickListener(e -> {
            passwordDownload.setHref(dbop.createPasswords());
            passwordDownload.setText("Passwortliste");
            passwordDownload.setEnabled(true);

        });

        Paragraph p = new Paragraph("Nur für Lehrer, die noch kein Passwort haben");
        p.addClassNames(
                LumoUtility.TextColor.DISABLED,
                LumoUtility.Margin.XSMALL,
                LumoUtility.Padding.SMALL
        );

        vl.add(headline, delete, p, createPasswords, passwordDownload);
        return passwordsSegment;

    }

    /**
     * Erstellt ein {@link Div} mit den Buttons für das automatische Zuweisen von RFIDs für Lehrer und Schüler
     * und konfiguriert das {@link ClickEvent} der Buttons.
     * @return {@link Div} mit den entsprechenden Elementen
     */
    private Div rFIDSegment(){
        Div rFIDSegment = new Div();
        VerticalLayout vl = new VerticalLayout();
        rFIDSegment.add(vl);
        vl.setSizeFull();
        H3 headline = new H3("RFID-Operationen");

        Button autoRFIDLehrer = new Button("RFID-Zuweisung für Lehrer");
        autoRFIDLehrer.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
        autoRFIDLehrer.addClickListener(e -> { dbop.autoRfidLehrer();

        });
        Button autoRFIDSchueler = new Button("RFID-Zuweisung für Schüler");
        autoRFIDSchueler.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
        autoRFIDSchueler.addClickListener(e -> { dbop.autoRfidSchueler();

        });
        vl.add(headline, autoRFIDLehrer, autoRFIDSchueler);


        return rFIDSegment;
    }

    /**
     * Erstellt ein {@link Div} mit den Buttons für diverse Löschungsoperationen für alle Datenbanktabellen
     * und konfiguriert das {@link ClickEvent} der Buttons.
     * @return {@link Div} mit den entsprechenden Elementen
     */
    private Div deleteSegment(){
        Div deleteSegment = new Div();
        VerticalLayout vlMain = new VerticalLayout();
        HorizontalLayout hl = new HorizontalLayout();
        HorizontalLayout hl2 = new HorizontalLayout();
        HorizontalLayout hl3 = new HorizontalLayout();

        H3 headline = new H3("Löschungsoperationen");
        Button deleteAll = new Button("Alles löschen");

        deleteAll.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        deleteAll.addClickListener(e -> { dbop.deleteAll();
        });


        vlMain.add( headline, deleteAll , hl, hl2, hl3);
        vlMain.setSizeFull();
        hl.setSizeFull();
        hl2.setSizeFull();
        hl3.setSizeFull();
        deleteSegment.add(vlMain);

        //Unterricht
        VerticalLayout vl1 = new VerticalLayout();
        H4 unterrichtHeadline = new H4("Unterricht");


        Button deleteInFuture = new Button("In Zukunft löschen");
        deleteInFuture.addThemeVariants(ButtonVariant.LUMO_WARNING, ButtonVariant.LUMO_ERROR);
        deleteInFuture.addClickListener(e -> {
            dbop.deleteUnterrichtInFuture();
        });

        Button deleteInPastWithoutAnwesenheit = new Button("Einträge ohne Anwesenheit löschen");
        deleteInPastWithoutAnwesenheit.addThemeVariants(ButtonVariant.LUMO_WARNING, ButtonVariant.LUMO_ERROR);

        deleteInPastWithoutAnwesenheit.addClickListener(e -> {
            dbop.deleteUnterrichtWithoutAnwesenheit();
        });

        Button deleteFuerKurs = new Button("Einträge von einem Kurse löschen");
        deleteFuerKurs.addThemeVariants(ButtonVariant.LUMO_WARNING, ButtonVariant.LUMO_ERROR);

        ComboBox<Kurs> kurse = new ComboBox<Kurs>();
        kurse.setItems(krep.findAll());
        kurse.setLabel("Kurs");
        kurse.setItemLabelGenerator(Kurs::getKuerzel);
        deleteFuerKurs.addClickListener(e -> {
            dbop.deleteUnterrichtByKurs(kurse.getValue());
            kurse.setValue(null);
        });

        Button deleteUnterricht = new Button("Unterricht löschen");
        deleteUnterricht.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        deleteUnterricht.addClickListener(e -> {
            dbop.deleteUnterricht();
        });

        vl1.add(unterrichtHeadline, deleteInFuture, deleteInPastWithoutAnwesenheit, kurse, deleteFuerKurs, deleteUnterricht);

        //Anwesenheit
        VerticalLayout vl2 = new VerticalLayout();
        H4 anweseheitHeadline = new H4("Anwesenheit");


        Button deleteAnwesenheit = new Button("Anwesenheit löschen");
        deleteAnwesenheit.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        deleteAnwesenheit.addClickListener(e -> {
            dbop.deleteAnwesenheit();
        });

        Button deleteAnwesenheitFuerKurs = new Button("Anwesenheit für einen Kurs löschen");
        deleteAnwesenheitFuerKurs.addThemeVariants(ButtonVariant.LUMO_WARNING, ButtonVariant.LUMO_ERROR);

        ComboBox<Kurs> kurse2 = new ComboBox<>();
        kurse2.setItems(krep.findAll());
        kurse2.setLabel("Kurs");
        kurse2.setItemLabelGenerator(Kurs::getKuerzel);
        deleteAnwesenheitFuerKurs.addClickListener(e -> {
            dbop.deleteAnwesenheitFuerKurs(kurse2.getValue());
            kurse2.setValue(null);
        });

        Button deleteAnwesenheitFuerUnterricht = new Button("Anwesenheit für Unterricht löschen");
        deleteAnwesenheitFuerUnterricht.addThemeVariants(ButtonVariant.LUMO_WARNING, ButtonVariant.LUMO_ERROR);

        ComboBox<Unterricht> unterricht = new ComboBox<>();
        unterricht.setItems(urep.findAll());
        unterricht.setLabel("Unterricht");
        unterricht.setItemLabelGenerator(unterricht1 -> {
            String label = unterricht1.getId() + " " + unterricht1.getKid().getKuerzel() + " " + unterricht1.getDatum().toString();
            return label;
        });
        deleteAnwesenheitFuerUnterricht.addClickListener(e -> {
            dbop.deleteAnwesenheitfuerUnterricht(unterricht.getValue());
            unterricht.setValue(null);
        });
        vl2.add(anweseheitHeadline, kurse2, deleteAnwesenheitFuerKurs, unterricht, deleteAnwesenheitFuerUnterricht, deleteAnwesenheit);


        //Teilnehmer
        VerticalLayout vl3 = new VerticalLayout();
        H4 teilnehmerHeadline = new H4("Teilnehmer");

        Button deleteTeilnehmer = new Button("Teilnehmer löschen");
        deleteTeilnehmer.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        deleteTeilnehmer.addClickListener(e -> {
            dbop.deleteTeilnehmer();
        });

        Button deleteTeilnehmerVonKurs = new Button("Teilnehmer eines Kurses löschen");
        deleteTeilnehmerVonKurs.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        ComboBox<Kurs> kurse3 = new ComboBox<>();
        kurse3.setItems(krep.findAll());
        kurse3.setLabel("Kurs");
        kurse3.setItemLabelGenerator(Kurs::getKuerzel);
        deleteTeilnehmerVonKurs.addClickListener(e -> {
            dbop.deleteTeilnehmerFuerKurs(kurse3.getValue());
            kurse3.setValue(null);
        });
        vl3.add(teilnehmerHeadline, kurse3, deleteTeilnehmerVonKurs, deleteTeilnehmer);

        //Kurs
        VerticalLayout vl4 = new VerticalLayout();
        H4 kursHeadline = new H4("Kurse");

        Button deleteKurs = new Button("Kurse löschen");
        deleteKurs.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        deleteKurs.addClickListener(e -> {
            dbop.deleteKurs();
        });
        vl4.add(kursHeadline, deleteKurs);

        //Lehrer
        VerticalLayout vl5 = new VerticalLayout();
        H4 lehrerHeadline = new H4("Lehrer");

        Button deleteLehrer = new Button("Lehrer löschen");
        deleteLehrer.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        deleteLehrer.addClickListener(e -> {
            dbop.deleteLehrer();
        });

        Button deleteLehrerUnused = new Button("Lehrer ohne zugewiesene Kurse und Unterricht löschen");
        deleteLehrerUnused.addThemeVariants(ButtonVariant.LUMO_WARNING, ButtonVariant.LUMO_ERROR);
        deleteLehrerUnused.addClickListener(e -> {
            dbop.deleteAllLehrerUnused();
        });
        vl5.add(lehrerHeadline, deleteLehrerUnused, deleteLehrer);


        //Schueler
        VerticalLayout vl6 = new VerticalLayout();
        H4 schuelerHeadline = new H4("Schüler");

        Button deleteSchueler = new Button("Schüler löschen");
        deleteSchueler.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        deleteSchueler.addClickListener(e -> {
            dbop.deleteSchueler();
        });

        Button deleteSchuelerUnused = new Button("Schüler ohne zugewiesene Kurse löschen");
        deleteSchuelerUnused.addThemeVariants(ButtonVariant.LUMO_WARNING, ButtonVariant.LUMO_ERROR);
        deleteSchuelerUnused.addClickListener(e -> {
            dbop.deleteAllSchuelerUnused();
        });
        vl6.add(schuelerHeadline, deleteSchuelerUnused, deleteSchueler);


        //RFID
        VerticalLayout vl7 = new VerticalLayout();
        H4 rFIDHeadline = new H4("RFID");

        Button deleteRFID = new Button("RFID-Daten löschen");
        deleteRFID.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        deleteRFID.addClickListener(e -> {
            dbop.deleteRFID();
        });
        vl7.add(rFIDHeadline, deleteRFID);

        //Unterrichtszeit
        VerticalLayout vl8 = new VerticalLayout();
        H4 unterrichtszeitHeadline = new H4("Unterrichtszeit");

        Button deleteUnterrichtszeit = new Button("Unterrichtszeit löschen");
        deleteUnterrichtszeit.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        deleteUnterrichtszeit.addClickListener(e -> {
            dbop.deleteUnterrichtszeit();
        });
        vl8.add(unterrichtszeitHeadline, deleteUnterrichtszeit);

        //Vertretungseinträge
        VerticalLayout vl9 = new VerticalLayout();
        H4 VertretungseintraegeHeadline = new H4("Vertretungseinträge");

        Button deleteVertretungseintrageInPast = new Button("Vertretungseinträge aus der Vergangenheit löschen");
        deleteVertretungseintrageInPast.addThemeVariants(ButtonVariant.LUMO_WARNING, ButtonVariant.LUMO_ERROR);
        deleteVertretungseintrageInPast.addClickListener(e -> {
            dbop.deleteVertretungseintraegeInPast();
        });

        Button deleteVertretungseintrage = new Button("Vertretungseinträge löschen");
        deleteVertretungseintrage.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        deleteVertretungseintrage.addClickListener(e -> {
            dbop.deleteVertretungseintraege();
        });
        vl8.add(VertretungseintraegeHeadline, deleteVertretungseintrageInPast, deleteVertretungseintrage);

        hl.add(vl1, vl2, vl3, vl4);
        hl2.add(vl5, vl6, vl7, vl8);
        hl3.add(vl9);
        return deleteSegment;
    }




}
