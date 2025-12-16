data class UserModel(
    var name: String,
    var email: String,
    val imageRes: Int,   // Profil Fotosu
    var isFrozen: Boolean = false // Dondurulmuş mu?
)