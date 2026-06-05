package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.*
import com.example.viewmodel.GroomingViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun MainLayout(
    viewModel: GroomingViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val isAr = Loc.isArabic

    // Support proper Arabic RTL layout mapping
    CompositionLocalProvider(
        androidx.compose.ui.platform.LocalLayoutDirection provides (if (isAr) LayoutDirection.Rtl else LayoutDirection.Ltr)
    ) {
        // Simple Navigation routing state
        var currentScreen by remember { mutableStateOf("login") }
        var selectedBarberDetail by remember { mutableStateOf<BarberProfileEntity?>(null) }
        var bookingStepActive by remember { mutableStateOf(false) }

        // Transition logic when user states update
        LaunchedEffect(currentUser) {
            if (currentUser == null) {
                currentScreen = "login"
            } else {
                currentScreen = when (currentUser?.role) {
                    "BARBER" -> "barber_dashboard"
                    "ADMIN" -> "admin_dashboard"
                    else -> "explore"
                }
            }
        }

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (currentScreen) {
                "login" -> LoginScreen(onLogin = { email, name, role ->
                    viewModel.authenticate(email, name, role)
                })

                "explore" -> ExploreScreen(
                    viewModel = viewModel,
                    onNavigateToBarber = { barber ->
                        selectedBarberDetail = barber
                        currentScreen = "barber_detail"
                    },
                    onNavigateToHistory = { currentScreen = "history" },
                    onNavigateToAi = { currentScreen = "ai_consult" },
                    onLogout = {
                        viewModel.logout()
                    }
                )

                "barber_detail" -> BarberDetailScreen(
                    barber = selectedBarberDetail ?: return@CompositionLocalProvider,
                    viewModel = viewModel,
                    onBack = { currentScreen = "explore" },
                    onNavigateToBook = {
                        currentScreen = "book_session"
                    }
                )

                "book_session" -> BookSessionScreen(
                    barber = selectedBarberDetail ?: return@CompositionLocalProvider,
                    viewModel = viewModel,
                    onBack = { currentScreen = "barber_detail" },
                    onBookingConfirmed = {
                        currentScreen = "explore"
                    }
                )

                "history" -> BookingHistoryScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = "explore" }
                )

                "ai_consult" -> AiConsultScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = "explore" }
                )

                "chat" -> ChatScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = "history" }
                )

                "barber_dashboard" -> BarberDashboardScreen(
                    viewModel = viewModel,
                    onLogout = { viewModel.logout() }
                )

                "admin_dashboard" -> AdminDashboardScreen(
                    viewModel = viewModel,
                    onLogout = { viewModel.logout() }
                )
            }
        }
    }
}

// ==========================================
// 1. AUTHENTICATION SCREEN
// ==========================================
@Composable
fun LoginScreen(onLogin: (String, String, String) -> Unit) {
    var email by remember { mutableStateOf("demo@example.com") }
    var name by remember { mutableStateOf("Sharif Al-Otaibi") }
    var selectedRole by remember { mutableStateOf("CUSTOMER") }
    var isSignUp by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A0A0A),
                        Color(0xFF161616),
                        Color(0xFF000000)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Elegant Luxury Logo
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFD4AF37), Color.Transparent)
                            ),
                            radius = size.minDimension * 0.7f
                        )
                    }
                    .border(1.5.dp, Color(0xFFD4AF37), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "G | C",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    color = Color(0xFFD4AF37)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = Loc.appName,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Text(
                text = Loc.tagline,
                fontSize = 12.sp,
                letterSpacing = 1.5.sp,
                color = Color(0xFFD4AF37),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
            )

            // Dynamic Subtitle Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                border = BorderStroke(1.dp, Color(0xFF2D2D2D)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isSignUp) Loc.createAccountTitle else Loc.loginTitle,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = Loc.loginSubtitle,
                        color = Color.Gray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(Loc.emailLabel, color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFD4AF37),
                            unfocusedBorderColor = Color(0xFF444444),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("email_input"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(Loc.nameLabel, color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFD4AF37),
                            unfocusedBorderColor = Color(0xFF444444),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("name_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Role segmented selection
                    Text(
                        text = Loc.registerAs,
                        color = Color(0xFFD4AF37),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .align(Alignment.Start)
                            .padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF2D2D2D))
                            .padding(2.dp)
                    ) {
                        val roles = listOf("CUSTOMER", "BARBER", "ADMIN")
                        val roleLabels = listOf(Loc.customer, Loc.barber, Loc.admin)

                        roles.forEachIndexed { idx, role ->
                            val isSelected = selectedRole == role
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) Color(0xFFD4AF37) else Color.Transparent)
                                    .clickable { selectedRole = role }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = roleLabels[idx],
                                    color = if (isSelected) Color.Black else Color.LightGray,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { onLogin(email, name, selectedRole) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("login_button")
                    ) {
                        Text(
                            text = (if (isSignUp) Loc.registerBtn else Loc.loginBtn).uppercase(),
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 1.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isSignUp) Loc.hasAccount else Loc.noAccount,
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSignUp) Loc.loginBtn else Loc.registerBtn,
                            color = Color(0xFFD4AF37),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.clickable {
                                isSignUp = !isSignUp
                                if (isSignUp) {
                                    email = ""
                                    name = ""
                                } else {
                                    email = "demo@example.com"
                                    name = "Sharif Al-Otaibi"
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. EXPLORE SCREEN (CUSTOMER PORTAL)
// ==========================================
@Composable
fun ExploreScreen(
    viewModel: GroomingViewModel,
    onNavigateToBarber: (BarberProfileEntity) -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToAi: () -> Unit,
    onLogout: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allBarbers by viewModel.allBarbers.collectAsState()
    val favoriteBarberIds by viewModel.favoriteBarberIds.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var tempIsArabic by remember { mutableStateOf(Loc.isArabic) }

    // Synchronize localized variables
    Loc.isArabic = tempIsArabic

    val filteredBarbers = allBarbers.filter {
        it.shopName.contains(searchQuery, ignoreCase = true) ||
                it.locationName.contains(searchQuery, ignoreCase = true) ||
                it.bio.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0A0A0A))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Multi-layered Golden/Obsidian Avatar
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1E1E1E))
                                .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.3f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.sweepGradient(
                                            colors = listOf(
                                                Color(0xFFD4AF37),
                                                Color(0xFFF9E498),
                                                Color(0xFFD4AF37)
                                            )
                                        )
                                    )
                                    .padding(1.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(Color(0xFF0A0A0A)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val initials = (currentUser?.fullName ?: "JS")
                                        .split(" ")
                                        .filter { it.isNotEmpty() }
                                        .take(2)
                                        .map { it.first().uppercase() }
                                        .joinToString("")
                                    Text(
                                        text = initials.ifEmpty { "JS" },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFD4AF37)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "THE COLLECTIVE",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                letterSpacing = 2.sp,
                                color = Color(0xFFD4AF37)
                            )
                            Text(
                                text = Loc.appName.uppercase(),
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Light,
                                fontSize = 18.sp,
                                letterSpacing = 0.5.sp,
                                color = Color.White
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Quick Arabic / English switch
                        TextButton(onClick = {
                            tempIsArabic = !tempIsArabic
                            Loc.isArabic = tempIsArabic
                        }) {
                            Text(
                                text = if (tempIsArabic) "EN" else "العربية",
                                color = Color(0xFFD4AF37),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                letterSpacing = 1.sp
                            )
                        }

                        IconButton(onClick = onNavigateToHistory) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = "Booking Passes",
                                tint = Color(0xFFD4AF37)
                            )
                        }

                        IconButton(onClick = onLogout) {
                            Icon(
                                imageVector = Icons.Default.ExitToApp,
                                contentDescription = "Exit to Lounge",
                                tint = MaterialTheme.colorScheme.error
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
                .verticalScroll(rememberScrollState())
        ) {
            // Loyalty Card Display
            LoyaltyCard(user = currentUser ?: return@Scaffold)

            Spacer(modifier = Modifier.height(16.dp))

            // Hero Discovery Area / AI Consult Banner (Asymmetric Editorial Style)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .padding(horizontal = 16.dp)
                    .clickable { onNavigateToAi() }
            ) {
                // Asymmetric Image Placeholder (70% width, 90% height, aligned top-end)
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.70f)
                        .fillMaxHeight(0.90f)
                        .align(Alignment.TopEnd)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF1E1E1E))
                        .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                ) {
                    AsyncImage(
                        model = "https://images.unsplash.com/photo-1503951914875-452162b0f3f1?auto=format&fit=crop&q=80&w=600",
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // dark gradient overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xFF0A0A0A))
                                )
                            )
                    )
                    
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "AI CONSULTANT",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD4AF37),
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = Loc.aiTitle,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }
                }

                // Floating Typographic Element (align middle-start)
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.46f)
                        .align(Alignment.CenterStart)
                        .padding(top = 16.dp)
                ) {
                    Text(
                        text = "SHARP",
                        color = Color.White,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Light,
                        fontSize = 32.sp,
                        lineHeight = 28.sp,
                        letterSpacing = (-1).sp
                    )
                    Text(
                        text = "EDGES.",
                        color = Color(0xFFD4AF37),
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        fontSize = 32.sp,
                        lineHeight = 28.sp,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                    Text(
                        text = "Precision selection meets intelligent AI.",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                // AI Rating Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 36.dp)
                        .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                        .background(Color(0xFFD4AF37))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "98%",
                            color = Color(0xFF0A0A0A),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "ACCURACY",
                            color = Color(0xFF0A0A0A),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 8.sp,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(Loc.searchPlaceholder, color = Color.Gray, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFD4AF37),
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            // Horizontal Favorites List if any
            val favBarbers = allBarbers.filter { favoriteBarberIds.contains(it.id) }
            if (favBarbers.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = Loc.favoritesList,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFFD4AF37),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(favBarbers) { barber ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, Color(0xFFD4AF37)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .width(220.dp)
                                .clickable { onNavigateToBarber(barber) }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = barber.shopName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = barber.locationName,
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    maxLines = 1,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = Color(0xFFD4AF37),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "${barber.rating} (${barber.reviewCount})",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(start = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Main Nearby Parlors Header (Asymmetric / Editorial)
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "THE EXPERIMENTAL",
                        color = Color(0xFFD4AF37),
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = Loc.nearbyTitle.uppercase(),
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Light,
                        fontSize = 18.sp,
                        letterSpacing = 0.5.sp,
                        color = Color.White
                    )
                }
                Text(
                    text = "VIEW CATALOG",
                    color = Color(0xFFD4AF37),
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    style = androidx.compose.ui.text.TextStyle(
                        textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            // Shop list
            filteredBarbers.forEach { barber ->
                ParlorItemCard(
                    barber = barber,
                    isFav = favoriteBarberIds.contains(barber.id),
                    onBookClick = { onNavigateToBarber(barber) },
                    onFavClick = { viewModel.toggleFavorite(barber.id) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ==========================================
// 3. LOYALTY CARD COMPONENT
// ==========================================
@Composable
fun LoyaltyCard(user: UserEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp)
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161616)),
        border = BorderStroke(1.dp, Color(0xFFD4AF37))
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1E1E1E),
                            Color(0xFF2C2515),
                            Color(0xFF111111)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = Loc.loyaltyCardTitle,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Serif
                )
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = null,
                    tint = Color(0xFFD4AF37),
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Points indicator grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val totalSlots = 6
                val points = user.loyaltyPoints
                // Floor divide to see how many scissor badges we unlocked
                val activeScissCount = (points / 15).coerceIn(0, totalSlots)

                for (i in 1..totalSlots) {
                    val isActive = i <= activeScissCount
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (isActive) Color(0xFFD4AF37) else Color(0xFF2D2D2D))
                            .border(
                                1.dp,
                                if (isActive) Color.White else Color(0xFF444444),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isActive) Icons.Default.ContentCut else Icons.Default.Fingerprint,
                            contentDescription = null,
                            tint = if (isActive) Color.Black else Color.Gray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Points Balance: ${user.loyaltyPoints} / 100",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            )

            Text(
                text = Loc.rewardsStatus,
                color = Color.LightGray,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            Divider(color = Color(0xFF333333), modifier = Modifier.padding(vertical = 12.dp))

            // Friends Invitation Banner
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.GroupAdd,
                    contentDescription = null,
                    tint = Color(0xFFD4AF37),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "${Loc.referralBanner} (Code: ${user.referralCode})",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = Loc.referralDesc,
                        color = Color.Gray,
                        fontSize = 9.sp,
                        lineHeight = 12.sp
                    )
                }
            }
        }
    }
}

// ==========================================
// 4. PARLOR CARD ITEM
// ==========================================
@Composable
fun ParlorItemCard(
    barber: BarberProfileEntity,
    isFav: Boolean,
    onBookClick: () -> Unit,
    onFavClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .border(
                1.dp,
                if (barber.isVerified) Color(0xFFD4AF37).copy(alpha = 0.25f) else Color(0xFFD4AF37).copy(alpha = 0.08f),
                RoundedCornerShape(20.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161616)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column {
            Box {
                AsyncImage(
                    model = barber.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                )

                // Favorite badge overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .border(0.5.dp, Color(0xFFD4AF37).copy(alpha = 0.3f), CircleShape)
                        .clickable { onFavClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = if (isFav) Color(0xFFD4AF37) else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (barber.isVerified) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFD4AF37))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "GOLD VERIFIED",
                                color = Color.Black,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = barber.shopName,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        fontSize = 17.sp,
                        color = Color.White
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF222222))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFD4AF37),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = String.format("%.1f", barber.rating),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color.White
                        )
                    }
                }

                Text(
                    text = barber.locationName.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFD4AF37),
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                )

                Text(
                    text = barber.bio,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.7f),
                    maxLines = 2,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onBookClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Text(
                        text = Loc.bookNow.uppercase(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.5.sp
                    )
                }
            }
        }
    }
}

// ==========================================
// 4. BARBER PROFILE DETAIL SCREEN
// ==========================================
@Composable
fun BarberDetailScreen(
    barber: BarberProfileEntity,
    viewModel: GroomingViewModel,
    onBack: () -> Unit,
    onNavigateToBook: () -> Unit
) {
    val services by viewModel.getServicesForBarber(barber.id).collectAsState(initial = emptyList())
    val bookings by viewModel.allBookings.collectAsState(initial = emptyList())

    val reviews = bookings.filter { it.barberId == barber.id && it.customerRating > 0f }

    Scaffold(
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {
                Button(
                    onClick = onNavigateToBook,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = Loc.bookNow,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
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
        ) {
            Box {
                AsyncImage(
                    model = barber.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                )

                // Back Button overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = barber.shopName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        fontFamily = FontFamily.Serif,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFD4AF37),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = String.format("%.1f", barber.rating),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }

                Text(
                    text = barber.locationName,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Bio
                Text(
                    text = Loc.bio,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFFD4AF37)
                )
                Text(
                    text = barber.bio,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                Divider(color = Color.Gray.copy(alpha = 0.15f))

                // Services List
                Text(
                    text = Loc.servicesOffered,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFFD4AF37),
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )

                if (services.isEmpty()) {
                    Text(
                        text = "Standard cuts starting at 90 SAR. Contact for special sessions.",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                } else {
                    services.forEach { service ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.12f)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(0.72f)) {
                                    Text(
                                        text = service.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${service.durationMinutes} Mins - ${service.description}",
                                        fontSize = 11.sp,
                                        color = Color.Gray,
                                        lineHeight = 14.sp,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                                Text(
                                    text = "${service.price.toInt()} SAR",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color(0xFFD4AF37)
                                )
                            }
                        }
                    }
                }

                Divider(color = Color.Gray.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 16.dp))

                // Reviews List
                Text(
                    text = Loc.clientReviews,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFFD4AF37),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                if (reviews.isEmpty()) {
                    Text(
                        text = Loc.noReviews,
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                } else {
                    reviews.forEach { ratingObj ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.2f)),
                            border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.1f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = ratingObj.customerName,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Row {
                                        for (i in 1..5) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = if (i <= ratingObj.customerRating) Color(0xFFD4AF37) else Color.Gray,
                                                modifier = Modifier.size(10.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = ratingObj.customerReview,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

// ==========================================
// 5. BOOK SESSION SCREEN
// ==========================================
@Composable
fun BookSessionScreen(
    barber: BarberProfileEntity,
    viewModel: GroomingViewModel,
    onBack: () -> Unit,
    onBookingConfirmed: () -> Unit
) {
    val services by viewModel.getServicesForBarber(barber.id).collectAsState(initial = emptyList())

    var selectedService by remember { mutableStateOf<ServiceEntity?>(null) }
    var selectedDate by remember { mutableStateOf("") }
    var selectedTime by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("CARD") }
    var promoCode by remember { mutableStateOf("") }
    var isPromoApplied by remember { mutableStateOf(false) }
    var referralCode by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var confirmationPopupOpen by remember { mutableStateOf(false) }
    var activePassCode by remember { mutableStateOf("") }

    // Prefill single service if only one exists or default to first
    LaunchedEffect(services) {
        if (services.isNotEmpty() && selectedService == null) {
            selectedService = services.first()
        }
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFFD4AF37))
                    }
                    Text(
                        text = barber.shopName,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 15.sp
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Step 1: Select Service
                Text(
                    text = Loc.selectServices,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFFD4AF37)
                )
                Spacer(modifier = Modifier.height(8.dp))
                services.forEach { service ->
                    val isSelected = selectedService?.id == service.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { selectedService = service },
                        border = BorderStroke(
                            1.5.dp,
                            if (isSelected) Color(0xFFD4AF37) else Color.Gray.copy(alpha = 0.15f)
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFF2C2515) else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(0.72f)) {
                                Text(
                                    text = service.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${service.durationMinutes} mins - ${service.description}",
                                    fontSize = 10.sp,
                                    color = Color.Gray,
                                    lineHeight = 12.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            Text(
                                text = "${service.price.toInt()} SAR",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFFD4AF37)
                            )
                        }
                    }
                }

                Divider(color = Color.Gray.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 12.dp))

                // Step 2: Select Date
                Text(
                    text = Loc.selectDateTime,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFFD4AF37)
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Inline horizontal dates picker
                val dates = listOf("2026-06-08", "2026-06-09", "2026-06-10", "2026-06-11", "2026-06-12")
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(dates) { date ->
                        val isSelected = selectedDate == date
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) Color(0xFFD4AF37) else Color.Gray.copy(alpha = 0.1f))
                                .border(1.dp, if (isSelected) Color.White else Color.Transparent, RoundedCornerShape(8.dp))
                                .clickable { selectedDate = date }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = date.substring(8),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = date.substring(5, 7),
                                    fontSize = 10.sp,
                                    color = if (isSelected) Color.Black else Color.Gray
                                )
                            }
                        }
                    }
                }

                // Inline grid for Hours
                val hours = listOf("09:30", "11:00", "13:30", "15:00", "17:30", "19:00", "20:30")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    hours.take(4).forEach { hr ->
                        val isSelected = selectedTime == hr
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) Color(0xFFD4AF37) else Color.Gray.copy(alpha = 0.08f))
                                .border(1.dp, if (isSelected) Color.White else Color.Transparent, RoundedCornerShape(6.dp))
                                .clickable { selectedTime = hr }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                hr,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    hours.drop(4).forEach { hr ->
                        val isSelected = selectedTime == hr
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) Color(0xFFD4AF37) else Color.Gray.copy(alpha = 0.08f))
                                .border(1.dp, if (isSelected) Color.White else Color.Transparent, RoundedCornerShape(6.dp))
                                .clickable { selectedTime = hr }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                hr,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f)) // filler for balance
                }

                Divider(color = Color.Gray.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 12.dp))

                // Special request input
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(Loc.notesLabel, color = Color.Gray, fontSize = 11.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFD4AF37)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Promo codes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = promoCode,
                        onValueChange = { promoCode = it },
                        label = { Text(Loc.promoLabel, color = Color.Gray, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFD4AF37)
                        ),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (promoCode.lowercase().trim() == "promo15") {
                                isPromoApplied = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37)),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text("Apply", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (isPromoApplied) {
                    Text(
                        Loc.promoSuccess,
                        color = Color(0xFFD4AF37),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Optional Referral code
                OutlinedTextField(
                    value = referralCode,
                    onValueChange = { referralCode = it },
                    label = { Text("Friend Referral Code (Optional)", color = Color.Gray, fontSize = 11.sp) },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFD4AF37)),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Divider(color = Color.Gray.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 12.dp))

                // Step 3: Payment Type
                Text(
                    text = Loc.paymentTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFFD4AF37)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val pMethods = listOf("CARD", "CASH")
                    val pLabels = listOf(Loc.cardOption, Loc.cashOption)

                    pMethods.forEachIndexed { i, m ->
                        val isSel = paymentMethod == m
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) Color(0xFFD4AF37).copy(alpha = 0.15f) else Color.Transparent)
                                .border(
                                    1.2.dp,
                                    if (isSel) Color(0xFFD4AF37) else Color.Gray.copy(alpha = 0.2f),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { paymentMethod = m }
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                pLabels[i],
                                fontSize = 11.sp,
                                color = if (isSel) Color(0xFFD4AF37) else MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // If Credit Card payment, render luxury card form
                if (paymentMethod == "CARD") {
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                        border = BorderStroke(1.dp, Color(0xFFD4AF37))
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF111111),
                                            Color(0xFF262115)
                                        )
                                    )
                                )
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("STRIPE SECURED", color = Color(0xFFD4AF37), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Icon(Icons.Default.CreditCard, contentDescription = null, tint = Color.LightGray)
                            }

                            Text("••••  ••••  ••••  4242", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Sharif Al-Otaibi", color = Color.LightGray, fontSize = 11.sp)
                                Text("12/28", color = Color.LightGray, fontSize = 11.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Price Recap and booking triggers
                val basePrice = selectedService?.price ?: 0.0
                val finalPrice = if (isPromoApplied) basePrice * 0.85 else basePrice

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(Loc.checkoutPrice, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("${finalPrice.toInt()} SAR", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFD4AF37))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val service = selectedService ?: return@Button
                        if (selectedDate.isEmpty() || selectedTime.isEmpty()) return@Button

                        activePassCode = (100000..999999).random().toString()
                        viewModel.bookAppointment(
                            barber = barber,
                            service = service,
                            date = selectedDate,
                            time = selectedTime,
                            notes = notes,
                            paymentMethod = paymentMethod,
                            referralCodeAttempt = referralCode
                        )
                        confirmationPopupOpen = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    enabled = selectedService != null && selectedDate.isNotEmpty() && selectedTime.isNotEmpty()
                ) {
                    Text(Loc.confirmBookingBtn, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // High Fidelity Overlay popup
            if (confirmationPopupOpen) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.82f))
                        .clickable { /* Block taps */ }
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                        border = BorderStroke(1.5.dp, Color(0xFFD4AF37)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFD4AF37)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(30.dp))
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = Loc.bookingSuccessTitle,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 20.sp,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = Loc.bookingSuccessSubtitle,
                                color = Color.LightGray,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 8.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Pass Badge
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.Black),
                                border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = Loc.appointmentCode.uppercase(),
                                        color = Color.Gray,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = activePassCode,
                                        color = Color(0xFFD4AF37),
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.sp,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = {
                                    confirmationPopupOpen = false
                                    onBookingConfirmed()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(Loc.dismiss, color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. BOOKING LOG & HISTORY SCREEN
// ==========================================
@Composable
fun BookingHistoryScreen(
    viewModel: GroomingViewModel,
    onBack: () -> Unit
) {
    val bookings by viewModel.customerBookings.collectAsState()

    var activeReviewTarget by remember { mutableStateOf<BookingEntity?>(null) }
    var userRatingScore by remember { mutableStateOf(5f) }
    var userReviewText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFFD4AF37))
                    }
                    Text(
                        text = Loc.bookingHistoryTitle,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 16.sp
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (bookings.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.HourglassEmpty, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("No luxury grooming reservations logged yet.", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(bookings) { booking ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(
                                1.dp,
                                when (booking.status) {
                                    "CONFIRMED" -> Color(0xFFD4AF37)
                                    "COMPLETED" -> Color(0xFFC5A028).copy(alpha = 0.5f)
                                    "CANCELLED" -> Color(0xFFB22222).copy(alpha = 0.5f)
                                    else -> Color.Gray.copy(alpha = 0.2f)
                                }
                            ),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = booking.barberShopName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )

                                    // Custom Status indicator
                                    val statusColor = when (booking.status) {
                                        "PENDING" -> Color(0xFFFFB300)
                                        "CONFIRMED" -> Color(0xFFD4AF37)
                                        "COMPLETED" -> Color(0xFF388E3C)
                                        "CANCELLED" -> Color(0xFFD32F2F)
                                        else -> Color(0xFF1976D2)
                                    }

                                    val statusLabel = when (booking.status) {
                                        "PENDING" -> Loc.statusPending
                                        "CONFIRMED" -> Loc.statusConfirmed
                                        "COMPLETED" -> Loc.statusCompleted
                                        "CANCELLED" -> Loc.statusCancelled
                                        else -> Loc.statusRescheduled
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(statusColor.copy(alpha = 0.15f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(statusLabel, color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CalendarToday, null, modifier = Modifier.size(13.dp), tint = Color.Gray)
                                    Text(
                                        text = " ${booking.appointmentDate} @ ${booking.appointmentTime}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Row(
                                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.ContentCut, null, modifier = Modifier.size(13.dp), tint = Color.Gray)
                                    Text(
                                        text = " ${booking.serviceName} (${booking.price.toInt()} SAR)",
                                        fontSize = 11.sp,
                                        color = Color.LightGray
                                    )
                                }

                                // Booking controls based on active status
                                if (booking.status != "COMPLETED" && booking.status != "CANCELLED") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                // Quick reschedule test: push 1 day forward
                                                val year = booking.appointmentDate.substring(0, 4)
                                                val month = booking.appointmentDate.substring(5, 7)
                                                val day = booking.appointmentDate.substring(8, 10).toInt() + 1
                                                val newDate = "$year-$month-${String.format("%02d", day)}"
                                                viewModel.rescheduleBooking(booking, newDate, booking.appointmentTime)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(Loc.reschedBtn, fontSize = 10.sp, color = Color.White)
                                        }

                                        Button(
                                            onClick = {
                                                viewModel.updateBookingStatus(booking, "CANCELLED")
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(Loc.cancelSessionBtn, fontSize = 10.sp, color = Color.White)
                                        }

                                        // Direct Chat button
                                        IconButton(
                                            onClick = {
                                                viewModel.openChatRoom(booking)
                                                onBack() // Switch screen to Chat view
                                                // Actually let's direct to chat screen directly, the easiest way is to let main layout listen
                                                // state of active room chat in vm!
                                            },
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(0xFFD4AF37))
                                        ) {
                                            Icon(Icons.Default.Chat, contentDescription = "Sanctuary Chat", tint = Color.Black)
                                        }
                                    }
                                } else if (booking.status == "COMPLETED" && booking.customerRating == 0f) {
                                    Button(
                                        onClick = { activeReviewTarget = booking },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37)),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.RateReview, contentDescription = null, modifier = Modifier.size(14.dp), Color.Black)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(Loc.leaveReviewBtn, fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                } else if (booking.customerRating > 0f) {
                                    // Render rating given
                                    Divider(color = Color.Gray.copy(alpha = 0.1f), modifier = Modifier.padding(bottom = 8.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, null, modifier = Modifier.size(12.dp), Color(0xFFD4AF37))
                                        Text(" Rated ${booking.customerRating.toInt()}/5: ", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        Text(booking.customerReview, fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick live check to redirect to Chat if ViewModel's active booking is open
            val activeChatRoom by viewModel.activeBookingForChat.collectAsState()
            LaunchedEffect(activeChatRoom) {
                if (activeChatRoom != null) {
                    activeReviewTarget = null // close rating if chat launches
                }
            }

            // Chat redirect routing hook inside parent MainLayout triggers on booking click and vm listens.
            // Reviews dialog popup if active
            if (activeReviewTarget != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.8f))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                        border = BorderStroke(1.dp, Color(0xFFD4AF37)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(Loc.leaveReviewBtn, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                            Text(Loc.ratingFieldLabel, color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(top = 10.dp))

                            // 5 star Selector row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                for (star in 1..5) {
                                    IconButton(onClick = { userRatingScore = star.toFloat() }) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = if (star <= userRatingScore) Color(0xFFD4AF37) else Color.Gray,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = userReviewText,
                                onValueChange = { userReviewText = it },
                                label = { Text(Loc.reviewFieldLabel, color = Color.Gray, fontSize = 11.sp) },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFD4AF37)),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { activeReviewTarget = null },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Cancel", color = Color.White)
                                }

                                Button(
                                    onClick = {
                                        val target = activeReviewTarget ?: return@Button
                                        viewModel.submitBookingReview(target, userRatingScore, userReviewText)
                                        activeReviewTarget = null
                                        userReviewText = ""
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(Loc.submitReviewBtn, color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. SECURE DIALOG CHAT ROOM SCREEN
// ==========================================
@Composable
fun ChatScreen(
    viewModel: GroomingViewModel,
    onBack: () -> Unit
) {
    val activeBooking by viewModel.activeBookingForChat.collectAsState()
    val messages by viewModel.chatMessages.collectAsState()

    var chatInput by remember { mutableStateOf("") }
    val currentUser by viewModel.currentUser.collectAsState()

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    IconButton(onClick = {
                        viewModel.openChatRoom(null) // clear vm chat state
                        onBack()
                    }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFFD4AF37))
                    }
                    Text(
                        text = activeBooking?.barberShopName ?: Loc.chatTitle,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Message logger column
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages) { msg ->
                        // Match sender positioning
                        val userRoleInActiveSession = currentUser?.role ?: "CUSTOMER"
                        val isSelf = msg.senderRole == userRoleInActiveSession

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isSelf) Arrangement.End else Arrangement.Start
                        ) {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelf) Color(0xFFD4AF37) else Color.Gray.copy(alpha = 0.2f)
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelf) Color(0xFF2C2515) else Color(0xFF1E1E1E)
                                ),
                                modifier = Modifier.fillMaxWidth(0.85f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = msg.message,
                                        fontSize = 12.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Input strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .navigationBarsPadding()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = chatInput,
                    onValueChange = { chatInput = it },
                    placeholder = { Text(Loc.writeMessage, color = Color.Gray, fontSize = 12.sp) },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFD4AF37)),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (chatInput.isNotEmpty()) {
                            viewModel.sendChatMessage(chatInput, currentUser?.role ?: "CUSTOMER")
                            chatInput = ""
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD4AF37))
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.Black)
                }
            }
        }
    }
}

// ==========================================
// 8. GEMINI AI RECOMMENDATIONS SCREEN
// ==========================================
@Composable
fun AiConsultScreen(
    viewModel: GroomingViewModel,
    onBack: () -> Unit
) {
    val aiResult by viewModel.aiRecommendation.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()

    var selectedFaceShape by remember { mutableStateOf("Oval") }
    var selectedHairType by remember { mutableStateOf("Straight") }
    var selectedPreference by remember { mutableStateOf("Modern") }

    val faceShapes = listOf("Oval", "Round", "Square", "Heart", "Chiseled")
    val hairTypes = listOf("Straight", "Curly", "Wavy", "Thin")
    val preferences = listOf("Classic", "Modern", "Bold", "Slim & Professional")

    var isScanningMode by remember { mutableStateOf(false) }
    var scanProgress by remember { mutableStateOf(0f) }

    // Face Scanning Simulator routine
    LaunchedEffect(isScanningMode) {
        if (isScanningMode) {
            scanProgress = 0f
            while (scanProgress < 1f) {
                delay(120)
                scanProgress += 0.08f
            }
            viewModel.getAiHaircutRecommendation(
                faceShape = selectedFaceShape,
                hairType = selectedHairType,
                preference = selectedPreference,
                language = if (Loc.isArabic) "ar" else "en"
            )
            isScanningMode = false
        }
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFFD4AF37))
                    }
                    Text(
                        text = Loc.aiSubtitle,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(start = 8.dp)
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
                .padding(16.dp)
        ) {
            // Header Image Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF2C2515), Color.Black)
                        )
                    )
                    .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFD4AF37), modifier = Modifier.size(24.dp))
                    Text(Loc.aiTitle, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                    Text("Powered by Google Gemini Large Models", color = Color.Gray, fontSize = 10.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Step 1: Face Shape selection
            Text(Loc.aiFaceShapePrompt, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFD4AF37))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                faceShapes.forEach { face ->
                    val isSel = selectedFaceShape == face
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSel) Color(0xFFD4AF37) else Color.Gray.copy(alpha = 0.1f))
                            .clickable { selectedFaceShape = face }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(face, color = if (isSel) Color.Black else MaterialTheme.colorScheme.onBackground, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Step 2: Hair Type selection
            Spacer(modifier = Modifier.height(10.dp))
            Text(Loc.aiHairTypePrompt, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFD4AF37))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                hairTypes.forEach { hair ->
                    val isSel = selectedHairType == hair
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSel) Color(0xFFD4AF37) else Color.Gray.copy(alpha = 0.1f))
                            .clickable { selectedHairType = hair }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(hair, color = if (isSel) Color.Black else MaterialTheme.colorScheme.onBackground, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Step 3: Preference selection
            Spacer(modifier = Modifier.height(10.dp))
            Text(Loc.aiPreferencePrompt, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFD4AF37))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                preferences.forEach { pref ->
                    val isSel = selectedPreference == pref
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSel) Color(0xFFD4AF37) else Color.Gray.copy(alpha = 0.1f))
                            .clickable { selectedPreference = pref }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(pref, color = if (isSel) Color.Black else MaterialTheme.colorScheme.onBackground, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Virtual Scan Trigger
            Button(
                onClick = { isScanningMode = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Scanner, contentDescription = null, modifier = Modifier.size(16.dp), Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(Loc.getAiRecommendationBtn, color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }

            // Interactive Scanning Screen if Active
            if (isScanningMode) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    border = BorderStroke(1.dp, Color(0xFFD4AF37))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(Loc.virtualSelfie, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        CircularProgressIndicator(
                            progress = { scanProgress },
                            color = Color(0xFFD4AF37),
                            strokeWidth = 4.dp,
                            modifier = Modifier.size(50.dp)
                        )
                        Text(
                            text = if (scanProgress >= 0.8f) Loc.scanningComplete else "Analyzing skull topography...",
                            color = Color.LightGray,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                }
            }

            // Results Section
            if (isAiLoading) {
                Spacer(modifier = Modifier.height(24.dp))
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFFD4AF37))
                }
            }

            aiResult?.let { result ->
                Spacer(modifier = Modifier.height(20.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, Color(0xFFD4AF37))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Celebration, contentDescription = null, tint = Color(0xFFD4AF37))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("GEMINI VIP REVELATION", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFFD4AF37), letterSpacing = 1.sp)
                        }

                        Divider(color = Color.Gray.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 12.dp))

                        // Custom clean Markdown style renderer
                        Text(
                            text = result,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// ==========================================
// 9. BARBER STUDIO DASHBOARD
// ==========================================
@Composable
fun BarberDashboardScreen(
    viewModel: GroomingViewModel,
    onLogout: () -> Unit
) {
    val activeProfile by viewModel.currentBarberProfile.collectAsState()
    val incomingBookings by viewModel.barberBookings.collectAsState()

    var showAddServiceDialog by remember { mutableStateOf(false) }
    var serviceName by remember { mutableStateOf("") }
    var servicePrice by remember { mutableStateOf("") }
    var serviceDuration by remember { mutableStateOf("30") }
    var serviceDesc by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF161616))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = Loc.dashboardTitle,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 16.sp
                        )
                        Text(
                            text = activeProfile?.shopName ?: "VIP Sanctuary Lounge",
                            color = Color(0xFFD4AF37),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    IconButton(onClick = onLogout) {
                        Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Exit to Lounge", tint = Color.Red)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Analytics counters
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2515)),
                border = BorderStroke(1.dp, Color(0xFFD4AF37))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(Loc.earningsOverview.uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(Loc.totalEarnings, color = Color.LightGray, fontSize = 11.sp)
                            Text("1,840 SAR", color = Color(0xFFD4AF37), fontSize = 22.sp, fontWeight = FontWeight.Black)
                        }

                        Column {
                            Text(Loc.totalConsultations, color = Color.LightGray, fontSize = 11.sp)
                            Text("15 Visitors", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }

            // Verification banner
            if (activeProfile?.isVerified == false) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(Loc.verifyRequired, color = MaterialTheme.colorScheme.onErrorContainer, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Services Config desk
            Text(Loc.servicesEdit, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFFD4AF37))
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = { showAddServiceDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37)),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(Loc.addServiceBtn, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Active list of bookings
            Text(Loc.activeBookings, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFFD4AF37))
            Spacer(modifier = Modifier.height(6.dp))

            if (incomingBookings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No incoming booked sessions today.", color = Color.Gray, fontSize = 11.sp)
                }
            } else {
                incomingBookings.forEach { incoming ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(incoming.customerName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("${incoming.price.toInt()} SAR", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Text("${incoming.serviceName} - Schedule: ${incoming.appointmentDate} @ ${incoming.appointmentTime}", fontSize = 10.sp, color = Color.Gray)
                            if (incoming.notes.isNotEmpty()) {
                                Text("Notes: ${incoming.notes}", fontSize = 10.sp, color = Color.LightGray)
                            }

                            // Accept or cancel controls if pending
                            if (incoming.status == "PENDING" || incoming.status == "RESCHEDULED") {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { viewModel.updateBookingStatus(incoming, "CONFIRMED") },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37)),
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(Loc.accept, color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = { viewModel.updateBookingStatus(incoming, "CANCELLED") },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(Loc.reject, color = Color.White, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }

        // Add Service Dialog overlay
        if (showAddServiceDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.8f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    border = BorderStroke(1.dp, Color(0xFFD4AF37)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(Loc.addServiceBtn, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = serviceName,
                            onValueChange = { serviceName = it },
                            label = { Text("Service Title (e.g. skin fade)", color = Color.Gray, fontSize = 11.sp) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFD4AF37)),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = servicePrice,
                            onValueChange = { servicePrice = it },
                            label = { Text("Service Price in SAR", color = Color.Gray, fontSize = 11.sp) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFD4AF37)),
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = serviceDesc,
                            onValueChange = { serviceDesc = it },
                            label = { Text("Brief Description of styling", color = Color.Gray, fontSize = 11.sp) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFD4AF37)),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { showAddServiceDialog = false },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel", color = Color.White)
                            }

                            Button(
                                onClick = {
                                    val price = servicePrice.toDoubleOrNull() ?: 50.0
                                    val dur = serviceDuration.toIntOrNull() ?: 30
                                    viewModel.addNewService(serviceName, price, dur, serviceDesc)
                                    showAddServiceDialog = false
                                    serviceName = ""
                                    servicePrice = ""
                                    serviceDesc = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37)),
                                modifier = Modifier.weight(1f),
                                enabled = serviceName.isNotEmpty()
                            ) {
                                Text("Create", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 10. CONCIERGE CONTROL PALACE (ADMIN SCREEN)
// ==========================================
@Composable
fun AdminDashboardScreen(
    viewModel: GroomingViewModel,
    onLogout: () -> Unit
) {
    val allBarbers by viewModel.allBarbers.collectAsState()
    val allBookings by viewModel.allBookings.collectAsState()

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F0F0F))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Loc.adminTitle,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 16.sp
                    )
                    IconButton(onClick = onLogout) {
                        Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Log out", tint = Color.Red)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // General Platform analytics
            Text(Loc.platformAnalytics, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFD4AF37))
            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(Loc.totalUsers, color = Color.Gray, fontSize = 10.sp)
                        Text("${allBarbers.size + 2} Nobles", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(Loc.activeBookingsCount, color = Color.Gray, fontSize = 10.sp)
                        Text("${allBookings.size} Sessions", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }

            Divider(color = Color.Gray.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 16.dp))

            // Barber verification desk
            Text(Loc.verifyBarbers, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFFD4AF37))
            Spacer(modifier = Modifier.height(8.dp))

            allBarbers.forEach { profile ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(0.68f)) {
                            Text(profile.shopName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(profile.locationName, color = Color.Gray, fontSize = 10.sp)
                            Text(
                                text = if (profile.isVerified) "Verified" else "Awaiting Verification",
                                color = if (profile.isVerified) Color(0xFF388E3C) else Color(0xFFFFB300),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        // Toggle verify action
                        Button(
                            onClick = { viewModel.verifyBarberProfile(profile.id, !profile.isVerified) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (profile.isVerified) Color.DarkGray else Color(0xFFD4AF37)
                            ),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = if (profile.isVerified) "Revoke" else "Verify",
                                color = if (profile.isVerified) Color.White else Color.Black,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
