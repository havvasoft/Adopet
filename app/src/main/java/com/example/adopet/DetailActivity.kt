package com.example.adopet

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri // <--- BUNU EKLEMEYİ UNUTMA
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class DetailActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var tvDistance: TextView

    private var hedefKonum: LatLng? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            konumuAktifEtVeMesafeyiOlc()
        } else {
            Toast.makeText(this, "Mesafe ölçmek için konum izni gerekli.", Toast.LENGTH_LONG).show()
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        tvDistance = findViewById(R.id.tvDistance)

        // Verileri Al
        val gelenIsim = intent.getStringExtra("isim")
        val gelenAciklama = intent.getStringExtra("aciklama")
        val gelenResim = intent.getIntExtra("resim", R.drawable.logo_adopet)
        val gelenCinsiyet = intent.getStringExtra("cinsiyet")
        val gelenTur = intent.getStringExtra("tür")
        val gelenYas = intent.getStringExtra("yaş")

        val gelenLat = intent.getDoubleExtra("lat", 0.0)
        val gelenLng = intent.getDoubleExtra("lng", 0.0)

        if (gelenIsim == null) {
            Toast.makeText(this, "İlan verisi eksik geldi!", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // Görünümleri Tanımla
        val tvName = findViewById<TextView>(R.id.tvDetailName)
        val tvDesc = findViewById<TextView>(R.id.tvDetailDesc)
        val imgHeader = findViewById<ImageView>(R.id.imgDetailHeader)
        val tvGender = findViewById<TextView>(R.id.tvDetailGender)
        val tvBreed = findViewById<TextView>(R.id.tvDetailBreed)
        val tvAge = findViewById<TextView>(R.id.tvDetailAge)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val btnMessage = findViewById<android.widget.Button>(R.id.btnSendMessage)

        val btnFavorite = findViewById<ImageButton>(R.id.btnFavorite)
        var isFavorited = false

        tvName.text = gelenIsim
        tvDesc.text = gelenAciklama
        tvGender.text = "Cinsiyet: $gelenCinsiyet"
        tvBreed.text = "Irk: $gelenTur"
        tvAge.text = "Yaş: $gelenYas"
        imgHeader.setImageResource(gelenResim)

        if (gelenLat != 0.0 && gelenLng != 0.0) {
            hedefKonum = LatLng(gelenLat, gelenLng)
        } else {
            hedefKonum = LatLng(39.93, 32.85)
        }

        btnBack.setOnClickListener { finish() }

        btnFavorite.setOnClickListener {
            isFavorited = !isFavorited

            if (isFavorited) {

                btnFavorite.setImageResource(R.drawable.ic_kalp_dolu)
                Toast.makeText(this, "Favorilere eklendi ❤️", Toast.LENGTH_SHORT).show()
            } else {

                btnFavorite.setImageResource(R.drawable.ic_kalp_bos)
                Toast.makeText(this, "Favorilerden çıkarıldı", Toast.LENGTH_SHORT).show()
            }
        }

        btnMessage.setOnClickListener {
            val intent = Intent(this, InboxActivity::class.java)
            startActivity(intent)
        }

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as com.google.android.gms.maps.SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        hedefKonum?.let { konum ->

            val marker = mMap.addMarker(MarkerOptions().position(konum).title("Yol Tarifi Al"))
            marker?.showInfoWindow()

            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(konum, 14f))

            mMap.setOnMarkerClickListener {
                googleMapsiAc(konum.latitude, konum.longitude)
                true
            }

            mMap.setOnInfoWindowClickListener {
                googleMapsiAc(konum.latitude, konum.longitude)
            }

            mMap.setOnMapClickListener {
                googleMapsiAc(konum.latitude, konum.longitude)
            }
        }

        konumIzinKontroluYap()
    }

    private fun googleMapsiAc(latitude: Double, longitude: Double) {
        val gmmIntentUri = Uri.parse("google.navigation:q=$latitude,$longitude")
        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)

        mapIntent.setPackage("com.google.android.apps.maps")

        try {
            startActivity(mapIntent)
        } catch (e: Exception) {
            val browserIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            startActivity(browserIntent)
        }
    }

    private fun konumIzinKontroluYap() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            konumuAktifEtVeMesafeyiOlc()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private fun konumuAktifEtVeMesafeyiOlc() {
        try {
            mMap.isMyLocationEnabled = true
            mMap.uiSettings.isMyLocationButtonEnabled = true

            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                if (location != null && hedefKonum != null) {
                    val sonucMesafe = FloatArray(1)
                    Location.distanceBetween(
                        location.latitude, location.longitude,
                        hedefKonum!!.latitude, hedefKonum!!.longitude,
                        sonucMesafe
                    )

                    val mesafeMetre = sonucMesafe[0]
                    if (mesafeMetre > 1000) {
                        val mesafeKm = mesafeMetre / 1000
                        tvDistance.text = "Uzaklık: %.1f km".format(mesafeKm)
                    } else {
                        tvDistance.text = "Uzaklık: ${mesafeMetre.toInt()} metre"
                    }
                } else {
                    tvDistance.text = "Konum hesaplanamıyor"
                }
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
}