package es.uca.iw.decadicadi.repertorio;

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

@Entity
@Table(name = "composicion")
public class Composicion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_composicion")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_repertorio", nullable = false, updatable = false)
    private Repertorio repertorio;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private TipoComposicion tipo;

    protected Composicion() {
    }

    Composicion(Repertorio repertorio, String nombre, TipoComposicion tipo) {
        this.repertorio = repertorio;
        cambiarDatos(nombre, tipo);
    }

    void cambiarDatos(String nombre, TipoComposicion tipo) {
        this.nombre = nombre;
        this.tipo = tipo;
    }

    public Repertorio getRepertorio() {
        return repertorio;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public TipoComposicion getTipo() {
        return tipo;
    }
}
