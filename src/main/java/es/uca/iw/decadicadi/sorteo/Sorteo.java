package es.uca.iw.decadicadi.sorteo;

import java.time.LocalDateTime;

import es.uca.iw.decadicadi.fase.Fase;
import jakarta.persistence.*;

@Entity
@Table(name = "sorteo")
public class Sorteo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sorteo")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_fase", nullable = false)
    private Fase fase;

    @Column(name = "fecha_sorteo", nullable = false)
    private LocalDateTime fecha;

    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoSorteo estado = EstadoSorteo.PENDIENTE;

    protected Sorteo() {
    }

    Sorteo(Fase fase) {
        this.fase = fase;
    }

    void cambiarDatos(LocalDateTime fecha, String descripcion) {
        this.fecha = fecha;
        this.descripcion = descripcion;
    }

    void cambiarEstado(EstadoSorteo estado) {
        this.estado = estado;
    }

    public Long getId() { return id; }
    public Fase getFase() { return fase; }
    public LocalDateTime getFecha() { return fecha; }
    public String getDescripcion() { return descripcion; }
    public EstadoSorteo getEstado() { return estado; }
}
