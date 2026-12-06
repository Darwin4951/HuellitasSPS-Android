# HuellitasSPS para Android

Aplicación Java para buscar, consultar, registrar, editar y eliminar mascotas a través de la API de HuellitasSPS.

## Ejecución

1. Abre esta carpeta en Android Studio y sincroniza Gradle con el JDK incluido en el IDE.
2. Instala Android SDK 35 y Build Tools 36.0.0 si faltan. Usa un dispositivo o emulador Android API 26 o superior.
3. Inicia la API HuellitasSPS en el equipo anfitrión, en el puerto HTTP 5000. Comprueba que `GET /api/especies` devuelva el catálogo.
4. Ejecuta el módulo `app` en el emulador. `BuildConfig.BASE_URL`, definida en `app/build.gradle`, usa `http://10.0.2.2:5000/api/` para llegar al equipo anfitrión.

Para compilar desde Windows, ejecuta `.\gradlew.bat :app:assembleDebug`. En un dispositivo físico, configura en `app/build.gradle` la dirección accesible del equipo que ejecuta la API y vuelve a compilar.

## Recorrido

| Pantalla | Operaciones |
| --- | --- |
| Catálogo | Listado en RecyclerView, búsqueda y filtros por especie, tamaño y estado |
| Ficha | Consulta por ID y confirmación antes de eliminar |
| Formulario | Alta y edición, selector de especie y validación antes de guardar |

`ApiClient` configura Retrofit, OkHttp y el registro HTTP en compilaciones de depuración. `ApiService` declara las rutas y `MascotaRepository` centraliza las llamadas. El catálogo muestra carga, resultados vacíos y error con opción de reintentar. `ErrorUtil` prepara mensajes para HTTP 400, 404 y 409.

## Rutas principales

- `GET /api/especies`
- `GET /api/mascotas` y `POST /api/mascotas`
- `GET /api/mascotas/{id}`, `PUT /api/mascotas/{id}` y `DELETE /api/mascotas/{id}`

## Foto, video y lectura de la ficha

1. En una ficha, toca **Editar**. Usa **Tomar foto** o **Elegir foto**. Android solo solicita acceso a la cámara al usarla. El selector de fotos no necesita acceso general a la galería.
2. Usa **Grabar video** o **Elegir video** y pulsa **Guardar**. Durante la subida del MP4 se muestra el porcentaje de avance.
3. Comprueba la foto en el catálogo y en la ficha. En la ficha, reproduce el video con el botón del reproductor.
4. Mueve **Velocidad de lectura** y pulsa **Escuchar ficha**. La app intenta usar español de Honduras, España o español general. Si el dispositivo carece de una voz compatible, habilita una voz en español en los ajustes de síntesis de Android.

La app reduce la foto a un máximo de 1280 píxeles en el lado mayor y la comprime a JPEG con calidad 82. Envía el resultado de `Base64.encodeToString(..., Base64.NO_WRAP)` en un JSON con el campo `imagenBase64` a `PUT /api/mascotas/{id}/imagen-base64`. Para el video usa `MultipartBody.Part` en `PUT /api/mascotas/{id}/video`. Glide muestra la imagen, Media3 ExoPlayer reproduce el MP4 y `TextToSpeech.setSpeechRate` aplica la velocidad elegida.

La API acepta JPEG de hasta 5 MB antes de codificar y MP4 de hasta 30 MB. La app muestra mensajes para HTTP 413 (archivo demasiado grande) y 415 (formato incompatible). Usa la copia actualizada de la API incluida en la carpeta de entrega. La ruta Base64 es adicional a las rutas de imagen y video existentes.
