package com.kz11ice.kagerelaychat

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.PrivateKey
import java.security.PublicKey
import java.security.SecureRandom
import java.security.spec.ECGenParameterSpec
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import javax.crypto.Cipher
import javax.crypto.KeyAgreement
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

private val BgDark = Color(0xFF14191F)
private val SurfaceDark = Color(0xFF1E242B)
private val AccentTeal = Color(0xFF38BDF8)
private val BubbleMine = Color(0xFF1E4E68)
private val BubblePeer = Color(0xFF28313B)
private val TextPrimary = Color(0xFFE6EDF3)
private val TextMuted = Color(0xFF9AA7B2)

private const val RELAY_BASE_URL = "https://kage-relay-chat.anonymous-jp1306.workers.dev"
private const val NOTIF_CHANNEL_ID = "prima_msg_high"

private enum class MainTab(val label: String) {
    FRIENDS("友達"),
    TALKS("トークルーム"),
    SETTINGS("設定")
}

private data class FriendItem(
    val id: String,
    val name: String,
    val lastMessage: String,
    val lastTime: String,
    val unread: Int = 0,
    val verifiedQr: Boolean = false
)

private data class PendingRequest(
    val fromId: String,
    val fromName: String,
    val fromPubKey: String,
    val time: String
)

private data class ChatMessage(
    val msgId: String,
    val text: String,
    val isMine: Boolean,
    val time: String,
    val expiresAt: Long = 0L,
    val imageB64: String? = null
)

private data class ParsedPrimaQr(
    val id: String,
    val pubKeyB64: String
)

private val PrimaDarkScheme = darkColorScheme(
    primary = AccentTeal,
    background = BgDark,
    surface = SurfaceDark,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

private const val PREFS_NAME = "kage_relay_mvp15_prefs"
private const val KEY_STATE_JSON = "state_json"
private const val KEY_SELF_ID = "self_box_id_v1"
private const val KEY_AUTH_TOKENS = "friend_auth_tokens_v1"
private const val KEY_SELF_EC_PRIV = "self_ec_priv_v1"
private const val KEY_SELF_EC_PUB = "self_ec_pub_v1"
private const val KEY_PEER_PUBKEYS = "peer_ec_pubkeys_v1"
private const val KEY_SAVE_PHOTOS = "pref_save_photos_v1"
private const val KEY_NOTIF_PREVIEW = "pref_notif_preview_v1"
private const val KEY_DISAPPEARING_ENABLED = "pref_disappearing_enabled_v1"
private const val KEY_DISAPPEARING_TTL_HOURS = "pref_disappearing_ttl_hours_v1"
private const val KEY_SEEN_MSG_IDS = "seen_msg_ids_v1"
private const val KEY_MSG_DEK_META = "msg_dek_meta_v1"

private const val MAX_SEEN_MSG_IDS = 200
private const val MAX_CLOCK_SKEW_MS = 5 * 60 * 1000L
private const val DEFAULT_TTL_HOURS = 24

private val networkExecutor = Executors.newSingleThreadExecutor()
private val mainHandler = Handler(Looper.getMainLooper())

private fun generateMsgId(): String {
    val bytes = ByteArray(8)
    SecureRandom().nextBytes(bytes)
    return bytes.joinToString("") { "%02x".format(it) }
}

private fun computeExpiresAt(enabled: Boolean, ttlHours: Int, nowMs: Long = System.currentTimeMillis()): Long {
    if (!enabled || ttlHours <= 0) return 0L
    return nowMs + ttlHours.toLong() * 60L * 60L * 1000L
}

private fun ttlLabel(hours: Int): String = when (hours) {
    24 -> "24時間"
    168 -> "7日"
    else -> "オフ"
}

private fun registerMessageDek(context: Context, msgId: String, expiresAt: Long) {
    if (msgId.isBlank() || expiresAt <= 0L) return
    val map = loadStringMap(context, KEY_MSG_DEK_META)
    val dekBytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
    val entry = JSONObject().apply {
        put("exp", expiresAt)
        put("dek", Base64.encodeToString(dekBytes, Base64.NO_WRAP))
    }
    map[msgId] = entry.toString()
    saveStringMap(context, KEY_MSG_DEK_META, map)
}

private fun revokeExpiredMessageDeks(context: Context, nowMs: Long = System.currentTimeMillis()): Set<String> {
    val map = loadStringMap(context, KEY_MSG_DEK_META)
    val expiredIds = mutableSetOf<String>()
    val iterator = map.entries.iterator()
    while (iterator.hasNext()) {
        val (msgId, raw) = iterator.next()
        val exp = try { JSONObject(raw).optLong("exp", 0L) } catch (_: Exception) { 0L }
        if (exp > 0L && nowMs >= exp) {
            expiredIds.add(msgId)
            iterator.remove()
        }
    }
    if (expiredIds.isNotEmpty()) {
        saveStringMap(context, KEY_MSG_DEK_META, map)
    }
    return expiredIds
}

private fun buildPacketAad(fromId: String, type: String, msgId: String, ts: Long): ByteArray =
    "$fromId|$type|$msgId|$ts".toByteArray(Charsets.UTF_8)

private fun isTimestampFresh(ts: Long, nowMs: Long = System.currentTimeMillis()): Boolean {
    if (ts <= 0L) return false
    return kotlin.math.abs(nowMs - ts) <= MAX_CLOCK_SKEW_MS
}

private fun loadSeenMsgIds(context: Context): ArrayDeque<String> {
    val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_SEEN_MSG_IDS, null) ?: return ArrayDeque()
    return try {
        val arr = JSONArray(raw)
        val q = ArrayDeque<String>(arr.length())
        for (i in 0 until arr.length()) {
            val id = arr.optString(i, "")
            if (id.isNotBlank()) q.addLast(id)
        }
        q
    } catch (_: Exception) {
        ArrayDeque()
    }
}

private fun saveSeenMsgIds(context: Context, seenIds: ArrayDeque<String>) {
    val arr = JSONArray()
    seenIds.forEach { arr.put(it) }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_SEEN_MSG_IDS, arr.toString())
        .apply()
}

private fun markMsgIdSeenIfNew(
    context: Context,
    seenIds: ArrayDeque<String>,
    msgId: String
): Boolean {
    if (msgId.isBlank() || seenIds.contains(msgId)) return false
    seenIds.addLast(msgId)
    while (seenIds.size > MAX_SEEN_MSG_IDS) {
        seenIds.removeFirst()
    }
    saveSeenMsgIds(context, seenIds)
    return true
}

private fun buildPrimaQrPayload(selfId: String, pubKeyB64: String): String =
    "PRIMA:1:$selfId:$pubKeyB64"

private fun normalizeEcPublicKeyBytes(pubKeyB64: String): ByteArray? {
    return try {
        val decoded = Base64.decode(pubKeyB64.trim(), Base64.NO_WRAP)
        val pub = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(decoded))
        pub.encoded
    } catch (_: Exception) {
        null
    }
}

private fun computeSafetyNumber(selfPubB64: String, peerPubB64: String?): String {
    if (peerPubB64.isNullOrBlank()) return "未交換"
    val selfBytes = normalizeEcPublicKeyBytes(selfPubB64) ?: return "鍵不正"
    val peerBytes = normalizeEcPublicKeyBytes(peerPubB64) ?: return "鍵不正"
    val pair = listOf(selfBytes, peerBytes).sortedWith { a, b ->
        val minLen = minOf(a.size, b.size)
        var cmp = 0
        for (i in 0 until minLen) {
            val ua = a[i].toInt() and 0xFF
            val ub = b[i].toInt() and 0xFF
            if (ua != ub) {
                cmp = ua.compareTo(ub)
                break
            }
        }
        if (cmp == 0) a.size.compareTo(b.size) else cmp
    }
    val digest = MessageDigest.getInstance("SHA-256").apply {
        update(pair[0])
        update(pair[1])
    }.digest()
    val hex = digest.take(8).joinToString("") { "%02X".format(it) }
    return hex.chunked(4).joinToString("-")
}

private fun isKeyPinnedAndValid(
    peerPubKeys: Map<String, String>,
    peerId: String,
    candidatePubB64: String
): Boolean {
    if (normalizeEcPublicKeyBytes(candidatePubB64) == null) return false
    val existing = peerPubKeys[peerId]
    if (existing.isNullOrBlank()) return true
    val existingNorm = normalizeEcPublicKeyBytes(existing) ?: return false
    val candidateNorm = normalizeEcPublicKeyBytes(candidatePubB64) ?: return false
    return MessageDigest.isEqual(existingNorm, candidateNorm)
}

private fun parsePrimaQrPayload(raw: String): ParsedPrimaQr? {
    val trimmed = raw.trim()
    val payload = if (trimmed.startsWith("prima://add", ignoreCase = true)) {
        Uri.parse(trimmed).getQueryParameter("payload")?.trim().orEmpty()
    } else {
        trimmed
    }
    val parts = payload.split(":", limit = 4)
    if (parts.size != 4 || parts[0] != "PRIMA" || parts[1] != "1") return null
    val id = normalizeId(parts[2])
    val pub = parts[3].trim()
    if (!isValidRelayId(id) || pub.isBlank()) return null
    return if (normalizeEcPublicKeyBytes(pub) != null) ParsedPrimaQr(id, pub) else null
}

private fun generateQrBitmap(payload: String, sizePx: Int = 640): Bitmap? {
    return try {
        val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, sizePx, sizePx)
        Bitmap.createBitmap(matrix.width, matrix.height, Bitmap.Config.ARGB_8888).apply {
            for (x in 0 until matrix.width) {
                for (y in 0 until matrix.height) {
                    setPixel(
                        x,
                        y,
                        if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                    )
                }
            }
        }
    } catch (_: Exception) {
        null
    }
}

private fun cancelLocalNotification(context: Context, notifyId: Int) {
    (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
        .cancel(notifyId)
}

private fun ensureNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(NOTIF_CHANNEL_ID) != null) return
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val channel = NotificationChannel(
            NOTIF_CHANNEL_ID,
            "メッセージ通知",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "PRIMAの新着メッセージと申請"
            enableVibration(true)
            setShowBadge(true)
            setSound(soundUri, attrs)
        }
        nm.createNotificationChannel(channel)
    }
}

private fun showLocalNotification(
    context: Context,
    title: String,
    body: String,
    notifyId: Int,
    showPreview: Boolean
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val granted = context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!granted) return
    }
    ensureNotificationChannel(context)
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val pi = PendingIntent.getActivity(
        context,
        notifyId,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Notification.Builder(context, NOTIF_CHANNEL_ID)
    } else {
        @Suppress("DEPRECATION")
        Notification.Builder(context).setPriority(Notification.PRIORITY_HIGH)
    }
    val notification = builder
        .setSmallIcon(R.drawable.app_icon)
        .setContentTitle(if (showPreview) title else "PRIMA")
        .setContentText(if (showPreview) body else "新着メッセージがあります")
        .setAutoCancel(true)
        .setContentIntent(pi)
        .build()

    (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
        .notify(notifyId, notification)
}

private fun saveJpegToGallery(context: Context, jpegBytes: ByteArray): Boolean {
    return try {
        val fileName = "PRIMA_${System.currentTimeMillis()}.jpg"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/PRIMA")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
        resolver.openOutputStream(uri)?.use { out ->
            out.write(jpegBytes)
            out.flush()
        } ?: return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
        true
    } catch (_: Exception) {
        false
    }
}

private fun nowTimeString(): String =
    SimpleDateFormat("HH:mm", Locale.JAPAN).format(Date())

private fun generateStrongId(): String {
    val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    val rng = SecureRandom()
    val body = buildString(16) {
        repeat(16) { append(alphabet[rng.nextInt(alphabet.length)]) }
    }
    return "KR-${body.substring(0, 4)}-${body.substring(4, 8)}-${body.substring(8, 12)}-${body.substring(12, 16)}"
}

private fun generateAuthToken(): String {
    val bytes = ByteArray(12)
    SecureRandom().nextBytes(bytes)
    return bytes.joinToString("") { "%02X".format(it) }
}

private fun getOrCreateSelfId(context: Context): String {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val existing = prefs.getString(KEY_SELF_ID, null)
    if (!existing.isNullOrBlank()) return existing
    val newId = generateStrongId()
    prefs.edit().putString(KEY_SELF_ID, newId).apply()
    return newId
}

private fun getOrCreateSelfKeyPair(context: Context): Pair<PrivateKey, String> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val privB64 = prefs.getString(KEY_SELF_EC_PRIV, null)
    val pubB64 = prefs.getString(KEY_SELF_EC_PUB, null)
    if (!privB64.isNullOrBlank() && !pubB64.isNullOrBlank()) {
        val kf = KeyFactory.getInstance("EC")
        val priv = kf.generatePrivate(PKCS8EncodedKeySpec(Base64.decode(privB64, Base64.NO_WRAP)))
        return priv to pubB64
    }
    val kpg = KeyPairGenerator.getInstance("EC")
    kpg.initialize(ECGenParameterSpec("secp256r1"))
    val kp = kpg.generateKeyPair()
    val newPrivB64 = Base64.encodeToString(kp.private.encoded, Base64.NO_WRAP)
    val newPubB64 = Base64.encodeToString(kp.public.encoded, Base64.NO_WRAP)
    prefs.edit()
        .putString(KEY_SELF_EC_PRIV, newPrivB64)
        .putString(KEY_SELF_EC_PUB, newPubB64)
        .apply()
    return kp.private to newPubB64
}

private fun loadStringMap(context: Context, key: String): MutableMap<String, String> {
    val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(key, null)
        ?: return mutableMapOf()
    return try {
        val obj = JSONObject(raw)
        val out = mutableMapOf<String, String>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val v = obj.optString(k, "")
            if (v.isNotBlank()) out[k] = v
        }
        out
    } catch (_: Exception) {
        mutableMapOf()
    }
}

private fun saveStringMap(context: Context, key: String, map: Map<String, String>) {
    val obj = JSONObject()
    map.forEach { (k, v) -> obj.put(k, v) }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(key, obj.toString())
        .apply()
}

private fun deriveSharedAesKey(selfPrivate: PrivateKey, peerPubB64: String): SecretKeySpec? {
    return try {
        val kf = KeyFactory.getInstance("EC")
        val peerPub: PublicKey = kf.generatePublic(X509EncodedKeySpec(Base64.decode(peerPubB64, Base64.NO_WRAP)))
        val ka = KeyAgreement.getInstance("ECDH")
        ka.init(selfPrivate)
        ka.doPhase(peerPub, true)
        val secret = ka.generateSecret()
        val digest = MessageDigest.getInstance("SHA-256").digest(secret)
        SecretKeySpec(digest, "AES")
    } catch (_: Exception) {
        null
    }
}

private fun encryptBytesForPeer(
    selfPrivate: PrivateKey,
    peerPubB64: String,
    plainBytes: ByteArray,
    aad: ByteArray? = null
): JSONObject? {
    val key = deriveSharedAesKey(selfPrivate, peerPubB64) ?: return null
    return try {
        val iv = ByteArray(12)
        SecureRandom().nextBytes(iv)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
        if (aad != null) cipher.updateAAD(aad)
        val ct = cipher.doFinal(plainBytes)
        JSONObject().apply {
            put("iv", Base64.encodeToString(iv, Base64.NO_WRAP))
            put("ct", Base64.encodeToString(ct, Base64.NO_WRAP))
        }
    } catch (_: Exception) {
        null
    }
}

private fun decryptBytesFromPeer(
    selfPrivate: PrivateKey,
    peerPubB64: String,
    ivB64: String,
    ctB64: String,
    aad: ByteArray? = null
): ByteArray? {
    val key = deriveSharedAesKey(selfPrivate, peerPubB64) ?: return null
    return try {
        val iv = Base64.decode(ivB64, Base64.NO_WRAP)
        val ct = Base64.decode(ctB64, Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        if (aad != null) cipher.updateAAD(aad)
        cipher.doFinal(ct)
    } catch (_: Exception) {
        null
    }
}

private fun encryptForPeer(
    selfPrivate: PrivateKey,
    peerPubB64: String,
    plainText: String,
    aad: ByteArray? = null
): JSONObject? =
    encryptBytesForPeer(selfPrivate, peerPubB64, plainText.toByteArray(Charsets.UTF_8), aad)

private fun decryptFromPeer(
    selfPrivate: PrivateKey,
    peerPubB64: String,
    ivB64: String,
    ctB64: String,
    aad: ByteArray? = null
): String? =
    decryptBytesFromPeer(selfPrivate, peerPubB64, ivB64, ctB64, aad)?.toString(Charsets.UTF_8)

private fun compressUriToJpegBytes(context: Context, uri: Uri, maxSide: Int = 900, quality: Int = 70): ByteArray? {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val w = bounds.outWidth
        val h = bounds.outHeight
        if (w <= 0 || h <= 0) return null

        var sample = 1
        while (w / sample > maxSide * 2 || h / sample > maxSide * 2) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val rawBmp = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            ?: return null

        val scale = minOf(1f, maxSide.toFloat() / maxOf(rawBmp.width, rawBmp.height).toFloat())
        val resized = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                rawBmp,
                (rawBmp.width * scale).toInt().coerceAtLeast(1),
                (rawBmp.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else {
            rawBmp
        }
        val out = ByteArrayOutputStream()
        resized.compress(Bitmap.CompressFormat.JPEG, quality, out)
        if (resized !== rawBmp) resized.recycle()
        rawBmp.recycle()
        out.toByteArray()
    } catch (_: Exception) {
        null
    }
}

private fun decodeBitmapBase64(b64: String?): Bitmap? {
    if (b64.isNullOrBlank()) return null
    return try {
        val bytes = Base64.decode(b64, Base64.NO_WRAP)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (_: Exception) {
        null
    }
}

private fun normalizeId(raw: String): String = raw.trim().uppercase(Locale.ROOT)

private fun isValidRelayId(id: String): Boolean =
    id.matches(Regex("^KR-[A-Z0-9]{4}(-[A-Z0-9]{4}){3}$")) ||
        id.matches(Regex("^KR-[A-Z0-9]{8,32}$"))

private fun sendRelayPacket(toId: String, bodyJson: JSONObject) {
    networkExecutor.execute {
        var conn: HttpURLConnection? = null
        try {
            val url = URL("$RELAY_BASE_URL/send")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8000
                readTimeout = 8000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
            val payload = JSONObject().apply {
                put("to", toId)
                put("body", bodyJson.toString())
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }
            conn.responseCode
        } catch (_: Exception) {
            // オフライン時は再試行なし
        } finally {
            conn?.disconnect()
        }
    }
}

private fun pollRelayPackets(boxId: String, onMessages: (List<String>) -> Unit) {
    networkExecutor.execute {
        val bodies = mutableListOf<String>()
        var conn: HttpURLConnection? = null
        try {
            val encoded = URLEncoder.encode(boxId, "UTF-8")
            val url = URL("$RELAY_BASE_URL/poll?box=$encoded")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
            }
            if (conn.responseCode in 200..299) {
                val text = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                val arr = JSONObject(text).optJSONArray("messages")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val b = arr.optJSONObject(i)?.optString("body", "").orEmpty()
                        if (b.isNotBlank()) bodies.add(b)
                    }
                }
            }
        } catch (_: Exception) {
            // 次のポーリングで再試行
        } finally {
            conn?.disconnect()
        }
        if (bodies.isNotEmpty()) {
            mainHandler.post { onMessages(bodies) }
        }
    }
}

private fun purgeExpiredMessages(
    context: Context,
    messagesByFriend: MutableMap<String, MutableList<ChatMessage>>,
    nowMs: Long = System.currentTimeMillis()
): Boolean {
    val expiredDekIds = revokeExpiredMessageDeks(context, nowMs)
    var changed = false
    messagesByFriend.values.forEach { list ->
        val before = list.size
        val it = list.iterator()
        while (it.hasNext()) {
            val msg = it.next()
            val expired = (msg.expiresAt > 0L && nowMs >= msg.expiresAt) ||
                (msg.msgId.isNotBlank() && expiredDekIds.contains(msg.msgId))
            if (expired) {
                it.remove()
                changed = true
            }
        }
        if (before != list.size) changed = true
    }
    return changed
}

private fun saveState(
    context: Context,
    friends: List<FriendItem>,
    messagesByFriend: Map<String, List<ChatMessage>>,
    pendingRequests: List<PendingRequest>
) {
    val root = JSONObject().apply {
        put("friends", JSONArray().apply {
            friends.forEach { f ->
                put(JSONObject().apply {
                    put("id", f.id)
                    put("name", f.name)
                    put("lastMessage", f.lastMessage)
                    put("lastTime", f.lastTime)
                    put("unread", f.unread)
                    put("verifiedQr", f.verifiedQr)
                })
            }
        })
        put("pendingRequests", JSONArray().apply {
            pendingRequests.forEach { p ->
                put(JSONObject().apply {
                    put("fromId", p.fromId)
                    put("fromName", p.fromName)
                    put("fromPubKey", p.fromPubKey)
                    put("time", p.time)
                })
            }
        })
        put("messages", JSONObject().apply {
            messagesByFriend.forEach { (friendId, list) ->
                put(friendId, JSONArray().apply {
                    list.forEach { m ->
                        put(JSONObject().apply {
                            put("msgId", m.msgId)
                            put("text", m.text)
                            put("isMine", m.isMine)
                            put("time", m.time)
                            put("expiresAt", m.expiresAt)
                            if (!m.imageB64.isNullOrBlank()) put("img", m.imageB64)
                        })
                    }
                })
            }
        })
    }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_STATE_JSON, root.toString())
        .apply()
}

private data class LoadedState(
    val friends: List<FriendItem>,
    val messagesByFriend: Map<String, List<ChatMessage>>,
    val pendingRequests: List<PendingRequest>
)

private fun loadState(context: Context): LoadedState? {
    val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_STATE_JSON, null) ?: return null
    return try {
        val nowMs = System.currentTimeMillis()
        val expiredDekIds = revokeExpiredMessageDeks(context, nowMs)
        val root = JSONObject(raw)
        val friendsArr = root.optJSONArray("friends") ?: return null
        val friends = (0 until friendsArr.length()).map { i ->
            val o = friendsArr.getJSONObject(i)
            FriendItem(
                id = o.getString("id"),
                name = o.getString("name"),
                lastMessage = o.optString("lastMessage", ""),
                lastTime = o.optString("lastTime", ""),
                unread = o.optInt("unread", 0),
                verifiedQr = o.optBoolean("verifiedQr", false)
            )
        }
        val pendingArr = root.optJSONArray("pendingRequests")
        val pending = if (pendingArr != null) {
            (0 until pendingArr.length()).map { i ->
                val p = pendingArr.getJSONObject(i)
                PendingRequest(
                    fromId = p.getString("fromId"),
                    fromName = p.optString("fromName", p.getString("fromId")),
                    fromPubKey = p.optString("fromPubKey", ""),
                    time = p.optString("time", "")
                )
            }
        } else {
            emptyList()
        }
        val msgsObj = root.optJSONObject("messages") ?: JSONObject()
        val messagesByFriend = mutableMapOf<String, List<ChatMessage>>()
        val keys = msgsObj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val arr = msgsObj.optJSONArray(k) ?: continue
            val validList = mutableListOf<ChatMessage>()
            for (i in 0 until arr.length()) {
                val m = arr.getJSONObject(i)
                val msgId = m.optString("msgId", "")
                val expiresAt = m.optLong("expiresAt", 0L)
                val expired = (expiresAt > 0L && nowMs >= expiresAt) ||
                    (msgId.isNotBlank() && expiredDekIds.contains(msgId))
                if (expired) continue
                validList.add(
                    ChatMessage(
                        msgId = msgId,
                        text = m.getString("text"),
                        isMine = m.optBoolean("isMine", true),
                        time = m.optString("time", ""),
                        expiresAt = expiresAt,
                        imageB64 = m.optString("img", "").ifBlank { null }
                    )
                )
            }
            messagesByFriend[k] = validList
        }
        LoadedState(friends, messagesByFriend, pending)
    } catch (_: Exception) {
        null
    }
}

private fun ensureAuthToken(context: Context, authTokens: MutableMap<String, String>, id: String) {
    if (!authTokens.containsKey(id)) {
        authTokens[id] = generateAuthToken()
        saveStringMap(context, KEY_AUTH_TOKENS, authTokens)
    }
}

private fun upsertFriend(
    friends: MutableList<FriendItem>,
    id: String,
    name: String,
    lastMessage: String,
    verifiedQr: Boolean
) {
    val timeStr = nowTimeString()
    val idx = friends.indexOfFirst { it.id == id }
    if (idx >= 0) {
        friends[idx] = friends[idx].copy(
            name = if (friends[idx].name.startsWith("Friend-") && name.isNotBlank()) name else friends[idx].name,
            verifiedQr = friends[idx].verifiedQr || verifiedQr,
            lastMessage = lastMessage,
            lastTime = timeStr
        )
    } else {
        friends.add(0, FriendItem(id, name, lastMessage, timeStr, 0, verifiedQr))
    }
}

class MainActivity : ComponentActivity() {
    private var incomingQrText by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ensureNotificationChannel(this)
        incomingQrText = extractIncomingQrText(intent)
        setContent {
            MaterialTheme(colorScheme = PrimaDarkScheme) {
                PrimaApp(
                    incomingQr = incomingQrText,
                    onConsumeIncomingQr = { incomingQrText = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        incomingQrText = extractIncomingQrText(intent)
    }

    private fun extractIncomingQrText(intent: Intent?): String? = when (intent?.action) {
        Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT)?.trim()?.ifBlank { null }
        Intent.ACTION_VIEW -> intent.dataString?.trim()?.ifBlank { null }
        else -> null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PrimaApp(
    incomingQr: String?,
    onConsumeIncomingQr: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var savePhotosEnabled by remember { mutableStateOf(prefs.getBoolean(KEY_SAVE_PHOTOS, false)) }
    var notifPreviewEnabled by remember { mutableStateOf(prefs.getBoolean(KEY_NOTIF_PREVIEW, true)) }
    var disappearingEnabled by remember { mutableStateOf(prefs.getBoolean(KEY_DISAPPEARING_ENABLED, true)) }
    var disappearingTtlHours by remember {
        mutableIntStateOf(
            prefs.getInt(KEY_DISAPPEARING_TTL_HOURS, DEFAULT_TTL_HOURS).let {
                if (it == 24 || it == 168 || it == 0) it else DEFAULT_TTL_HOURS
            }
        )
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* OS設定で管理 */ }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val myInviteCode = remember { getOrCreateSelfId(context) }
    val (myPrivateKey, myPublicKeyB64) = remember { getOrCreateSelfKeyPair(context) }
    val myQrPayload = remember(myInviteCode, myPublicKeyB64) { buildPrimaQrPayload(myInviteCode, myPublicKeyB64) }
    val peerPubKeys = remember { loadStringMap(context, KEY_PEER_PUBKEYS) }
    val authTokens = remember { loadStringMap(context, KEY_AUTH_TOKENS) }
    val seenMsgIds = remember { loadSeenMsgIds(context) }
    val loaded = remember { loadState(context) }

    var currentTab by remember { mutableStateOf(MainTab.TALKS) }
    var inSettingsSubScreen by remember { mutableStateOf(false) }
    var activeChatFriendId by remember { mutableStateOf<String?>(null) }
    var showAddSheet by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }
    var scannedCandidate by remember { mutableStateOf<ParsedPrimaQr?>(null) }
    var messagesVersion by remember { mutableIntStateOf(0) }

    val friends = remember {
        mutableStateListOf<FriendItem>().apply {
            if (loaded != null && loaded.friends.isNotEmpty()) addAll(loaded.friends)
        }
    }
    val pendingRequests = remember {
        mutableStateListOf<PendingRequest>().apply {
            if (loaded != null) addAll(loaded.pendingRequests)
        }
    }
    val messagesByFriend = remember {
        mutableMapOf<String, MutableList<ChatMessage>>().apply {
            loaded?.messagesByFriend?.forEach { (k, v) -> put(k, v.toMutableList()) }
        }
    }

    fun appendIncomingMessage(
        fromId: String,
        msgId: String,
        text: String,
        previewLabel: String,
        imageB64: String? = null
    ) {
        val nowMs = System.currentTimeMillis()
        val expiresAt = computeExpiresAt(disappearingEnabled, disappearingTtlHours, nowMs)
        if (expiresAt > 0L && msgId.isNotBlank()) {
            registerMessageDek(context, msgId, expiresAt)
        }
        val timeStr = nowTimeString()
        messagesByFriend.getOrPut(fromId) { mutableListOf() }
            .add(ChatMessage(msgId, text, false, timeStr, expiresAt = expiresAt, imageB64 = imageB64))
        messagesVersion += 1
        val idx = friends.indexOfFirst { it.id == fromId }
        val senderName = if (idx >= 0) friends[idx].name else "Friend-${fromId.takeLast(4)}"
        if (idx >= 0) {
            val unread = if (activeChatFriendId == fromId) 0 else friends[idx].unread + 1
            friends[idx] = friends[idx].copy(lastMessage = previewLabel, lastTime = timeStr, unread = unread)
        }
        if (activeChatFriendId != fromId) {
            showLocalNotification(context, senderName, previewLabel, fromId.hashCode(), notifPreviewEnabled)
        }
    }

    fun appendOutgoingMessage(
        friendId: String,
        msgId: String,
        text: String,
        previewLabel: String,
        packet: JSONObject,
        imageB64: String? = null
    ) {
        val nowMs = System.currentTimeMillis()
        val expiresAt = computeExpiresAt(disappearingEnabled, disappearingTtlHours, nowMs)
        if (expiresAt > 0L && msgId.isNotBlank()) {
            registerMessageDek(context, msgId, expiresAt)
        }
        val timeStr = nowTimeString()
        messagesByFriend.getOrPut(friendId) { mutableListOf() }
            .add(ChatMessage(msgId, text, true, timeStr, expiresAt = expiresAt, imageB64 = imageB64))
        messagesVersion += 1
        val idx = friends.indexOfFirst { it.id == friendId }
        if (idx >= 0) {
            friends[idx] = friends[idx].copy(lastMessage = previewLabel, lastTime = timeStr, unread = 0)
        }
        saveState(context, friends, messagesByFriend, pendingRequests)
        sendRelayPacket(friendId, packet)
    }

    LaunchedEffect(incomingQr) {
        val raw = incomingQr ?: return@LaunchedEffect
        onConsumeIncomingQr()
        val parsed = parsePrimaQrPayload(raw)
        if (parsed != null) {
            if (parsed.id == myInviteCode) {
                snackbarHostState.showSnackbar("自分のQRコードは追加できません")
            } else {
                inSettingsSubScreen = false
                currentTab = MainTab.FRIENDS
                scannedCandidate = parsed
            }
        } else {
            inSettingsSubScreen = false
            currentTab = MainTab.FRIENDS
            showAddSheet = true
            snackbarHostState.showSnackbar("共有内容を確認してください")
        }
    }

    LaunchedEffect(myInviteCode) {
        while (true) {
            val purged = purgeExpiredMessages(context, messagesByFriend)
            if (purged) {
                messagesVersion += 1
                saveState(context, friends, messagesByFriend, pendingRequests)
            }
            pollRelayPackets(myInviteCode) { rawBodies ->
                var changed = false
                rawBodies.forEach { raw ->
                    val json = try { JSONObject(raw) } catch (_: Exception) { null } ?: return@forEach
                    val type = json.optString("type", "")
                    val fromId = normalizeId(json.optString("fromId", ""))
                    if (fromId.isEmpty() || fromId == myInviteCode) return@forEach

                    when (type) {
                        "friend_request" -> {
                            val fromName = json.optString("fromName", "").ifBlank { "Friend-${fromId.takeLast(4)}" }
                            val fromPub = json.optString("pubKey", "")
                            if (fromPub.isNotBlank() && !isKeyPinnedAndValid(peerPubKeys, fromId, fromPub)) return@forEach
                            if (friends.none { it.id == fromId } && pendingRequests.none { it.fromId == fromId }) {
                                pendingRequests.add(0, PendingRequest(fromId, fromName, fromPub, nowTimeString()))
                                showLocalNotification(context, "友達申請", "${fromName}から申請が届きました", fromId.hashCode(), notifPreviewEnabled)
                                changed = true
                            }
                        }
                        "friend_accept" -> {
                            val fromName = json.optString("fromName", "").ifBlank { "Friend-${fromId.takeLast(4)}" }
                            val fromPub = json.optString("pubKey", "")
                            if (fromPub.isNotBlank() && !isKeyPinnedAndValid(peerPubKeys, fromId, fromPub)) return@forEach
                            if (fromPub.isNotBlank()) {
                                peerPubKeys[fromId] = fromPub
                                saveStringMap(context, KEY_PEER_PUBKEYS, peerPubKeys)
                            }
                            upsertFriend(friends, fromId, fromName, "E2EE鍵交換完了・相互追加済み", verifiedQr = false)
                            ensureAuthToken(context, authTokens, fromId)
                            changed = true
                        }
                        "img_e2ee" -> {
                            val senderFriend = friends.firstOrNull { it.id == fromId } ?: return@forEach
                            if (!senderFriend.verifiedQr) return@forEach
                            val msgId = json.optString("msgId", "")
                            val ts = json.optLong("ts", 0L)
                            if (msgId.isBlank() || !isTimestampFresh(ts)) return@forEach
                            if (seenMsgIds.contains(msgId)) return@forEach
                            val peerPub = peerPubKeys[fromId]
                            val iv = json.optString("iv", "")
                            val ct = json.optString("ct", "")
                            val aad = buildPacketAad(fromId, type, msgId, ts)
                            val decBytes = if (!peerPub.isNullOrBlank() && iv.isNotBlank() && ct.isNotBlank()) {
                                decryptBytesFromPeer(myPrivateKey, peerPub, iv, ct, aad)
                            } else {
                                null
                            }
                            if (decBytes != null) {
                                if (!markMsgIdSeenIfNew(context, seenMsgIds, msgId)) return@forEach
                                val saved = if (savePhotosEnabled) saveJpegToGallery(context, decBytes) else false
                                val label = if (saved) "写真（保存済み）" else "写真（保存なし）"
                                appendIncomingMessage(
                                    fromId = fromId,
                                    msgId = msgId,
                                    text = label,
                                    previewLabel = "[写真]",
                                    imageB64 = Base64.encodeToString(decBytes, Base64.NO_WRAP)
                                )
                            } else {
                                appendIncomingMessage(fromId, msgId, "[写真復号不可：鍵または認証データ不一致]", "[写真]")
                            }
                            changed = true
                        }
                        "msg_e2ee" -> {
                            val senderFriend = friends.firstOrNull { it.id == fromId } ?: return@forEach
                            if (!senderFriend.verifiedQr) return@forEach
                            val msgId = json.optString("msgId", "")
                            val ts = json.optLong("ts", 0L)
                            if (msgId.isBlank() || !isTimestampFresh(ts)) return@forEach
                            if (seenMsgIds.contains(msgId)) return@forEach
                            val peerPub = peerPubKeys[fromId]
                            val iv = json.optString("iv", "")
                            val ct = json.optString("ct", "")
                            val aad = buildPacketAad(fromId, type, msgId, ts)
                            val text = if (!peerPub.isNullOrBlank() && iv.isNotBlank() && ct.isNotBlank()) {
                                decryptFromPeer(myPrivateKey, peerPub, iv, ct, aad)
                            } else {
                                null
                            }
                            if (text != null) {
                                if (!markMsgIdSeenIfNew(context, seenMsgIds, msgId)) return@forEach
                                appendIncomingMessage(fromId, msgId, text, text)
                            } else {
                                appendIncomingMessage(fromId, msgId, "[復号失敗：鍵または認証データ不一致]", "[復号失敗]")
                            }
                            changed = true
                        }
                        "msg" -> Unit // フェイルクローズ：平文フォールバック破棄
                    }
                }
                if (changed) saveState(context, friends, messagesByFriend, pendingRequests)
            }
            delay(3000)
        }
    }

    val activeFriend = friends.firstOrNull { it.id == activeChatFriendId }

    if (activeFriend != null) {
        val closeChat = {
            activeChatFriendId = null
            currentTab = MainTab.TALKS
        }
        BackHandler(onBack = closeChat)

        val threadSnapshot = remember(activeFriend.id, messagesVersion) {
            messagesByFriend[activeFriend.id].orEmpty().toList()
        }
        val activeSafetyNumber = remember(myPublicKeyB64, peerPubKeys[activeFriend.id]) {
            computeSafetyNumber(myPublicKeyB64, peerPubKeys[activeFriend.id])
        }
        val photoPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            if (!activeFriend.verifiedQr) {
                scope.launch { snackbarHostState.showSnackbar("相互QR確認完了後に送信できます") }
                return@rememberLauncherForActivityResult
            }
            val peerPub = peerPubKeys[activeFriend.id] ?: return@rememberLauncherForActivityResult
            val jpegBytes = compressUriToJpegBytes(context, uri) ?: return@rememberLauncherForActivityResult
            val msgId = generateMsgId()
            val ts = System.currentTimeMillis()
            val aad = buildPacketAad(myInviteCode, "img_e2ee", msgId, ts)
            val enc = encryptBytesForPeer(myPrivateKey, peerPub, jpegBytes, aad) ?: return@rememberLauncherForActivityResult
            appendOutgoingMessage(
                friendId = activeFriend.id,
                msgId = msgId,
                text = "写真（保存なし）",
                previewLabel = "[写真]",
                imageB64 = Base64.encodeToString(jpegBytes, Base64.NO_WRAP),
                packet = JSONObject().apply {
                    put("type", "img_e2ee")
                    put("fromId", myInviteCode)
                    put("msgId", msgId)
                    put("ts", ts)
                    put("iv", enc.optString("iv", ""))
                    put("ct", enc.optString("ct", ""))
                }
            )
        }

        ChatRoomScreen(
            friend = activeFriend,
            safetyNumber = activeSafetyNumber,
            messages = threadSnapshot,
            onBack = closeChat,
            onPickImage = {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onSend = { text ->
                val trimmed = text.trim()
                if (trimmed.isEmpty()) return@ChatRoomScreen
                if (!activeFriend.verifiedQr) {
                    scope.launch { snackbarHostState.showSnackbar("相互QR確認完了後に送信できます") }
                    return@ChatRoomScreen
                }
                val peerPub = peerPubKeys[activeFriend.id] ?: return@ChatRoomScreen
                val msgId = generateMsgId()
                val ts = System.currentTimeMillis()
                val aad = buildPacketAad(myInviteCode, "msg_e2ee", msgId, ts)
                val enc = encryptForPeer(myPrivateKey, peerPub, trimmed, aad) ?: return@ChatRoomScreen
                appendOutgoingMessage(
                    friendId = activeFriend.id,
                    msgId = msgId,
                    text = trimmed,
                    previewLabel = trimmed,
                    packet = JSONObject().apply {
                        put("type", "msg_e2ee")
                        put("fromId", myInviteCode)
                        put("msgId", msgId)
                        put("ts", ts)
                        put("iv", enc.optString("iv", ""))
                        put("ct", enc.optString("ct", ""))
                    }
                )
            }
        )
    } else {
        if (currentTab == MainTab.SETTINGS && inSettingsSubScreen) {
            BackHandler { inSettingsSubScreen = false }
        }

        val isSubSettings = currentTab == MainTab.SETTINGS && inSettingsSubScreen

        Scaffold(
            containerColor = BgDark,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState, modifier = Modifier.navigationBarsPadding())
            },
            topBar = {
                Surface(color = SurfaceDark, modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isSubSettings) "メッセージ・通知設定" else currentTab.label,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        if (currentTab == MainTab.FRIENDS) {
                            IconButton(onClick = { showAddSheet = true }) {
                                Icon(Icons.Default.Add, contentDescription = "友達追加", tint = AccentTeal)
                            }
                        }
                    }
                }
            },
            bottomBar = {
                Surface(color = SurfaceDark, modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                    Column {
                        HorizontalDivider(color = Color(0xFF2B343F), thickness = 1.dp)
                        AnimatedContent(
                            targetState = isSubSettings,
                            transitionSpec = {
                                if (targetState) {
                                    slideInHorizontally(tween(220)) { it } togetherWith slideOutHorizontally(tween(220)) { -it }
                                } else {
                                    slideInHorizontally(tween(220)) { -it } togetherWith slideOutHorizontally(tween(220)) { it }
                                }
                            },
                            label = "bottomBarTransition"
                        ) { subMode ->
                            if (subMode) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(60.dp)
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = { inSettingsSubScreen = false }) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                            contentDescription = "設定へ戻る",
                                            tint = AccentTeal,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        text = "右スワイプで戻る",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth().height(60.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TabItem(Modifier.weight(1f), "友達", currentTab == MainTab.FRIENDS, { Icon(Icons.Default.People, null, tint = it) }) {
                                        inSettingsSubScreen = false
                                        currentTab = MainTab.FRIENDS
                                    }
                                    TabItem(Modifier.weight(1f), "トークルーム", currentTab == MainTab.TALKS, { Icon(Icons.Default.ChatBubble, null, tint = it) }) {
                                        inSettingsSubScreen = false
                                        currentTab = MainTab.TALKS
                                    }
                                    TabItem(Modifier.weight(1f), "設定", currentTab == MainTab.SETTINGS, { Icon(Icons.Default.Settings, null, tint = it) }) {
                                        currentTab = MainTab.SETTINGS
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                val openChat: (FriendItem) -> Unit = { friend ->
                    cancelLocalNotification(context, friend.id.hashCode())
                    val idx = friends.indexOfFirst { it.id == friend.id }
                    if (idx >= 0) {
                        friends[idx] = friends[idx].copy(unread = 0)
                        saveState(context, friends, messagesByFriend, pendingRequests)
                    }
                    activeChatFriendId = friend.id
                }
                when (currentTab) {
                    MainTab.FRIENDS -> FriendsTab(
                        friends = friends,
                        pendingRequests = pendingRequests,
                        onApprove = { req ->
                            cancelLocalNotification(context, req.fromId.hashCode())
                            pendingRequests.removeAll { it.fromId == req.fromId }
                            if (req.fromPubKey.isNotBlank() && !isKeyPinnedAndValid(peerPubKeys, req.fromId, req.fromPubKey)) {
                                saveState(context, friends, messagesByFriend, pendingRequests)
                                scope.launch { snackbarHostState.showSnackbar("公開鍵の不一致により承認をブロックしました") }
                                return@FriendsTab
                            }
                            if (req.fromPubKey.isNotBlank()) {
                                peerPubKeys[req.fromId] = req.fromPubKey
                                saveStringMap(context, KEY_PEER_PUBKEYS, peerPubKeys)
                            }
                            upsertFriend(friends, req.fromId, req.fromName, "E2EE鍵交換完了・相互追加済み", verifiedQr = false)
                            ensureAuthToken(context, authTokens, req.fromId)
                            saveState(context, friends, messagesByFriend, pendingRequests)
                            sendRelayPacket(
                                req.fromId,
                                JSONObject().apply {
                                    put("type", "friend_accept")
                                    put("fromId", myInviteCode)
                                    put("fromName", "Friend-${myInviteCode.takeLast(4)}")
                                    put("pubKey", myPublicKeyB64)
                                }
                            )
                        },
                        onReject = { req ->
                            cancelLocalNotification(context, req.fromId.hashCode())
                            pendingRequests.removeAll { it.fromId == req.fromId }
                            saveState(context, friends, messagesByFriend, pendingRequests)
                        },
                        onOpenChat = openChat
                    )
                    MainTab.TALKS -> TalksTab(friends = friends, onOpenChat = openChat)
                    MainTab.SETTINGS -> {
                        var dragDeltaX by remember { mutableFloatStateOf(0f) }
                        AnimatedContent(
                            targetState = inSettingsSubScreen,
                            transitionSpec = {
                                if (targetState) {
                                    slideInHorizontally(tween(220)) { it } togetherWith slideOutHorizontally(tween(220)) { -it }
                                } else {
                                    slideInHorizontally(tween(220)) { -it } togetherWith slideOutHorizontally(tween(220)) { it }
                                }
                            },
                            label = "settingsScreenTransition"
                        ) { subScreen ->
                            if (subScreen) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .pointerInput(Unit) {
                                            detectHorizontalDragGestures(
                                                onDragStart = { dragDeltaX = 0f },
                                                onDragCancel = { dragDeltaX = 0f },
                                                onDragEnd = {
                                                    if (dragDeltaX > 110f) {
                                                        inSettingsSubScreen = false
                                                    }
                                                    dragDeltaX = 0f
                                                },
                                                onHorizontalDrag = { _, dragAmount ->
                                                    if (dragAmount > 0f) dragDeltaX += dragAmount
                                                }
                                            )
                                        }
                                ) {
                                    MessageNotifSettingsScreen(
                                        savePhotosEnabled = savePhotosEnabled,
                                        notifPreviewEnabled = notifPreviewEnabled,
                                        disappearingEnabled = disappearingEnabled,
                                        disappearingTtlHours = disappearingTtlHours,
                                        onToggleSavePhotos = { enabled ->
                                            savePhotosEnabled = enabled
                                            prefs.edit().putBoolean(KEY_SAVE_PHOTOS, enabled).apply()
                                        },
                                        onToggleNotifPreview = { enabled ->
                                            notifPreviewEnabled = enabled
                                            prefs.edit().putBoolean(KEY_NOTIF_PREVIEW, enabled).apply()
                                        },
                                        onToggleDisappearing = { enabled ->
                                            disappearingEnabled = enabled
                                            val nextHours = if (enabled && disappearingTtlHours == 0) DEFAULT_TTL_HOURS else disappearingTtlHours
                                            disappearingTtlHours = nextHours
                                            prefs.edit()
                                                .putBoolean(KEY_DISAPPEARING_ENABLED, enabled)
                                                .putInt(KEY_DISAPPEARING_TTL_HOURS, nextHours)
                                                .apply()
                                        },
                                        onSelectDisappearingTtl = { hours ->
                                            disappearingTtlHours = hours
                                            val enabled = hours > 0
                                            disappearingEnabled = enabled
                                            prefs.edit()
                                                .putInt(KEY_DISAPPEARING_TTL_HOURS, hours)
                                                .putBoolean(KEY_DISAPPEARING_ENABLED, enabled)
                                                .apply()
                                        }
                                    )
                                }
                            } else {
                                SettingsRootTab(
                                    selfId = myInviteCode,
                                    verifiedFriendCount = friends.count { it.verifiedQr },
                                    onOpenMessageNotifSettings = { inSettingsSubScreen = true },
                                    onCopyId = {
                                        context.getSystemService(ClipboardManager::class.java)
                                            ?.setPrimaryClip(ClipData.newPlainText("invite", myInviteCode))
                                    },
                                    onShowQr = { showQrDialog = true }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        var pasteCode by remember { mutableStateOf("") }
        var tempName by remember { mutableStateOf("") }
        var statusMsg by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            containerColor = SurfaceDark,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).imePadding().navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("相手を追加（純正カメラ読取→貼付）", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    TextButton(
                        onClick = {
                            val clip = context.getSystemService(ClipboardManager::class.java)
                                ?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                            pasteCode = clip
                            statusMsg = null
                        }
                    ) {
                        Icon(Icons.Default.ContentPaste, null, tint = AccentTeal, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("貼付", color = AccentTeal)
                    }
                }
                OutlinedTextField(
                    value = tempName,
                    onValueChange = { tempName = it },
                    label = { Text("表示名（任意）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentTeal, unfocusedBorderColor = Color(0xFF394452))
                )
                OutlinedTextField(
                    value = pasteCode,
                    onValueChange = { pasteCode = it; statusMsg = null },
                    label = { Text("PRIMA:1:... または KR-... を貼り付け") },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentTeal, unfocusedBorderColor = Color(0xFF394452))
                )
                if (statusMsg != null) {
                    Text(statusMsg.orEmpty(), style = MaterialTheme.typography.bodySmall, color = AccentTeal)
                }
                Button(
                    onClick = {
                        val parsedQr = parsePrimaQrPayload(pasteCode)
                        if (parsedQr != null) {
                            if (parsedQr.id == myInviteCode) {
                                statusMsg = "自分のQRコードは追加できません"
                            } else {
                                showAddSheet = false
                                scannedCandidate = parsedQr
                            }
                            return@Button
                        }
                        val code = normalizeId(pasteCode)
                        when {
                            code.isEmpty() -> statusMsg = "PRIMA:1:... または ID を貼り付けてください"
                            code == myInviteCode -> statusMsg = "自分のIDは追加できません"
                            !isValidRelayId(code) -> statusMsg = "形式が正しくありません（PRIMA:1:... または KR-...）"
                            friends.any { it.id == code } -> statusMsg = "すでに登録済みです（上書きしません）"
                            else -> {
                                val display = tempName.trim().ifEmpty { "Friend-${code.takeLast(4)}" }
                                ensureAuthToken(context, authTokens, code)
                                upsertFriend(friends, code, display, "申請中（相手の承認待ち）", verifiedQr = false)
                                saveState(context, friends, messagesByFriend, pendingRequests)
                                sendRelayPacket(
                                    code,
                                    JSONObject().apply {
                                        put("type", "friend_request")
                                        put("fromId", myInviteCode)
                                        put("fromName", "Friend-${myInviteCode.takeLast(4)}")
                                        put("pubKey", myPublicKeyB64)
                                    }
                                )
                                showAddSheet = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = BubbleMine, contentColor = TextPrimary)
                ) {
                    Text("検証して追加")
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showQrDialog) {
        val qrBitmap = remember(myQrPayload) { generateQrBitmap(myQrPayload, 640) }
        Dialog(onDismissRequest = { showQrDialog = false }) {
            Surface(color = SurfaceDark, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("自分のQRコード", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("相手の純正カメラで読み取り → コピーしてPRIMAに貼付", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    if (qrBitmap != null) {
                        Box(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color.White).padding(14.dp)) {
                            Image(bitmap = qrBitmap.asImageBitmap(), contentDescription = "自分のQRコード", modifier = Modifier.size(260.dp))
                        }
                    }
                    Text(myInviteCode, style = MaterialTheme.typography.labelMedium, color = AccentTeal)
                    Button(onClick = { showQrDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = BgDark)) {
                        Text("閉じる")
                    }
                }
            }
        }
    }

    val candidate = scannedCandidate
    if (candidate != null) {
        val candidateSafety = remember(myPublicKeyB64, candidate.pubKeyB64) {
            computeSafetyNumber(myPublicKeyB64, candidate.pubKeyB64)
        }
        AlertDialog(
            onDismissRequest = { scannedCandidate = null },
            containerColor = SurfaceDark,
            title = { Text("QR検証済みで追加しますか？", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ID: ${candidate.id}", color = AccentTeal, style = MaterialTheme.typography.bodyMedium)
                    Text("安全番号: $candidateSafety", color = TextPrimary, style = MaterialTheme.typography.bodySmall)
                    Text("相手側もあなたのQRを読むと相互通信が解禁されます。", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val valid = isKeyPinnedAndValid(peerPubKeys, candidate.id, candidate.pubKeyB64)
                        scannedCandidate = null
                        if (!valid) {
                            scope.launch { snackbarHostState.showSnackbar("登録済みの公開鍵と一致しません") }
                            return@Button
                        }
                        peerPubKeys[candidate.id] = candidate.pubKeyB64
                        saveStringMap(context, KEY_PEER_PUBKEYS, peerPubKeys)
                        ensureAuthToken(context, authTokens, candidate.id)
                        upsertFriend(
                            friends = friends,
                            id = candidate.id,
                            name = "Friend-${candidate.id.takeLast(4)}",
                            lastMessage = "QR確認済（相手側も確認待ち）",
                            verifiedQr = true
                        )
                        pendingRequests.removeAll { it.fromId == candidate.id }
                        saveState(context, friends, messagesByFriend, pendingRequests)
                        scope.launch { snackbarHostState.showSnackbar("QRを確認済みにしました（相手側もスキャン待ち）") }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = BgDark)
                ) {
                    Text("追加")
                }
            },
            dismissButton = {
                TextButton(onClick = { scannedCandidate = null }) { Text("キャンセル", color = TextMuted) }
            }
        )
    }
}

@Composable
private fun TabItem(
    modifier: Modifier,
    label: String,
    selected: Boolean,
    icon: @Composable (Color) -> Unit,
    onClick: () -> Unit
) {
    val tint = if (selected) AccentTeal else TextMuted
    Column(
        modifier = modifier.clickable(onClick = onClick).padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        icon(tint)
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FriendsTab(
    friends: List<FriendItem>,
    pendingRequests: List<PendingRequest>,
    onApprove: (PendingRequest) -> Unit,
    onReject: (PendingRequest) -> Unit,
    onOpenChat: (FriendItem) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 8.dp)) {
        if (pendingRequests.isNotEmpty()) {
            item {
                Text(
                    text = "承認待ちの申請（${pendingRequests.size}件）",
                    style = MaterialTheme.typography.labelMedium,
                    color = AccentTeal,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
            items(pendingRequests, key = { "req-${it.fromId}" }) { req ->
                Surface(
                    color = SurfaceDark,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AccentTeal.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        AvatarCircle(name = req.fromName)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(req.fromName, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text(req.fromId, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                        Spacer(Modifier.width(6.dp))
                        Button(
                            onClick = { onApprove(req) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = BgDark)
                        ) { Text("承認", style = MaterialTheme.typography.labelMedium) }
                        Spacer(Modifier.width(6.dp))
                        Button(
                            onClick = { onReject(req) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BubblePeer, contentColor = TextPrimary)
                        ) { Text("拒否", style = MaterialTheme.typography.labelMedium) }
                    }
                }
            }
            item {
                Spacer(Modifier.height(6.dp))
                HorizontalDivider(color = Color(0xFF2B343F))
            }
        }
        items(friends, key = { it.id }) { friend ->
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onOpenChat(friend) }.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarCircle(name = friend.name)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(friend.name, color = TextPrimary, fontWeight = FontWeight.Medium)
                        if (friend.verifiedQr) {
                            Spacer(Modifier.width(6.dp))
                            Text("QR確認済", style = MaterialTheme.typography.labelSmall, color = AccentTeal)
                        }
                    }
                    Text(friend.id, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
            }
            HorizontalDivider(color = Color(0xFF1F2730), modifier = Modifier.padding(start = 68.dp))
        }
    }
}

@Composable
private fun TalksTab(friends: List<FriendItem>, onOpenChat: (FriendItem) -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 8.dp)) {
        items(friends, key = { it.id }) { friend ->
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onOpenChat(friend) }.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarCircle(name = friend.name)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(friend.name, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text(friend.lastTime, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Spacer(Modifier.height(2.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = friend.lastMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (friend.unread > 0) {
                            Spacer(Modifier.width(8.dp))
                            Box(modifier = Modifier.clip(CircleShape).background(AccentTeal).padding(horizontal = 7.dp, vertical = 2.dp)) {
                                Text(friend.unread.toString(), style = MaterialTheme.typography.labelSmall, color = BgDark, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = Color(0xFF1F2730), modifier = Modifier.padding(start = 68.dp))
        }
    }
}

@Composable
private fun SettingsRootTab(
    selfId: String,
    verifiedFriendCount: Int,
    onOpenMessageNotifSettings: () -> Unit,
    onCopyId: () -> Unit,
    onShowQr: () -> Unit
) {
    var copiedNotice by remember { mutableStateOf(false) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 12.dp)) {
        item {
            Text(
                text = "E2EE (secp256r1 / AES-GCM) ・ 既読なし ・ リレー非保存",
                style = MaterialTheme.typography.labelSmall,
                color = AccentTeal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
            )
            HorizontalDivider(color = Color(0xFF1F2730))
        }
        item {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("自分の端末ID（初回固定・保存）", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Text(selfId, style = MaterialTheme.typography.bodyMedium, color = AccentTeal)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onCopyId(); copiedNotice = true },
                        colors = ButtonDefaults.buttonColors(containerColor = BubblePeer, contentColor = TextPrimary)
                    ) {
                        Icon(Icons.Default.ContentCopy, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (copiedNotice) "コピー済み" else "コピー")
                    }
                    OutlinedButton(onClick = onShowQr, border = BorderStroke(1.dp, AccentTeal)) {
                        Icon(Icons.Default.QrCode2, null, tint = AccentTeal, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("QRを表示", color = AccentTeal)
                    }
                }
            }
            HorizontalDivider(color = Color(0xFF1F2730))
        }
        item {
            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clickable(onClick = onOpenMessageNotifSettings)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("メッセージ・通知設定", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(2.dp))
                        Text("消えるメッセージ・写真保存・通知プレビュー", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = TextMuted
                    )
                }
            }
            HorizontalDivider(color = Color(0xFF1F2730))
        }
        item {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text("QR認証済み友達数: ${verifiedFriendCount}人", color = TextPrimary, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(2.dp))
                Text("リレー通信: $RELAY_BASE_URL（E2EE・写真・通知対応）", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
            HorizontalDivider(color = Color(0xFF1F2730))
        }
    }
}

@Composable
private fun MessageNotifSettingsScreen(
    savePhotosEnabled: Boolean,
    notifPreviewEnabled: Boolean,
    disappearingEnabled: Boolean,
    disappearingTtlHours: Int,
    onToggleSavePhotos: (Boolean) -> Unit,
    onToggleNotifPreview: (Boolean) -> Unit,
    onToggleDisappearing: (Boolean) -> Unit,
    onSelectDisappearingTtl: (Int) -> Unit
) {
    var showTtlDialog by remember { mutableStateOf(false) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 12.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("消えるメッセージ（鍵破棄）", color = TextPrimary, fontWeight = FontWeight.Medium)
                    Text(
                        text = if (disappearingEnabled && disappearingTtlHours > 0) "ON（${ttlLabel(disappearingTtlHours)}でDEK破棄・削除）" else "OFF（期限なし）",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
                Switch(checked = disappearingEnabled && disappearingTtlHours > 0, onCheckedChange = onToggleDisappearing)
            }
            Row(
                modifier = Modifier.fillMaxWidth().clickable { showTtlDialog = true }.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("次の期間が経ったら破棄", color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                Text(ttlLabel(if (disappearingEnabled) disappearingTtlHours else 0), color = AccentTeal, fontWeight = FontWeight.SemiBold)
            }
            HorizontalDivider(color = Color(0xFF1F2730))
        }
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("受信写真を端末に保存", color = TextPrimary, fontWeight = FontWeight.Medium)
                    Text(if (savePhotosEnabled) "ON（Pictures/PRIMA に保存）" else "OFF（アプリ内表示のみ）", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
                Switch(checked = savePhotosEnabled, onCheckedChange = onToggleSavePhotos)
            }
            HorizontalDivider(color = Color(0xFF1F2730))
        }
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("通知プレビューを表示", color = TextPrimary, fontWeight = FontWeight.Medium)
                    Text(if (notifPreviewEnabled) "ON（送信者名と本文を表示）" else "OFF（内容を隠す）", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
                Switch(checked = notifPreviewEnabled, onCheckedChange = onToggleNotifPreview)
            }
            HorizontalDivider(color = Color(0xFF1F2730))
        }
    }

    if (showTtlDialog) {
        val options = listOf(24, 168, 0)
        AlertDialog(
            onDismissRequest = { showTtlDialog = false },
            containerColor = SurfaceDark,
            title = { Text("消えるメッセージの期間", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    options.forEach { hours ->
                        TextButton(
                            onClick = {
                                onSelectDisappearingTtl(hours)
                                showTtlDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(ttlLabel(hours), color = if (hours == disappearingTtlHours) AccentTeal else TextPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTtlDialog = false }) { Text("閉じる", color = TextMuted) }
            }
        )
    }
}

@Composable
private fun ChatRoomScreen(
    friend: FriendItem,
    safetyNumber: String,
    messages: List<ChatMessage>,
    onBack: () -> Unit,
    onPickImage: () -> Unit,
    onSend: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Scaffold(
        containerColor = BgDark,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(color = SurfaceDark, modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                Row(modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "戻る", tint = TextPrimary) }
                    AvatarCircle(name = friend.name)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(friend.name, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "${friend.id}  |  鍵: $safetyNumber",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(color = SurfaceDark, modifier = Modifier.fillMaxWidth().navigationBarsPadding().imePadding()) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPickImage) { Icon(Icons.Default.Image, "写真送信", tint = AccentTeal) }
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("メッセージ（E2EE）", color = TextMuted) },
                        modifier = Modifier.weight(1f),
                        maxLines = 4,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentTeal,
                            unfocusedBorderColor = Color(0xFF394452),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    Spacer(Modifier.width(6.dp))
                    IconButton(
                        onClick = { if (draft.isNotBlank()) { onSend(draft); draft = "" } },
                        modifier = Modifier.size(48.dp).clip(CircleShape).background(AccentTeal)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, "送信", tint = BgDark)
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { "${it.msgId}-${it.time}-${it.isMine}" }) { msg ->
                val bitmap = remember(msg.imageB64) { decodeBitmapBase64(msg.imageB64) }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (msg.isMine) Arrangement.End else Arrangement.Start) {
                    Surface(
                        color = if (msg.isMine) BubbleMine else BubblePeer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.padding(start = if (msg.isMine) 56.dp else 0.dp, end = if (msg.isMine) 0.dp else 56.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp).clip(RoundedCornerShape(10.dp))
                                )
                                Spacer(Modifier.height(4.dp))
                            }
                            Text(msg.text, color = TextPrimary)
                            Spacer(Modifier.height(2.dp))
                            Text(msg.time, style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.align(Alignment.End))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AvatarCircle(name: String) {
    val initial = name.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF2B3642)), contentAlignment = Alignment.Center) {
        Text(initial, color = AccentTeal, fontWeight = FontWeight.Bold)
    }
}
