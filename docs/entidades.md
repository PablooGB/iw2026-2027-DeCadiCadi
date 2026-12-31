# Entidades (issue 48)

El administrador las gestiona en `/entidades`.

- Datos: nombre, tipo y NIF/CIF obligatorios; correo, teléfono y dirección opcionales.
- El NIF/CIF es único y se guarda en mayúsculas. No se comprueba el dígito de control.
- Hay una autorización por pareja usuario-entidad; los cambios actualizan su estado y fechas.
- Estados de la autorización: activa y revocada (pendientes de acordar en equipo).
- `EntidadService.puedoGestionar` indica si el representante actual tiene una autorización vigente.
- Las inscripciones se gestionan por entidad (ver `inscripciones.md`).
