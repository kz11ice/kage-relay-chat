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
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PhotoCamera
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
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.InvertedLuminanceSource
import com.google.zxing.LuminanceSource
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.GlobalHistogramBinarizer
import com.google.zxing.common.HybridBinarizer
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
import java.nio.ByteBuffer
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
import java.util.concurrent.TimeUnit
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
    val text: String,
    val isMine: Boolean,
    val time: String,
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

private val networkExecutor = Executors.newSingleThreadExecutor()
private val scanExecutor = Executors.newSingleThreadExecutor()
private val mainHandler = Handler(Looper.getMainLooper())

private fun buildPrimaQrPayload(selfId: String, pubKeyB64: String): String =
    "PRIMA:1:$selfId:$pubKeyB64"

private fun parsePrimaQrPayload(raw: String): ParsedPrimaQr? {
    val parts = raw.trim().split(":", limit = 4)
    if (parts.size != 4) return null
    if (parts[0] != "PRIMA" || parts[1] != "1") return null
    val id = normalizeId(parts[2])
    val pub = parts[3].trim()
    if (!isValidRelayId(id) || pub.isBlank()) return null
    return try {
        val decoded = Base64.decode(pub, Base64.NO_WRAP)
        val kf = KeyFactory.getInstance("EC")
        kf.generatePublic(X509EncodedKeySpec(decoded))
        ParsedPrimaQr(id, pub)
    } catch (_: Exception) {
        null
    }
}

private fun generateQrBitmap(payload: String, sizePx: Int = 640): Bitmap? {
    return try {
        val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, sizePx, sizePx)
        val bmp = Bitmap.createBitmap(matrix.width, matrix.height, Bitmap.Config.ARGB_8888)
        for (x in 0 until matrix.width) {
            for (y in 0 until matrix.height) {
                bmp.setPixel(
                    x,
                    y,
                    if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                )
            }
        }
        bmp
    } catch (_: Exception) {
        null
    }
}

private fun extractFullRotatedYuv(
    yBuffer: ByteBuffer,
    width: Int,
    height: Int,
    rowStride: Int,
    rotationDegrees: Int
): Triple<ByteArray, Int, Int>? {
    if (width <= 0 || height <= 0 || rowStride <= 0) return null
    val copy = ByteArray(yBuffer.remaining())
    yBuffer.get(copy)

    val fullY = ByteArray(width * height)
    for (row in 0 until height) {
        val srcOffset = row * rowStride
        if (srcOffset + width > copy.size) return null
        System.arraycopy(copy, srcOffset, fullY, row * width, width)
    }

    return when (((rotationDegrees % 360) + 360) % 360) {
        90 -> {
            val out = ByteArray(width * height)
            for (y in 0 until height) {
                for (x in 0 until width) {
                    val nx = height - 1 - y
                    val ny = x
                    out[ny * height + nx] = fullY[y * width + x]
                }
            }
            Triple(out, height, width)
        }
        180 -> {
            val out = ByteArray(width * height)
            for (i in fullY.indices) {
                out[fullY.size - 1 - i] = fullY[i]
            }
            Triple(out, width, height)
        }
        270 -> {
            val out = ByteArray(width * height)
            for (y in 0 until height) {
                for (x in 0 until width) {
                    val nx = y
                    val ny = width - 1 - x
                    out[ny * height + nx] = fullY[y * width + x]
                }
            }
            Triple(out, height, width)
        }
        else -> Triple(fullY, width, height)
    }
}

private fun decodeQrFromLuminance(source: LuminanceSource, reader: MultiFormatReader): String? {
    val candidates = listOf(
        BinaryBitmap(HybridBinarizer(source)),
        BinaryBitmap(HybridBinarizer(InvertedLuminanceSource(source))),
        BinaryBitmap(GlobalHistogramBinarizer(source)),
        BinaryBitmap(GlobalHistogramBinarizer(InvertedLuminanceSource(source)))
    )
    return try {
        for (bitmap in candidates) {
            try {
                val text = reader.decodeWithState(bitmap).text
                if (!text.isNullOrBlank()) return text
            } catch (_: Exception) {
                // 次の二値化手法へフォールバック
            }
        }
        null
    } finally {
        reader.reset()
    }
}

private fun decodeQrFromBitmap(bitmap: Bitmap): String? {
    val w = bitmap.width
    val h = bitmap.height
    if (w <= 0 || h <= 0) return null
    val pixels = IntArray(w * h)
    bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
    val source = RGBLuminanceSource(w, h, pixels)
    val reader = MultiFormatReader().apply {
        setHints(
            mapOf(
                DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
                DecodeHintType.TRY_HARDER to true
            )
        )
    }
    return decodeQrFromLuminance(source, reader)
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
    val displayBody = if (showPreview) body else "新着メッセージがあります"
    val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Notification.Builder(context, NOTIF_CHANNEL_ID)
    } else {
        @Suppress("DEPRECATION")
        Notification.Builder(context).setPriority(Notification.PRIORITY_HIGH)
    }
    val notification = builder
        .setSmallIcon(R.drawable.app_icon)
        .setContentTitle(if (showPreview) title else "PRIMA")
        .setContentText(displayBody)
        .setAutoCancel(true)
        .setContentIntent(pi)
        .build()

    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    nm.notify(notifyId, notification)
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

private fun loadPeerPubKeys(context: Context): MutableMap<String, String> {
    val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_PEER_PUBKEYS, null) ?: return mutableMapOf()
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

private fun savePeerPubKeys(context: Context, map: Map<String, String>) {
    val obj = JSONObject()
    map.forEach { (k, v) -> obj.put(k, v) }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_PEER_PUBKEYS, obj.toString())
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

private fun compressUriToJpegBytes(context: Context, uri: android.net.Uri, maxSide: Int = 900, quality: Int = 70): ByteArray? {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val w = bounds.outWidth
        val h = bounds.outHeight
        if (w <= 0 || h <= 0) return null

        var sample = 1
        while (w / sample > maxSide * 2 || h / sample > maxSide * 2) {
            sample *= 2
        }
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

private fun loadAuthTokens(context: Context): MutableMap<String, String> {
    val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_AUTH_TOKENS, null) ?: return mutableMapOf()
    return try {
        val obj = JSONObject(raw)
        val out = mutableMapOf<String, String>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            out[k] = obj.optString(k, "")
        }
        out
    } catch (_: Exception) {
        mutableMapOf()
    }
}

private fun saveAuthTokens(context: Context, tokens: Map<String, String>) {
    val obj = JSONObject()
    tokens.forEach { (k, v) -> obj.put(k, v) }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_AUTH_TOKENS, obj.toString())
        .apply()
}

private fun sendRelayPacket(
    toId: String,
    bodyJson: JSONObject,
    onResult: (Boolean) -> Unit
) {
    networkExecutor.execute {
        var ok = false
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
            ok = conn.responseCode in 200..299
        } catch (_: Exception) {
            ok = false
        } finally {
            conn?.disconnect()
        }
        mainHandler.post { onResult(ok) }
    }
}

private fun pollRelayPackets(
    boxId: String,
    onMessages: (List<String>) -> Unit
) {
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
                val text = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use {
                    it.readText()
                }
                val root = JSONObject(text)
                val arr = root.optJSONArray("messages")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val item = arr.optJSONObject(i) ?: continue
                        val b = item.optString("body", "")
                        if (b.isNotBlank()) bodies.add(b)
                    }
                }
            }
        } catch (_: Exception) {
            // 通信失敗時は次のポーリングで再試行
        } finally {
            conn?.disconnect()
        }
        if (bodies.isNotEmpty()) {
            mainHandler.post { onMessages(bodies) }
        }
    }
}

private fun saveState(
    context: Context,
    friends: List<FriendItem>,
    messagesByFriend: Map<String, List<ChatMessage>>,
    pendingRequests: List<PendingRequest>
) {
    val root = JSONObject()
    val friendsArr = JSONArray()
    friends.forEach { f ->
        friendsArr.put(
            JSONObject().apply {
                put("id", f.id)
                put("name", f.name)
                put("lastMessage", f.lastMessage)
                put("lastTime", f.lastTime)
                put("unread", f.unread)
                put("verifiedQr", f.verifiedQr)
            }
        )
    }
    root.put("friends", friendsArr)

    val pendingArr = JSONArray()
    pendingRequests.forEach { p ->
        pendingArr.put(
            JSONObject().apply {
                put("fromId", p.fromId)
                put("fromName", p.fromName)
                put("fromPubKey", p.fromPubKey)
                put("time", p.time)
            }
        )
    }
    root.put("pendingRequests", pendingArr)

    val msgsObj = JSONObject()
    messagesByFriend.forEach { (friendId, list) ->
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("text", m.text)
                    put("isMine", m.isMine)
                    put("time", m.time)
                    if (!m.imageB64.isNullOrBlank()) put("img", m.imageB64)
                }
            )
        }
        msgsObj.put(friendId, arr)
    }
    root.put("messages", msgsObj)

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
        val root = JSONObject(raw)
        val friendsArr = root.optJSONArray("friends") ?: return null
        val friends = mutableListOf<FriendItem>()
        for (i in 0 until friendsArr.length()) {
            val o = friendsArr.getJSONObject(i)
            friends.add(
                FriendItem(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    lastMessage = o.optString("lastMessage", ""),
                    lastTime = o.optString("lastTime", ""),
                    unread = o.optInt("unread", 0),
                    verifiedQr = o.optBoolean("verifiedQr", false)
                )
            )
        }

        val pendingList = mutableListOf<PendingRequest>()
        val pendingArr = root.optJSONArray("pendingRequests")
        if (pendingArr != null) {
            for (i in 0 until pendingArr.length()) {
                val p = pendingArr.getJSONObject(i)
                pendingList.add(
                    PendingRequest(
                        fromId = p.getString("fromId"),
                        fromName = p.optString("fromName", p.getString("fromId")),
                        fromPubKey = p.optString("fromPubKey", ""),
                        time = p.optString("time", "")
                    )
                )
            }
        }

        val msgsObj = root.optJSONObject("messages") ?: JSONObject()
        val messagesByFriend = mutableMapOf<String, List<ChatMessage>>()
        val keys = msgsObj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val arr = msgsObj.optJSONArray(k) ?: continue
            val list = mutableListOf<ChatMessage>()
            for (i in 0 until arr.length()) {
                val m = arr.getJSONObject(i)
                list.add(
                    ChatMessage(
                        text = m.getString("text"),
                        isMine = m.optBoolean("isMine", true),
                        time = m.optString("time", ""),
                        imageB64 = m.optString("img", "").ifBlank { null }
                    )
                )
            }
            messagesByFriend[k] = list
        }
        LoadedState(friends, messagesByFriend, pendingList)
    } catch (_: Exception) {
        null
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ensureNotificationChannel(this)
        setContent {
            MaterialTheme(colorScheme = PrimaDarkScheme) {
                PrimaApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PrimaApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var savePhotosEnabled by remember { mutableStateOf(prefs.getBoolean(KEY_SAVE_PHOTOS, false)) }
    var notifPreviewEnabled by remember { mutableStateOf(prefs.getBoolean(KEY_NOTIF_PREVIEW, true)) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* 許可結果はOS設定で管理 */ }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val myInviteCode = remember { getOrCreateSelfId(context) }
    val keyPair = remember { getOrCreateSelfKeyPair(context) }
    val myPrivateKey = keyPair.first
    val myPublicKeyB64 = keyPair.second
    val myQrPayload = remember(myInviteCode, myPublicKeyB64) {
        buildPrimaQrPayload(myInviteCode, myPublicKeyB64)
    }
    val peerPubKeys = remember { loadPeerPubKeys(context) }
    val authTokens = remember { loadAuthTokens(context) }

    val loaded = remember { loadState(context) }

    var currentTab by remember { mutableStateOf(MainTab.TALKS) }
    var activeChatFriendId by remember { mutableStateOf<String?>(null) }
    var showAddSheet by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }
    var showQrScanner by remember { mutableStateOf(false) }
    var scannedCandidate by remember { mutableStateOf<ParsedPrimaQr?>(null) }
    var copiedNotice by remember { mutableStateOf(false) }
    var messagesVersion by remember { mutableIntStateOf(0) }

    val friends = remember {
        mutableStateListOf<FriendItem>().apply {
            if (loaded != null && loaded.friends.isNotEmpty()) {
                addAll(loaded.friends)
            }
        }
    }

    val pendingRequests = remember {
        mutableStateListOf<PendingRequest>().apply {
            if (loaded != null) {
                addAll(loaded.pendingRequests)
            }
        }
    }

    val messagesByFriend = remember {
        mutableMapOf<String, MutableList<ChatMessage>>().apply {
            if (loaded != null) {
                loaded.messagesByFriend.forEach { (k, v) ->
                    put(k, v.toMutableList())
                }
            }
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        showAddSheet = false
        if (granted) {
            showQrScanner = true
        } else {
            showQrScanner = false
            scope.launch {
                snackbarHostState.showSnackbar("カメラが拒否されたため友達画面に戻りました")
            }
        }
    }

    fun requestQrScan() {
        showAddSheet = false
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            showQrScanner = true
        } else {
            cameraPermLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(myInviteCode) {
        while (true) {
            pollRelayPackets(myInviteCode) { rawBodies ->
                var changed = false
                rawBodies.forEach { raw ->
                    val json = try {
                        JSONObject(raw)
                    } catch (_: Exception) {
                        null
                    } ?: return@forEach

                    val type = json.optString("type", "")
                    val fromId = normalizeId(json.optString("fromId", ""))
                    if (fromId.isEmpty() || fromId == myInviteCode) return@forEach

                    when (type) {
                        "friend_request" -> {
                            val fromName = json.optString("fromName", "").ifBlank { "Friend-${fromId.takeLast(4)}" }
                            val fromPub = json.optString("pubKey", "")
                            val existingPub = peerPubKeys[fromId]
                            if (!existingPub.isNullOrBlank() && fromPub.isNotBlank() && existingPub != fromPub) {
                                return@forEach
                            }
                            if (friends.none { it.id == fromId } && pendingRequests.none { it.fromId == fromId }) {
                                pendingRequests.add(0, PendingRequest(fromId, fromName, fromPub, nowTimeString()))
                                showLocalNotification(
                                    context,
                                    "友達申請",
                                    "${fromName}から申請が届きました",
                                    fromId.hashCode(),
                                    notifPreviewEnabled
                                )
                                changed = true
                            }
                        }
                        "friend_accept" -> {
                            val fromName = json.optString("fromName", "").ifBlank { "Friend-${fromId.takeLast(4)}" }
                            val fromPub = json.optString("pubKey", "")
                            val existingPub = peerPubKeys[fromId]
                            if (!existingPub.isNullOrBlank() && fromPub.isNotBlank() && existingPub != fromPub) {
                                return@forEach
                            }
                            if (fromPub.isNotBlank()) {
                                peerPubKeys[fromId] = fromPub
                                savePeerPubKeys(context, peerPubKeys)
                            }
                            val idx = friends.indexOfFirst { it.id == fromId }
                            if (idx >= 0) {
                                friends[idx] = friends[idx].copy(
                                    lastMessage = "E2EE鍵交換完了・相互追加済み",
                                    lastTime = nowTimeString()
                                )
                            } else {
                                friends.add(
                                    0,
                                    FriendItem(fromId, fromName, "E2EE鍵交換完了・相互追加済み", nowTimeString(), 0, false)
                                )
                            }
                            if (!authTokens.containsKey(fromId)) {
                                authTokens[fromId] = generateAuthToken()
                                saveAuthTokens(context, authTokens)
                            }
                            changed = true
                        }
                        "img_e2ee" -> {
                            val senderFriend = friends.firstOrNull { it.id == fromId }
                            if (senderFriend == null || !senderFriend.verifiedQr) {
                                return@forEach
                            }
                            val peerPub = peerPubKeys[fromId]
                            val iv = json.optString("iv", "")
                            val ct = json.optString("ct", "")
                            val decBytes = if (!peerPub.isNullOrBlank() && iv.isNotBlank() && ct.isNotBlank()) {
                                decryptBytesFromPeer(myPrivateKey, peerPub, iv, ct)
                            } else {
                                null
                            }
                            val timeStr = nowTimeString()
                            val thread = messagesByFriend.getOrPut(fromId) { mutableListOf() }
                            if (decBytes != null) {
                                val saved = if (savePhotosEnabled) saveJpegToGallery(context, decBytes) else false
                                val label = if (saved) "写真（保存済み）" else "写真（保存なし）"
                                val imgB64 = Base64.encodeToString(decBytes, Base64.NO_WRAP)
                                thread.add(ChatMessage(label, false, timeStr, imageB64 = imgB64))
                                messagesVersion += 1
                                val idx = friends.indexOfFirst { it.id == fromId }
                                val senderName = if (idx >= 0) friends[idx].name else "Friend-${fromId.takeLast(4)}"
                                if (idx >= 0) {
                                    val unread = if (activeChatFriendId == fromId) 0 else friends[idx].unread + 1
                                    friends[idx] = friends[idx].copy(
                                        lastMessage = "[写真]",
                                        lastTime = timeStr,
                                        unread = unread
                                    )
                                }
                                if (activeChatFriendId != fromId) {
                                    showLocalNotification(
                                        context,
                                        senderName,
                                        "写真が届きました",
                                        fromId.hashCode(),
                                        notifPreviewEnabled
                                    )
                                }
                            } else {
                                thread.add(ChatMessage("[写真復号不可：鍵不一致または未交換]", false, timeStr))
                                messagesVersion += 1
                            }
                            changed = true
                        }
                        "msg_e2ee" -> {
                            val senderFriend = friends.firstOrNull { it.id == fromId }
                            if (senderFriend == null || !senderFriend.verifiedQr) {
                                return@forEach
                            }
                            val peerPub = peerPubKeys[fromId]
                            val iv = json.optString("iv", "")
                            val ct = json.optString("ct", "")
                            val text = if (!peerPub.isNullOrBlank() && iv.isNotBlank() && ct.isNotBlank()) {
                                decryptFromPeer(myPrivateKey, peerPub, iv, ct) ?: "[復号失敗：鍵不一致]"
                            } else {
                                "[復号不可：公開鍵未交換]"
                            }
                            val timeStr = nowTimeString()
                            val thread = messagesByFriend.getOrPut(fromId) { mutableListOf() }
                            thread.add(ChatMessage(text, false, timeStr))
                            messagesVersion += 1
                            val idx = friends.indexOfFirst { it.id == fromId }
                            val senderName = if (idx >= 0) friends[idx].name else "Friend-${fromId.takeLast(4)}"
                            if (idx >= 0) {
                                val unread = if (activeChatFriendId == fromId) 0 else friends[idx].unread + 1
                                friends[idx] = friends[idx].copy(
                                    lastMessage = text,
                                    lastTime = timeStr,
                                    unread = unread
                                )
                            }
                            if (activeChatFriendId != fromId) {
                                showLocalNotification(
                                    context,
                                    senderName,
                                    text,
                                    fromId.hashCode(),
                                    notifPreviewEnabled
                                )
                            }
                            changed = true
                        }
                        "msg" -> {
                            // フェイルクローズ：平文フォールバックパケットは破棄
                        }
                    }
                }
                if (changed) {
                    saveState(context, friends, messagesByFriend, pendingRequests)
                }
            }
            delay(3000)
        }
    }

    val activeFriend = friends.firstOrNull { it.id == activeChatFriendId }

    if (activeFriend != null) {
        BackHandler {
            activeChatFriendId = null
            currentTab = MainTab.TALKS
        }
        val threadSnapshot = remember(activeFriend.id, messagesVersion) {
            messagesByFriend[activeFriend.id].orEmpty().toList()
        }
        val photoPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            if (!activeFriend.verifiedQr) {
                scope.launch { snackbarHostState.showSnackbar("相互QRスキャン完了後に送信できます") }
                return@rememberLauncherForActivityResult
            }
            val peerPub = peerPubKeys[activeFriend.id] ?: return@rememberLauncherForActivityResult
            val jpegBytes = compressUriToJpegBytes(context, uri) ?: return@rememberLauncherForActivityResult
            val enc = encryptBytesForPeer(myPrivateKey, peerPub, jpegBytes) ?: return@rememberLauncherForActivityResult
            val timeStr = nowTimeString()
            val imgB64 = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
            val thread = messagesByFriend.getOrPut(activeFriend.id) { mutableListOf() }
            thread.add(ChatMessage("写真（保存なし）", true, timeStr, imageB64 = imgB64))
            messagesVersion += 1
            val idx = friends.indexOfFirst { it.id == activeFriend.id }
            if (idx >= 0) {
                friends[idx] = friends[idx].copy(lastMessage = "[写真]", lastTime = timeStr, unread = 0)
            }
            saveState(context, friends, messagesByFriend, pendingRequests)

            val packet = JSONObject().apply {
                put("type", "img_e2ee")
                put("fromId", myInviteCode)
                put("iv", enc.optString("iv", ""))
                put("ct", enc.optString("ct", ""))
            }
            sendRelayPacket(activeFriend.id, packet) { /* 送信完了 */ }
        }

        ChatRoomScreen(
            friend = activeFriend,
            messages = threadSnapshot,
            onBack = {
                activeChatFriendId = null
                currentTab = MainTab.TALKS
            },
            onPickImage = {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onSend = { text ->
                val trimmed = text.trim()
                if (trimmed.isNotEmpty()) {
                    if (!activeFriend.verifiedQr) {
                        scope.launch { snackbarHostState.showSnackbar("相互QRスキャン完了後に送信できます") }
                        return@ChatRoomScreen
                    }
                    val peerPub = peerPubKeys[activeFriend.id]
                    val enc = if (!peerPub.isNullOrBlank()) {
                        encryptForPeer(myPrivateKey, peerPub, trimmed)
                    } else {
                        null
                    }
                    if (enc != null) {
                        val timeStr = nowTimeString()
                        val thread = messagesByFriend.getOrPut(activeFriend.id) { mutableListOf() }
                        thread.add(ChatMessage(trimmed, true, timeStr))
                        messagesVersion += 1
                        val idx = friends.indexOfFirst { it.id == activeFriend.id }
                        if (idx >= 0) {
                            friends[idx] = friends[idx].copy(
                                lastMessage = trimmed,
                                lastTime = timeStr,
                                unread = 0
                            )
                        }
                        saveState(context, friends, messagesByFriend, pendingRequests)

                        val packet = JSONObject().apply {
                            put("type", "msg_e2ee")
                            put("fromId", myInviteCode)
                            put("iv", enc.optString("iv", ""))
                            put("ct", enc.optString("ct", ""))
                        }
                        sendRelayPacket(activeFriend.id, packet) { /* 送信完了 */ }
                    }
                }
            }
        )
    } else {
        Scaffold(
            containerColor = BgDark,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding()
                )
            },
            topBar = {
                Surface(
                    color = SurfaceDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = currentTab.label,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        if (currentTab == MainTab.FRIENDS) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { requestQrScan() }) {
                                    Icon(
                                        imageVector = Icons.Default.PhotoCamera,
                                        contentDescription = "QRを読み取る",
                                        tint = AccentTeal
                                    )
                                }
                                IconButton(onClick = {
                                    copiedNotice = false
                                    showAddSheet = true
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "友達追加",
                                        tint = AccentTeal
                                    )
                                }
                            }
                        }
                    }
                }
            },
            bottomBar = {
                Surface(
                    color = SurfaceDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    Column {
                        HorizontalDivider(color = Color(0xFF2B343F), thickness = 1.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TabItem(
                                modifier = Modifier.weight(1f),
                                label = "友達",
                                selected = currentTab == MainTab.FRIENDS,
                                icon = { tint ->
                                    Icon(
                                        imageVector = Icons.Default.People,
                                        contentDescription = null,
                                        tint = tint
                                    )
                                },
                                onClick = { currentTab = MainTab.FRIENDS }
                            )
                            TabItem(
                                modifier = Modifier.weight(1f),
                                label = "トークルーム",
                                selected = currentTab == MainTab.TALKS,
                                icon = { tint ->
                                    Icon(
                                        imageVector = Icons.Default.ChatBubble,
                                        contentDescription = null,
                                        tint = tint
                                    )
                                },
                                onClick = { currentTab = MainTab.TALKS }
                            )
                            TabItem(
                                modifier = Modifier.weight(1f),
                                label = "設定",
                                selected = currentTab == MainTab.SETTINGS,
                                icon = { tint ->
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = null,
                                        tint = tint
                                    )
                                },
                                onClick = { currentTab = MainTab.SETTINGS }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentTab) {
                    MainTab.FRIENDS -> FriendsTab(
                        friends = friends,
                        pendingRequests = pendingRequests,
                        onApprove = { req ->
                            val existingPub = peerPubKeys[req.fromId]
                            if (!existingPub.isNullOrBlank() && req.fromPubKey.isNotBlank() && existingPub != req.fromPubKey) {
                                pendingRequests.removeAll { it.fromId == req.fromId }
                                saveState(context, friends, messagesByFriend, pendingRequests)
                                return@FriendsTab
                            }
                            pendingRequests.removeAll { it.fromId == req.fromId }
                            if (req.fromPubKey.isNotBlank()) {
                                peerPubKeys[req.fromId] = req.fromPubKey
                                savePeerPubKeys(context, peerPubKeys)
                            }
                            if (friends.none { it.id == req.fromId }) {
                                friends.add(
                                    0,
                                    FriendItem(req.fromId, req.fromName, "E2EE鍵交換完了・相互追加済み", nowTimeString(), 0, false)
                                )
                            }
                            if (!authTokens.containsKey(req.fromId)) {
                                authTokens[req.fromId] = generateAuthToken()
                                saveAuthTokens(context, authTokens)
                            }
                            saveState(context, friends, messagesByFriend, pendingRequests)
                            val acceptPacket = JSONObject().apply {
                                put("type", "friend_accept")
                                put("fromId", myInviteCode)
                                put("fromName", "Friend-${myInviteCode.takeLast(4)}")
                                put("pubKey", myPublicKeyB64)
                            }
                            sendRelayPacket(req.fromId, acceptPacket) { /* 承認返信完了 */ }
                        },
                        onReject = { req ->
                            pendingRequests.removeAll { it.fromId == req.fromId }
                            saveState(context, friends, messagesByFriend, pendingRequests)
                        },
                        onOpenChat = { friend ->
                            val idx = friends.indexOfFirst { it.id == friend.id }
                            if (idx >= 0) {
                                friends[idx] = friends[idx].copy(unread = 0)
                                saveState(context, friends, messagesByFriend, pendingRequests)
                            }
                            activeChatFriendId = friend.id
                        }
                    )
                    MainTab.TALKS -> TalksTab(
                        friends = friends,
                        onOpenChat = { friend ->
                            val idx = friends.indexOfFirst { it.id == friend.id }
                            if (idx >= 0) {
                                friends[idx] = friends[idx].copy(unread = 0)
                                saveState(context, friends, messagesByFriend, pendingRequests)
                            }
                            activeChatFriendId = friend.id
                        }
                    )
                    MainTab.SETTINGS -> SettingsTab(
                        selfId = myInviteCode,
                        verifiedFriendCount = friends.count { it.verifiedQr },
                        savePhotosEnabled = savePhotosEnabled,
                        notifPreviewEnabled = notifPreviewEnabled,
                        onToggleSavePhotos = { enabled ->
                            savePhotosEnabled = enabled
                            prefs.edit().putBoolean(KEY_SAVE_PHOTOS, enabled).apply()
                        },
                        onToggleNotifPreview = { enabled ->
                            notifPreviewEnabled = enabled
                            prefs.edit().putBoolean(KEY_NOTIF_PREVIEW, enabled).apply()
                        },
                        onCopyId = {
                            val cm = context.getSystemService(ClipboardManager::class.java)
                            cm?.setPrimaryClip(ClipData.newPlainText("invite", myInviteCode))
                        },
                        onShowQr = { showQrDialog = true }
                    )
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
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .imePadding()
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "自分の招待コード（初回固定・1アプリ1QR）",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Surface(
                    color = BgDark,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF2F3A46)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = myInviteCode,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val cm = context.getSystemService(ClipboardManager::class.java)
                                    cm?.setPrimaryClip(ClipData.newPlainText("invite", myInviteCode))
                                    copiedNotice = true
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentTeal,
                                    contentColor = BgDark
                                )
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (copiedNotice) "コピー済み" else "コピー")
                            }
                            OutlinedButton(
                                onClick = {
                                    showAddSheet = false
                                    showQrDialog = true
                                },
                                border = BorderStroke(1.dp, AccentTeal)
                            ) {
                                Icon(Icons.Default.QrCode2, contentDescription = null, tint = AccentTeal, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("QRを表示", color = AccentTeal)
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFF2B343F))
                Text(
                    text = "相手のIDを貼って申請する",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                OutlinedTextField(
                    value = tempName,
                    onValueChange = { tempName = it },
                    label = { Text("表示名（任意）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentTeal,
                        unfocusedBorderColor = Color(0xFF394452)
                    )
                )
                OutlinedTextField(
                    value = pasteCode,
                    onValueChange = {
                        pasteCode = it
                        statusMsg = null
                    },
                    label = { Text("相手の招待コード / ID を貼り付け") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentTeal,
                        unfocusedBorderColor = Color(0xFF394452)
                    )
                )
                if (statusMsg != null) {
                    Text(
                        text = statusMsg.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = AccentTeal
                    )
                }
                Button(
                    onClick = {
                        val code = normalizeId(pasteCode)
                        when {
                            code.isEmpty() -> statusMsg = "IDを貼り付けてください"
                            code == myInviteCode -> statusMsg = "自分のIDは追加できません"
                            !isValidRelayId(code) -> statusMsg = "ID形式が正しくありません（KR-...）"
                            friends.any { friend -> friend.id == code } ->
                                statusMsg = "すでに登録済みです（上書きしません）"
                            else -> {
                                val display = tempName.trim().ifEmpty { "Friend-${code.takeLast(4)}" }
                                if (!authTokens.containsKey(code)) {
                                    authTokens[code] = generateAuthToken()
                                    saveAuthTokens(context, authTokens)
                                }
                                val updated = friends.toMutableList().apply {
                                    add(0, FriendItem(code, display, "申請中（相手の承認待ち）", nowTimeString(), 0, false))
                                }
                                friends.clear()
                                friends.addAll(updated)
                                saveState(context, friends, messagesByFriend, pendingRequests)

                                val reqPacket = JSONObject().apply {
                                    put("type", "friend_request")
                                    put("fromId", myInviteCode)
                                    put("fromName", "Friend-${myInviteCode.takeLast(4)}")
                                    put("pubKey", myPublicKeyB64)
                                }
                                sendRelayPacket(code, reqPacket) { /* オフライン時は一覧に残る */ }
                                showAddSheet = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = BubbleMine, contentColor = TextPrimary)
                ) {
                    Text("申請を送る")
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showQrDialog) {
        val qrBitmap = remember(myQrPayload) { generateQrBitmap(myQrPayload, 640) }
        Dialog(onDismissRequest = { showQrDialog = false }) {
            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("自分のQRコード", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("相互スキャンで追加されます（1アプリ1QR）", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    if (qrBitmap != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .padding(14.dp)
                        ) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "自分のQRコード",
                                modifier = Modifier.size(260.dp)
                            )
                        }
                    }
                    Text(myInviteCode, style = MaterialTheme.typography.labelMedium, color = AccentTeal)
                    Button(
                        onClick = { showQrDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = BgDark)
                    ) {
                        Text("閉じる")
                    }
                }
            }
        }
    }

    if (showQrScanner) {
        QrScannerDialog(
            onDismiss = { showQrScanner = false },
            onScanned = { raw ->
                showQrScanner = false
                val parsed = parsePrimaQrPayload(raw)
                if (parsed == null) {
                    scope.launch { snackbarHostState.showSnackbar("PRIMAのQRコードではありません") }
                } else if (parsed.id == myInviteCode) {
                    scope.launch { snackbarHostState.showSnackbar("自分のQRコードは追加できません") }
                } else {
                    scannedCandidate = parsed
                }
            }
        )
    }

    val candidate = scannedCandidate
    if (candidate != null) {
        AlertDialog(
            onDismissRequest = { scannedCandidate = null },
            containerColor = SurfaceDark,
            title = { Text("QR検証済みで追加しますか？", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ID: ${candidate.id}", color = AccentTeal, style = MaterialTheme.typography.bodyMedium)
                    Text("相手側もあなたのQRを読むと相互通信が有効になります。", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val existingPub = peerPubKeys[candidate.id]
                        if (!existingPub.isNullOrBlank() && existingPub != candidate.pubKeyB64) {
                            scannedCandidate = null
                            scope.launch { snackbarHostState.showSnackbar("登録済みの公開鍵と一致しません") }
                            return@Button
                        }
                        peerPubKeys[candidate.id] = candidate.pubKeyB64
                        savePeerPubKeys(context, peerPubKeys)
                        if (!authTokens.containsKey(candidate.id)) {
                            authTokens[candidate.id] = generateAuthToken()
                            saveAuthTokens(context, authTokens)
                        }
                        val defaultName = "Friend-${candidate.id.takeLast(4)}"
                        val idx = friends.indexOfFirst { it.id == candidate.id }
                        if (idx >= 0) {
                            friends[idx] = friends[idx].copy(
                                verifiedQr = true,
                                lastMessage = "QR検証済み（相手側もスキャン待ち）",
                                lastTime = nowTimeString()
                            )
                        } else {
                            friends.add(
                                0,
                                FriendItem(
                                    id = candidate.id,
                                    name = defaultName,
                                    lastMessage = "QR検証済み（相手側もスキャン待ち）",
                                    lastTime = nowTimeString(),
                                    unread = 0,
                                    verifiedQr = true
                                )
                            )
                        }
                        pendingRequests.removeAll { it.fromId == candidate.id }
                        saveState(context, friends, messagesByFriend, pendingRequests)
                        scannedCandidate = null
                        scope.launch { snackbarHostState.showSnackbar("QR検証済みとして追加しました") }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = BgDark)
                ) {
                    Text("追加")
                }
            },
            dismissButton = {
                TextButton(onClick = { scannedCandidate = null }) {
                    Text("キャンセル", color = TextMuted)
                }
            }
        )
    }
}

@Composable
private fun QrScannerDialog(
    onDismiss: () -> Unit,
    onScanned: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var emitted by remember { mutableStateOf(false) }
    var analyzedFrames by remember { mutableIntStateOf(0) }
    var cameraRef by remember { mutableStateOf<Camera?>(null) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }

    val imageQrPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null || emitted) return@rememberLauncherForActivityResult
        scanExecutor.execute {
            val bmp = try {
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            } catch (_: Exception) {
                null
            }
            val decoded = bmp?.let { decodeQrFromBitmap(it) }
            bmp?.recycle()
            if (!decoded.isNullOrBlank()) {
                mainHandler.post {
                    if (!emitted) {
                        emitted = true
                        onScanned(decoded)
                    }
                }
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = BgDark,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("QRコードを読み取り", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "閉じる", tint = TextPrimary)
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black)
                        .pointerInput(cameraRef, previewViewRef) {
                            detectTapGestures { offset ->
                                val cam = cameraRef ?: return@detectTapGestures
                                val pv = previewViewRef ?: return@detectTapGestures
                                val factory = pv.meteringPointFactory
                                val point = factory.createPoint(offset.x, offset.y)
                                val action = FocusMeteringAction.Builder(
                                    point,
                                    FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE
                                )
                                    .setAutoCancelDuration(3, TimeUnit.SECONDS)
                                    .build()
                                cam.cameraControl.startFocusAndMetering(action)
                            }
                        }
                ) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            val previewView = PreviewView(ctx).apply {
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                            }
                            previewViewRef = previewView
                            val future = ProcessCameraProvider.getInstance(ctx)
                            future.addListener({
                                val provider = future.get()
                                val preview = Preview.Builder().build().also {
                                    it.setSurfaceProvider(previewView.surfaceProvider)
                                }
                                val analysis = ImageAnalysis.Builder()
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()
                                val reader = MultiFormatReader().apply {
                                    setHints(
                                        mapOf(
                                            DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
                                            DecodeHintType.TRY_HARDER to true
                                        )
                                    )
                                }
                                analysis.setAnalyzer(scanExecutor) { image ->
                                    if (emitted) {
                                        image.close()
                                        return@setAnalyzer
                                    }
                                    try {
                                        val yPlane = image.planes[0]
                                        val rotation = image.imageInfo.rotationDegrees
                                        val extracted = extractFullRotatedYuv(
                                            yBuffer = yPlane.buffer,
                                            width = image.width,
                                            height = image.height,
                                            rowStride = yPlane.rowStride,
                                            rotationDegrees = rotation
                                        )
                                        mainHandler.post { analyzedFrames += 1 }
                                        if (extracted != null) {
                                            val (data, w, h) = extracted
                                            val source = PlanarYUVLuminanceSource(data, w, h, 0, 0, w, h, false)
                                            val text = decodeQrFromLuminance(source, reader)
                                            if (!text.isNullOrBlank()) {
                                                emitted = true
                                                provider.unbindAll()
                                                mainHandler.post { onScanned(text) }
                                            }
                                        }
                                    } catch (_: Exception) {
                                        // 未検出フレームは無視
                                    } finally {
                                        image.close()
                                    }
                                }
                                try {
                                    provider.unbindAll()
                                    val camera = provider.bindToLifecycle(
                                        lifecycleOwner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview,
                                        analysis
                                    )
                                    cameraRef = camera
                                    val centerPoint = previewView.meteringPointFactory.createPoint(0.5f, 0.5f)
                                    camera.cameraControl.startFocusAndMetering(
                                        FocusMeteringAction.Builder(
                                            centerPoint,
                                            FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE
                                        ).build()
                                    )
                                } catch (_: Exception) {
                                    // 初期化失敗時は閉じる操作で復帰
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                            previewView
                        }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "タップでAF・解析: ${analyzedFrames}f",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    OutlinedButton(
                        onClick = {
                            imageQrPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        border = BorderStroke(1.dp, AccentTeal)
                    ) {
                        Text("画像から読込", color = AccentTeal, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                ProcessCameraProvider.getInstance(context).get().unbindAll()
            } catch (_: Exception) {
                // 破棄時エラー無視
            }
        }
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
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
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
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
                        ) {
                            Text("承認", style = MaterialTheme.typography.labelMedium)
                        }
                        Spacer(Modifier.width(6.dp))
                        Button(
                            onClick = { onReject(req) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BubblePeer, contentColor = TextPrimary)
                        ) {
                            Text("拒否", style = MaterialTheme.typography.labelMedium)
                        }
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
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenChat(friend) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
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
private fun TalksTab(
    friends: List<FriendItem>,
    onOpenChat: (FriendItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(friends, key = { it.id }) { friend ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenChat(friend) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarCircle(name = friend.name)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(friend.name, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text(friend.lastTime, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Spacer(Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(AccentTeal)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = friend.unread.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BgDark,
                                    fontWeight = FontWeight.Bold
                                )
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
private fun SettingsTab(
    selfId: String,
    verifiedFriendCount: Int,
    savePhotosEnabled: Boolean,
    notifPreviewEnabled: Boolean,
    onToggleSavePhotos: (Boolean) -> Unit,
    onToggleNotifPreview: (Boolean) -> Unit,
    onCopyId: () -> Unit,
    onShowQr: () -> Unit
) {
    var copiedNotice by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("自分の端末ID（初回固定・保存）", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Text(selfId, style = MaterialTheme.typography.bodyMedium, color = AccentTeal)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            onCopyId()
                            copiedNotice = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BubblePeer, contentColor = TextPrimary)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (copiedNotice) "コピー済み" else "コピー")
                    }
                    OutlinedButton(
                        onClick = onShowQr,
                        border = BorderStroke(1.dp, AccentTeal)
                    ) {
                        Icon(Icons.Default.QrCode2, contentDescription = null, tint = AccentTeal, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("QRを表示", color = AccentTeal)
                    }
                }
            }
            HorizontalDivider(color = Color(0xFF1F2730))
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("受信写真を端末に保存", color = TextPrimary, fontWeight = FontWeight.Medium)
                    Text(
                        text = if (savePhotosEnabled) "ON（Pictures/PRIMA に保存）" else "OFF（アプリ内表示のみ）",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
                Switch(
                    checked = savePhotosEnabled,
                    onCheckedChange = onToggleSavePhotos
                )
            }
            HorizontalDivider(color = Color(0xFF1F2730))
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("通知プレビューを表示", color = TextPrimary, fontWeight = FontWeight.Medium)
                    Text(
                        text = if (notifPreviewEnabled) "ON（送信者名と本文を表示）" else "OFF（内容を隠す）",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
                Switch(
                    checked = notifPreviewEnabled,
                    onCheckedChange = onToggleNotifPreview
                )
            }
            HorizontalDivider(color = Color(0xFF1F2730))
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text("QR認証済み友達数: ${verifiedFriendCount}人", color = TextPrimary, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(2.dp))
                Text("リレー通信: $RELAY_BASE_URL（E2EE・写真・通知対応）", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
            HorizontalDivider(color = Color(0xFF1F2730))
        }
    }
}

@Composable
private fun ChatRoomScreen(
    friend: FriendItem,
    messages: List<ChatMessage>,
    onBack: () -> Unit,
    onPickImage: () -> Unit,
    onSend: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Scaffold(
        containerColor = BgDark,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = SurfaceDark,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "戻る",
                            tint = TextPrimary
                        )
                    }
                    AvatarCircle(name = friend.name)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(friend.name, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text(friend.id, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = SurfaceDark,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPickImage) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = "写真送信",
                            tint = AccentTeal
                        )
                    }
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
                        onClick = {
                            if (draft.isNotBlank()) {
                                onSend(draft)
                                draft = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(AccentTeal)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "送信",
                            tint = BgDark
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { msg ->
                val bitmap = remember(msg.imageB64) { decodeBitmapBase64(msg.imageB64) }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isMine) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (msg.isMine) BubbleMine else BubblePeer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.padding(
                            start = if (msg.isMine) 56.dp else 0.dp,
                            end = if (msg.isMine) 0.dp else 56.dp
                        )
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 240.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Spacer(Modifier.height(4.dp))
                            }
                            Text(msg.text, color = TextPrimary)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = msg.time,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                modifier = Modifier.align(Alignment.End)
                            )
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
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color(0xFF2B3642)),
        contentAlignment = Alignment.Center
    ) {
        Text(initial, color = AccentTeal, fontWeight = FontWeight.Bold)
    }
}
