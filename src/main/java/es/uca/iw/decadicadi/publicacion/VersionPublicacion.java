package es.uca.iw.decadicadi.publicacion;

import java.time.LocalDateTime;

import org.hibernate.annotations.Check;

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
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "version_publicacion", uniqueConstraints = @UniqueConstraint(
        columnNames = { "id_publicacion", "numero_version" }))
@Check(constraints = "numero_version > 0")
public class VersionPublicacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_version")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_publicacion", nullable = false)
    private Publicacion publicacion;

    @Column(name = "numero_version", nullable = false)
    private int numero;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String contenido;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario_creador", nullable = false)
    private Usuario creador;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_aprobador")
    private Usuario aprobador;

    private LocalDateTime fechaAprobacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoVersion estado;

    protected VersionPublicacion() {
    }

    VersionPublicacion(Publicacion publicacion, int numero, String contenido, Usuario creador) {
        this.publicacion = publicacion;
        this.numero = numero;
        this.contenido = contenido;
        this.creador = creador;
        this.fechaCreacion = LocalDateTime.now();
        this.estado = EstadoVersion.PENDIENTE;
    }

    void aprobar(Usuario usuario) {
        this.aprobador = usuario;
        this.fechaAprobacion = LocalDateTime.now();
        this.estado = EstadoVersion.APROBADA;
    }

    public Publicacion getPublicacion() {
        return publicacion;
    }

    public int getNumero() {
        return numero;
    }

    public String getContenido() {
        return contenido;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public Usuario getCreador() {
        return creador;
    }

    public Usuario getAprobador() {
        return aprobador;
    }

    public LocalDateTime getFechaAprobacion() {
        return fechaAprobacion;
    }

    public EstadoVersion getEstado() {
        return estado;
    }
}
