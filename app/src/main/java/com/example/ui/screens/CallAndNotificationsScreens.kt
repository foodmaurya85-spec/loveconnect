package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.AppNotification
import com.example.data.model.CallSession
import com.example.data.model.CallStatus
import com.example.data.model.CallType
import com.example.data.model.NotificationCategory
import com.example.data.model.ReportReason
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.ReportAndBlockDialog
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.OrchidAccent
import com.example.ui.theme.PlumDeep
import com.example.ui.theme.PlumNightGradient
import com.example.ui.theme.PlumSurfaceElevated
import com.example.ui.theme.RoseBright
import com.example.ui.theme.SuperLikeBlue
import com.example.ui.theme.VerifiedEmerald
import com.example.viewmodel.UiState
import kotlinx.coroutines.delay

@Composable
fun VideoVoiceCallingScreen(
    callSession: CallSession,
    peerPhotoKey: String,
    currentUserId: String,
    onUpdateCallStatus: (String, CallStatus, Long) -> Unit,
    onReportAndBlock: (String, ReportReason, String) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val isVideo = callSession.type == CallType.VIDEO
    val peerId = if (callSession.callerId == currentUserId) callSession.calleeId else callSession.callerId
    val peerName = if (callSession.callerId == currentUserId) callSession.calleeName else callSession.callerName

    var callStatus by remember(callSession.id) { mutableStateOf(callSession.callStatus) }
    var elapsedSec by remember(callSession.id) { mutableLongStateOf(0L) }
    var isMuted by remember { mutableStateOf(false) }
    var isSpeakerOn by remember { mutableStateOf(isVideo) }
    var isCameraEnabled by remember { mutableStateOf(isVideo) }
    var showReportDialog by remember { mutableStateOf(false) }
    var permissionsGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED &&
                (!isVideo || ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val audioOk = results[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        val cameraOk = !isVideo || results[Manifest.permission.CAMERA] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        permissionsGranted = audioOk && cameraOk
    }

    LaunchedEffect(Unit) {
        if (!permissionsGranted) {
            val perms = if (isVideo) {
                arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA)
            } else {
                arrayOf(Manifest.permission.RECORD_AUDIO)
            }
            permissionLauncher.launch(perms)
        }
    }

    LaunchedEffect(callStatus) {
        if (callStatus == CallStatus.CONNECTED) {
            while (callStatus == CallStatus.CONNECTED) {
                delay(1000)
                elapsedSec++
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PlumNightGradient)
            .safeDrawingPadding()
            .padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize()
        ) {
            // Top bar with safety report button
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (isVideo) "Encrypted Video Call" else "Encrypted Voice Call",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                IconButton(
                    onClick = { showReportDialog = true },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                ) {
                    Icon(Icons.Filled.Shield, contentDescription = "Report and block", tint = Color.White)
                }
            }

            // Center peer avatar / video preview
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (isVideo && isCameraEnabled && permissionsGranted) {
                    Surface(
                        color = PlumSurfaceElevated,
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(260.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            ProfileAvatar(
                                photoKey = peerPhotoKey,
                                contentDescription = peerName,
                                size = 120.dp
                            )
                            Surface(
                                color = PlumDeep.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "Camera Active",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VerifiedEmerald,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                } else {
                    ProfileAvatar(
                        photoKey = peerPhotoKey,
                        contentDescription = peerName,
                        size = 140.dp
                    )
                }

                Text(
                    text = peerName,
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White
                )

                val statusText = when {
                    !permissionsGranted -> "Microphone / Camera permission needed for full media"
                    callStatus == CallStatus.RINGING -> "Ringing..."
                    callStatus == CallStatus.CONNECTED -> {
                        val mins = elapsedSec / 60
                        val secs = elapsedSec % 60
                        "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
                    }
                    callStatus == CallStatus.REJECTED -> "Call declined"
                    else -> "Call ended"
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (callStatus == CallStatus.CONNECTED) VerifiedEmerald else Color.White.copy(0.78f)
                )
            }

            // Call controls (Accept/Reject while ringing, media toggles + End while connected)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (callStatus == CallStatus.RINGING) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {
                                    callStatus = CallStatus.REJECTED
                                    onUpdateCallStatus(callSession.id, CallStatus.REJECTED, 0L)
                                    onClose()
                                },
                                modifier = Modifier
                                    .size(66.dp)
                                    .clip(CircleShape)
                                    .background(DangerCoral)
                                    .testTag("reject_call_button")
                            ) {
                                Icon(Icons.Filled.CallEnd, contentDescription = "Reject call", tint = Color.White, modifier = Modifier.size(30.dp))
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("Reject", color = Color.White, style = MaterialTheme.typography.labelSmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {
                                    callStatus = CallStatus.CONNECTED
                                    onUpdateCallStatus(callSession.id, CallStatus.CONNECTED, 0L)
                                },
                                modifier = Modifier
                                    .size(66.dp)
                                    .clip(CircleShape)
                                    .background(VerifiedEmerald)
                                    .testTag("accept_call_button")
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = "Accept call", tint = Color.White, modifier = Modifier.size(30.dp))
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("Accept", color = Color.White, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(
                            onClick = { isMuted = !isMuted },
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(if (isMuted) RoseBright else Color.White.copy(alpha = 0.16f))
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                contentDescription = "Toggle mute",
                                tint = Color.White
                            )
                        }
                        if (isVideo) {
                            IconButton(
                                onClick = { isCameraEnabled = !isCameraEnabled },
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(if (!isCameraEnabled) RoseBright else Color.White.copy(alpha = 0.16f))
                            ) {
                                Icon(
                                    imageVector = if (isCameraEnabled) Icons.Filled.Videocam else Icons.Filled.VideocamOff,
                                    contentDescription = "Toggle camera",
                                    tint = Color.White
                                )
                            }
                        }
                        IconButton(
                            onClick = { isSpeakerOn = !isSpeakerOn },
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(if (isSpeakerOn) OrchidAccent else Color.White.copy(alpha = 0.16f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Toggle speaker",
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = {
                                callStatus = CallStatus.ENDED
                                onUpdateCallStatus(callSession.id, CallStatus.ENDED, elapsedSec)
                                onClose()
                            },
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(DangerCoral)
                                .testTag("end_call_button")
                        ) {
                            Icon(Icons.Filled.CallEnd, contentDescription = "End call", tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                    }
                }
            }
        }
    }

    if (showReportDialog) {
        ReportAndBlockDialog(
            targetName = peerName,
            onDismiss = { showReportDialog = false },
            onSubmit = { reason, details ->
                showReportDialog = false
                onUpdateCallStatus(callSession.id, CallStatus.ENDED, elapsedSec)
                onReportAndBlock(peerId, reason, details)
                onClose()
            }
        )
    }
}

@Composable
fun NotificationsScreen(
    notificationsState: UiState<List<AppNotification>>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("notifications_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Notifications", style = MaterialTheme.typography.headlineLarge)
        }

        when (notificationsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RoseBright)
            }
            is UiState.Error -> Text(notificationsState.message, color = MaterialTheme.colorScheme.error)
            is UiState.Success -> {
                val list = notificationsState.data
                if (list.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.Notifications, null, tint = OrchidAccent, modifier = Modifier.size(52.dp))
                            Text("All caught up!", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "New matches, likes, messages, and safety updates appear here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(list, key = { it.id }) { notif ->
                            val icon = when (notif.categoryEnum) {
                                NotificationCategory.MATCH -> Icons.Filled.Favorite
                                NotificationCategory.LIKE -> Icons.Filled.Favorite
                                NotificationCategory.MESSAGE -> Icons.Filled.ChatBubble
                                NotificationCategory.CALL -> Icons.Filled.Call
                                NotificationCategory.SAFETY -> Icons.Filled.Shield
                            }
                            val tint = when (notif.categoryEnum) {
                                NotificationCategory.MATCH -> RoseBright
                                NotificationCategory.LIKE -> GoldPremium
                                NotificationCategory.MESSAGE -> SuperLikeBlue
                                NotificationCategory.CALL -> OrchidAccent
                                NotificationCategory.SAFETY -> VerifiedEmerald
                            }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                tonalElevation = if (notif.readFlag) 1.dp else 5.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onMarkRead(notif.id) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(tint.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(icon, contentDescription = null, tint = tint)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = notif.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = if (notif.readFlag) FontWeight.Medium else FontWeight.Bold
                                        )
                                        Text(
                                            text = notif.body,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (!notif.readFlag) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(RoseBright)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
