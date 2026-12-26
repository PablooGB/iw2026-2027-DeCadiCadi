package es.uca.iw.decadicadi.fase;

import java.time.LocalDate;

import es.uca.iw.decadicadi.edicion.Edicion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "fase", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "anio", "nombre" }),
        @UniqueConstraint(columnNames = { "anio", "orden" }) })
public class Fase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_fase")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "anio", nullable = false)
    private Edicion edicion;

    @Column(nullable = false, length = 50)
    private String nombre;

    @Column(nullable = false)
    private int orden;

    private LocalDate fechaInicio;
    private LocalDate fechaFin;

    protected Fase() {
    }

    Fase(Edicion edicion) {
        this.edicion = edicion;
    }

    void cambiarDatos(String nombre, int orden, LocalDate fechaInicio, LocalDate fechaFin) {
        this.nombre = nombre;
        this.orden = orden;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public Long getId() {
        return id;
    }

    public Edicion getEdicion() {
        return edicion;
    }

    public String getNombre() {
        return nombre;
    }

    public int getOrden() {
        return orden;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }
}
