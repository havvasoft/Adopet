package com.example.adopet

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ChatActivity : AppCompatActivity() {

    private lateinit var chatAdapter: ChatAdapter
    private lateinit var messageList: MutableList<ChatMessage>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        // 1. İsim Al
        val gelenIsim = intent.getStringExtra("kisi_adi")
        findViewById<TextView>(R.id.tvChatTitle).text = gelenIsim ?: "Sohbet"

        // 2. Listeyi Hazırla
        messageList = mutableListOf()
        messageList.add(ChatMessage("Merhaba, ilan duruyor mu?", true))
        messageList.add(ChatMessage("Evet, hala sahiplendirmeyi bekliyoruz.", false))

        // 3. Adapter Kurulumu
        val recyclerView = findViewById<RecyclerView>(R.id.rvChatMessages)
        chatAdapter = ChatAdapter(messageList)
        recyclerView.adapter = chatAdapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        // 4. Mesaj Gönderme
        val etMessageInput = findViewById<EditText>(R.id.etMessageInput)
        val btnSend = findViewById<ImageButton>(R.id.btnSend)

        btnSend.setOnClickListener {
            val messageText = etMessageInput.text.toString()
            if (messageText.isNotEmpty()) {
                val newMessage = ChatMessage(messageText, true)
                messageList.add(newMessage)
                chatAdapter.notifyItemInserted(messageList.size - 1)
                recyclerView.scrollToPosition(messageList.size - 1)
                etMessageInput.text.clear()
            }
        }
    }
}