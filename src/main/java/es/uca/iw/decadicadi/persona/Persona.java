
package es.uca.iw.decadicadi.persona;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "persona")
public class Persona {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_persona")
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String nombre;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String apellidos;

    @Size(max = 20)
    @Column(name = "documento_identidad", length = 20)
    private String documentoIdentidad;

    @Email(message = "El email no tiene un formato válido")
    @Size(max = 150)
    @Column(length = 150)
    private String email;

    protected Persona() {
        // Constructor requerido por JPA
    }

    public Persona(String nombre, String apellidos,
                   String documentoIdentidad, String email) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.documentoIdentidad = documentoIdentidad;
        this.email = email;
    }

    public void cambiarDatos(String nombre, String apellidos,
                             String documentoIdentidad, String email) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.documentoIdentidad = documentoIdentidad;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getDocumentoIdentidad() {
        return documentoIdentidad;
    }

    public String getEmail() {
        return email;
    }
}
