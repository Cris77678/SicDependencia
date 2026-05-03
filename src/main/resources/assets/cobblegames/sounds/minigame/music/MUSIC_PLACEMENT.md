# Dónde colocar los archivos de música — SIC mod

Todos los archivos `.ogg` de música deben colocarse en esta carpeta:

```
sic_mod/src/main/resources/assets/cobblegames/sounds/minigame/music/
```

## Archivos requeridos

| Archivo            | Usado en                  | Descripción                        |
|--------------------|---------------------------|------------------------------------|
| `coin_collector.ogg` | Coin Collector           | Música rápida y alegre             |
| `freeze_tag.ogg`   | Freeze Tag + Survival Arena | Música tensa y de persecución   |
| `hot_potato.ogg`   | Hot Potato + Bomb Tag    | Música frenética                   |
| `king_of_hill.ogg` | King of the Hill         | Música épica de batalla            |
| `red_light.ogg`    | Luz Roja Luz Verde       | Música tensa con silencios         |
| `race.ogg`         | Carreras (Ground/Flying) | Música acelerada de carrera        |
| `countdown.ogg`    | Countdown (todos)        | Jingle corto de cuenta atrás       |
| `victory.ogg`      | Victoria (todos)         | Fanfarria corta de victoria        |

## Formato requerido

- **Formato:** OGG Vorbis (`.ogg`)
- **Canales:** Mono o Estéreo
- **Sample rate:** 44100 Hz recomendado
- **Bitrate:** 128–192 kbps (balance calidad/tamaño)
- Los archivos de música larga deben usar `"stream": true` en sounds.json ✅ (ya configurado)
- Los efectos cortos (countdown, victory) usan `"stream": false` ✅ (ya configurado)

## Ruta final en el jar compilado

```
assets/cobblegames/sounds/minigame/music/coin_collector.ogg
assets/cobblegames/sounds/minigame/music/freeze_tag.ogg
assets/cobblegames/sounds/minigame/music/hot_potato.ogg
assets/cobblegames/sounds/minigame/music/king_of_hill.ogg
assets/cobblegames/sounds/minigame/music/red_light.ogg
assets/cobblegames/sounds/minigame/music/race.ogg
assets/cobblegames/sounds/minigame/music/countdown.ogg
assets/cobblegames/sounds/minigame/music/victory.ogg
```

## Nota importante

Si un archivo `.ogg` no existe, el juego **NO fallará** — simplemente no reproducirá
música en ese minijuego. El mod es tolerante a archivos de audio faltantes.
