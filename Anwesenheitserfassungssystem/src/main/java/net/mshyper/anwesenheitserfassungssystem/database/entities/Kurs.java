package net.mshyper.anwesenheitserfassungssystem.database.entities;

import jakarta.persistence.*;

/**
 * JPA Entität,
 * stellt die Einträge der Kurstabelle dar.
 */
@Entity
@Table(name = "kurs")
public class Kurs {

    @Column(name = "Kuerzel", nullable = false, length = 50)
    private String kuerzel;


    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "LID", nullable = false)
    private Lehrer lid;

    @Column(name = "klasse")
    private String klasse;

    @Id
    @Column(name = "kid")
    private Integer id;

    public String getKuerzel() {
        return kuerzel;
    }

    public void setKuerzel(String kuerzel) {
        this.kuerzel = kuerzel;
    }

    public Lehrer getLid() {
        return lid;
    }

    public void setLid(Lehrer lid) {
        this.lid = lid;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getKlasse() {
        return klasse;
    }

    public void setKlasse(String klasse) {
        this.klasse = klasse;
    }
}