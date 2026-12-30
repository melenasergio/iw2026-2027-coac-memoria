package es.uca.iw.coac.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "sesiones")
public class Sesion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Fase fase;

    private LocalDate fecha;

    @Column(nullable = false)
    private LocalTime hora = LocalTime.of(20, 0);

    @ManyToOne(optional = false)
    @JoinColumn(name = "edicion_id", nullable = false)
    private Edicion edicion;

    @Column(nullable = false)
    private boolean publicada;

    public Sesion() {
    }

    public Sesion(String nombre, Fase fase, LocalDate fecha, Edicion edicion) {
        this.nombre = nombre;
        this.fase = fase;
        this.fecha = fecha;
        this.edicion = edicion;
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

    public Fase getFase() {
        return fase;
    }

    public void setFase(Fase fase) {
        this.fase = fase;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }

    public Edicion getEdicion() {
        return edicion;
    }

    public void setEdicion(Edicion edicion) {
        this.edicion = edicion;
    }

    public boolean isPublicada() {
        return publicada;
    }

    public void setPublicada(boolean publicada) {
        this.publicada = publicada;
    }
}
