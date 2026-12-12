package net.mshyper.anwesenheitserfassungssystem.vaadin.components;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.FileBuffer;
import com.vaadin.flow.component.upload.receivers.FileData;
import net.mshyper.anwesenheitserfassungssystem.database.parser.UntisParserManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.io.File;
import java.time.LocalDate;
import java.util.function.Supplier;

/**
 * Universelles UI-Component, das ein Layout für jeden Parser erstellt.
 */
public class ParserComponent extends Div {
    /**
     * Upload-Component, um einen Dateiupload zu ermöglichen.
     */
    protected Upload untisData;

    /**
     * Button, um den Untis-Parser zu starten.
     */
    protected Button update;

    /**
     * Buffer, um die hochgeladene Datei zu speichern.
     */
    protected FileBuffer buffer;

    /**
     * Parser-ID für die Auswahl des Parsers.
     */
    protected int parserID;

    /**
     * Layout für die Anordnung der einzelnen Components.
     */
    protected VerticalLayout layout;

    /**
     * Überschrift des Parsers
     */
    protected H3 headline;

    /**
     * Paragraf zu Erklärung des Parsers
     */
    protected Paragraph ph;


    /**
     * Leerer Konstruktor für die Vererbung.
     */
    public ParserComponent() {}

    /**
     * Der Konstruktor führt die initParser Methode aus, um die einzelnen Attribute zu initialisieren und zu konfiguriert.
     * Außerdem wird die Anordnung der einzelnen UI-Components konfiguriert und die Methode für die Button-Logik aufgerufen.
     * @param headline Überschrift für den Parser
     * @param paragraph Erklärung für den Parser
     * @param parserID ID zur Auswahl des Parsers
     */

    public ParserComponent(String headline, String paragraph, int parserID) {
        this.parserID = parserID;
        initParser(headline, paragraph);

        buttonSetup(() -> null, () -> null, () -> null);

        layout.add(this.headline, ph, untisData, update);
        add(layout);
    }

    /**
     * Die initParser Methode deklariert und initialisiert die einzelnen Vaadin Components die
     * für den Parser benötigt werden.
     * @param headline Überschrift für den Parser
     * @param paragraph Erklärung für den Parser
     */
    protected void initParser(String headline, String paragraph) {
        buffer = new FileBuffer();
        layout = new VerticalLayout();
        this.headline = new H3(headline);
        ph = new Paragraph(paragraph);

        untisData = new Upload(buffer);
        untisData.setDropAllowed(true);
        untisData.setMaxFiles(1);
        untisData.setAcceptedFileTypes(".txt");
        untisData.addFileRejectedListener(event -> {
            String errorMessage = event.getErrorMessage();
            Notification.show(errorMessage);
        });


    }

    /**
     * Diese Methode initialisiert den Update-Button und konfiguriert dessen Logik.
     * Es wird die chooseParserMethode aufgerufen, um den Parser zu starten, wenn der Button geklickt wird.
     * Außerdem wird der Button so konfiguriert, dass er nicht nutzbar ist, wenn keine Datei hochgeladen ist.
     */
    protected void buttonSetup(Supplier<LocalDate> startDateSupplier, Supplier<LocalDate> endDateSupplier, Supplier<Boolean> formatSupplier) {
        update = new Button("Update");
        update.setEnabled(false);
        update.addClickListener(e -> {

            if(buffer.getFileData() != null){
                FileData fileData = buffer.getFileData();
                File file = fileData.getFile();
                try {
                    try {
                        UntisParserManager.chooseParser(file, parserID, startDateSupplier.get(), endDateSupplier.get(), formatSupplier.get());
                    } catch (DataIntegrityViolationException ex) {
                        Notification.show(ex.getMessage());
                    }
                    untisData.clearFileList();
                    update.setEnabled(false);
                } catch (Exception ex) {
                    Notification.show(ex.getMessage());
                }
            }
            return;
        });

        untisData.addAllFinishedListener(event -> {
            update.setEnabled(true);
        });

        untisData.addFileRemovedListener(event -> {
            update.setEnabled(false);
        });
    }
}
