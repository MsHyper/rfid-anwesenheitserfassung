package net.mshyper.anwesenheitserfassungssystem.vaadin.layout;


import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
import net.mshyper.anwesenheitserfassungssystem.database.entities.Kurs;
import net.mshyper.anwesenheitserfassungssystem.database.repositories.KursRepository;
import net.mshyper.anwesenheitserfassungssystem.vaadin.security.SecurityService;
import org.springframework.stereotype.Component;

import java.util.List;
/**
 * Das Vaadin Layout für die Nutzeroberfläche, welches {@link BaseLayout} erweitert.
 */
@Component
@UIScope
public class MainLayout extends BaseLayout {

    /**
     * Das Repository, um die Kurstabelle der Datenbank abzufragen.
     */
    private final KursRepository krep;

    /**
     * Der Konstruktor ruft den Super-Konstruktor auf und übergibt die von Spring gemanagte {@link SecurityService} Instanz.
     * Außerdem wird noch das Attribut krep mit dem von Spring gemanagten {@link KursRepository} initialisiert.
     * @param securityService Durch Spring gemanagte Instanz von {@link SecurityService}
     * @param krep Durch Spring gemanagte Instanz von {@link KursRepository}
     */
    public MainLayout(SecurityService securityService, KursRepository krep) {
        super(securityService);
        this.krep = krep;
        addToDrawer(getSideNav());
    }

    /**
     * Deklariert, initialisiert und konfiguriert die Überschrift für das Layout.
     * @return Das {@link HorizontalLayout} mit der Überschrift des Layouts
     */
    @Override
    protected HorizontalLayout configureHeadline(){
        HorizontalLayout headline =  new HorizontalLayout();
        H1 name = new H1("AES");
        name.addClassNames(
                LumoUtility.Margin.MEDIUM,
                LumoUtility.FontSize.LARGE,
                LumoUtility.FontWeight.BOLD
        );
        headline.add(name);
        return headline;
    }

    /**
     * Deklariert, initialisiert und konfiguriert die Seitennavigationsleiste für das Layout.
     * @return Das {@link SideNav} mit den Navigationselementen des Layouts
     */
    @Override
    protected SideNav getSideNav() {
        String user = securityService.getAuthenticatedUser().getUsername();
        SideNav sideNav = new SideNav();

        if(user == null) {
            return sideNav;
        }
        boolean admin = securityService.getAuthenticatedUser().getAuthorities().stream().anyMatch(authority -> authority.getAuthority().toString().equals("ROLE_ADMIN"));
        if(admin == true){
            sideNav.addItem(new SideNavItem("Administrationsoberfläche", "/admin", VaadinIcon.COG.create()));
        }
        sideNav.addItem(new SideNavItem("Zuhause", "/", VaadinIcon.HOME.create()));

        List<Kurs> kurse = krep.findAllByLidKuerzel(user);

        for(Kurs kurs : kurse) {
            SideNavItem item = new SideNavItem(kurs.getKuerzel(), "kurs/" + kurs.getId(), VaadinIcon.BOOK.create());
            sideNav.addItem(item);

        }
        return sideNav;
    }
}
