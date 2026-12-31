# Documento de análisis de requisitos del sistema

## Introducción

El proyecto Rocódromo es un juego de mesa competitivo que simula una carrera de escalada deportiva entre varios jugadores. Su principal funcionalidad es ofrecer una experiencia lúdica y estratégica en la que los participantes deben gestionar recursos (cuerdas y mosquetones) para ascender lo más alto posible por una pared modular construida con tramos intercambiables.

Este juego aporta valor como herramienta de entretenimiento para niños y adultos, fomentando la planificación táctica, la gestión de recursos y la toma de decisiones bajo presión. Además, su mecánica accesible permite partidas rápidas, lo que lo convierte en una excelente opción para sesiones breves de juego.

## Objetivos de la implementación

- Simular la experiencia de una competición de escalada.
- Diseñar un sistema de juego dinámico, accesible y rejugable.
- Promover la interacción entre jugadores y fomentar la estrategia.
- Implementar un flujo de partida sólido y sincronizado para varios jugadores, asegurando la coherencia del estado del juego.
- Integrar medidas de trazabilidad, fiabilidad y seguridad para garantizar el correcto funcionamiento en entornos multiusuario.
- Aplicar patrones de diseño, separación por capas y repositorios.


## Número de jugadores permitidos

- **Mínimo:** 2 jugadores.  
- **Máximo:** 4 jugadores.

## Desarrollo típico de una partida

1. **Inicio:** cada jugador comienza en la base de la pared de escalada.
2. **Turnos:** en su turno, un jugador puede:
   - Prepararse (obtener cuerdas para escalar).
   - Escalar (utilizar las cuerdas para ascender por secciones del rocódromo).
3. **Avance:** los jugadores escalan una pared compuesta por tres niveles (fácil, medio y difícil).
4. **Plantarse.** Durante su turno, cualquier jugador situado en una presa del tercer nivel puede pulsar **To stick** para iniciar la ronda final.
5. **Ronda final.** Los demás completan los turnos necesarios para igualar el total del jugador que se plantó.

## Duración estimada de las partidas

- La duración media de una partida es de 10 minutos, aunque puede variar ligeramente según el número de jugadores y su experiencia.

## Condiciones de finalización de la partida

- La partida finaliza cuando los demás han alcanzado el número de turnos completados por quien se plantó, contando el turno en que lo hizo.

## Criterios de victoria

- Gana quien termine en el nivel más alto y, dentro de ese nivel, en la presa de mayor altura.
- Si dos o más jugadores terminan en el mismo nivel y a la misma altura, comparten la victoria.



## Tipos de Usuarios / Roles

**Jugador:** Usuario registrado que puede crear partidas, unirse a ellas, consultar y editar su propio perfil y controlar un escalador durante el juego.

**Administrador:** Usuario con permisos especiales para gestionar usuarios y partidas. Desde **Users** puede crear cuentas de jugador o administrador, editar sus datos y contraseñas, modificar roles y eliminar otras cuentas. El sistema debe conservar al menos un administrador.

**Visitante:** Persona que puede consultar la información pública y el manual, registrarse como jugador e iniciar sesión.

## Historias de Usuario

Las historias describen los requisitos de la versión web. Las imágenes de los mockups pertenecen al diseño inicial.

 ### HU-01: Visualizar reserva de cuerdas ([ISSUE](https://github.com/orgs/gii-is-DP1/projects/250/views/1?pane=issue&itemId=117605609&issue=gii-is-DP1%7CDP1-2024-2025--l5-03%7C342))
|Como jugador, quiero visualizar la reserva de cuerdas ordenadas por color y longitud, para facilitar mi elección.| 
|-----|
|![Mockup acciones](./images/mock-ups/hu-1.png)|
|La reserva **Rope supply** se muestra debajo del tablero, centrada tanto con **Players** abierto como cerrado. Cada familia muestra cuerdas de menor a mayor longitud con nombre, longitud y mosquetones. El título y el nombre de cada cuerda usan el color del grupo.|

### HU-02: Seleccionar acción del turno ([ISSUE](https://github.com/orgs/gii-is-DP1/projects/250/views/1?pane=issue&itemId=117605636&issue=gii-is-DP1%7CDP1-2024-2025--l5-03%7C343))
|Como jugador quiero que el sistema me permita elegir entre preparar una cuerda o escalar para adaptar mi estrategia.|
|-----|
|![Mockup acciones](./images/mock-ups/hu-2.png)|
|En el turno propio aparecen **Preparing** y **Climbing** en el aviso superior. El jugador puede recorrer el tablero mientras elige.|

### HU-03: Gestionar inventario de cuerdas ([ISSUE](https://github.com/orgs/gii-is-DP1/projects/250/views/1?pane=issue&itemId=117605808&issue=gii-is-DP1%7CDP1-2024-2025--l5-03%7C344))
|Como jugador quiero que el sistema me permita gestionar el inventario de cuerdas para decidir cuáles conservar o devolver.|
|-----|
|![Mockup inventario](./images/mock-ups/hu-3.png)|
|![Mockup inventario](./images/mock-ups/hu-4-3.png)|

|El contador de la reserva muestra el espacio ocupado de las tres cuerdas posibles. Durante **Preparing**, **Return rope** devuelve la cuerda más corta del color elegido al banco común. Con el inventario lleno, se desactivan las opciones para tomar otra cuerda y se resaltan en su color los botones de los grupos que el jugador lleva.|

### HU-04: Obtener cuerda más larga pagando mosquetones ([ISSUE](https://github.com/orgs/gii-is-DP1/projects/250/views/1?pane=issue&itemId=117605853&issue=gii-is-DP1%7CDP1-2024-2025--l5-03%7C345))
|Como jugador quiero que el sistema me permita pagar mosquetones para obtener una cuerda más larga y así planificar mejor mis movimientos.|
|-----|
|![Mockup mosquetones](./images/mock-ups/hu-4.png)|
|![Mockup mosquetones](./images/mock-ups/hu-4-2.png)|
|**Add carabiner** coloca un mosquetón del jugador en la cuerda más corta disponible del color elegido. Cada mosquetón de esa cuerda permite saltar una posición en el grupo. El botón destacado para tomar una cuerda más larga muestra su nombre, longitud y cuántas se omiten mediante **Skip**. **Add carabiner** se desactiva cuando el jugador no tiene mosquetones o no puede añadir otro a esa cuerda. Al tomar una cuerda, sus mosquetones pasan al inventario personal y termina el turno.|

### HU-05: Cambio de turno automático ([ISSUE])
|Como jugador quiero que el sistema cambie automáticamente el turno al cumplirse las condiciones de cierre para mantener el flujo de la partida.|
|-----|
|![Mockup cambio de turno](./images/mock-ups/hu-5.png)|
|El sistema cambia automáticamente el turno tras tomar una cuerda al preparar, completar la tercera escalada válida, quedarse sin cuerdas tras una escalada válida, alcanzar tres intentos fallidos por falta de color o plantarse. Las caídas se resuelven según la HU-13. El jugador saliente pasa a `WAITING` y el siguiente pasa a `ACTIVE`.|


### HU-06: Validar escalada antes del movimiento ([ISSUE](https://github.com/orgs/gii-is-DP1/projects/250/views/1?pane=issue&itemId=117605970&issue=gii-is-DP1%7CDP1-2024-2025--l5-03%7C347))
|Como jugador quiero que el sistema valide si una cuerda es válida para escalar antes de mover al personaje para evitar movimientos inválidos.|
|-----|
|Después de la salida gratuita, el jugador elige una presa libre. El sistema selecciona la cuerda más larga del inventario que coincida con el color de la presa y comprueba su longitud. El tablero muestra el color y la distancia al pasar el cursor sobre la presa y resalta en verde las presas alcanzables durante la escalada propia, incluidas las opciones válidas para la salida gratuita.|

### HU-07: Mostrar motivo de fallo de escalada ([ISSUE](https://github.com/orgs/gii-is-DP1/projects/250/views/1?pane=issue&itemId=117605982&issue=gii-is-DP1%7CDP1-2024-2025--l5-03%7C348))
|Como jugador quiero que el sistema me indique por qué ha fallado una escalada para entender la regla aplicada.|
|-----|
|![Mockup fallo](./images/mock-ups/hu-7.png)|
|Si la escalada falla, se muestra un mensaje emergente explicando si fue por longitud, color o presa ocupada.|

### HU-08: Encadenar hasta tres escaladas válidas por turno ([ISSUE])
|Como jugador quiero poder encadenar hasta tres escaladas válidas para aprovechar las cuerdas que he preparado y decidir cuándo cerrar el turno.|
|-----|
|Cada movimiento válido, incluida la salida libre de la HU-14, cuenta para el límite de tres. La cuerda utilizada vuelve a la reserva. Mientras siga siendo su turno, el jugador puede continuar escalando o pulsar **End turn**. El turno acaba automáticamente tras el tercer movimiento válido o al quedarse sin cuerdas tras un movimiento válido. Los intentos fallidos por falta de color y las caídas siguen las reglas de la HU-12 y la HU-13.|

### HU-09: Impedir ocupar presa ya ocupada ([ISSUE](https://github.com/orgs/gii-is-DP1/projects/250/views/1?pane=issue&itemId=117606401&issue=gii-is-DP1%7CDP1-2024-2025--l5-03%7C350))
|Como jugador quiero que el sistema impida mover mi escalador a una presa ocupada para respetar las reglas de espacio.|
|-----|
|![Mockup ocupada](./images/mock-ups/hu-9.png)|
|Al intentar seleccionar una presa ya ocupada, el sistema lo bloquea y muestra un mensaje indicando que está ocupada.|

### HU-10: Plantarse al llegar al nivel superior ([ISSUE](https://github.com/orgs/gii-is-DP1/projects/250/views/1?pane=issue&itemId=117606464&issue=gii-is-DP1%7CDP1-2024-2025--l5-03%7C351))
|Como jugador quiero que el sistema me permita decidir cuándo plantarme al llegar al nivel superior para poder desencadenar el final de la partida estratégicamente.|
|-----|
|![Mockup plantarse](./images/mock-ups/hu-10.png)|
|**To stick** activa la ronda final solo durante el turno propio, desde una presa del tercer nivel y mientras la ronda final siga sin iniciar.|

### HU-11: Igualar turnos al final de partida ([ISSUE](https://github.com/orgs/gii-is-DP1/projects/250/views/1?pane=issue&itemId=117606503&issue=gii-is-DP1%7CDP1-2024-2025--l5-03%7C352))
|Como jugador quiero que el sistema garantice que todos los jugadores jueguen el mismo número de turnos tras el final para que la partida sea justa.|
|-----|
|![Mockup turnos finales](./images/mock-ups/hu-11.png)|
|Al plantarse un jugador, el sistema fija como objetivo su número de turnos, incluido el que acaba de cerrar. Los demás juegan hasta alcanzar ese total.|


### HU-12: Controlar errores consecutivos de escalada ([ISSUE])
|Como jugador quiero que se cuenten mis intentos de escalar sin una cuerda del color de la presa para saber cuándo perderé el turno.|
|-----|
|![Mockup errores consecutivos](./images/mock-ups/hu-12.png)|
|Un intento sin cuerda del color necesario aumenta el contador. Una escalada válida lo reinicia. Al acumular tres intentos de este tipo, el sistema muestra el motivo y cede el turno.|

---

### HU-13: Caída por cuerda insuficiente ([ISSUE])
|Como jugador quiero que el sistema detecte cuando mi cuerda no llega a la presa destino y gestione automáticamente la caída según mi posición en la pared.|
|-----|
|![Mockup caída](./images/mock-ups/hu-13.png)|
|![Mockup caída2](./images/mock-ups/hu-13F2.png)|
|Si la cuerda es demasiado corta, el jugador permanece en su presa y la cuerda vuelve a la reserva. Si hay alguien más alto, pasa a `PREPARING` y puede tomar una cuerda. Si va en cabeza, también cuando comparte la mayor altura, cede el turno. El sistema muestra el motivo de la caída.|

---

### HU-14: Movimiento libre en el primer nivel ([ISSUE])
|Como jugador quiero poder iniciar la escalada desde la base sin tener que preparar una cuerda.|
|-----|
|Al elegir Escalar por primera vez, el jugador puede moverse sin cuerda a una presa libre con altura ≤ 15.0. Este movimiento cuenta para el límite de la HU-08. Al completar la salida, el sistema marca `isStartLineCrossed = true`. Los movimientos siguientes requieren cuerda.|

### HU-15: Determinar automáticamente el ganador al finalizar la partida ([ISSUE])
|Como jugador quiero que el sistema determine automáticamente al ganador cuando todos los turnos finales se hayan completado para conocer el resultado sin intervención manual.|
|-----|
|![Mockup ganador](./images/mock-ups/hu-15.png)|
|Cuando se alcanza el número de turnos de la ronda final, el sistema compara el nivel y la altura de la presa final. La pantalla de resultados muestra un ganador o varios si empatan en ambos valores.|

### HU-16: Recuperar cuerda al caer ([ISSUE])
|Como jugador quiero que el sistema devuelva automáticamente mi cuerda a la reserva del tablero cuando caigo, para que pueda volver a usarla más adelante.|
|-----|
|Si la cuerda no alcanza la presa, el sistema la devuelve a la reserva común (`Gameboard`) y aplica la consecuencia indicada en la HU-13. La cuerda también vuelve a la reserva tras una escalada válida.|

### HU-17. Consultar el turno y cederlo voluntariamente

Como jugador, quiero saber en todo momento de quién es el turno y disponer de un control para ceder el mío.

- El aviso permanece visible al desplazarse y muestra **Your turn** al jugador activo, o su nombre al resto.
- **Players** identifica al jugador activo mediante su tarjeta resaltada y la fase del turno. El jugador local conserva la etiqueta **You** y el color de su tarjeta durante la espera. Las fases **Preparing** y **Climbing** se distinguen con beige y verde suave.
- **End turn** se muestra en rojo encima del tablero y debajo de la lista de **Players**. Está disponible durante **Preparing**, incluso sin tomar cuerda, y durante **Climbing** después de una escalada válida si el turno sigue activo.

### HU-18. Entrar en una partida desde la sala de espera

Como jugador, quiero ver cuántos participantes han entrado y quiénes están listos para empezar juntos.

- La sala muestra los participantes, sus estados y la capacidad de cuatro jugadores. En partidas privadas ofrece un botón para copiar el código.
- Al crear una partida pública o privada, la aplicación abre directamente su sala de espera.
- **Ready** y **Not Ready** cambian el estado propio. Con un mínimo de dos participantes y todos listos, comienza una cuenta atrás de cinco segundos. Al completar el arranque, la aplicación abre el tablero.

### HU-19. Consultar el manual de la versión web

Como visitante o jugador, quiero aprender las reglas y reconocer los controles que veré al jugar.

- La navegación incluye **Manual**, junto a **Matches** al iniciar sesión. La ruta `/manual` es pública.
- El manual permite elegir entre español, inglés y francés. La dirección conserva el idioma elegido para poder abrirlo de nuevo o compartirlo.
- El manual explica la sala de espera, el turno, el equipo, la escalada, las caídas y la ronda final. Incluye un índice por secciones y un acceso a **Matches** para usuarios autenticados o a **Login** para visitantes.

### HU-20. Registrarse e iniciar sesión

Como visitante, quiero crear una cuenta e iniciar sesión para participar en partidas.

- El registro público asigna siempre el rol `PLAYER` y rechaza los nombres de usuario duplicados.
- Tras un registro válido, la aplicación inicia sesión automáticamente y abre el perfil.
- El usuario puede iniciar sesión posteriormente con sus credenciales y cerrar la sesión.

### HU-21. Gestionar el perfil propio

Como usuario autenticado, quiero consultar y editar mis datos personales.

- El usuario puede modificar su nombre de usuario, correo y teléfono.
- Cada usuario puede acceder únicamente a su propio perfil. Los cambios de rol y la gestión de cuentas ajenas se realizan desde **Users** con permisos de administrador.

### HU-22. Gestionar usuarios como administrador

Como administrador, quiero crear, editar y gestionar cuentas para mantener el sistema disponible y controlar sus permisos.

- El primer administrador se crea automáticamente al arrancar una base de datos sin administradores.
- El administrador puede crear jugadores y otros administradores, cambiar sus datos, roles y contraseñas, y eliminar otras cuentas.
- Al editar una cuenta, dejar vacía la contraseña conserva la actual.
- El sistema impide eliminar la propia cuenta desde **Users** y protege al último administrador frente a la eliminación o el cambio de rol.

### HU-23. Jugar desde varios ordenadores

Como jugador, quiero conectarme desde otro ordenador de la misma red para participar en una partida compartida.

- Un equipo aloja el frontend y el backend. Los demás acceden mediante la dirección local de ese equipo que React muestra al arrancar.
- Cada participante inicia sesión con su propia cuenta y accede al mismo estado de partida mantenido por el servidor.
- La dirección depende del equipo anfitrión y no está fijada en el proyecto.

### Requisitos de seguridad y ejecución

- Las contraseñas de las cuentas creadas mediante la aplicación se almacenan mediante BCrypt y se excluyen de las respuestas de la API.
- La autenticación utiliza JWT firmados. El servidor comprueba la identidad del usuario y restringe las operaciones de perfil y administración.
- Las modificaciones de partidas requieren autenticación. Solo el creador o un administrador puede editar o eliminar una partida. La inicialización y el inicio requieren que el usuario sea participante, y las acciones de juego respetan el turno y las reglas de cada operación.
- La API dispone de documentación interactiva Swagger UI y de una especificación OpenAPI exportable en JSON y YAML.
- El servidor conserva al menos una cuenta de administrador, incluso cuando se cambia un rol o se elimina una cuenta.
- El entorno de desarrollo usa una base H2 en memoria. Las cuentas y partidas creadas durante una sesión se pierden al reiniciar el backend.
- La ejecución en red local forma parte de la versión actual. El despliegue público queda como ampliación futura.

### Requisitos de interfaz

- La sala de espera agrupa participantes, preparación e invitación. El panel plegable **Players** identifica al jugador activo y muestra sus turnos, mosquetones y cuerdas.
- La reserva permanece centrada al abrir o cerrar **Players** y adapta sus columnas al ancho disponible. El frontal React usa Rockwell como tipografía común por su estética de juego de mesa y la legibilidad de sus números.
- Durante la escalada, las presas válidas para el jugador activo se distinguen con un borde verde. Al preparar, el botón para obtener una cuerda más larga indica su nombre, longitud y posiciones saltadas, y utiliza el color de su familia.
- El fondo beige de la sala de espera se aplica al resto de pantallas. La portada conserva su imagen.
- **View matches** abre el listado desde la portada. Las tarjetas identifican el estado con una etiqueta y un color: ámbar para partidas sin empezar, azul para partidas en curso y violeta para partidas terminadas.

## Diagrama conceptual del sistema

A continuación se muestra el diagrama de clases conceptual del proyecto *Rocódromo*, que representa los elementos principales del dominio del juego y sus relaciones.



```mermaid
classDiagram
direction TB

class Match {
    code
    name
    startDate
    endDate
    isPublic
    statusGame
    winners
    isFinalRound
    turnsToEnd
}
class User {
    username
    password
    email
    number
}
class Authorities {
    authority
}
class Stage {
    name
    bottomColors
    topColors
    level
}
class Hold {
    name
    holdColor
    isThereAPlayer
    isTargetHold
    position_x
    position_y
}
class Rope {
    name
    ropeColor
    length
    numberCarabiners
}
class Section {
    level
}
class Gameboard
class Player {
    username
    numberCarabiners
    lobbyState
    playerState
    numberTurns
    climbsThisTurn
    totalErrors
    isStartLineCrossed
    isSticked
    hasTakenRopeThisTurn
}
class Color {
    <<enumeration>>
    PURPLE
    RED
    ORANGE
    GREEN
    BLUE
    GRAY
}
class PlayerActions {
    <<enumeration>>
    PREPARING
    CLIMBING
    WAITING
    ACTIVE
}
class LobbyActions {
    <<enumeration>>
    NOT_READY
    READY
}
class StatusGame {
    <<enumeration>>
    IN_PROGRESS
    FINISHED
    NOT_STARTED
}

%% Relaciones principales
Match "0..*" --> "1" User : creador
Match "0..*" --> "1..4" User : participantes
User "0..*" --> "1" Authorities : rol
User "1" -- "0..*" Player : representa

Match "1" *-- "1..4" Player : jugadores
Match "0..1" --> "0..1" Player : turno actual
Match "1" *-- "1" Gameboard : tablero
Player "0..1" -- "0..1" Hold : ocupa
Player "0..1" -- "0..3" Rope : inventario

Gameboard "1" *-- "3" Section : niveles
Section "1" *-- "2" Stage : tramos
Stage "0..1" *-- "7" Hold : presas
Gameboard "0..1" -- "0..20" Rope : reserva

%% Enumeraciones utilizadas
Match ..> StatusGame
Player ..> PlayerActions
Player ..> LobbyActions
Rope ..> Color
Hold ..> Color
Stage ..> Color
```

Al crear una partida, la sala de espera contiene al jugador creador y admite hasta cuatro participantes. Para jugar se requieren al menos dos. El tablero tiene 3 secciones, 6 tramos y 42 presas de escalada. Cada jugador comienza en una presa de salida `START` propia, sin tramo asociado. La reserva empieza con 20 cuerdas, que circulan entre el tablero y los inventarios de hasta 3 cuerdas por jugador.




## Reglas de Negocio

### R-01 Preparación del rocódromo
_La pared del rocódromo debe construirse con 6 tramos colocados en 3 niveles._

### R-02 Distribución de niveles
_Cada nivel consta de exactamente 2 tramos._

### R-03 Organización de cuerdas
_La reserva inicial contiene cuatro cuerdas por cada uno de los cinco colores. Las cuerdas se agrupan por color y se ordenan de menor a mayor longitud._

### R-04 Acciones por turno
_El jugador elige preparar o escalar al empezar su turno. Una caída de un jugador que va por detrás puede cambiar su estado de escalar a preparar._

### R-05 Límite de escaladas por turno
_Un jugador puede realizar hasta tres movimientos válidos por turno, incluida la salida libre. Cada movimiento posterior requiere cuerda. Tras un movimiento válido, puede terminar el turno voluntariamente. El turno se cierra al tercer movimiento válido o si se queda sin cuerdas._

### R-06 Límite de preparación
_Durante la preparación se puede tomar una cuerda como máximo. Tomarla cede el turno automáticamente. También se puede ceder el turno con **End turn**._

### R-07 Límite de inventario
_Un jugador solo puede almacenar un máximo de 3 cuerdas._

### R-08 Gestión de inventario lleno
_Si un jugador intenta tomar una nueva cuerda con el inventario lleno, debe devolver una previamente._

### R-09 Cuerda más corta disponible
_La opción **Take shortest** toma la cuerda más corta disponible del color elegido. Para obtener una más larga se aplica la R-10._

### R-10 Pago por cuerda más larga
_Cada mosquetón colocado en la cuerda más corta disponible permite saltar una posición. Al tomar una cuerda, el jugador recibe los mosquetones que lleva._

### R-11 Coincidencia de color
_Después de la salida gratuita, el sistema usa la cuerda más larga del inventario cuyo color coincide con el de la presa de destino._

### R-12 Longitud suficiente
_La cuerda debe tener longitud suficiente para alcanzar la presa destino desde la presa origen._

### R-13 Validación de escalada
_La salida gratuita requiere una presa libre a 15 m de altura o menos. Las escaladas posteriores requieren una presa libre y una cuerda del mismo color con longitud suficiente._

### R-14 Compensación por fallo
_Si falla por longitud insuficiente y hay alguien más alto, pasa a preparar y puede tomar una cuerda de compensación. Si comparte el primer puesto o va en cabeza, cede el turno._

### R-15 Ocupación de presas
_No se puede mover a una presa ya ocupada por otro jugador._

### R-16 Paso por presas ocupadas
_Se permite trazar cuerdas por presas ocupadas, pero no terminar en ellas._

### R-17 Plantarse
_Un jugador puede plantarse en su turno desde una presa del tercer nivel, siempre que la ronda final siga sin iniciar._

### R-18 Turnos iguales tras plantarse
_El total de turnos de quien se planta, incluido el turno en que lo hace, fija el objetivo de los demás._

### R-19 Determinar ganador
_Gana quien termina en el nivel más alto y a mayor altura dentro de ese nivel. Si varios igualan ambos valores, comparten la victoria._


