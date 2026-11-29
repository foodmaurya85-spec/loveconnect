package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.auth.onGoogleSignInClicked
import com.example.data.model.AgeAndGeoUtils
import com.example.data.model.AgeVerificationResult
import com.example.data.model.DatingProfile
import com.example.data.model.UserAccount
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.PhotoResolverImage
import com.example.ui.theme.LoveGradient
import com.example.ui.theme.PlumDeep
import com.example.ui.theme.PlumNightGradient
import com.example.ui.theme.RoseBright
import com.example.ui.theme.VerifiedEmerald
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val scale = remember { Animatable(0.75f) }
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1.05f,
            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
        )
        delay(550)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PlumNightGradient),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.scale(scale.value)
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(LoveGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = "LoveConnect logo",
                    tint = Color.White,
                    modifier = Modifier.size(54.dp)
                )
            }
            Text(
                text = "LoveConnect",
                style = MaterialTheme.typography.displayMedium,
                color = Color.White
            )
            Text(
                text = "Meaningful connections for adults 18+",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
fun WelcomeScreen(onGetStarted: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PlumDeep)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_welcome_hero),
            contentDescription = "Romantic ribbon artwork",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            PlumDeep.copy(alpha = 0.25f),
                            PlumDeep.copy(alpha = 0.72f),
                            PlumDeep.copy(alpha = 0.96f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(LoveGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = "LoveConnect",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Surface(
                    color = RoseBright.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, RoseBright.copy(alpha = 0.5f), RoundedCornerShape(50))
                ) {
                    Text(
                        text = "18+ Verified Dating Community",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
                Text(
                    text = "Meet someone\nworth the spark.",
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White
                )
                Text(
                    text = "Curated matches, real-time messaging, voice & video dates, and strict privacy protection.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.82f)
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    WelcomeFeatureRow(Icons.Filled.VerifiedUser, "Age 18+ & photo-verified community")
                    WelcomeFeatureRow(Icons.Filled.LocationOn, "Nearby discovery without sharing exact address")
                    WelcomeFeatureRow(Icons.Filled.Shield, "Instant report, block, and unmatch safeguards")
                }

                Spacer(Modifier.height(6.dp))
                GradientPrimaryButton(
                    text = "Get Started",
                    onClick = onGetStarted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("welcome_get_started_button")
                )
            }
        }
    }
}

@Composable
private fun WelcomeFeatureRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = RoseBright,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.9f)
        )
    }
}

@Composable
fun AuthScreen(
    onBack: (() -> Unit)? = null,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var confirmedAdult18Plus by remember { mutableStateOf(true) }
    var showGuidelinesDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PlumNightGradient)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (onBack != null) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("auth_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(LoveGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Text(
                    text = "Welcome to\nLoveConnect",
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White
                )
                Text(
                    text = "Sign in securely with your Google account to create your profile, verify you are 18+, and discover real matches.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Surface(
                    color = Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(20.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { confirmedAdult18Plus = !confirmedAdult18Plus }
                            .padding(14.dp)
                    ) {
                        Checkbox(
                            checked = confirmedAdult18Plus,
                            onCheckedChange = { confirmedAdult18Plus = it },
                            modifier = Modifier.testTag("auth_18_plus_checkbox")
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "I confirm I am 18 years or older",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Strict age verification is enforced on profile setup.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                }

                if (errorMessage != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage!!,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                GradientPrimaryButton(
                    text = if (isLoading) "Connecting..." else "Sign in with Google",
                    enabled = !isLoading && confirmedAdult18Plus,
                    onClick = {
                        errorMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("google_sign_in_button")
                )

                if (isLoading) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = RoseBright,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }

                Surface(
                    color = Color.White.copy(alpha = 0.06f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = VerifiedEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Protected by Firebase Auth & zero-trust Firestore rules. Optional Phone/Email OTP providers can also be enabled in the Firebase Console.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                }

                TextButton(
                    onClick = { showGuidelinesDialog = true },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = "View Community Guidelines & 18+ Policy",
                        color = RoseBright
                    )
                }
            }
        }
    }

    if (showGuidelinesDialog) {
        AlertDialog(
            onDismissRequest = { showGuidelinesDialog = false },
            title = { Text("LoveConnect Community Guidelines") },
            text = {
                Text(
                    "• Adults 18+ only: Underage accounts are strictly prohibited and automatically blocked.\n" +
                        "• Authentic photos: Impersonation, explicit imagery, and spam result in immediate account removal.\n" +
                        "• Respect & consent: Harassment in chat or calls is never tolerated.\n" +
                        "• Privacy first: Exact home addresses and live GPS are never revealed to other members."
                )
            },
            confirmButton = {
                TextButton(onClick = { showGuidelinesDialog = false }) { Text("Got it") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProfileSetupScreen(
    existingAccount: UserAccount?,
    existingProfile: DatingProfile?,
    isSaving: Boolean,
    isEditingExisting: Boolean,
    onBack: (() -> Unit)?,
    onSaveProfile: (
        displayName: String,
        dateOfBirth: String,
        gender: String,
        city: String,
        profession: String,
        education: String,
        relationshipGoal: String,
        bio: String,
        interests: List<String>,
        languages: List<String>,
        photoKeys: List<String>,
        phoneNumber: String?
    ) -> Unit
) {
    val context = LocalContext.current

    var displayName by remember(existingProfile) {
        mutableStateOf(existingProfile?.displayName ?: "")
    }
    var dateOfBirth by remember(existingAccount) {
        mutableStateOf(existingAccount?.dateOfBirth ?: "")
    }
    var showDobPicker by remember { mutableStateOf(false) }
    val ageVerification = remember(dateOfBirth) {
        AgeAndGeoUtils.verifyAdultAge(dateOfBirth)
    }
    var phoneNumber by remember(existingAccount) {
        mutableStateOf(existingAccount?.phoneNumber ?: "")
    }
    var gender by remember(existingProfile) {
        mutableStateOf(existingProfile?.gender ?: "Woman")
    }
    var city by remember(existingProfile) {
        mutableStateOf(existingProfile?.city ?: "San Francisco")
    }
    var profession by remember(existingProfile) {
        mutableStateOf(existingProfile?.profession ?: "")
    }
    var education by remember(existingProfile) {
        mutableStateOf(existingProfile?.education ?: "")
    }
    var relationshipGoal by remember(existingProfile) {
        mutableStateOf(existingProfile?.relationshipGoal ?: "Serious Relationship")
    }
    var bio by remember(existingProfile) {
        mutableStateOf(existingProfile?.bio ?: "")
    }

    val selectedInterests = remember(existingProfile) {
        mutableStateListOf<String>().apply {
            addAll(existingProfile?.interests ?: listOf("Coffee", "Travel", "Music"))
        }
    }
    val selectedLanguages = remember(existingProfile) {
        mutableStateListOf<String>().apply {
            addAll(existingProfile?.languages ?: listOf("English"))
        }
    }
    val selectedPhotos = remember(existingProfile) {
        mutableStateListOf<String>().apply {
            val existing = existingProfile?.photoKeys.orEmpty()
            if (existing.isNotEmpty()) addAll(existing) else add("sample_1")
        }
    }

    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && selectedPhotos.size < 6) {
            selectedPhotos.add(uri.toString())
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fetchCoarseCity(context) { resolvedCity ->
                city = resolvedCity
            }
        }
    }

    val allInterests = listOf(
        "Coffee", "Travel", "Music", "Hiking", "Photography", "Cooking",
        "Design", "Yoga", "Cinema", "Reading", "Art", "Fitness"
    )
    val allLanguages = listOf("English", "Spanish", "French", "Hindi", "German", "Mandarin", "Japanese")
    val presetPhotoKeys = listOf("sample_1", "sample_2", "sample_3", "sample_4")

    Scaffold(
        topBar = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .safeDrawingPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("profile_setup_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEditingExisting) "Edit Profile" else "Create Your Profile",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = "Adults 18+ • Photo moderated • Exact location hidden",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Photos Section (up to 6)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Profile Photos (${selectedPhotos.size}/6)",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Add up to 6 clear photos via Photo Picker or choose a starter portrait.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (slot in 0 until 3) {
                        PhotoSlotCard(
                            photoKey = selectedPhotos.getOrNull(slot),
                            onAdd = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onRemove = {
                                if (selectedPhotos.size > 1) selectedPhotos.removeAt(slot)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (slot in 3 until 6) {
                        PhotoSlotCard(
                            photoKey = selectedPhotos.getOrNull(slot),
                            onAdd = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onRemove = {
                                if (selectedPhotos.size > 1) selectedPhotos.removeAt(slot)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presetPhotoKeys.forEachIndexed { idx, key ->
                        FilterChip(
                            selected = key in selectedPhotos,
                            onClick = {
                                if (key in selectedPhotos && selectedPhotos.size > 1) {
                                    selectedPhotos.remove(key)
                                } else if (key !in selectedPhotos && selectedPhotos.size < 6) {
                                    selectedPhotos.add(key)
                                }
                            },
                            label = { Text("Portrait ${idx + 1}") }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = displayName,
                onValueChange = { if (it.length <= 40) displayName = it },
                label = { Text("First Name / Display Name *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("setup_name_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = dateOfBirth,
                    onValueChange = { input ->
                        if (input.length <= 10) {
                            dateOfBirth = input.filter { it.isDigit() || it == '-' }
                            validationError = null
                        }
                    },
                    label = { Text("Date of Birth (YYYY-MM-DD, 18+ Mandatory) *") },
                    placeholder = { Text("YYYY-MM-DD") },
                    trailingIcon = {
                        if (!isEditingExisting) {
                            IconButton(
                                onClick = { showDobPicker = true },
                                modifier = Modifier.testTag("setup_dob_picker_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CalendarMonth,
                                    contentDescription = "Select birth date from calendar"
                                )
                            }
                        }
                    },
                    isError = ageVerification is AgeVerificationResult.Invalid ||
                        ageVerification is AgeVerificationResult.Underage,
                    enabled = !isEditingExisting,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("setup_dob_input")
                )

                AgeVerificationStatusBanner(
                    ageVerification = ageVerification,
                    isLockedAccountDob = isEditingExisting
                )
            }

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { if (it.length <= 24) phoneNumber = it },
                label = { Text("Mobile Number (optional, kept private)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Gender
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Gender", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Woman", "Man", "Non-binary").forEach { option ->
                        FilterChip(
                            selected = gender == option,
                            onClick = { gender = option },
                            label = { Text(option) }
                        )
                    }
                }
            }

            // City + Coarse Location
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = city,
                    onValueChange = { if (it.length <= 60) city = it },
                    label = { Text("City *") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("setup_city_input")
                )
                OutlinedButton(
                    onClick = {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                            == PackageManager.PERMISSION_GRANTED
                        ) {
                            fetchCoarseCity(context) { city = it }
                        } else {
                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                    },
                    modifier = Modifier.height(54.dp)
                ) {
                    Icon(Icons.Filled.MyLocation, contentDescription = "Use coarse location")
                }
            }

            OutlinedTextField(
                value = profession,
                onValueChange = { if (it.length <= 60) profession = it },
                label = { Text("Profession") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = education,
                onValueChange = { if (it.length <= 80) education = it },
                label = { Text("Education") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Relationship Goal
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Relationship Goal", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Serious Relationship", "Friendship", "Marriage").forEach { goal ->
                        FilterChip(
                            selected = relationshipGoal == goal,
                            onClick = { relationshipGoal = goal },
                            label = { Text(goal) }
                        )
                    }
                }
            }

            // Interests
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Hobbies & Interests (up to 10)", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allInterests.forEach { item ->
                        val selected = item in selectedInterests
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (selected) selectedInterests.remove(item)
                                else if (selectedInterests.size < 10) selectedInterests.add(item)
                            },
                            label = { Text(item) }
                        )
                    }
                }
            }

            // Languages
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Languages Spoken", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allLanguages.forEach { lang ->
                        val selected = lang in selectedLanguages
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (selected && selectedLanguages.size > 1) selectedLanguages.remove(lang)
                                else if (!selected && selectedLanguages.size < 8) selectedLanguages.add(lang)
                            },
                            label = { Text(lang) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = bio,
                onValueChange = { if (it.length <= 300) bio = it },
                label = { Text("Short Personal Bio (${bio.length}/300)") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("setup_bio_input")
            )

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            val canSubmitAge = ageVerification is AgeVerificationResult.Verified
            GradientPrimaryButton(
                text = when {
                    isSaving -> "Saving Profile..."
                    !canSubmitAge -> "Verify 18+ Age to Continue"
                    isEditingExisting -> "Save Changes"
                    else -> "Complete Setup & Start Matching"
                },
                enabled = !isSaving && canSubmitAge,
                onClick = {
                    when {
                        displayName.trim().length < 2 ->
                            validationError = "Please enter your name (at least 2 characters)."
                        ageVerification is AgeVerificationResult.Empty ->
                            validationError = "Birth date is mandatory to verify you are 18 or older."
                        ageVerification is AgeVerificationResult.Invalid ->
                            validationError = ageVerification.message
                        ageVerification is AgeVerificationResult.Underage ->
                            validationError = "You must be 18 or older to create a LoveConnect profile."
                        city.trim().length < 2 ->
                            validationError = "Please enter your city."
                        else -> {
                            validationError = null
                            onSaveProfile(
                                displayName,
                                dateOfBirth.trim(),
                                gender,
                                city,
                                profession,
                                education,
                                relationshipGoal,
                                bio,
                                selectedInterests.toList(),
                                selectedLanguages.toList(),
                                selectedPhotos.toList(),
                                phoneNumber
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_profile_button")
            )

            Spacer(Modifier.height(28.dp))
        }
    }

    if (showDobPicker) {
        val initialDobMillis = remember(dateOfBirth) {
            AgeAndGeoUtils.dobToUtcMillis(dateOfBirth)
        }
        val todayEndUtcMillis = remember {
            System.currentTimeMillis()
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialDobMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= todayEndUtcMillis
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDobPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dateOfBirth = AgeAndGeoUtils.formatUtcMillisAsDob(millis)
                            validationError = null
                        }
                        showDobPicker = false
                    },
                    modifier = Modifier.testTag("dob_picker_confirm")
                ) {
                    Text("Verify Date")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDobPicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun AgeVerificationStatusBanner(
    ageVerification: AgeVerificationResult,
    isLockedAccountDob: Boolean
) {
    val containerColor: Color
    val contentColor: Color
    val icon: androidx.compose.ui.graphics.vector.ImageVector
    val title: String
    val subtitle: String

    when (ageVerification) {
        is AgeVerificationResult.Verified -> {
            containerColor = VerifiedEmerald.copy(alpha = 0.14f)
            contentColor = VerifiedEmerald
            icon = Icons.Filled.VerifiedUser
            title = "Age Verified: ${ageVerification.age} years old"
            subtitle = if (isLockedAccountDob) {
                "Verified against today's date. Date of birth is locked after onboarding."
            } else {
                "Meets LoveConnect's 18+ eligibility check against today's date."
            }
        }
        is AgeVerificationResult.Underage -> {
            containerColor = MaterialTheme.colorScheme.errorContainer
            contentColor = MaterialTheme.colorScheme.onErrorContainer
            icon = Icons.Filled.Block
            title = "18+ Age Restriction — Profile Blocked"
            subtitle = "Calculated age is ${ageVerification.age}. Only adults aged 18 or older may register on LoveConnect."
        }
        is AgeVerificationResult.Invalid -> {
            containerColor = MaterialTheme.colorScheme.errorContainer
            contentColor = MaterialTheme.colorScheme.onErrorContainer
            icon = Icons.Filled.Block
            title = "Invalid Birth Date"
            subtitle = ageVerification.message
        }
        AgeVerificationResult.Empty -> {
            containerColor = MaterialTheme.colorScheme.surfaceVariant
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            icon = Icons.Filled.Shield
            title = "Mandatory 18+ Age Check"
            subtitle = "Enter YYYY-MM-DD or tap the calendar icon to verify your birth date against today's date."
        }
    }

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("age_verification_banner")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
private fun PhotoSlotCard(
    photoKey: String?,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(0.8f)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { if (photoKey == null) onAdd() },
        contentAlignment = Alignment.Center
    ) {
        if (photoKey != null) {
            PhotoResolverImage(
                photoKey = photoKey,
                contentDescription = "Selected profile photo",
                modifier = Modifier.fillMaxSize()
            )
            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.6f))
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Remove photo",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Moderated safe photo",
                tint = VerifiedEmerald,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(6.dp)
                    .size(18.dp)
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.AddAPhoto,
                    contentDescription = "Add photo",
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Add",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun fetchCoarseCity(context: android.content.Context, onCity: (String) -> Unit) {
    try {
        val fused = LocationServices.getFusedLocationProviderClient(context)
        fused.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                try {
                    @Suppress("DEPRECATION")
                    val addresses = Geocoder(context, Locale.getDefault()).getFromLocation(loc.latitude, loc.longitude, 1)
                    val cityName = addresses?.firstOrNull()?.locality ?: "San Francisco"
                    onCity(cityName)
                } catch (_: Exception) {
                    onCity("San Francisco")
                }
            } else {
                onCity("San Francisco")
            }
        }
    } catch (_: Exception) {
        onCity("San Francisco")
    }
}
