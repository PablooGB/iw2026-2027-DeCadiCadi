# DeCadiCadi

Plataforma web para la gestión del Concurso Oficial de Agrupaciones Carnavalescas de Cádiz (COAC) y la conservación de la memoria histórica del Carnaval.

## Objetivos

- Facilitar la gestión de las ediciones del concurso.
- Consultar agrupaciones, autores, repertorios y resultados.
- Conservar y consultar el archivo histórico del Carnaval.
- Gestionar las inscripciones, las fases y la programación.
- Proporcionar acceso a la información según los permisos de cada usuario.

## Equipo

- **Integrante 1:** Pablo Granada Borga
- **Integrante 2:** Alejandro Álvarez Cerviño
- **Integrante 3:** Rubén Gutiérrez Villarin

## Tecnologías

- **Lenguaje:** Java 21.
- **Framework backend:** Spring Boot 4.
- **Framework de interfaz web:** Vaadin 25.
- **Gestión de dependencias y construcción:** Apache Maven.
- **Control de versiones y colaboración:** Git y GitHub.
- **Integración continua:** GitHub Actions.
- **Despliegue:** AWS.

## Documentación

La documentación del proyecto se encuentra en la carpeta [`docs/`](docs/).

- [Plan de proyecto](docs/plan-proyecto.md)
- [Uso de herramientas de inteligencia artificial](docs/uso-ia.md)
- [Preguntas y Respuestas sobre las reglas del Coac](docs/COAC_2027_preguntas_y_respuestas.md)

Los siguientes documentos se incorporarán a medida que avance el desarrollo:

- Análisis de requisitos.
- Diseño y construcción.
- Pruebas.
- Despliegue y operaciones.

También se puede consultar [`AGENTS.md`](AGENTS.md) para conocer las convenciones de desarrollo y las pautas de uso responsable de herramientas de inteligencia artificial.

## Pruebas

Se ejecutan desde la carpeta del proyecto, con Java 21. Usan una base de datos en memoria, así que no necesitan Docker.

```
./mvnw test        # Linux, macOS o Git Bash
.\mvnw.cmd test    # PowerShell
```

## Gestión del proyecto

El equipo trabajará con Scrum, organizando el desarrollo en sprints de entre dos y tres semanas. Se utilizarán las Issues de GitHub para gestionar tareas, historias de usuario e incidencias, y las Pull Requests para revisar los cambios antes de integrarlos en la rama principal.

## Estado del proyecto

Proyecto académico de la asignatura Ingeniería Web de la Universidad de Cádiz, curso 2026/2027.
