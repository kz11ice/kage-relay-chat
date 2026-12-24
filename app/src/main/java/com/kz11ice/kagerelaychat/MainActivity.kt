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
import android.media.AudioManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeUp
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
import io.getstream.webrtc.android.AudioDeviceModule
import io.getstream.webrtc.android.PeerConnectionFactory
import io.getstream.webrtc.android.audio.JavaAudioDeviceModule
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONArray
import org.json.JSONObject
import org.webrtc.AudioSource
import org.webrtc.AudioTrack
import org.webrtc.CandidatePairChangeEvent
import org.webrtc.DataChannel
import org.webrtc.IceCandidate
import org.webrtc.IceConnectionState
import org.webrtc.MediaConstraints
import org.webrtc.MediaStream
import org.webrtc.PeerConnection
import org.webrtc.PeerConnection.IceServer
import org.webrtc.PeerConnection.RTCConfiguration
import org.webrtc.PeerConnection.SdpSemantics
import org.webrtc.RtpReceiver
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.KeyStore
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
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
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
private val BubbleMine = Color(0xFF1D2436)
private val BubblePeer = Color(0xFF242894)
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
private const val ANDROID_KEYSTORE = "AndroidKeyStore"
private const val KEYSTORE_DEK_WRAP_ALIAS = "PRIMA_DEK_WRAP_KEY_V1"

private enum class MainTab(val label: String) {
    FRIENDS("友達"),
    TALKS("トークルーム"),
    SETTINGS("設定")
}

private enum class CallPhase {
    IDLE,
    OUTGOING,
    INCOMING,
    CONNECTED
}

private data class CallSessionUi(
    val callId: String,
    val peerId: String,
    val peerName: String,
    val phase: CallPhase,
    val muted: Boolean = false,
    val speakerOn: Boolean = false
)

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
private const val KEY_SELF_EC_PRIV = "self_ec_priv_v1"
private const val KEY_SELF_EC_PUB = "self_ec_pub_v1"
private const val KEY_PEER_PUBKEYS = "peer_ec_pubkeys_v1"
private const val KEY_SAVE_PHOTOS = "pref_save_photos_v1"
private const val KEY_NOTIF_PREVIEW = "pref_notif_preview_v1"
private const val KEY_SEEN_MSG_IDS = "seen_msg_ids_v1"
private const val KEY_DEK_RING = "dek_ring_v1"
private const val KEY_DEK_RING_ENC = "dek_ring_keystore_enc_v1"
private const val KEY_PURGED_LOCKOUT = "purged_lockout_v1"

private val sendExecutor = Executors.newSingleThreadExecutor()
private val pollExecutor = Executors.newSingleThreadExecutor()
private val rtcExecutor = Executors.newSingleThreadExecutor()
private val pollGeneration = AtomicLong(0L)
private val pollInFlight = AtomicBoolean(false)

// オンメモリ通話マネージャ（ディスク永続化なし・パージ時に即破棄）
private object EphemeralCallEngine {
    private val lock = Any()
    private var factory: PeerConnectionFactory? = null
    private var audioDeviceModule: AudioDeviceModule? = null
    private var peerConnection: PeerConnection? = null
    private var localAudioSource: AudioSource? = null
    private var localAudioTrack: AudioTrack? = null
    private val pendingRemoteIce = mutableListOf<IceCandidate>()
    private var remoteDescriptionSet = false
    private var currentCallId: String = ""
    private var currentPeerId: String = ""

    fun ensureFactory(context: Context): PeerConnectionFactory? = synchronized(lock) {
        if (factory != null) return factory
        return try {
            val adm = JavaAudioDeviceModule.builder(context.applicationContext)
                .setUseHardwareAcousticEchoCanceler(true)
                .setUseHardwareNoiseSuppressor(true)
                .createAudioDeviceModule()
            val initOpts = PeerConnectionFactory.InitializationOptions
                .builder(context.applicationContext)
                .createInitializationOptions()
            PeerConnectionFactory.initialize(initOpts)
            val options = PeerConnectionFactory.Options()
            val f = PeerConnectionFactory.builder()
                .setOptions(options)
                .setAudioDeviceModule(adm)
                .createPeerConnectionFactory()
            audioDeviceModule = adm
            factory = f
            f
        } catch (_: Exception) {
            null
        }
    }

    fun startSession(
        context: Context,
        callId: String,
        peerId: String,
        onIceCandidate: (IceCandidate) -> Unit,
        onConnected: () -> Unit,
        onRemoteHangup: () -> Unit
    ): Boolean = synchronized(lock) {
        closeSessionInternal(context)
        val f = ensureFactory(context) ?: return false
        return try {
            val iceServers = listOf(
                IceServer.builder("stun:stun.l.google.com:19302").createIceServer()
            )
            val config = RTCConfiguration(iceServers).apply {
                sdpSemantics = SdpSemantics.UNIFIED_PLAN
            }
            val observer = object : PeerConnection.Observer {
                override fun onSignalingChange(state: PeerConnection.SignalingState?) {}
                override fun onIceConnectionChange(state: IceConnectionState?) {
                    if (state == IceConnectionState.CONNECTED) {
                        onConnected()
                    } else if (state == IceConnectionState.FAILED || state == IceConnectionState.CLOSED) {
                        onRemoteHangup()
                    }
                }
                override fun onIceConnectionReceivingChange(receiving: Boolean) {}
                override fun onIceGatheringChange(state: PeerConnection.IceGatheringState?) {}
                override fun onIceCandidate(candidate: IceCandidate?) {
                    if (candidate != null) onIceCandidate(candidate)
                }
                override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) {}
                override fun onAddStream(stream: MediaStream?) {}
                override fun onRemoveStream(stream: MediaStream?) {}
                override fun onDataChannel(dc: DataChannel?) {}
                override fun onRenegotiationNeeded() {}
                override fun onAddTrack(receiver: RtpReceiver?, streams: Array<out MediaStream>?) {}
                override fun onCandidatePairChange(event: CandidatePairChangeEvent?) {}
            }
            val pc = f.createPeerConnection(config, observer) ?: return false
            val audioConstraints = MediaConstraints()
            val src = f.createAudioSource(audioConstraints)
            val track = f.createAudioTrack("prima_audio_${UUID.randomUUID()}", src).apply {
                setEnabled(true)
            }
            pc.addTrack(track, listOf("prima_stream"))

            peerConnection = pc
            localAudioSource = src
            localAudioTrack = track
            pendingRemoteIce.clear()
            remoteDescriptionSet = false
            currentCallId = callId
            currentPeerId = peerId
            configureAudioMode(context, speakerOn = false, active = true)
            true
        } catch (_: Exception) {
            closeSessionInternal(context)
            false
        }
    }

    fun activeCallId(): String = synchronized(lock) { currentCallId }
    fun activePeerId(): String = synchronized(lock) { currentPeerId }

    fun createOffer(onReady: (SessionDescription) -> Unit) = synchronized(lock) {
        val pc = peerConnection ?: return
        pc.createOffer(object : SdpObserver {
            override fun onCreateSuccess(desc: SessionDescription?) {
                if (desc == null) return
                pc.setLocalDescription(object : SdpObserver {
                    override fun onCreateSuccess(p0: SessionDescription?) {}
                    override fun onSetSuccess() { onReady(desc) }
                    override fun onCreateFailure(p0: String?) {}
                    override fun onSetFailure(p0: String?) {}
                }, desc)
            }
            override fun onSetSuccess() {}
            override fun onCreateFailure(p0: String?) {}
            override fun onSetFailure(p0: String?) {}
        }, MediaConstraints())
    }

    fun acceptOfferAndCreateAnswer(remoteSdp: String, onReady: (SessionDescription) -> Unit) = synchronized(lock) {
        val pc = peerConnection ?: return
        val desc = SessionDescription(SessionDescription.Type.OFFER, remoteSdp)
        pc.setRemoteDescription(object : SdpObserver {
            override fun onCreateSuccess(p0: SessionDescription?) {}
            override fun onSetSuccess() {
                remoteDescriptionSet = true
                flushPendingIceLocked(pc)
                pc.createAnswer(object : SdpObserver {
                    override fun onCreateSuccess(answer: SessionDescription?) {
                        if (answer == null) return
                        pc.setLocalDescription(object : SdpObserver {
                            override fun onCreateSuccess(p0: SessionDescription?) {}
                            override fun onSetSuccess() { onReady(answer) }
                            override fun onCreateFailure(p0: String?) {}
                            override fun onSetFailure(p0: String?) {}
                        }, answer)
                    }
                    override fun onSetSuccess() {}
                    override fun onCreateFailure(p0: String?) {}
                    override fun onSetFailure(p0: String?) {}
                }, MediaConstraints())
            }
            override fun onCreateFailure(p0: String?) {}
            override fun onSetFailure(p0: String?) {}
        }, desc)
    }

    fun setRemoteAnswer(remoteSdp: String) = synchronized(lock) {
        val pc = peerConnection ?: return
        val desc = SessionDescription(SessionDescription.Type.ANSWER, remoteSdp)
        pc.setRemoteDescription(object : SdpObserver {
            override fun onCreateSuccess(p0: SessionDescription?) {}
            override fun onSetSuccess() {
                remoteDescriptionSet = true
                flushPendingIceLocked(pc)
            }
            override fun onCreateFailure(p0: String?) {}
            override fun onSetFailure(p0: String?) {}
        }, desc)
    }

    fun addRemoteIce(candidate: IceCandidate) = synchronized(lock) {
        val pc = peerConnection
        if (pc != null && remoteDescriptionSet) {
            pc.addIceCandidate(candidate)
        } else {
            pendingRemoteIce.add(candidate)
        }
    }

    private fun flushPendingIceLocked(pc: PeerConnection) {
        pendingRemoteIce.forEach { pc.addIceCandidate(it) }
        pendingRemoteIce.clear()
    }

    fun setMuted(muted: Boolean) = synchronized(lock) {
        localAudioTrack?.setEnabled(!muted)
    }

    fun setSpeakerOn(context: Context, speakerOn: Boolean) = synchronized(lock) {
        configureAudioMode(context, speakerOn = speakerOn, active = peerConnection != null)
    }

    private fun configureAudioMode(context: Context, speakerOn: Boolean, active: Boolean) {
        try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            if (active) {
                am.mode = AudioManager.MODE_IN_COMMUNICATION
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    am.clearCommunicationDevice()
                    if (speakerOn) {
                        val speaker = am.availableCommunicationDevices.firstOrNull {
                            it.type == android.media.AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
                        }
                        if (speaker != null) am.setCommunicationDevice(speaker)
                    }
                } else {
                    @Suppress("DEPRECATION")
                    am.isSpeakerphoneOn = speakerOn
                }
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    am.clearCommunicationDevice()
                } else {
                    @Suppress("DEPRECATION")
                    am.isSpeakerphoneOn = false
                }
                am.mode = AudioManager.MODE_NORMAL
            }
        } catch (_: Exception) {
        }
    }

    fun closeSession(context: Context) = synchronized(lock) {
        closeSessionInternal(context)
    }

    private fun closeSessionInternal(context: Context) {
        try { localAudioTrack?.setEnabled(false) } catch (_: Exception) {}
        try { localAudioTrack?.dispose() } catch (_: Exception) {}
        try { localAudioSource?.dispose() } catch (_: Exception) {}
        try { peerConnection?.close() } catch (_: Exception) {}
        try { peerConnection?.dispose() } catch (_: Exception) {}
        localAudioTrack = null
        localAudioSource = null
        peerConnection = null
        pendingRemoteIce.clear()
        remoteDescriptionSet = false
        currentCallId = ""
        currentPeerId = ""
        configureAudioMode(context, speakerOn = false, active = false)
    }

    fun purgeAll(context: Context) = synchronized(lock) {
        closeSessionInternal(context)
        try { audioDeviceModule?.release() } catch (_: Exception) {}
        try { factory?.dispose() } catch (_: Exception) {}
        audioDeviceModule = null
        factory = null
    }
}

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

private fun cancelNotificationById(context: Context, notifyId: Int) {
    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    nm.cancel(notifyId)
}

private fun cancelAllNotifications(context: Context) {
    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    nm.cancelAll()
}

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

// Android Keystore による DEK リング保護
private fun getOrCreateKeystoreWrapKey(): SecretKey? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return null
    return try {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = ks.getEntry(KEYSTORE_DEK_WRAP_ALIAS, null) as? KeyStore.SecretKeyEntry
        if (existing != null) return existing.secretKey

        val kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEYSTORE_DEK_WRAP_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        kg.init(spec)
        kg.generateKey()
    } catch (_: Exception) {
        null
    }
}

private fun deleteKeystoreWrapKey() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return
    try {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        if (ks.containsAlias(KEYSTORE_DEK_WRAP_ALIAS)) {
            ks.deleteEntry(KEYSTORE_DEK_WRAP_ALIAS)
        }
    } catch (_: Exception) {
    }
}

private fun parseDekRingJson(raw: String): MutableMap<String, ByteArray> {
    return try {
        val obj = JSONObject(raw)
        val out = mutableMapOf<String, ByteArray>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val b64 = obj.optString(k, "")
            if (b64.isNotBlank()) out[k] = Base64.decode(b64, Base64.NO_WRAP)
        }
        out
    } catch (_: Exception) {
        mutableMapOf()
    }
}

private fun loadDekRing(context: Context): MutableMap<String, ByteArray> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val encRaw = prefs.getString(KEY_DEK_RING_ENC, null)
    if (!encRaw.isNullOrBlank()) {
        val key = getOrCreateKeystoreWrapKey()
        if (key != null) {
            try {
                val encObj = JSONObject(encRaw)
                val iv = Base64.decode(encObj.optString("iv", ""), Base64.NO_WRAP)
                val ct = Base64.decode(encObj.optString("ct", ""), Base64.NO_WRAP)
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
                val plainJson = cipher.doFinal(ct).toString(Charsets.UTF_8)
                return parseDekRingJson(plainJson)
            } catch (_: Exception) {
                return mutableMapOf()
            }
        }
    }
    val legacyRaw = prefs.getString(KEY_DEK_RING, null) ?: return mutableMapOf()
    val migrated = parseDekRingJson(legacyRaw)
    if (migrated.isNotEmpty()) {
        saveDekRing(context, migrated)
        prefs.edit().remove(KEY_DEK_RING).apply()
    }
    return migrated
}

private fun saveDekRing(context: Context, ring: Map<String, ByteArray>) {
    val obj = JSONObject()
    ring.forEach { (k, bytes) -> obj.put(k, Base64.encodeToString(bytes, Base64.NO_WRAP)) }
    val plainBytes = obj.toString().toByteArray(Charsets.UTF_8)
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val key = getOrCreateKeystoreWrapKey()
    if (key != null) {
        try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val ct = cipher.doFinal(plainBytes)
            val wrapped = JSONObject().apply {
                put("iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
                put("ct", Base64.encodeToString(ct, Base64.NO_WRAP))
            }
            prefs.edit()
                .remove(KEY_DEK_RING)
                .putString(KEY_DEK_RING_ENC, wrapped.toString())
                .apply()
            return
        } catch (_: Exception) {
        }
    }
    prefs.edit().putString(KEY_DEK_RING, obj.toString()).apply()
}

private fun createDek(context: Context, ring: MutableMap<String, ByteArray>): String {
    val id = UUID.randomUUID().toString()
    ring[id] = ByteArray(32).also { SecureRandom().nextBytes(it) }
    saveDekRing(context, ring)
    return id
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
        seenSet.remove(seenQueue.removeFirst())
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
        KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(Base64.decode(pub, Base64.NO_WRAP)))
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
                    setPixel(x, y, if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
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
            description = "PRIMAの新着通知（本文なし）"
            enableVibration(true)
            setSound(soundUri, attrs)
        }
        nm.createNotificationChannel(channel)
    }
}

// 通知領域に本文・名前を一切渡さない（Wake-only 固定文言）
private fun showBlindNotification(context: Context, notifyId: Int) {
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
        .setContentTitle("PRIMA")
        .setContentText("新着メッセージがあります")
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

private fun getOrCreateSelfId(context: Context): String {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    if (prefs.getBoolean(KEY_PURGED_LOCKOUT, false)) return ""
    val existing = prefs.getString(KEY_SELF_ID, null)
    if (!existing.isNullOrBlank()) return existing
    val newId = generateStrongId()
    prefs.edit().putString(KEY_SELF_ID, newId).apply()
    return newId
}

private fun generateEcKeyPair(): KeyPair {
    val kpg = KeyPairGenerator.getInstance("EC")
    kpg.initialize(ECGenParameterSpec("secp256r1"))
    return kpg.generateKeyPair()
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
    val kp = generateEcKeyPair()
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

private fun deriveEcdhAesKey(
    privateKey: PrivateKey,
    peerPubB64: String,
    contextTag: String
): SecretKeySpec? {
    return try {
        val kf = KeyFactory.getInstance("EC")
        val peerPub: PublicKey = kf.generatePublic(X509EncodedKeySpec(Base64.decode(peerPubB64, Base64.NO_WRAP)))
        val ka = KeyAgreement.getInstance("ECDH")
        ka.init(privateKey)
        ka.doPhase(peerPub, true)
        val secret = ka.generateSecret()
        val md = MessageDigest.getInstance("SHA-256")
        md.update(contextTag.toByteArray(Charsets.UTF_8))
        md.update(secret)
        SecretKeySpec(md.digest(), "AES")
    } catch (_: Exception) {
        null
    }
}

private fun encryptEphemeralForPeer(
    peerPubB64: String,
    plainBytes: ByteArray,
    aadText: String
): JSONObject? {
    return try {
        val eph = generateEcKeyPair()
        val ephPubB64 = Base64.encodeToString(eph.public.encoded, Base64.NO_WRAP)
        val key = deriveEcdhAesKey(eph.private, peerPubB64, "PRIMA_EPH_V1|$aadText") ?: return null
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
        cipher.updateAAD(aadText.toByteArray(Charsets.UTF_8))
        val ct = cipher.doFinal(plainBytes)
        JSONObject().apply {
            put("ephPub", ephPubB64)
            put("iv", Base64.encodeToString(iv, Base64.NO_WRAP))
            put("ct", Base64.encodeToString(ct, Base64.NO_WRAP))
        }
    } catch (_: Exception) {
        null
    }
}

private fun decryptEphemeralFromPeer(
    selfPrivate: PrivateKey,
    ephPubB64: String,
    ivB64: String,
    ctB64: String,
    aadText: String
): ByteArray? {
    if (ephPubB64.isBlank() || ivB64.isBlank() || ctB64.isBlank()) return null
    val key = deriveEcdhAesKey(selfPrivate, ephPubB64, "PRIMA_EPH_V1|$aadText") ?: return null
    return try {
        val iv = Base64.decode(ivB64, Base64.NO_WRAP)
        val ct = Base64.decode(ctB64, Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        cipher.updateAAD(aadText.toByteArray(Charsets.UTF_8))
        cipher.doFinal(ct)
    } catch (_: Exception) {
        null
    }
}

private fun decryptLegacyStaticFromPeer(
    selfPrivate: PrivateKey,
    peerPubB64: String,
    ivB64: String,
    ctB64: String
): ByteArray? {
    if (peerPubB64.isBlank() || ivB64.isBlank() || ctB64.isBlank()) return null
    val key = deriveEcdhAesKey(selfPrivate, peerPubB64, "") ?: return null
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
    if (!pollInFlight.compareAndSet(false, true)) return PollResult.Skipped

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
        if (!submittedToExecutor) pollInFlight.set(false)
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
                        val encText = dekBytes?.let { encryptWithDek(it, m.text.toByteArray(Charsets.UTF_8)) }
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
                                val encImg = imgBytes?.let { bytes ->
                                    dekRing[m.imgDekId]?.let { encryptWithDek(it, bytes) }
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

private fun loadStateDekDecrypted(context: Context, dekRing: Map<String, ByteArray>): LoadedState? {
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
                val decBytes = decryptWithDek(dekRing[dekId], m.optString("iv", ""), m.optString("ct", "")) ?: continue
                val text = decBytes.toString(Charsets.UTF_8)

                val imgDekId = m.optString("imgDekId", "")
                val imgBytes = if (imgDekId.isNotBlank()) {
                    decryptWithDek(dekRing[imgDekId], m.optString("imgIv", ""), m.optString("imgCt", ""))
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
    seenMsgQueue: ArrayDeque<String>,
    seenMsgSet: MutableSet<String>
) {
    EphemeralCallEngine.purgeAll(context)
    pollGeneration.incrementAndGet()
    shredAllDeks(context, dekRing)
    deleteKeystoreWrapKey()
    peerPubKeys.clear()
    seenMsgQueue.clear()
    seenMsgSet.clear()

    cancelAllNotifications(context)
    purgeAppFileCaches(context)

    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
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
                    onConsumeIncomingQr = { incomingQrText = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (!isPurgedLocked(this)) {
            incomingQrText = extractIncomingQrText(intent)
        }
    }

    override fun onDestroy() {
        EphemeralCallEngine.closeSession(this)
        super.onDestroy()
    }

    private fun extractIncomingQrText(intent: Intent?): String? {
        return when (intent?.action) {
            Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT)?.trim()?.ifBlank { null }
            Intent.ACTION_VIEW -> intent.dataString?.trim()?.ifBlank { null }
            else -> null
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PrimaApp(
    incomingQr: String?,
    onConsumeIncomingQr: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var purgedLocked by remember { mutableStateOf(isPurgedLocked(context)) }
    if (purgedLocked) {
        PurgedLockoutScreen()
        return
    }

    var savePhotosEnabled by remember { mutableStateOf(prefs.getBoolean(KEY_SAVE_PHOTOS, false)) }
    var notifPreviewEnabled by remember { mutableStateOf(prefs.getBoolean(KEY_NOTIF_PREVIEW, false)) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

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
    val dekRing = remember { loadDekRing(context) }
    val peerPubKeys = remember { loadStringMap(context, KEY_PEER_PUBKEYS) }
    val seenMsgQueue = remember { loadSeenMsgIds(context) }
    val seenMsgSet = remember { seenMsgQueue.toMutableSet() }
    val loaded = remember { loadStateDekDecrypted(context, dekRing) }

    var currentTab by remember { mutableStateOf(MainTab.TALKS) }
    var activeChatFriendId by remember { mutableStateOf<String?>(null) }
    var showAddSheet by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }
    var scannedCandidate by remember { mutableStateOf<ParsedPrimaQr?>(null) }
    var messagesVersion by remember { mutableIntStateOf(0) }

    var showDeleteAllHistoryDialog by remember { mutableStateOf(false) }
    var showPurgeStep1Dialog by remember { mutableStateOf(false) }
    var showPurgeStep2Dialog by remember { mutableStateOf(false) }

    // オンメモリ通話状態（履歴・ログは保存しない）
    var callUi by remember { mutableStateOf<CallSessionUi?>(null) }
    var pendingCallFriend by remember { mutableStateOf<FriendItem?>(null) }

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

    fun sendEncryptedCallSignal(toId: String, callId: String, signalType: String, payloadJson: JSONObject) {
        val peerPub = peerPubKeys[toId] ?: return
        val msgId = newMsgId()
        val aad = "$myInviteCode|$toId|$msgId|$signalType"
        val enc = encryptEphemeralForPeer(peerPub, payloadJson.toString().toByteArray(Charsets.UTF_8), aad) ?: return
        sendRelayPacket(
            context,
            toId,
            JSONObject().apply {
                put("type", signalType)
                put("fromId", myInviteCode)
                put("msgId", msgId)
                put("callId", callId)
                put("ephPub", enc.optString("ephPub", ""))
                put("iv", enc.optString("iv", ""))
                put("ct", enc.optString("ct", ""))
            }
        )
    }

    fun hangupCall(notifyPeer: Boolean) {
        val active = callUi
        callUi = null
        EphemeralCallEngine.closeSession(context)
        if (notifyPeer && active != null) {
            sendEncryptedCallSignal(
                toId = active.peerId,
                callId = active.callId,
                signalType = "call_hangup",
                payloadJson = JSONObject().put("callId", active.callId)
            )
        }
    }

    fun startOutgoingCallInternal(friend: FriendItem) {
        val callId = UUID.randomUUID().toString()
        val ok = EphemeralCallEngine.startSession(
            context = context,
            callId = callId,
            peerId = friend.id,
            onIceCandidate = { cand ->
                val iceJson = JSONObject().apply {
                    put("callId", callId)
                    put("sdpMid", cand.sdpMid)
                    put("sdpMLineIndex", cand.sdpMLineIndex)
                    put("candidate", cand.sdp)
                }
                sendEncryptedCallSignal(friend.id, callId, "call_ice", iceJson)
            },
            onConnected = {
                scope.launch {
                    callUi = callUi?.takeIf { it.callId == callId }?.copy(phase = CallPhase.CONNECTED)
                }
            },
            onRemoteHangup = {
                scope.launch {
                    if (callUi?.callId == callId) {
                        callUi = null
                        EphemeralCallEngine.closeSession(context)
                        snackbarHostState.showSnackbar("通話が終了しました")
                    }
                }
            }
        )
        if (!ok) {
            scope.launch { snackbarHostState.showSnackbar("通話の初期化に失敗しました") }
            return
        }
        callUi = CallSessionUi(
            callId = callId,
            peerId = friend.id,
            peerName = friend.name,
            phase = CallPhase.OUTGOING
        )
        EphemeralCallEngine.createOffer { desc ->
            val offerJson = JSONObject().apply {
                put("callId", callId)
                put("sdp", desc.description)
            }
            sendEncryptedCallSignal(friend.id, callId, "call_offer", offerJson)
        }
    }

    fun acceptIncomingCallInternal(session: CallSessionUi, remoteSdp: String) {
        val ok = EphemeralCallEngine.startSession(
            context = context,
            callId = session.callId,
            peerId = session.peerId,
            onIceCandidate = { cand ->
                val iceJson = JSONObject().apply {
                    put("callId", session.callId)
                    put("sdpMid", cand.sdpMid)
                    put("sdpMLineIndex", cand.sdpMLineIndex)
                    put("candidate", cand.sdp)
                }
                sendEncryptedCallSignal(session.peerId, session.callId, "call_ice", iceJson)
            },
            onConnected = {
                scope.launch {
                    callUi = callUi?.takeIf { it.callId == session.callId }?.copy(phase = CallPhase.CONNECTED)
                }
            },
            onRemoteHangup = {
                scope.launch {
                    if (callUi?.callId == session.callId) {
                        callUi = null
                        EphemeralCallEngine.closeSession(context)
                        snackbarHostState.showSnackbar("通話が終了しました")
                    }
                }
            }
        )
        if (!ok) {
            hangupCall(notifyPeer = true)
            return
        }
        callUi = session.copy(phase = CallPhase.CONNECTED)
        EphemeralCallEngine.acceptOfferAndCreateAnswer(remoteSdp) { answer ->
            val ansJson = JSONObject().apply {
                put("callId", session.callId)
                put("sdp", answer.description)
            }
            sendEncryptedCallSignal(session.peerId, session.callId, "call_answer", ansJson)
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val target = pendingCallFriend
        pendingCallFriend = null
        if (granted && target != null) {
            startOutgoingCallInternal(target)
        } else if (!granted) {
            scope.launch { snackbarHostState.showSnackbar("マイク権限が必要です") }
        }
    }

    var pendingIncomingOffer by remember { mutableStateOf<Pair<CallSessionUi, String>?>(null) }
    val acceptMicPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val incoming = pendingIncomingOffer
        pendingIncomingOffer = null
        if (granted && incoming != null) {
            acceptIncomingCallInternal(incoming.first, incoming.second)
        } else if (incoming != null) {
            sendEncryptedCallSignal(
                toId = incoming.first.peerId,
                callId = incoming.first.callId,
                signalType = "call_hangup",
                payloadJson = JSONObject().put("callId", incoming.first.callId)
            )
            callUi = null
        }
    }

    DisposableEffect(Unit) {
        onDispose { EphemeralCallEngine.closeSession(context) }
    }

    LaunchedEffect(activeChatFriendId, friends.size, pendingRequests.size, messagesVersion, lifecycleOwner) {
        activeChatFriendId?.let { cancelNotificationById(context, it.hashCode()) }
        if (friends.none { it.unread > 0 } && pendingRequests.isEmpty()) {
            cancelAllNotifications(context)
        }
    }

    fun appendIncomingMessage(
        msgId: String,
        fromId: String,
        text: String,
        previewLabel: String,
        imageB64: String? = null
    ) {
        val textDekId = createDek(context, dekRing)
        val imgDekId = if (!imageB64.isNullOrBlank()) createDek(context, dekRing) else ""
        val timeStr = nowTimeString()
        messagesByFriend.getOrPut(fromId) { mutableListOf() }.add(
            ChatMessage(
                msgId = msgId,
                text = text,
                isMine = false,
                time = timeStr,
                imageB64 = imageB64,
                dekId = textDekId,
                imgDekId = imgDekId
            )
        )
        messagesVersion += 1
        val idx = friends.indexOfFirst { it.id == fromId }
        if (idx >= 0) {
            val unread = if (activeChatFriendId == fromId) 0 else friends[idx].unread + 1
            friends[idx] = friends[idx].copy(lastMessage = previewLabel, lastTime = timeStr, unread = unread)
        }
        if (activeChatFriendId != fromId) {
            showBlindNotification(context, fromId.hashCode())
        } else {
            cancelNotificationById(context, fromId.hashCode())
        }
    }

    fun appendOutgoingMessage(
        friendId: String,
        text: String,
        previewLabel: String,
        packet: JSONObject,
        imageB64: String? = null
    ) {
        val msgId = packet.optString("msgId", "").ifBlank { newMsgId().also { packet.put("msgId", it) } }
        isDuplicateAndRecordMsgId(context, seenMsgQueue, seenMsgSet, msgId)
        val textDekId = createDek(context, dekRing)
        val imgDekId = if (!imageB64.isNullOrBlank()) createDek(context, dekRing) else ""
        val timeStr = nowTimeString()
        messagesByFriend.getOrPut(friendId) { mutableListOf() }.add(
            ChatMessage(
                msgId = msgId,
                text = text,
                isMine = true,
                time = timeStr,
                imageB64 = imageB64,
                dekId = textDekId,
                imgDekId = imgDekId
            )
        )
        messagesVersion += 1
        val idx = friends.indexOfFirst { it.id == friendId }
        if (idx >= 0) {
            friends[idx] = friends[idx].copy(lastMessage = previewLabel, lastTime = timeStr, unread = 0)
        }
        cancelNotificationById(context, friendId.hashCode())
        saveStateDekEncrypted(context, dekRing, friends, messagesByFriend, pendingRequests)
        sendRelayPacket(context, friendId, packet)
    }

    fun deleteSingleMessageDek(friendId: String, msgId: String) {
        val list = messagesByFriend[friendId] ?: return
        val target = list.firstOrNull { it.msgId == msgId } ?: return
        shredDek(context, dekRing, target.dekId)
        if (target.imgDekId.isNotBlank()) shredDek(context, dekRing, target.imgDekId)
        list.removeAll { it.msgId == msgId }
        messagesVersion += 1
        val idx = friends.indexOfFirst { it.id == friendId }
        if (idx >= 0) {
            val last = list.lastOrNull()
            friends[idx] = friends[idx].copy(
                lastMessage = last?.text ?: "",
                lastTime = last?.time ?: friends[idx].lastTime
            )
        }
        saveStateDekEncrypted(context, dekRing, friends, messagesByFriend, pendingRequests)
    }

    fun deleteAllTalkHistoryDek() {
        messagesByFriend.values.forEach { list ->
            list.forEach { m ->
                shredDek(context, dekRing, m.dekId)
                if (m.imgDekId.isNotBlank()) shredDek(context, dekRing, m.imgDekId)
            }
        }
        messagesByFriend.clear()
        for (i in friends.indices) {
            friends[i] = friends[i].copy(lastMessage = "", unread = 0)
        }
        messagesVersion += 1
        if (pendingRequests.isEmpty()) cancelAllNotifications(context)
        saveStateDekEncrypted(context, dekRing, friends, messagesByFriend, pendingRequests)
    }

    LaunchedEffect(incomingQr, purgedLocked) {
        if (purgedLocked) return@LaunchedEffect
        val raw = incomingQr ?: return@LaunchedEffect
        onConsumeIncomingQr()
        val parsed = parsePrimaQrPayload(raw)
        if (parsed != null) {
            if (parsed.id == myInviteCode) {
                snackbarHostState.showSnackbar("自分のQRコードは追加できません")
            } else {
                currentTab = MainTab.FRIENDS
                scannedCandidate = parsed
            }
        } else {
            currentTab = MainTab.FRIENDS
            showAddSheet = true
            snackbarHostState.showSnackbar("共有内容を確認してください")
        }
    }

    LaunchedEffect(myInviteCode, purgedLocked, lifecycleOwner) {
        if (purgedLocked || myInviteCode.isBlank()) return@LaunchedEffect
        val privKey = myPrivateKey ?: return@LaunchedEffect
        val generation = pollGeneration.incrementAndGet()
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            if (friends.none { it.unread > 0 } && pendingRequests.isEmpty()) {
                cancelAllNotifications(context)
            }
            var consecutiveFailures = 0
            while (currentCoroutineContext().isActive && !isPurgedLocked(context)) {
                val result = pollRelayResult(context, myInviteCode, generation)
                if (!currentCoroutineContext().isActive ||
                    !lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) ||
                    pollGeneration.get() != generation ||
                    isPurgedLocked(context)
                ) break

                when (result) {
                    PollResult.Cancelled -> break
                    PollResult.Skipped -> {
                        delay(POLL_SKIP_DELAY_MS)
                        continue
                    }
                    is PollResult.HttpError, PollResult.NetworkError -> consecutiveFailures += 1
                    is PollResult.Success -> {
                        consecutiveFailures = 0
                        if (result.bodies.isNotEmpty() && pollGeneration.get() == generation) {
                            var changed = false
                            result.bodies.forEach { raw ->
                                if (!currentCoroutineContext().isActive || pollGeneration.get() != generation) return@forEach
                                val json = try { JSONObject(raw) } catch (_: Exception) { null } ?: return@forEach
                                val type = json.optString("type", "")
                                val fromId = normalizeId(json.optString("fromId", ""))
                                if (fromId.isEmpty() || fromId == myInviteCode) return@forEach
                                val msgId = json.optString("msgId", "").ifBlank { newMsgId() }
                                if (isDuplicateAndRecordMsgId(context, seenMsgQueue, seenMsgSet, msgId)) return@forEach

                                when (type) {
                                    "friend_request" -> {
                                        val fromName = json.optString("fromName", "").ifBlank { "Friend-${fromId.takeLast(4)}" }
                                        val fromPub = json.optString("pubKey", "")
                                        val existingPub = peerPubKeys[fromId]
                                        if (!existingPub.isNullOrBlank() && fromPub.isNotBlank() && existingPub != fromPub) return@forEach
                                        if (friends.none { it.id == fromId } && pendingRequests.none { it.fromId == fromId }) {
                                            pendingRequests.add(0, PendingRequest(fromId, fromName, fromPub, nowTimeString()))
                                            showBlindNotification(context, fromId.hashCode())
                                            changed = true
                                        }
                                    }
                                    "friend_accept" -> {
                                        val fromName = json.optString("fromName", "").ifBlank { "Friend-${fromId.takeLast(4)}" }
                                        val fromPub = json.optString("pubKey", "")
                                        val existingPub = peerPubKeys[fromId]
                                        if (!existingPub.isNullOrBlank() && fromPub.isNotBlank() && existingPub != fromPub) return@forEach
                                        if (fromPub.isNotBlank()) {
                                            peerPubKeys[fromId] = fromPub
                                            saveStringMap(context, KEY_PEER_PUBKEYS, peerPubKeys)
                                        }
                                        upsertFriend(friends, fromId, fromName, "E2EE鍵交換完了・相互追加済み", verifiedQr = false)
                                        changed = true
                                    }
                                    "call_offer", "call_answer", "call_ice", "call_hangup" -> {
                                        val senderFriend = friends.firstOrNull { it.id == fromId } ?: return@forEach
                                        if (!senderFriend.verifiedQr) return@forEach
                                        val ephPub = json.optString("ephPub", "")
                                        val aad = "$fromId|$myInviteCode|$msgId|$type"
                                        val decBytes = decryptEphemeralFromPeer(
                                            privKey,
                                            ephPub,
                                            json.optString("iv", ""),
                                            json.optString("ct", ""),
                                            aad
                                        ) ?: return@forEach
                                        val sigJson = try { JSONObject(decBytes.toString(Charsets.UTF_8)) } catch (_: Exception) { null } ?: return@forEach
                                        val callId = sigJson.optString("callId", "")
                                        when (type) {
                                            "call_offer" -> {
                                                val sdp = sigJson.optString("sdp", "")
                                                if (callId.isNotBlank() && sdp.isNotBlank() && callUi == null) {
                                                    val session = CallSessionUi(
                                                        callId = callId,
                                                        peerId = fromId,
                                                        peerName = senderFriend.name,
                                                        phase = CallPhase.INCOMING
                                                    )
                                                    callUi = session
                                                    pendingIncomingOffer = session to sdp
                                                    showBlindNotification(context, fromId.hashCode())
                                                }
                                            }
                                            "call_answer" -> {
                                                val sdp = sigJson.optString("sdp", "")
                                                if (callUi?.callId == callId && sdp.isNotBlank()) {
                                                    EphemeralCallEngine.setRemoteAnswer(sdp)
                                                    callUi = callUi?.copy(phase = CallPhase.CONNECTED)
                                                }
                                            }
                                            "call_ice" -> {
                                                val candStr = sigJson.optString("candidate", "")
                                                if (candStr.isNotBlank()) {
                                                    val cand = IceCandidate(
                                                        sigJson.optString("sdpMid", "0"),
                                                        sigJson.optInt("sdpMLineIndex", 0),
                                                        candStr
                                                    )
                                                    EphemeralCallEngine.addRemoteIce(cand)
                                                }
                                            }
                                            "call_hangup" -> {
                                                if (callUi?.callId == callId || callId.isBlank()) {
                                                    callUi = null
                                                    pendingIncomingOffer = null
                                                    EphemeralCallEngine.closeSession(context)
                                                }
                                            }
                                        }
                                    }
                                    "img_e2ee" -> {
                                        val senderFriend = friends.firstOrNull { it.id == fromId } ?: return@forEach
                                        if (!senderFriend.verifiedQr) return@forEach
                                        val peerPub = peerPubKeys[fromId]
                                        val ephPub = json.optString("ephPub", "")
                                        val aad = "$fromId|$myInviteCode|$msgId|img_e2ee"
                                        val decBytes = if (ephPub.isNotBlank()) {
                                            decryptEphemeralFromPeer(privKey, ephPub, json.optString("iv", ""), json.optString("ct", ""), aad)
                                        } else if (!peerPub.isNullOrBlank()) {
                                            decryptLegacyStaticFromPeer(privKey, peerPub, json.optString("iv", ""), json.optString("ct", ""))
                                        } else null
                                        if (decBytes != null) {
                                            val saved = if (savePhotosEnabled) saveJpegToGallery(context, decBytes) else false
                                            appendIncomingMessage(
                                                msgId = msgId,
                                                fromId = fromId,
                                                text = if (saved) "写真（保存済み）" else "写真（保存なし）",
                                                previewLabel = "[写真]",
                                                imageB64 = Base64.encodeToString(decBytes, Base64.NO_WRAP)
                                            )
                                        } else {
                                            appendIncomingMessage(
                                                msgId = msgId,
                                                fromId = fromId,
                                                text = "[写真復号不可：鍵不一致または未交換]",
                                                previewLabel = "[写真]"
                                            )
                                        }
                                        changed = true
                                    }
                                    "msg_e2ee" -> {
                                        val senderFriend = friends.firstOrNull { it.id == fromId } ?: return@forEach
                                        if (!senderFriend.verifiedQr) return@forEach
                                        val peerPub = peerPubKeys[fromId]
                                        val ephPub = json.optString("ephPub", "")
                                        val aad = "$fromId|$myInviteCode|$msgId|msg_e2ee"
                                        val decBytes = if (ephPub.isNotBlank()) {
                                            decryptEphemeralFromPeer(privKey, ephPub, json.optString("iv", ""), json.optString("ct", ""), aad)
                                        } else if (!peerPub.isNullOrBlank()) {
                                            decryptLegacyStaticFromPeer(privKey, peerPub, json.optString("iv", ""), json.optString("ct", ""))
                                        } else null
                                        val text = decBytes?.toString(Charsets.UTF_8) ?: "[復号不可：鍵不一致または未交換]"
                                        appendIncomingMessage(msgId, fromId, text, text)
                                        changed = true
                                    }
                                }
                            }
                            if (changed && currentCoroutineContext().isActive && pollGeneration.get() == generation) {
                                saveStateDekEncrypted(context, dekRing, friends, messagesByFriend, pendingRequests)
                            }
                        }
                    }
                }

                if (!currentCoroutineContext().isActive ||
                    !lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) ||
                    pollGeneration.get() != generation ||
                    isPurgedLocked(context)
                ) break
                delay(nextPollDelayMs(consecutiveFailures))
            }
        }
    }

    val activeFriend = friends.firstOrNull { it.id == activeChatFriendId }

    fun requestStartCall(friend: FriendItem) {
        if (!friend.verifiedQr) {
            scope.launch { snackbarHostState.showSnackbar("相互QR確認完了後に発信できます") }
            return
        }
        if (callUi != null) {
            scope.launch { snackbarHostState.showSnackbar("すでに通話中です") }
            return
        }
        val granted = context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            startOutgoingCallInternal(friend)
        } else {
            pendingCallFriend = friend
            micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    if (activeFriend != null) {
        val closeChat = {
            cancelNotificationById(context, activeFriend.id.hashCode())
            activeChatFriendId = null
            currentTab = MainTab.TALKS
        }
        BackHandler(onBack = closeChat)

        val threadSnapshot = remember(activeFriend.id, messagesVersion) {
            messagesByFriend[activeFriend.id].orEmpty().toList()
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
            val msgId = newMsgId()
            val aad = "$myInviteCode|${activeFriend.id}|$msgId|img_e2ee"
            val enc = encryptEphemeralForPeer(peerPub, jpegBytes, aad) ?: return@rememberLauncherForActivityResult
            appendOutgoingMessage(
                friendId = activeFriend.id,
                text = "写真（保存なし）",
                previewLabel = "[写真]",
                imageB64 = Base64.encodeToString(jpegBytes, Base64.NO_WRAP),
                packet = JSONObject().apply {
                    put("type", "img_e2ee")
                    put("fromId", myInviteCode)
                    put("msgId", msgId)
                    put("ephPub", enc.optString("ephPub", ""))
                    put("iv", enc.optString("iv", ""))
                    put("ct", enc.optString("ct", ""))
                }
            )
        }

        ChatRoomScreen(
            friend = activeFriend,
            messages = threadSnapshot,
            onBack = closeChat,
            onStartCall = { requestStartCall(activeFriend) },
            onPickImage = {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onDeleteMessage = { msgId -> deleteSingleMessageDek(activeFriend.id, msgId) },
            onSend = { text ->
                val trimmed = text.trim()
                if (trimmed.isEmpty()) return@ChatRoomScreen
                if (!activeFriend.verifiedQr) {
                    scope.launch { snackbarHostState.showSnackbar("相互QR確認完了後に送信できます") }
                    return@ChatRoomScreen
                }
                val peerPub = peerPubKeys[activeFriend.id] ?: return@ChatRoomScreen
                val msgId = newMsgId()
                val aad = "$myInviteCode|${activeFriend.id}|$msgId|msg_e2ee"
                val enc = encryptEphemeralForPeer(peerPub, trimmed.toByteArray(Charsets.UTF_8), aad)
                    ?: return@ChatRoomScreen
                appendOutgoingMessage(
                    friendId = activeFriend.id,
                    text = trimmed,
                    previewLabel = trimmed,
                    packet = JSONObject().apply {
                        put("type", "msg_e2ee")
                        put("fromId", myInviteCode)
                        put("msgId", msgId)
                        put("ephPub", enc.optString("ephPub", ""))
                        put("iv", enc.optString("iv", ""))
                        put("ct", enc.optString("ct", ""))
                    }
                )
            }
        )
    } else {
        Scaffold(
            containerColor = BgDark,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState, modifier = Modifier.navigationBarsPadding())
            },
            topBar = {
                Surface(color = BgDark, modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth().height(66.dp).padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(BgDark),
                                    contentAlignment = Alignment.Center
                                ) {
                                    PrimaShieldLogo(modifier = Modifier.size(32.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (currentTab == MainTab.TALKS) "PRIMA" else currentTab.label,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Secure. Simple. Anonymous.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                            when (currentTab) {
                                MainTab.FRIENDS -> IconButton(onClick = { showAddSheet = true }) {
                                    Icon(Icons.Default.Add, contentDescription = "友達追加", tint = AccentTeal)
                                }
                                MainTab.TALKS -> IconButton(onClick = { showDeleteAllHistoryDialog = true }) {
                                    SkullOutlineIcon(modifier = Modifier.size(24.dp), color = PurgeBodyRed)
                                }
                                MainTab.SETTINGS -> Unit
                            }
                        }
                        HorizontalDivider(color = DividerLight.copy(alpha = 0.7f), thickness = 1.dp)
                    }
                }
            },
            bottomBar = {
                Surface(color = SurfaceDark, modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                    Column {
                        HorizontalDivider(color = DividerLight.copy(alpha = 0.7f), thickness = 1.dp)
                        Row(modifier = Modifier.fillMaxWidth().height(64.dp), verticalAlignment = Alignment.CenterVertically) {
                            TabItem(Modifier.weight(1f), "友達", currentTab == MainTab.FRIENDS, { Icon(Icons.Default.People, null, tint = it) }) { currentTab = MainTab.FRIENDS }
                            TabItem(Modifier.weight(1f), "トークルーム", currentTab == MainTab.TALKS, { Icon(Icons.Default.ChatBubble, null, tint = it) }) { currentTab = MainTab.TALKS }
                            TabItem(Modifier.weight(1f), "設定", currentTab == MainTab.SETTINGS, { Icon(Icons.Default.Settings, null, tint = it) }) { currentTab = MainTab.SETTINGS }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                val openChat: (FriendItem) -> Unit = { friend ->
                    cancelNotificationById(context, friend.id.hashCode())
                    val idx = friends.indexOfFirst { it.id == friend.id }
                    if (idx >= 0) {
                        friends[idx] = friends[idx].copy(unread = 0)
                        saveStateDekEncrypted(context, dekRing, friends, messagesByFriend, pendingRequests)
                    }
                    if (friends.none { it.unread > 0 } && pendingRequests.isEmpty()) {
                        cancelAllNotifications(context)
                    }
                    activeChatFriendId = friend.id
                }
                when (currentTab) {
                    MainTab.FRIENDS -> FriendsTab(
                        friends = friends,
                        pendingRequests = pendingRequests,
                        onApprove = { req ->
                            cancelNotificationById(context, req.fromId.hashCode())
                            val existingPub = peerPubKeys[req.fromId]
                            pendingRequests.removeAll { it.fromId == req.fromId }
                            if (!existingPub.isNullOrBlank() && req.fromPubKey.isNotBlank() && existingPub != req.fromPubKey) {
                                saveStateDekEncrypted(context, dekRing, friends, messagesByFriend, pendingRequests)
                                return@FriendsTab
                            }
                            if (req.fromPubKey.isNotBlank()) {
                                peerPubKeys[req.fromId] = req.fromPubKey
                                saveStringMap(context, KEY_PEER_PUBKEYS, peerPubKeys)
                            }
                            upsertFriend(friends, req.fromId, req.fromName, "E2EE鍵交換完了・相互追加済み", verifiedQr = false)
                            saveStateDekEncrypted(context, dekRing, friends, messagesByFriend, pendingRequests)
                            sendRelayPacket(
                                context,
                                req.fromId,
                                JSONObject().apply {
                                    put("type", "friend_accept")
                                    put("fromId", myInviteCode)
                                    put("msgId", newMsgId())
                                    put("fromName", "Friend-${myInviteCode.takeLast(4)}")
                                    put("pubKey", myPublicKeyB64)
                                }
                            )
                        },
                        onReject = { req ->
                            cancelNotificationById(context, req.fromId.hashCode())
                            pendingRequests.removeAll { it.fromId == req.fromId }
                            saveStateDekEncrypted(context, dekRing, friends, messagesByFriend, pendingRequests)
                        },
                        onOpenChat = openChat
                    )
                    MainTab.TALKS -> TalksTab(friends = friends, onOpenChat = openChat)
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
                        onRequestPurge = { showPurgeStep1Dialog = true },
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

    // オンメモリ通話オーバーレイ（履歴・ログは保存しない）
    val currentCall = callUi
    if (currentCall != null) {
        CallOverlayDialog(
            session = currentCall,
            onAccept = {
                val incoming = pendingIncomingOffer
                if (incoming != null && incoming.first.callId == currentCall.callId) {
                    val granted = context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        pendingIncomingOffer = null
                        acceptIncomingCallInternal(incoming.first, incoming.second)
                    } else {
                        acceptMicPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
            },
            onToggleMute = {
                val next = !currentCall.muted
                EphemeralCallEngine.setMuted(next)
                callUi = currentCall.copy(muted = next)
            },
            onToggleSpeaker = {
                val next = !currentCall.speakerOn
                EphemeralCallEngine.setSpeakerOn(context, next)
                callUi = currentCall.copy(speakerOn = next)
            },
            onHangup = {
                pendingIncomingOffer = null
                hangupCall(notifyPeer = true)
            }
        )
    }

    if (showDeleteAllHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllHistoryDialog = false },
            containerColor = SurfaceDark,
            title = { Text("トーク履歴を破棄", color = TextPrimary) },
            text = {
                Text(
                    "すべてのトーク履歴と復号鍵をこの端末から完全に破棄しますか？（友達リスト・自分のIDは残ります）",
                    color = TextMuted
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteAllHistoryDialog = false
                        deleteAllTalkHistoryDek()
                    }
                ) { Text("破棄する", color = PurgeBodyRed, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllHistoryDialog = false }) { Text("キャンセル", color = TextMuted) }
            }
        )
    }

    if (showPurgeStep1Dialog) {
        AlertDialog(
            onDismissRequest = { showPurgeStep1Dialog = false },
            containerColor = SurfaceDark,
            title = { Text("パージを起動します", color = PurgeTitleRed, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "このID・友達リスト・履歴・通話状態・すべての鍵を完全に破棄します。このPRIMAは二度と使用できなくなります。",
                    color = PurgeBodyRed
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPurgeStep1Dialog = false
                        showPurgeStep2Dialog = true
                    }
                ) { Text("次へ", color = PurgeTitleRed, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { showPurgeStep1Dialog = false }) { Text("キャンセル", color = PurgeBodyRed) }
            }
        )
    }

    if (showPurgeStep2Dialog) {
        AlertDialog(
            onDismissRequest = { showPurgeStep2Dialog = false },
            containerColor = SurfaceDark,
            title = { Text("最終確認", color = PurgeTitleRed, fontWeight = FontWeight.Bold) },
            text = { Text("すべての鍵を破棄し、アプリを完全封鎖します。本当に実行しますか？", color = PurgeBodyRed) },
            confirmButton = {
                Button(
                    onClick = {
                        showPurgeStep2Dialog = false
                        callUi = null
                        pendingIncomingOffer = null
                        executePurgeLockout(context, dekRing, peerPubKeys, seenMsgQueue, seenMsgSet)
                        friends.clear()
                        pendingRequests.clear()
                        messagesByFriend.clear()
                        activeChatFriendId = null
                        purgedLocked = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PurgeTitleRed, contentColor = Color.White)
                ) { Text("実行") }
            },
            dismissButton = {
                TextButton(onClick = { showPurgeStep2Dialog = false }) { Text("キャンセル", color = PurgeBodyRed) }
            }
        )
    }

    if (showAddSheet) {
        var pasteCode by remember { mutableStateOf("") }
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
                            pasteCode = context.getSystemService(ClipboardManager::class.java)
                                ?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                            statusMsg = null
                        }
                    ) {
                        Icon(Icons.Default.ContentPaste, null, tint = AccentTeal, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("貼付", color = AccentTeal)
                    }
                }
                OutlinedTextField(
                    value = pasteCode,
                    onValueChange = { pasteCode = it; statusMsg = null },
                    label = { Text("PRIMA:1:... または KR-... を貼り付け") },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentTeal, unfocusedBorderColor = BorderLight)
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
                            friends.any { it.id == code } -> statusMsg = "すでに
