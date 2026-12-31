# Repertorios y composiciones (issue 40)

El administrador los gestiona en `/repertorios`.

- Cada agrupación tiene un único repertorio, que se crea la primera vez que se consulta.
- El repertorio no tiene datos propios que editar (según el modelo relacional).
- Cada composición pertenece a un repertorio y tiene nombre y tipo.
- La primera versión se crea junto con la composición. Las versiones no se modifican ni se borran.
- Cada versión guarda letra, contenido, fecha, usuario y motivo del cambio.
- Cualquiera consulta las letras en `/letras`: solo las de ediciones finalizadas y solo su última versión.
- Pendiente: relación con las actuaciones (`COMPOSICION_ACTUACION`).
