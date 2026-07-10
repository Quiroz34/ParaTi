# Arquitectura

La app esta organizada en capas simples:

## `MainActivity`

Coordina el flujo entre pantallas:

- bienvenida
- tarjetas
- memoria
- ruleta
- luces
- candado
- carta
- pregunta final

No debe guardar textos largos, reglas de juego reutilizables ni estilos generales.

## `data`

Contenido editable:

- titulos
- mensajes
- razones
- carta

Archivo principal:

```text
app/src/main/java/com/pregunta/especial/data/Content.java
```

## `game`

Reglas simples y constantes de juego:

- `LockCode.java`: codigo del candado.
- `MemoryDeck.java`: genera la baraja de memoria.
- `MissionStep.java`: pasos del progreso.

## `ui`

Elementos visuales reutilizables:

- `AppColors.java`: paleta.
- `Animations.java`: animaciones.
- `FloatingHeartsView.java`: fondo animado.
- `MissionProgressView.java`: barra de progreso.
- `UiKit.java`: botones, textos, fondos y medidas.

## Regla de mantenimiento

Si algo es texto, va en `data`.
Si algo es regla de juego, va en `game`.
Si algo es visual o reusable, va en `ui`.
Si algo solo conecta pantallas, va en `MainActivity`.
