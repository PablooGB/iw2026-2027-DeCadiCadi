# Fases y sesiones (issue 38)

El administrador las gestiona en `/fases`, según el modelo relacional.

- Fase: nombre y orden únicos por edición; fechas opcionales.
- Sesión: nombre único por fase, fecha, horas de inicio y fin obligatorias y lugar opcional.
- La sesión debe caer dentro de las fechas de su fase. Puede terminar de madrugada.
- Cualquier visitante consulta las sesiones de cada edición en `/calendario`.
