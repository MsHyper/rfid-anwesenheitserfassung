package net.mshyper.anwesenheitserfassungssystem.database.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;
/**
 * JPA Entität,
 * stellt die Einträge der Unterrichtstabelle dar.
 */
@Entity
@Table(name = "unterricht")
public class Unterricht {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    private Integer id;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "KID", nullable = false)
    private Kurs kid;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "LID", nullable = false)
    private Lehrer lid;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "UZID", nullable = false)
    private Unterrichtszeit uzid;

    @NotNull
    @Column(name = "Datum", nullable = false)
    private LocalDate datum;

    @NotNull
    @Column(name = "Raum_Nummer", nullable = false)
    private Integer raumNummer;

    @OneToOne(mappedBy = "unterricht", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Vertretungseintrag vertretungseintrag;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Kurs getKid() {
        return kid;
    }

    public void setKid(Kurs kid) {
        this.kid = kid;
    }

    public Lehrer getLid() {
        return lid;
    }

    public void setLid(Lehrer lid) {
        this.lid = lid;
    }

    public Unterrichtszeit getUzid() {
        return uzid;
    }

    public void setUzid(Unterrichtszeit uzid) {
        this.uzid = uzid;
    }

    public LocalDate getDatum() {
        return datum;
    }

    public void setDatum(LocalDate datum) {
        this.datum = datum;
    }

    public Integer getRaumNummer() {
        return raumNummer;
    }

    public void setRaumNummer(Integer raumNummer) {
        this.raumNummer = raumNummer;
    }

    public Vertretungseintrag getVertretungseintrag() {
        return vertretungseintrag;
    }

    public void setVertretungseintrag(Vertretungseintrag vertretungseintrag) {
        this.vertretungseintrag = vertretungseintrag;
    }

}