package es.uca.iw.decadicadi.entidad;

import java.time.LocalDate;

import es.uca.iw.decadicadi.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "usuario_entidad")
@IdClass(UsuarioEntidadId.class)
@Check(constraints = "fecha_fin is null or fecha_fin >= fecha_inicio") 
public class UsuarioEntidad {

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_entidad")
    private Entidad entidad;

    @Column(name = "tipo_autorizacion", length = 50)
    private String tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoAutorizacion estado;

    @Column(nullable = false)
    private LocalDate fechaInicio;

    private LocalDate fechaFin;

    protected UsuarioEntidad() {
    }

    UsuarioEntidad(Usuario usuario, Entidad entidad) {
        this.usuario = usuario;
        this.entidad = entidad;
    }

    void cambiarDatos(String tipo, EstadoAutorizacion estado, LocalDate fechaInicio,
            LocalDate fechaFin) {
        this.tipo = tipo;
        this.estado = estado;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    boolean vigenteEn(LocalDate dia) {
        return estado == EstadoAutorizacion.ACTIVA && !dia.isBefore(fechaInicio)
                && (fechaFin == null || !dia.isAfter(fechaFin));
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getTipo() {
        return tipo;
    }

    public EstadoAutorizacion getEstado() {
        return estado;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }
}
