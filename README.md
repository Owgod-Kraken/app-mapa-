# App Mapa - OpenStreetMap

Aplicacion Android sencilla para mostrar mapas y ubicacion usando **OpenStreetMap** (sin API KEY de Google Maps).

## Caracteristicas

- Mapa OpenStreetMap en pantalla completa
- Ubicacion actual del usuario con marcador "Estoy aqui"
- Boton flotante "Mi Ubicacion" para centrar el mapa
- Zoom y desplazamiento con gestos
- Actualizacion automatica de ubicacion
- Material Design basico con colores suaves
- Compatible con Android 8.0+ (API 26)

## Tecnologias

- **Kotlin** - Lenguaje de programacion
- **OSMDroid 6.1.16** - Mapas OpenStreetMap (gratuito, sin API KEY)
- **FusedLocationProviderClient** - Ubicacion precisa del usuario
- **Material Design** - Interfaz moderna y simple

## Estructura del proyecto

```
app/
  src/main/
    java/com/example/appmapa/
      MainActivity.kt          # Actividad principal (unica pantalla)
    res/
      layout/
        activity_main.xml      # Layout con mapa y boton flotante
      values/
        colors.xml             # Colores suaves
        strings.xml            # Textos de la app
        themes.xml             # Tema Material Design
      drawable/
        ic_my_location.xml     # Icono del boton de ubicacion
    AndroidManifest.xml        # Permisos y configuracion
```

## Como compilar

1. Abrir en Android Studio
2. Sincronizar Gradle
3. Ejecutar en dispositivo o emulador

## Permisos necesarios

- `INTERNET` - Para cargar los mapas
- `ACCESS_FINE_LOCATION` - Para GPS preciso
- `ACCESS_COARSE_LOCATION` - Para ubicacion aproximada
- `ACCESS_NETWORK_STATE` - Para verificar conexion

## Sin API KEY

Esta app usa OpenStreetMap a traves de OSMDroid, por lo que **no necesita ninguna API KEY** para funcionar.
