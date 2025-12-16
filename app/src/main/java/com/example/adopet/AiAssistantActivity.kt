package com.example.adopet

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.util.Locale

class AiAssistantActivity : AppCompatActivity() {

    // ... (Veri Modelleri ve Değişkenler aynı kalıyor) ...
    data class Message(val text: String, val isUser: Boolean)
    private val messageList = ArrayList<Message>()
    private lateinit var adapter: ChatAdapter
    private lateinit var rvChat: RecyclerView
    private lateinit var etMessage: EditText
    private lateinit var layoutSelection: LinearLayout
    private lateinit var layoutChatInterface: androidx.constraintlayout.widget.ConstraintLayout
    private val allPets = ArrayList<PetModel>()
    private val userPreferences = mutableMapOf<String, String>()
    private var conversationState: Int = 0
    private var lastSuggestedPet: PetModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ai_assistant)

        loadPetData()

        layoutSelection = findViewById(R.id.layoutSelection)
        layoutChatInterface = findViewById(R.id.layoutChatInterface)
        rvChat = findViewById(R.id.rvChat)
        etMessage = findViewById(R.id.etMessage)
        val btnSend = findViewById<ImageButton>(R.id.btnSend)
        val btnBackHeader = findViewById<ImageButton>(R.id.btnBackHeader)
        val cardAdvice = findViewById<CardView>(R.id.cardOptionAdvice)
        val cardAdopt = findViewById<CardView>(R.id.cardOptionAdopt)

        adapter = ChatAdapter(messageList)
        rvChat.layoutManager = LinearLayoutManager(this)
        rvChat.adapter = adapter

        cardAdvice.setOnClickListener { openChatMode(isAdvice = true) }
        cardAdopt.setOnClickListener { openChatMode(isAdvice = false) }

        // --- ÜST GERİ BUTONU ---
        btnBackHeader.setOnClickListener {
            if (layoutChatInterface.visibility == View.VISIBLE) {
                showSelectionMenu()
            } else {
                startActivity(Intent(this, MainActivity::class.java))
                // DÜZELTME: Kayarak geçiş
                overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
                finish()
            }
        }

        btnSend.setOnClickListener {
            val userText = etMessage.text.toString().trim()
            if (userText.isNotEmpty()) {
                addUserMessage(userText)
                etMessage.setText("")
                Handler(Looper.getMainLooper()).postDelayed({
                    controlConversationFlow(userText)
                }, 800)
            }
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        bottomNav.selectedItemId = R.id.nav_ai
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    // BURASI AYNI KALIYOR (Kayarak geri dönme hissi)
                    overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
                    finish()
                    true
                }
                R.id.nav_favorites -> {
                    startActivity(Intent(this, FavoritesActivity::class.java))
                    // YENİ: Yumuşak geçiş
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    finish()
                    true
                }
                R.id.nav_ai -> true
                R.id.nav_inbox -> {
                    startActivity(Intent(this, InboxActivity::class.java))
                    // YENİ: Yumuşak geçiş
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    finish()
                    true
                }
                else -> false
            }
        }

        // --- FİZİKSEL GERİ TUŞU YÖNETİMİ ---
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (::layoutChatInterface.isInitialized && layoutChatInterface.visibility == View.VISIBLE) {
                    showSelectionMenu()
                } else {
                    finish()
                    // DÜZELTME: Telefonun geri tuşuna basınca da kayarak çıksın
                    overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
                }
            }
        })
    }

    // ... (Diğer fonksiyonlar: openChatMode, showSelectionMenu, controlConversationFlow vb. AYNEN KALIYOR) ...

    private fun openChatMode(isAdvice: Boolean) {
        layoutSelection.visibility = View.GONE
        layoutChatInterface.visibility = View.VISIBLE
        messageList.clear()
        adapter.notifyDataSetChanged()
        if (isAdvice) {
            conversationState = 5
            addBotMessage("Evcil hayvanınla ilgili konuşmak için hazırım. 🩺\nTüy dökme, mama, aşı veya davranış sorunları hakkında yazabilirsin.")
        } else {
            conversationState = 1
            userPreferences.clear()
            addBotMessage("Harika! Sana en uygun dostu bulalım. 🐶🐱\nNasıl bir hayvan arıyorsun? (Tür, yaş, şehir vb.)")
            controlConversationFlow("")
        }
    }

    private fun showSelectionMenu() {
        layoutChatInterface.visibility = View.GONE
        layoutSelection.visibility = View.VISIBLE
        conversationState = 0
    }

    // (Aşağıdaki controlConversationFlow, processAdviceMode, extractKeywords, performSearchAndReply, loadPetData, ChatAdapter kodları öncekiyle birebir aynıdır, buraya tekrar yapıştırıp kalabalık etmiyorum.)
    // Eğer o kısımları da istersen söyle, hepsini tek parça vereyim.
    private fun controlConversationFlow(text: String) {
        val lowerText = text.lowercase(Locale.getDefault())

        if (conversationState == 5) {
            processAdviceMode(lowerText)
            return
        }
        if (conversationState >= 4) {
            processInputAfterSearch(text)
            return
        }

        // Sahiplenme Akışı (State 1..3)
        if (conversationState in 1..3) {
            extractKeywords(lowerText)
            when (conversationState) {
                1 -> {
                    if (!userPreferences.containsKey("type")) {
                        addBotMessage("Hangi tür bir dost arıyorsun? Kedi, Köpek veya Kuş?")
                    } else {
                        conversationState = 2
                        controlConversationFlow("")
                    }
                }
                2 -> {
                    if (!userPreferences.containsKey("age")) {
                        addBotMessage("Yaşı nasıl olsun? Yavru mu, yetişkin mi?")
                    } else {
                        conversationState = 3
                        controlConversationFlow("")
                    }
                }
                3 -> {
                    if (!userPreferences.containsKey("location")) {
                        addBotMessage("Hangi şehirde yaşıyorsun? (İstanbul, İzmir, Ankara...)")
                    } else {
                        conversationState = 4
                        performSearchAndReply()
                    }
                }
            }
        }
    }

    private fun processAdviceMode(text: String) {
        if (text.contains("tüy")) {
            addBotMessage("Tüy dökme için Omega-3 takviyesi ve düzenli tarama öneririm.")
        } else if (text.contains("mama")) {
            addBotMessage("Mama seçerken protein oranına dikkat etmelisin. Marka önerisi veterinerin verebilir.")
        } else if (text.contains("aşı")) {
            addBotMessage("Yavruyken iç-dış parazit ve karma aşılar çok önemlidir.")
        } else {
            addBotMessage("Anlaşıldı. Bu konuda daha detaylı bilgi için veterinerine danışman en doğrusu olur. Başka sorun var mı?")
        }
    }

    private fun extractKeywords(text: String) {
        if (text.contains("kedi")) userPreferences["type"] = "kedi"
        if (text.contains("köpek")) userPreferences["type"] = "köpek"
        if (text.contains("kuş")) userPreferences["type"] = "kuş"
        if (text.contains("yavru")) userPreferences["age"] = "yavru"
        if (text.contains("yetişkin")) userPreferences["age"] = "yetişkin"

        val cities = listOf("istanbul", "ankara", "izmir", "bursa", "adana")
        cities.forEach { if (text.contains(it)) userPreferences["location"] = it }
    }

    private fun performSearchAndReply() {
        val filteredPets = allPets.filter { pet ->
            val fullData = "${pet.name} ${pet.breed} ${pet.location} ${pet.age}".lowercase()
            val typeM = userPreferences["type"]?.let { fullData.contains(it) } ?: true
            val locM = userPreferences["location"]?.let { fullData.contains(it) } ?: true
            typeM && locM
        }

        if (filteredPets.isNotEmpty()) {
            val bestMatch = filteredPets.random()
            lastSuggestedPet = bestMatch
            addBotMessage("Buldum! ${bestMatch.location} konumunda **${bestMatch.name}** senin için harika.\nDetaylarına bakmak ister misin? (Evet/Hayır)")
        } else {
            addBotMessage("Maalesef uygun kriterde bir dost bulamadım. 😔\nFiltreleri sıfırlayıp tekrar denemek ister misin?")
        }
    }

    private fun processInputAfterSearch(text: String) {
        if (text.lowercase().contains("evet") && lastSuggestedPet != null) {
            addBotMessage("Detayları açıyorum...")
            Handler(Looper.getMainLooper()).postDelayed({
                val intent = Intent(this, DetailActivity::class.java)
                intent.putExtra("PET_OBJECT", lastSuggestedPet)
                startActivity(intent)
            }, 1000)
        } else {
            addBotMessage("Peki, menüye dönmek istersen geri tuşuna basabilirsin.")
        }
    }

    private fun addBotMessage(text: String) {
        messageList.add(Message(text, false))
        adapter.notifyItemInserted(messageList.size - 1)
        rvChat.scrollToPosition(messageList.size - 1)
    }

    private fun addUserMessage(text: String) {
        messageList.add(Message(text, true))
        adapter.notifyItemInserted(messageList.size - 1)
        rvChat.scrollToPosition(messageList.size - 1)
    }

    private fun loadPetData() {
        allPets.add(PetModel("Limon", "İzmir", "Açıklama", "Dişi", "Tekir", "3 Aylık", R.drawable.logo_adopet, 38.44, 27.14))
    }

    inner class ChatAdapter(private val list: ArrayList<Message>) : RecyclerView.Adapter<ChatAdapter.ChatHolder>() {
        inner class ChatHolder(v: View) : RecyclerView.ViewHolder(v) {
            val layoutBot: LinearLayout = v.findViewById(R.id.layoutBot)
            val layoutUser: LinearLayout = v.findViewById(R.id.layoutUser)
            val tvBot: TextView = v.findViewById(R.id.tvBotMessage)
            val tvUser: TextView = v.findViewById(R.id.tvUserMessage)
        }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_message, parent, false)
            return ChatHolder(view)
        }
        override fun onBindViewHolder(holder: ChatHolder, position: Int) {
            val msg = list[position]
            if (msg.isUser) {
                holder.layoutBot.visibility = View.GONE
                holder.layoutUser.visibility = View.VISIBLE
                holder.tvUser.text = msg.text
                holder.tvUser.setBackgroundResource(R.drawable.bg_message_user)
            } else {
                holder.layoutBot.visibility = View.VISIBLE
                holder.layoutUser.visibility = View.GONE
                holder.tvBot.text = msg.text
                holder.tvBot.setBackgroundResource(R.drawable.bg_message_bot)
            }
        }
        override fun getItemCount() = list.size
    }
}