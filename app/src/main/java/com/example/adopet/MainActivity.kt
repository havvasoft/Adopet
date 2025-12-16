package com.example.adopet

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private val API_KEY = "2fd6dffdd016c72e500e615c18348ef8"

    private lateinit var ivWeather: ImageView

    private val kediKeywords = listOf("kedi", "tekir", "bombay", "calico", "british", "scottish", "van", "sarman", "siyam", "iran","chartreux")
    private val kopekKeywords = listOf("köpek", "kangal", "golden", "retriever", "terrier", "bulldog", "husky", "pitbull", "akbaş", "labrador")

    // Ana veri deposu
    private val fullPetList = ArrayList<PetModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // --- 1. GÖRÜNÜMLERİ TANIMLA ---
        val btnProfile = findViewById<ImageView>(R.id.ivProfile)
        ivWeather = findViewById(R.id.ivWeather)
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAddListing)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)

        // RecyclerView'ları bul
        val rvPet = findViewById<RecyclerView>(R.id.rvPetList)
        val rvFilter = findViewById<RecyclerView>(R.id.rvFilters)

        // --- 2. TIKLAMA OLAYLARI ---
        btnProfile.setOnClickListener { startActivity(Intent(this, ProfileActivity::class.java)) }
        ivWeather.setOnClickListener { fetchWeather("Izmit", showDialog = true) }
        fabAdd.setOnClickListener { startActivity(Intent(this, AddPetActivity::class.java)) }

        bottomNav.selectedItemId = R.id.nav_home
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_favorites -> {
                    startActivity(Intent(this, FavoritesActivity::class.java))
                    // YENİ: Yumuşak geçiş (Fade)
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    // finish() kullanmıyoruz ki ana sayfa altta yaşasın
                    true
                }
                R.id.nav_ai -> {
                    startActivity(Intent(this, AiAssistantActivity::class.java))
                    // YENİ: Yumuşak geçiş (Fade)
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    true
                }
                R.id.nav_inbox -> {
                    startActivity(Intent(this, InboxActivity::class.java))
                    // YENİ: Yumuşak geçiş (Fade)
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    true
                }
                else -> false
            }
        }

        // --- 3. İLAN VERİLERİNİ DOLDURMA ---
        fullPetList.clear()
        fullPetList.add(PetModel("Limon", "İzmir - Alsancak", "Çok oyuncu.", "Dişi", "Sarı Tekir", "3 Aylık", R.drawable.img_limon, 38.4410, 27.1418))
        fullPetList.add(PetModel("Gölge", "İstanbul - Kadıköy", "Siyah asil bir kedi.", "Erkek", "Bombay", "1 Yaş", R.drawable.img_golge, 40.9856, 29.0436))
        fullPetList.add(PetModel("Karabaş", "Sivas - Merkez", "Bahçe korur.", "Erkek", "Kangal", "2 Yaş", R.drawable.img_karabas, 39.7487, 37.0177))
        fullPetList.add(PetModel("Mia", "Ankara - Çankaya", "Ev kedisi.", "Dişi", "Calico", "6 Aylık", R.drawable.img_mia, 39.9079, 32.8428))
        fullPetList.add(PetModel("Pati", "Bursa - Nilüfer", "Yuva arıyor.", "Erkek", "Tekir", "2 Yaş", R.drawable.img_pati, 40.2317, 28.8744))
        fullPetList.add(PetModel("Şans", "Antalya - Muratpaşa", "Mutlu.", "Dişi", "turuncu sarman", "5 Aylık", R.drawable.img_sans, 36.8848, 30.7040))
        fullPetList.add(PetModel("Bıcır", "Eskişehir - Merkez", "Serbest uçmayı sever.", "Erkek", "Muhabbet Kuşu", "1 Yaş", R.drawable.img_bicir, 39.7766, 30.5206))
        fullPetList.add(PetModel("Zeytin", "İstanbul - Beşiktaş", "Simsiyah.", "Dişi", "British Short", "2 Yaş", R.drawable.img_zeytin, 41.0436, 29.0068))
        fullPetList.add(PetModel("Coco", "Muğla - Fethiye", "Denizi sever.", "Dişi", "Golden", "3 Yaş", R.drawable.img_coco, 36.6214, 29.1171))
        fullPetList.add(PetModel("Duman", "Trabzon - Ortahisar", "Gri tüylü, uykucu. Kış aylarını sever.", "Erkek", "Chartreux", "4 Yaş", R.drawable.img_duman, 41.0028, 39.7208))

        // "AddPetActivity"den yeni bir veri geldi mi kontrol et
        if (intent.hasExtra("NEW_PET_NAME")) {
            val newName = intent.getStringExtra("NEW_PET_NAME") ?: ""
            val newLoc = intent.getStringExtra("NEW_PET_LOCATION") ?: ""
            val newDesc = intent.getStringExtra("NEW_PET_DESC") ?: ""
            val newBreed = intent.getStringExtra("NEW_PET_BREED") ?: ""
            val newAge = intent.getStringExtra("NEW_PET_AGE") ?: ""
            val newGender = intent.getStringExtra("NEW_PET_GENDER") ?: ""

            // Not: URI ile resim göstermek için Adapter'ı güncellemek gerekir ama şimdilik
            // varsayılan bir resim veya logo koyarak listeye ekleyelim.
            // Gerçek projede veritabanı olunca bu sorun kalmaz.

            val newPet = PetModel(newName, newLoc, newDesc, newGender, newBreed, newAge, R.drawable.img_pati) // Geçici resim

            // Listeyi en başa ekle
            fullPetList.add(0, newPet)
        }
        // --- 4. EKSİK OLAN KISIM: ADAPTER KURULUMU ---
        // Adapter'ı burada oluşturuyoruz ki aşağıda kullanabilelim.
        val mainAdapter = PetAdapter(ArrayList(fullPetList))

        rvPet.layoutManager = LinearLayoutManager(this)
        rvPet.adapter = mainAdapter

        // --- 5. FİLTRELEME ---
        val filterList = arrayListOf("Tümü", "Kedi", "Köpek", "Diğer")
        rvFilter.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        // Burada artık 'mainAdapter' tanındığı için hata vermeyecek
        rvFilter.adapter = FilterAdapter(filterList) { selectedCategory ->
            if (selectedCategory == "Tümü") {
                mainAdapter.updateList(ArrayList(fullPetList))
            } else {
                val filteredList = fullPetList.filter { pet -> getPetType(pet) == selectedCategory }
                mainAdapter.updateList(ArrayList(filteredList))
            }
        }

        // --- 6. HAVA DURUMU BAŞLAT ---
        fetchWeather("Izmit", showDialog = false)
    }

    private fun getPetType(pet: PetModel): String {
        val petData = "${pet.breed} ${pet.desc}".lowercase(Locale.getDefault())
        if (kediKeywords.any { petData.contains(it) }) return "Kedi"
        if (kopekKeywords.any { petData.contains(it) }) return "Köpek"
        return "Diğer"
    }

    private fun fetchWeather(city: String, showDialog: Boolean) {
        if (API_KEY.isEmpty()) return

        WeatherClient.api.getWeather(city, API_KEY).enqueue(object : Callback<WeatherResponse> {
            override fun onResponse(call: Call<WeatherResponse>, response: Response<WeatherResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!

                    // İkonu güncelle
                    updateWeatherIcon(data.weather[0].icon)

                    // Eğer tıklanarak açıldıysa kutucuk göster
                    if (showDialog) {
                        showWeatherDialog(data.name, data.main.temp.toInt(), data.weather[0].description.uppercase(), data.main.humidity)
                    }
                }
            }
            override fun onFailure(call: Call<WeatherResponse>, t: Throwable) {
                // Hata yönetimi
            }
        })
    }

    private fun updateWeatherIcon(iconCode: String) {
        val iconRes = when {
            iconCode == "01d" || iconCode == "01n" -> R.drawable.ic_gunesli
            iconCode.startsWith("09") || iconCode.startsWith("10") -> R.drawable.ic_yagmurlu
            iconCode.startsWith("13") -> R.drawable.ic_karli
            iconCode.startsWith("02") || iconCode.startsWith("03") || iconCode.startsWith("04") -> R.drawable.ic_bulutlu
            else -> R.drawable.ic_gunesli
        }
        ivWeather.setImageResource(iconRes)
    }

    private fun showWeatherDialog(city: String, temp: Int, desc: String, humidity: Int) {
        AlertDialog.Builder(this)
            .setTitle("🌤 $city")
            .setMessage("$temp°C - $desc\nNem: %$humidity")
            .setPositiveButton("Tamam", null)
            .show()
    }
}