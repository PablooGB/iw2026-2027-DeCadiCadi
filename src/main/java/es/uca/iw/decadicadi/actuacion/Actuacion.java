package es.uca.iw.decadicadi.actuacion;

import java.time.LocalTime;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.fase.Sesion;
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
@Table(name = "actuacion", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "id_sesion", "id_agrupacion" }),
        @UniqueConstraint(columnNames = { "id_sesion", "orden_actuacion" }) })
public class Actuacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_actuacion")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_sesion", nullable = false)
    private Sesion sesion;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_agrupacion", nullable = false)
    private Agrupacion agrupacion;

    @Column(name = "orden_actuacion", nullable = false)
    private int orden;

    private LocalTime horaPrevista;
    private LocalTime horaReal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoActuacion estado = EstadoActuacion.PROGRAMADA;

    protected Actuacion() {
    }

    Actuacion(Sesion sesion, Agrupacion agrupacion) {
        this.sesion = sesion;
        this.agrupacion = agrupacion;
    }

    void cambiarDatos(int orden, LocalTime horaPrevista, LocalTime horaReal,
            EstadoActuacion estado) {
        this.orden = orden;
        this.horaPrevista = horaPrevista;
        this.horaReal = horaReal;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public Sesion getSesion() {
        return sesion;
    }

    public Agrupacion getAgrupacion() {
        return agrupacion;
    }

    public int getOrden() {
        return orden;
    }

    public LocalTime getHoraPrevista() {
        return horaPrevista;
    }

    public LocalTime getHoraReal() {
        return horaReal;
    }

    public EstadoActuacion getEstado() {
        return estado;
    }
}
