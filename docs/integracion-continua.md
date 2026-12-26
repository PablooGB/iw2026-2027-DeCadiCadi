# Integración continua (issue 24)

El workflow `.github/workflows/ci.yml` compila y prueba el proyecto con Java 21
en cada Pull Request hacia `main` y en cada actualización de `main`.
Usa caché de dependencias Maven y falla si falla la compilación o alguna prueba.

El resultado se consulta en la pestaña Actions o en el propio Pull Request.

Para ejecutar lo mismo en local:

    ./mvnw -B verify
