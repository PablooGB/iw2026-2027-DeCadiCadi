# Modelo Entidad-Relación global de DeCadiCadi

## 1. Objetivo

Este documento recoge el modelo Entidad-Relación global de DeCadiCadi, integrando los nueve bloques del diseño conceptual.

El objetivo es representar las entidades, sus atributos, relaciones, cardinalidades y restricciones necesarias para gestionar el COAC.

El modelo contempla la gestión de ediciones, agrupaciones, modalidades, componentes, usuarios, entidades solicitantes, inscripciones, autorías, continuidad histórica, fases, sesiones, actuaciones, jurados, puntuaciones, clasificaciones, sorteos, repertorios, sanciones, reclamaciones y publicaciones.

## 2. Estado del modelo

- [x] Revisión conceptual de los nueve bloques por el equipo.
- [x] Integración inicial de las entidades en un único diagrama.
- [x] Revisión de las principales relaciones y cardinalidades.
- [x] Resolución de las decisiones de diseño conceptuales.
- [ ] Revisión final de claves y restricciones.
- [ ] Aprobación definitiva del diagrama global por el equipo.

## 3. Diagrama Entidad-Relación

El siguiente diagrama integra los nueve bloques del diseño conceptual y recoge las decisiones acordadas durante su revisión.

```mermaid
erDiagram
    EDICION ||--o{ AGRUPACION : contiene

    PERSONA ||--o{ PARTICIPACION : realiza
    AGRUPACION ||--o{ PARTICIPACION : tiene

    AGRUPACION ||--|| REPERTORIO : posee
    REPERTORIO ||--o{ COMPOSICION : contiene

    PERSONA ||--o{ AUTORIA : realiza
    AGRUPACION ||--o{ AUTORIA : tiene

    AGRUPACION ||--o| CONTINUIDAD_HISTORICA : origen
    AGRUPACION ||--o| CONTINUIDAD_HISTORICA : sucesora
    USUARIO ||--o{ CONTINUIDAD_HISTORICA : valida

    PERSONA o|--o| USUARIO : vincula

    USUARIO ||--o{ USUARIO_ROL : tiene
    ROL ||--o{ USUARIO_ROL : asignado

    USUARIO ||--o{ USUARIO_ENTIDAD : autorizado
    ENTIDAD ||--o{ USUARIO_ENTIDAD : cuenta_con

    ENTIDAD ||--o{ INSCRIPCION : solicita
    AGRUPACION ||--o| INSCRIPCION : registra

    INSCRIPCION ||--o{ HISTORIAL_INSCRIPCION : conserva
    USUARIO ||--o{ HISTORIAL_INSCRIPCION : modifica

    PARTICIPACION ||--|{ DETALLE_PARTICIPACION : desglosa
    TIPO_PARTICIPACION ||--o{ DETALLE_PARTICIPACION : clasifica

    PARTICIPACION ||--o{ HISTORIAL_PARTICIPACION : registra
    USUARIO ||--o{ HISTORIAL_PARTICIPACION : modifica

    EDICION ||--o{ REGLA_MODALIDAD : configura

    EDICION ||--o{ FASE : organiza
    FASE ||--o{ SESION : contiene
    SESION ||--o{ ACTUACION : programa
    AGRUPACION ||--o{ ACTUACION : realiza

    EDICION ||--|| JURADO : dispone
    JURADO ||--|{ MIEMBRO_JURADO : integra
    PERSONA ||--o{ MIEMBRO_JURADO : participa

    EDICION ||--o{ CRITERIO_PUNTUACION : configura
    MIEMBRO_JURADO ||--o{ PUNTUACION : emite
    ACTUACION ||--o{ PUNTUACION : recibe

    PUNTUACION ||--|{ DETALLE_PUNTUACION : contiene
    CRITERIO_PUNTUACION ||--o{ DETALLE_PUNTUACION : evalua

    FASE ||--o{ PARAMETRO_CLASIFICACION : configura
    FASE ||--o{ CLASIFICACION : tiene
    AGRUPACION ||--o{ CLASIFICACION : obtiene

    EDICION ||--o{ SORTEO : organiza
    FASE ||--o{ SORTEO : corresponde

    SORTEO ||--o{ AGRUPACION_SORTEO : incluye
    AGRUPACION ||--o{ AGRUPACION_SORTEO : participa

    SORTEO ||--o{ CABEZA_SERIE : contempla
    AGRUPACION ||--o{ CABEZA_SERIE : designada
    USUARIO ||--o{ CABEZA_SERIE : valida

    AGRUPACION ||--o{ PREMIO : recibe
    ENTIDAD o|--o{ PREMIO : beneficiaria

    COMPOSICION ||--o{ VERSION_COMPOSICION : versiona
    COMPOSICION ||--o{ COMPOSICION_ACTUACION : interpreta
    ACTUACION ||--|{ COMPOSICION_ACTUACION : incluye
    VERSION_COMPOSICION ||--o{ COMPOSICION_ACTUACION : utiliza

    AGRUPACION ||--o{ SANCION : recibe
    SANCION ||--o| RECLAMACION : origina
    USUARIO ||--o{ RECLAMACION : presenta

    RECLAMACION ||--o{ HISTORIAL_RECLAMACION : conserva
    USUARIO ||--o{ HISTORIAL_RECLAMACION : interviene

    EDICION ||--o{ PUBLICACION : contiene
    FASE o|--o{ PUBLICACION : corresponde

    PUBLICACION ||--|{ VERSION_PUBLICACION : versiona
    USUARIO ||--o{ VERSION_PUBLICACION : crea
    USUARIO o|--o{ VERSION_PUBLICACION : aprueba
```

### 3.1. Relaciones representadas

**Bloque 1. Ediciones, agrupaciones y personas**

- Una edición contiene varias agrupaciones.
- Cada agrupación pertenece a una única edición.
- Una persona puede participar en varias agrupaciones mediante Participacion.
- Una agrupación puede tener varias participaciones.
- Cada agrupación tiene exactamente un repertorio.
- Un repertorio puede contener cero o muchas composiciones.
- Cada composición pertenece a un único repertorio.
- Una persona puede tener varias autorías.
- Una agrupación puede tener varias autorías.
- Las agrupaciones pueden relacionarse mediante continuidad histórica.
- Una agrupación puede tener como máximo una sucesora y una predecesora.
- La continuidad histórica es opcional y debe ser validada por un administrador.

**Bloque 2. Usuarios, roles, entidades e inscripciones**

- Un usuario puede estar vinculado opcionalmente a una persona.
- Un usuario puede tener varios roles y un rol puede asignarse a varios usuarios.
- Los usuarios pueden estar autorizados para gestionar entidades.
- Una entidad puede tener varios usuarios autorizados.
- Una entidad puede solicitar varias inscripciones.
- Una agrupación puede tener como máximo una inscripción.
- Cada inscripción corresponde a una agrupación y a una entidad solicitante.
- Una inscripción puede conservar varios registros históricos.
- Un usuario puede modificar diferentes inscripciones.
- La corrección y el reenvío de una inscripción actualizan la misma inscripción, conservando su historial.

**Bloque 3. Participaciones e historial**

- Una participación relaciona una persona con una agrupación.
- Una participación debe tener al menos un detalle de participación.
- Cada detalle corresponde a un único tipo de participación.
- Una participación puede tener varios registros históricos.
- Un usuario puede registrar modificaciones en diferentes participaciones.
- Los detalles permiten representar los diferentes papeles de una persona dentro de una agrupación.
- La autoría es independiente de la participación como componente.
- Una persona puede ser autora sin formar parte de la agrupación.

**Bloque 4. Fases, sesiones, actuaciones y jurado**

- Una edición puede tener varias fases.
- Una fase puede contener varias sesiones.
- Una sesión puede incluir varias actuaciones.
- Una agrupación puede realizar varias actuaciones.
- Cada actuación corresponde a una sesión y a una agrupación.
- Una agrupación no puede actuar dos veces en una misma sesión.
- Cada edición dispone de exactamente un jurado.
- Un jurado debe estar formado por uno o varios miembros.
- Una persona puede participar en distintos jurados.
- Una persona no puede aparecer duplicada dentro del mismo jurado.

**Bloque 5. Puntuaciones y clasificaciones**

- Una edición configura varios criterios de puntuación.
- Los criterios se definen para una edición y una modalidad.
- Un miembro del jurado puede emitir varias puntuaciones.
- Una actuación puede recibir varias puntuaciones.
- Cada puntuación debe contener uno o varios detalles.
- Cada detalle de puntuación corresponde a un criterio.
- Una fase puede tener varios parámetros de clasificación.
- Los parámetros establecen las condiciones de cálculo de las clasificaciones de esa fase.
- Una fase puede tener varias clasificaciones.
- Una agrupación puede obtener varias clasificaciones en distintas fases.
- Una agrupación puede tener como máximo una clasificación por fase.
- La clasificación almacena el resultado obtenido por la agrupación y los datos que justifican ese resultado.

**Bloque 6. Sorteos, cabezas de serie y premios**

- Una edición puede tener varios sorteos.
- Cada sorteo corresponde a una única fase.
- Una fase puede tener varios sorteos.
- Un sorteo incluye varias agrupaciones mediante AgrupacionSorteo.
- Una agrupación puede participar en distintos sorteos.
- Una agrupación no puede aparecer dos veces en el mismo sorteo.
- El sorteo conserva el orden definitivo asignado a las agrupaciones.
- Las cabezas de serie se determinan teniendo en cuenta los requisitos establecidos.
- La administración valida las cabezas de serie antes del sorteo.
- Se registra quién realiza la validación.
- Una agrupación puede recibir varios premios.
- Un premio puede tener opcionalmente una entidad beneficiaria.

**Bloque 7. Repertorios, composiciones y versiones**

- Cada agrupación tiene exactamente un repertorio.
- Un repertorio puede estar vacío o contener varias composiciones.
- Una composición puede tener varias versiones.
- Las composiciones pueden relacionarse con varias actuaciones mediante ComposicionActuacion.
- Una actuación incluye una o varias composiciones.
- Cada interpretación utiliza una versión concreta de la composición.
- Se conserva el orden de interpretación de las composiciones.
- Las versiones antiguas se mantienen para conservar el histórico.
- No se presupone que una agrupación interprete las mismas composiciones en todas las fases.

**Bloque 8. Sanciones y reclamaciones**

- Una agrupación puede recibir varias sanciones.
- Una sanción puede dar lugar a cero o una reclamación.
- Cada reclamación corresponde a una única sanción.
- Un usuario puede presentar reclamaciones.
- Una reclamación conserva su historial de modificaciones y comunicaciones.
- Los usuarios que intervienen en una reclamación quedan identificados.
- Las reclamaciones son privadas para la administración y el usuario reclamante.
- Las sanciones y sus efectos oficiales son públicos cuando corresponda.
- La edición de una sanción se obtiene a través de la agrupación sancionada.

**Bloque 9. Publicaciones y versiones**

- Una edición puede tener varias publicaciones.
- Cada publicación pertenece a una edición.
- Una publicación puede corresponder a una fase concreta o a toda la edición.
- Toda publicación tiene al menos una versión.
- La primera versión se crea al registrar la publicación.
- Cada modificación de una publicación genera una nueva versión.
- Cada versión tiene un usuario creador.
- Una versión puede tener un usuario aprobador.
- El creador y el aprobador pueden ser el mismo usuario si tiene permisos de administrador.
- Se conservan las fechas de creación, aprobación y publicación.
- Las publicaciones permiten mantener una memoria histórica pública.

### 3.2. Cardinalidades y restricciones acordadas

Las siguientes cardinalidades y restricciones recogen las decisiones adoptadas durante la revisión conceptual:

- Cada agrupación pertenece a una única edición.
- Cada agrupación tiene exactamente un repertorio.
- Un repertorio puede contener cero o muchas composiciones.
- Una agrupación puede tener como máximo una sucesora y una predecesora en la continuidad histórica.
- La continuidad histórica es opcional y requiere validación administrativa.
- La vinculación entre Usuario y Persona es opcional.
- Una entidad puede gestionar varias inscripciones.
- Una agrupación puede tener como máximo una inscripción.
- Una participación debe tener al menos un detalle de participación.
- Cada detalle de participación corresponde a un único tipo de participación.
- Cada edición tiene exactamente un jurado.
- Cada jurado tiene uno o varios miembros.
- Una persona no puede repetirse dentro del mismo jurado.
- Una agrupación no puede actuar dos veces en una misma sesión.
- Cada fase puede tener varios parámetros de clasificación.
- Cada clasificación corresponde a una agrupación y una fase.
- Una agrupación puede tener como máximo una clasificación por fase.
- Cada sorteo pertenece a una única fase.
- Una fase puede tener cero o varios sorteos.
- Una agrupación no puede repetirse dentro de un mismo sorteo.
- Cada puntuación tiene uno o varios detalles.
- Solo los vocales titulares y suplentes pueden puntuar.
- Una sanción puede tener cero o una reclamación.
- Toda publicación tiene al menos una versión.
- La fase asociada a una publicación es opcional.

### 3.3. Reglas de negocio de las participaciones

- Una persona puede desempeñar varios papeles dentro de una agrupación.
- Se contemplan titulares, figurantes e intérpretes ocasionales.
- Se debe registrar si una persona canta, habla o utiliza instrumentos.
- Cuando corresponda, se debe identificar el instrumento.
- Los figurantes no cantan, hablan ni tocan instrumentos.
- Los intérpretes ocasionales sí pueden realizar estas actividades.
- Las altas, bajas y modificaciones deben conservarse en el historial.
- No se deben eliminar físicamente los registros históricos.
- La participación se identifica mediante la clave compuesta `id_persona + id_agrupacion`.
- El historial de participaciones referencia esa participación.
- La autoría es independiente de la participación como componente.
- Una agrupación puede tener como máximo dos personas autoras acreditadas en total.
- Una misma persona puede ser autora de letra y música sin contar como dos personas autoras.
- Se debe distinguir si la autoría corresponde a letra, música o ambas.
- El autor no tiene que ser necesariamente componente de la agrupación.
- El portavoz se representa mediante un detalle de participación y debe formar parte de la agrupación.

### 3.4. Reglas de negocio de fases y actuaciones

- Las fases son configurables por edición.
- Para COAC 2027 se contemplan clasificatoria, cuartos, semifinales y final.
- Los cuartetos no tienen fase de cuartos.
- Una agrupación no puede actuar dos veces en una misma sesión.
- Los miembros del jurado pueden tener cargos de presidencia, secretaría, vocal titular o vocal suplente.
- Se debe registrar el cargo y la modalidad correspondiente.
- Una persona no puede aparecer duplicada dentro del mismo jurado.
- Solo los vocales titulares y suplentes pueden puntuar.
- La presidencia y la secretaría no pueden emitir puntuaciones.

### 3.5. Reglas de negocio de puntuaciones y clasificaciones

- Los criterios y coeficientes son configurables por edición y modalidad.
- Cada criterio pertenece a una única edición y modalidad.
- Cada vocal puntúa individualmente.
- Se conservan las notas originales.
- Cada puntuación corresponde a un miembro del jurado y a una actuación.
- Cada puntuación contiene uno o varios detalles.
- Cada detalle está asociado a un criterio de puntuación.
- El cálculo de resultados es automático.
- Se elimina la nota más alta y la más baja cuando corresponda.
- Se conservan las puntuaciones de cada fase y las acumuladas.
- Se contempla el arrastre de puntuaciones entre fases.
- La clasificación considera puntuación mínima, plazas y desempates.
- Una agrupación puede tener una clasificación por fase.
- La combinación de fase y agrupación debe ser única: `UNIQUE(id_fase, id_agrupacion)`.
- Los parámetros de clasificación se asocian a la fase correspondiente.
- Los resultados acumulados también se conservan.

### 3.6. Reglas de negocio de sorteos y premios

- El sorteo se realiza automáticamente.
- Cada sorteo pertenece a una única fase.
- Una fase puede tener varios sorteos.
- El orden definitivo debe quedar almacenado.
- Las cabezas de serie se determinan mediante requisitos relacionados con continuidad, componentes, autoría y modalidad.
- La administración valida las cabezas de serie antes del sorteo.
- Se registra el usuario que valida y la fecha de validación.
- No se añade un atributo `es_cabeza_serie` a Agrupacion, ya que esta condición se representa mediante CabezaSerie.
- El orden asignado no puede repetirse dentro del mismo sorteo: `UNIQUE(id_sorteo, orden_asignado)`.
- Una agrupación no puede repetirse dentro del mismo sorteo.
- Los premios almacenan tipo, puesto, importe y descripción.
- Un premio puede tener una entidad beneficiaria opcional.

### 3.7. Reglas de negocio de repertorios y composiciones

- Cada agrupación tiene un único repertorio.
- Un repertorio puede estar vacío.
- Las autorías de las composiciones se obtienen mediante Autoria.
- No se registra una segunda autoría para la misma composición.
- Se contemplan tipos como pasodoble, cuplé, tango, parodia y popurrí.
- Se conservan las versiones antiguas de las composiciones.
- Se permite recuperar versiones anteriores.
- Cada actuación registra las composiciones interpretadas y su orden.
- Cada interpretación identifica la versión concreta utilizada.
- No se presupone que una agrupación interprete las mismas composiciones en todas las fases.

### 3.8. Reglas de negocio de sanciones y reclamaciones

- Una sanción puede tener cero o una reclamación.
- Una reclamación corresponde a una única sanción.
- Se conserva el motivo, estado y resolución de la reclamación.
- Se registran las comunicaciones y modificaciones.
- Los usuarios que intervienen en la reclamación quedan identificados.
- Las reclamaciones son privadas para la administración y el usuario reclamante.
- Ningún otro representante de la misma entidad puede consultar una reclamación que no haya presentado.
- Las sanciones y sus efectos oficiales son públicos cuando corresponda.
- La edición se obtiene a través de la agrupación asociada a la sanción.

### 3.9. Reglas de negocio de publicaciones

- Las publicaciones pueden recoger clasificaciones, puntuaciones, premios y otros resultados.
- Cada publicación pertenece a una edición.
- La publicación puede estar asociada a una fase o referirse a toda la edición.
- Toda publicación tiene al menos una versión.
- La primera versión se crea al registrar la publicación.
- Cada modificación genera una nueva versión.
- Cada versión tiene un usuario creador y puede tener un usuario aprobador.
- La administración aprueba las publicaciones.
- El creador y el aprobador pueden ser el mismo usuario si dispone de permisos de administrador.
- Se almacenan las fechas de creación, aprobación y publicación.
- Se mantiene una memoria histórica pública sin necesidad de iniciar sesión.
- Se respetan las restricciones de privacidad de la información.

## 4. Decisiones de diseño y aspectos para la revisión final

Aunque las decisiones conceptuales principales ya han sido acordadas, antes de implementar el modelo lógico y la base de datos se deben revisar los siguientes aspectos técnicos:

- Comprobar las claves primarias y foráneas de todas las entidades.
- Revisar la implementación de la clave compuesta de Participacion y su referencia desde HistorialParticipacion.
- Concretar cómo se representan los límites y requisitos de ReglaModalidad para cada edición y modalidad.
- Concretar los atributos de ParametroClasificacion y su utilización en el cálculo de Clasificacion.
- Revisar las restricciones de unicidad de continuidad histórica.
- Concretar cómo se almacenan los datos de validación administrativa de ContinuidadHistorica y CabezaSerie.
- Comprobar las restricciones de unicidad de Usuario, Entidad e Inscripcion.
- Revisar las restricciones de los tipos de participación según modalidad.
- Concretar cómo se almacenan los coeficientes y valores de CriterioPuntuacion.
- Revisar las claves y restricciones de ComposicionActuacion para identificar la versión concreta utilizada.
- Comprobar las restricciones de unicidad de los sorteos y del orden asignado.
- Revisar cómo se almacenan los datos de aprobación y publicación de VersionPublicacion.
- Comprobar que las restricciones de privacidad de las reclamaciones se aplican correctamente.

Estas cuestiones corresponden a la concreción del diseño lógico y físico, sin modificar las decisiones conceptuales acordadas.

## 5. Aprobación

El modelo conceptual de los nueve bloques ha sido revisado por el equipo y sus principales decisiones han sido acordadas.

El diagrama global integra las entidades, relaciones y cardinalidades definidas durante esa revisión.

Antes de comenzar la implementación de la base de datos, el equipo deberá revisar el diagrama global y aprobar formalmente el modelo.

Hasta entonces, este documento representa la versión de trabajo consolidada del modelo Entidad-Relación global de DeCadiCadi.