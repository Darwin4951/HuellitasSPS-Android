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
