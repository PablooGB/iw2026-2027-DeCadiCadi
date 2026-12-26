package es.uca.iw.decadicadi.fase;

import java.time.LocalDate;
import java.time.LocalTime;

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
@Table(name = "sesion", uniqueConstraints = @UniqueConstraint(columnNames = { "id_fase", "nombre" }))
public class Sesion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sesion")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_fase", nullable = false)
    private Fase fase;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private LocalTime horaInicio;

    // Si es anterior a la de inicio, la sesión acaba al día siguiente
    @Column(nullable = false)
    private LocalTime horaFin;

    @Column(length = 150)
    private String lugar;

    protected Sesion() {
    }

    Sesion(Fase fase) {
        this.fase = fase;
    }

    void planificar(String nombre, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin,
            String lugar) {
        this.nombre = nombre;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.lugar = lugar;
    }

    public Long getId() {
        return id;
    }

    public Fase getFase() {
        return fase;
    }

    public String getNombre() {
        return nombre;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public String getLugar() {
        return lugar;
    }
}
