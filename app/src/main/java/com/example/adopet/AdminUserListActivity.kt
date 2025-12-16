package com.example.adopet

import UserModel
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class AdminUserListActivity : AppCompatActivity() {

    // Kullanıcı Listesi
    private val userList = ArrayList<UserModel>()
    private lateinit var adapter: UserAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_user_list)

        // 1. DEMO VERİLER (Mesajlardaki fotoları kullandık)
        userList.add(UserModel("Ahmet Yılmaz", "ahmet@gmail.com", R.drawable.img_karabas))
        userList.add(UserModel("Ayşe Demir", "ayse@hotmail.com", R.drawable.img_mia))
        userList.add(UserModel("Mehmet Kaya", "mehmet@yahoo.com", R.drawable.img_golge))
        userList.add(UserModel("Fatma Çelik", "fatma@outlook.com", R.drawable.img_limon))
        userList.add(UserModel("Ali Veli", "ali@gmail.com", R.drawable.img_pati))
        userList.add(UserModel("Zeynep Su", "zeynep@yandex.com", R.drawable.img_sans))
        userList.add(UserModel("Caner Erkin", "caner@gs.com", R.drawable.img_zeytin))

        // 2. RECYCLERVIEW KURULUMU
        val rv = findViewById<RecyclerView>(R.id.rvUserList)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = UserAdapter(userList)
        rv.adapter = adapter

        // 3. GERİ BUTONU
        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
    }

    // --- ADAPTER SINIFI ---
    inner class UserAdapter(private val list: ArrayList<UserModel>) : RecyclerView.Adapter<UserAdapter.Holder>() {

        inner class Holder(v: View) : RecyclerView.ViewHolder(v) {
            val imgProfile: ImageView = v.findViewById(R.id.imgUserIcon)
            val name: TextView = v.findViewById(R.id.tvUserName)
            val email: TextView = v.findViewById(R.id.tvUserEmail)

            // İşlem Butonları
            val btnEdit: ImageView = v.findViewById(R.id.btnEditUser)
            val btnFreeze: ImageView = v.findViewById(R.id.btnFreezeUser)
            val btnDelete: ImageView = v.findViewById(R.id.btnDeleteUser)

            // Tüm satır (Dondurunca rengini değiştirmek için)
            val rootLayout: View = v.findViewById(R.id.rootLayout)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            return Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_admin_user, parent, false))
        }

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val user = list[position]

            holder.name.text = user.name
            holder.email.text = user.email
            holder.imgProfile.setImageResource(user.imageRes)

            // Dondurulmuş kullanıcı kontrolü (Görseli soluklaştır)
            if (user.isFrozen) {
                holder.rootLayout.alpha = 0.5f // Yarı saydam yap
                holder.name.text = "${user.name} (DONDURULDU)"
            } else {
                holder.rootLayout.alpha = 1.0f // Normal
            }

            // --- 1. DÜZENLEME (EDIT) ---
            holder.btnEdit.setOnClickListener {
                showEditDialog(position, user)
            }

            // --- 2. DONDURMA (FREEZE) ---
            holder.btnFreeze.setOnClickListener {
                if (user.isFrozen) {
                    // Zaten donuksa aç
                    user.isFrozen = false
                    Toast.makeText(this@AdminUserListActivity, "Hesap tekrar aktif edildi.", Toast.LENGTH_SHORT).show()
                } else {
                    // Aktifse dondur
                    user.isFrozen = true
                    Toast.makeText(this@AdminUserListActivity, "Hesap donduruldu!", Toast.LENGTH_SHORT).show()
                }
                notifyItemChanged(position) // Görüntüyü yenile
            }

            // --- 3. SİLME (DELETE) ---
            holder.btnDelete.setOnClickListener {
                AlertDialog.Builder(this@AdminUserListActivity)
                    .setTitle("Kullanıcıyı Sil")
                    .setMessage("${user.name} kullanıcısını silmek istediğinize emin misiniz?")
                    .setPositiveButton("Evet, Sil") { _, _ ->
                        list.removeAt(position)
                        notifyItemRemoved(position)
                        notifyItemRangeChanged(position, list.size)
                        Toast.makeText(this@AdminUserListActivity, "Kullanıcı silindi.", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("İptal", null)
                    .show()
            }
        }

        override fun getItemCount() = list.size

        // Düzenleme Penceresi
        private fun showEditDialog(position: Int, user: UserModel) {
            val builder = AlertDialog.Builder(this@AdminUserListActivity)
            builder.setTitle("Kullanıcı Düzenle")

            // Layout oluştur
            val layout = android.widget.LinearLayout(this@AdminUserListActivity)
            layout.orientation = android.widget.LinearLayout.VERTICAL
            layout.setPadding(60, 40, 60, 10)

            val inputName = EditText(this@AdminUserListActivity)
            inputName.hint = "Ad Soyad"
            inputName.setText(user.name)
            layout.addView(inputName)

            val inputEmail = EditText(this@AdminUserListActivity)
            inputEmail.hint = "E-Posta"
            inputEmail.inputType = android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            inputEmail.setText(user.email)
            layout.addView(inputEmail)

            builder.setView(layout)

            builder.setPositiveButton("Kaydet") { _, _ ->
                user.name = inputName.text.toString()
                user.email = inputEmail.text.toString()
                notifyItemChanged(position) // Listeyi güncelle
                Toast.makeText(this@AdminUserListActivity, "Bilgiler güncellendi.", Toast.LENGTH_SHORT).show()
            }
            builder.setNegativeButton("İptal", null)
            builder.show()
        }
    }
}