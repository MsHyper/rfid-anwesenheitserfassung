package net.mshyper.anwesenheitserfassungssystem.database.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;

/**
 * JPA Entität,
 * stellt die Einträge der LVertretungseintragtabelle dar.
 */
@Entity
@Table(name = "vertretungseintrag")
public class Vertretungseintrag {
    @Id
    @Column(name = "UID", nullable = false)
    private Integer id;

    @OneToOne(fetch = FetchType.EAGER, cascade = {CascadeType.MERGE, CascadeType.PERSIST}, optional = false)
    @JoinColumn(name = "UID", nullable = false)
    private Unterricht unterricht;

    @Size(max = 1)
    @NotNull
    @Column(name = "Vertretungsart", nullable = false, length = 1)
    private String vertretungsart;

    @Column(name = "Raum_Nummer")
    private Integer raumNummer;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "Bearbeitungszeit", nullable = false)
    private Instant bearbeitungszeit;


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Unterricht getUnterricht() {
        return unterricht;
    }

    public void setUnterricht(Unterricht unterricht) {
        setId(unterricht.getId());
        this.unterricht = unterricht;
    }


    public String getVertretungsart() {
        return vertretungsart;
    }

    public void setVertretungsart(String vertretungsart) {
        this.vertretungsart = vertretungsart;
    }

    public Integer getRaumNummer() {
        return raumNummer;
    }

    public void setRaumNummer(Integer raumNummer) {
        this.raumNummer = raumNummer;
    }

    public Instant getBearbeitungszeit() {
        return bearbeitungszeit;
    }

    public void setBearbeitungszeit(Instant bearbeitungszeit) {
        this.bearbeitungszeit = bearbeitungszeit;
    }

}