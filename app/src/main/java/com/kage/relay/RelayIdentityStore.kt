import android.content.Context
import java.security.SecureRandom

data class FriendEntry(
    val id: String,
    val label: String
)

class RelayIdentityStore(context: Context) {
    private val prefs = context.getSharedPreferences("kage_relay_prefs", Context.MODE_PRIVATE)
    private val rng = SecureRandom()

    fun getOrCreateSelfId(): String {
        val existing = prefs.getString(KEY_SELF_ID, null)
        if (!existing.isNullOrBlank()) return existing
        return regenerateSelfId()
    }

    fun regenerateSelfId(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val body = buildString(16) {
            repeat(16) { append(alphabet[rng.nextInt(alphabet.length)]) }
        }
        val newId = "KR-$body"
        prefs.edit().putString(KEY_SELF_ID, newId).apply()
        return newId
    }

    fun getFriends(): List<FriendEntry> {
        val raw = prefs.getStringSet(KEY_FRIENDS, emptySet()).orEmpty()
        return raw.mapNotNull { line ->
            val parts = line.split("|", limit = 2)
            if (parts.size == 2 && parts[0].isNotBlank()) FriendEntry(parts[0], parts[1]) else null
        }.sortedBy { it.label }
    }

    /**
     * 既存IDを上書きせず追加する。
     * 戻り値: "added" | "duplicate" | "self" | "invalid"
     */
    fun addFriend(rawId: String, labelInput: String = ""): String {
        val peerId = rawId.trim().uppercase()
        if (!peerId.matches(Regex("^KR-[A-Z0-9]{8,32}$"))) return "invalid"
        if (peerId == getOrCreateSelfId()) return "self"

        val current = getFriends()
        if (current.any { it.id == peerId }) return "duplicate"

        val label = labelInput.trim().ifEmpty { "Friend-${peerId.takeLast(4)}" }
        val updated = prefs.getStringSet(KEY_FRIENDS, emptySet()).orEmpty().toMutableSet()
        updated.add("$peerId|$label")
        prefs.edit().putStringSet(KEY_FRIENDS, updated).apply()
        return "added"
    }

    companion object {
        private const val KEY_SELF_ID = "self_box_id"
        private const val KEY_FRIENDS = "friends_set"
    }
}
