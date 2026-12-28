# Repertorios y composiciones (issue 40)

El administrador los gestiona en `/repertorios`.

- Cada agrupación tiene un único repertorio, que se crea la primera vez que se consulta.
- El repertorio no tiene datos propios que editar (según el modelo relacional).
- Cada composición pertenece a un repertorio y tiene nombre y tipo.
- La primera versión se crea junto con la composición. Las versiones no se modifican ni se borran.
- Cada versión guarda letra, contenido, fecha, usuario y motivo del cambio.
- Pendiente: consulta pública de letras y relación con las actuaciones (`COMPOSICION_ACTUACION`).
