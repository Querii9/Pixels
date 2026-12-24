# Orilla+

Versión de [Orilla](https://github.com/Nonit0/orilla), de Nonit0, con música, un paisaje que se toca y catalán. Se instala al lado de la original, sin sustituirla.

- **Música:** cuando suena algo sale una franja con la portada, el título y los botones, y alguien toca la guitarra en la barca. Sirve cualquier reproductor. Se activa en «Sitios y ajustes», «La música». Android lo llama «acceso a las notificaciones», pero la app no lee ninguna: solo mira el reproductor (`Musica.java`).
- **Casa:** al tocarla enciende o apaga las luces. A las seis horas vuelven a ir solas.
- **Lago:** al tocarlo salta un pez.
- **Temas:** Navidad y Japón (el Fuji, el canal de Dotonbori, donde pasa el barco al tocarlo, y el cruce de Shibuya desde un ventanal, donde pasan los coches), solos según la fecha y el sitio o a mano, y cuenta atrás para el viaje. Los dibujos están en `Tema.java` y `Escena.java`.
- **Caldes de Montbui:** la plaza de la Font del Lleó, con Santa Maria y las termas. En diciembre hay feria, y al tocarla pasa el trenecito. La noche de Reyes hay cabalgata; en el lago, tres barcas.
- **Catalán:** sale por defecto; se cambia en «Sitios y ajustes», «Idioma». Los textos están en `Catalan.java`.

![El widget con música](musica.png)

![Caldes de Montbui](caldes.png)

![Navidad y Japón](temas.png)

![Shibuya con distinta luz](tokio.png)

![Dotonbori con distinta luz](osaka.png)

## En Windows

`windows/` lleva el mismo paisaje al escritorio. Es una ventana sin bordes que se queda detrás de las demás: se mueve arrastrando el cielo, se estira por los bordes y el menú sale con el botón derecho. Al pasar por las barras se ve esa hora. La música sale de los controles multimedia de Windows, sin permisos ni claves.

Los dibujos no están repetidos: `windows/pasa.py` pasa `Escena.java` y compañía a C# al compilar. El `.exe` sale en Actions, «Windows», `OrillaPlus-windows`, y `windows/prueba.ps1` lo prueba allí con el ratón.

## Dos APK

- **`orilla.apk`**, el normal: se instala desde el móvil. Lleva los botones de la música, pero no sabe qué canción suena.
- **`orilla-musica.apk`**, el completo: título, artista y portada. Necesita el acceso a las notificaciones, y Play Protect bloquea las apps bajadas del navegador que lo piden, así que se instala desde el ordenador con `adb install orilla-musica.apk`.

## El APK sin instalar nada

GitHub lo compila en cada subida: pestaña Actions, último «APK», descargar `orilla-apk`. Para que cada versión se instale encima de la anterior, la clave tiene que ser siempre la misma: guarda `clave.jks` (en base64) y el contenido de `clave.pass` como secretos `CLAVE_JKS` y `CLAVE_PASS`. Sin ellos la clave cambia cada vez y hay que desinstalar antes.

---

![Doce vistas del widget: amanecer, día, atardecer, noche, lluvia, niebla, nieve y tormenta](vista.png)

Widget de Android con el tiempo en pixel art: un lago que cambia según la hora, el cielo y la fase de la luna. Datos de Open-Meteo, sin clave ni IA.

<img src="app.png" width="300" alt="La app: el lago a la hora elegida, las horas del día y un consejo de abrigo">

## Instalar

Descarga `orilla.apk` desde [Releases](https://github.com/Querii9/pixels/releases/latest). Hace falta Android 8 o posterior.

- La primera vez, Android pide permiso para instalar apps desde el navegador.
- Play Protect puede ofrecer analizarla, porque no está en Google Play. Acepta el análisis y sigue.
- La app no lleva anuncios ni cuentas. La ubicación aproximada es opcional y solo se pide al pulsar «Usar mi ubicación».

En el widget, el cielo abre la app, cada barra enseña su hora y el triángulo recorre el día entero. Sin elegir ciudad sale Madrid.

Puedes guardar hasta ocho sitios. En la app se pasa de uno a otro deslizando el paisaje; pasado el último sale un «+» para añadir otro. Cada widget puede enseñar uno distinto. Al tocar el nombre de la ciudad se ven todos juntos.

La app original sale en el idioma del móvil: castellano, catalán o, con cualquier otro, inglés. Con el móvil en gallego, euskera o asturiano salen en castellano.

## Actualizar

Al abrir la app, si hay versión nueva sale una ventana con un botón para actualizar. Se puede dejar para luego o callar esa versión. Android pide confirmar la instalación y, la primera vez, dejar que Orilla instale apps. Con Android 12 o posterior también puede instalarla sola: se activa en Ajustes, «Instalarlas solas», y hay que permitir una vez que Orilla instale apps. Play Protect puede pedir analizarla la primera vez que ve una versión; si se rechaza, la app no insiste y deja el botón. Para saber si hay versión nueva pregunta a GitHub, como mucho una vez por hora y solo al abrirla, o una vez al día si se instala sola; no manda ningún dato tuyo. Quien tenga la 1.5 debe instalar la 1.5.1 a mano.

## Compilar

- `./construir.sh` genera `build/orilla.apk` (sin Gradle; usa el SDK de `~/Android/Sdk`).
- `Escena.java` dibuja el paisaje en Java puro. `java -cp build/pc Vista build/vista.png` saca una hoja con todos los cielos, sin emulador.
- `Tiempo.java` baja y lee los datos; `Tarea.java` actualiza cada media hora; `Toque.java` responde a los toques; `Version.java` busca e instala versiones nuevas.
- Para publicar: subir `versionCode` y `versionName`, y crear un release `vX.Y` con el archivo `orilla.apk`. La app lee el número de la etiqueta.
- `clave.jks` y `clave.pass` no van al repo. Sin ellas no se puede actualizar la app instalada: hay que guardarlas.
- La letra es Soft Type, con licencia OFL (`LICENCIA-FUENTE.txt`).
