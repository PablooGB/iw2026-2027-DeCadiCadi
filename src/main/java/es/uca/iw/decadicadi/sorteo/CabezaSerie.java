package es.uca.iw.decadicadi.sorteo;

import java.time.LocalDateTime;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.fase.Fase;
import es.uca.iw.decadicadi.usuario.Usuario;
import jakarta.persistence.*;

@Entity
@Table(name = "cabeza_serie", uniqueConstraints =
        @UniqueConstraint(columnNames = { "id_agrupacion", "id_fase" }))
public class CabezaSerie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cabeza_serie")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_agrupacion", nullable = false)
    private Agrupacion agrupacion;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_fase", nullable = false)
    private Fase fase;

    @ManyToOne
    @JoinColumn(name = "id_usuario_validador")
    private Usuario validador;

    private LocalDateTime fechaValidacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoCabeza estado = EstadoCabeza.PENDIENTE;

    @Column(nullable = false)
    private boolean renuncia;

    protected CabezaSerie() {
    }

    CabezaSerie(Agrupacion agrupacion, Fase fase) {
        this.agrupacion = agrupacion;
        this.fase = fase;
    }

    void resolver(EstadoCabeza estado, Usuario validador) {
        this.estado = estado;
        this.validador = validador;
        this.fechaValidacion = LocalDateTime.now();
    }

    void renunciar() {
        this.renuncia = true;
    }

    public Long getId() { return id; }
    public Agrupacion getAgrupacion() { return agrupacion; }
    public Usuario getValidador() { return validador; }
    public LocalDateTime getFechaValidacion() { return fechaValidacion; }
    public EstadoCabeza getEstado() { return estado; }
    public boolean isRenuncia() { return renuncia; }
}
