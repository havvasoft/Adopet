package com.example.adopet

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class InboxAdapter(private val chatList: ArrayList<ChatModel>) : RecyclerView.Adapter<InboxAdapter.InboxHolder>() {

    class InboxHolder(v: View) : RecyclerView.ViewHolder(v) {
        val imgProfile: ImageView = v.findViewById(R.id.imgChatProfile)
        val tvName: TextView = v.findViewById(R.id.tvChatName)
        val tvLastMsg: TextView = v.findViewById(R.id.tvLastMessage)
        val tvTime: TextView = v.findViewById(R.id.tvTime)
        val unreadDot: View = v.findViewById(R.id.viewUnread)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InboxHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_inbox_row, parent, false)
        return InboxHolder(view)
    }

    override fun onBindViewHolder(holder: InboxHolder, position: Int) {
        val chat = chatList[position]

        // ARTIK KIRMIZI YANMAZ: Çünkü ChatModel'i güncelledik
        holder.tvName.text = chat.userName
        holder.tvLastMsg.text = chat.lastMessage
        holder.tvTime.text = chat.time
        holder.imgProfile.setImageResource(chat.userImage)

        // --- OKUNMADI / OKUNDU MANTIĞI ---
        if (chat.isNew) {
            holder.unreadDot.visibility = View.VISIBLE
            holder.tvLastMsg.setTypeface(null, Typeface.BOLD)
            holder.tvLastMsg.setTextColor(Color.BLACK)
        } else {
            holder.unreadDot.visibility = View.GONE
            holder.tvLastMsg.setTypeface(null, Typeface.NORMAL)
            holder.tvLastMsg.setTextColor(Color.parseColor("#777777"))
        }

        // ... (Kodun üstü aynı)
        // --- TIKLAMA OLAYI ---
        holder.itemView.setOnClickListener {
            // 1. Okundu yap (Noktayı kaldır)
            if (chat.isNew) {
                chat.isNew = false
                notifyItemChanged(position)
            }

            // 2. Sohbet Sayfasına Git (DÜZELTME BURADA)
            val intent = Intent(holder.itemView.context, ChatDetailActivity::class.java) // ChatDetailActivity Yaptık
            intent.putExtra("chatName", chat.userName)  // 'chatName' olarak gönderdik (Detail activity bunu bekliyor)
            intent.putExtra("chatImage", chat.userImage)
            holder.itemView.context.startActivity(intent)
        }
// ...
    }

    override fun getItemCount() = chatList.size
}