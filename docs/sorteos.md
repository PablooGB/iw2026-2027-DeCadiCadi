# Sorteos (issue 44)

El administrador los gestiona en `/sorteos`.

- Varios sorteos por fase; una agrupación no se repite en el mismo sorteo.
- El orden se asigna al azar y queda fijado. Un sorteo realizado solo se puede anular.
- Cabezas de serie solo en la primera fase, con quién las resuelve, cuándo y posible renuncia.
- Se sigue el modelo relacional: la cabeza de serie se asocia a la fase, no a un sorteo concreto como dice la issue.
- No se comprueban automáticamente los requisitos para ser cabeza de serie: los valida el administrador.
