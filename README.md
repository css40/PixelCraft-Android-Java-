# PixelCraft (Android, Java)

Versión móvil de PixelCraft: aprende a programar completando código.
12 lenguajes, 54 niveles, 216 ejercicios (los mismos de la versión de escritorio).

## Cómo abrirlo
1. Instala **Android Studio** (versión reciente).
2. `File > Open` y elige esta carpeta (`PixelCraftAndroid`).
3. Espera a que Gradle sincronice (necesita internet la primera vez).
4. Conecta un celular con depuración USB o crea un emulador y pulsa **Run ▶**.

No usa librerías externas: solo el SDK de Android (minSdk 24 = Android 7.0).

## Estructura
- `model/` y `game/LessonSession` — la lógica del juego, tal cual la tenías (sin cambios, salvo colores como `int`).
- `game/GameState` — progreso en SharedPreferences (XP, estrellas, niveles, racha diaria real).
- `ui/` — pantallas (`WelcomeActivity`, `LanguagesActivity`, `PathActivity`, `LessonActivity`, `ResultActivity`)
  y vistas pixel-art dibujadas con Canvas (`PixelButton`, `PathView`, `CodeEditorView`...).

## Añadir ejercicios
Igual que antes, en `model/LevelRepository.java` y `model/ExtraLevels.java`:
un solo `___` por ejercicio y la respuesta debe estar entre las pistas.
