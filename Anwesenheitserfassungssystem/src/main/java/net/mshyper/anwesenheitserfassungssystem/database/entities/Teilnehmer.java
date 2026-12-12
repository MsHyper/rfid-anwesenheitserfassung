package net.mshyper.anwesenheitserfassungssystem.database.entities;

import jakarta.persistence.*;

import java.io.Serializable;
/**
 * JPA Entität,
 * stellt die Einträge der Teilnehmertabelle dar.
 */
@Entity
@Table(name = "teilnehmer")
@IdClass(Teilnehmer.class)
public class Teilnehmer implements Serializable {

    @Id
    @ManyToOne(cascade = CascadeType.MERGE, fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "Kid", nullable = false)
    private Kurs kid;

    @Id
    @ManyToOne(cascade = CascadeType.MERGE, fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "SID", nullable = false)
    private Schueler sid;

    public Kurs getKid() {
        return kid;
    }

    public void setKid(Kurs kid) {
        this.kid = kid;
    }

    public Schueler getSid() {
        return sid;
    }

    public void setSid(Schueler sid) {
        this.sid = sid;
    }

}