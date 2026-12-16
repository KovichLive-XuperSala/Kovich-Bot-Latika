# Agenda Latika (app de Android)

Este repositorio solo compila la app. **No subas aquí datos de clientas** (el repositorio debe ser PRIVADO).

## Primera vez: subirlo a GitHub (desde una computadora)
1. Crea una cuenta en github.com (gratis) si no tienes.
2. Arriba a la derecha: **+** → **New repository**. Ponle un nombre (ej. `agenda-latika`), marca **Private** y pulsa **Create repository**.
3. En la página que aparece, pulsa **uploading an existing file**.
4. Abre esta carpeta en tu computadora y arrastra **todo su contenido** (las carpetas `app-android` y `.github`, y los archivos `.gitignore` y `LEEME.md`). Es importante que se suba la carpeta `.github`: ahí está la receta que compila la app.
5. Abajo pulsa **Commit changes**.

## Cómo obtener el APK
1. En GitHub: pestaña **Actions** → **Compilar APK** → botón **Run workflow**.
2. Espera unos 3 a 6 minutos hasta que aparezca una palomita verde.
3. Entra a esa ejecución y, abajo en **Artifacts**, descarga **agenda-latika-apk** (es un ZIP con `app-debug.apk`).
4. Pasa el APK al celular, ábrelo y permite "instalar apps de esta fuente" cuando Android lo pida.

Si la ejecución sale en rojo, copia el texto del error de la última línea marcada en rojo y pásamelo.
