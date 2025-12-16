package com.example.adopet

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChatAdapter(private val chatList: MutableList<ChatMessage>) : // Her türlü listeyi kabul eder
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    // İki tip görünümümüz var
    private val VIEW_TYPE_SENT = 1
    private val VIEW_TYPE_RECEIVED = 2

    // Hangi tasarımı kullanacağımıza karar veren fonksiyon
    override fun getItemViewType(position: Int): Int {
        return if (chatList[position].isSentByMe) {
            VIEW_TYPE_SENT
        } else {
            VIEW_TYPE_RECEIVED
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        if (viewType == VIEW_TYPE_SENT) {
            // Sağdaki tasarımı yükle
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_right, parent, false)
            return SentViewHolder(view)
        } else {
            // Soldaki tasarımı yükle
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_left, parent, false)
            return ReceivedViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val currentMessage = chatList[position]

        if (holder.javaClass == SentViewHolder::class.java) {
            // Eğer benim mesajımsa
            val viewHolder = holder as SentViewHolder
            viewHolder.sentMessage.text = currentMessage.message
        } else {
            // Eğer karşı tarafsa
            val viewHolder = holder as ReceivedViewHolder
            viewHolder.receivedMessage.text = currentMessage.message
        }
    }

    override fun getItemCount(): Int {
        return chatList.size
    }

    // İki farklı ViewHolder sınıfı
    class SentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val sentMessage: TextView = itemView.findViewById(R.id.tvMessageRight)
    }

    class ReceivedViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val receivedMessage: TextView = itemView.findViewById(R.id.tvMessageLeft)
    }
}