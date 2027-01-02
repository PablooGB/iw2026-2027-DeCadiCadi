# Gestión de personas (issue 35)

## Funcionalidad

La gestión de personas permite al administrador registrar y consultar las personas relacionadas con las agrupaciones del COAC.

La vista está disponible en `/gestion-personas` y permite:

- Consultar las personas registradas.
- Crear nuevas personas.
- Editar los datos de una persona existente.
- Consultar las agrupaciones en las que participa cada persona, incluyendo el estado de cada participación.

## Datos de una persona

| Campo | Obligatorio | Longitud máxima |
|---|---|---|
| Nombre | Sí | 100 caracteres |
| Apellidos | Sí | 150 caracteres |
| Documento de identidad | No | 20 caracteres |
| Email | No | 150 caracteres |

El email debe tener un formato válido.

## Validaciones

- El nombre y los apellidos son obligatorios.
- Se eliminan los espacios sobrantes al guardar los datos.
- El documento de identidad no puede estar duplicado.
- El email no puede estar duplicado, sin distinguir mayúsculas y minúsculas.
- Se comprueban las restricciones de longitud y el formato del email.

## Consulta de agrupaciones

Desde cada fila de la tabla de personas se puede abrir la opción **Ver agrupaciones**. La consulta reutiliza `ParticipacionService.listarPorPersona`, que obtiene las participaciones ordenadas por nombre de agrupación. Se muestra la agrupación, su modalidad y si la participación está activa o dada de baja. No se crea una relación duplicada entre Persona y Agrupacion: se utiliza la entidad Participacion existente.

## Acceso y permisos

La ruta `/gestion-personas` está protegida mediante `@RolesAllowed("ADMINISTRADOR")`.

Además, `PersonaService` y `ParticipacionService` aplican `@PreAuthorize("hasRole('ADMINISTRADOR')")`, por lo que las operaciones utilizadas por esta vista requieren el rol de administrador.

## Implementación

- `Persona`: entidad JPA que representa una persona.
- `PersonaRepository`: acceso a datos y comprobación de duplicados.
- `PersonaService`: lógica de negocio, validaciones y operaciones de guardado y consulta.
- `PersonasView`: interfaz Vaadin para consultar, crear, editar personas y consultar sus agrupaciones.
- `ParticipacionService`: consulta de participaciones asociadas a una persona.
- `PersonaException`: excepciones específicas de la gestión de personas.

Las personas se muestran ordenadas por apellidos y nombre.

## Pruebas

`PersonaServiceTest` incluye pruebas automatizadas para comprobar:

- Registro y modificación de personas.
- Registro sin documento de identidad ni email.
- Rechazo de nombre y apellidos vacíos.
- Detección de documentos de identidad duplicados.
- Detección de emails duplicados sin distinguir mayúsculas.
- Búsqueda de personas inexistentes.
- Restricción de acceso al servicio para usuarios que no sean administradores.

`ParticipacionServiceTest` comprueba la consulta de participaciones por persona y el rechazo de identificadores de persona inexistentes.

## Estado

La consulta de agrupaciones reutiliza el módulo de participaciones existente. La autoría de agrupaciones se gestiona por separado en el Issue #36.
