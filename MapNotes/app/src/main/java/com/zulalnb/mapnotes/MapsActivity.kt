package com.zulalnb.mapnotes

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.PopupWindow
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import java.util.Locale
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.zulalnb.mapnotes.databinding.ActivityMapsBinding
import com.zulalnb.mapnotes.databinding.DetailPopupBinding

// Google ürünlerinin bir çoğunu kullanabilmek için bir API key oluşturmanız gerekir.

// Uygulama açılışında harita ekranı görünecek.
// Kullanıcılar harita üzerine uzun bastıklarında bir popup açılacak.
// Açılacak popup içinde eklenecek yerin başlığı ve detay bilgileri kullanıcıdan alınacak.
// Bilgiler girilip kaydet dendiğinde popup kapanıp haritaya marker eklenecek.
// Açılışta daha önce kaydedilmiş olan konumlara göre harita üzerinde işaretler oluşacak.
// Marker'a basıldığında eklemede görünen popup açılacak ve marker'ın ekran bilgileri görüntülenecek.

class MapsActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var googleMap: GoogleMap
    private lateinit var binding: ActivityMapsBinding

    private val places = mutableListOf<Place>()
    private val gson = Gson()
    private val locationManager: LocationManager by lazy {
        getSystemService(LocationManager::class.java)
    }

    private var hasCenteredOnUser = false
    private var systemBarInsets: Insets = Insets.NONE

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val isGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (isGranted) {
            startLocationUpdates()
            if (::googleMap.isInitialized) {
                enableMyLocationIfPermitted()
            }
        }
    }

    private val locationListener: LocationListener = LocationListener { location ->
        if (::googleMap.isInitialized && !hasCenteredOnUser) {
            val userLatLng = LatLng(location.latitude, location.longitude)
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, DEFAULT_ZOOM_LEVEL))
            hasCenteredOnUser = true
            locationManager.removeUpdates(this.locationListener)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMapsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            systemBarInsets = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            applyMapControlsInsets()
            insets
        }

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        requestLocationPermissionIfNeeded()
    }

    override fun onDestroy() {
        super.onDestroy()
        locationManager.removeUpdates(locationListener)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        applyMapControlsInsets()
        setupMapListeners()
        loadPlaces()
        enableMyLocationIfPermitted()
    }

    private fun hasLocationPermission(): Boolean {
        val hasFine = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return hasFine || hasCoarse
    }

    private fun requestLocationPermissionIfNeeded() {
        if (hasLocationPermission()) {
            startLocationUpdates()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun startLocationUpdates() {
        if (!hasLocationPermission()) return

        locationManager.requestLocationUpdates(
            LocationManager.GPS_PROVIDER,
            LOCATION_MIN_TIME_MS,
            LOCATION_MIN_DISTANCE_M,
            locationListener
        )
    }

    @SuppressLint("MissingPermission")
    private fun enableMyLocationIfPermitted() {
        if (!hasLocationPermission()) return

        googleMap.isMyLocationEnabled = true
        locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)?.let { lastLocation ->
            val userLatLng = LatLng(lastLocation.latitude, lastLocation.longitude)
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, DEFAULT_ZOOM_LEVEL))
            hasCenteredOnUser = true
        }
    }

    private fun applyMapControlsInsets() {
        if (!::googleMap.isInitialized) return
        googleMap.setPadding(
            systemBarInsets.left,
            systemBarInsets.top,
            systemBarInsets.right,
            systemBarInsets.bottom
        )
    }

    private fun setupMapListeners() {
        googleMap.setOnMapLongClickListener { latLng ->
            val newPlace = Place(location = latLng)
            showPlaceDetailPopup(place = newPlace, isNew = true)
        }

        googleMap.setOnMarkerClickListener { marker ->
            val index = marker.tag as? Int ?: return@setOnMarkerClickListener false
            val place = places.getOrNull(index) ?: return@setOnMarkerClickListener false
            showPlaceDetailPopup(place = place, isNew = false, marker = marker)
            true
        }
    }

    private fun loadPlaces() {
        val json = getSharedPreferences(packageName, MODE_PRIVATE).getString(KEY_PLACES, null)
        if (json.isNullOrBlank()) return

        val listType = object : TypeToken<MutableList<Place>>() {}.type
        val savedPlaces: List<Place> = gson.fromJson(json, listType) ?: emptyList()

        places.clear()
        places.addAll(savedPlaces)
        places.forEachIndexed { index, place ->
            addMarker(place, index)
        }
    }

    private fun showPlaceDetailPopup(place: Place, isNew: Boolean, marker: Marker? = null) {
        val popupBinding = DetailPopupBinding.inflate(layoutInflater)
        val basePadding = popupBinding.popupScrim.paddingLeft
        ViewCompat.setOnApplyWindowInsetsListener(popupBinding.popupScrim) { view, insets ->
            val imeAndBars = insets.getInsets(
                WindowInsetsCompat.Type.ime() or WindowInsetsCompat.Type.systemBars()
            )
            view.setPadding(
                basePadding + imeAndBars.left,
                basePadding + imeAndBars.top,
                basePadding + imeAndBars.right,
                basePadding + imeAndBars.bottom
            )
            insets
        }

        val popupWindow = PopupWindow(
            popupBinding.root,
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
            true
        ).apply {
            inputMethodMode = PopupWindow.INPUT_METHOD_NEEDED
        }

        popupBinding.tvPopupTitle.setText(
            if (isNew) R.string.popup_title_new else R.string.popup_title_edit
        )
        place.location?.let { location ->
            popupBinding.tvCoordinates.text = String.format(
                Locale.getDefault(),
                "%.4f, %.4f",
                location.latitude,
                location.longitude
            )
            popupBinding.tvCoordinates.isVisible = true
        }

        popupBinding.etTitle.setText(place.title)
        popupBinding.etDetail.setText(place.detail)
        popupBinding.etTitle.doAfterTextChanged {
            popupBinding.tilTitle.error = null
        }

        popupBinding.popupScrim.setOnClickListener {
            popupWindow.dismiss()
        }

        popupBinding.btnSave.setOnClickListener {
            val title = popupBinding.etTitle.text?.toString()?.trim().orEmpty()
            if (title.isEmpty()) {
                popupBinding.tilTitle.error = getString(R.string.error_title_required)
                popupBinding.etTitle.requestFocus()
                return@setOnClickListener
            }

            place.title = title
            place.detail = popupBinding.etDetail.text?.toString()?.trim().orEmpty()

            if (isNew) {
                places.add(place)
                addMarker(place, places.lastIndex)
            } else {
                marker?.title = place.title
            }

            savePlaces()
            popupWindow.dismiss()
        }

        popupBinding.btnCancel.setOnClickListener {
            popupWindow.dismiss()
        }

        popupWindow.showAtLocation(binding.root, Gravity.CENTER, 0, 0)
    }

    private fun savePlaces() {
        getSharedPreferences(packageName, MODE_PRIVATE).edit {
            putString(KEY_PLACES, gson.toJson(places))
        }
    }

    private fun addMarker(place: Place, index: Int) {
        val location = place.location ?: return
        googleMap.addMarker(
            MarkerOptions()
                .position(location)
                .title(place.title)
        )?.tag = index
    }

    companion object {
        private const val KEY_PLACES = "places"
        private const val LOCATION_MIN_TIME_MS = 1000L
        private const val LOCATION_MIN_DISTANCE_M = 0.1f
        private const val DEFAULT_ZOOM_LEVEL = 15f
    }
}