package com.example.adopet

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PetAdapter(private val list: ArrayList<PetModel>) : RecyclerView.Adapter<PetAdapter.Holder>() {

    class Holder(v: View) : RecyclerView.ViewHolder(v) {
        val img: ImageView = v.findViewById(R.id.imgPet)
        val name: TextView = v.findViewById(R.id.tvPetName)
        val location: TextView = v.findViewById(R.id.tvPetLocation)
        val desc: TextView = v.findViewById(R.id.tvPetDesc)
        val chipGender: TextView = v.findViewById(R.id.chipGender)
        val chipBreed: TextView = v.findViewById(R.id.chipBreed)
        val chipAge: TextView = v.findViewById(R.id.chipAge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_pet_card, parent, false)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val pet = list[position]

        holder.name.text = pet.name
        holder.location.text = pet.location
        holder.desc.text = pet.desc
        holder.img.setImageResource(pet.imageRes)

        holder.chipGender.text = pet.gender
        holder.chipBreed.text = pet.breed
        holder.chipAge.text = pet.age

        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, DetailActivity::class.java)

            intent.putExtra("isim", pet.name)
            intent.putExtra("aciklama", pet.desc)
            intent.putExtra("resim", pet.imageRes)
            intent.putExtra("cinsiyet", pet.gender)
            intent.putExtra("konum", pet.location)
            intent.putExtra("tür", pet.breed)
            intent.putExtra("yaş", pet.age)
            intent.putExtra("lat", pet.lat)
            intent.putExtra("lng", pet.lng)

            context.startActivity(intent)
        }
    }

    override fun getItemCount() = list.size
    fun updateList(newList: ArrayList<PetModel>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}