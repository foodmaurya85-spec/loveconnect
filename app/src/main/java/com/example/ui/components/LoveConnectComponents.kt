package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.MatchRoom
import com.example.data.model.ReportReason
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.LoveGradient
import com.example.ui.theme.PlumDeep
import com.example.ui.theme.RoseBright
import com.example.ui.theme.VerifiedEmerald

@Composable
fun PhotoResolverImage(
    photoKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val drawableRes = when (photoKey) {
        "sample_1" -> R.drawable.img_profile_sample_1
        "sample_2" -> R.drawable.img_profile_sample_2
        "sample_3" -> R.drawable.img_profile_sample_3
        "sample_4" -> R.drawable.img_profile_sample_4
        "welcome_hero" -> R.drawable.img_welcome_hero
        else -> null
    }

    if (drawableRes != null) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else if (photoKey.startsWith("content://") || photoKey.startsWith("http") || photoKey.startsWith("file://")) {
        AsyncImage(
            model = photoKey,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            placeholder = painterResource(id = R.drawable.img_profile_sample_1),
            error = painterResource(id = R.drawable.img_profile_sample_1)
        )
    } else {
        Image(
            painter = painterResource(id = R.drawable.img_profile_sample_1),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    }
}

@Composable
fun ProfileAvatar(
    photoKey: String,
    contentDescription: String?,
    size: Dp = 56.dp,
    showOnlineDot: Boolean = false,
    showVerifiedBadge: Boolean = false
) {
    Box(modifier = Modifier.size(size)) {
        PhotoResolverImage(
            photoKey = photoKey,
            contentDescription = contentDescription,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), CircleShape)
        )
        if (showOnlineDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(VerifiedEmerald)
                )
            }
        }
        if (showVerifiedBadge && !showOnlineDot) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = "Verified profile",
                tint = VerifiedEmerald,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(18.dp)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
            )
        }
    }
}

@Composable
fun GradientPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    brush: Brush = LoveGradient
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        shape = RoundedCornerShape(28.dp),
        modifier = modifier.height(54.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (enabled) brush else Brush.linearGradient(listOf(Color.Gray.copy(0.4f), Color.Gray.copy(0.4f)))),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun VerifiedBadgePill(verified: Boolean) {
    if (verified) {
        Surface(
            color = VerifiedEmerald.copy(alpha = 0.16f),
            shape = RoundedCornerShape(50),
            modifier = Modifier.border(1.dp, VerifiedEmerald.copy(alpha = 0.45f), RoundedCornerShape(50))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = "Verified badge",
                    tint = VerifiedEmerald,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Verified",
                    style = MaterialTheme.typography.labelSmall,
                    color = VerifiedEmerald,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun PremiumCrownBadge(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = GoldPremium.copy(alpha = 0.18f),
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .testTag("premium_crown_badge")
            .border(1.dp, GoldPremium.copy(alpha = 0.5f), RoundedCornerShape(50))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.WorkspacePremium,
                contentDescription = "LoveConnect Premium",
                tint = GoldPremium,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "Premium",
                style = MaterialTheme.typography.labelSmall,
                color = GoldPremium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

enum class MainNavTab(val route: String, val label: String) {
    DISCOVER("discover", "Discover"),
    LIKES("likes", "Likes"),
    MATCHES("matches", "Matches"),
    PROFILE("my_profile", "Profile")
}

@Composable
fun LoveConnectBottomBar(
    currentRoute: String?,
    likesCount: Int,
    unreadMatchesCount: Int,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        tonalElevation = 8.dp,
        windowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier.navigationBarsPadding()
    ) {
        MainNavTab.entries.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(tab.route) },
                modifier = Modifier.testTag("nav_${tab.route}"),
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = RoseBright,
                    selectedTextColor = RoseBright,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                icon = {
                    val icon = when (tab) {
                        MainNavTab.DISCOVER -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
                        MainNavTab.LIKES -> if (selected) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder
                        MainNavTab.MATCHES -> if (selected) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline
                        MainNavTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.PersonOutline
                    }
                    val badgeCount = when (tab) {
                        MainNavTab.LIKES -> likesCount
                        MainNavTab.MATCHES -> unreadMatchesCount
                        else -> 0
                    }
                    if (badgeCount > 0) {
                        BadgedBox(badge = { Badge { Text(badgeCount.toString()) } }) {
                            Icon(icon, contentDescription = tab.label)
                        }
                    } else {
                        Icon(icon, contentDescription = tab.label)
                    }
                },
                label = {
                    Text(
                        text = tab.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
        }
    }
}

@Composable
fun ReportAndBlockDialog(
    targetName: String,
    onDismiss: () -> Unit,
    onSubmit: (ReportReason, String) -> Unit
) {
    var selectedReason by remember { mutableStateOf(ReportReason.FAKE_PROFILE) }
    var details by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = "Safety report",
                tint = RoseBright
            )
        },
        title = {
            Text(
                text = "Report & Block $targetName",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Reporting immediately blocks $targetName and removes any active match.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ReportReason.entries.forEach { reason ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedReason = reason }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = selectedReason == reason,
                            onClick = { selectedReason = reason }
                        )
                        Text(
                            text = reason.label,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                OutlinedTextField(
                    value = details,
                    onValueChange = { if (it.length <= 300) details = it },
                    label = { Text("Additional details (optional)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(selectedReason, details) },
                modifier = Modifier.testTag("confirm_report_block_button")
            ) {
                Text("Report & Block")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun MatchCelebrationOverlay(
    match: MatchRoom?,
    currentUserId: String,
    onSendMessage: (MatchRoom) -> Unit,
    onKeepSwiping: () -> Unit
) {
    AnimatedVisibility(
        visible = match != null,
        enter = fadeIn() + scaleIn(initialScale = 0.9f),
        exit = fadeOut() + scaleOut(targetScale = 0.9f)
    ) {
        if (match != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PlumDeep.copy(alpha = 0.94f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "It's a Match!",
                        style = MaterialTheme.typography.displayMedium,
                        color = RoseBright,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "You and ${match.peerName(currentUserId)} both liked each other.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val myPhoto = if (match.userAId == currentUserId) match.userAPhotoKey else match.userBPhotoKey
                        val peerPhoto = match.peerPhotoKey(currentUserId)
                        ProfileAvatar(photoKey = myPhoto, contentDescription = "Your photo", size = 104.dp)
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = RoseBright,
                            modifier = Modifier.size(36.dp)
                        )
                        ProfileAvatar(photoKey = peerPhoto, contentDescription = "Match photo", size = 104.dp)
                    }
                    Spacer(Modifier.height(8.dp))
                    GradientPrimaryButton(
                        text = "Say Hello Now",
                        onClick = { onSendMessage(match) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("match_say_hello_button")
                    )
                    OutlinedButton(
                        onClick = onKeepSwiping,
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Keep Discovering", color = Color.White)
                    }
                }
            }
        }
    }
}
