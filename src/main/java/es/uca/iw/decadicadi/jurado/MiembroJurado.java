package es.uca.iw.decadicadi.jurado;

import java.time.LocalDate;

import es.uca.iw.decadicadi.persona.Persona;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "miembro_jurado",
        uniqueConstraints = @UniqueConstraint(columnNames = { "id_jurado", "id_persona" }))
public class MiembroJurado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_miembro_jurado")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_jurado", nullable = false)
    private Jurado jurado;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_persona", nullable = false)
    private Persona persona;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Cargo cargo;

    @Column(nullable = false)
    private LocalDate fechaInicio;

    private LocalDate fechaFin;

    protected MiembroJurado() {
    }

    MiembroJurado(Jurado jurado, Persona persona) {
        this.jurado = jurado;
        this.persona = persona;
    }

    void cambiarDatos(Cargo cargo, LocalDate fechaInicio, LocalDate fechaFin) {
        this.cargo = cargo;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public Long getId() {
        return id;
    }

    public Jurado getJurado() {
        return jurado;
    }

    public Persona getPersona() {
        return persona;
    }

    public Cargo getCargo() {
        return cargo;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }
}
