# No Mires el Cielo (Fabric 1.21.1)

Si miras al cielo, la cámara baja haciendo un giro circular.

## Compilar
1. Instala el JDK 21 (por ejemplo, Temurin 21).
2. Abre una terminal en esta carpeta.
3. Windows: `gradlew.bat build` · Linux/Mac: `./gradlew build`
4. El mod queda en `build/libs/nomirarcielo-1.0.0.jar` (no uses el que termina en `-sources`).

La primera vez descarga Minecraft y tarda varios minutos.

## Instalar
Instala Fabric Loader para 1.21.1 y copia en la carpeta `mods` el jar y Fabric API.

## Configurar
Presiona **K** dentro del juego (se puede cambiar en Controles).
También puedes editar `config/nomirarcielo.json` con el juego cerrado.

| Opción | Qué hace | Por defecto |
|---|---|---|
| intensidad | Radio del círculo, en grados (0 = baja en línea recta) | 30 |
| duracion | Segundos que tarda el giro | 1.2 |
| espera | Segundos mirando el cielo antes de girar | 0 |
| vueltas | Cantidad de círculos | 1 |
| destino | Grados bajo el horizonte donde termina | 20 |
| umbral | Grados sobre el horizonte desde los que se activa | 5 |
| activoConElytra | Actuar también mientras planeas | false |

Con elytra viene apagado porque forzar la vista hacia abajo en pleno vuelo te estrella.
En el Nether no hace nada porque no hay cielo.
