# Usuarios, roles y permisos (issue 49)

## Roles y permisos

| Funcionalidad | Sin sesión | REPRESENTANTE | JURADO | ADMINISTRADOR |
|---|---|---|---|---|
| Inicio y agrupaciones | Sí | Sí | Sí | Sí |
| Registro e inicio de sesión | Sí | Sí | Sí | Sí |
| Gestión de usuarios (`/usuarios`) | No | No | No | Sí |

Los roles son fijos (`NombreRol`) y se crean al arrancar. Un usuario puede tener varios.
El registro público asigna siempre `REPRESENTANTE`.

Para proteger una vista nueva se usa `@RolesAllowed`, `@PermitAll` o `@AnonymousAllowed`.
Sin anotación, nadie puede entrar. En los servicios se usa `@PreAuthorize`.

## Seguridad

- Las contraseñas se guardan como hash BCrypt (entre 8 y 72 caracteres).
- El correo es único, sin distinguir mayúsculas.
- Una cuenta desactivada no puede entrar y su sesión abierta se cierra en la siguiente petición.
- Si cambian los roles o el correo de un usuario, tiene que volver a iniciar sesión.
- Un administrador no puede desactivarse ni quitarse su propio rol.
- La sesión caduca tras 30 minutos sin actividad y los accesos fallidos se registran.

## Primer administrador

Se crea al arrancar si existen las variables `ADMIN_EMAIL` y `ADMIN_PASSWORD`.

## Pruebas

`./mvnw test` cubre registro, validación, duplicados, permisos, inicio de sesión y cuentas desactivadas.

## Pendiente

- La base de datos es H2 en memoria: los datos se pierden al reiniciar.
- En producción, activar `server.servlet.session.cookie.secure=true` (requiere HTTPS).
