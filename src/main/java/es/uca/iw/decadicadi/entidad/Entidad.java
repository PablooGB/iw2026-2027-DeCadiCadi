package es.uca.iw.decadicadi.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "entidad")
public class Entidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_entidad")
    private Long id;

    @Version
    private Long version;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(name = "tipo_entidad", nullable = false, length = 30)
    private String tipo;

    @Column(name = "nif_cif", nullable = false, unique = true, length = 20)
    private String nif;

    @Column(name = "email_contacto", length = 150)
    private String email;

    @Column(length = 20)
    private String telefono;

    private String direccion;

    protected Entidad() {
    }

    void cambiarDatos(String nombre, String tipo, String nif, String email, String telefono,
            String direccion) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.nif = nif;
        this.email = email;
        this.telefono = telefono;
        this.direccion = direccion;
    }

    static Entidad nueva() {
        return new Entidad();
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTipo() {
        return tipo;
    }

    public String getNif() {
        return nif;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getDireccion() {
        return direccion;
    }
}
