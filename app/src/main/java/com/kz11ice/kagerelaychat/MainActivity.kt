package com.kz11ice.kagerelaychat

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BgDark = Color(0xFF14191F)
private val SurfaceDark = Color(0xFF1E242B)
private val AccentTeal = Color(0xFF38BDF8)
private val BubbleMine = Color(0xFF1E4E68)
private val BubblePeer = Color(0xFF28313B)
private val TextPrimary = Color(0xFFE6EDF3)
private val TextMuted = Color(0xFF9AA7B2)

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
    val unread: Int = 0
)

private data class ChatMessage(
    val text: String,
    val isMine: Boolean,
    val time: String
)

private val KageDarkScheme = darkColorScheme(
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
    return regenerateSelfId(context)
}

private fun regenerateSelfId(context: Context): String {
    val newId = generateStrongId()
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_SELF_ID, newId)
        .apply()
    return newId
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

private fun saveState(
    context: Context,
    friends: List<FriendItem>,
    messagesByFriend: Map<String, List<ChatMessage>>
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
            }
        )
    }
    root.put("friends", friendsArr)

    val msgsObj = JSONObject()
    messagesByFriend.forEach { (friendId, list) ->
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("text", m.text)
                    put("isMine", m.isMine)
                    put("time", m.time)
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

private fun loadState(
    context: Context
): Pair<List<FriendItem>, Map<String, List<ChatMessage>>>? {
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
                    unread = o.optInt("unread", 0)
                )
            )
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
                        time = m.optString("time", "")
                    )
                )
            }
            messagesByFriend[k] = list
        }
        friends to messagesByFriend
    } catch (_: Exception) {
        null
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = KageDarkScheme) {
                KageRelayApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KageRelayApp() {
    val context = LocalContext.current
    var myInviteCode by remember { mutableStateOf(getOrCreateSelfId(context)) }
    val authTokens = remember { loadAuthTokens(context) }

    val loaded = remember { loadState(context) }

    var currentTab by remember { mutableStateOf(MainTab.TALKS) }
    var activeChatFriendId by remember { mutableStateOf<String?>(null) }
    var showAddSheet by remember { mutableStateOf(false) }
    var copiedNotice by remember { mutableStateOf(false) }
    var messagesVersion by remember { mutableIntStateOf(0) }

    val friends = remember {
        mutableStateListOf<FriendItem>().apply {
            if (loaded != null && loaded.first.isNotEmpty()) {
                addAll(loaded.first)
            } else {
                add(FriendItem("KR-1001", "Aoi", "了解、後でまた送るね", "14:20", 1))
                add(FriendItem("KR-2044", "Ren", "疎通テストOK", "昨日", 0))
            }
        }
    }

    val messagesByFriend = remember {
        mutableMapOf<String, MutableList<ChatMessage>>().apply {
            if (loaded != null) {
                loaded.second.forEach { (k, v) ->
                    put(k, v.toMutableList())
                }
            }
            if (!containsKey("KR-1001")) {
                put(
                    "KR-1001",
                    mutableListOf(
                        ChatMessage("テスト送信できた？", true, "14:18"),
                        ChatMessage("了解、後でまた送るね", false, "14:20")
                    )
                )
            }
            if (!containsKey("KR-2044")) {
                put(
                    "KR-2044",
                    mutableListOf(
                        ChatMessage("疎通テストOK", false, "昨日")
                    )
                )
            }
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
        ChatRoomScreen(
            friend = activeFriend,
            messages = threadSnapshot,
            onBack = {
                activeChatFriendId = null
                currentTab = MainTab.TALKS
            },
            onSend = { text ->
                val trimmed = text.trim()
                if (trimmed.isNotEmpty()) {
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
                    saveState(context, friends, messagesByFriend)
                }
            }
        )
    } else {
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
                        onOpenChat = { friend ->
                            val idx = friends.indexOfFirst { it.id == friend.id }
                            if (idx >= 0) {
                                friends[idx] = friends[idx].copy(unread = 0)
                                saveState(context, friends, messagesByFriend)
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
                                saveState(context, friends, messagesByFriend)
                            }
                            activeChatFriendId = friend.id
                        }
                    )
                    MainTab.SETTINGS -> SettingsTab(
                        selfId = myInviteCode,
                        friendCount = friends.size,
                        onRegenerateId = {
                            myInviteCode = regenerateSelfId(context)
                            copiedNotice = false
                        },
                        onCopyId = {
                            val cm = context.getSystemService(ClipboardManager::class.java)
                            cm?.setPrimaryClip(ClipData.newPlainText("invite", myInviteCode))
                        }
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
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "自分の招待コード（自動生成・保存）",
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
                            Button(
                                onClick = {
                                    myInviteCode = regenerateSelfId(context)
                                    copiedNotice = false
                                    statusMsg = "新しいIDを生成して保存しました"
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BubblePeer,
                                    contentColor = TextPrimary
                                )
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("ID生成")
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFF2B343F))
                Text(
                    text = "相手のIDを貼って友達認証・紐付け",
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
                                    add(0, FriendItem(code, display, "認証完了・まだメッセージはありません", "", 0))
                                }
                                friends.clear()
                                friends.addAll(updated)
                                saveState(context, friends, messagesByFriend)
                                showAddSheet = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = BubbleMine, contentColor = TextPrimary)
                ) {
                    Text("認証して友達追加")
                }
                Spacer(Modifier.height(12.dp))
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
                    Text(friend.name, color = TextPrimary, fontWeight = FontWeight.Medium)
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
    friendCount: Int,
    onRegenerateId: () -> Unit,
    onCopyId: () -> Unit
) {
    var regeneratedNotice by remember { mutableStateOf(false) }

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
                Text("自分の端末ID（自動生成・保存）", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Text(selfId, style = MaterialTheme.typography.bodyMedium, color = AccentTeal)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            onRegenerateId()
                            regeneratedNotice = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BubbleMine, contentColor = TextPrimary)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("ID生成")
                    }
                    Button(
                        onClick = onCopyId,
                        colors = ButtonDefaults.buttonColors(containerColor = BubblePeer, contentColor = TextPrimary)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("コピー")
                    }
                }
                if (regeneratedNotice) {
                    Text(
                        text = "新しいIDを保存しました（8a/6a で別IDにして相互登録してください）",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
            HorizontalDivider(color = Color(0xFF1F2730))
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text("認証済み友達数: ${friendCount}人", color = TextPrimary, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(2.dp))
                Text("重複IDの上書き防止・自分IDブロック有効", style = MaterialTheme.typography.bodySmall, color = TextMuted)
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
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("メッセージ（MVP1.5）", color = TextMuted) },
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
                    Spacer(Modifier.width(8.dp))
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
