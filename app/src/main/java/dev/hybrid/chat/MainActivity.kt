package dev.hybrid.chat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PeopleOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HybridTheme {
                HybridChatApp()
            }
        }
    }
}

private val Ink = Color(0xFF17252B)
private val Muted = Color(0xFF75858B)
private val Canvas = Color(0xFFF4F7F7)
private val SurfaceWhite = Color(0xFFFFFFFF)
private val Accent = Color(0xFF087E78)
private val AccentSoft = Color(0xFFDDF3EF)
private val MineBubble = Color(0xFFDDF3E9)
private val OtherBubble = Color(0xFFFFFFFF)

@Composable
private fun HybridTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Accent,
            onPrimary = Color.White,
            secondary = Color(0xFF467C78),
            background = Canvas,
            surface = SurfaceWhite,
            onSurface = Ink,
            onBackground = Ink
        ),
        content = content
    )
}

private enum class HomeTab(val label: String) {
    CHATS("Chat"),
    CONTACTS("Kontak"),
    SETTINGS("Pengaturan")
}

private data class ChatThread(
    val id: String,
    val name: String,
    val preview: String,
    val time: String,
    val unread: Int,
    val online: Boolean,
    val tint: Color
)

private data class Contact(
    val id: String,
    val name: String,
    val detail: String,
    val online: Boolean,
    val tint: Color
)

private data class ChatMessage(
    val id: String,
    val text: String,
    val time: String,
    val mine: Boolean,
    val read: Boolean = false
)

@Composable
private fun HybridChatApp() {
    val chats = remember {
        mutableStateListOf<ChatThread>().apply { addAll(sampleChats()) }
    }
    val contacts = remember { sampleContacts() }
    val messageStore = remember {
        mutableStateMapOf<String, androidx.compose.runtime.snapshots.SnapshotStateList<ChatMessage>>().apply {
            put("nadya", mutableStateListOf(
                ChatMessage("n1", "Pagi! Nanti jadi belajar bareng?", "09.12", false),
                ChatMessage("n2", "Jadi, aku kabari lagi ya.", "09.13", true, true),
                ChatMessage("n3", "Okee, makasih!", "09.14", false)
            ))
            put("raka", mutableStateListOf(
                ChatMessage("r1", "File tugasnya sudah aku kirim.", "Kemarin", false),
                ChatMessage("r2", "Sip, sudah masuk. Terima kasih.", "Kemarin", true, true)
            ))
            put("keluarga", mutableStateListOf(
                ChatMessage("f1", "Jangan lupa kabari kalau sudah sampai.", "08.05", false),
                ChatMessage("f2", "Siap.", "08.07", true, true)
            ))
        }
    }

    var selectedTab by remember { mutableStateOf(HomeTab.CHATS) }
    var activeThreadId by remember { mutableStateOf<String?>(null) }
    val activeThread = chats.firstOrNull { it.id == activeThreadId }

    fun openContact(contact: Contact) {
        val existing = chats.firstOrNull { it.id == contact.id }
        if (existing == null) {
            chats.add(
                0,
                ChatThread(
                    id = contact.id,
                    name = contact.name,
                    preview = "Mulai percakapan",
                    time = "",
                    unread = 0,
                    online = contact.online,
                    tint = contact.tint
                )
            )
            messageStore[contact.id] = mutableStateListOf()
        }
        activeThreadId = contact.id
    }

    if (activeThread != null) {
        val threadMessages = messageStore[activeThread.id] ?: remember(activeThread.id) {
            mutableStateListOf()
        }
        ChatRoomScreen(
            thread = activeThread,
            messages = threadMessages,
            onBack = { activeThreadId = null },
            onSend = { text ->
                threadMessages.add(
                    ChatMessage(
                        id = "m-${System.currentTimeMillis()}",
                        text = text,
                        time = "Sekarang",
                        mine = true
                    )
                )
                val index = chats.indexOfFirst { it.id == activeThread.id }
                if (index >= 0) {
                    chats[index] = chats[index].copy(
                        preview = text,
                        time = "Sekarang",
                        unread = 0
                    )
                }
            }
        )
    } else {
        HomeScreen(
            selectedTab = selectedTab,
            chats = chats,
            contacts = contacts,
            onTabSelected = { selectedTab = it },
            onOpenChat = { thread ->
                activeThreadId = thread.id
                val index = chats.indexOfFirst { it.id == thread.id }
                if (index >= 0) chats[index] = chats[index].copy(unread = 0)
            },
            onOpenContact = ::openContact
        )
    }
}

@Composable
private fun HomeScreen(
    selectedTab: HomeTab,
    chats: List<ChatThread>,
    contacts: List<Contact>,
    onTabSelected: (HomeTab) -> Unit,
    onOpenChat: (ChatThread) -> Unit,
    onOpenContact: (Contact) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Canvas)
    ) {
        HomeHeader(
            title = when (selectedTab) {
                HomeTab.CHATS -> "Hybrid Chat"
                HomeTab.CONTACTS -> "Kontak"
                HomeTab.SETTINGS -> "Pengaturan"
            },
            subtitle = when (selectedTab) {
                HomeTab.CHATS -> "Pesan pribadi, satu ruang."
                HomeTab.CONTACTS -> "Orang yang bisa kamu hubungi."
                HomeTab.SETTINGS -> "Atur pengalaman aplikasimu."
            }
        )

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                HomeTab.CHATS -> ChatsPage(chats = chats, onOpenChat = onOpenChat)
                HomeTab.CONTACTS -> ContactsPage(
                    contacts = contacts,
                    onOpenContact = onOpenContact
                )
                HomeTab.SETTINGS -> SettingsPage()
            }
        }

        NavigationBar(
            containerColor = SurfaceWhite,
            windowInsets = WindowInsets.navigationBars
        ) {
            NavigationBarItem(
                selected = selectedTab == HomeTab.CHATS,
                onClick = { onTabSelected(HomeTab.CHATS) },
                icon = { Icon(Icons.Default.ChatBubbleOutline, contentDescription = null) },
                label = { Text("Chat") }
            )
            NavigationBarItem(
                selected = selectedTab == HomeTab.CONTACTS,
                onClick = { onTabSelected(HomeTab.CONTACTS) },
                icon = { Icon(Icons.Default.PeopleOutline, contentDescription = null) },
                label = { Text("Kontak") }
            )
            NavigationBarItem(
                selected = selectedTab == HomeTab.SETTINGS,
                onClick = { onTabSelected(HomeTab.SETTINGS) },
                icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                label = { Text("Setelan") }
            )
        }
    }
}

@Composable
private fun HomeHeader(title: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceWhite)
            .padding(start = 20.dp, end = 12.dp, top = 22.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Ink,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                color = Muted,
                fontSize = 12.sp
            )
        }
        IconButton(onClick = {}, enabled = false) {
            Icon(Icons.Default.Search, contentDescription = "Cari", tint = Ink)
        }
        IconButton(onClick = {}) {
            Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = Ink)
        }
    }
}

@Composable
private fun ChatsPage(
    chats: List<ChatThread>,
    onOpenChat: (ChatThread) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = chats.filter {
        it.name.contains(query, ignoreCase = true) ||
            it.preview.contains(query, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            placeholder = { Text("Cari percakapan") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp)
        )
        if (filtered.isEmpty()) {
            EmptyState(
                title = "Belum ada percakapan",
                subtitle = "Percakapan yang kamu mulai akan muncul di sini."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 12.dp, end = 12.dp, bottom = 20.dp
                )
            ) {
                items(filtered, key = { it.id }) { chat ->
                    ChatListItem(chat = chat, onClick = { onOpenChat(chat) })
                }
            }
        }
    }
}

@Composable
private fun ChatListItem(chat: ChatThread, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        color = SurfaceWhite,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 0.5.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Avatar(name = chat.name, tint = chat.tint, online = chat.online, size = 52.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    chat.name,
                    color = Ink,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    chat.preview,
                    color = Muted,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(chat.time, color = Muted, fontSize = 10.sp)
                if (chat.unread > 0) {
                    Spacer(Modifier.height(6.dp))
                    Surface(color = Accent, shape = CircleShape) {
                        Text(
                            chat.unread.toString(),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactsPage(
    contacts: List<Contact>,
    onOpenContact: (Contact) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            "Daftar kontak",
            modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 8.dp),
            fontWeight = FontWeight.SemiBold,
            color = Muted,
            fontSize = 12.sp
        )
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = 12.dp, vertical = 4.dp
            )
        ) {
            items(contacts, key = { it.id }) { contact ->
                Surface(
                    onClick = { onOpenContact(contact) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceWhite
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Avatar(
                            name = contact.name,
                            tint = contact.tint,
                            online = contact.online,
                            size = 48.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(contact.name, color = Ink, fontWeight = FontWeight.SemiBold)
                            Text(contact.detail, color = Muted, fontSize = 12.sp)
                        }
                        TextButton(onClick = { onOpenContact(contact) }) {
                            Text("Pesan")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsPage() {
    var notifications by remember { mutableStateOf(true) }
    var readReceipts by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Avatar("Kamu", AccentSoft, online = true, size = 58.dp)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Profil lokal", fontWeight = FontWeight.Bold, color = Ink)
                    Text("Profil demo · belum terhubung", color = Muted, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        SettingSwitchRow(
            icon = { Icon(Icons.Default.NotificationsNone, contentDescription = null) },
            title = "Notifikasi",
            subtitle = "Preferensi notifikasi pada prototipe",
            checked = notifications,
            onCheckedChange = { notifications = it }
        )
        SettingSwitchRow(
            icon = { Icon(Icons.Default.DoneAll, contentDescription = null) },
            title = "Tanda dibaca",
            subtitle = "Pengaturan tampilan lokal",
            checked = readReceipts,
            onCheckedChange = { readReceipts = it }
        )
        SettingInfoRow(
            icon = { Icon(Icons.Default.Lock, contentDescription = null) },
            title = "Privasi dan keamanan",
            subtitle = "Kontrol privasi akan ditambahkan pada tahap berikutnya."
        )
        SettingInfoRow(
            icon = { Icon(Icons.Default.Info, contentDescription = null) },
            title = "Tentang Hybrid Chat",
            subtitle = "Prototipe aplikasi pesan mandiri · v3.4.4-dev"
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Catatan: ini masih prototipe lokal. Akun, sinkronisasi, dan pesan antarperangkat belum aktif.",
            color = Muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

@Composable
private fun SettingSwitchRow(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(color = AccentSoft, shape = RoundedCornerShape(12.dp)) {
            Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                icon()
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Ink, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingInfoRow(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(color = AccentSoft, shape = RoundedCornerShape(12.dp)) {
            Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                icon()
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Ink, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun Avatar(
    name: String,
    tint: Color,
    online: Boolean,
    size: androidx.compose.ui.unit.Dp
) {
    Box(modifier = Modifier.size(size)) {
        Surface(color = tint, shape = CircleShape, modifier = Modifier.fillMaxSize()) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    name.split(" ").take(2).mapNotNull { it.firstOrNull()?.toString() }
                        .joinToString("").uppercase(),
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF31514E),
                    fontSize = 16.sp
                )
            }
        }
        if (online) {
            Surface(
                color = Color(0xFF27AE72),
                shape = CircleShape,
                modifier = Modifier
                    .size(11.dp)
                    .align(Alignment.BottomEnd)
            ) {}
        }
    }
}

@Composable
private fun EmptyState(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(color = AccentSoft, shape = CircleShape) {
            Icon(
                Icons.Default.ChatBubbleOutline,
                contentDescription = null,
                modifier = Modifier.padding(18.dp).size(34.dp),
                tint = Accent
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(title, fontWeight = FontWeight.Bold, color = Ink)
        Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatRoomScreen(
    thread: ChatThread,
    messages: List<ChatMessage>,
    onBack: () -> Unit,
    onSend: (String) -> Unit
) {
    var draft by remember(thread.id) { mutableStateOf("") }
    var selectedMessage by remember(thread.id) { mutableStateOf<ChatMessage?>(null) }
    var selectedBounds by remember(thread.id) { mutableStateOf<Rect?>(null) }
    var rootCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val density = LocalDensity.current
    val listState = rememberLazyListState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Canvas)
            .onGloballyPositioned { rootCoordinates = it }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (selectedMessage != null) Modifier.blur(18.dp) else Modifier)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceWhite)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                }
                Avatar(thread.name, thread.tint, thread.online, 42.dp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(thread.name, color = Ink, fontWeight = FontWeight.Bold)
                    Text(
                        if (thread.online) "Online" else "Terakhir terlihat baru-baru ini",
                        color = Muted,
                        fontSize = 11.sp
                    )
                }
                IconButton(onClick = {}) {
                    Icon(Icons.Default.Call, contentDescription = "Telepon")
                }
                IconButton(onClick = {}) {
                    Icon(Icons.Default.VideoCall, contentDescription = "Video")
                }
                IconButton(onClick = {}) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                }
            }

            LazyColumn(
                state = listState,
                reverseLayout = true,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 12.dp, vertical = 14.dp
                ),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                items(messages.asReversed(), key = { it.id }) { message ->
                    MessageBubble(
                        message = message,
                        onLongPress = { selectedMessage = message },
                        onPositioned = { coordinates ->
                            if (selectedMessage?.id == message.id) {
                                val root = rootCoordinates
                                if (root != null) {
                                    val position = root.localPositionOf(coordinates, Offset.Zero)
                                    selectedBounds = Rect(
                                        position.x,
                                        position.y,
                                        position.x + coordinates.size.width,
                                        position.y + coordinates.size.height
                                    )
                                }
                            }
                        }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Canvas)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Tulis pesan…") },
                    shape = RoundedCornerShape(24.dp),
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            val text = draft.trim()
                            if (text.isNotEmpty()) {
                                onSend(text)
                                draft = ""
                            }
                        }
                    )
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    onClick = {
                        val text = draft.trim()
                        if (text.isNotEmpty()) {
                            onSend(text)
                            draft = ""
                        }
                    },
                    color = Accent,
                    shape = CircleShape
                ) {
                    Icon(
                        Icons.Default.Send,
                        contentDescription = "Kirim",
                        tint = Color.White,
                        modifier = Modifier.padding(14.dp).size(21.dp)
                    )
                }
            }
        }

        val selected = selectedMessage
        val bounds = selectedBounds
        if (selected != null && bounds != null) {
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            bounds.left.roundToInt(),
                            bounds.top.roundToInt()
                        )
                    }
                    .width(with(density) { bounds.width.toDp() })
                    .height(with(density) { bounds.height.toDp() })
            ) {
                MessageBubble(message = selected, modifier = Modifier.fillMaxSize())
            }
        }

        if (selected != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp, start = 12.dp, end = 12.dp),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceWhite,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("1 pesan dipilih", color = Ink, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(12.dp))
                    TextButton(onClick = { selectedMessage = null; selectedBounds = null }) {
                        Text("Tutup", color = Accent)
                    }
                    IconButton(onClick = { selectedMessage = null; selectedBounds = null }) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup pilihan")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageBubble(
    message: ChatMessage,
    modifier: Modifier = Modifier,
    onLongPress: (() -> Unit)? = null,
    onPositioned: ((LayoutCoordinates) -> Unit)? = null
) {
    val alignment = if (message.mine) Arrangement.End else Arrangement.Start
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = alignment
    ) {
        val interactionModifier = if (onLongPress != null) {
            Modifier.combinedClickable(
                onClick = {},
                onLongClick = onLongPress
            )
        } else {
            Modifier
        }
        val positionModifier = if (onPositioned != null) {
            Modifier.onGloballyPositioned(onPositioned)
        } else {
            Modifier
        }

        Surface(
            modifier = modifier
                .widthIn(max = 320.dp)
                .then(positionModifier)
                .then(interactionModifier),
            color = if (message.mine) MineBubble else OtherBubble,
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomEnd = if (message.mine) 5.dp else 18.dp,
                bottomStart = if (message.mine) 18.dp else 5.dp
            ),
            shadowElevation = 0.5.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)) {
                Text(message.text, color = Ink, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(message.time, color = Muted, fontSize = 9.sp)
                    if (message.mine) {
                        Spacer(Modifier.width(3.dp))
                        Icon(
                            if (message.read) Icons.Default.DoneAll else Icons.Default.Check,
                            contentDescription = if (message.read) "Dibaca" else "Terkirim",
                            tint = if (message.read) Accent else Muted,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun sampleChats() = listOf(
    ChatThread(
        "nadya", "Nadya", "Okee, makasih!", "09.14", 2, true,
        Color(0xFFB8DDD2)
    ),
    ChatThread(
        "raka", "Raka", "Sip, sudah masuk. Terima kasih.", "Kemarin", 0, false,
        Color(0xFFE7D5B7)
    ),
    ChatThread(
        "keluarga", "Keluarga", "Siap.", "08.07", 0, true,
        Color(0xFFD6D5F0)
    )
)

private fun sampleContacts() = listOf(
    Contact("nadya", "Nadya", "Online", true, Color(0xFFB8DDD2)),
    Contact("raka", "Raka", "Terakhir terlihat kemarin", false, Color(0xFFE7D5B7)),
    Contact("keluarga", "Keluarga", "Online", true, Color(0xFFD6D5F0)),
    Contact("dimas", "Dimas", "Tersedia", false, Color(0xFFF0D1D1)),
    Contact("salsa", "Salsa", "Tersedia", true, Color(0xFFD2E4F3))
)
