package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DatingProfile
import com.example.data.model.GenderFilter
import com.example.data.model.PlanTier
import com.example.data.model.UserAccount
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.PhotoResolverImage
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.VerifiedBadgePill
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.OrchidAccent
import com.example.ui.theme.PremiumGoldGradient
import com.example.ui.theme.RoseBright
import com.example.ui.theme.VerifiedEmerald
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyProfileScreen(
    account: UserAccount?,
    profile: DatingProfile?,
    onEditProfile: () -> Unit,
    onVerifyProfile: () -> Unit,
    onBoostProfile: () -> Unit,
    onOpenPremium: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHelp: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("My Profile", style = MaterialTheme.typography.headlineLarge)
            Row {
                IconButton(onClick = onOpenHelp, modifier = Modifier.testTag("profile_help_button")) {
                    Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Help and Support")
                }
                IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("profile_settings_button")) {
                    Icon(Icons.Filled.Settings, contentDescription = "Settings and Privacy")
                }
            }
        }

        // Profile Hero Card
        Surface(
            shape = RoundedCornerShape(26.dp),
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(20.dp)
            ) {
                ProfileAvatar(
                    photoKey = profile?.primaryPhotoKey ?: "sample_1",
                    contentDescription = "Your profile photo",
                    size = 104.dp,
                    showVerifiedBadge = profile?.verifiedBadge == true
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${profile?.displayName ?: "LoveConnect Member"}, ${profile?.age ?: 18}",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    VerifiedBadgePill(verified = profile?.verifiedBadge == true)
                }
                Text(
                    text = listOfNotNull(
                        profile?.profession?.takeIf { it.isNotBlank() },
                        profile?.city?.takeIf { it.isNotBlank() }
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onEditProfile,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.testTag("my_profile_edit_button")
                    ) {
                        Icon(Icons.Filled.Edit, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Edit Profile")
                    }
                    if (profile?.verifiedBadge != true) {
                        OutlinedButton(
                            onClick = onVerifyProfile,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.testTag("my_profile_verify_button")
                        ) {
                            Icon(Icons.Filled.Verified, null, tint = VerifiedEmerald, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Get Verified")
                        }
                    }
                }
            }
        }

        // Premium Upgrade / Boost Card
        Surface(
            onClick = onOpenPremium,
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GoldPremium.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                .testTag("profile_premium_card")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(Icons.Filled.WorkspacePremium, null, tint = GoldPremium, modifier = Modifier.size(36.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (account?.plan == PlanTier.PREMIUM) "LoveConnect Premium Active" else "Upgrade to LoveConnect Premium",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (account?.plan == PlanTier.PREMIUM) "Unlimited likes, 5 daily Super Likes & Boost unlocked"
                        else "Unlimited likes, Who Liked You, Undo & Profile Boost",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
        }

        OutlinedButton(
            onClick = onBoostProfile,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Bolt, null, tint = OrchidAccent)
            Spacer(Modifier.width(8.dp))
            Text("Activate 30-Min Profile Boost")
        }

        // Gallery Preview
        if (profile != null && profile.photoKeys.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("My Photos (${profile.photoKeys.size}/6)", style = MaterialTheme.typography.titleMedium)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    profile.photoKeys.take(3).forEach { key ->
                        PhotoResolverImage(
                            photoKey = key,
                            contentDescription = "Profile photo",
                            modifier = Modifier
                                .weight(1f)
                                .height(110.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }
                }
            }
        }

        // Bio & Interests
        if (profile != null && profile.bio.isNotBlank()) {
            Surface(shape = RoundedCornerShape(20.dp), tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(16.dp)) {
                    Text("About Me", style = MaterialTheme.typography.titleMedium)
                    Text(profile.bio, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "Looking for: ${profile.relationshipGoal}",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoseBright
                    )
                }
            }
        }

        if (profile != null && profile.interests.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Interests & Languages", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    profile.interests.forEach { tag ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(tag, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                        }
                    }
                    profile.languages.forEach { lang ->
                        Surface(
                            color = OrchidAccent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(lang, style = MaterialTheme.typography.labelSmall, color = OrchidAccent, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun PremiumMembershipScreen(
    currentPlan: PlanTier,
    onSelectPlan: (PlanTier) -> Unit,
    onBack: () -> Unit
) {
    val isPremium = currentPlan == PlanTier.PREMIUM

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("premium_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("LoveConnect Premium", style = MaterialTheme.typography.headlineLarge)
        }

        Surface(
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .background(PremiumGoldGradient)
                    .padding(22.dp)
            ) {
                Icon(Icons.Filled.WorkspacePremium, null, tint = Color.White, modifier = Modifier.size(40.dp))
                Text(
                    text = "Elevate Your Dating Experience",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )
                Text(
                    text = "Match faster with unlimited likes, full Likes You visibility, and priority profile boosts.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
        }

        // Comparison Cards
        Surface(shape = RoundedCornerShape(22.dp), tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(18.dp)) {
                Text("Free Plan", style = MaterialTheme.typography.titleLarge)
                PlanFeatureBullet("20 daily likes & 1 Super Like per day")
                PlanFeatureBullet("Basic discovery & mutual matching")
                PlanFeatureBullet("Real-time chat, voice & video calling")
            }
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            tonalElevation = 5.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, GoldPremium.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Premium Membership", style = MaterialTheme.typography.titleLarge, color = GoldPremium)
                    Text("$14.99 / mo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                PlanFeatureBullet("Unlimited daily likes")
                PlanFeatureBullet("See everyone who liked you immediately")
                PlanFeatureBullet("5 daily Super Likes & Undo previous swipe")
                PlanFeatureBullet("30-minute Profile Boost priority placement")
                PlanFeatureBullet("Advanced interest & distance filters")
            }
        }

        if (isPremium) {
            OutlinedButton(
                onClick = { onSelectPlan(PlanTier.FREE) },
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Switch Back to Free Plan")
            }
        } else {
            GradientPrimaryButton(
                text = "Activate LoveConnect Premium",
                onClick = { onSelectPlan(PlanTier.PREMIUM) },
                brush = PremiumGoldGradient,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("activate_premium_button")
            )
        }

        Text(
            text = "Manage or cancel anytime. Billing is handled securely through your account settings.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PlanFeatureBullet(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(Icons.Filled.CheckCircle, null, tint = VerifiedEmerald, modifier = Modifier.size(18.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun SettingsAndPrivacyScreen(
    account: UserAccount?,
    darkModeEnabled: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onSaveSettings: (Long, Long, Long, GenderFilter, Boolean, Boolean, Boolean, Boolean, Boolean, Boolean) -> Unit,
    onUnblockUser: (String) -> Unit,
    onOpenHelp: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    onBack: () -> Unit
) {
    var distanceKm by remember(account) { mutableStateOf(account?.preferredDistanceKm ?: 25L) }
    var ageRange by remember(account) {
        mutableStateOf((account?.minAgeFilter ?: 18L).toFloat()..(account?.maxAgeFilter ?: 45L).toFloat())
    }
    var genderFilter by remember(account) { mutableStateOf(account?.filterGender ?: GenderFilter.ALL) }
    var hideDistance by remember(account) { mutableStateOf(account?.hideDistance ?: false) }
    var hideOnline by remember(account) { mutableStateOf(account?.hideOnlineStatus ?: false) }
    var readReceipts by remember(account) { mutableStateOf(account?.readReceiptsEnabled ?: true) }
    var pushMatches by remember(account) { mutableStateOf(account?.pushMatchesEnabled ?: true) }
    var pushMessages by remember(account) { mutableStateOf(account?.pushMessagesEnabled ?: true) }
    var pushCalls by remember(account) { mutableStateOf(account?.pushCallsEnabled ?: true) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Settings & Privacy", style = MaterialTheme.typography.headlineLarge)
        }

        // Location Privacy Banner
        Surface(
            color = VerifiedEmerald.copy(alpha = 0.12f),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Icon(Icons.Filled.Lock, null, tint = VerifiedEmerald)
                Text(
                    text = "Location Privacy: LoveConnect uses city-level buckets only and never shares your exact address or live GPS.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Text("Discovery Preferences", style = MaterialTheme.typography.titleMedium)
        Text("Maximum Distance: $distanceKm km", style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(5L, 10L, 25L, 50L, 100L).forEach { km ->
                FilterChip(
                    selected = distanceKm == km,
                    onClick = { distanceKm = km },
                    label = { Text("${km}km") }
                )
            }
        }
        Text(
            text = "Age Range: ${ageRange.start.roundToInt()} - ${ageRange.endInclusive.roundToInt()} (18+)",
            style = MaterialTheme.typography.bodyMedium
        )
        RangeSlider(value = ageRange, onValueChange = { ageRange = it }, valueRange = 18f..65f)

        Text("Privacy & Visibility", style = MaterialTheme.typography.titleMedium)
        SettingSwitchRow("Hide Distance on Profile", hideDistance) { hideDistance = it }
        SettingSwitchRow("Hide Online Status", hideOnline) { hideOnline = it }
        SettingSwitchRow("Send Read Receipts", readReceipts) { readReceipts = it }

        Text("Notifications & Theme", style = MaterialTheme.typography.titleMedium)
        SettingSwitchRow("Match Alerts", pushMatches) { pushMatches = it }
        SettingSwitchRow("Message Alerts", pushMessages) { pushMessages = it }
        SettingSwitchRow("Incoming Call Alerts", pushCalls) { pushCalls = it }
        SettingSwitchRow("Romantic Dark Theme", darkModeEnabled, onToggleDarkMode)

        GradientPrimaryButton(
            text = "Save Preferences",
            onClick = {
                onSaveSettings(
                    distanceKm,
                    ageRange.start.roundToInt().toLong().coerceAtLeast(18L),
                    ageRange.endInclusive.roundToInt().toLong().coerceAtLeast(18L),
                    genderFilter,
                    hideDistance,
                    hideOnline,
                    readReceipts,
                    pushMatches,
                    pushMessages,
                    pushCalls
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("save_settings_button")
        )

        val blocked = account?.blockedUserIds.orEmpty()
        if (blocked.isNotEmpty()) {
            Text("Blocked Users (${blocked.size})", style = MaterialTheme.typography.titleMedium)
            blocked.forEach { blockedUid ->
                Surface(shape = RoundedCornerShape(14.dp), tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(blockedUid.take(18), style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = { onUnblockUser(blockedUid) }) { Text("Unblock") }
                    }
                }
            }
        }

        OutlinedButton(onClick = onOpenHelp, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.AutoMirrored.Filled.HelpOutline, null)
            Spacer(Modifier.width(8.dp))
            Text("Help, Safety & Community Guidelines")
        }

        OutlinedButton(
            onClick = onSignOut,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sign_out_button")
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, null)
            Spacer(Modifier.width(8.dp))
            Text("Log Out")
        }

        OutlinedButton(
            onClick = { showDeleteConfirm = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("delete_account_button")
        ) {
            Icon(Icons.Filled.DeleteForever, null)
            Spacer(Modifier.width(8.dp))
            Text("Delete Account & Data")
        }

        Spacer(Modifier.height(24.dp))
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Your Account?") },
            text = { Text("This permanently deletes your LoveConnect profile, swipe history, notifications, and private account data from Cloud Firestore.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccount()
                    }
                ) { Text("Delete Permanently", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun HelpAndSupportScreen(onBack: () -> Unit) {
    val faqs = listOf(
        "How does 18+ age & profile verification work?" to
            "Every member must verify they are 18 or older during profile creation, enforced both in-app and by Firestore database rules. You can also earn the Verified Badge from My Profile.",
        "Is my exact location ever shared?" to
            "Never. LoveConnect rounds location to coarse city-level buckets (~5 km) and never exposes your street address or real-time GPS to anyone.",
        "How do I report or block someone?" to
            "Tap the shield icon on any Discover card, the menu inside Chat, or the shield button during a Voice/Video call. Reporting immediately blocks the user and unmatches you.",
        "How are photos moderated?" to
            "Profiles allow up to 6 photos selected safely via the zero-permission Android Photo Picker, with community reporting and automated fake-profile safeguards."
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("help_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Help & Safety", style = MaterialTheme.typography.headlineLarge)
        }

        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Shield, null, tint = RoseBright)
                    Text("Community Safety Standards", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "LoveConnect maintains zero tolerance for underage users (<18), harassment, impersonation, or non-consensual content.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        faqs.forEach { (q, a) ->
            var expanded by remember { mutableStateOf(false) }
            Surface(
                shape = RoundedCornerShape(18.dp),
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(q, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null)
                    }
                    AnimatedVisibility(visible = expanded) {
                        Text(
                            text = a,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }
}
