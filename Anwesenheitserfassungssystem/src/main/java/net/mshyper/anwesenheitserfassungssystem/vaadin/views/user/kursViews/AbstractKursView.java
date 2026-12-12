package net.mshyper.anwesenheitserfassungssystem.vaadin.views.user.kursViews;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.theme.lumo.LumoUtility;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Kurs;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.AnwesenheitRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.KursRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.TeilnehmerRepository;
import net.mshyper.anwesenheitserfassungssystem.vaadin.security.SecurityService;
import net.mshyper.anwesenheitserfassungssystem.vaadin.views.error.ErrorView;


/**
 * Eine abstrakte Klasse, die die Grundstruktur von {@link KursView}, {@link SchuelerKursView}, {@link SchuelerView} und  {@link UnterrichtStundeView} angibt.
 * @param <T> Die Klasse, für die das {@link Grid} erstellt werden soll
 */
public abstract class AbstractKursView<T> extends VerticalLayout implements BeforeEnterObserver, HasDynamicTitle {

    /**
     * Der von Spring gemanagte Security-Service.
     */
    protected final SecurityService securityService;

    /**
     * Das Repository, um die Kurstabelle der Datenbank abzufragen.
     */
    protected final KursRepository krep;

    /**
     * Das Repository, um die Teilnehmertabelle der Datenbank abzufragen.
     */
    protected final TeilnehmerRepository trep;

    /**
     * Das Repository, um die Anwesenheitstabelle der Datenbank abzufragen.
     */
    protected final AnwesenheitRepository arep;

    /**
     * Der Titel der Weboberfläche, der im Browser-Tab angezeigt wird.
     */
    protected String titel;

    /**
     * Name des Kurses oder des Schülers.
     */
    protected H1 name;

    /**
     * Zeigt Anzahl der Teilnehmer des Kurses an.
     */
    protected H2 teilenehmerAnzahl;

    /**
     * Paragraf für die Titel-Elemente der Weboberfläche.
     */
    protected Paragraph headline;

    /**
     * Ein {@link HorizontalLayout}, das verwendet wird, um wichtige Informationen wie Titel und Untertitel anzuordnen.
     */
    protected HorizontalLayout titleBar;

    /**
     * das verwendet wird, um den Navigations- sowie Update-Button anzuordnen.
     */
    protected HorizontalLayout buttons;

    /**
     * Der von der Weboberfläche aufgerufene Kurs.
     */
    protected Kurs kurs;

    /**
     * Die Tabelle zur Darstellung der Daten.
     */
    protected Grid<T> grid;

    /**
     * Der Konstruktor initialisiert die JPA Repositories und den Security-Service.
     * Außerdem werden Methoden aufgerufen, um die Struktur des Headers und der Tabelle festzulegen.
     * @param securityService {@link SecurityService} zum Anfragen von Nutzerinformationen
     * @param krep {@link KursRepository} zur Abfrage der Kursdaten
     * @param trep {@link TeilnehmerRepository} zur Abfrage der Teilnehmerdaten
     * @param arep {@link AnwesenheitRepository} zur Abfrage der Anwesenheitsdaten
     */
    public AbstractKursView(SecurityService securityService, KursRepository krep, TeilnehmerRepository trep, AnwesenheitRepository arep) {
        this.securityService = securityService;
        this.krep = krep;
        this.trep = trep;
        this.arep = arep;

        setSizeFull();
        initHeader();
        initGrid();
    }

    /**
     * Diese Methode initialisiert titleBar, buttons und headline, und konfiguriert die allgemeine Anordnung der Kopfzeile der Weboberfläche.
     * Außerdem wird der Update-Button konfiguriert.
     */
    protected void initHeader(){
        titleBar = new HorizontalLayout();

        Button updateButton = new Button(VaadinIcon.REFRESH.create());
        updateButton.addClickListener(e -> {
            loadGrid();
        });
        buttons = new HorizontalLayout(updateButton);

        headline = new Paragraph();
        headline.addClassName(
                LumoUtility.Margin.MEDIUM
        );
        name = new H1();
        name.addClassNames(
                LumoUtility.FontWeight.BOLD
        );
        headline.add(name);

        titleBar.add(headline);
        titleBar.expand(headline);
        titleBar.setWidthFull();
        titleBar.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        titleBar.addClassName(
                LumoUtility.Background.CONTRAST_10
        );
        add(buttons, titleBar);
    }

    /**
     * Erstellt ein {@link Paragraph} der die Teilnehmeranzahl des Kurses anzeigt.
     */
    protected void initTeilnehmerAnzahl(){
        Paragraph teilnehmerParagraph = new Paragraph();
        H2 icon = new H2(VaadinIcon.USERS.create());
        teilenehmerAnzahl = new H2("--");
        teilnehmerParagraph.add(icon, teilenehmerAnzahl);
        teilnehmerParagraph.addClassName(
                LumoUtility.Margin.MEDIUM
        );
        titleBar.add(teilnehmerParagraph);
    }

    /**
     * Setzt den Title-Tag für die Weboberfläche.
     * @return Das Titelattribut, um es als Titel der Weboberfläche festzulegen.
     */
    @Override
    public String getPageTitle() {
        return titel;
    }

    /**
     * Diese Methode wird vor dem Zugriff auf die Weboberfläche aufgerufen und verifiziert, dass der Nutzer berechtigt für den Zugriff ist.
     * Außerdem wird der Kurs initialisiert und die Informationen des entsprechenden Kurses geladen, sowie das Titelattribut initialisiert.
     * @param event Von Vaadin ausgelöstes {@link BeforeEnterEvent}
     */
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        int kid = Integer.parseInt(event.getRouteParameters().get("kid").get());
        kurs = krep.findById(kid);

        if(kurs != null) {
            if(!securityService.checkViewPermission(kurs)) {
                event.rerouteTo(ErrorView.class);
            } else {
                titel = kurs.getKuerzel() + " | AES";
                loadHeader();
                loadGrid();
            }

        } else {
            event.rerouteTo(ErrorView.class);
        }
    }

    /**
     * Abstrakte Methode, um das {@link Grid} zu konfigurieren.
     */
    protected abstract void initGrid();

    /**
     * Abstrakte Methode, um die Daten der Tabelle zu laden.
     */
    protected abstract void loadGrid();


    /**
     * Abstrakte Methode, um die Daten der Kopfzeile zu laden.
     */
    protected abstract void loadHeader();
}
