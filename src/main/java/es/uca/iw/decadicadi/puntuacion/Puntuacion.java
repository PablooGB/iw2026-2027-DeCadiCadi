package es.uca.iw.decadicadi.puntuacion;

import java.time.LocalDateTime;

import es.uca.iw.decadicadi.actuacion.Actuacion;
import es.uca.iw.decadicadi.jurado.MiembroJurado;
import jakarta.persistence.*;

@Entity
@Table(name = "puntuacion", uniqueConstraints =
        @UniqueConstraint(columnNames = { "id_miembro_jurado", "id_actuacion" }))
public class Puntuacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_puntuacion")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_miembro_jurado", nullable = false)
    private MiembroJurado miembro;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_actuacion", nullable = false)
    private Actuacion actuacion;

    @Column(name = "fecha_puntuacion", nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPuntuacion estado = EstadoPuntuacion.BORRADOR;

    protected Puntuacion() {
    }

    Puntuacion(MiembroJurado miembro, Actuacion actuacion) {
        this.miembro = miembro;
        this.actuacion = actuacion;
    }

    void cambiarEstado(EstadoPuntuacion estado) {
        this.estado = estado;
        this.fecha = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public MiembroJurado getMiembro() { return miembro; }
    public Actuacion getActuacion() { return actuacion; }
    public LocalDateTime getFecha() { return fecha; }
    public EstadoPuntuacion getEstado() { return estado; }
}
