package net.mshyper.anwesenheitserfassungssystem.database.entities;

import jakarta.persistence.*;

import java.io.Serializable;

/**
 * JPA Entität,
 * stellt die Einträge der Anwesenheitstabelle dar.
 */
@Entity
@Table(name = "anwesenheit")
@IdClass(Anwesenheit.class)
public class Anwesenheit implements Serializable {

    @Id
    @ManyToOne(cascade = CascadeType.MERGE, fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "UID", nullable = false)
    private Unterricht uid;

    @Id
    @ManyToOne(cascade = CascadeType.MERGE, fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "SID", nullable = false)
    private Schueler sid;

    @Column(name = "verspaetung", nullable = true)
    private int verspaetung;

    public Unterricht getUid() {
        return uid;
    }

    public void setUid(Unterricht uid) {
        this.uid = uid;
    }

    public Schueler getSid() {
        return sid;
    }

    public void setSid(Schueler sid) {
        this.sid = sid;
    }

    public int getVerspaetung() {
        return verspaetung;
    }

    public void setVerspaetung(int verspaetung) {
        this.verspaetung = verspaetung;
    }

    public String getVerspaetungString() {
        return String.valueOf(verspaetung);
    }

    public void setVerspaetungString(String verspaetung) {
        this.verspaetung = Integer.parseInt(verspaetung);
    }

}