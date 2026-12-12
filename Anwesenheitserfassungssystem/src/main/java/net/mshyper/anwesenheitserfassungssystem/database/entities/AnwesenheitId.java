package net.mshyper.anwesenheitserfassungssystem.database.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import org.hibernate.Hibernate;

import java.io.Serializable;
import java.util.Objects;

/**
 * ID-Klasse für die Anwesenheit Entität,
 * weil es sich um einen zusammengesetzten Primärschlüssel handelt.
 */
@Embeddable
public class AnwesenheitId implements Serializable {
    private static final long serialVersionUID = 1744527468817265054L;
    @Column(name = "UID", nullable = false)
    private Integer uid;

    @Column(name = "SID", nullable = false)
    private Integer sid;

    public Integer getUid() {
        return uid;
    }

    public void setUid(Integer uid) {
        this.uid = uid;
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
        AnwesenheitId entity = (AnwesenheitId) o;
        return Objects.equals(this.uid, entity.uid) &&
                Objects.equals(this.sid, entity.sid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uid, sid);
    }

}