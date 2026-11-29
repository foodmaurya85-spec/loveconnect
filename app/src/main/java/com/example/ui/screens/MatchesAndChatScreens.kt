package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.CallType
import com.example.data.model.ChatMessage
import com.example.data.model.MatchRoom
import com.example.data.model.MessageType
import com.example.data.model.ReportReason
import com.example.ui.components.PhotoResolverImage
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.ReportAndBlockDialog
import com.example.ui.theme.LoveGradient
import com.example.ui.theme.OrchidAccent
import com.example.ui.theme.RoseBright
import com.example.ui.theme.SuperLikeBlue
import com.example.ui.theme.VerifiedEmerald
import com.example.viewmodel.UiState
import kotlinx.coroutines.delay

@Composable
fun MatchesScreen(
    currentUserId: String,
    matchesState: UiState<List<MatchRoom>>,
    onOpenChat: (MatchRoom) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Matches",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("Search matches...") },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp)
        )

        when (matchesState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RoseBright)
            }
            is UiState.Error -> Text(matchesState.message, color = MaterialTheme.colorScheme.error)
            is UiState.Success -> {
                val allMatches = matchesState.data
                val filtered = if (searchQuery.isBlank()) allMatches else allMatches.filter {
                    it.peerName(currentUserId).contains(searchQuery, ignoreCase = true)
                }
                if (filtered.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ChatBubble,
                                contentDescription = null,
                                tint = OrchidAccent.copy(alpha = 0.7f),
                                modifier = Modifier.size(56.dp)
                            )
                            Text("No matches yet", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "Swipe right in Discover to spark your first mutual connection.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    Text(
                        text = "New Matches",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        items(filtered, key = { "rail_${it.id}" }) { match ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(74.dp)
                                    .clickable { onOpenChat(match) }
                            ) {
                                ProfileAvatar(
                                    photoKey = match.peerPhotoKey(currentUserId),
                                    contentDescription = match.peerName(currentUserId),
                                    size = 66.dp,
                                    showOnlineDot = true
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = match.peerName(currentUserId),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Text(
                        text = "Messages",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filtered, key = { it.id }) { match ->
                            MatchConversationRow(
                                match = match,
                                currentUserId = currentUserId,
                                onClick = { onOpenChat(match) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchConversationRow(
    match: MatchRoom,
    currentUserId: String,
    onClick: () -> Unit
) {
    val unread = match.myUnreadCount(currentUserId)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("match_row_${match.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            ProfileAvatar(
                photoKey = match.peerPhotoKey(currentUserId),
                contentDescription = match.peerName(currentUserId),
                size = 56.dp,
                showOnlineDot = true
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${match.peerName(currentUserId)}, ${match.peerAge(currentUserId)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = if (match.isPeerTyping(currentUserId)) "Typing..." else match.lastMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (match.isPeerTyping(currentUserId)) RoseBright else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (unread > 0L) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(RoseBright),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = unread.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun ChatScreen(
    match: MatchRoom,
    currentUserId: String,
    messagesState: UiState<List<ChatMessage>>,
    readReceiptsEnabled: Boolean,
    onBack: () -> Unit,
    onSendMessage: (String, MessageType, String, Long) -> Unit,
    onSetTyping: (Boolean) -> Unit,
    onMarkRead: (List<ChatMessage>) -> Unit,
    onStartCall: (CallType) -> Unit,
    onUnmatch: () -> Unit,
    onReportAndBlock: (ReportReason, String) -> Unit
) {
    val context = LocalContext.current
    var messageInput by remember { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }
    var showUnmatchConfirm by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var isRecordingVoice by remember { mutableStateOf(false) }
    var recordingSec by remember { mutableLongStateOf(0L) }

    val listState = rememberLazyListState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onSendMessage("Shared a photo", MessageType.IMAGE, uri.toString(), 0L)
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            isRecordingVoice = true
            recordingSec = 0L
        }
    }

    LaunchedEffect(isRecordingVoice) {
        if (isRecordingVoice) {
            while (isRecordingVoice && recordingSec < 60L) {
                delay(1000)
                recordingSec++
            }
        }
    }

    DisposableEffect(match.id) {
        onDispose {
            onSetTyping(false)
        }
    }

    val currentMessages = (messagesState as? UiState.Success)?.data.orEmpty()
    LaunchedEffect(currentMessages.size) {
        if (currentMessages.isNotEmpty()) {
            listState.animateScrollToItem(currentMessages.lastIndex)
            onMarkRead(currentMessages)
        }
    }

    Scaffold(
        topBar = {
            Surface(tonalElevation = 4.dp) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .safeDrawingPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to matches")
                    }
                    ProfileAvatar(
                        photoKey = match.peerPhotoKey(currentUserId),
                        contentDescription = match.peerName(currentUserId),
                        size = 42.dp,
                        showOnlineDot = true
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = match.peerName(currentUserId),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (match.isPeerTyping(currentUserId)) "Typing..." else "Online now",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (match.isPeerTyping(currentUserId)) RoseBright else VerifiedEmerald
                        )
                    }
                    IconButton(
                        onClick = { onStartCall(CallType.VOICE) },
                        modifier = Modifier.testTag("chat_voice_call_button")
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = "Voice call", tint = RoseBright)
                    }
                    IconButton(
                        onClick = { onStartCall(CallType.VIDEO) },
                        modifier = Modifier.testTag("chat_video_call_button")
                    ) {
                        Icon(Icons.Filled.Videocam, contentDescription = "Video call", tint = OrchidAccent)
                    }
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "More safety options")
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("Unmatch") },
                                onClick = {
                                    showMenu = false
                                    showUnmatchConfirm = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Report & Block", color = MaterialTheme.colorScheme.error) },
                                onClick = {
                                    showMenu = false
                                    showReportDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            when (messagesState) {
                is UiState.Loading -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = RoseBright)
                }
                is UiState.Error -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(messagesState.message, color = MaterialTheme.colorScheme.error)
                }
                is UiState.Success -> {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        if (messagesState.data.isEmpty()) {
                            item {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "You matched with ${match.peerName(currentUserId)}! Send a friendly opener, photo, or voice note.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        }
                        items(messagesState.data, key = { it.id }) { msg ->
                            ChatMessageBubble(
                                message = msg,
                                isMine = msg.senderId == currentUserId,
                                showReadReceipts = readReceiptsEnabled
                            )
                        }
                    }
                }
            }

            // Emoji quick bar
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                listOf("❤️", "😊", "✨", "🔥", "☕", "🎉").forEach { emoji ->
                    Text(
                        text = emoji,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                messageInput += emoji
                                onSetTyping(true)
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Voice recording banner or composer bar
            Surface(tonalElevation = 6.dp) {
                if (isRecordingVoice) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.GraphicEq, null, tint = RoseBright)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Recording voice note (${recordingSec}s)...",
                                color = RoseBright,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { isRecordingVoice = false }) { Text("Cancel") }
                            IconButton(
                                onClick = {
                                    val dur = recordingSec.coerceAtLeast(1L)
                                    isRecordingVoice = false
                                    onSendMessage("Voice note", MessageType.VOICE, "0:${dur.toString().padStart(2, '0')}", dur)
                                },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(RoseBright)
                            ) {
                                Icon(Icons.Filled.Stop, contentDescription = "Send voice message", tint = Color.White)
                            }
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        IconButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("chat_photo_button")
                        ) {
                            Icon(Icons.Filled.Image, contentDescription = "Share image", tint = OrchidAccent)
                        }
                        IconButton(
                            onClick = {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
                                    == PackageManager.PERMISSION_GRANTED
                                ) {
                                    isRecordingVoice = true
                                    recordingSec = 0L
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            modifier = Modifier.testTag("chat_voice_note_button")
                        ) {
                            Icon(Icons.Filled.Mic, contentDescription = "Record voice message", tint = RoseBright)
                        }
                        OutlinedTextField(
                            value = messageInput,
                            onValueChange = {
                                if (it.length <= 1000) {
                                    messageInput = it
                                    onSetTyping(it.isNotBlank())
                                }
                            },
                            placeholder = { Text("Message ${match.peerName(currentUserId)}...") },
                            maxLines = 3,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_message_input")
                        )
                        Spacer(Modifier.width(6.dp))
                        IconButton(
                            onClick = {
                                val text = messageInput.trim()
                                if (text.isNotEmpty()) {
                                    messageInput = ""
                                    onSetTyping(false)
                                    onSendMessage(text, MessageType.TEXT, "", 0L)
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(LoveGradient)
                                .testTag("chat_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send message",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }

    if (showUnmatchConfirm) {
        AlertDialog(
            onDismissRequest = { showUnmatchConfirm = false },
            title = { Text("Unmatch ${match.peerName(currentUserId)}?") },
            text = { Text("This permanently closes the chat and removes the match.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showUnmatchConfirm = false
                        onUnmatch()
                    }
                ) { Text("Unmatch", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showUnmatchConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showReportDialog) {
        ReportAndBlockDialog(
            targetName = match.peerName(currentUserId),
            onDismiss = { showReportDialog = false },
            onSubmit = { reason, details ->
                showReportDialog = false
                onReportAndBlock(reason, details)
            }
        )
    }
}

@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    isMine: Boolean,
    showReadReceipts: Boolean
) {
    Row(
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            color = if (isMine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (isMine) 20.dp else 4.dp,
                bottomEnd = if (isMine) 4.dp else 20.dp
            ),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(12.dp)
            ) {
                when (message.type) {
                    MessageType.IMAGE -> {
                        if (message.mediaLabel.isNotBlank()) {
                            PhotoResolverImage(
                                photoKey = message.mediaLabel,
                                contentDescription = "Shared chat photo",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        }
                        if (message.text.isNotBlank()) {
                            Text(
                                text = message.text,
                                color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    MessageType.VOICE -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = "Voice note",
                                tint = if (isMine) Color.White else RoseBright
                            )
                            Text(
                                text = "Voice message • ${message.voiceDurationSec}s",
                                color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    MessageType.TEXT -> {
                        Text(
                            text = message.text,
                            color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                if (isMine && showReadReceipts) {
                    Row(
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DoneAll,
                            contentDescription = if (message.readByRecipient) "Read" else "Sent",
                            tint = if (message.readByRecipient) SuperLikeBlue else Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (message.readByRecipient) "Read" else "Sent",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }
            }
        }
    }
}
