# Makrondx UI (Fabric 1.20.1, Java 17)

## Build
- PC: install Gradle 8.8, then run `gradle build`. Jar: build/libs/MakrondxUI-1.0.0.jar
- No PC: upload this folder's contents to a GitHub repo (keep .github), open Actions, download MakrondxUI-jar.

## Use
1. Put the jar in .minecraft/mods
2. Start the game once, then in .minecraft/config/makrondxui/ put:
   - background.mp4 (required)
   - music.mp3 (optional, otherwise the video's own sound plays)
   - ffmpeg.exe (or have ffmpeg installed on PATH)
3. Volume follows Master and Music sliders.
