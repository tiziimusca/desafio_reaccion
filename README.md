<div align="center">

# Desafío Reacción

**Juego nativo de Android en Java para entrenar velocidad de reacción y agilidad lógica**

</div>

---

## Descripción

**Desafío Reacción** es una aplicación Android nativa orientada a medir y entrenar el tiempo de respuesta ante estímulos visuales y desafíos matemáticos rápidos. Combina controles de configuración de partida, retroalimentación sonora en tiempo real, progresión entre niveles y un ranking histórico persistido localmente con Room.

---

## Características principales

### Niveles de dificultad

| Nivel | Desafío por ronda | Límite de tiempo por defecto | Guarda estadísticas |
| :--- | :--- | :---: | :---: |
| **Entrenamiento** | Estímulo visual directo (`TOCA` / `NO TOQUES`) | 20 s | No |
| **Fácil** | Estímulo visual directo con cambio de color (verde / rojo) | 20 s | Sí |
| **Medio** | Evaluación numérica: divisibilidad por 2 y 3 | 15 s | Sí |
| **Difícil** | Evaluación numérica: identificación de números primos | 10 s | Sí |

### Modificadores y configuración (`MainActivity`)
- **Modo Dinámico:** reduce el tiempo límite en un **5 %** en cada nueva iteración (hasta un piso de 200 ms).
- **Modo Inverso:** introduce rondas de inhibición (30 % de probabilidad) con consigna `NO TOQUES`, donde el jugador debe abstenerse de pulsar hasta que finalice el temporizador.
- **Parámetros personalizables:** nombre del jugador, cantidad de iteraciones (por defecto 20) y tiempo máximo de reacción (hasta 30 segundos).

### Sistema de juego, puntuación y ranking
- **Estímulos con retardo aleatorio:** espera aleatoria de 1 a 3 segundos antes de mostrar cada estímulo, acompañado de un `CountDownTimer` y barra de progreso.
- **Cálculo de puntaje:**

```text
puntajeFinal = (aciertos * 10000) / (tiempoPromedioMs + 1)
```

- **Progresión continua:** al completar todas las rondas sin fallar, `ResultActivity` permite avanzar al siguiente nivel conservando el acumulado de aciertos y tiempos de reacción.
- **Audio en tiempo real:** reproducción de efectos de acierto y error mediante `SoundPool` (`success.mp3` y `fail.mp3`).
- **Persistencia local:** almacenamiento en SQLite a través de **Room** (`AppDB`, `Score`, `ScoreDao`) y visualización del **Top 10** de mejores puntajes en `StatsActivity` con `RecyclerView`.

---

## Stack técnico

- **Lenguaje:** Java 11
- **Android SDK:** `minSdk = 29` · `compileSdk = 34` · `targetSdk = 34`
- **UI y Arquitectura:** AppCompat, Material Components (`SwitchMaterial`), ConstraintLayout, ViewBinding, RecyclerView
- **Base de datos:** `androidx.room:room-runtime:2.6.1`
- **Audio:** `android.media.SoundPool` (`AudioAttributes`)
- **Build System:** Gradle con Kotlin DSL (`build.gradle.kts` + Version Catalog `libs.versions.toml`)

---

## Estructura del proyecto

```text
desafio_reaccion/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/desafioreaccion/
│       │   ├── MainActivity.java       # Configuración de partida y navegación a estadísticas
│       │   ├── GameActivity.java       # Lógica de rondas, temporizador, estímulos y sonido
│       │   ├── ResultActivity.java     # Resumen de partida, reintento y avance de nivel
│       │   ├── StatsActivity.java      # Ranking Top 10 con RecyclerView
│       │   ├── ScoreAdapter.java       # Adaptador del listado de puntajes
│       │   ├── AppDB.java              # Instancia singleton de RoomDatabase
│       │   ├── Score.java              # Entidad Room (tabla scores)
│       │   └── ScoreDao.java           # Consultas SQL (inserción y Top 10)
│       └── res/
│           ├── layout/                 # Vistas XML de las actividades e ítems
│           ├── navigation/             # Grafo de navegación
│           └── raw/                    # Efectos de sonido (success.mp3, fail.mp3)
└── gradle/
    └── libs.versions.toml              # Catálogo de dependencias
```

---

## Instalación y ejecución

### Requisitos previos
- **Android Studio** (con Android SDK 34 instalado)
- **JDK 11** o superior
- Emulador Android o dispositivo físico con **Android 10 (API 29)** o superior

### Pasos

1. Clonar el repositorio y abrir la carpeta raíz en **Android Studio**:

```bash
git clone https://github.com/tu-usuario/desafio_reaccion.git
```

2. Esperar a que Gradle sincronice las dependencias.
3. Seleccionar un emulador o dispositivo físico y ejecutar **Run (`app`)**.

También podés compilar desde la terminal con el wrapper de Gradle:

```bash
# Linux / macOS
./gradlew assembleDebug

# Windows
gradlew.bat assembleDebug
```
