package net.mshyper.anwesenheitserfassungssystem.database.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import org.hibernate.Hibernate;

import java.io.Serializable;
import java.util.Objects;
/**
 * ID Klasse für die Teilnehmer Entität,
 * weil es sich um einen zusammengesetzten Primärschlüssel handelt.
 */
@Embeddable
public class TeilnehmerId implements Serializable {
    private static final long serialVersionUID = 2046053492027146427L;
    @Column(name = "KKuerzel", nullable = false, length = 8)
    private String kKuerzel;

    @Column(name = "SID", nullable = false)
    private Integer sid;

    public String getKKuerzel() {
        return kKuerzel;
    }

    public void setKKuerzel(String kKuerzel) {
        this.kKuerzel = kKuerzel;
    }

    public Integer getSid() {
        return sid;
    }

    public void setSid(Integer sid) {
        this.sid = sid;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        TeilnehmerId entity = (TeilnehmerId) o;
        return Objects.equals(this.kKuerzel, entity.kKuerzel) &&
                Objects.equals(this.sid, entity.sid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kKuerzel, sid);
    }

}