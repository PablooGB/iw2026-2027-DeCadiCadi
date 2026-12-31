package es.uca.iw.decadicadi.sorteo;

import java.time.LocalDateTime;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import jakarta.persistence.*;

@Entity
@IdClass(ParticipanteId.class)
@Table(name = "agrupacion_sorteo", uniqueConstraints =
        @UniqueConstraint(columnNames = { "id_sorteo", "orden_resultante" }))
public class AgrupacionSorteo {

    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_sorteo")
    private Sorteo sorteo;

    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_agrupacion")
    private Agrupacion agrupacion;

    @Column(name = "numero_extraido")
    private Integer numero;

    @Column(name = "orden_resultante")
    private Integer orden;

    private LocalDateTime fechaAsignacion;

    protected AgrupacionSorteo() {
    }

    AgrupacionSorteo(Sorteo sorteo, Agrupacion agrupacion) {
        this.sorteo = sorteo;
        this.agrupacion = agrupacion;
    }

    void asignar(int posicion) {
        this.numero = posicion;
        this.orden = posicion;
        this.fechaAsignacion = LocalDateTime.now();
    }

    public Agrupacion getAgrupacion() { return agrupacion; }
    public Integer getNumero() { return numero; }
    public Integer getOrden() { return orden; }
}
