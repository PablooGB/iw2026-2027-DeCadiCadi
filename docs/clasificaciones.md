# Clasificaciones (issue 43)

El administrador las calcula y consulta en `/clasificaciones`, por fase y modalidad.

Parámetros que se reconocen, por su nombre:

| Nombre | Tipo | Efecto |
|---|---|---|
| `Descartar extremas` | booleano | Quita la nota total mayor y menor de los vocales |
| `Arrastra puntos` | booleano | Suma el acumulado de la fase anterior |
| `Plazas`, `Plazas Comparsa` o `Agrupaciones que pasan` | numérico | Cuántas pasan en cada modalidad |
| `Puntuación mínima` | numérico | Acumulado necesario para pasar |

- Solo cuentan actuaciones realizadas y puntuaciones enviadas o rectificadas.
- Se restan las sanciones firmes impuestas desde el inicio de la fase hasta el de la siguiente.
- Desempate: puntos por pieza (nombre del criterio) siguiendo el orden de los criterios. Si siguen iguales, comparten posición. Falta validarlo con las bases de cada año.
- No se calcula si faltan puntuaciones: hacen falta al menos tantas como vocales titulares en activo.
- Columnas añadidas al modelo: `clasifica` y `detalle`.
