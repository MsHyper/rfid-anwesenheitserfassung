package net.mshyper.anwesenheitserfassungssystem.vaadin.views.user;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.theme.lumo.LumoUtility;

import com.vaadin.flow.component.html.Div;

import com.vaadin.flow.component.html.Span;

import com.vaadin.flow.component.button.Button;

import com.vaadin.flow.router.PageTitle;

import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Kurs;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.KursRepository;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.UnterrichtRepository;
import net.mshyper.anwesenheitserfassungssystem.vaadin.layout.MainLayout;
import net.mshyper.anwesenheitserfassungssystem.vaadin.security.SecurityService;

import java.util.List;

/**
 * Root-Pfad der Weboberfläche, zeigt die Kurse des angemeldeten Lehrers an.
 */
@Route(value = "/", layout = MainLayout.class)
@PageTitle("Home")
@PermitAll
public class MainView extends FlexLayout implements BeforeEnterObserver {

    /**
     * Das Repository, um die Kurstabelle der Datenbank abzufragen.
     */
    private final KursRepository krep;

    /**
     * Der von Spring gemanagte Security-Service, um dem aktuellen Nutzer zu erhalten.
     */
    private final SecurityService securityService;

    /**
     * Der Konstruktor initialisiert securityService und krep, und konfiguriert das FlexLayout.
     * @param krep {@link KursRepository} zur Abfrage der Kursdaten
     * @param securityService {@link SecurityService} zur Abfrage des aktuellen Benutzers
     */
    public MainView(KursRepository krep, SecurityService securityService) {
        this.securityService = securityService;
        this.krep = krep;
        setFlexWrap(FlexWrap.WRAP);
    }

    /**
     * Erstellt ein Info-Element zum Darstellen der Kursinformationen und fügt es zur Weboberfläche hinzu.
     * @param kurs {@link Kurs} Instanz des entsprechenden Kurses
     * @return {@link Div} mit den Kursinformationen
     */
    private Div createKursContainer(Kurs kurs) {
        Div container = new Div();
        container.getStyle().set("width", "30rem");
        container.addClassNames(
                LumoUtility.Background.BASE,
                LumoUtility.Display.FLEX,
                LumoUtility.FlexDirection.COLUMN,
                LumoUtility.Overflow.HIDDEN,
                LumoUtility.BorderRadius.MEDIUM,
                LumoUtility.BoxShadow.SMALL,
                LumoUtility.Gap.MEDIUM,
                LumoUtility.Margin.MEDIUM
        );

        Div text = new Div();
        text.addClassNames(
                LumoUtility.Display.FLEX,
                LumoUtility.FlexDirection.COLUMN,
                LumoUtility.Padding.MEDIUM);
        Span cardTitle = new Span(kurs.getKuerzel());
        cardTitle.addClassNames(
                LumoUtility.FontWeight.SEMIBOLD,
                LumoUtility.FontSize.LARGE);
        text.add(cardTitle);
        Span beschreibung = new Span(kurs.getKlasse());

        beschreibung.addClassNames(
                LumoUtility.FontSize.SMALL,
                LumoUtility.TextColor.SECONDARY);
        text.add(beschreibung);
        container.add(text);

        Div buttons = new Div();
        buttons.addClassNames(
                LumoUtility.Display.FLEX,
                LumoUtility.Gap.SMALL,
                "pb-s", "px-s");

        Button button = new Button("Unterricht");
        button.setThemeName("tertiary");
        button.addClickListener(e -> {
            UI.getCurrent().navigate("/kurs/" + kurs.getId());
        });
        button.addClassNames(LumoUtility.Margin.NONE);
        buttons.add(button);

        Button button2 = new Button("Schüler");
        button2.setThemeName("tertiary");
        button2.addClickListener(e -> {
            UI.getCurrent().navigate("/kurs/" + kurs.getId() + "/schueler");}
        );
        button2.addClassNames(LumoUtility.Margin.NONE);
        buttons.add(button2);
        container.add(buttons);

        return container;
    }

    /**
     * Löscht alle vorherigen Elemente der Weboberfläche und ruft die createKursContainer Methode
     * für jeden Kurs auf, den der aktuelle Benutzer (Lehrer) unterrichtet.
     * @param event Von Vaadin ausgelöstes {@link BeforeEnterEvent}
     */
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        removeAll();

        String username = securityService.getAuthenticatedUser().getUsername();
        List<Kurs> kurse = krep.findAllByLidKuerzel(username);

        kurse.forEach(kurs -> add(createKursContainer(kurs)));
    }


}
