package es.uca.iw.coac.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "agrupaciones")
public class Agrupacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Modalidad modalidad;

    @Column(name = "autor_letra", length = 120)
    private String autorLetra;

    @Column(name = "autor_musica", length = 120)
    private String autorMusica;

    @Column(length = 120)
    private String tipo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "edicion_id", nullable = false)
    private Edicion edicion;

    public Agrupacion() {
    }

    public Agrupacion(String nombre, Modalidad modalidad, String autorLetra,
                      String autorMusica, String tipo, Edicion edicion) {
        this.nombre = nombre;
        this.modalidad = modalidad;
        this.autorLetra = autorLetra;
        this.autorMusica = autorMusica;
        this.tipo = tipo;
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

    public Modalidad getModalidad() {
        return modalidad;
    }

    public void setModalidad(Modalidad modalidad) {
        this.modalidad = modalidad;
    }

    public String getAutorLetra() {
        return autorLetra;
    }

    public void setAutorLetra(String autorLetra) {
        this.autorLetra = autorLetra;
    }

    public String getAutorMusica() {
        return autorMusica;
    }

    public void setAutorMusica(String autorMusica) {
        this.autorMusica = autorMusica;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Edicion getEdicion() {
        return edicion;
    }

    public void setEdicion(Edicion edicion) {
        this.edicion = edicion;
    }
}