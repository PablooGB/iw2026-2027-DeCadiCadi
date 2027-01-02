package es.uca.iw.decadicadi.inscripcion;

import java.time.LocalDateTime;

import es.uca.iw.decadicadi.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "historial_inscripcion")
public class HistorialInscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historial")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_inscripcion", nullable = false, updatable = false)
    private Inscripcion inscripcion;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_usuario", nullable = false, updatable = false)
    private Usuario usuario;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fecha;

    @Column(nullable = false, length = 50, updatable = false)
    private String accion;

    @Column(columnDefinition = "text", updatable = false)
    private String datosAnteriores;

    @Column(columnDefinition = "text", updatable = false)
    private String datosNuevos;

    protected HistorialInscripcion() {
    }

    HistorialInscripcion(Inscripcion inscripcion, Usuario usuario, String accion,
            String anteriores, String nuevos) {
        this.inscripcion = inscripcion;
        this.usuario = usuario;
        this.fecha = LocalDateTime.now();
        this.accion = accion;
        this.datosAnteriores = anteriores;
        this.datosNuevos = nuevos;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getAccion() {
        return accion;
    }

    public String getDatosAnteriores() {
        return datosAnteriores;
    }

    public String getDatosNuevos() {
        return datosNuevos;
    }
}
