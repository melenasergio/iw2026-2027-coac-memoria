package es.uca.iw.coac.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "actuaciones", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"sesion_id", "orden"}),
    @UniqueConstraint(columnNames = {"sesion_id", "agrupacion_id"})
})
public class Actuacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer orden;

    @ManyToOne(optional = false)
    @JoinColumn(name = "sesion_id", nullable = false)
    private Sesion sesion;

    @ManyToOne(optional = false)
    @JoinColumn(name = "agrupacion_id", nullable = false)
    private Agrupacion agrupacion;

    public Actuacion() {
    }

    public Actuacion(Integer orden, Sesion sesion, Agrupacion agrupacion) {
        this.orden = orden;
        this.sesion = sesion;
        this.agrupacion = agrupacion;
    }

    public Long getId() {
        return id;
    }

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }

    public Sesion getSesion() {
        return sesion;
    }

    public void setSesion(Sesion sesion) {
        this.sesion = sesion;
    }

    public Agrupacion getAgrupacion() {
        return agrupacion;
    }

    public void setAgrupacion(Agrupacion agrupacion) {
        this.agrupacion = agrupacion;
    }
}