package com.example.adopet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ChatDetailActivity : AppCompatActivity() {

    private val messageList = ArrayList<ChatMessage>()
    private lateinit var adapter: DetailChatAdapter
    private lateinit var rvChat: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat_detail)

        // 1. Gelen İsim ve Resmi Al
        val chatName = intent.getStringExtra("chatName") ?: "Kullanıcı"
        findViewById<TextView>(R.id.tvHeaderTitle).text = chatName
        findViewById<ImageButton>(R.id.btnBackChat).setOnClickListener { finish() }

        // 2. RecyclerView Kurulumu
        rvChat = findViewById(R.id.rvDetailChat)
        val etMessage = findViewById<EditText>(R.id.etChatMessage)
        val btnSend = findViewById<ImageButton>(R.id.btnChatSend)

        // Adapter'ı bağla
        adapter = DetailChatAdapter(messageList)
        // StackFromEnd = true yaptık ki mesajlar alttan başlasın (WhatsApp gibi)
        val layoutManager = LinearLayoutManager(this)
        layoutManager.stackFromEnd = true
        rvChat.layoutManager = layoutManager
        rvChat.adapter = adapter

        // İlk örnek mesajlar
        addMessage("Merhaba! İlanla ilgileniyorum.", false)
        addMessage("Tabii, buyurun.", true)

        // Gönder Butonu
        btnSend.setOnClickListener {
            val text = etMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                addMessage(text, true) // Bizim mesajımız (Sağda)
                etMessage.setText("")

                // Otomatik cevap simülasyonu
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    addMessage("Şu an müsait değilim, sonra yazacağım.", false)
                }, 1500)
            }
        }
    }

    private fun addMessage(text: String, isSentByMe: Boolean) {
        messageList.add(ChatMessage(text, isSentByMe))
        adapter.notifyItemInserted(messageList.size - 1)
        rvChat.scrollToPosition(messageList.size - 1)
    }

    // --- BASİTLEŞTİRİLMİŞ ADAPTER ---
    inner class DetailChatAdapter(private val list: ArrayList<ChatMessage>) : RecyclerView.Adapter<DetailChatAdapter.Holder>() {

        inner class Holder(v: View) : RecyclerView.ViewHolder(v) {
            val tvOther: TextView = v.findViewById(R.id.tvMessageOther)
            val tvMe: TextView = v.findViewById(R.id.tvMessageMe)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            // Tek bir tasarım dosyasını kullanıyoruz
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_bubble, parent, false)
            return Holder(view)
        }

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val msg = list[position]

            if (msg.isSentByMe) {
                // BENİM MESAJIM: Sağdakini göster, soldakini gizle
                holder.tvMe.visibility = View.VISIBLE
                holder.tvOther.visibility = View.GONE
                holder.tvMe.text = msg.message
            } else {
                // ONUN MESAJI: Soldakini göster, sağdakini gizle
                holder.tvOther.visibility = View.VISIBLE
                holder.tvMe.visibility = View.GONE
                holder.tvOther.text = msg.message
            }
        }

        override fun getItemCount() = list.size
    }
}