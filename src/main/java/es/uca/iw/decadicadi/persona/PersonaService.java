
package es.uca.iw.decadicadi.persona;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.Validator;

@Service
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class PersonaService {

    private final PersonaRepository personas;
    private final Validator validator;

    public PersonaService(PersonaRepository personas, Validator validator) {
        this.personas = personas;
        this.validator = validator;
    }

    public List<Persona> listar() {
        return personas.findAllByOrderByApellidosAscNombreAsc();
    }

    public Persona buscar(Long id) {
        if (id == null) {
            throw new PersonaException("Selecciona una persona");
        }

        return personas.findById(id)
                .orElseThrow(() -> new PersonaException("La persona no existe"));
    }

    @Transactional
    public Persona guardar(Long id, String nombre, String apellidos,
                           String documentoIdentidad, String email) {

        String nombreLimpio = limpiar(nombre);
        String apellidosLimpios = limpiar(apellidos);
        String documentoLimpio = limpiar(documentoIdentidad);
        String emailLimpio = limpiar(email);

        if (nombreLimpio == null || apellidosLimpios == null) {
            throw new PersonaException(
                    "El nombre y los apellidos son obligatorios");
        }

        Persona persona = id == null
                ? new Persona(nombreLimpio, apellidosLimpios,
                        documentoLimpio, emailLimpio)
                : buscar(id);

        persona.cambiarDatos(nombreLimpio, apellidosLimpios,
                documentoLimpio, emailLimpio);

        validar(persona);
        validarDuplicados(persona);

        return personas.save(persona);
    }

    private void validar(Persona persona) {
        var errores = validator.validate(persona);

        if (!errores.isEmpty()) {
            throw new PersonaException(
                    errores.iterator().next().getMessage());
        }
    }

    private void validarDuplicados(Persona persona) {

        String documento = persona.getDocumentoIdentidad();
        String email = persona.getEmail();
        Long id = persona.getId();

        boolean documentoDuplicado = documento != null
                && (id == null
                    ? personas.existsByDocumentoIdentidad(documento)
                    : personas.existsByDocumentoIdentidadAndIdNot(documento, id));

        if (documentoDuplicado) {
            throw new PersonaException(
                    "Ya existe una persona con ese documento de identidad");
        }

        boolean emailDuplicado = email != null
                && (id == null
                    ? personas.existsByEmailIgnoreCase(email)
                    : personas.existsByEmailIgnoreCaseAndIdNot(email, id));

        if (emailDuplicado) {
            throw new PersonaException(
                    "Ya existe una persona con ese email");
        }
    }

    private String limpiar(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }

        return valor.strip();
    }
}
