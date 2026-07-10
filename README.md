# Para Ti

App Android romantica para una propuesta especial.

## Estructura raiz

```text
a/
|-- app/              # Codigo y recursos Android
|-- dist/             # APKs generados para compartir
|-- docs/             # Documentacion de estructura y arquitectura
|-- gradle/           # Gradle Wrapper
|-- scripts/          # Scripts de build y limpieza
|-- build.gradle      # Configuracion Gradle raiz
|-- settings.gradle   # Declaracion de modulos
|-- gradlew.bat       # Wrapper para compilar en Windows
`-- README.md
```

## Flujo de la app

1. Pantalla de bienvenida.
2. Tarjetas con mensajes y primera pista.
3. Mini juego de memoria con tres pares.
4. Ruleta de razones.
5. Mapa de luces escondidas.
6. Candado final con codigo `435`.
7. Carta y pregunta final.

## Arquitectura

- `app/src/main/java/com/pregunta/especial/MainActivity.java`
  - Coordina el flujo entre pantallas.
- `app/src/main/java/com/pregunta/especial/data/`
  - Textos y contenido romantico.
- `app/src/main/java/com/pregunta/especial/game/`
  - Reglas de mini juegos y pasos.
- `app/src/main/java/com/pregunta/especial/ui/`
  - Componentes visuales, colores, medidas y animaciones.

Mas detalle:

- `docs/PROJECT_STRUCTURE.md`
- `docs/ARCHITECTURE.md`

## Compilar

```powershell
.\scripts\build-debug.ps1
```

El APK queda en:

```text
dist/ParaTi-debug.apk
```
