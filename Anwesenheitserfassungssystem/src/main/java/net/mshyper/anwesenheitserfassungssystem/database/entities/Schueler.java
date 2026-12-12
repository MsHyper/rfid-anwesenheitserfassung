package net.mshyper.anwesenheitserfassungssystem.database.entities;

import jakarta.persistence.*;
/**
 * JPA Entität,
 * stellt die Einträge der Schülertabelle dar.
 */
@Entity
@Table(name = "schueler")
public class Schueler {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    private Integer id;

    @Lob
    @Column(name = "Vorname", nullable = false)
    private String vorname;

    @Lob
    @Column(name = "Nachname", nullable = false)
    private String nachname;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "rfid")
    private Rfid rfid;

    @Column(name = "untisname")
    private String untisname;

    public Schueler() {
    }

    public Schueler(Integer id, String vorname, String nachname, Rfid rfid, String untisname) {
        this.id = id;
        this.vorname = vorname;
        this.nachname = nachname;
        this.rfid = rfid;
        this.untisname = untisname;
    }

    public Rfid getRfid() {
        return rfid;
    }

    public void setRfid(Rfid rfid) {
        this.rfid = rfid;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getVorname() {
        return vorname;
    }

    public void setVorname(String vorname) {
        this.vorname = vorname;
    }

    public String getNachname() {
        return nachname;
    }

    public void setNachname(String nachname) {
        this.nachname = nachname;
    }

    public String getUntisname() {
        return untisname;
    }

    public void setUntisname(String untisname) {
        this.untisname = untisname;
    }
}