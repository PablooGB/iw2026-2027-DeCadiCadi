# Gestión de ediciones (issue 37)

El administrador crea, consulta y modifica ediciones en `/ediciones`.

- El año identifica la edición y no se puede cambiar ni repetir.
- Estados: en preparación, inscripción abierta, en curso y finalizada (pendientes de acordar en equipo).
- Pendiente: asociar las agrupaciones (issue 34), con un `@ManyToOne` desde `Agrupacion` a `Edicion`.
