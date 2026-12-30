package es.uca.iw.coac.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "agrupaciones", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"edicion_id", "nombre"}),
    @UniqueConstraint(columnNames = {"edicion_id", "representante"})
})
public class Agrupacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Modalidad modalidad;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Categoria categoria = Categoria.ADULTOS;

    @Column(length = 120)
    private String localidad;

    @Column(length = 120)
    private String pena;

    @Column(name = "autor_letra", length = 120)
    private String autorLetra;

    @Column(name = "autor_musica", length = 120)
    private String autorMusica;

    @Column(length = 120)
    private String tipo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "edicion_id", nullable = false)
    private Edicion edicion;

    @Column(length = 50)
    private String representante;

    @Column(length = 4000)
    private String repertorio;

    @Column(length = 120)
    private String premio;

    @Column(nullable = false)
    private boolean publicarComponentes;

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

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public String getLocalidad() { return localidad; }
    public void setLocalidad(String localidad) { this.localidad = localidad; }
    public String getPena() { return pena; }
    public void setPena(String pena) { this.pena = pena; }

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

    public String getRepresentante() {
        return representante;
    }

    public void setRepresentante(String representante) {
        this.representante = representante;
    }

    public String getRepertorio() {
        return repertorio;
    }

    public void setRepertorio(String repertorio) {
        this.repertorio = repertorio;
    }

    public String getPremio() {
        return premio;
    }

    public void setPremio(String premio) {
        this.premio = premio;
    }

    public boolean isPublicarComponentes() {
        return publicarComponentes;
    }

    public void setPublicarComponentes(boolean publicarComponentes) {
        this.publicarComponentes = publicarComponentes;
    }
}
