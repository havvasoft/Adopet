data class UserModel(
    var name: String,
    var email: String,
    val imageRes: Int,
    var isFrozen: Boolean = false
)