# MicroLearn 📚

App Android de **micro-lecciones**: un feed de píldoras educativas cuyo contenido (texto e imágenes) se obtiene en tiempo real de la **API de Wikipedia**, con contenido local de respaldo si no hay conexión.

Proyecto académico — UTP.

## Tecnologías

- **Kotlin** + Android SDK (minSdk 24, targetSdk 36)
- Arquitectura **MVVM** (View → ViewModel → Repository → Data)
- **Retrofit** + Gson — consumo de la API REST de Wikipedia
- **Coil** — carga de imágenes de red
- **SQLite** (`SQLiteOpenHelper`) — lecciones guardadas
- **SharedPreferences** — perfil y categorías del usuario
- Coroutines + StateFlow

## Estructura

```
app/src/main/java/com/utp/p2_rafaelaboulafia_hpa4/
├── model/         Modelos de datos (Leccion)
├── data/          SQLite + fuente local + data/remote (Wikipedia)
├── repository/    Orquesta datos remotos y locales
├── viewmodel/     ViewModels (Feed, Guardados, Perfil)
└── ui/            Activities y Adapters
```

La capa de Wikipedia vive en `data/remote/`:
- `RetrofitClient` — cliente Retrofit (base: `es.wikipedia.org/api/rest_v1/`)
- `WikipediaApi` — endpoint de resumen de artículos
- `LeccionRemoteDataSource` — mapea categorías → artículos y trae los resúmenes

## Cómo ejecutar

1. Abrir el proyecto en **Android Studio**.
2. Android Studio genera automáticamente `local.properties` con la ruta del SDK (este archivo **no** se sube al repo).
3. Ejecutar en un emulador o dispositivo con **conexión a internet** (necesaria para el feed de Wikipedia).

## Flujo de trabajo en equipo (Git)

La rama principal es `main`. Para trabajar en paralelo sin pisarse:

```bash
git checkout main
git pull                          # traer lo último
git checkout -b feature/mi-cambio # crear una rama para tu tarea
# ...trabajar y commitear...
git push -u origin feature/mi-cambio
```

Luego abrir un **Pull Request** en GitHub para revisar y fusionar a `main`.
