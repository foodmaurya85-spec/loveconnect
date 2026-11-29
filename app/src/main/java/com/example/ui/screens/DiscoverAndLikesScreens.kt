package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.model.DatingProfile
import com.example.data.model.GenderFilter
import com.example.data.model.IncomingLike
import com.example.data.model.PlanTier
import com.example.data.model.ReportReason
import com.example.data.model.SwipeAction
import com.example.data.model.UserAccount
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.PhotoResolverImage
import com.example.ui.components.PremiumCrownBadge
import com.example.ui.components.ReportAndBlockDialog
import com.example.ui.components.VerifiedBadgePill
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.OrchidAccent
import com.example.ui.theme.PlumDeep
import com.example.ui.theme.RoseBright
import com.example.ui.theme.SuperLikeBlue
import com.example.ui.theme.VerifiedEmerald
import com.example.viewmodel.DiscoverCandidate
import com.example.viewmodel.UiState
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DiscoverScreen(
    account: UserAccount?,
    deckState: UiState<List<DiscoverCandidate>>,
    unreadNotificationCount: Int,
    selectedInterestFilter: String?,
    onSwipe: (DatingProfile, SwipeAction) -> Unit,
    onUndoSwipe: () -> Unit,
    onBoost: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenPremium: () -> Unit,
    onSelectInterestFilter: (String?) -> Unit,
    onUpdateFilters: (Long, Long, Long, GenderFilter) -> Unit,
    onReportAndBlock: (String, ReportReason, String) -> Unit
) {
    var showFilterSheet by remember { mutableStateOf(false) }
    var reportTarget by remember { mutableStateOf<DatingProfile?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 16.dp)
    ) {
        // Header Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
        ) {
            Column {
                Text(
                    text = "LoveConnect",
                    style = MaterialTheme.typography.headlineLarge,
                    color = RoseBright
                )
                val likesText = if (account?.plan == PlanTier.PREMIUM) "Unlimited likes • Premium"
                else "${account?.dailyLikesRemaining ?: 20} likes • ${account?.superLikesRemaining ?: 1} Super Like left"
                Text(
                    text = likesText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (account?.plan != PlanTier.PREMIUM) {
                    PremiumCrownBadge(onClick = onOpenPremium)
                }
                IconButton(
                    onClick = { showFilterSheet = true },
                    modifier = Modifier.testTag("discover_filter_button")
                ) {
                    Icon(Icons.Filled.Tune, contentDescription = "Discovery filters")
                }
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.testTag("discover_notifications_button")
                ) {
                    Box {
                        Icon(Icons.Filled.Notifications, contentDescription = "Notifications")
                        if (unreadNotificationCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(RoseBright)
                            )
                        }
                    }
                }
            }
        }

        // Swipe Deck Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            when (deckState) {
                is UiState.Loading -> CircularProgressIndicator(color = RoseBright)
                is UiState.Error -> Text(
                    text = deckState.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge
                )
                is UiState.Success -> {
                    val candidates = deckState.data
                    if (candidates.isEmpty()) {
                        EmptyDiscoverCard(
                            onOpenFilters = { showFilterSheet = true },
                            onUndo = onUndoSwipe
                        )
                    } else {
                        val top = candidates.first()
                        val next = candidates.getOrNull(1)
                        if (next != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp, vertical = 14.dp)
                                    .alpha(0.6f)
                            ) {
                                SwipeProfileCard(
                                    candidate = next,
                                    hideDistance = account?.hideDistance == true,
                                    onReport = {}
                                )
                            }
                        }
                        DraggableSwipeCard(
                            candidate = top,
                            hideDistance = account?.hideDistance == true,
                            onSwiped = { action -> onSwipe(top.profile, action) },
                            onReport = { reportTarget = top.profile }
                        )
                    }
                }
            }
        }

        // Action Bar
        val topCandidate = (deckState as? UiState.Success)?.data?.firstOrNull()
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            ActionCircleButton(
                icon = Icons.Filled.Replay,
                tint = GoldPremium,
                size = 48.dp,
                contentDescription = "Undo swipe",
                testTag = "discover_undo_button",
                onClick = onUndoSwipe
            )
            ActionCircleButton(
                icon = Icons.Filled.Close,
                tint = MaterialTheme.colorScheme.error,
                size = 60.dp,
                contentDescription = "Pass",
                testTag = "discover_pass_button",
                onClick = { topCandidate?.let { onSwipe(it.profile, SwipeAction.PASS) } }
            )
            ActionCircleButton(
                icon = Icons.Filled.Star,
                tint = SuperLikeBlue,
                size = 52.dp,
                contentDescription = "Super Like",
                testTag = "discover_super_like_button",
                onClick = { topCandidate?.let { onSwipe(it.profile, SwipeAction.SUPER_LIKE) } }
            )
            ActionCircleButton(
                icon = Icons.Filled.Favorite,
                tint = RoseBright,
                size = 64.dp,
                contentDescription = "Like",
                testTag = "discover_like_button",
                onClick = { topCandidate?.let { onSwipe(it.profile, SwipeAction.LIKE) } }
            )
            ActionCircleButton(
                icon = Icons.Filled.Bolt,
                tint = OrchidAccent,
                size = 48.dp,
                contentDescription = "Boost profile",
                testTag = "discover_boost_button",
                onClick = onBoost
            )
        }
    }

    if (showFilterSheet && account != null) {
        DiscoverFilterSheet(
            account = account,
            selectedInterestFilter = selectedInterestFilter,
            onDismiss = { showFilterSheet = false },
            onSelectInterest = onSelectInterestFilter,
            onApply = { dist, minA, maxA, gen ->
                onUpdateFilters(dist, minA, maxA, gen)
                showFilterSheet = false
            }
        )
    }

    if (reportTarget != null) {
        val target = reportTarget!!
        ReportAndBlockDialog(
            targetName = target.displayName,
            onDismiss = { reportTarget = null },
            onSubmit = { reason, details ->
                onReportAndBlock(target.userId, reason, details)
                reportTarget = null
            }
        )
    }
}

@Composable
private fun DraggableSwipeCard(
    candidate: DiscoverCandidate,
    hideDistance: Boolean,
    onSwiped: (SwipeAction) -> Unit,
    onReport: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val offsetX = remember(candidate.profile.userId) { Animatable(0f) }
    val offsetY = remember(candidate.profile.userId) { Animatable(0f) }

    val threshold = 260f
    val likeAlpha = ((offsetX.value) / threshold).coerceIn(0f, 1f)
    val nopeAlpha = ((-offsetX.value) / threshold).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
            .rotate((offsetX.value / 35f).coerceIn(-14f, 14f))
            .pointerInput(candidate.profile.userId) {
                detectDragGestures(
                    onDragEnd = {
                        scope.launch {
                            when {
                                offsetX.value > threshold -> {
                                    offsetX.animateTo(1100f, spring())
                                    onSwiped(SwipeAction.LIKE)
                                }
                                offsetX.value < -threshold -> {
                                    offsetX.animateTo(-1100f, spring())
                                    onSwiped(SwipeAction.PASS)
                                }
                                else -> {
                                    launch { offsetX.animateTo(0f, spring()) }
                                    launch { offsetY.animateTo(0f, spring()) }
                                }
                            }
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            offsetX.snapTo(offsetX.value + dragAmount.x)
                            offsetY.snapTo(offsetY.value + dragAmount.y * 0.35f)
                        }
                    }
                )
            }
    ) {
        SwipeProfileCard(
            candidate = candidate,
            hideDistance = hideDistance,
            onReport = onReport
        )

        if (likeAlpha > 0.08f) {
            Surface(
                color = VerifiedEmerald.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(24.dp)
                    .rotate(-12f)
                    .alpha(likeAlpha)
                    .border(3.dp, VerifiedEmerald, RoundedCornerShape(12.dp))
            ) {
                Text(
                    text = "LIKE",
                    style = MaterialTheme.typography.headlineMedium,
                    color = VerifiedEmerald,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
        if (nopeAlpha > 0.08f) {
            Surface(
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(24.dp)
                    .rotate(12f)
                    .alpha(nopeAlpha)
                    .border(3.dp, MaterialTheme.colorScheme.error, RoundedCornerShape(12.dp))
            ) {
                Text(
                    text = "PASS",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SwipeProfileCard(
    candidate: DiscoverCandidate,
    hideDistance: Boolean,
    onReport: () -> Unit
) {
    val profile = candidate.profile
    var photoIndex by remember(profile.userId) { mutableIntStateOf(0) }
    val photos = profile.photoKeys.ifEmpty { listOf("sample_1") }
    val currentPhoto = photos[photoIndex.coerceIn(0, photos.lastIndex)]

    Surface(
        shape = RoundedCornerShape(28.dp),
        tonalElevation = 6.dp,
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            PhotoResolverImage(
                photoKey = currentPhoto,
                contentDescription = "${profile.displayName}'s photo",
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { photoIndex = (photoIndex + 1) % photos.size }
            )

            // Photo indicator dots
            if (photos.size > 1) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    photos.forEachIndexed { idx, _ ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (idx == photoIndex) Color.White
                                    else Color.White.copy(alpha = 0.35f)
                                )
                        )
                    }
                }
            }

            // Safety Report Shortcut
            IconButton(
                onClick = onReport,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 22.dp, end = 12.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = "Report or block ${profile.displayName}",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Bottom gradient info overlay
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                PlumDeep.copy(alpha = 0.78f),
                                PlumDeep.copy(alpha = 0.95f)
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${profile.displayName}, ${profile.age}",
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White
                    )
                    VerifiedBadgePill(verified = profile.verifiedBadge)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = RoseBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        val locationText = if (hideDistance) profile.city
                        else "${profile.city} • ${candidate.approxDistanceKm} km away"
                        Text(
                            text = locationText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }

                if (profile.profession.isNotBlank() || profile.education.isNotBlank()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (profile.profession.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Work, null, tint = Color.White.copy(0.75f), modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = profile.profession,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(0.85f)
                                )
                            }
                        }
                        if (profile.education.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.School, null, tint = Color.White.copy(0.75f), modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = profile.education,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(0.85f)
                                )
                            }
                        }
                    }
                }

                if (profile.bio.isNotBlank()) {
                    Text(
                        text = profile.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = RoseBright.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = profile.relationshipGoal,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    profile.interests.take(4).forEach { tag ->
                        Surface(
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    size: androidx.compose.ui.unit.Dp,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        tonalElevation = 4.dp,
        modifier = Modifier
            .size(size)
            .testTag(testTag)
            .border(1.dp, tint.copy(alpha = 0.35f), CircleShape)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(size * 0.46f)
            )
        }
    }
}

@Composable
private fun EmptyDiscoverCard(
    onOpenFilters: () -> Unit,
    onUndo: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(28.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = RoseBright,
                modifier = Modifier.size(52.dp)
            )
            Text(
                text = "You've seen everyone nearby",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Adjust your age or distance filters to discover more verified adults near you.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            GradientPrimaryButton(
                text = "Adjust Filters",
                onClick = onOpenFilters,
                modifier = Modifier.fillMaxWidth()
            )
            AssistChip(
                onClick = onUndo,
                label = { Text("Undo Last Swipe (Premium)") },
                leadingIcon = { Icon(Icons.Filled.Replay, contentDescription = null) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun DiscoverFilterSheet(
    account: UserAccount,
    selectedInterestFilter: String?,
    onDismiss: () -> Unit,
    onSelectInterest: (String?) -> Unit,
    onApply: (Long, Long, Long, GenderFilter) -> Unit
) {
    var distanceKm by remember { mutableStateOf(account.preferredDistanceKm) }
    var ageRange by remember { mutableStateOf(account.minAgeFilter.toFloat()..account.maxAgeFilter.toFloat()) }
    var genderFilter by remember { mutableStateOf(account.filterGender) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Text("Discovery Filters", style = MaterialTheme.typography.headlineLarge)

            Text("Maximum Distance: $distanceKm km", style = MaterialTheme.typography.titleMedium)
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
                text = "Age Range: ${ageRange.start.roundToInt()} - ${ageRange.endInclusive.roundToInt()} (18+ Only)",
                style = MaterialTheme.typography.titleMedium
            )
            RangeSlider(
                value = ageRange,
                onValueChange = { ageRange = it },
                valueRange = 18f..65f
            )

            Text("Show Me", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GenderFilter.entries.forEach { gf ->
                    val label = when (gf) {
                        GenderFilter.ALL -> "Everyone"
                        GenderFilter.WOMEN -> "Women"
                        GenderFilter.MEN -> "Men"
                        GenderFilter.NON_BINARY -> "Non-binary"
                    }
                    FilterChip(
                        selected = genderFilter == gf,
                        onClick = { genderFilter = gf },
                        label = { Text(label) }
                    )
                }
            }

            Text("Interest Spotlight", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedInterestFilter == null,
                    onClick = { onSelectInterest(null) },
                    label = { Text("Any") }
                )
                listOf("Coffee", "Travel", "Hiking", "Photography", "Music", "Cooking").forEach { tag ->
                    FilterChip(
                        selected = selectedInterestFilter == tag,
                        onClick = { onSelectInterest(if (selectedInterestFilter == tag) null else tag) },
                        label = { Text(tag) }
                    )
                }
            }

            GradientPrimaryButton(
                text = "Apply Filters",
                onClick = {
                    onApply(
                        distanceKm,
                        ageRange.start.roundToInt().toLong().coerceAtLeast(18L),
                        ageRange.endInclusive.roundToInt().toLong().coerceAtLeast(18L),
                        genderFilter
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apply_filters_button")
            )
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
fun LikesScreen(
    account: UserAccount?,
    likesState: UiState<List<IncomingLike>>,
    onAcceptLike: (IncomingLike) -> Unit,
    onDismissLike: (IncomingLike) -> Unit,
    onOpenPremium: () -> Unit
) {
    val isPremium = account?.plan == PlanTier.PREMIUM

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Column {
                Text("Likes You", style = MaterialTheme.typography.headlineLarge)
                Text(
                    text = if (isPremium) "Tap anyone below for an instant match"
                    else "Upgrade to Premium to reveal everyone who liked you",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!isPremium) {
                PremiumCrownBadge(onClick = onOpenPremium)
            }
        }

        if (!isPremium) {
            Surface(
                onClick = onOpenPremium,
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .border(1.dp, GoldPremium.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.WorkspacePremium,
                        contentDescription = null,
                        tint = GoldPremium,
                        modifier = Modifier.size(34.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "See Who Liked You",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Unlock unblurred profiles, unlimited likes, and 5 daily Super Likes.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        when (likesState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RoseBright)
            }
            is UiState.Error -> Text(likesState.message, color = MaterialTheme.colorScheme.error)
            is UiState.Success -> {
                val likes = likesState.data
                if (likes.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = RoseBright.copy(alpha = 0.7f),
                                modifier = Modifier.size(56.dp)
                            )
                            Text("No pending likes yet", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "Keep swiping or boost your profile to get noticed faster.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(likes, key = { it.id }) { like ->
                            IncomingLikeCard(
                                like = like,
                                isPremium = isPremium,
                                onAccept = { onAcceptLike(like) },
                                onDismiss = { onDismissLike(like) },
                                onUnlock = onOpenPremium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IncomingLikeCard(
    like: IncomingLike,
    isPremium: Boolean,
    onAccept: () -> Unit,
    onDismiss: () -> Unit,
    onUnlock: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.75f)
            .clickable { if (!isPremium) onUnlock() }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            PhotoResolverImage(
                photoKey = like.fromPhotoKey,
                contentDescription = if (isPremium) "${like.fromName} liked you" else "Hidden admirer",
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (!isPremium) Modifier.blur(20.dp) else Modifier)
            )
            if (like.superLike) {
                Surface(
                    color = SuperLikeBlue,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Filled.Star, null, tint = Color.White, modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Super Like", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, PlumDeep.copy(alpha = 0.92f)))
                    )
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isPremium) "${like.fromName}, ${like.fromAge}" else "Someone Special",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                if (isPremium) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Dismiss", tint = Color.White)
                        }
                        IconButton(
                            onClick = onAccept,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(RoseBright)
                        ) {
                            Icon(Icons.Filled.Favorite, contentDescription = "Match back", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}
