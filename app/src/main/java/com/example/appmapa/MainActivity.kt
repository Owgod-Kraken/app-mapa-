package com.example.appmapa

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.material.floatingactionbutton.FloatingActionButton
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

/**
 * MainActivity - Pantalla principal de la app de mapas.
 *
 * Esta actividad muestra un mapa de OpenStreetMap usando OSMDroid
 * y la ubicacion actual del usuario usando FusedLocationProviderClient.
 *
 * Funciones principales:
 * - Mostrar mapa al abrir la app
 * - Solicitar permisos de ubicacion
 * - Centrar mapa en la ubicacion actual
 * - Actualizar ubicacion automaticamente
 * - Agregar marcador con texto "Estoy aqui"
 */
class MainActivity : AppCompatActivity() {

    // ============================
    // VARIABLES PRINCIPALES
    // ============================

    // Vista del mapa de OpenStreetMap
    private lateinit var mapView: MapView

    // Cliente para obtener la ubicacion del usuario (Google Play Services)
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    // Callback que se ejecuta cada vez que se actualiza la ubicacion
    private lateinit var locationCallback: LocationCallback

    // Marcador que muestra la posicion del usuario en el mapa
    private var userMarker: Marker? = null

    // Codigo para identificar la solicitud de permisos
    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1001
    }

    // ============================
    // CICLO DE VIDA DE LA ACTIVIDAD
    // ============================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configurar OSMDroid antes de inflar el layout
        // Esto es necesario para que OSMDroid funcione correctamente
        Configuration.getInstance().load(
            applicationContext,
            getSharedPreferences("osmdroid", Context.MODE_PRIVATE)
        )

        // Establecer el layout de la actividad
        setContentView(R.layout.activity_main)

        // Configurar la barra superior (Toolbar)
        setSupportActionBar(findViewById(R.id.toolbar))

        // Inicializar el mapa
        setupMap()

        // Inicializar el cliente de ubicacion
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Configurar el callback de ubicacion
        setupLocationCallback()

        // Configurar el boton flotante "Mi Ubicacion"
        val fabMyLocation = findViewById<FloatingActionButton>(R.id.fabMyLocation)
        fabMyLocation.setOnClickListener {
            // Al presionar el boton, centrar el mapa en la ubicacion actual
            centerOnMyLocation()
        }

        // Verificar y solicitar permisos de ubicacion
        checkLocationPermission()
    }

    override fun onResume() {
        super.onResume()
        // Reanudar el mapa cuando la app vuelve al primer plano
        mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        // Pausar el mapa cuando la app va al fondo
        mapView.onPause()
        // Detener actualizaciones de ubicacion para ahorrar bateria
        stopLocationUpdates()
    }

    // ============================
    // CONFIGURACION DEL MAPA
    // ============================

    /**
     * Configura el mapa de OpenStreetMap.
     * Establece la fuente de tiles, el zoom inicial y habilita los controles.
     */
    private fun setupMap() {
        mapView = findViewById(R.id.mapView)

        // Usar los tiles estandar de OpenStreetMap (gratuitos, sin API KEY)
        mapView.setTileSource(TileSourceFactory.MAPNIK)

        // Habilitar zoom con gestos (pellizcar para acercar/alejar)
        mapView.setMultiTouchControls(true)

        // Configurar el zoom inicial
        val mapController = mapView.controller
        mapController.setZoom(15.0)

        // Centrar el mapa en una ubicacion por defecto (Ciudad de Mexico)
        // Se actualizara cuando se obtenga la ubicacion real del usuario
        val defaultLocation = GeoPoint(19.4326, -99.1332)
        mapController.setCenter(defaultLocation)
    }

    // ============================
    // PERMISOS DE UBICACION
    // ============================

    /**
     * Verifica si la app tiene permisos de ubicacion.
     * Si no los tiene, los solicita al usuario.
     */
    private fun checkLocationPermission() {
        val fineLocation = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        )
        val coarseLocation = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (fineLocation != PackageManager.PERMISSION_GRANTED ||
            coarseLocation != PackageManager.PERMISSION_GRANTED
        ) {
            // Si no tiene permisos, solicitarlos
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        } else {
            // Si ya tiene permisos, iniciar la ubicacion
            startLocationUpdates()
        }
    }

    /**
     * Se ejecuta cuando el usuario responde a la solicitud de permisos.
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {
                // Permiso concedido: iniciar ubicacion
                startLocationUpdates()
            } else {
                // Permiso denegado: mostrar mensaje
                Toast.makeText(
                    this,
                    getString(R.string.location_permission_needed),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // ============================
    // UBICACION DEL USUARIO
    // ============================

    /**
     * Configura el callback que recibe las actualizaciones de ubicacion.
     * Cada vez que se recibe una nueva ubicacion, se actualiza el marcador.
     */
    private fun setupLocationCallback() {
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                // Obtener la ultima ubicacion disponible
                val location = locationResult.lastLocation ?: return

                // Crear un punto geografico con la ubicacion
                val userLocation = GeoPoint(location.latitude, location.longitude)

                // Actualizar el marcador en el mapa
                updateMarker(userLocation)
            }
        }
    }

    /**
     * Inicia las actualizaciones automaticas de ubicacion.
     * Se actualiza cada 5 segundos para mantener la posicion al dia.
     */
    private fun startLocationUpdates() {
        // Verificar permisos antes de iniciar
        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        // Configurar la solicitud de ubicacion
        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY, 5000L // Cada 5 segundos
        ).setMinUpdateIntervalMillis(2000L) // Minimo cada 2 segundos
            .build()

        // Iniciar las actualizaciones
        fusedLocationClient.requestLocationUpdates(
            locationRequest, locationCallback, mainLooper
        )

        // Tambien obtener la ultima ubicacion conocida inmediatamente
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                val userLocation = GeoPoint(location.latitude, location.longitude)
                updateMarker(userLocation)
                // Centrar el mapa en la ubicacion del usuario
                mapView.controller.animateTo(userLocation)
            }
        }
    }

    /**
     * Detiene las actualizaciones de ubicacion.
     * Se llama cuando la app va al fondo para ahorrar bateria.
     */
    private fun stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }

    /**
     * Centra el mapa en la ubicacion actual del usuario.
     * Se ejecuta al presionar el boton "Mi Ubicacion".
     */
    private fun centerOnMyLocation() {
        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            checkLocationPermission()
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                val userLocation = GeoPoint(location.latitude, location.longitude)
                // Animar el mapa hacia la ubicacion del usuario
                mapView.controller.animateTo(userLocation)
                mapView.controller.setZoom(17.0)
                // Actualizar el marcador
                updateMarker(userLocation)
            } else {
                Toast.makeText(
                    this,
                    getString(R.string.location_not_available),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // ============================
    // MARCADOR EN EL MAPA
    // ============================

    /**
     * Actualiza o crea el marcador en la ubicacion del usuario.
     * Muestra el texto "Estoy aqui" al tocar el marcador.
     */
    private fun updateMarker(position: GeoPoint) {
        if (userMarker == null) {
            // Crear un nuevo marcador si no existe
            userMarker = Marker(mapView).apply {
                title = getString(R.string.marker_title) // "Estoy aqui"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            // Agregar el marcador al mapa
            mapView.overlays.add(userMarker)
        }

        // Actualizar la posicion del marcador
        userMarker?.position = position

        // Refrescar el mapa para mostrar los cambios
        mapView.invalidate()
    }
}
