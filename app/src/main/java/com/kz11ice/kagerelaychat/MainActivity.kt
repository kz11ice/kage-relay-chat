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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.SentimentSatisfied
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.File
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
import java.util.Arrays
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference
import javax.crypto.Cipher
import javax.crypto.KeyAgreement
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlin.coroutines.resume
import kotlin.math.abs

// PRIMA カラー（ダーク × ブルーバイオレット）
private val BgDark = Color(0xFF0A0C12)
private val SurfaceDark = Color(0xFF131722)
private val CardActiveBrush = Brush.horizontalGradient(
    colors = listOf(Color(0xFF241C69), Color(0xFF3530A8))
)
private val AccentTeal = Color(0xFF5042F9)
private val BubbleMine = Color(0xFF1D2436)      // 左側：自分
private val BubblePeer = Color(0xFF242894)      // 右側：相手（濃いブルー）
private val TextPrimary = Color(0xFFF1F5F9)
private val TextMuted = Color(0xFF94A3B8)
private val DividerLight = Color(0xFF22283A)
private val BorderLight = Color(0xFF2E3752)
private val PurgeTitleRed = Color(0xFFEF4444)
private val PurgeBodyRed = Color(0xFFF87171)

private val AvatarBgPalette = listOf(
    Color(0xFF2B357A),
    Color(0xFF1E4D3B),
    Color(0xFF5A3D1E),
    Color(0xFF5C2444),
    Color(0xFF3E2973),
    Color(0xFF1A4B5C),
    Color(0xFF5C331C),
    Color(0xFF2E3B78)
)

private val AvatarTextPalette = listOf(
    Color(0xFFC7D2FE),
    Color(0xFF86EFAC),
    Color(0xFFFDE68A),
    Color(0xFFF9A8D4),
    Color(0xFFD8B4FE),
    Color(0xFF67E8F9),
    Color(0xFFFDBA74),
    Color(0xFFA5B4FC)
)

private const val RELAY_BASE_URL = "https://kage-relay-chat.anonymous-jp1306.workers.dev"
private const val NOTIF_CHANNEL_ID = "prima_msg_high"
private const val POLL_SKIP_DELAY_MS = 500L
private const val SEEN_MSG_ID_LIMIT = 500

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
    val imageB64: String? = null,
    val dekId: String = "",
    val imgDekId: String = ""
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
private const val KEY_SEEN_MSG_IDS = "seen_msg_ids_v1"
private const val KEY_DEK_RING = "dek_ring_v1"
private const val KEY_PURGED_LOCKOUT = "purged_lockout_v1"

private val sendExecutor = Executors.newSingleThreadExecutor()
private val pollExecutor = Executors.newSingleThreadExecutor()
private val mainHandler = Handler(Looper.getMainLooper())
private val pollGeneration = AtomicLong(0L)
private val pollInFlight = AtomicBoolean(false)

private sealed interface PollResult {
    data class Success(val bodies: List<String>) : PollResult
    data class HttpError(val code: Int) : PollResult
    data object NetworkError : PollResult
    data object Cancelled : PollResult
    data object Skipped : PollResult
}

private fun nextPollDelayMs(consecutiveFailures: Int): Long = when {
    consecutiveFailures <= 0 -> 3_000L
    consecutiveFailures == 1 -> 6_000L
    consecutiveFailures == 2 -> 12_000L
    else -> 30_000L
}

private fun newMsgId(): String = UUID.randomUUID().toString()

private fun isPurgedLocked(context: Context): Boolean =
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getBoolean(KEY_PURGED_LOCKOUT, false)

private fun deleteChildrenRecursively(dir: File?) {
    if (dir == null || !dir.exists()) return
    val children = dir.listFiles() ?: return
    for (child in children) {
        if (child.isDirectory) {
            child.deleteRecursively()
        } else {
            try {
                child.delete()
            } catch (_: Exception) {
            }
        }
    }
}

private fun purgeAppFileCaches(context: Context) {
    deleteChildrenRecursively(context.cacheDir)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
        deleteChildrenRecursively(context.codeCacheDir)
    }
    deleteChildrenRecursively(context.filesDir)
    deleteChildrenRecursively(context.externalCacheDir)
}

private fun loadDekRing(context: Context): MutableMap<String, ByteArray> {
    val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_DEK_RING, null) ?: return mutableMapOf()
    return try {
        val obj = JSONObject(raw)
        val out = mutableMapOf<String, ByteArray>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val b64 = obj.optString(k, "")
            if (b64.isNotBlank()) {
                out[k] = Base64.decode(b64, Base64.NO_WRAP)
            }
        }
        out
    } catch (_: Exception) {
        mutableMapOf()
    }
}

private fun saveDekRing(context: Context, ring: Map<String, ByteArray>) {
    val obj = JSONObject()
    ring.forEach { (k, bytes) ->
        obj.put(k, Base64.encodeToString(bytes, Base64.NO_WRAP))
    }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_DEK_RING, obj.toString())
        .apply()
}

private fun createDek(context: Context, ring: MutableMap<String, ByteArray>): Pair<String, ByteArray> {
    val id = UUID.randomUUID().toString()
    val key = ByteArray(32).also { SecureRandom().nextBytes(it) }
    ring[id] = key
    saveDekRing(context, ring)
    return id to key
}

private fun shredDek(context: Context, ring: MutableMap<String, ByteArray>, dekId: String) {
    if (dekId.isBlank()) return
    ring.remove(dekId)?.let { Arrays.fill(it, 0.toByte()) }
    saveDekRing(context, ring)
}

private fun shredAllDeks(context: Context, ring: MutableMap<String, ByteArray>) {
    ring.values.forEach { Arrays.fill(it, 0.toByte()) }
    ring.clear()
    saveDekRing(context, ring)
}

private fun encryptWithDek(dekBytes: ByteArray, plainBytes: ByteArray): Pair<String, String>? {
    return try {
        val key = SecretKeySpec(dekBytes, "AES")
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
        val ct = cipher.doFinal(plainBytes)
        Base64.encodeToString(iv, Base64.NO_WRAP) to Base64.encodeToString(ct, Base64.NO_WRAP)
    } catch (_: Exception) {
        null
    }
}

private fun decryptWithDek(dekBytes: ByteArray?, ivB64: String, ctB64: String): ByteArray? {
    if (dekBytes == null || ivB64.isBlank() || ctB64.isBlank()) return null
    return try {
        val key = SecretKeySpec(dekBytes, "AES")
        val iv = Base64.decode(ivB64, Base64.NO_WRAP)
        val ct = Base64.decode(ctB64, Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        cipher.doFinal(ct)
    } catch (_: Exception) {
        null
    }
}

private fun loadSeenMsgIds(context: Context): ArrayDeque<String> {
    val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_SEEN_MSG_IDS, null) ?: return ArrayDeque()
    return try {
        val arr = JSONArray(raw)
        ArrayDeque<String>(arr.length()).apply {
            for (i in 0 until arr.length()) {
                val id = arr.optString(i, "")
                if (id.isNotBlank()) addLast(id)
            }
        }
    } catch (_: Exception) {
        ArrayDeque()
    }
}

private fun saveSeenMsgIds(context: Context, queue: ArrayDeque<String>) {
    val arr = JSONArray().apply { queue.forEach { put(it) } }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_SEEN_MSG_IDS, arr.toString())
        .apply()
}

private fun isDuplicateAndRecordMsgId(
    context: Context,
    seenQueue: ArrayDeque<String>,
    seenSet: MutableSet<String>,
    msgId: String
): Boolean {
    if (msgId.isBlank()) return false
    if (seenSet.contains(msgId)) return true
    seenSet.add(msgId)
    seenQueue.addLast(msgId)
    while (seenQueue.size > SEEN_MSG_ID_LIMIT) {
        val evicted = seenQueue.removeFirst()
        seenSet.remove(evicted)
    }
    saveSeenMsgIds(context, seenQueue)
    return false
}

private fun computeSafetyNumber(
    selfId: String,
    selfPubB64: String,
    peerId: String,
    peerPubB64: String
): String {
    val a = "${normalizeId(selfId)}|${selfPubB64.trim()}"
    val b = "${normalizeId(peerId)}|${peerPubB64.trim()}"
    val pair = if (a <= b) "$a::$b" else "$b::$a"
    val digest = MessageDigest.getInstance("SHA-256").digest(pair.toByteArray(Charsets.UTF_8))
    val digits = buildString(16) {
        for (i in 0 until 8) {
            val v = ((digest[i * 2].toInt() and 0xFF) shl 8) or (digest[i * 2 + 1].toInt() and 0xFF)
            append((v % 100).toString().padStart(2, '0'))
        }
    }
    return "${digits.substring(0, 4)}-${digits.substring(4, 8)}-${digits.substring(8, 12)}-${digits.substring(12, 16)}"
}

private fun buildPrimaQrPayload(selfId: String, pubKeyB64: String): String =
    "PRIMA:1:$selfId:$pubKeyB64"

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
    return try {
        val decoded = Base64.decode(pub, Base64.NO_WRAP)
        KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(decoded))
        ParsedPrimaQr(id, pub)
    } catch (_: Exception) {
        null
    }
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
    if (isPurgedLocked(context)) return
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
    if (prefs.getBoolean(KEY_PURGED_LOCKOUT, false)) return ""
    val existing = prefs.getString(KEY_SELF_ID, null)
    if (!existing.isNullOrBlank()) return existing
    val newId = generateStrongId()
    prefs.edit().putString(KEY_SELF_ID, newId).apply()
    return newId
}

private fun getOrCreateSelfKeyPair(context: Context): Pair<PrivateKey?, String> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    if (prefs.getBoolean(KEY_PURGED_LOCKOUT, false)) return null to ""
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

private fun encryptBytesForPeer(selfPrivate: PrivateKey, peerPubB64: String, plainBytes: ByteArray): JSONObject? {
    val key = deriveSharedAesKey(selfPrivate, peerPubB64) ?: return null
    return try {
        val iv = ByteArray(12)
        SecureRandom().nextBytes(iv)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
        val ct = cipher.doFinal(plainBytes)
        JSONObject().apply {
            put("iv", Base64.encodeToString(iv, Base64.NO_WRAP))
            put("ct", Base64.encodeToString(ct, Base64.NO_WRAP))
        }
    } catch (_: Exception) {
        null
    }
}

private fun decryptBytesFromPeer(selfPrivate: PrivateKey, peerPubB64: String, ivB64: String, ctB64: String): ByteArray? {
    val key = deriveSharedAesKey(selfPrivate, peerPubB64) ?: return null
    return try {
        val iv = Base64.decode(ivB64, Base64.NO_WRAP)
        val ct = Base64.decode(ctB64, Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        cipher.doFinal(ct)
    } catch (_: Exception) {
        null
    }
}

private fun encryptForPeer(selfPrivate: PrivateKey, peerPubB64: String, plainText: String): JSONObject? =
    encryptBytesForPeer(selfPrivate, peerPubB64, plainText.toByteArray(Charsets.UTF_8))

private fun decryptFromPeer(selfPrivate: PrivateKey, peerPubB64: String, ivB64: String, ctB64: String): String? =
    decryptBytesFromPeer(selfPrivate, peerPubB64, ivB64, ctB64)?.toString(Charsets.UTF_8)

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

private fun sendRelayPacket(context: Context, toId: String, bodyJson: JSONObject) {
    if (isPurgedLocked(context)) return
    sendExecutor.execute {
        if (isPurgedLocked(context)) return@execute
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
        } finally {
            conn?.disconnect()
        }
    }
}

private suspend fun pollRelayResult(context: Context, boxId: String, generation: Long): PollResult {
    if (isPurgedLocked(context) || boxId.isBlank()) return PollResult.Cancelled
    if (!pollInFlight.compareAndSet(false, true)) {
        return PollResult.Skipped
    }

    val cancelledFlag = AtomicBoolean(false)
    val connRef = AtomicReference<HttpURLConnection?>(null)
    val settled = AtomicBoolean(false)
    var submittedToExecutor = false

    return try {
        suspendCancellableCoroutine { cont ->
            fun finishOnce(result: PollResult): Boolean {
                if (settled.get()) return false
                val isValid = !cancelledFlag.get() &&
                    pollGeneration.get() == generation &&
                    cont.isActive &&
                    !isPurgedLocked(context)
                val finalResult = if (isValid) result else PollResult.Cancelled
                if (!settled.compareAndSet(false, true)) return false
                if (cont.isActive) {
                    cont.resume(finalResult)
                    return true
                }
                return false
            }

            cont.invokeOnCancellation {
                cancelledFlag.set(true)
                try {
                    connRef.getAndSet(null)?.disconnect()
                } catch (_: Exception) {
                }
                finishOnce(PollResult.Cancelled)
            }

            if (!cont.isActive || cancelledFlag.get() || pollGeneration.get() != generation || isPurgedLocked(context)) {
                finishOnce(PollResult.Cancelled)
                return@suspendCancellableCoroutine
            }

            try {
                submittedToExecutor = true
                pollExecutor.execute {
                    var conn: HttpURLConnection? = null
                    try {
                        if (cancelledFlag.get() || pollGeneration.get() != generation || isPurgedLocked(context)) {
                            finishOnce(PollResult.Cancelled)
                            return@execute
                        }
                        val bodies = mutableListOf<String>()
                        val encoded = URLEncoder.encode(boxId, "UTF-8")
                        val url = URL("$RELAY_BASE_URL/poll?box=$encoded")
                        conn = (url.openConnection() as HttpURLConnection).apply {
                            requestMethod = "GET"
                            connectTimeout = 8000
                            readTimeout = 8000
                        }
                        connRef.set(conn)

                        if (cancelledFlag.get() || pollGeneration.get() != generation || isPurgedLocked(context)) {
                            finishOnce(PollResult.Cancelled)
                            return@execute
                        }
                        val code = conn.responseCode
                        if (code !in 200..299) {
                            finishOnce(PollResult.HttpError(code))
                            return@execute
                        }
                        val text = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                        val arr = JSONObject(text).optJSONArray("messages")
                        if (arr != null) {
                            for (i in 0 until arr.length()) {
                                val b = arr.optJSONObject(i)?.optString("body", "").orEmpty()
                                if (b.isNotBlank()) bodies.add(b)
                            }
                        }
                        finishOnce(PollResult.Success(bodies))
                    } catch (_: Exception) {
                        if (cancelledFlag.get() || pollGeneration.get() != generation || isPurgedLocked(context)) {
                            finishOnce(PollResult.Cancelled)
                        } else {
                            finishOnce(PollResult.NetworkError)
                        }
                    } finally {
                        connRef.set(null)
                        try {
                            conn?.disconnect()
                        } catch (_: Exception) {
                        }
                        pollInFlight.set(false)
                    }
                }
            } catch (_: Exception) {
                submittedToExecutor = false
                pollInFlight.set(false)
                finishOnce(PollResult.NetworkError)
            }
        }
    } finally {
        if (!submittedToExecutor) {
            pollInFlight.set(false)
        }
    }
}

private fun saveStateDekEncrypted(
    context: Context,
    dekRing: MutableMap<String, ByteArray>,
    friends: List<FriendItem>,
    messagesByFriend: Map<String, List<ChatMessage>>,
    pendingRequests: List<PendingRequest>
) {
    if (isPurgedLocked(context)) return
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
                        val dekBytes = dekRing[m.dekId]
                        val encText = if (dekBytes != null) {
                            encryptWithDek(dekBytes, m.text.toByteArray(Charsets.UTF_8))
                        } else {
                            null
                        }
                        val msgObj = JSONObject().apply {
                            put("msgId", m.msgId)
                            put("isMine", m.isMine)
                            put("time", m.time)
                            put("dekId", m.dekId)
                            if (encText != null) {
                                put("iv", encText.first)
                                put("ct", encText.second)
                            }
                            if (!m.imageB64.isNullOrBlank()) {
                                val imgBytes = try {
                                    Base64.decode(m.imageB64, Base64.NO_WRAP)
                                } catch (_: Exception) {
                                    null
                                }
                                val imgDekBytes = dekRing[m.imgDekId]
                                val encImg = if (imgBytes != null && imgDekBytes != null) {
                                    encryptWithDek(imgDekBytes, imgBytes)
                                } else {
                                    null
                                }
                                if (encImg != null) {
                                    put("imgDekId", m.imgDekId)
                                    put("imgIv", encImg.first)
                                    put("imgCt", encImg.second)
                                }
                            }
                        }
                        put(msgObj)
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

private fun loadStateDekDecrypted(
    context: Context,
    dekRing: Map<String, ByteArray>
): LoadedState? {
    if (isPurgedLocked(context)) return null
    val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_STATE_JSON, null) ?: return null
    return try {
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
            val decodedList = mutableListOf<ChatMessage>()
            for (i in 0 until arr.length()) {
                val m = arr.getJSONObject(i)
                val dekId = m.optString("dekId", "")
                val iv = m.optString("iv", "")
                val ct = m.optString("ct", "")
                val decBytes = decryptWithDek(dekRing[dekId], iv, ct) ?: continue
                val text = decBytes.toString(Charsets.UTF_8)

                val imgDekId = m.optString("imgDekId", "")
                val imgIv = m.optString("imgIv", "")
                val imgCt = m.optString("imgCt", "")
                val imgBytes = if (imgDekId.isNotBlank()) {
                    decryptWithDek(dekRing[imgDekId], imgIv, imgCt)
                } else {
                    null
                }
                val imgB64 = imgBytes?.let { Base64.encodeToString(it, Base64.NO_WRAP) }

                decodedList.add(
                    ChatMessage(
                        msgId = m.optString("msgId", UUID.randomUUID().toString()),
                        text = text,
                        isMine = m.optBoolean("isMine", true),
                        time = m.optString("time", ""),
                        imageB64 = imgB64,
                        dekId = dekId,
                        imgDekId = if (imgBytes != null) imgDekId else ""
                    )
                )
            }
            messagesByFriend[k] = decodedList
        }
        LoadedState(friends, messagesByFriend, pending)
    } catch (_: Exception) {
        null
    }
}

private fun ensureAuthToken(context: Context, authTokens: MutableMap<String, String>, id: String) {
    if (isPurgedLocked(context)) return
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

private fun executePurgeLockout(
    context: Context,
    dekRing: MutableMap<String, ByteArray>,
    peerPubKeys: MutableMap<String, String>,
    authTokens: MutableMap<String, String>,
    seenMsgQueue: ArrayDeque<String>,
    seenMsgSet: MutableSet<String>
) {
    pollGeneration.incrementAndGet()
    shredAllDeks(context, dekRing)
    peerPubKeys.clear()
    authTokens.clear()
    seenMsgQueue.clear()
    seenMsgSet.clear()

    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    nm.cancelAll()

    purgeAppFileCaches(context)

    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit()
        .clear()
        .putBoolean(KEY_PURGED_LOCKOUT, true)
        .commit()
}

class MainActivity : ComponentActivity() {
    private var incomingQrText by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!isPurgedLocked(this)) {
            ensureNotificationChannel(this)
            incomingQrText = extractIncomingQrText(intent)
        }
        setContent {
            MaterialTheme(colorScheme = PrimaDarkScheme) {
                PrimaApp(
                    incomingQr = incomingQrText,
                    onConsumeIncomingQr =
