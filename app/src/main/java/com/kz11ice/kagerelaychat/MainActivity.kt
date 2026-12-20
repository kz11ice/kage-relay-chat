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
import android.util.Size
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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

private fun extractCroppedRotatedYuv(
    yBuffer: ByteBuffer,
    width: Int,
    height: Int,
    rowStride: Int,
    rotationDegrees: Int,
    cropRatio: Float = 0.72f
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

    val (rotY, rotW, rotH) = when (((rotationDegrees % 360) + 360) % 360) {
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

    val side = (minOf(rotW, rotH) * cropRatio).toInt().coerceAtLeast(120).coerceAtMost(minOf(rotW, rotH))
    val left = (rotW - side) / 2
    val top = (rotH - side) / 2
    val cropped = ByteArray(side * side)
    for (r in 0 until side) {
        System.arraycopy(rotY, (top + r) * rotW + left, cropped, r * side, side)
    }
    return Triple(cropped, side, side)
}

private fun decodeQrFromLuminance(source: LuminanceSource, reader: MultiFormatReader): String? {
    return try {
        reader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text
    } catch (_: Exception) {
        try {
            reader.decodeWithState(BinaryBitmap(HybridBinarizer(InvertedLuminanceSource(source)))).text
        } catch (_: Exception) {
            null
        }
    } finally {
        reader.reset()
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
    } catch
