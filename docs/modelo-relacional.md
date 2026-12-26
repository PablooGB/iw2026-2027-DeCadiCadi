# Modelo relacional de DeCadiCadi

**Proyecto:** Ingeniería Web 2026/2027  
**Repositorio:** `PablooGB/iw2026-2027-DeCadiCadi`  
**Issue:** #30 — Elaborar el modelo relacional de la base de datos  
**Estado:** Borrador de diseño para revisión del equipo

---

## 1. Objetivo

Este documento transforma el modelo Entidad-Relación global de DeCadiCadi en un modelo relacional. Se identifican las tablas, sus atributos, claves primarias (PK), claves foráneas (FK), restricciones de unicidad y reglas de integridad necesarias para gestionar el COAC.

El diseño se ha organizado en nueve bloques para mantener la misma estructura utilizada durante la revisión del modelo conceptual.

**Importante:** este documento recoge las decisiones tomadas durante el diseño. Todavía debe realizarse una revisión global de coherencia y una validación del equipo. No constituye todavía un esquema SQL ejecutable ni autoriza a implementar entidades JPA o migraciones.

## 2. Convenciones

- Los nombres de tablas se escriben en mayúsculas y en singular o según el nombre funcional acordado.
- Los identificadores artificiales utilizan el tipo `BIGINT`, salvo que se indique una clave natural.
- `PK`: clave primaria.
- `FK`: clave foránea.
- `UNIQUE`: restricción de unicidad.
- `NOT NULL`: atributo obligatorio.
- `CHECK`: condición que debe cumplir el valor.
- Los campos marcados como opcionales admiten `NULL`.
- `TEXT` se reserva para contenido o descripciones extensas.
- Los tipos y restricciones concretos deberán adaptarse al SGBD que se seleccione.

## 3. Modelo relacional por bloques

# Bloque 1. Ediciones, agrupaciones, personas y repertorio

### 3.1. EDICION

| Campo | Tipo | Restricciones |
|---|---|---|
| `anio` | INT | PK |
| `denominacion` | VARCHAR(100) | NOT NULL |
| `estado` | VARCHAR(30) | NOT NULL |
| `version` | BIGINT | Control de concurrencia |

El año identifica de forma natural una edición del concurso.

### 3.2. AGRUPACION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_agrupacion` | BIGINT | PK |
| `nombre` | VARCHAR(150) | NOT NULL |
| `modalidad` | VARCHAR(50) | NOT NULL |
| `anio` | INT | FK → EDICION(anio), NOT NULL |

**Restricción:** `UNIQUE(nombre, anio)`. El nombre no puede repetirse dentro de una misma edición. La modalidad se almacena como texto y sus valores válidos deberán controlarse en la aplicación o mediante una restricción de dominio.

### 3.3. PERSONA

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_persona` | BIGINT | PK |
| `nombre` | VARCHAR(100) | NOT NULL |
| `apellidos` | VARCHAR(150) | NOT NULL |
| `documento_identidad` | VARCHAR(20) | Opcional |
| `email` | VARCHAR(150) | Opcional |

### 3.4. PARTICIPACION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_persona` | BIGINT | PK, FK → PERSONA(id_persona) |
| `id_agrupacion` | BIGINT | PK, FK → AGRUPACION(id_agrupacion) |

**PK compuesta:** (`id_persona`, `id_agrupacion`). Resuelve la relación muchos a muchos entre personas y agrupaciones.

### 3.5. AUTORIA

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_autoria` | BIGINT | PK |
| `id_persona` | BIGINT | FK → PERSONA(id_persona), NOT NULL |
| `id_agrupacion` | BIGINT | FK → AGRUPACION(id_agrupacion), NOT NULL |
| `tipo_autoria` | VARCHAR(20) | NOT NULL |

**Restricción:** `UNIQUE(id_persona, id_agrupacion)`. Un registro representa la autoría de una persona para una agrupación; el tipo permite distinguir letra, música o ambas. La autoría no exige que la persona participe como componente. Se establece un máximo de dos personas autoras por agrupación; deberá garantizarse mediante lógica adicional o un mecanismo específico del SGBD.

### 3.6. CONTINUIDAD_HISTORICA

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_continuidad` | BIGINT | PK |
| `id_agrupacion_origen` | BIGINT | FK → AGRUPACION(id_agrupacion), NOT NULL |
| `id_agrupacion_sucesora` | BIGINT | FK → AGRUPACION(id_agrupacion), NOT NULL |
| `id_usuario_validador` | BIGINT | FK → USUARIO(id_usuario), opcional |
| `fecha_validacion` | TIMESTAMP | Opcional |

La continuidad es opcional y debe validarla un administrador. Cada agrupación puede tener como máximo una sucesora y una predecesora. Las restricciones de unicidad sobre origen y sucesora deben impedir relaciones duplicadas y múltiples continuidades incompatibles. Debe comprobarse que origen y sucesora corresponden a ediciones distintas y que no se relaciona una agrupación consigo misma.

### 3.7. REPERTORIO

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_repertorio` | BIGINT | PK |
| `id_agrupacion` | BIGINT | FK → AGRUPACION(id_agrupacion), NOT NULL, UNIQUE |

La unicidad de `id_agrupacion` garantiza como máximo un repertorio por agrupación. La existencia obligatoria de un repertorio para toda agrupación deberá garantizarse en el proceso de alta o mediante lógica adicional.

### 3.8. COMPOSICION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_composicion` | BIGINT | PK |
| `id_repertorio` | BIGINT | FK → REPERTORIO(id_repertorio), NOT NULL |
| `nombre` | VARCHAR(150) | NOT NULL |
| `tipo` | VARCHAR(50) | NOT NULL |

Cada composición pertenece a un único repertorio. El versionado se detalla en el bloque 7.

# Bloque 2. Usuarios, roles, entidades e inscripciones

### 3.9. USUARIO

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_usuario` | BIGINT | PK |
| `nombre_usuario` | VARCHAR(50) | NOT NULL, UNIQUE |
| `email` | VARCHAR(150) | NOT NULL, UNIQUE |
| `contrasena` | VARCHAR(255) | NOT NULL |
| `id_persona` | BIGINT | FK → PERSONA(id_persona), opcional, UNIQUE |

La relación con PERSONA es opcional y 1:1. La contraseña debe almacenarse mediante un mecanismo seguro de hash, nunca en texto plano.

### 3.10. ROL

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_rol` | BIGINT | PK |
| `nombre` | VARCHAR(30) | NOT NULL, UNIQUE |
| `descripcion` | VARCHAR(255) | Opcional |

Roles iniciales previstos: ADMIN, REPRESENTANTE, JURADO y LECTOR.

### 3.11. USUARIO_ROL

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_usuario` | BIGINT | PK, FK → USUARIO(id_usuario) |
| `id_rol` | BIGINT | PK, FK → ROL(id_rol) |

**PK compuesta:** (`id_usuario`, `id_rol`). Resuelve la relación muchos a muchos entre usuarios y roles.

### 3.12. ENTIDAD

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_entidad` | BIGINT | PK |
| `nombre` | VARCHAR(150) | NOT NULL |
| `tipo_entidad` | VARCHAR(30) | NOT NULL |
| `nif_cif` | VARCHAR(20) | NOT NULL, UNIQUE |
| `email_contacto` | VARCHAR(150) | Opcional |
| `telefono` | VARCHAR(20) | Opcional |
| `direccion` | VARCHAR(255) | Opcional |

### 3.13. USUARIO_ENTIDAD

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_usuario` | BIGINT | PK, FK → USUARIO(id_usuario) |
| `id_entidad` | BIGINT | PK, FK → ENTIDAD(id_entidad) |
| `tipo_autorizacion` | VARCHAR(50) | Opcional |
| `estado` | VARCHAR(20) | NOT NULL |
| `fecha_inicio` | DATE | Opcional |
| `fecha_fin` | DATE | Opcional |

**PK compuesta:** (`id_usuario`, `id_entidad`). Existe una autorización por pareja usuario-entidad; los cambios se reflejan actualizando su estado, tipo y fechas.

### 3.14. INSCRIPCION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_inscripcion` | BIGINT | PK |
| `id_agrupacion` | BIGINT | FK → AGRUPACION(id_agrupacion), NOT NULL, UNIQUE |
| `id_entidad` | BIGINT | FK → ENTIDAD(id_entidad), NOT NULL |
| `fecha_inscripcion` | TIMESTAMP | NOT NULL |
| `estado` | VARCHAR(20) | NOT NULL |
| `fecha_validacion` | TIMESTAMP | Opcional |
| `motivo_rechazo` | TEXT | Opcional |

Una agrupación tiene como máximo una inscripción. Las correcciones y reenvíos actualizan la misma inscripción y generan registros en HISTORIAL_INSCRIPCION.

### 3.15. HISTORIAL_INSCRIPCION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_historial` | BIGINT | PK |
| `id_inscripcion` | BIGINT | FK → INSCRIPCION(id_inscripcion), NOT NULL |
| `id_usuario` | BIGINT | FK → USUARIO(id_usuario), NOT NULL |
| `fecha` | TIMESTAMP | NOT NULL |
| `accion` | VARCHAR(50) | NOT NULL |
| `datos_anteriores` | TEXT | Opcional |
| `datos_nuevos` | TEXT | Opcional |

Los registros históricos se conservan y no se sobrescriben.

# Bloque 3. Participaciones, autoría y continuidad histórica

### 3.16. TIPO_PARTICIPACION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_tipo_participacion` | BIGINT | PK |
| `nombre` | VARCHAR(50) | NOT NULL, UNIQUE |
| `descripcion` | VARCHAR(255) | Opcional |

Tipos iniciales: COMPONENTE, FIGURANTE e INTERPRETE_OCASIONAL.

### 3.17. DETALLE_PARTICIPACION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_persona` | BIGINT | PK, FK |
| `id_agrupacion` | BIGINT | PK, FK |
| `id_tipo_participacion` | BIGINT | PK, FK → TIPO_PARTICIPACION(id_tipo_participacion) |
| `es_portavoz` | BOOLEAN | NOT NULL, DEFAULT FALSE |
| `es_titular` | BOOLEAN | NOT NULL, DEFAULT FALSE |
| `canta` | BOOLEAN | NOT NULL, DEFAULT FALSE |
| `habla` | BOOLEAN | NOT NULL, DEFAULT FALSE |
| `toca_instrumento` | BOOLEAN | NOT NULL, DEFAULT FALSE |
| `instrumento` | VARCHAR(100) | Opcional |

**PK compuesta:** (`id_persona`, `id_agrupacion`, `id_tipo_participacion`). FK compuesta (`id_persona`, `id_agrupacion`) → PARTICIPACION. Solo un COMPONENTE puede ser portavoz y debe existir como máximo un portavoz por agrupación. Un FIGURANTE no canta, habla ni toca instrumentos. El instrumento solo se indica cuando `toca_instrumento = TRUE`. Estas condiciones requieren CHECK y, para reglas entre filas, lógica adicional.

### 3.18. HISTORIAL_PARTICIPACION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_historial` | BIGINT | PK |
| `id_persona` | BIGINT | FK compuesta → PARTICIPACION, NOT NULL |
| `id_agrupacion` | BIGINT | FK compuesta → PARTICIPACION, NOT NULL |
| `id_usuario` | BIGINT | FK → USUARIO(id_usuario), NOT NULL |
| `fecha` | TIMESTAMP | NOT NULL |
| `accion` | VARCHAR(30) | NOT NULL |
| `datos_anteriores` | TEXT | Opcional |
| `datos_nuevos` | TEXT | Opcional |

La FK compuesta (`id_persona`, `id_agrupacion`) referencia PARTICIPACION. Acciones previstas: ALTA, MODIFICACION y BAJA. Se conserva el historial sin borrar físicamente la participación.

# Bloque 4. Fases, sesiones, actuaciones y jurado

### 3.19. FASE

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_fase` | BIGINT | PK |
| `anio` | INT | FK → EDICION(anio), NOT NULL |
| `nombre` | VARCHAR(50) | NOT NULL |
| `orden` | INT | NOT NULL |
| `fecha_inicio` | DATE | Opcional |
| `fecha_fin` | DATE | Opcional |

**Restricciones:** `UNIQUE(anio, nombre)`, `UNIQUE(anio, orden)`, `orden > 0` y fecha de fin igual o posterior a la de inicio. Las fases son configurables por edición y modalidad cuando corresponda.

### 3.20. SESION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_sesion` | BIGINT | PK |
| `id_fase` | BIGINT | FK → FASE(id_fase), NOT NULL |
| `nombre` | VARCHAR(100) | NOT NULL |
| `fecha` | DATE | NOT NULL |
| `hora_inicio` | TIME | Opcional |
| `hora_fin` | TIME | Opcional |
| `lugar` | VARCHAR(150) | Opcional |

**Restricciones:** `UNIQUE(id_fase, nombre)`; si se indican ambas horas, hora_fin debe ser posterior a hora_inicio.

### 3.21. ACTUACION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_actuacion` | BIGINT | PK |
| `id_sesion` | BIGINT | FK → SESION(id_sesion), NOT NULL |
| `id_agrupacion` | BIGINT | FK → AGRUPACION(id_agrupacion), NOT NULL |
| `orden_actuacion` | INT | NOT NULL |
| `hora_prevista` | TIME | Opcional |
| `hora_real` | TIME | Opcional |
| `estado` | VARCHAR(30) | NOT NULL |

**Restricciones:** `UNIQUE(id_sesion, id_agrupacion)`, `UNIQUE(id_sesion, orden_actuacion)`, `orden_actuacion > 0`. Estados iniciales: PROGRAMADA, REALIZADA y CANCELADA.

### 3.22. JURADO

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_jurado` | BIGINT | PK |
| `anio` | INT | FK → EDICION(anio), NOT NULL, UNIQUE |
| `fecha_constitucion` | DATE | Opcional |
| `estado` | VARCHAR(30) | NOT NULL |

Estados iniciales: PENDIENTE, ACTIVO y CERRADO. Cada edición dispone de exactamente un jurado; la unicidad de `anio` garantiza como máximo uno y la creación obligatoria debe controlarse en el proceso de configuración de la edición.

### 3.23. MIEMBRO_JURADO

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_miembro_jurado` | BIGINT | PK |
| `id_jurado` | BIGINT | FK → JURADO(id_jurado), NOT NULL |
| `id_persona` | BIGINT | FK → PERSONA(id_persona), NOT NULL |
| `cargo` | VARCHAR(30) | NOT NULL |
| `fecha_inicio` | DATE | Opcional |
| `fecha_fin` | DATE | Opcional |

**Restricción:** `UNIQUE(id_jurado, id_persona)`. Cargos iniciales: PRESIDENCIA, SECRETARIA, VOCAL_TITULAR y VOCAL_SUPLENTE. Todos los miembros evalúan las agrupaciones, pero solo vocales titulares y suplentes pueden introducir puntuaciones.

# Bloque 5. Puntuaciones y clasificaciones

### 3.24. CRITERIO_PUNTUACION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_criterio` | BIGINT | PK |
| `anio` | INT | FK → EDICION(anio), NOT NULL |
| `modalidad` | VARCHAR(50) | NOT NULL |
| `nombre` | VARCHAR(100) | NOT NULL |
| `aspecto` | VARCHAR(50) | NOT NULL |
| `descripcion` | VARCHAR(255) | Opcional |
| `puntuacion_maxima` | DECIMAL(8,2) | NOT NULL |
| `coeficiente` | DECIMAL(8,2) | NOT NULL |
| `orden` | INT | NOT NULL |

**Restricciones:** `UNIQUE(anio, modalidad, nombre, aspecto)`, `puntuacion_maxima > 0`, `coeficiente >= 0` y `orden > 0`. Los criterios y valores concretos se configurarán conforme a las bases de cada edición.

### 3.25. PUNTUACION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_puntuacion` | BIGINT | PK |
| `id_miembro_jurado` | BIGINT | FK → MIEMBRO_JURADO(id_miembro_jurado), NOT NULL |
| `id_actuacion` | BIGINT | FK → ACTUACION(id_actuacion), NOT NULL |
| `fecha_puntuacion` | TIMESTAMP | NOT NULL |
| `estado` | VARCHAR(20) | NOT NULL |

**Restricción:** `UNIQUE(id_miembro_jurado, id_actuacion)`. Estados previstos: BORRADOR, ENVIADA y RECTIFICADA. Solo vocales titulares y suplentes pueden puntuar. La restricción por cargo requiere lógica adicional.

### 3.26. DETALLE_PUNTUACION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_puntuacion` | BIGINT | PK, FK → PUNTUACION(id_puntuacion) |
| `id_criterio` | BIGINT | PK, FK → CRITERIO_PUNTUACION(id_criterio) |
| `nota` | DECIMAL(8,2) | NOT NULL |
| `observaciones` | VARCHAR(500) | Opcional |

**PK compuesta:** (`id_puntuacion`, `id_criterio`). CHECK: `nota >= 0`. La nota no puede superar la puntuación máxima del criterio; al depender de otra tabla, esta comprobación necesita lógica adicional o un mecanismo específico del SGBD. Cada puntuación tendrá una o varias líneas de detalle.

### 3.27. PARAMETRO_CLASIFICACION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_parametro` | BIGINT | PK |
| `id_fase` | BIGINT | FK → FASE(id_fase), NOT NULL |
| `nombre` | VARCHAR(100) | NOT NULL |
| `descripcion` | VARCHAR(255) | Opcional |
| `valor` | DECIMAL(10,2) | NOT NULL |
| `tipo_valor` | VARCHAR(30) | NOT NULL |

**Restricción:** `UNIQUE(id_fase, nombre)`. Tipos previstos: NUMERICO, PORCENTAJE y BOOLEANO. Los parámetros se configuran por fase. Para BOOLEANO se deberá acordar si se almacena como valor 0/1 o si se cambia el tipo de la columna a BOOLEAN.

### 3.28. CLASIFICACION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_clasificacion` | BIGINT | PK |
| `id_fase` | BIGINT | FK → FASE(id_fase), NOT NULL |
| `id_agrupacion` | BIGINT | FK → AGRUPACION(id_agrupacion), NOT NULL |
| `posicion` | INT | NOT NULL |
| `puntuacion_total` | DECIMAL(10,2) | NOT NULL |
| `puntuacion_acumulada` | DECIMAL(10,2) | NOT NULL |
| `fecha_calculo` | TIMESTAMP | NOT NULL |

**Restricciones:** `UNIQUE(id_fase, id_agrupacion)`, `posicion > 0`, `puntuacion_total >= 0` y `puntuacion_acumulada >= 0`. Se almacena un resultado por agrupación y fase. Los criterios exactos de acumulación y desempate se configuran mediante las reglas aplicables y deben validarse con las bases del concurso.

# Bloque 6. Sorteos, cabezas de serie, premios y reglas de modalidad

### 3.29. SORTEO

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_sorteo` | BIGINT | PK |
| `id_fase` | BIGINT | FK → FASE(id_fase), NOT NULL |
| `fecha_sorteo` | TIMESTAMP | NOT NULL |
| `descripcion` | VARCHAR(255) | Opcional |
| `estado` | VARCHAR(20) | NOT NULL |

Estados previstos: PENDIENTE, REALIZADO y ANULADO. Cada sorteo pertenece a una fase.

### 3.30. AGRUPACION_SORTEO

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_sorteo` | BIGINT | PK, FK → SORTEO(id_sorteo) |
| `id_agrupacion` | BIGINT | PK, FK → AGRUPACION(id_agrupacion) |
| `numero_extraido` | INT | Opcional |
| `orden_resultante` | INT | Opcional |
| `fecha_asignacion` | TIMESTAMP | Opcional |

**PK compuesta:** (`id_sorteo`, `id_agrupacion`). Una agrupación no puede repetirse en un sorteo. `numero_extraido` y `orden_resultante`, si se informan, deben ser positivos. El orden resultante debe ser único dentro del sorteo cuando esté asignado.

### 3.31. CABEZA_SERIE

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_cabeza_serie` | BIGINT | PK |
| `id_agrupacion` | BIGINT | FK → AGRUPACION(id_agrupacion), NOT NULL |
| `id_fase` | BIGINT | FK → FASE(id_fase), NOT NULL |
| `id_usuario_validador` | BIGINT | FK → USUARIO(id_usuario), opcional |
| `fecha_validacion` | TIMESTAMP | Opcional |
| `estado` | VARCHAR(20) | NOT NULL |
| `renuncia` | BOOLEAN | NOT NULL, DEFAULT FALSE |

**Restricción:** `UNIQUE(id_agrupacion, id_fase)`. La designación se limita a la fase de preliminares. Estados previstos: PENDIENTE, VALIDADA y RECHAZADA. Si está VALIDADA deben constar usuario validador y fecha. Se contempla la renuncia. La correspondencia entre fase, edición y agrupación debe verificarse mediante lógica adicional o restricciones compuestas.

### 3.32. PREMIO

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_premio` | BIGINT | PK |
| `id_agrupacion` | BIGINT | FK → AGRUPACION(id_agrupacion), NOT NULL |
| `id_entidad` | BIGINT | FK → ENTIDAD(id_entidad), opcional |
| `nombre` | VARCHAR(150) | NOT NULL |
| `descripcion` | VARCHAR(255) | Opcional |
| `tipo_premio` | VARCHAR(50) | NOT NULL |
| `fecha_concesion` | DATE | NOT NULL |
| `importe` | DECIMAL(10,2) | Opcional |

Una agrupación puede recibir varios premios. La entidad beneficiaria es opcional y el importe solo se informa cuando corresponda.

### 3.33. REGLA_MODALIDAD

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_regla` | BIGINT | PK |
| `anio` | INT | FK → EDICION(anio), NOT NULL |
| `modalidad` | VARCHAR(50) | NOT NULL |
| `nombre` | VARCHAR(100) | NOT NULL |
| `descripcion` | VARCHAR(255) | Opcional |
| `valor` | VARCHAR(100) | NOT NULL |
| `tipo_valor` | VARCHAR(30) | NOT NULL |

**Restricción:** `UNIQUE(anio, modalidad, nombre)`. Tipos previstos: NUMERICO, BOOLEANO, TEXTO y PORCENTAJE. Esta tabla permite configurar límites y condiciones por edición y modalidad sin fijarlos en el código.

# Bloque 7. Repertorio, composiciones y versiones

### 3.34. VERSION_COMPOSICION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_version` | BIGINT | PK |
| `id_composicion` | BIGINT | FK → COMPOSICION(id_composicion), NOT NULL |
| `numero_version` | INT | NOT NULL |
| `letra` | TEXT | Opcional |
| `contenido` | TEXT | Opcional |
| `fecha_creacion` | TIMESTAMP | NOT NULL |
| `id_usuario` | BIGINT | FK → USUARIO(id_usuario), NOT NULL |
| `motivo_cambio` | VARCHAR(255) | Opcional |

**Restricciones:** `UNIQUE(id_composicion, numero_version)` y `numero_version > 0`. Las versiones anteriores se conservan y no se sobrescriben. Cada composición debe tener al menos una versión; se garantizará en el proceso de creación o mediante lógica adicional.

### 3.35. COMPOSICION_ACTUACION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_actuacion` | BIGINT | PK, FK → ACTUACION(id_actuacion) |
| `id_composicion` | BIGINT | PK, FK → COMPOSICION(id_composicion) |
| `id_version` | BIGINT | FK → VERSION_COMPOSICION(id_version), NOT NULL |
| `orden_interpretacion` | INT | NOT NULL |
| `observaciones` | VARCHAR(255) | Opcional |

**PK compuesta:** (`id_actuacion`, `id_composicion`). **Restricción:** `UNIQUE(id_actuacion, orden_interpretacion)` y `orden_interpretacion > 0`. Debe garantizarse que la versión elegida pertenece a la composición indicada y que la composición pertenece al repertorio de la agrupación que realiza la actuación. Para la primera comprobación se propone una FK compuesta sobre (`id_composicion`, `id_version`) hacia VERSION_COMPOSICION, declarando esa pareja como UNIQUE.

# Bloque 8. Sanciones y reclamaciones

### 3.36. SANCION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_sancion` | BIGINT | PK |
| `id_agrupacion` | BIGINT | FK → AGRUPACION(id_agrupacion), NOT NULL |
| `tipo_sancion` | VARCHAR(50) | NOT NULL |
| `descripcion` | TEXT | NOT NULL |
| `puntos_penalizacion` | DECIMAL(8,2) | Opcional |
| `fecha_imposicion` | TIMESTAMP | NOT NULL |
| `estado` | VARCHAR(30) | NOT NULL |
| `id_usuario_responsable` | BIGINT | FK → USUARIO(id_usuario), NOT NULL |

Estados previstos: PENDIENTE, FIRME, ANULADA y RECURRIDA. La sanción se relaciona con la agrupación; la edición se obtiene a través de ella. Los puntos de penalización, si se indican, no pueden ser negativos.

### 3.37. RECLAMACION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_reclamacion` | BIGINT | PK |
| `id_sancion` | BIGINT | FK → SANCION(id_sancion), NOT NULL, UNIQUE |
| `id_usuario_reclamante` | BIGINT | FK → USUARIO(id_usuario), NOT NULL |
| `fecha_presentacion` | TIMESTAMP | NOT NULL |
| `motivo` | TEXT | NOT NULL |
| `estado` | VARCHAR(30) | NOT NULL |
| `resolucion` | TEXT | Opcional |
| `fecha_resolucion` | TIMESTAMP | Opcional |
| `id_usuario_resolutor` | BIGINT | FK → USUARIO(id_usuario), opcional |

La unicidad de `id_sancion` permite como máximo una reclamación por sanción. Estados previstos: PENDIENTE, EN_REVISION, ACEPTADA y RECHAZADA. La resolución, fecha y usuario resolutor se completan cuando se resuelve.

### 3.38. HISTORIAL_RECLAMACION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_historial` | BIGINT | PK |
| `id_reclamacion` | BIGINT | FK → RECLAMACION(id_reclamacion), NOT NULL |
| `id_usuario` | BIGINT | FK → USUARIO(id_usuario), NOT NULL |
| `fecha` | TIMESTAMP | NOT NULL |
| `accion` | VARCHAR(50) | NOT NULL |
| `estado_anterior` | VARCHAR(30) | Opcional |
| `estado_nuevo` | VARCHAR(30) | Opcional |
| `observaciones` | TEXT | Opcional |

Acciones previstas: PRESENTACION, CAMBIO_ESTADO, APORTACION_DOCUMENTACION, RESOLUCION y MODIFICACION. El historial es inmutable y se conserva para trazabilidad.

# Bloque 9. Publicaciones y comunicaciones

### 3.39. PUBLICACION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_publicacion` | BIGINT | PK |
| `anio` | INT | FK → EDICION(anio), NOT NULL |
| `id_fase` | BIGINT | FK → FASE(id_fase), opcional |
| `titulo` | VARCHAR(200) | NOT NULL |
| `tipo` | VARCHAR(50) | NOT NULL |
| `estado` | VARCHAR(30) | NOT NULL |
| `fecha_creacion` | TIMESTAMP | NOT NULL |
| `id_usuario_creador` | BIGINT | FK → USUARIO(id_usuario), NOT NULL |

Tipos previstos: NOTICIA, COMUNICADO, ANUNCIO y RESULTADO. Estados previstos: BORRADOR, PENDIENTE_APROBACION, PUBLICADA y ARCHIVADA. La fase es opcional para publicaciones generales.

### 3.40. VERSION_PUBLICACION

| Campo | Tipo | Restricciones |
|---|---|---|
| `id_version` | BIGINT | PK |
| `id_publicacion` | BIGINT | FK → PUBLICACION(id_publicacion), NOT NULL |
| `numero_version` | INT | NOT NULL |
| `contenido` | TEXT | NOT NULL |
| `fecha_creacion` | TIMESTAMP | NOT NULL |
| `id_usuario_creador` | BIGINT | FK → USUARIO(id_usuario), NOT NULL |
| `id_usuario_aprobador` | BIGINT | FK → USUARIO(id_usuario), opcional |
| `fecha_aprobacion` | TIMESTAMP | Opcional |
| `estado` | VARCHAR(30) | NOT NULL |

**Restricciones:** `UNIQUE(id_publicacion, numero_version)` y `numero_version > 0`. Cada modificación genera una nueva versión. El creador y aprobador pueden ser la misma persona si dispone de permisos de administrador. La primera versión se crea automáticamente al registrar la publicación.

---

## 4. Resumen de tablas y relaciones N:M

El modelo contiene 40 tablas, distribuidas en nueve bloques.

| Bloque | Tablas | Número |
|---|---|---:|
| 1. Ediciones, agrupaciones, personas y repertorio | EDICION, AGRUPACION, PERSONA, PARTICIPACION, AUTORIA, CONTINUIDAD_HISTORICA, REPERTORIO, COMPOSICION | 8 |
| 2. Usuarios, roles, entidades e inscripciones | USUARIO, ROL, USUARIO_ROL, ENTIDAD, USUARIO_ENTIDAD, INSCRIPCION, HISTORIAL_INSCRIPCION | 7 |
| 3. Participaciones, autoría y continuidad histórica | TIPO_PARTICIPACION, DETALLE_PARTICIPACION, HISTORIAL_PARTICIPACION | 3 |
| 4. Fases, sesiones, actuaciones y jurado | FASE, SESION, ACTUACION, JURADO, MIEMBRO_JURADO | 5 |
| 5. Puntuaciones y clasificaciones | CRITERIO_PUNTUACION, PUNTUACION, DETALLE_PUNTUACION, PARAMETRO_CLASIFICACION, CLASIFICACION | 5 |
| 6. Sorteos, cabezas de serie, premios y reglas | SORTEO, AGRUPACION_SORTEO, CABEZA_SERIE, PREMIO, REGLA_MODALIDAD | 5 |
| 7. Repertorio, composiciones y versiones | VERSION_COMPOSICION, COMPOSICION_ACTUACION | 2 |
| 8. Sanciones y reclamaciones | SANCION, RECLAMACION, HISTORIAL_RECLAMACION | 3 |
| 9. Publicaciones y comunicaciones | PUBLICACION, VERSION_PUBLICACION | 2 |
| **Total** | | **40** |

Las relaciones muchos a muchos se resuelven mediante tablas intermedias:

- PERSONA ↔ AGRUPACION: PARTICIPACION.
- USUARIO ↔ ROL: USUARIO_ROL.
- USUARIO ↔ ENTIDAD: USUARIO_ENTIDAD.
- ACTUACION ↔ COMPOSICION: COMPOSICION_ACTUACION.
- SORTEO ↔ AGRUPACION: AGRUPACION_SORTEO.

DETALLE_PARTICIPACION amplía cada participación con uno o varios tipos y atributos específicos.

## 5. Reglas de integridad que requieren atención adicional

Algunas reglas no se resuelven únicamente mediante PK, FK, UNIQUE o CHECK simples:

1. **Máximo de dos autores por agrupación:** requiere lógica adicional o trigger.
2. **Máximo un portavoz por agrupación y solo si es COMPONENTE:** requiere restricción parcial/única condicional o lógica adicional.
3. **Condiciones de figurantes e instrumentos:** CHECK cuando solo intervengan columnas de la misma fila.
4. **Límites de participantes por modalidad:** consultar REGLA_MODALIDAD y validar al registrar o modificar participaciones.
5. **Coherencia de edición y modalidad:** una actuación, criterio, fase, agrupación y regla deben corresponder a combinaciones compatibles.
6. **Permisos del jurado:** solo vocales titulares y suplentes pueden introducir puntuaciones.
7. **Nota máxima:** la nota de DETALLE_PUNTUACION no debe superar la puntuación máxima de su criterio.
8. **Clasificación y desempates:** deben aplicarse los parámetros y reglas vigentes de la fase, conservando las puntuaciones originales.
9. **Cabezas de serie:** solo se permiten en preliminares; la fase debe corresponder a la edición de la agrupación.
10. **Versión de composición:** la versión seleccionada en COMPOSICION_ACTUACION debe pertenecer a la composición indicada.
11. **Composición interpretada:** debe pertenecer al repertorio de la agrupación que realiza la actuación.
12. **Versiones obligatorias:** toda composición y publicación debe tener al menos una versión.
13. **Aprobaciones:** si una versión está aprobada, deben constar aprobador y fecha; el permiso de aprobación corresponde a administradores.
14. **Privacidad:** reclamaciones e historiales deben ser accesibles únicamente a los usuarios autorizados; los datos personales deben protegerse.
15. **Historiales:** las operaciones relevantes deben insertar registros históricos y evitar el borrado físico de información necesaria para auditoría.

## 6. Decisiones que deben revisarse antes de cerrar el diseño

Durante la revisión global del equipo deben comprobarse especialmente:

- Si los tipos de datos y longitudes elegidos son adecuados para el SGBD definitivo.
- Si los atributos `modalidad`, `estado`, `tipo` y `cargo` se mantienen como texto controlado o pasan a tablas de catálogo.
- Si los parámetros BOOLEANO se representan con columnas BOOLEAN o con valores numéricos.
- Si la clasificación necesita guardar por separado puntuación de fase, puntuación acumulada y desglose de desempates.
- Si los criterios de puntuación necesitan identificar también el tipo de composición o actuación al que se aplican.
- Si CABEZA_SERIE debe vincularse además al sorteo concreto, manteniendo la limitación a preliminares.
- Si los campos de versionado deben separar de forma más precisa letra, música y otros contenidos.
- Si deben incorporarse restricciones compuestas para impedir referencias entre ediciones o modalidades incompatibles.

Estas cuestiones no deben resolverse silenciosamente: requieren acuerdo del equipo y, cuando proceda, contraste con las bases oficiales del COAC.


## 8. Restricciones de coherencia entre ediciones

Se acuerda reforzar la integridad referencial para impedir que una agrupación de una edición quede relacionada con fases o sesiones de otra edición. La FK simple hacia cada tabla no basta para garantizar esta coherencia.

La solución lógica propuesta es declarar claves candidatas compuestas y utilizar claves foráneas compuestas:

- **AGRUPACION:** declarar `UNIQUE(id_agrupacion, anio)` además de su PK actual.
- **FASE:** declarar `UNIQUE(id_fase, anio)` además de su PK actual.
- **ACTUACION:** incorporar o exponer el año de edición mediante una relación compuesta que garantice que la agrupación y la fase de la sesión pertenecen al mismo año. Una alternativa es añadir `anio` a ACTUACION y establecer FKs compuestas (`id_agrupacion, anio`) → AGRUPACION y (`id_fase, anio`) → FASE; para ello ACTUACION también deberá disponer de `id_fase` o derivarlo mediante una estructura equivalente. Se debe elegir una única implementación al preparar el esquema físico.
- **PUBLICACION:** cuando `id_fase` no sea NULL, la fase indicada debe pertenecer al mismo `anio` de la publicación. Se propone una FK compuesta (`id_fase, anio`) → FASE(`id_fase, anio`).
- **CABEZA_SERIE:** la agrupación y la fase deben pertenecer a la misma edición. Se propone incorporar el año como columna de coherencia o utilizar FKs compuestas equivalentes. Además, debe comprobarse que la fase sea la de preliminares.
- **CRITERIO_PUNTUACION:** al registrar el detalle de una puntuación, el criterio debe corresponder al año y modalidad de la agrupación que realiza la actuación. Esta regla necesita propagar o consultar la edición y modalidad a través de ACTUACION/AGRUPACION y validarse mediante restricciones compuestas o lógica transaccional.

Estas restricciones deben diseñarse sin duplicar datos innecesariamente. Antes de generar SQL se comprobará qué columnas deben incorporarse a las tablas intermedias y qué claves candidatas son necesarias para que las FKs compuestas sean válidas en el SGBD elegido.


## 9. Coherencia entre puntuaciones, criterios y agrupaciones

Se establece que una puntuación solo puede incluir criterios configurados para la misma edición y modalidad de la agrupación que realiza la actuación evaluada. No basta con que el criterio y la puntuación existan por separado: deben ser compatibles.

La comprobación debe seguir esta relación:

1. `PUNTUACION` identifica la `ACTUACION` evaluada.
2. `ACTUACION` identifica la `AGRUPACION` que actúa.
3. `AGRUPACION` determina su `anio` y `modalidad`.
4. `DETALLE_PUNTUACION` identifica el `CRITERIO_PUNTUACION` utilizado.
5. El `anio` y la `modalidad` del criterio deben coincidir con los de la agrupación evaluada.

Esta regla se implementará mediante claves candidatas y foráneas compuestas si el diseño físico permite propagar los atributos necesarios sin inconsistencias; en caso contrario, se validará transaccionalmente en la lógica de negocio o mediante un mecanismo del SGBD. No se permitirá guardar una puntuación con criterios de otra edición o modalidad.


## 10. Conservación de versiones interpretadas

Se acuerda conservar todas las versiones de cada composición sin sobrescribir las anteriores. `COMPOSICION_ACTUACION` debe mantener la referencia exacta a la versión que se interpretó en cada actuación.

De este modo, si una composición cambia entre fases, las actuaciones anteriores continúan vinculadas a la versión que realmente se interpretó. La versión seleccionada debe pertenecer a la composición indicada, y la composición debe pertenecer al repertorio de la agrupación que realiza la actuación. Las versiones históricas no se eliminan ni se sustituyen.


## 11. Modificación limitada de puntuaciones

No se incorpora una tabla independiente `HISTORIAL_PUNTUACION` en esta fase del diseño. Se mantiene una única puntuación por vocal y actuación, garantizada por `UNIQUE(id_miembro_jurado, id_actuacion)`.

Se permitirá modificar una puntuación durante un periodo corto y limitado después de su creación o envío. Una vez finalizado ese plazo, la puntuación quedará bloqueada y no podrá modificarse mediante el flujo ordinario. El plazo acordado es de **10 minutos desde el envío** de la puntuación. La aplicación deberá controlar el plazo y los permisos; no se añade por ahora una tabla de historial específica.


## 12. Restricciones de continuidad histórica

Se acuerda reforzar la relación de continuidad histórica entre agrupaciones con las siguientes reglas:

- Una agrupación no puede ser sucesora de sí misma.
- Cada agrupación puede tener como máximo una agrupación sucesora.
- Cada agrupación puede tener como máximo una agrupación predecesora.
- La agrupación de origen y la sucesora deben pertenecer a ediciones diferentes.
- No se permiten ciclos de continuidad histórica, directos ni indirectos.

Para implementar las cardinalidades se establecerán restricciones `UNIQUE(id_agrupacion_origen)` y `UNIQUE(id_agrupacion_sucesora)` en `CONTINUIDAD_HISTORICA`. La desigualdad entre origen y sucesora puede expresarse mediante `CHECK`. La comprobación de que pertenecen a ediciones distintas y la detección de ciclos indirectos requieren lógica adicional o mecanismos específicos del SGBD.


## 13. Cabezas de serie limitadas a preliminares

Se confirma que las cabezas de serie solo existen en la fase de preliminares. Se mantiene el diseño de `CABEZA_SERIE` relacionado con `AGRUPACION` y `FASE`, sin vincularlo a un sorteo concreto. La fase indicada en cada registro debe ser la fase de preliminares de la misma edición que la agrupación.

La aplicación deberá impedir crear o validar una cabeza de serie para cualquier otra fase. La identificación de la fase de preliminares debe basarse en la configuración de fases de la edición y no únicamente en una comparación textual no controlada del nombre.


## 14. Empates en las clasificaciones

Se acuerda permitir empates en las posiciones de `CLASIFICACION`. Por tanto, no se establecerá una restricción `UNIQUE(id_fase, posicion)`: varias agrupaciones podrán compartir posición dentro de una misma fase cuando las reglas de puntuación y desempate así lo determinen.

Se mantiene `UNIQUE(id_fase, id_agrupacion)` para impedir más de una clasificación de la misma agrupación en una fase. Los criterios de desempate se aplicarán conforme a las bases correspondientes y deberán validarse para cada edición.


## 15. Estados de publicaciones y versiones

Se acuerda mantener el atributo `estado` tanto en `PUBLICACION` como en `VERSION_PUBLICACION`, con responsabilidades diferenciadas:

- `PUBLICACION.estado` representa el estado general de la publicación, por ejemplo BORRADOR, PUBLICADA o ARCHIVADA.
- `VERSION_PUBLICACION.estado` representa el estado del ciclo de aprobación de cada versión, por ejemplo BORRADOR, PENDIENTE_APROBACION, APROBADA o RECHAZADA.

La aplicación deberá mantener la coherencia entre ambos estados y determinar qué versión aprobada se muestra públicamente. Las versiones anteriores se conservan para mantener la trazabilidad.


## 16. Separación del contenido de las versiones de composiciones

Se acuerda mantener diferenciados los campos `letra` y `contenido` de `VERSION_COMPOSICION`:

- `letra` almacena el texto de la letra de la composición.
- `contenido` almacena información adicional de la composición, como música, estructura, indicaciones o anotaciones.

Ambos campos continúan siendo opcionales para admitir los distintos tipos de composiciones y materiales que puedan registrarse. La aplicación deberá definir qué información es necesaria según el tipo de composición.


## 17. Creación obligatoria de la primera versión

Se acuerda que toda composición y toda publicación deben disponer de al menos una versión. Para garantizarlo desde la lógica de negocio:

- Al crear una `COMPOSICION`, la aplicación creará automáticamente su primera `VERSION_COMPOSICION`.
- Al crear una `PUBLICACION`, la aplicación creará automáticamente su primera `VERSION_PUBLICACION`.
- La creación del elemento principal y de su primera versión se realizará dentro de una misma transacción, de modo que no quede registrado el elemento sin su versión inicial si alguna operación falla.

Las versiones posteriores se crearán como nuevos registros, sin sobrescribir las anteriores.


## 18. Autoría de las agrupaciones

Se confirma que una persona autora se registra una sola vez por agrupación, aunque sea autora tanto de la letra como de la música. Se mantiene la restricción `UNIQUE(id_persona, id_agrupacion)` en `AUTORIA` y el atributo `tipo_autoria` admitirá los valores `LETRA`, `MUSICA` y `AMBAS`.

El máximo de dos personas autoras se cuenta por personas distintas, no por funciones de autoría. Una persona autora no necesita estar registrada como participante o componente de la agrupación; por tanto, `AUTORIA` no tendrá una FK hacia `PARTICIPACION`.


## 19. Restricciones de portavoces

Se confirma que `es_portavoz` se mantiene como atributo de `DETALLE_PARTICIPACION`, no como un tipo de participación independiente. Se aplican estas reglas:

- Solo un registro cuyo tipo sea `COMPONENTE` puede tener `es_portavoz = TRUE`.
- Cada agrupación puede tener como máximo un portavoz.
- Una persona solo puede ser portavoz si tiene una participación como componente en esa agrupación.

La aplicación deberá validar estas condiciones al crear o modificar detalles de participación. En el diseño físico podrán añadirse restricciones condicionales o índices únicos parciales si el SGBD los admite.


## 20. Inscripción única por agrupación

Se confirma que cada agrupación tendrá como máximo una inscripción, manteniendo `UNIQUE(id_agrupacion)` en `INSCRIPCION`. Si la inscripción es rechazada, la agrupación podrá corregirla y reenviarla actualizando el mismo registro, sin crear una inscripción nueva.

Cada cambio relevante —incluidas correcciones, reenvíos y cambios de estado— deberá generar un registro en `HISTORIAL_INSCRIPCION`, conservando los datos anteriores y nuevos cuando corresponda.


## 21. Integridad de los miembros del jurado

Se confirma que una persona puede formar parte de jurados de distintas ediciones, pero solo una vez dentro del mismo jurado. Se mantiene `UNIQUE(id_jurado, id_persona)` en `MIEMBRO_JURADO`. Como cada edición tiene un único jurado, esta restricción impide que la misma persona aparezca duplicada en el jurado de una edición y permite su participación en ediciones diferentes.

Los cargos se mantienen como valores controlados (`PRESIDENCIA`, `SECRETARIA`, `VOCAL_TITULAR` y `VOCAL_SUPLENTE`). La validez de las fechas de inicio y fin, así como la asignación de cargos permitida por las reglas del concurso, deberá validarse en la aplicación.


## 22. Permisos para introducir puntuaciones

Se confirma que todos los miembros del jurado pueden evaluar las agrupaciones, pero solo los miembros con cargo `VOCAL_TITULAR` o `VOCAL_SUPLENTE` pueden introducir puntuaciones en el sistema. Los cargos `PRESIDENCIA` y `SECRETARIA` no pueden registrar puntuaciones.

La aplicación comprobará el cargo del miembro del jurado antes de crear o modificar una `PUNTUACION`. Esta regla requiere validación de permisos en la lógica de negocio o un mecanismo específico del SGBD.


## 23. Integridad de los sorteos y agrupaciones participantes

Se confirman las siguientes reglas:

1. Cada `SORTEO` pertenece a una única `FASE`.
2. Un sorteo puede incluir varias agrupaciones mediante `AGRUPACION_SORTEO`.
3. Una agrupación no puede aparecer más de una vez en el mismo sorteo, garantizado por la PK compuesta (`id_sorteo`, `id_agrupacion`).
4. Una agrupación puede participar en distintos sorteos de una misma edición, siempre que las reglas del concurso lo permitan.
5. La agrupación incluida en un sorteo debe pertenecer a la misma edición que la fase a la que pertenece dicho sorteo.

La última regla requiere una comprobación de coherencia entre la edición de `AGRUPACION` y la edición de `FASE`, mediante restricciones compuestas o lógica de negocio, según el diseño físico definitivo.


## 24. Configuración genérica de reglas por modalidad

Se confirma que `REGLA_MODALIDAD` se mantiene como una tabla genérica, configurada por edición y modalidad, sin crear columnas específicas para cada regla posible. De este modo se podrán definir condiciones como límites de componentes, condiciones de participación u otras restricciones que establezcan las bases de cada edición sin modificar el esquema relacional.

Cada regla se identifica mediante `UNIQUE(anio, modalidad, nombre)` y almacena su valor junto con el tipo de valor. La aplicación interpretará y validará cada regla según su nombre y tipo, evitando asumir que todos los valores son numéricos o booleanos.


## 25. Privacidad de sanciones y reclamaciones

Se confirma que las reclamaciones y su historial serán accesibles únicamente al usuario reclamante y a los administradores autorizados. Los demás usuarios no podrán consultar el contenido de la reclamación ni sus registros históricos.

Las sanciones oficiales podrán ser públicas cuando corresponda, de acuerdo con las reglas de publicación y los permisos definidos para la aplicación. La visibilidad pública de una sanción no implica hacer pública su reclamación ni su historial.

Estas restricciones se aplicarán mediante el control de acceso de la aplicación y deberán comprobarse en todas las operaciones de consulta y modificación.


## 26. Publicación de versiones aprobadas

Se acuerda que, cuando un administrador apruebe una versión de una publicación, esa versión podrá pasar a ser la versión visible públicamente. Las versiones anteriores se conservarán y no se sobrescribirán.

Cuando se edite una publicación ya publicada, la nueva versión deberá pasar por el proceso de aprobación antes de sustituir a la versión que se muestra públicamente. Mientras tanto, la última versión aprobada seguirá siendo la visible. La aplicación deberá controlar el estado de cada versión y cuál es la versión aprobada vigente.


## 27. Auditoría: integridad de DETALLE_PARTICIPACION

Se mantiene la PK compuesta (`id_persona`, `id_agrupacion`, `id_tipo_participacion`) de `DETALLE_PARTICIPACION`, ya que permite que una persona tenga varios tipos de participación dentro de la misma agrupación.

Se refuerzan las siguientes reglas:

- Solo el detalle cuyo tipo sea `COMPONENTE` puede tener `es_portavoz = TRUE`.
- Puede existir como máximo un portavoz por agrupación.
- Si una persona tiene varios detalles de participación en una agrupación, únicamente el detalle de tipo COMPONENTE podrá ser portavoz.

Estas condiciones se validarán en la lógica de negocio y, cuando el SGBD lo permita, mediante restricciones condicionales o índices únicos parciales. No se modifica la clave primaria.


## 28. Auditoría: coherencia de ACTUACION con la edición

Se mantiene la estructura actual de `ACTUACION`, con referencias a `SESION` y `AGRUPACION`, sin añadir columnas redundantes para la edición o la fase.

Antes de crear una actuación, la aplicación deberá comprobar que:

1. La sesión pertenece a una fase.
2. La fase pertenece a una edición.
3. La agrupación pertenece a esa misma edición.

La validación se realizará en la lógica de negocio dentro de la misma transacción que registra la actuación, o mediante un mecanismo equivalente del SGBD. No se permitirá asociar una agrupación de una edición con una sesión de otra.


## 29. Auditoría: correspondencia entre composición y versión

Se acuerda reforzar la relación entre `COMPOSICION_ACTUACION` y `VERSION_COMPOSICION` para garantizar que la versión utilizada pertenece a la composición indicada.

En `VERSION_COMPOSICION` se declarará `UNIQUE(id_composicion, id_version)`. En `COMPOSICION_ACTUACION` se establecerá una FK compuesta (`id_composicion`, `id_version`) que referencie esa pareja. La FK simple de `id_version` podrá omitirse si la FK compuesta cubre la integridad necesaria.

Así no podrá registrarse una actuación que relacione una composición con la versión de otra composición.


## 30. Auditoría: composición del repertorio de la agrupación actuante

Se confirma que cada agrupación tiene su propio repertorio y que una actuación solo puede incluir composiciones pertenecientes al repertorio de la agrupación que realiza dicha actuación.

Se mantienen las tablas `REPERTORIO`, `COMPOSICION` y `COMPOSICION_ACTUACION`. Al registrar una composición en una actuación, la aplicación deberá comprobar que:

1. La actuación corresponde a una agrupación.
2. La composición pertenece a un repertorio.
3. Ese repertorio pertenece a la misma agrupación que realiza la actuación.

La comprobación se hará en la lógica de negocio dentro de la transacción de registro, o mediante restricciones compuestas equivalentes en el diseño físico. No se permitirá incluir en una actuación composiciones del repertorio de otra agrupación.


## 31. Auditoría: coherencia y límites de los criterios de puntuación

Se acuerda mantener las tablas actuales y validar, al registrar cada línea de `DETALLE_PUNTUACION`, que el criterio de puntuación:

1. Pertenece a la misma edición que la agrupación evaluada en la actuación.
2. Está configurado para la modalidad de esa agrupación.
3. Está asociado a la edición y modalidad correspondientes en `CRITERIO_PUNTUACION`.

También se comprobará que `nota` sea mayor o igual que cero y menor o igual que `puntuacion_maxima` del criterio referenciado. El límite superior requiere una validación que consulte el registro del criterio, mediante lógica de negocio o un mecanismo equivalente del SGBD; un CHECK ordinario no puede comparar directamente con una columna de otra tabla.

Estas comprobaciones se realizarán dentro de la transacción que registra o modifica el detalle de puntuación.


## 32. Auditoría: fecha de envío y plazo de modificación de puntuaciones

Se acuerda añadir `fecha_envio TIMESTAMP` a `PUNTUACION`, permitiendo distinguir la creación de la puntuación de su envío definitivo.

Reglas:

1. Mientras la puntuación esté en estado `BORRADOR`, `fecha_envio` será NULL.
2. Al enviarse, se registrará la fecha y hora en `fecha_envio`.
3. La puntuación podrá modificarse durante los diez minutos posteriores a ese envío.
4. Transcurrido ese plazo, la puntuación quedará bloqueada.
5. Una rectificación realizada dentro del plazo conservará la fecha original de envío; no reiniciará el cómputo de los diez minutos.

La aplicación deberá controlar la transición de estados y el plazo de modificación, impidiendo cambios una vez vencido. La fecha de envío se establecerá en el momento de la transición a `ENVIADA`.


## 33. Auditoría: representación de parámetros booleanos

Se acuerda mantener `valor DECIMAL(10,2)` en `PARAMETRO_CLASIFICACION` para todos los tipos de valor. Cuando `tipo_valor = 'BOOLEANO'`, se utilizará la siguiente codificación:

- `0`: falso.
- `1`: verdadero.

La validación de los datos deberá exigir que, para parámetros de tipo `BOOLEANO`, el valor sea exclusivamente 0 o 1. Para los demás tipos se aplicarán las validaciones correspondientes a su naturaleza.


## 34. Auditoría: fechas de sesiones dentro de su fase

Se acuerda validar que la fecha de cada `SESION` esté dentro del periodo definido para su `FASE`:

- Si la fase tiene `fecha_inicio`, la fecha de la sesión no podrá ser anterior.
- Si la fase tiene `fecha_fin`, la fecha de la sesión no podrá ser posterior.
- Si alguno de esos límites no está definido, no se aplicará la comprobación para ese extremo.

La validación se realizará al crear o modificar sesiones y también al modificar las fechas de una fase, para evitar que un cambio posterior deje sesiones fuera del periodo permitido.


## 35. Auditoría: estado de continuidad histórica

Se acuerda añadir `estado VARCHAR(20) NOT NULL` a `CONTINUIDAD_HISTORICA`, con los siguientes valores:

- `PENDIENTE`: relación propuesta, pendiente de validación administrativa.
- `VALIDADA`: relación aprobada por un administrador.
- `RECHAZADA`: relación descartada.

Cuando el estado sea `VALIDADA`, `id_usuario_validador` y `fecha_validacion` deberán estar informados. Para los estados `PENDIENTE` y `RECHAZADA`, no se exigirá que esos campos estén informados. La aplicación controlará la transición de estados y registrará el administrador y la fecha al validar la relación.


## 36. Auditoría: validación administrativa de cabezas de serie

Se acuerda aplicar a `CABEZA_SERIE` la siguiente regla de coherencia:

- Si `estado = 'VALIDADA'`, `id_usuario_validador` y `fecha_validacion` serán obligatorios.
- Si `estado = 'PENDIENTE'` o `estado = 'RECHAZADA'`, esos campos no serán obligatorios.
- La validación y el rechazo solo podrán ser realizados por un usuario con permisos de administrador.

La aplicación controlará los permisos y las transiciones de estado, y registrará el usuario y la fecha al validar la cabeza de serie.


## 37. Auditoría: coherencia del estado de las inscripciones

Se acuerda establecer las siguientes reglas para `INSCRIPCION`:

- `PENDIENTE`: `fecha_validacion` y `motivo_rechazo` deben ser NULL.
- `ACEPTADA`: `fecha_validacion` debe estar informada y `motivo_rechazo` debe ser NULL.
- `RECHAZADA`: `fecha_validacion` y `motivo_rechazo` deben estar informados.

La aplicación validará estas condiciones al crear o cambiar el estado de una inscripción. La fecha de validación corresponderá a la decisión de aceptación o rechazo.


## 38. Auditoría: coherencia del estado de las reclamaciones

Se acuerda establecer las siguientes reglas para `RECLAMACION`:

- `PENDIENTE` y `EN_REVISION`: `resolucion`, `fecha_resolucion` e `id_usuario_resolutor` deben ser NULL.
- `ACEPTADA` y `RECHAZADA`: `resolucion`, `fecha_resolucion` e `id_usuario_resolutor` deben estar informados.
- Solo un usuario con permisos de administrador podrá resolver una reclamación.

La aplicación controlará las transiciones de estado y los permisos. Al resolver la reclamación registrará la resolución, la fecha y el usuario responsable.


## 39. Auditoría: fechas de autorizaciones de usuarios y entidades

Se acuerda establecer para `USUARIO_ENTIDAD` la siguiente restricción:

- `fecha_inicio` será obligatoria.
- `fecha_fin` podrá ser NULL mientras la autorización siga vigente.
- Si `fecha_fin` tiene valor, deberá ser igual o posterior a `fecha_inicio`.

La coherencia se garantizará mediante una restricción CHECK equivalente a `fecha_fin IS NULL OR fecha_fin >= fecha_inicio`, además de la obligatoriedad de `fecha_inicio`.


## 40. Auditoría: fechas de los miembros del jurado

Se acuerda establecer para `MIEMBRO_JURADO` la siguiente restricción:

- `fecha_inicio` será obligatoria.
- `fecha_fin` podrá ser NULL mientras la pertenencia al jurado siga vigente.
- Si `fecha_fin` tiene valor, deberá ser igual o posterior a `fecha_inicio`.

La coherencia se garantizará mediante una restricción CHECK equivalente a `fecha_fin IS NULL OR fecha_fin >= fecha_inicio`, además de la obligatoriedad de `fecha_inicio`.


## 41. Auditoría: restricciones de los resultados de sorteos

Se acuerda establecer para `AGRUPACION_SORTEO` las siguientes reglas:

1. `numero_extraido`, si tiene valor, deberá ser mayor que cero.
2. `orden_resultante`, si tiene valor, deberá ser mayor que cero.
3. No podrá repetirse un mismo `orden_resultante` dentro de un sorteo. La unicidad se aplicará a los valores no NULL.
4. Se permiten varios sorteos en una misma fase, siempre que las reglas configuradas para la edición lo permitan.

Las dos restricciones de positividad se implementarán mediante CHECK. La unicidad de `orden_resultante` se implementará mediante un índice único filtrado/parcial cuando el SGBD lo soporte, o mediante un mecanismo equivalente.


## 42. Auditoría: horario obligatorio de las sesiones

Se acuerda que todas las sesiones tendrán una hora de inicio y una hora de finalización, ambas obligatorias (`NOT NULL`). No se admitirán sesiones sin horario informado, aunque el horario todavía no sea definitivo; deberá completarse antes de registrar la sesión.

Cada sesión tiene un horario general compartido por todas las actuaciones que contiene. Las horas `hora_prevista` y `hora_real` de `ACTUACION` siguen representando el horario particular de cada actuación.

El horario de una sesión puede extenderse después de medianoche. Por tanto, una `hora_fin` menor que `hora_inicio` se interpretará como finalización en el día siguiente a la fecha de `SESION`; no se aplicará una regla simple que exija `hora_fin > hora_inicio` comparando únicamente los valores TIME.


## 43. Auditoría: coherencia de edición en las clasificaciones

Se acuerda garantizar que la agrupación de una fila de `CLASIFICACION` pertenece a la misma edición que la fase indicada.

La coherencia se comprobará siguiendo las relaciones `CLASIFICACION.id_fase → FASE.id_fase → FASE.anio` y `CLASIFICACION.id_agrupacion → AGRUPACION.id_agrupacion → AGRUPACION.anio`. Los dos valores de edición deberán coincidir.

La aplicación comprobará esta condición al crear o modificar una clasificación, dentro de la misma transacción. También deberá impedir cambios posteriores de edición en la fase o agrupación que dejen clasificaciones incoherentes. Podrán utilizarse claves foráneas compuestas u otro mecanismo equivalente del SGBD para reforzar la integridad.


## 44. Auditoría: restricciones de los premios

Se acuerda mantener la estructura de `PREMIO` y establecer estas reglas:

- `id_agrupacion`, `nombre`, `tipo_premio` y `fecha_concesion` serán obligatorios.
- `id_entidad` será opcional, para permitir premios sin una entidad beneficiaria asociada.
- `importe` será opcional. Si tiene valor, deberá ser mayor o igual que cero.

La obligatoriedad de los campos se reflejará mediante `NOT NULL` y el importe se validará mediante un CHECK equivalente a `importe IS NULL OR importe >= 0`.


## 45. Cierre de la auditoría global

El equipo ha revisado y aprobado las comprobaciones finales propuestas para los puntos 19 a 29: autoría, publicaciones y versiones, versiones de composiciones, puntuaciones y detalles, jurado, repertorios y composiciones, cabezas de serie, sorteos, clasificaciones, sanciones y reclamaciones, y revisión documental final.

No se han solicitado cambios adicionales en esas comprobaciones. Se considera completada la auditoría global de coherencia del modelo relacional a nivel de diseño. Queda pendiente la validación del documento por el equipo y, posteriormente, el cierre del Issue #30. El diseño físico y la implementación de la base de datos quedan fuera de este cierre.

## 7. Estado del trabajo

- [x] Transformación inicial de las 40 entidades en tablas.
- [x] Definición inicial de claves primarias.
- [x] Definición inicial de claves foráneas.
- [x] Resolución de relaciones muchos a muchos.
- [x] Documentación inicial de restricciones de unicidad e integridad.
- [x] Revisión global de coherencia y aprobación de las comprobaciones finales (puntos 19–29).
- [ ] Validación del modelo por el equipo.
- [ ] Cierre del Issue #30.
- [ ] Diseño físico y posterior implementación de la base de datos.

