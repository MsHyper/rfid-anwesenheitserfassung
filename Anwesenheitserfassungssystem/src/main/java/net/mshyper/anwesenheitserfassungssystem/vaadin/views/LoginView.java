package net.mshyper.anwesenheitserfassungssystem.vaadin.views;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

/**
 * Login-Oberfläche der Weboberfläche
 */
@Route("login")
@PageTitle("Login | AES")
@AnonymousAllowed
public class  LoginView extends VerticalLayout implements BeforeEnterObserver {

    /**
     * {@link LoginForm} von Vaadin.
     */
    private final LoginForm loginform = new LoginForm();

    /**
     * Initialisiert und konfiguriert loginform und konfiguriert die Anordnung.
     */
    public LoginView() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        H1 heading1 = new H1("AES");

        loginform.setAction("login");
        loginform.addForgotPasswordListener(event -> {
            Notification.show("Wenden sie sich an den zuständigen Administrator oder Verantwortlichen, um ein neues Password zu erhalten", 10000, Notification.Position.TOP_CENTER).addClassName(LumoUtility.FontSize.LARGE);
        });

        add(
                heading1,
                loginform
        );
    }

    /**
     * Diese Methode wird vor dem Zugriff auf die Weboberfläche aufgerufen und überprüft, ob die Benutzerdaten zuvor falsch eingegeben wurden.
     * @param beforeEnterEvent Von Vaadin ausgelöstes {@link BeforeEnterEvent}
     */
    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {
        if(beforeEnterEvent.getLocation()


                .getQueryParameters()
                .getParameters()
                .containsKey("error")) {
            loginform.setError(true);
        }
    }
}
