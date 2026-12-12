package net.mshyper.anwesenheitserfassungssystem.vaadin.layout;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
import net.mshyper.anwesenheitserfassungssystem.vaadin.security.SecurityService;
import org.springframework.stereotype.Component;

/**
 * Das Vaadin Layout für die Administrationsoberfläche, welches {@link BaseLayout} erweitert.
 */

@Component
@UIScope
public class AdminLayout extends BaseLayout {

    /**
     * Der Konstruktor ruft den Super-Konstruktor auf und übergibt die von Spring gemanagte {@link SecurityService} Instanz.
     * @param securityService Durch Spring gemanagte Instanz von {@link SecurityService}
     */
    public AdminLayout(SecurityService securityService) {
        super(securityService);
        addToDrawer(getSideNav());
    }

    /**
     * Deklariert, initialisiert und konfiguriert die Überschrift für das Layout.
     * @return Das {@link HorizontalLayout} mit der Überschrift des Layouts
     */
    @Override
    protected HorizontalLayout configureHeadline(){
        HorizontalLayout headline =  new HorizontalLayout();
        H1 admin = new H1("ADMIN");
        admin.addClassNames(
                LumoUtility.Margin.MEDIUM,
                LumoUtility.FontSize.LARGE,
                LumoUtility.FontWeight.BOLD,
                LumoUtility.TextColor.WARNING
        );
        H2 name = new H2("AES");
        name.addClassNames(
                LumoUtility.Margin.MEDIUM,
                LumoUtility.FontSize.LARGE,
                LumoUtility.FontWeight.BOLD
        );
        headline.add(admin, name);
        return headline;
    }

    /**
     * Deklariert, initialisiert und konfiguriert die Seitennavigationsleiste für das Layout.
     * @return Das {@link SideNav} mit den Navigationselementen des Layouts
     */
    @Override
    protected SideNav getSideNav() {
        SideNav sideNav = new SideNav();
        sideNav.addItem(new SideNavItem("Nutzeroberfläche", "", VaadinIcon.ARROW_LEFT.create()));
        sideNav.addItem(new SideNavItem("Zuhause", "/admin", VaadinIcon.PENCIL.HOME_O.create()));
        sideNav.addItem(new SideNavItem("Parser", "/admin/parser", VaadinIcon.PENCIL.create()));
        sideNav.addItem(new SideNavItem("Kurse", "/admin/kurse", VaadinIcon.GROUP.create()));
        sideNav.addItem(new SideNavItem("Teilnehmer", "/admin/teilnehmer", VaadinIcon.USERS.create()));

        sideNav.addItem(new SideNavItem("Unterricht", "/admin/unterricht", VaadinIcon.CALENDAR_O.create()));
        sideNav.addItem(new SideNavItem("Anwesenheit", "/admin/anwesenheit", VaadinIcon.USERS.create()));

        sideNav.addItem(new SideNavItem("Lehrer", "/admin/lehrer", VaadinIcon.USER.create()));
        sideNav.addItem(new SideNavItem("Schüler", "/admin/schueler", VaadinIcon.USER.create()));
        sideNav.addItem(new SideNavItem("RFIDs", "admin/rfid", VaadinIcon.USER_CARD.create()));

        sideNav.addItem(new SideNavItem("Unterrichtszeiten", "admin/unterrichtszeit", VaadinIcon.CLOCK.create()));

        sideNav.addItem(new SideNavItem("Vertretungseinträge", "admin/vertretungseintrag", VaadinIcon.BULLETS.create()));


        return sideNav;
    }
}
