
package es.uca.iw.decadicadi.participacion;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.edicion.EstadoEdicion;
import es.uca.iw.decadicadi.modalidad.Modalidad;
import es.uca.iw.decadicadi.persona.Persona;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class DetalleParticipacionRepositoryTest {

    @Autowired
    private DetalleParticipacionRepository repositorio;

    @Autowired
    private EntityManager entityManager;

    @Test
    void buscarDetallesActivosPorAgrupacionSoloDevuelveLosDetallesActivosDeEsaAgrupacion() {

        // 1. Crear y guardar la edición.
        Edicion edicion = new Edicion(
                2027,
                "Edición de prueba",
                EstadoEdicion.EN_PREPARACION
        );
        entityManager.persist(edicion);

        // 2. Crear y guardar dos agrupaciones.
        Agrupacion agrupacion1 = new Agrupacion(
                edicion,
                "Agrupación de prueba 1",
                Modalidad.CHIRIGOTA
        );

        Agrupacion agrupacion2 = new Agrupacion(
                edicion,
                "Agrupación de prueba 2",
                Modalidad.COMPARSA
        );

        entityManager.persist(agrupacion1);
        entityManager.persist(agrupacion2);

        // 3. Crear y guardar tres personas.
        Persona personaActiva = new Persona(
                "Ana", "García", null, "ana@test.com"
        );

        Persona personaInactiva = new Persona(
                "Luis", "Pérez", null, "luis@test.com"
        );

        Persona personaOtraAgrupacion = new Persona(
                "María", "López", null, "maria@test.com"
        );

        entityManager.persist(personaActiva);
        entityManager.persist(personaInactiva);
        entityManager.persist(personaOtraAgrupacion);

        // 4. Crear y guardar un tipo de participación.
        TipoParticipacion tipo = new TipoParticipacion(
                "COMPONENTE",
                "Participante de la agrupación"
        );
        entityManager.persist(tipo);

        // 5. Crear las participaciones.
        Participacion participacionActiva = new Participacion(
                personaActiva,
                agrupacion1
        );

        Participacion participacionInactiva = new Participacion(
                personaInactiva,
                agrupacion1
        );

        Participacion participacionOtraAgrupacion = new Participacion(
                personaOtraAgrupacion,
                agrupacion2
        );

        // Dar de baja una de las participaciones.
        participacionInactiva.darDeBaja();

        entityManager.persist(participacionActiva);
        entityManager.persist(participacionInactiva);
        entityManager.persist(participacionOtraAgrupacion);

        // 6. Crear los detalles de las tres participaciones.
        DetalleParticipacion detalleActivo = new DetalleParticipacion(
                participacionActiva,
                tipo
        );

        DetalleParticipacion detalleInactivo = new DetalleParticipacion(
                participacionInactiva,
                tipo
        );

        DetalleParticipacion detalleOtraAgrupacion = new DetalleParticipacion(
                participacionOtraAgrupacion,
                tipo
        );

        entityManager.persist(detalleActivo);
        entityManager.persist(detalleInactivo);
        entityManager.persist(detalleOtraAgrupacion);

        // Asegurar que los datos se han insertado antes de consultar.
        entityManager.flush();
        entityManager.clear();

        // 7. Ejecutar la consulta del repositorio.
        List<DetalleParticipacion> resultados =
                repositorio.buscarDetallesActivosPorAgrupacion(
                        agrupacion1.getId()
                );

        // 8. Comprobar los resultados.
        assertEquals(1, resultados.size());

        DetalleParticipacion resultado = resultados.get(0);

        assertEquals(
                personaActiva.getId(),
                resultado.getParticipacion().getPersona().getId()
        );

        assertEquals(
                agrupacion1.getId(),
                resultado.getParticipacion().getAgrupacion().getId()
        );

        assertEquals(
            tipo.getId(),
            resultado.getTipoParticipacion().getId()
        );
    }
}
