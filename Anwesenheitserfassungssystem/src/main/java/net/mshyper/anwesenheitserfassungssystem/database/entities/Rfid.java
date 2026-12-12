package net.mshyper.anwesenheitserfassungssystem.database.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
/**
 * JPA Entität,
 * stellt die Einträge der RFID-Tabelle dar.
 */
@Entity
@Table(name = "rfid")
public class Rfid {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Size(max = 10)
    @NotNull
    @Column(name = "rfid", nullable = false, length = 10)
    private String rfid;


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getRfid() {
        return rfid;
    }

    public void setRfid(String rfid) {
        this.rfid = rfid;
    }

}