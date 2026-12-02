# Hua4GMon-nueva (Kotlin)

Reescritura completa en **Kotlin nativo + Jetpack Compose + Material 3** de
Hua4GMon-nueva, el monitor LTE/5G para el router Huawei E8372h-153
(red CUBACEL). Mismo diseño «negro cristalino» y misma funcionalidad
que la app Python, sin su peso: la APK Python pesa 51 MB (lleva el
intérprete y Kivy dentro); la APK Kotlin queda en 5-10 MB.

La app Python queda intacta como referencia en
`~/workspace/Hua4GMon-nueva/` (repo `Hua4GMon-nueva-app`); no se
modifica. Este proyecto es solo la reescritura.

## Diseño «negro cristalino» (desde el inicio, sin el desorden de Python)

- Fondo negro puro `#000000`, acento menta `#34F5A5`, lavanda `#B9A7FF`.
- Tipografía Inter (5 pesos) + JetBrains Mono (2 pesos) en `app/src/main/res/font/`; las 3 fuentes que faltan en el repo (`inter_extrabold`, `jetbrains_mono_regular`, `jetbrains_mono_semibold`) las genera el workflow de CI con fonttools antes de compilar.
- Tarjetas de cristal con radio 32 dp, botones en píldora, campos a 16 dp.
- **Un solo color de texto secundario** (`#99A0A5`) y **una sola familia
  de iconos** (Material Icons de Compose, en `ui/navigation/AppIcons.kt`).
- Tokens en `ui/theme/` (colores, tipografía, radios, espaciados y
  alturas): ninguna pantalla escribe valores a mano.
- Barra inferior flotante en píldora (68 dp, a 18 dp) con 5 pestañas
  (Inicio, Señal, Información, Red, Menú); solo la activa muestra
  icono + texto.
- Solo español, sin selector de idioma. «MHz», no «МГц».

## Fases

- **Fase 0 — Preparación (esta):** proyecto Gradle (Kotlin DSL, catálogo
  de versiones), sistema de diseño, workflow de GitHub Actions y app
  mínima que compile: navegación con las 5 pestañas e Inicio como
  placeholder con el diseño negro cristalino.
- **Fase 1 — Lógica del router:** cliente HTTP (OkHttp) + XML, login
  cifrado (AES/RSA), sesión, señal, bandas, antena, escáner y listas
  blancas. Es la parte más difícil: hay que portar el núcleo Python.
- **Fase 2 — Las 8 pantallas:** Conexión, Inicio, Señal, Información,
  Red, Menú, Bandas y Celda, con el mismo diseño y el modo DEMO.
- **Fase 3 — Ajustes y comportamiento:** persistencia de ajustes,
  pantalla encendida, botón atrás, pausa/reanudación y Reconectar
  seguro (que no deje los datos apagados si la app se cierra).
- **Fase 4 — Compilación y entrega:** APK debug por GitHub Actions,
  entrega en el chat y en Telegram.
- **Fase 5 — Pruebas con el router real:** bloqueo de bandas, antena,
  escáner y cifrado en el E8372h-153.

## Compilación

En este equipo no hay Android SDK, así que la APK **no se compila aquí**:
la compila GitHub Actions al subir a `main` (workflow
`.github/workflows/build-android.yml`: JDK 17, SDK 34, Gradle 8.7,
`assembleDebug`). El artefacto se llama
`Hua4GMon-nueva-v1.5.0-debug-<sha7>.apk` con su `.sha256`.

En local, con Android Studio: abrir la carpeta, dejar que sincronice
Gradle y ejecutar la app. El wrapper de Gradle (`gradlew`) se genera
al abrir el proyecto en Android Studio (`gradle wrapper`); el CI usa
`gradle/actions/setup-gradle` y no lo necesita.

## Estructura

```
app/src/main/
├── AndroidManifest.xml
├── java/io/github/yaniel375/hua4gmonnueva/
│   ├── MainActivity.kt            # Navegación + barra en píldora
│   ├── ui/theme/                  # Color, Type, Shape, Dimens, Theme
│   ├── ui/navigation/             # AppIcons (única familia), NavDestination
│   ├── ui/components/             # CrystalCard, SectionHeader, PillBottomBar
│   └── ui/screens/                # HomeScreen + placeholders (Fase 2)
└── res/
    ├── font/                      # Inter Regular/Medium/SemiBold/Bold
    └── values/                    # strings.xml (español), themes.xml
```
