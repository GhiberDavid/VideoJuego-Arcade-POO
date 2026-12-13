# Lluvia de Cubos

Juego arcade en Java con interfaz gráfica (Swing), hecho para la materia **Programación Orientada a Objetos** de la Universidad Rafael Urdaneta.

**Autor:** Ghiber Linares

## Descripción

Controlas una nave que se mueve libremente por toda la pantalla y dispara sin parar hacia arriba. Cada oleada empieza con una tanda de cubos que cae desde arriba, y después siguen llegando más en grupos, en posiciones al azar. Cada cubo baja, se desliza hacia un lado y rebota en los bordes y contra los otros cubos. Cada cubo muestra un número: la cantidad de disparos que necesita para destruirse, y ese número baja con cada impacto.

Pierdes una vida si:

- un cubo cruza la **línea roja** de defensa de la parte de abajo, o
- tu **nave choca** con un cubo (el cubo se destruye, pero no da puntos).

Después de perder una vida, la nave parpadea y es invencible durante 1,5 segundos. Empiezas con 3 vidas (máximo 5) y la partida termina cuando las pierdes todas.

Al destruir todos los cubos de la oleada eliges **una mejora entre tres** que salen al azar, y empieza la siguiente oleada, que trae más cubos, más resistentes y más rápidos, que llegan más seguido, en grupos más grandes, y se mueven más hacia los lados. La dificultad crece cada vez más deprisa: las primeras oleadas son tranquilas, pero a partir de la 7 u 8 los cubos caen muy rápido.

### Mini jefes

Cada 5 oleadas aparecen **mini jefes** (uno en la oleada 5, dos en la 10, tres en la 15...): cubos morados del doble de tamaño, con borde dorado y barra de vida, que aguantan 12 veces más disparos que un cubo normal de esa oleada. Bajan más despacio que los demás, pero **no se rompen si chocas con ellos**: el choque te quita una vida y el mini jefe sigue ahí. Si uno cruza la línea roja, también pierdes una vida.

### Mejoras

| Mejora | Efecto | Máximo |
|---|---|---|
| Potencia | +1 de daño por bala | sin límite |
| Cadencia | Disparas 20% más rápido | 6 niveles |
| Cañón extra | Una bala más por disparo; las balas salen en abanico | 4 (5 balas) |
| Escudo | Bloquea el próximo golpe (aparece un anillo alrededor de la nave) | 1 a la vez |
| Reparar | Recuperas una vida | hasta 5 vidas |

Las mejoras duran hasta que termina la partida. Los niveles actuales se ven abajo a la izquierda. No se ofrecen mejoras que ya están al máximo ni que no servirían (por ejemplo, Escudo si ya tienes uno). El objetivo es llegar lo más lejos posible y entrar en la tabla de los 10 mejores puntajes.

### Sonido

- **Música de fondo** en bucle: suena fuerte en el menú y baja de volumen sola al empezar a jugar, para quedar de fondo.
- **Impacto:** un "blip" corto cada vez que una bala golpea un cubo.
- **Destrucción:** un "pop" caricaturesco cuando un cubo se rompe.
- La tecla **N** activa o quita todo el sonido en cualquier momento (menos mientras escribes tu nombre).

Si el equipo no tiene salida de audio, el juego funciona igual, en silencio.

El juego está inspirado en la mecánica de juegos móviles como *Dust Settle*; los gráficos y el nombre son propios.

## Cómo jugar

| Acción | Controles |
|---|---|
| Mover la nave (en cualquier dirección) | Ratón (la nave sigue al puntero), flechas ← ↑ → ↓ o teclas W A S D |
| Disparar | Automático |
| Elegir mejora | Clic, o teclas 1, 2, 3 |
| Pausar / continuar | P o Esc |
| Activar / quitar sonido | N |
| Terminar la partida (en pausa) | M — el puntaje se puede guardar igual |
| Menú: jugar | Enter |
| Menú: ver puntajes | T |
| Menú: cómo jugar | H |
| Salir | Esc en el menú |

Todos los botones también se pueden pulsar con el ratón. Si la ventana pierde el foco, el juego se pausa solo.

### Puntos

- Cada cubo destruido da **10 puntos por cada disparo que aguantaba** (un cubo de 5 da 50).
- Al destruir cubos seguidos sube el **combo** (se ve bajo el puntaje): x2 a partir de 5 cubos seguidos, x3 a partir de 10 y así hasta x5. El combo se pierde si pasan 1,5 segundos sin destruir un cubo o si recibes un golpe (aunque lo bloquee el escudo).
- Una **oleada perfecta** (no recibiste ningún golpe en ella, ni siquiera uno que bloqueó el escudo) da un bono de 100 × número de oleada.

### Tabla de puntajes

Al terminar la partida, ya sea porque perdiste todas las vidas o porque elegiste **Terminar partida** en la pausa, si tu puntaje está entre los 10 mejores, escribes tu nombre (hasta 12 letras o números) y pulsas Enter; si lo dejas vacío se guarda como "Jugador". La tabla se guarda en el archivo binario `puntajes.dat`, que se crea en la carpeta desde donde se ejecuta el juego (en IntelliJ, la carpeta del proyecto). Si cierras la ventana a mitad de partida, ese puntaje no se guarda: usa **Terminar partida** desde la pausa.

## Requisitos

- JDK 8 o superior (el código no usa nada más nuevo que Java 8).
- No usa librerías externas.

## Compilar y ejecutar

### Con IntelliJ IDEA

1. *File → Open* y elegir la carpeta del proyecto.
2. Si lo pide, elegir un JDK en *File → Project Structure → Project → SDK*.
3. Abrir `src/Main.java` y pulsar el botón ▶ junto a `main`.

### Desde la terminal

Desde la carpeta raíz del proyecto (sirve igual en Windows, Linux y macOS). Hay que ejecutarlo desde esa carpeta para que encuentre los sonidos de `recursos/sonidos`:

```
javac -encoding UTF-8 -d out -sourcepath src src/Main.java
java -cp out Main
```

`-sourcepath src` hace que `javac` compile también todas las clases que usa `Main`.

### Crear un .jar ejecutable (opcional)

Después de compilar:

```
jar cfe LluviaDeCubos.jar Main -C out . -C recursos .
java -jar LluviaDeCubos.jar
```

El `-C recursos .` mete los sonidos dentro del `.jar`, así que funciona desde cualquier carpeta.

## Estructura del proyecto (MVC)

```
recursos/sonidos/                 Música y efectos en WAV (Java los reproduce sin librerías)
src/
├── Main.java                     Punto de entrada: crea modelo, vista y controlador
└── cubos/
    ├── modelo/                   Reglas del juego. No sabe nada de Swing
    │   ├── Config.java           Constantes (tamaños, vidas, línea de defensa)
    │   ├── Juego.java            Una partida: aparición de cubos, disparos, choques, vidas, puntos
    │   ├── GeneradorOleadas.java Crea los cubos de cada oleada y fija su dificultad
    │   ├── Mejora.java           Enumeración de las mejoras entre oleadas
    │   ├── EstadoAplicacion.java Pantalla actual, partida en curso y nombre del jugador
    │   ├── Evento.java           Avisos para la vista (impacto, explosión, texto)
    │   ├── entidades/
    │   │   ├── Entidad.java      Clase abstracta: posición, tamaño y colisión
    │   │   ├── Nave.java         Hereda de Entidad; movimiento libre e invencibilidad
    │   │   ├── Bala.java         Hereda de Entidad
    │   │   ├── Cubo.java         Hereda de Entidad; baja, se desliza y rebota
    │   │   └── MiniJefe.java     Hereda de Cubo; más grande y sobrevive al choque
    │   └── puntajes/
    │       ├── Puntaje.java              Una fila de la tabla (Comparable)
    │       ├── RepositorioPuntajes.java  Interfaz: cargar / guardar
    │       ├── RepositorioBinario.java   Implementación con archivo binario
    │       └── TablaPuntajes.java        Top 10 ordenado
    ├── vista/                    Todo lo que se dibuja
    │   ├── VentanaJuego.java     JFrame que se ajusta al tamaño de la pantalla
    │   ├── PanelJuego.java       JPanel que dibuja cada pantalla
    │   ├── Efectos.java          Partículas, textos flotantes y temblor
    │   ├── Sonidos.java          Música de fondo y efectos de sonido
    │   ├── Boton.java / Accion.java   Botones clicables y su acción
    │   └── Pincel.java           Ayudas para dibujar texto
    └── controlador/
        └── ControladorJuego.java Teclado, ratón y el reloj del juego (60 pasos por segundo)
```

- El **modelo** solo contiene datos y reglas, así que se puede probar sin abrir ninguna ventana.
- La **vista** solo lee el modelo para dibujarlo y hacerlo sonar; nunca lo modifica. El sonido responde a los mismos eventos del modelo (impacto, cubo destruido) que las partículas.
- El **controlador** recibe el teclado y el ratón, cambia el modelo y le pide a la vista que se redibuje.

Conceptos de POO que se usan: herencia y clase abstracta (`Entidad`, y `MiniJefe` que hereda de `Cubo`), polimorfismo (`actualizar()`, `sobreviveAlChoque()`), interfaz (`RepositorioPuntajes`), encapsulamiento (atributos privados con getters), `Comparable` y enumeraciones.

## Formato del archivo `puntajes.dat`

Se escribe con `DataOutputStream`:

| Campo | Tipo |
|---|---|
| Firma `LDCU` | `int` |
| Versión del formato (1) | `int` |
| Cantidad de registros | `int` |
| Por cada registro: nombre | `UTF` |
| puntos | `int` |
| oleada alcanzada | `int` |
| fecha (milisegundos) | `long` |

Primero se escribe un archivo temporal y luego se reemplaza el original, para que la tabla no quede dañada si el programa se cierra a mitad del guardado. Si el archivo está dañado o no es una tabla válida, el juego arranca con la tabla vacía en vez de cerrarse.

## Créditos

- Música: *Synthwave Arcade Retro Nights*, de Alex Morgan (Pixabay), convertida a WAV mono y recortada para que el bucle no tenga silencio.
- Efectos de sonido: generados por código (síntesis de ondas), propios del proyecto.
