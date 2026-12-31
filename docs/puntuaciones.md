# Puntuaciones (issue 42)

- El administrador configura criterios en `/criterios` y consulta o rectifica en `/puntuaciones`.
- El vocal puntúa en `/puntuar`. Necesita una cuenta con rol JURADO y el mismo correo que su persona del jurado.
- Solo vocales titulares y suplentes de un jurado activo. Una puntuación enviada no la cambia el vocal.
- Las rectificaciones quedan en `HISTORIAL_PUNTUACION` (tabla añadida al modelo) con nota anterior, autor, fecha y motivo.
- Un criterio ya puntuado no se modifica.
