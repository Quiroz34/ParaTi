# Estructura del proyecto

```text
a/
|-- app/                    # Modulo Android principal
|   |-- build.gradle         # Configuracion del modulo app
|   `-- src/main/
|       |-- AndroidManifest.xml
|       |-- java/com/pregunta/especial/
|       |   |-- MainActivity.java
|       |   |-- data/        # Textos y contenido romantico
|       |   |-- game/        # Reglas simples de los mini juegos
|       |   `-- ui/          # Componentes visuales, colores y animaciones
|       `-- res/             # Recursos Android: icono, tema, colores
|-- dist/                    # APKs o entregables generados
|-- docs/                    # Documentacion del proyecto
|-- gradle/wrapper/          # Gradle Wrapper
|-- scripts/                 # Scripts de trabajo del proyecto
|-- build.gradle             # Configuracion Gradle raiz
|-- settings.gradle          # Modulos incluidos
|-- gradlew / gradlew.bat    # Comandos Gradle portables
`-- README.md                # Resumen del proyecto
```

## Carpetas generadas

Estas carpetas aparecen al compilar y no se deben editar a mano:

- `.gradle/`
- `build/`
- `app/build/`

Estan en `.gitignore` porque son cache y resultados temporales.

## Entregables

Los APK que se compartan van en:

```text
dist/
```

El script `scripts/build-debug.ps1` compila y copia el APK automaticamente a esa carpeta.
