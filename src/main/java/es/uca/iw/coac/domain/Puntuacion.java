package es.uca.iw.coac.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "puntuaciones", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"actuacion_id", "jurado_id"})
})
public class Puntuacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Double puntos;

    @Column(length = 500)
    private String comentario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "actuacion_id", nullable = false)
    private Actuacion actuacion;

    @ManyToOne(optional = false)
    @JoinColumn(name = "jurado_id", nullable = false)
    private Usuario jurado;

    public Puntuacion() {
    }

    public Puntuacion(Double puntos, String comentario, Actuacion actuacion, Usuario jurado) {
        this.puntos = puntos;
        this.comentario = comentario;
        this.actuacion = actuacion;
        this.jurado = jurado;
    }

    public Long getId() {
        return id;
    }

    public Double getPuntos() {
        return puntos;
    }

    public void setPuntos(Double puntos) {
        this.puntos = puntos;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public Actuacion getActuacion() {
        return actuacion;
    }

    public void setActuacion(Actuacion actuacion) {
        this.actuacion = actuacion;
    }

    public Usuario getJurado() {
        return jurado;
    }

    public void setJurado(Usuario jurado) {
        this.jurado = jurado;
    }
}