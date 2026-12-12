package net.mshyper.anwesenheitserfassungssystem.vaadin.views.error;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * Fehler-Weboberfläche, wird aufgerufen, wenn der Nutzer nicht die richtigen Berechtigungen hat oder die Seite nicht existiert.
 */
@Route(value = "error")
@AnonymousAllowed
public class ErrorView extends VerticalLayout {

    /**
     * Zeigt den Text "Ein Fehler ist aufgetreten" an.
     */
    public ErrorView() {
        H1 h1 = new H1("Ein Fehler ist aufgetreten");
        add(h1);
        setSizeFull();
    }
}
