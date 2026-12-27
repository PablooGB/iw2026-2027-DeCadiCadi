package es.uca.iw.decadicadi.publicacion;

import java.time.LocalDateTime;

import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.fase.Fase;
import es.uca.iw.decadicadi.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "publicacion")
public class Publicacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_publicacion")
    private Long id;

    @Version
    private Long version;

    @ManyToOne(optional = false)
    @JoinColumn(name = "anio", nullable = false)
    private Edicion edicion;

    // Sin fase, la publicación se refiere a toda la edición
    @ManyToOne
    @JoinColumn(name = "id_fase")
    private Fase fase;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private TipoPublicacion tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoPublicacion estado;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario_creador", nullable = false)
    private Usuario creador;

    protected Publicacion() {
    }

    Publicacion(Edicion edicion, Fase fase, String titulo, TipoPublicacion tipo,
            Usuario creador) {
        this.edicion = edicion;
        this.fase = fase;
        this.titulo = titulo;
        this.tipo = tipo;
        this.creador = creador;
        this.estado = EstadoPublicacion.PENDIENTE_APROBACION;
        this.fechaCreacion = LocalDateTime.now();
    }

    void cambiarEstado(EstadoPublicacion estado) {
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public Edicion getEdicion() {
        return edicion;
    }

    public Fase getFase() {
        return fase;
    }

    public String getTitulo() {
        return titulo;
    }

    public TipoPublicacion getTipo() {
        return tipo;
    }

    public EstadoPublicacion getEstado() {
        return estado;
    }
}
