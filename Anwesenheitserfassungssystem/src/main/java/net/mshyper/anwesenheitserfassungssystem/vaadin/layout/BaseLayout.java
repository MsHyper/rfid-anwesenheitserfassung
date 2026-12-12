package net.mshyper.anwesenheitserfassungssystem.vaadin.layout;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.theme.lumo.LumoUtility;
import net.mshyper.anwesenheitserfassungssystem.vaadin.security.SecurityService;


/**
 * Eine abstrakte Klasse, die die Basisfunktionen der unterschiedlichen Layouts für meine Anwendung implementiert.
 */
public abstract class BaseLayout extends AppLayout {

    /**
     * Implementation des Security-Services
     */
    protected final SecurityService securityService;

    /**
     * Der Konstruktor der Klasse erstellt die Anordnung der einzelnen Elemente und initialisiert den Security-Service.
     * @param securityService Die Instanz von {@link SecurityService} durch Spring gemanagt
     */
    public BaseLayout(SecurityService securityService) {
        this.securityService = securityService;
        headerInit();

    }

    /**
     * Erstellt die Struktur der Navigationsleiste des Layouts.
     */
    protected void headerInit(){
        DrawerToggle toggle = new DrawerToggle();
        HorizontalLayout headline = configureHeadline();
        Div loginDiv = loginDiv();

        var header = new HorizontalLayout();
        header.add(toggle, headline, loginDiv);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.expand(headline);
        header.setWidthFull();

        addToNavbar(header);
    }

    /**
     * Erstellt ein {@link Div} für die Abmeldung.
     * @return Das entsprechend Div Element
     */
    protected Div loginDiv(){
        var div = new Div();
        var userData = new HorizontalLayout();

        String user = securityService.getAuthenticatedUser().getUsername();
        Paragraph userName = new Paragraph(user);

        Button logout = new Button("Abmelden", e -> securityService.logout());
        userData.add(
                userName,
                logout
        );
        div.add(
                userData
        );

        div.addClassNames(
                LumoUtility.Margin.MEDIUM
        );

        return div;
    }

    /**
     * Erstellt und konfiguriert die Kopfzeile (Headline) des Layouts.
     * Diese Methode muss in den abgeleiteten Klassen implementiert werden,
     * da sich die Überschrift in den unterschiedlichen Layouts unterscheidet.
     * @return Ein {@link HorizontalLayout}, das die Überschrift beinhaltet
     */
    protected abstract HorizontalLayout configureHeadline();

    /**
     * Erstellt die Seitennavigationsleiste ({@link SideNav}) für das Layout.
     * Diese Methode muss in den abgeleiteten Klassen implementiert werden,
     * da sich die Seitennavigationsleiste in den Layouts unterscheidet.
     * @return Ein {@link SideNav} für das jeweilige Layout
     */
    protected abstract SideNav getSideNav();


}
