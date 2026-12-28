package es.uca.iw.decadicadi.repertorio;

import java.time.LocalDateTime;

import es.uca.iw.decadicadi.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

// Sin métodos de modificación: una versión guardada no se sobrescribe
@Entity
@Table(name = "version_composicion",
        uniqueConstraints = @UniqueConstraint(columnNames = { "id_composicion", "numero_version" }))
public class VersionComposicion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_version")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_composicion", nullable = false, updatable = false)
    private Composicion composicion;

    @Column(name = "numero_version", nullable = false, updatable = false)
    private int numero;

    @Column(columnDefinition = "text", updatable = false)
    private String letra;

    @Column(columnDefinition = "text", updatable = false)
    private String contenido;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false, updatable = false)
    private Usuario usuario;

    @Column(name = "motivo_cambio", updatable = false)
    private String motivo;

    protected VersionComposicion() {
    }

    VersionComposicion(Composicion composicion, int numero, String letra, String contenido,
            Usuario usuario, String motivo) {
        this.composicion = composicion;
        this.numero = numero;
        this.letra = letra;
        this.contenido = contenido;
        this.usuario = usuario;
        this.motivo = motivo;
        this.fechaCreacion = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public int getNumero() {
        return numero;
    }

    public String getLetra() {
        return letra;
    }

    public String getContenido() {
        return contenido;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getMotivo() {
        return motivo;
    }
}
