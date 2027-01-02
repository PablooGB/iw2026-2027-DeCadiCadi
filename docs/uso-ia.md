# Uso de herramientas de inteligencia artificial — DeCadiCadi

**Proyecto:** DeCadiCadi  
**Asignatura:** Ingeniería Web  
**Curso académico:** 2026/2027  

## 1. Objetivo

El equipo utiliza herramientas de inteligencia artificial como apoyo durante la planificación, documentación y desarrollo del proyecto DeCadiCadi. Estas herramientas sirven para facilitar determinadas tareas, pero no sustituyen las decisiones del equipo ni los acuerdos que deben alcanzarse con el cliente.

## 2. Herramientas utilizadas

### ChatGPT (OpenAI)

ChatGPT se ha utilizado como herramienta de asistencia para:

- Organizar y revisar la estructura inicial del repositorio de GitHub.
- Preparar borradores de documentación, incluyendo el plan de proyecto y las convenciones de desarrollo.
- Resolver dudas sobre Git, ramas, commits, Pull Requests y organización del trabajo.
- Revisar la documentación existente e identificar aspectos pendientes de completar.
- Obtener orientación sobre la planificación y el uso responsable de herramientas de IA en el proyecto.

Cuando se utilice para nuevas tareas, se actualizará este documento para reflejar su finalidad real.

### GitHub y herramientas de asistencia al desarrollo

GitHub se utiliza para alojar el repositorio, gestionar el código y la documentación, registrar tareas mediante Issues y organizar el trabajo del equipo.

Si se incorporan agentes de programación u otras herramientas de IA al flujo de trabajo, se documentarán aquí indicando qué herramienta se ha utilizado, para qué tareas y qué cambios ha generado.

Claude (Anthropic)
Claude se ha utilizado como asistente de programación en el inicio y cierre de sesión (issue 49), para:

* Generar la configuración de Spring Security, la pantalla de login y la carga de usuarios y roles.
* Generar la creación del administrador inicial mediante variables de entorno.
* Añadir el botón de inicio y cierre de sesión y permitir el acceso público a las vistas existentes.
* Generar las pruebas de inicio de sesión.
* Resolver dudas sobre Git al incorporar los cambios.
* Generar el registro, la administración de usuarios, el control de acceso por roles, sus pruebas y docs/usuarios.md.
* Generar el workflow de integración continua (issue 24) y su documentación.
* Generar la gestión de entidades y autorizaciones (issue 48), sus pruebas y docs/entidades.md (probado; pendiente de revisión por el equipo).
* Generar la gestión de premios (issue 47), sus pruebas y docs/premios.md (probado; pendiente de revisión por el equipo).
* Generar la gestión de ediciones (issue 37), sus pruebas y docs/ediciones.md (pendiente de revisar y probar).
* Generar la gestión de fases y sesiones (issue 38), sus pruebas y docs/fases-sesiones.md (pendiente de revisar y probar).
* Generar las reglas por modalidad (issue 50), sus pruebas y docs/modalidades.md (pendiente de revisar y probar).
* Adaptar las issues 37, 38 y 50 al modelo relacional (pendiente de revisar y probar).
* Generar los parámetros de clasificación (issue 51) y sus pruebas (pendiente de revisar y probar).
* Generar la gestión del jurado (issue 41) y sus pruebas (pendiente de revisar y probar).
* Generar la gestión de actuaciones (issue 39) y sus pruebas (pendiente de revisar y probar).
* Generar el calendario público (issue 38) y la retirada de composiciones (issue 39).
* Generar las puntuaciones (issue 42), sus pruebas y el cierre de sesión en la cabecera.
* Generar los sorteos y cabezas de serie (issue 44) y sus pruebas.
* Generar las clasificaciones (issue 43) y sus pruebas.
* Generar la gestión de publicaciones oficiales (issue 46), sus pruebas y docs/publicaciones.md (probado; pendiente de revisión por el equipo).
* Generar la gestión de sanciones (issue 45), sus pruebas y docs/sanciones.md (probado; pendiente de revisión por el equipo).
* Generar los repertorios y composiciones con sus versiones (issue 40), sus pruebas y docs/repertorios.md (pendiente de revisar y probar).
* Generar las reclamaciones y su historial (issue 45) y sus pruebas (pendiente de revisar y probar).
* Generar las consultas públicas de premios y letras (issues 47 y 40) y sus pruebas (pendiente de revisar y probar).
* Conectar el catálogo público de agrupaciones con la base de datos, añadir pruebas de su filtrado y documentar cómo ejecutar las pruebas (issue 23; pendiente de revisar y probar).
* Generar las inscripciones por entidad y su historial (issue 48), sus pruebas y docs/inscripciones.md (pendiente de revisar y probar).

Verificación: las 5 pruebas del proyecto pasan y se ha comprobado el inicio de sesión en el navegador.

## 3. Criterios de uso responsable

El equipo se compromete a seguir estos criterios:

1. **Revisión humana:** todo texto, código, prueba o configuración generado con ayuda de IA será revisado antes de incorporarlo al repositorio.
2. **Comprensión del trabajo:** los integrantes responsables deberán comprender los cambios que acepten y ser capaces de explicarlos y modificarlos.
3. **Verificación:** las propuestas técnicas se contrastarán con los requisitos acordados, la documentación de las tecnologías utilizadas y las pruebas pertinentes.
4. **Requisitos acordados con el cliente:** la IA podrá ayudar a redactar y analizar requisitos, pero estos deberán surgir de la comunicación con el profesor, que actúa como cliente, y de los acuerdos registrados por el equipo.
5. **Seguridad y privacidad:** no se introducirán contraseñas, tokens, claves privadas ni información confidencial en las herramientas de IA.
6. **Responsabilidad:** la persona que revise, firme e integre un cambio será responsable de comprobar su corrección y justificarlo.
7. **Transparencia:** se mantendrá actualizada la documentación sobre las herramientas utilizadas y su finalidad.

## 4. Aplicación al flujo de trabajo

La IA podrá utilizarse como apoyo en el análisis, diseño, programación, pruebas y documentación. Los cambios que afecten al repositorio se someterán al mismo proceso de revisión que el resto del trabajo: registro de la tarea cuando corresponda, modificación controlada, comprobación y revisión antes de integrar.

Las decisiones relevantes y los requisitos acordados con el cliente se registrarán en el repositorio. Ninguna propuesta generada por IA se considerará automáticamente un requisito aprobado.

## 5. Actualización del documento

Este documento se actualizará cuando se incorporen nuevas herramientas de IA o cambie su finalidad dentro del proyecto. La información recogida deberá corresponder al uso real realizado por los integrantes del equipo.

La utilización de IA es una actividad de apoyo; las decisiones, la calidad del producto y la responsabilidad sobre los resultados corresponden al equipo de DeCadiCadi.
