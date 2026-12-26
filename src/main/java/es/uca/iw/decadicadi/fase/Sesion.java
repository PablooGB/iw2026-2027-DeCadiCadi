package es.uca.iw.decadicadi.fase;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "sesion", uniqueConstraints = @UniqueConstraint(columnNames = { "fase_id", "inicio" }))
public class Sesion {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "fase_id", nullable = false)
    private Fase fase;

    @Column(nullable = false)
    private LocalDateTime inicio;

    @Column(nullable = false, length = 100)
    private String lugar;

    protected Sesion() {
    }

    public Sesion(Fase fase, LocalDateTime inicio, String lugar) {
        this.fase = fase;
        planificar(inicio, lugar);
    }

    public void planificar(LocalDateTime inicio, String lugar) {
        this.inicio = inicio;
        this.lugar = lugar;
    }

    public UUID getId() {
        return id;
    }

    public Fase getFase() {
        return fase;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public String getLugar() {
        return lugar;
    }
}
