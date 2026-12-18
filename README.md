# Car Parking

App Android con widget para guardar dónde has aparcado el coche y volver andando con Google Maps.

- **Aparcar**: guarda la ubicación GPS actual y la calle. Si ya había una ubicación guardada, pide confirmación.
- **Cómo llegar**: abre la ruta a pie en Google Maps.
- Sin red, guarda las coordenadas y busca la calle en cuanto vuelve la conexión.

## Compilar

Cada push a `main` lanza GitHub Actions y publica el APK como release en *Releases* (la última está en `releases/latest`). También queda en *Actions → Build APK → Artifacts → car-parking*.
También se puede lanzar a mano con *Run workflow*.

En local: `./gradlew assembleRelease` (necesita el Android SDK).

## Firma

El APK se firma con una clave fija guardada en el secreto de Actions `SIGNING_KEYSTORE_B64`
(keystore en base64, contraseña `android`), para que cada versión se instale encima de la
anterior. La clave no se sube al repositorio.

## Estructura

```
app/src/main/java/dev/diegogl/carparker/
├── MainActivity.kt          Pantalla principal (datos + botones + permiso)
├── ParkActivity.kt          Diálogo transparente que abre el widget
├── data/ParkingRepository   DataStore: lat, lng, calle, hora
├── location/                GPS (FusedLocation) y calle (Geocoder)
├── parking/                 Lógica de aparcar y reintento de la calle (WorkManager)
├── ui/                      Tema, textos, diálogo y enlace a Maps
└── widget/CarParkerWidget   Widget con Jetpack Glance
```
