package com.example.adopet

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import android.os.Bundle
import android.view.View // Bu gerekli
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.*

class AddPetActivity : AppCompatActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var imgPreview: ImageView
    private lateinit var layoutPlaceholder: LinearLayout // İkon ve yazının olduğu katman

    private lateinit var actvCity: AutoCompleteTextView
    private lateinit var actvDistrict: AutoCompleteTextView
    private lateinit var layoutDistrict: TextInputLayout

    private var selectedImageUri: Uri? = null
    private val LOCATION_PERMISSION_REQUEST_CODE = 100

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedImageUri = uri

            // 1. Resmi yükle
            imgPreview.setImageURI(uri)

            // 2. Placeholder'ı (Yazı ve İkonu) GİZLE! -> İşte bu satır resmi dev gibi yapar
            layoutPlaceholder.visibility = View.GONE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_pet)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val btnBack = findViewById<ImageButton>(R.id.btnAddBack)
        val cardPhoto = findViewById<CardView>(R.id.cardPhotoPicker)

        imgPreview = findViewById(R.id.imgPetPreview)
        layoutPlaceholder = findViewById(R.id.layoutPlaceholder) // Tanımladık

        val etName = findViewById<TextInputEditText>(R.id.etPetName)
        val etAge = findViewById<TextInputEditText>(R.id.etPetAge)
        val btnPublish = findViewById<MaterialButton>(R.id.btnPublish)
        val radioGroup = findViewById<RadioGroup>(R.id.radioGroupGender)

        actvCity = findViewById(R.id.actvCity)
        actvDistrict = findViewById(R.id.actvDistrict)
        layoutDistrict = findViewById(R.id.layoutDistrict)
        val btnGetLocation = findViewById<Button>(R.id.btnGetLocation)

        btnBack.setOnClickListener { finish() }

        // Karta tıklayınca galeri açılsın
        cardPhoto.setOnClickListener { pickImageLauncher.launch("image/*") }

        // --- ŞEHİR LİSTESİ ---
        val cityAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, CityData.getCityList())
        actvCity.setAdapter(cityAdapter)

        // --- İLÇE LİSTESİ ---
        actvCity.setOnItemClickListener { _, _, position, _ ->
            val selectedCity = actvCity.adapter.getItem(position).toString()
            val districtList = CityData.getDistricts(selectedCity)
            val districtAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, districtList)
            actvDistrict.setAdapter(districtAdapter)
            actvDistrict.text.clear()
            layoutDistrict.isEnabled = true
        }

        // --- KONUM BUL ---
        btnGetLocation.setOnClickListener { checkLocationPermission() }

        // --- YAYINLA ---
        btnPublish.setOnClickListener {
            val name = etName.text.toString()
            val age = etAge.text.toString()
            val city = actvCity.text.toString()
            val district = actvDistrict.text.toString()
            val selectedId = radioGroup.checkedRadioButtonId

            if (selectedImageUri == null) {
                Toast.makeText(this, "Lütfen bir fotoğraf seçin!", Toast.LENGTH_SHORT).show()
            } else if (name.isEmpty() || age.isEmpty() || city.isEmpty() || district.isEmpty()) {
                Toast.makeText(this, "Lütfen tüm bilgileri doldurun!", Toast.LENGTH_SHORT).show()
            } else if (selectedId == -1) {
                Toast.makeText(this, "Lütfen cinsiyet seçin!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "İlan başarıyla yayınlandı! 🎉", Toast.LENGTH_LONG).show()
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }
    }

    private fun checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_REQUEST_CODE)
        } else {
            getLastLocation()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getLastLocation()
        } else if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            Toast.makeText(this, "Konum izni verilmedi.", Toast.LENGTH_LONG).show()
        }
    }

    private fun getLastLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return
        }

        fusedLocationClient.getCurrentLocation(com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    val geocoder = Geocoder(this, Locale.getDefault())
                    try {
                        val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                        if (addresses != null && addresses.isNotEmpty()) {
                            val gpsCity = addresses[0].adminArea
                            val gpsDistrict = addresses[0].subAdminArea
                            autoSelectLocation(gpsCity, gpsDistrict)
                        }
                    } catch (e: Exception) {
                        Toast.makeText(this, "Adres çözülemedi.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "Konum bulunamadı.", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun autoSelectLocation(gpsCity: String?, gpsDistrict: String?) {
        if (gpsCity == null) return
        val matchedCity = CityData.getCityList().find { it.equals(gpsCity, ignoreCase = true) || gpsCity.contains(it) }

        if (matchedCity != null) {
            actvCity.setText(matchedCity, false)
            val districts = CityData.getDistricts(matchedCity)
            val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, districts)
            actvDistrict.setAdapter(adapter)
            layoutDistrict.isEnabled = true

            if (gpsDistrict != null) {
                val matchedDistrict = districts.find { it.equals(gpsDistrict, ignoreCase = true) || gpsDistrict.contains(it) }
                if (matchedDistrict != null) {
                    actvDistrict.setText(matchedDistrict, false)
                    Toast.makeText(this, "Konum bulundu: $matchedCity / $matchedDistrict", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}