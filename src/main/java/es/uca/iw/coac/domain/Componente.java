package es.uca.iw.coac.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "componentes")
public class Componente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 60)
    private String rol;

    @ManyToOne(optional = false)
    @JoinColumn(name = "agrupacion_id", nullable = false)
    private Agrupacion agrupacion;

    public Componente() {
    }

    public Componente(String nombre, String rol, Agrupacion agrupacion) {
        this.nombre = nombre;
        this.rol = rol;
        this.agrupacion = agrupacion;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public Agrupacion getAgrupacion() {
        return agrupacion;
    }

    public void setAgrupacion(Agrupacion agrupacion) {
        this.agrupacion = agrupacion;
    }
}