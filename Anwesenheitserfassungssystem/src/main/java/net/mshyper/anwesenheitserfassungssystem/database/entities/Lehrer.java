package net.mshyper.anwesenheitserfassungssystem.database.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.ColumnDefault;
/**
 * JPA Entität,
 * stellt die Einträge der Lehrertabelle dar.
 */
@Entity
@Table(name = "lehrer")
public class Lehrer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    private Integer id;

    @NotNull
    @Lob
    @Column(name = "vorname", nullable = false)
    private String vorname;

    @NotNull
    @Lob
    @Column(name = "nachname", nullable = false)
    private String nachname;

    @Size(max = 8)
    @NotNull
    @Column(name = "Kuerzel", nullable = false, length = 8)
    private String kuerzel;

    @Size(max = 255)
    @Column(name = "password_hash")
    private String passwordHash;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "admin", nullable = false)
    private Boolean admin = false;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "rfid")
    private Rfid rfid;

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

    public String getKuerzel() {
        return kuerzel;
    }

    public void setKuerzel(String kuerzel) {
        this.kuerzel = kuerzel;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Boolean getAdmin() {
        return admin;
    }

    public void setAdmin(Boolean admin) {
        this.admin = admin;
    }

    public Rfid getRfid() {
        return rfid;
    }

    public void setRfid(Rfid rfid) {
        this.rfid = rfid;
    }

}