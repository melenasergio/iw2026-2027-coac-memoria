package es.uca.iw.coac.domain;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "ediciones")
public class Edicion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Integer anio;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(name = "fecha_inicio_inscripcion")
    private LocalDate fechaInicioInscripcion;

    @Column(name = "fecha_fin_inscripcion")
    private LocalDate fechaFinInscripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoEdicion estado;

    @Column(length = 2000)
    private String bases;

    public Edicion() {
    }

    public Edicion(Integer anio, String nombre, LocalDate fechaInicioInscripcion,
                   LocalDate fechaFinInscripcion, EstadoEdicion estado) {
        this.anio = anio;
        this.nombre = nombre;
        this.fechaInicioInscripcion = fechaInicioInscripcion;
        this.fechaFinInscripcion = fechaFinInscripcion;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public Integer getAnio() {
        return anio;
    }

    public void setAnio(Integer anio) {
        this.anio = anio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public LocalDate getFechaInicioInscripcion() {
        return fechaInicioInscripcion;
    }

    public void setFechaInicioInscripcion(LocalDate fechaInicioInscripcion) {
        this.fechaInicioInscripcion = fechaInicioInscripcion;
    }

    public LocalDate getFechaFinInscripcion() {
        return fechaFinInscripcion;
    }

    public void setFechaFinInscripcion(LocalDate fechaFinInscripcion) {
        this.fechaFinInscripcion = fechaFinInscripcion;
    }

    public EstadoEdicion getEstado() {
        return estado;
    }

    public void setEstado(EstadoEdicion estado) {
        this.estado = estado;
    }

    public String getBases() {
        return bases;
    }

    public void setBases(String bases) {
        this.bases = bases;
    }
}
