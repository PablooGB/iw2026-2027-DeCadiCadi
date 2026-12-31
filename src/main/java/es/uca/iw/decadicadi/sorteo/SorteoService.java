package es.uca.iw.decadicadi.sorteo;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.agrupacion.AgrupacionRepository;
import es.uca.iw.decadicadi.fase.Fase;
import es.uca.iw.decadicadi.fase.FaseRepository;
import es.uca.iw.decadicadi.usuario.Usuario;
import es.uca.iw.decadicadi.usuario.UsuarioRepository;

@Service
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class SorteoService {

    private final SorteoRepository sorteos;
    private final AgrupacionSorteoRepository participantes;
    private final CabezaSerieRepository cabezas;
    private final FaseRepository fases;
    private final AgrupacionRepository agrupaciones;
    private final UsuarioRepository usuarios;

    public SorteoService(SorteoRepository sorteos, AgrupacionSorteoRepository participantes,
            CabezaSerieRepository cabezas, FaseRepository fases,
            AgrupacionRepository agrupaciones, UsuarioRepository usuarios) {
        this.sorteos = sorteos;
        this.participantes = participantes;
        this.cabezas = cabezas;
        this.fases = fases;
        this.agrupaciones = agrupaciones;
        this.usuarios = usuarios;
    }

    public List<Sorteo> listar(Long faseId) {
        return sorteos.findByFaseIdOrderByFechaAsc(faseId);
    }

    public List<AgrupacionSorteo> participantes(Long sorteoId) {
        return participantes.findBySorteoIdOrderByOrdenAsc(sorteoId);
    }

    public List<CabezaSerie> cabezas(Long faseId) {
        return cabezas.findByFaseIdOrderById(faseId);
    }

    public List<Agrupacion> agrupacionesDe(Integer anio) {
        return agrupaciones.findByEdicionAnioOrderByNombreAsc(anio);
    }

    // id == null significa alta; la fase de un sorteo no cambia
    @Transactional
    public Sorteo guardar(Long id, Long faseId, LocalDateTime fecha, String descripcion) {
        if (fecha == null || (descripcion != null && descripcion.length() > 255)) {
            throw new SorteoException("Indica la fecha (descripción de hasta 255 caracteres)");
        }
        Sorteo sorteo = id == null ? new Sorteo(fase(faseId)) : pendiente(id);
        sorteo.cambiarDatos(fecha, descripcion);
        return sorteos.save(sorteo);
    }

    @Transactional
    public void anular(Long id) {
        buscar(id).cambiarEstado(EstadoSorteo.ANULADO);
    }

    @Transactional
    public void incorporar(Long sorteoId, Long agrupacionId) {
        Sorteo sorteo = pendiente(sorteoId);
        Agrupacion agrupacion = agrupacion(agrupacionId, sorteo.getFase());
        if (participantes.existsById(new ParticipanteId(sorteoId, agrupacionId))) {
            throw new SorteoException("La agrupación ya está en el sorteo");
        }
        participantes.save(new AgrupacionSorteo(sorteo, agrupacion));
    }

    @Transactional
    public void retirar(Long sorteoId, Long agrupacionId) {
        pendiente(sorteoId);
        participantes.deleteById(new ParticipanteId(sorteoId, agrupacionId));
    }

    // Reparte al azar el orden; el resultado ya no se puede repetir
    @Transactional
    public void realizar(Long sorteoId) {
        Sorteo sorteo = pendiente(sorteoId);
        List<AgrupacionSorteo> lista = new ArrayList<>(participantes(sorteoId));
        if (lista.isEmpty()) {
            throw new SorteoException("Añade agrupaciones antes de sortear");
        }
        Collections.shuffle(lista, new SecureRandom());
        for (int i = 0; i < lista.size(); i++) {
            lista.get(i).asignar(i + 1);
        }
        sorteo.cambiarEstado(EstadoSorteo.REALIZADO);
    }

    @Transactional
    public CabezaSerie proponer(Long faseId, Long agrupacionId) {
        Fase fase = fase(faseId);
        // La preliminar es la fase de menor orden de la edición
        Fase primera = fases
                .findByEdicionAnioOrderByOrdenAsc(fase.getEdicion().getAnio()).get(0);
        if (!primera.getId().equals(fase.getId())) {
            throw new SorteoException("Solo hay cabezas de serie en la primera fase");
        }
        Agrupacion agrupacion = agrupacion(agrupacionId, fase);
        if (cabezas(faseId).stream()
                .anyMatch(c -> c.getAgrupacion().getId().equals(agrupacionId))) {
            throw new SorteoException("Esa agrupación ya está propuesta");
        }
        return cabezas.save(new CabezaSerie(agrupacion, fase));
    }

    @Transactional
    public void resolver(Long cabezaId, boolean validar) {
        CabezaSerie cabeza = cabeza(cabezaId);
        if (cabeza.getEstado() != EstadoCabeza.PENDIENTE) {
            throw new SorteoException("Esa propuesta ya está resuelta");
        }
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Usuario usuario = usuarios.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new SorteoException("No se ha encontrado tu usuario"));
        cabeza.resolver(validar ? EstadoCabeza.VALIDADA : EstadoCabeza.RECHAZADA, usuario);
    }

    @Transactional
    public void renunciar(Long cabezaId) {
        cabeza(cabezaId).renunciar();
    }

    private Sorteo buscar(Long id) {
        return sorteos.findById(id)
                .orElseThrow(() -> new SorteoException("El sorteo no existe"));
    }

    private Sorteo pendiente(Long id) {
        Sorteo sorteo = buscar(id);
        if (sorteo.getEstado() != EstadoSorteo.PENDIENTE) {
            throw new SorteoException("Solo se puede cambiar un sorteo pendiente");
        }
        return sorteo;
    }

    private Fase fase(Long id) {
        return fases.findById(id)
                .orElseThrow(() -> new SorteoException("La fase no existe"));
    }

    private CabezaSerie cabeza(Long id) {
        return cabezas.findById(id)
                .orElseThrow(() -> new SorteoException("La propuesta no existe"));
    }

    private Agrupacion agrupacion(Long id, Fase fase) {
        if (id == null) {
            throw new SorteoException("Selecciona una agrupación");
        }
        Agrupacion agrupacion = agrupaciones.findById(id)
                .orElseThrow(() -> new SorteoException("La agrupación no existe"));
        if (!agrupacion.getEdicion().getAnio().equals(fase.getEdicion().getAnio())) {
            throw new SorteoException("La agrupación es de otra edición");
        }
        return agrupacion;
    }
}
