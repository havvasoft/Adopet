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

        val chatName = intent.getStringExtra("chatName") ?: "Kullanıcı"
        findViewById<TextView>(R.id.tvHeaderTitle).text = chatName
        findViewById<ImageButton>(R.id.btnBackChat).setOnClickListener { finish() }

        rvChat = findViewById(R.id.rvDetailChat)
        val etMessage = findViewById<EditText>(R.id.etChatMessage)
        val btnSend = findViewById<ImageButton>(R.id.btnChatSend)

        adapter = DetailChatAdapter(messageList)
        val layoutManager = LinearLayoutManager(this)
        layoutManager.stackFromEnd = true
        rvChat.layoutManager = layoutManager
        rvChat.adapter = adapter

        addMessage("Merhaba! İlanla ilgileniyorum.", false)
        addMessage("Tabii, buyurun.", true)

        btnSend.setOnClickListener {
            val text = etMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                addMessage(text, true)
                etMessage.setText("")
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

    inner class DetailChatAdapter(private val list: ArrayList<ChatMessage>) : RecyclerView.Adapter<DetailChatAdapter.Holder>() {

        inner class Holder(v: View) : RecyclerView.ViewHolder(v) {
            val tvOther: TextView = v.findViewById(R.id.tvMessageOther)
            val tvMe: TextView = v.findViewById(R.id.tvMessageMe)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_bubble, parent, false)
            return Holder(view)
        }

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val msg = list[position]

            if (msg.isSentByMe) {
                holder.tvMe.visibility = View.VISIBLE
                holder.tvOther.visibility = View.GONE
                holder.tvMe.text = msg.message
            } else {
                holder.tvOther.visibility = View.VISIBLE
                holder.tvMe.visibility = View.GONE
                holder.tvOther.text = msg.message
            }
        }

        override fun getItemCount() = list.size
    }
}