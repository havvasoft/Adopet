package com.example.adopet

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.textfield.TextInputLayout
import java.util.Locale

class AddListingActivity : AppCompatActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var imgPet: ImageView
    private lateinit var actvCity: AutoCompleteTextView
    private lateinit var actvDistrict: AutoCompleteTextView
    private lateinit var layoutDistrict: TextInputLayout

    private var selectedImageUri: Uri? = null

    // Galeriden resim seçme aracı
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedImageUri = uri

            // 1. Resmi koy
            imgPet.setImageURI(uri)

            // 2. Turuncu boyayı iptal et
            imgPet.imageTintList = null

            // 3. Arka plan rengini sil
            imgPet.background = null

            // 4. Görünüm ayarları
            imgPet.setPadding(0, 0, 0, 0)
            imgPet.scaleType = ImageView.ScaleType.CENTER_CROP
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_listing)

        // Konum Servisi Başlatma
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Görünümlerin Tanımlanması
        imgPet = findViewById(R.id.imgPetPhoto)
        val cardPhoto = findViewById<CardView>(R.id.cardAddPhoto)
        val etName = findViewById<EditText>(R.id.etPetName)
        val etDesc = findViewById<EditText>(R.id.etDescription)
        val etBreed = findViewById<EditText>(R.id.etPetBreed)
        val etAge = findViewById<EditText>(R.id.etPetAge)
        val rgGender = findViewById<RadioGroup>(R.id.radioGroupGender)

        // DÜZELTME BURADA: Butonun adı btnSave
        val btnSave = findViewById<Button>(R.id.btnSaveListing)

        // --- DÜZENLEME MODU KONTROLÜ ---
        val isEditMode = intent.getBooleanExtra("IS_EDIT_MODE", false)

        if (isEditMode) {
            // Gelen verileri al
            val gelenIsim = intent.getStringExtra("PET_NAME")
            val gelenAciklama = intent.getStringExtra("PET_DESC")
            val gelenTur = intent.getStringExtra("PET_BREED")
            val gelenYas = intent.getStringExtra("PET_AGE")

            // Kutuları doldur
            etName.setText(gelenIsim)
            etDesc.setText(gelenAciklama)
            etBreed.setText(gelenTur)
            etAge.setText(gelenYas)

            // DÜZELTİLDİ: btnShare yerine btnSave yaptık
            btnSave.text = "Güncelle"
        } else {
            // Yeni ekleme modu
            // DÜZELTİLDİ: btnShare yerine btnSave yaptık
            btnSave.text = "İlanı Paylaş"
        }

        // Konum Görünümleri
        actvCity = findViewById(R.id.actvCity)
        actvDistrict = findViewById(R.id.actvDistrict)
        layoutDistrict = findViewById(R.id.layoutDistrict)
        val btnGetLocation = findViewById<Button>(R.id.btnGetLocation)


        // --- 1. Fotoğraf Yükleme ---
        cardPhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // --- 2. Konum Yönetimi ---
        val cityAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, CityData.getCityList())
        actvCity.setAdapter(cityAdapter)

        actvCity.setOnItemClickListener { _, _, position, _ ->
            val selectedCity = actvCity.adapter.getItem(position).toString()

            val districtList = CityData.getDistricts(selectedCity)
            val districtAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, districtList)
            actvDistrict.setAdapter(districtAdapter)
            actvDistrict.text.clear()

            layoutDistrict.isEnabled = true
            layoutDistrict.hint = "$selectedCity İlçeleri"
        }

        btnGetLocation.setOnClickListener {
            checkPermissionAndGetLocation()
        }

        // --- 3. Kaydet Butonu ---
        btnSave.setOnClickListener {
            val name = etName.text.toString()
            val breed = etBreed.text.toString()
            val age = etAge.text.toString()
            val desc = etDesc.text.toString()
            val city = actvCity.text.toString()
            val district = actvDistrict.text.toString()
            val genderId = rgGender.checkedRadioButtonId
            val gender = if (genderId != -1) findViewById<RadioButton>(genderId).text.toString() else ""

            // Düzenleme modundaysak fotoğraf seçilmemiş olsa bile devam et (eski fotoğraf kalır)
            // Ama yeni eklemedeysek fotoğraf şart
            if (!isEditMode && selectedImageUri == null) {
                Toast.makeText(this, "Lütfen fotoğraf seçin!", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (name.isEmpty() || breed.isEmpty() || age.isEmpty() || desc.isEmpty() || city.isEmpty() || district.isEmpty() || gender.isEmpty()) {
                Toast.makeText(this, "Lütfen tüm alanları doldurun!", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // BURADA BACKEND İŞLEMİ OLACAK
            Toast.makeText(this, "$name ($gender - $city/$district) kaydedildi!", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    // --- Konum Fonksiyonları ---
    private fun checkPermissionAndGetLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 100)
            return
        }

        Toast.makeText(this, "Konum aranıyor...", Toast.LENGTH_SHORT).show()
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                try {
                    val geocoder = Geocoder(this, Locale("tr", "TR"))
                    val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)

                    if (!addresses.isNullOrEmpty()) {
                        val address = addresses[0]
                        val detectedCity = address.adminArea ?: ""
                        val detectedDistrict = address.subAdminArea ?: address.locality ?: ""

                        autoFillAddress(detectedCity, detectedDistrict)
                        Toast.makeText(this, "Konum bulundu: $detectedCity - $detectedDistrict", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Adres çözülemedi, lütfen elle girin.", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "GPS sinyali alınamadı. Konumunuz açık mı?", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun autoFillAddress(city: String, district: String) {
        val matchedCity = CityData.getCityList().find { city.contains(it, ignoreCase = true) }

        if (matchedCity != null) {
            actvCity.setText(matchedCity, false)

            val districtList = CityData.getDistricts(matchedCity)
            val districtAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, districtList)
            actvDistrict.setAdapter(districtAdapter)
            layoutDistrict.isEnabled = true

            val matchedDistrict = districtList.find { district.contains(it, ignoreCase = true) }
            if (matchedDistrict != null) {
                actvDistrict.setText(matchedDistrict, false)
            } else {
                actvDistrict.text.clear()
            }
        } else {
            Toast.makeText(this, "Bulunan şehir listede yok. Elle seçin.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            checkPermissionAndGetLocation()
        } else if (requestCode == 100) {
            Toast.makeText(this, "Konum izni reddedildi.", Toast.LENGTH_LONG).show()
        }
    }
}