package net.mshyper.anwesenheitserfassungssystem.vaadin.views.error;

import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.ErrorParameter;
import com.vaadin.flow.router.NotFoundException;
import com.vaadin.flow.router.RouteNotFoundError;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Diese Klasse erstellt die Weiterleitung an {@link ErrorView} bei Fehlern vom Typ {@link RouteNotFoundError}.
 */
public class CustomRouteNotFoundError extends RouteNotFoundError {

    /**
     * Leitet den Nutzer auf die {@link ErrorView} weiter.
     * @param event Von Vaadin ausgelöstes {@link BeforeEnterEvent}
     * @param parameter Von Vaadin übergebener {@link ErrorParameter}
     * @return Gibt den HTTP-Statuscode 404 (Not Found) zurück.
     */
    @Override
    public int setErrorParameter(BeforeEnterEvent event, ErrorParameter<NotFoundException> parameter) {
        event.rerouteTo(ErrorView.class);
        return HttpServletResponse.SC_NOT_FOUND;
    }
}
