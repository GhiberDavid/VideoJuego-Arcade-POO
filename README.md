# Lluvia de Cubos

Juego arcade en Java con interfaz gráfica (Swing), hecho para la materia **Programación Orientada a Objetos** de la Universidad Rafael Urdaneta.

**Autor:** Ghiber Linares

## Descripción

Controlas una nave en la parte de abajo de la pantalla que dispara sin parar. Desde arriba baja una formación de cubos y cada cubo muestra un número: es la cantidad de disparos que necesita para destruirse. Ese número baja con cada impacto.

Hay una línea roja de defensa justo encima de la nave. Si un cubo la cruza, pierdes una vida. Con 3 vidas perdidas, termina la partida.

Al destruir todos los cubos pasas a la siguiente oleada, que trae más filas de cubos, más resistentes y un poco más rápidos. El objetivo es llegar lo más lejos posible y entrar en la tabla de los 10 mejores puntajes.

El juego está inspirado en la mecánica de juegos móviles como *Dust Settle*; los gráficos y el nombre son propios.

## Cómo jugar

| Acción | Controles |
|---|---|
| Mover la nave | Ratón, o flechas ← → , o teclas A / D |
| Disparar | Automático |
| Pausar / continuar | P o Esc |
| Abandonar la partida (en pausa) | M |
| Menú: jugar | Enter |
| Menú: ver puntajes | T |
| Menú: cómo jugar | H |
| Salir | Esc en el menú |

Todos los botones también se pueden pulsar con el ratón. Si la ventana pierde el foco, el juego se pausa solo.

### Puntos

- Cada cubo destruido da **10 puntos por cada disparo que aguantaba** (un cubo de 5 da 50).
- Al destruir cubos seguidos sube el **multiplicador**: x2 a partir de 5 cubos seguidos, x3 a partir de 10 y así hasta x5. El combo se pierde si pasan 1,5 segundos sin destruir un cubo o si un cubo cruza la línea.
- Una **oleada perfecta** (ningún cubo cruzó la línea) da un bono de 100 × número de oleada.

### Tabla de puntajes

Al terminar la partida, si tu puntaje está entre los 10 mejores, escribes tu nombre (hasta 12 letras o números) y pulsas Enter. La tabla se guarda en el archivo binario `puntajes.dat`, que se crea en la carpeta desde donde se ejecuta el juego.

## Requisitos

- JDK 8 o superior (probado con JDK 17 y 21).
- No usa librerías externas.

## Compilar y ejecutar

### Con IntelliJ IDEA

1. *File → Open* y elegir la carpeta del proyecto.
2. Si lo pide, elegir un JDK en *File → Project Structure → Project → SDK*.
3. Abrir `src/Main.java` y pulsar el botón ▶ junto a `main`.

### Desde la terminal

Desde la carpeta raíz del proyecto (sirve igual en Windows, Linux y macOS):

```
javac -encoding UTF-8 -d out -sourcepath src src/Main.java
java -cp out Main
```

`-sourcepath src` hace que `javac` compile también todas las clases que usa `Main`.

### Crear un .jar ejecutable (opcional)

Después de compilar:

```
jar cfe LluviaDeCubos.jar Main -C out .
java -jar LluviaDeCubos.jar
```

## Estructura del proyecto (MVC)

```
src/
├── Main.java                     Punto de entrada: crea modelo, vista y controlador
└── cubos/
    ├── modelo/                   Reglas del juego. No sabe nada de Swing
    │   ├── Config.java           Constantes (tamaños, vidas, línea de defensa)
    │   ├── Juego.java            Una partida: disparos, choques, vidas, puntos, oleadas
    │   ├── GeneradorOleadas.java Crea la formación de cubos de cada oleada
    │   ├── EstadoAplicacion.java Pantalla actual, partida en curso y nombre del jugador
    │   ├── Evento.java           Avisos para la vista (impacto, explosión, texto)
    │   ├── entidades/
    │   │   ├── Entidad.java      Clase abstracta: posición, tamaño y colisión
    │   │   ├── Nave.java         Hereda de Entidad
    │   │   ├── Bala.java         Hereda de Entidad
    │   │   └── Cubo.java         Hereda de Entidad
    │   └── puntajes/
    │       ├── Puntaje.java              Una fila de la tabla (Comparable)
    │       ├── RepositorioPuntajes.java  Interfaz: cargar / guardar
    │       ├── RepositorioBinario.java   Implementación con archivo binario
    │       └── TablaPuntajes.java        Top 10 ordenado
    ├── vista/                    Todo lo que se dibuja
    │   ├── VentanaJuego.java     JFrame que se ajusta al tamaño de la pantalla
    │   ├── PanelJuego.java       JPanel que dibuja cada pantalla
    │   ├── Efectos.java          Partículas, textos flotantes y temblor
    │   ├── Boton.java / Accion.java   Botones clicables y su acción
    │   └── Pincel.java           Ayudas para dibujar texto
    └── controlador/
        └── ControladorJuego.java Teclado, ratón y el reloj del juego (60 pasos por segundo)
```

- El **modelo** solo contiene datos y reglas, así que se puede probar sin abrir ninguna ventana.
- La **vista** solo lee el modelo para dibujarlo; nunca lo modifica.
- El **controlador** recibe el teclado y el ratón, cambia el modelo y le pide a la vista que se redibuje.

Conceptos de POO que se usan: herencia y clase abstracta (`Entidad`), polimorfismo (`actualizar()`), interfaz (`RepositorioPuntajes`), encapsulamiento (atributos privados con getters), `Comparable` y enumeraciones.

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
