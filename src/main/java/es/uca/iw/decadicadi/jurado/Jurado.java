package es.uca.iw.decadicadi.jurado;

import java.time.LocalDate;

import es.uca.iw.decadicadi.edicion.Edicion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "jurado")
public class Jurado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_jurado")
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "anio", nullable = false, unique = true)
    private Edicion edicion;

    private LocalDate fechaConstitucion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoJurado estado = EstadoJurado.PENDIENTE;

    protected Jurado() {
    }

    Jurado(Edicion edicion) {
        this.edicion = edicion;
    }

    void cambiarDatos(LocalDate fechaConstitucion, EstadoJurado estado) {
        this.fechaConstitucion = fechaConstitucion;
        this.estado = estado;
    }

    public Edicion getEdicion() {
        return edicion;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getFechaConstitucion() {
        return fechaConstitucion;
    }

    public EstadoJurado getEstado() {
        return estado;
    }
}
