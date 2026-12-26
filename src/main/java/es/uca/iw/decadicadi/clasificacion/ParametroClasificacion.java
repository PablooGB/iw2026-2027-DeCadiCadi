package es.uca.iw.decadicadi.clasificacion;

import java.math.BigDecimal;

import es.uca.iw.decadicadi.fase.Fase;
import es.uca.iw.decadicadi.modalidad.TipoValor;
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
@Table(name = "parametro_clasificacion",
        uniqueConstraints = @UniqueConstraint(columnNames = { "id_fase", "nombre" }))
public class ParametroClasificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_parametro")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_fase", nullable = false)
    private Fase fase;

    @Column(nullable = false, length = 100)
    private String nombre;

    private String descripcion;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoValor tipoValor;

    protected ParametroClasificacion() {
    }

    ParametroClasificacion(Fase fase) {
        this.fase = fase;
    }

    void configurar(String nombre, String descripcion, BigDecimal valor, TipoValor tipoValor) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.valor = valor;
        this.tipoValor = tipoValor;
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

    public String getDescripcion() {
        return descripcion;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public TipoValor getTipoValor() {
        return tipoValor;
    }
}
