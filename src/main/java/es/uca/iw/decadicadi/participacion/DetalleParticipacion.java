
package es.uca.iw.decadicadi.participacion;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "detalle_participacion")
public class DetalleParticipacion {

    @EmbeddedId
    private DetalleParticipacionId id;

    @MapsId("participacionId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns({
        @JoinColumn(name = "id_persona", referencedColumnName = "id_persona"),
        @JoinColumn(name = "id_agrupacion", referencedColumnName = "id_agrupacion")
    })
    private Participacion participacion;

    @MapsId("idTipoParticipacion")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_tipo_participacion", nullable = false)
    private TipoParticipacion tipoParticipacion;

    @Column(name = "es_portavoz", nullable = false)
    private boolean portavoz = false;

    @Column(name = "es_titular", nullable = false)
    private boolean titular = false;

    @Column(nullable = false)
    private boolean canta = false;

    @Column(nullable = false)
    private boolean habla = false;

    @Column(name = "toca_instrumento", nullable = false)
    private boolean tocaInstrumento = false;

    @Column(length = 100)
    private String instrumento;

    protected DetalleParticipacion() {
        // Constructor requerido por JPA
    }

    public DetalleParticipacion(
            Participacion participacion,
            TipoParticipacion tipoParticipacion) {
        this.participacion = participacion;
        this.tipoParticipacion = tipoParticipacion;
        this.id = new DetalleParticipacionId(
                participacion.getId(),
                tipoParticipacion.getId()
        );
    }

    public DetalleParticipacionId getId() {
        return id;
    }

    public Participacion getParticipacion() {
        return participacion;
    }

    public TipoParticipacion getTipoParticipacion() {
        return tipoParticipacion;
    }

    public boolean isPortavoz() {
        return portavoz;
    }

    public boolean isTitular() {
        return titular;
    }

    public boolean isCanta() {
        return canta;
    }

    public boolean isHabla() {
        return habla;
    }

    public boolean isTocaInstrumento() {
        return tocaInstrumento;
    }

    public String getInstrumento() {
        return instrumento;
    }
    public void cambiarCaracteristicas(
            boolean portavoz,
            boolean titular,
            boolean canta,
            boolean habla,
            boolean tocaInstrumento,
            String instrumento) {

        this.portavoz = portavoz;
        this.titular = titular;
        this.canta = canta;
        this.habla = habla;
        this.tocaInstrumento = tocaInstrumento;
        this.instrumento = instrumento;
    }
}
