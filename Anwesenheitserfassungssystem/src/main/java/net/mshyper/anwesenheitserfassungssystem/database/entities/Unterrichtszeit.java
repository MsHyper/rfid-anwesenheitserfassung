package net.mshyper.anwesenheitserfassungssystem.database.entities;

import jakarta.persistence.*;

import java.time.LocalTime;

/**
 * JPA Entität,
 * stellt die Einträge der Unterrichtszeittabelle dar.
 */
@Entity
@Table(name = "unterrichtszeit")
public class Unterrichtszeit {

    @Id
    @Column(name = "ID", nullable = false)
    private Integer id;

    @Column(name = "Beginn", nullable = false)
    private LocalTime beginn;

    @Column(name = "Ende", nullable = false)
    private LocalTime ende;

    public Integer getId() {
        return id;
    }

    public String getIdAsString() {
        if(id == null) return null;
        return id.toString();
    }

    public void setIdAsString(String id) {
        this.id = Integer.parseInt(id);
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalTime getBeginn() {
        return beginn;
    }


    public void setBeginn(LocalTime beginn) {
        this.beginn = beginn;
    }


    public LocalTime getEnde() {
        return ende;
    }

    public void setEnde(LocalTime ende) {
        this.ende = ende;
    }

}