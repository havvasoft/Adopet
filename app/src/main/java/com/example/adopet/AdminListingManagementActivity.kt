package com.example.adopet

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class AdminListingManagementActivity : AppCompatActivity() {

    private val activeListings = ArrayList<PetModel>()
    private lateinit var adapter: AdminListingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_listing_management)

        // --- DEMO VERİLERİ (10 Adet Gerçekçi Veri) ---
        // Backend/API gelince burası değişecek, yapı aynı kalacak.
        activeListings.add(PetModel("Limon", "İzmir - Alsancak", "Çok oyuncu.", "Dişi", "Sarı Tekir", "3 Aylık", R.drawable.img_limon, 38.4410, 27.1418))
        activeListings.add(PetModel("Gölge", "İstanbul - Kadıköy", "Siyah asil bir kedi.", "Erkek", "Bombay", "1 Yaş", R.drawable.img_golge, 40.9856, 29.0436))
        activeListings.add(PetModel("Karabaş", "Sivas - Merkez", "Bahçe korur.", "Erkek", "Kangal", "2 Yaş", R.drawable.img_karabas, 39.7487, 37.0177))
        activeListings.add(PetModel("Mia", "Ankara - Çankaya", "Ev kedisi.", "Dişi", "Calico", "6 Aylık", R.drawable.img_mia, 39.9079, 32.8428))
        activeListings.add(PetModel("Pati", "Bursa - Nilüfer", "Yuva arıyor.", "Erkek", "Tekir", "2 Yaş", R.drawable.img_pati, 40.2317, 28.8744))
        activeListings.add(PetModel("Şans", "Antalya - Muratpaşa", "Mutlu.", "Dişi", "Melez", "5 Aylık", R.drawable.img_sans, 36.8848, 30.7040))
        activeListings.add(PetModel("Bıcır", "Eskişehir - Merkez", "Serbest uçmayı sever.", "Erkek", "Muhabbet Kuşu", "1 Yaş", R.drawable.img_bicir, 39.7766, 30.5206))
        activeListings.add(PetModel("Zeytin", "İstanbul - Beşiktaş", "Simsiyah.", "Dişi", "British Short", "2 Yaş", R.drawable.img_zeytin, 41.0436, 29.0068))
        activeListings.add(PetModel("Coco", "Muğla - Fethiye", "Denizi sever.", "Dişi", "Golden", "3 Yaş", R.drawable.img_coco, 36.6214, 29.1171))
        activeListings.add(PetModel("Duman", "Trabzon - Ortahisar", "Gri tüylü, uykucu.", "Erkek", "Chartreux", "4 Yaş", R.drawable.img_duman, 41.0028, 39.7208))

        // RecyclerView Kurulumu
        val rv = findViewById<RecyclerView>(R.id.rvAdminListings)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = AdminListingAdapter(activeListings)
        rv.adapter = adapter

        // --- EKLENEN 1: YENİ İLAN EKLE BUTONU ---
        findViewById<View>(R.id.btnAddListing).setOnClickListener {
            val intent = Intent(this, AddListingActivity::class.java)
            intent.putExtra("IS_EDIT_MODE", false) // Yeni ekleme modu
            startActivity(intent)
        }

        // Geri Butonu
        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
    }

    // --- ADAPTER SINIFI ---
    inner class AdminListingAdapter(private val list: ArrayList<PetModel>) : RecyclerView.Adapter<AdminListingAdapter.Holder>() {

        inner class Holder(v: View) : RecyclerView.ViewHolder(v) {
            val img: ImageView = v.findViewById(R.id.imgPetThumb)
            val name: TextView = v.findViewById(R.id.tvPetName)
            val details: TextView = v.findViewById(R.id.tvPetDetails)

            // Butonlar
            val btnEdit: ImageView = v.findViewById(R.id.btnEditListing)
            val btnAdopted: ImageView = v.findViewById(R.id.btnAdopted) // --- EKLENEN 2: Sahiplendirildi Butonu
            val btnDelete: ImageView = v.findViewById(R.id.btnDeleteListing)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            return Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_admin_listing, parent, false))
        }

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val pet = list[position]

            holder.name.text = pet.name
            holder.details.text = "${pet.breed} • ${pet.age} • ${pet.location}"
            holder.img.setImageResource(pet.imageRes)

            // 1. DÜZENLEME (Tüm verileri gönderiyoruz)
            holder.btnEdit.setOnClickListener {
                val intent = Intent(this@AdminListingManagementActivity, AddListingActivity::class.java)
                intent.putExtra("IS_EDIT_MODE", true)

                // Detayları paketle
                intent.putExtra("PET_NAME", pet.name)
                intent.putExtra("PET_DESC", pet.desc)
                intent.putExtra("PET_BREED", pet.breed)
                intent.putExtra("PET_AGE", pet.age)

                startActivity(intent)
            }

            // 2. SAHİPLENDİRİLDİ (X Butonu)
            holder.btnAdopted.setOnClickListener {
                AlertDialog.Builder(this@AdminListingManagementActivity)
                    .setTitle("Sahiplendirildi İşaretle")
                    .setMessage("${pet.name} sahiplendirildi mi? Yayından kaldırılacaktır.")
                    .setPositiveButton("Evet") { _, _ ->
                        list.removeAt(position)
                        notifyItemRemoved(position)
                        notifyItemRangeChanged(position, list.size)
                        Toast.makeText(this@AdminListingManagementActivity, "Tebrikler! ${pet.name} yuvasını buldu. 🏠", Toast.LENGTH_LONG).show()
                    }
                    .setNegativeButton("İptal", null)
                    .show()
            }

            // 3. TAMAMEN SİLME
            holder.btnDelete.setOnClickListener {
                AlertDialog.Builder(this@AdminListingManagementActivity)
                    .setTitle("İlanı Sil")
                    .setMessage("${pet.name} ilanını silmek istediğinize emin misiniz?")
                    .setPositiveButton("Sil") { _, _ ->
                        list.removeAt(position)
                        notifyItemRemoved(position)
                        notifyItemRangeChanged(position, list.size)
                        Toast.makeText(this@AdminListingManagementActivity, "İlan silindi.", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("İptal", null)
                    .show()
            }
        }

        override fun getItemCount() = list.size
    }
}