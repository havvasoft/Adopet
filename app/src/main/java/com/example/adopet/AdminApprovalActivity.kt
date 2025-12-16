package com.example.adopet

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton // Tasarım için önemli

class AdminApprovalsActivity : AppCompatActivity() {

    private val pendingList = ArrayList<ApprovalModel>()
    private val historyList = ArrayList<ApprovalModel>()

    private var isShowingHistory = false
    private lateinit var adapter: ApprovalAdapter

    private lateinit var btnPending: MaterialButton
    private lateinit var btnHistory: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_approvals)

        pendingList.add(ApprovalModel("Limon", "Ahmet Yılmaz", R.drawable.img_limon, 0))
        pendingList.add(ApprovalModel("Gölge", "Ayşe Demir", R.drawable.img_golge, 0))
        pendingList.add(ApprovalModel("Karabaş", "Mehmet Kaya", R.drawable.img_karabas, 0))

        historyList.add(ApprovalModel("Maviş", "Fatma Çelik", R.drawable.img_bicir, 1)) // Onaylandı
        historyList.add(ApprovalModel("Fıstık", "Ali Veli", R.drawable.img_pati, 2))   // Reddedildi

        val rv = findViewById<RecyclerView>(R.id.rvApprovals)
        rv.layoutManager = LinearLayoutManager(this)

        adapter = ApprovalAdapter(pendingList)
        rv.adapter = adapter

        btnPending = findViewById(R.id.tabPending)
        btnHistory = findViewById(R.id.tabHistory)

        btnPending.setOnClickListener {
            updateTabs(isHistory = false)
            adapter.updateData(pendingList)
        }

        btnHistory.setOnClickListener {
            updateTabs(isHistory = true)
            adapter.updateData(historyList)
        }

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
    }

    private fun updateTabs(isHistory: Boolean) {
        isShowingHistory = isHistory
        if (isHistory) {
            btnHistory.setBackgroundColor(Color.parseColor("#FF9800"))
            btnHistory.setTextColor(Color.WHITE)

            btnPending.setBackgroundColor(Color.parseColor("#E0E0E0"))
            btnPending.setTextColor(Color.BLACK)
        } else {
            btnPending.setBackgroundColor(Color.parseColor("#FF9800"))
            btnPending.setTextColor(Color.WHITE)

            btnHistory.setBackgroundColor(Color.parseColor("#E0E0E0"))
            btnHistory.setTextColor(Color.BLACK)
        }
    }

    inner class ApprovalAdapter(private var list: ArrayList<ApprovalModel>) : RecyclerView.Adapter<ApprovalAdapter.Holder>() {

        fun updateData(newList: ArrayList<ApprovalModel>) {
            list = newList
            notifyDataSetChanged()
        }

        inner class Holder(v: View) : RecyclerView.ViewHolder(v) {
            val imgPet: ImageView = v.findViewById(R.id.imgApprovalPet)
            val txtInfo: TextView = v.findViewById(R.id.tvApprovalInfo)
            val txtApplicant: TextView = v.findViewById(R.id.tvApplicantName)
            val txtStatus: TextView = v.findViewById(R.id.tvStatusResult)

            val btnApprove: ImageView = v.findViewById(R.id.btnApprove)
            val btnReject: ImageView = v.findViewById(R.id.btnReject)
            val layoutActions: View = v.findViewById(R.id.layoutActions)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            return Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_admin_approval, parent, false))
        }

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val item = list[position]

            holder.txtInfo.text = "${item.petName} için Başvuru"
            holder.txtApplicant.text = "Başvuran: ${item.applicantName}"

            try {
                holder.imgPet.setImageResource(item.imageRes)
            } catch (e: Exception) {
                holder.imgPet.setImageResource(R.drawable.logo_adopet)
            }

            if (isShowingHistory) {
                holder.layoutActions.visibility = View.GONE
                holder.txtStatus.visibility = View.VISIBLE

                if (item.status == 1) {
                    holder.txtStatus.text = "ONAYLANDI"
                    holder.txtStatus.setTextColor(Color.parseColor("#4CAF50"))
                    holder.txtStatus.text = "REDDEDİLDİ"
                    holder.txtStatus.setTextColor(Color.parseColor("#F44336"))
                }
            } else {
                holder.layoutActions.visibility = View.VISIBLE
                holder.txtStatus.visibility = View.GONE
            }

            holder.btnApprove.setOnClickListener {
                Toast.makeText(this@AdminApprovalsActivity, "${item.applicantName} başvurusu ONAYLANDI ✅", Toast.LENGTH_SHORT).show()

                // Listeden sil ve geçmişe at
                list.removeAt(position)
                notifyItemRemoved(position)
                notifyItemRangeChanged(position, list.size)

                item.status = 1 // Onaylandı yap
                historyList.add(0, item) // Geçmişin en başına ekle
            }

            holder.btnReject.setOnClickListener {
                Toast.makeText(this@AdminApprovalsActivity, "Başvuru REDDEDİLDİ ❌", Toast.LENGTH_SHORT).show()

                list.removeAt(position)
                notifyItemRemoved(position)
                notifyItemRangeChanged(position, list.size)

                item.status = 2 // Reddedildi yap
                historyList.add(0, item)
            }
        }

        override fun getItemCount() = list.size
    }
}