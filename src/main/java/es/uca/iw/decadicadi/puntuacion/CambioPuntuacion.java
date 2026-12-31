package es.uca.iw.decadicadi.puntuacion;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

// Rectificaciones del administrador: conserva la nota anterior
@Entity
@Table(name = "historial_puntuacion")
public class CambioPuntuacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_puntuacion", nullable = false)
    private Puntuacion puntuacion;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_criterio", nullable = false)
    private CriterioPuntuacion criterio;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal notaAnterior;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal notaNueva;

    @Column(nullable = false, length = 150)
    private String usuario;

    @Column(nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();

    @Column(nullable = false)
    private String motivo;

    protected CambioPuntuacion() {
    }

    CambioPuntuacion(DetallePuntuacion detalle, Puntuacion puntuacion, BigDecimal nueva,
            String usuario, String motivo) {
        this.puntuacion = puntuacion;
        this.criterio = detalle.getCriterio();
        this.notaAnterior = detalle.getNota();
        this.notaNueva = nueva;
        this.usuario = usuario;
        this.motivo = motivo;
    }

    public CriterioPuntuacion getCriterio() { return criterio; }
    public BigDecimal getNotaAnterior() { return notaAnterior; }
    public BigDecimal getNotaNueva() { return notaNueva; }
    public String getUsuario() { return usuario; }
    public LocalDateTime getFecha() { return fecha; }
    public String getMotivo() { return motivo; }
}
