package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Simple map coordinate simulations
data class SimulatedCoord(val x: Float, val y: Float)

@Composable
fun AppNavigator(viewModel: TaxiViewModel, modifier: Modifier = Modifier) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val language by viewModel.currentLanguage.collectAsState()
    val notificationMsg by viewModel.notificationMessage.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    // Base Scaffold containing all views
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            // Elegant top bar with language switches and system admin access
            Surface(
                tonalElevation = 8.dp,
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Back button (if not in main screen)
                    if (currentScreen != Screen.Welcome) {
                        IconButton(onClick = { viewModel.navigateBack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    } else {
                        // Brand Icon
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalTaxi,
                                    contentDescription = "Taxi Logo",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Qazaq Taxi",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    // Toolbar actions: Toggle Language, Simulated Admin, or Logout
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Kazakhstan-Russian Language Quick-Toggle
                        TextButton(
                            onClick = {
                                if (language == Language.Kazakh) {
                                    viewModel.setLanguage(Language.Russian)
                                } else {
                                    viewModel.setLanguage(Language.Kazakh)
                                }
                            }
                        ) {
                            Text(
                                text = if (language == Language.Kazakh) "ҚАЗ" else "РУС",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 14.sp
                            )
                        }

                        // Simulated Admin switch for testing verification flows
                        IconButton(
                            onClick = {
                                if (currentScreen == Screen.AdminPanel) {
                                    viewModel.navigateBack()
                                } else {
                                    viewModel.navigateTo(Screen.AdminPanel)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Simulated Web Admin console",
                                tint = if (currentScreen == Screen.AdminPanel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        }

                        // Logout button
                        if (viewModel.currentPassenger.value != null || viewModel.currentDriver.value != null) {
                            IconButton(onClick = { viewModel.logout() }) {
                                Icon(
                                    imageVector = Icons.Default.Logout,
                                    contentDescription = "Logout",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        },
        snackbarHost = {
            // Display arrived alerts as notifications
            notificationMsg?.let { msg ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .navigationBarsPadding(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = "Notification",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = msg,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        IconButton(onClick = { viewModel.clearNotification() }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                        }
                    }
                }
                LaunchedEffect(msg) {
                    delay(5000)
                    viewModel.clearNotification()
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(250))
                },
                label = "ScreenTransition"
            ) { targetState ->
                when (targetState) {
                    is Screen.Welcome -> WelcomeScreen(viewModel)
                    is Screen.PassengerAuth -> PassengerAuthScreen(viewModel)
                    is Screen.PassengerHome -> PassengerHomeScreen(viewModel)
                    is Screen.DriverAuth -> DriverAuthScreen(viewModel)
                    is Screen.DriverPendingApproval -> DriverPendingApprovalScreen(viewModel)
                    is Screen.DriverHome -> DriverHomeScreen(viewModel)
                    is Screen.AdminPanel -> AdminPanelScreen(viewModel)
                }
            }
        }
    }
}

// ==========================================
// 1. WELCOME SCREEN
// ==========================================
@Composable
fun WelcomeScreen(viewModel: TaxiViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Aesthetic Top Logo Header with glowing elements
        Spacer(modifier = Modifier.height(40.dp))
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(Brush.sweepGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.LocalTaxi,
                contentDescription = "Car",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(52.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = LocaleManager.getString("app_title", language),
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        
        Text(
            text = LocaleManager.getString("tagline", language),
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(48.dp))
        
        // Large Modern Option Cards represent Passenger access and Driver Access
        Card(
            onClick = { viewModel.navigateTo(Screen.PassengerAuth) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Passenger",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = LocaleManager.getString("passenger_entrance", language),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (language == Language.Kazakh) "Қала ішінде тиімді сапарлар" else "Быстрые поездки по городу",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }
            }
        }
        
        Card(
            onClick = { viewModel.navigateTo(Screen.DriverAuth) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = "Driver",
                        tint = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = LocaleManager.getString("driver_entrance", language),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (language == Language.Kazakh) "Тіркеліп, табыс табуды бастаңыз" else "Зарегистрируйтесь и зарабатывайте",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
        
        // Quality Disclaimer Notice for Verification Testing
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.05f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.2f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (language == Language.Kazakh) "Тексеру нұсқаулығы:" else "Инструкция для проверки:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = if (language == Language.Kazakh) {
                        "Жүргізуші болып тіркелгеннен кейін, жоғарғы оң жақ бұрыштағы админ белгішесін басып, оны мақұлдау (approve) арқылы жүйеге кіре аласыз."
                    } else {
                        "После регистрации водителя, нажмите на иконку админа вверху справа и одобрите (approve) его, чтобы войти в водительский экран."
                    },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                )
            }
        }
        Spacer(modifier = Modifier.height(30.dp))
    }
}

// ==========================================
// 2. PASSENGER AUTH (REGISTRATION & LOGIN TOGGLE)
// ==========================================
@Composable
fun PassengerAuthScreen(viewModel: TaxiViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    val errorMsg by viewModel.authError.collectAsState()
    
    var isLoginMode by remember { mutableStateOf(false) }
    
    var fullName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (isLoginMode) LocaleManager.getString("login_button", language) 
                   else LocaleManager.getString("register_button", language) + " (Жолаушы)",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Text(
            text = if (isLoginMode) "Қосымшаға кіру үшін деректеріңізді енгізіңіз" 
                   else "Бастау үшін жолаушы ретінде тіркеліңіз",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Error message card
        if (errorMsg != null) {
            val displayErr = when (errorMsg) {
                "error_fields_empty" -> LocaleManager.getString("error_fields_empty", language)
                "error_passwords_dont_match" -> LocaleManager.getString("error_passwords_dont_match", language)
                "error_wrong_login" -> LocaleManager.getString("error_wrong_login", language)
                "driver_rejected_msg" -> LocaleManager.getString("driver_rejected_msg", language)
                else -> errorMsg ?: ""
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Text(
                    text = displayErr,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Inputs Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                if (!isLoginMode) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text(LocaleManager.getString("full_name", language)) },
                        leadingIcon = { Icon(Icons.Default.Person, "Name") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        singleLine = true
                    )
                }

                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text(LocaleManager.getString("phone_number", language)) },
                    leadingIcon = { Icon(Icons.Default.Phone, "Phone") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(LocaleManager.getString("password", language)) },
                    leadingIcon = { Icon(Icons.Default.Lock, "Pass") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth().padding(bottom = if (!isLoginMode) 12.dp else 0.dp),
                    singleLine = true
                )

                if (!isLoginMode) {
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text(LocaleManager.getString("confirm_password", language)) },
                        leadingIcon = { Icon(Icons.Default.LockReset, "Pass Check") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Action Buttons
        Button(
            onClick = {
                if (isLoginMode) {
                    viewModel.loginPassenger(phoneNumber, password)
                } else {
                    viewModel.registerPassenger(fullName, phoneNumber, password, confirmPassword)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = if (isLoginMode) LocaleManager.getString("login_button", language) 
                       else LocaleManager.getString("register_button", language),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(
            onClick = { 
                isLoginMode = !isLoginMode 
                // Reset inputs
                fullName = ""
                phoneNumber = ""
                password = ""
                confirmPassword = ""
            }
        ) {
            Text(
                text = if (isLoginMode) LocaleManager.getString("no_account", language) 
                       else LocaleManager.getString("have_account", language),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ==========================================
// 3. PASSENGER HOME SCREEN WITH SIMULATED VECTOR CANVAS MAP
// ==========================================
@Composable
fun PassengerHomeScreen(viewModel: TaxiViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    val passenger by viewModel.currentPassenger.collectAsState()
    
    val pickup by viewModel.pickupQuery.collectAsState()
    val dropoff by viewModel.dropoffQuery.collectAsState()
    val isSearchingRoute by viewModel.isSearchingRoute.collectAsState()
    val distance by viewModel.estimatedDistance.collectAsState()
    val price by viewModel.estimatedPrice.collectAsState()
    
    val activeRide by viewModel.activePassengerRide.collectAsState()
    val rideHistory by viewModel.passengerHistory.collectAsState()

    var showHistoryDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    
    // Star Rating dialog states
    var showReviewDialog by remember { mutableStateOf(false) }
    var ratingChosen by remember { mutableStateOf(5) }
    var reviewComment by remember { mutableStateOf("") }
    
    // Completed state triggers review prompt automatically
    val completedRides = rideHistory.filter { it.status == "completed" }
    var lastCompletedRideId by remember { mutableStateOf<Int?>(null) }
    
    LaunchedEffect(rideHistory) {
        if (completedRides.isNotEmpty()) {
            val mostRecent = completedRides.first()
            if (lastCompletedRideId == null) {
                // Initialize first time
                lastCompletedRideId = mostRecent.id
            } else if (lastCompletedRideId != mostRecent.id) {
                // If a new Completed ride appears, prompt review
                lastCompletedRideId = mostRecent.id
                showReviewDialog = true
            }
        }
    }

    // Animation ticker to simulate GPS car crawling along the route
    val transition = rememberInfiniteTransition(label = "car_animation")
    val progressAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Quick Dashboard Menu Tabs at the top of passenger panel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${passenger?.fullName}",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Row {
                TextButton(onClick = { showHistoryDialog = true }) {
                    Icon(Icons.AutoMirrored.Filled.List, "history", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(LocaleManager.getString("history", language), fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = { showProfileDialog = true }) {
                    Icon(Icons.Default.AccountCircle, "Profile", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(LocaleManager.getString("profile", language), fontSize = 12.sp)
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            // --- SIMULATED VECTOR CANVAS ROADMAP DISPLAY ---
            // Re-renders roads, pickup coordinate (0.2, 0.7), dropoff (0.8, 0.3)
            val pathPoints = remember(pickup, dropoff) {
                if (pickup.isNotBlank() && dropoff.isNotBlank()) {
                    listOf(
                        SimulatedCoord(180f, 650f),
                        SimulatedCoord(280f, 480f),
                        SimulatedCoord(480f, 480f),
                        SimulatedCoord(620f, 250f),
                        SimulatedCoord(820f, 150f)
                    )
                } else {
                    emptyList()
                }
            }

            val isDark = isSystemInDarkTheme()
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (isDark) Color(0xFF13151D) else Color(0xFFE5E9F0))
            ) {
                val width = size.width
                val height = size.height

                // Draw some grid roads background representing city scenery
                val roadDashes = PathEffect.dashPathEffect(floatArrayOf(15f, 20f), 0f)
                val roadBrush = if (isDark) Color(0xFF2C3242) else Color(0xFFD2D7E4)
                
                // Drawing horizontal grids
                for (i in 1..4) {
                    val hGrad = height * 0.2f * i
                    drawLine(color = roadBrush, start = Offset(0f, hGrad), end = Offset(width, hGrad), strokeWidth = 32f)
                    drawLine(color = Color.White.copy(alpha = 0.15f), start = Offset(0f, hGrad), end = Offset(width, hGrad), strokeWidth = 2f, pathEffect = roadDashes)
                }
                // Vertical grids
                for (i in 1..4) {
                    val wGrad = width * 0.2f * i
                    drawLine(color = roadBrush, start = Offset(wGrad, 0f), end = Offset(wGrad, height), strokeWidth = 32f)
                    drawLine(color = Color.White.copy(alpha = 0.15f), start = Offset(wGrad, 0f), end = Offset(wGrad, height), strokeWidth = 2f, pathEffect = roadDashes)
                }

                // If pickup & destinaton selected, render route line
                if (pathPoints.isNotEmpty()) {
                    // Start of road: Anchor indices
                    for (i in 0 until pathPoints.size - 1) {
                        val first = pathPoints[i]
                        val sec = pathPoints[i + 1]
                        
                        // Drawn road line representing booking paths
                        drawLine(
                            color = AccentAmber.copy(alpha = 0.8f),
                            start = Offset(first.x, first.y),
                            end = Offset(sec.x, sec.y),
                            strokeWidth = 14f
                        )
                        drawLine(
                            color = Color.White,
                            start = Offset(first.x, first.y),
                            end = Offset(sec.x, sec.y),
                            strokeWidth = 2f,
                            pathEffect = roadDashes
                        )
                    }

                    // Crawling car icon simulation coordinates
                    if (pathPoints.size >= 2) {
                        val numSegments = pathPoints.size - 1
                        val totalProg = progressAnim * numSegments
                        val curSegmentIndex = totalProg.toInt().coerceIn(0, numSegments - 1)
                        val segmentProg = totalProg - curSegmentIndex

                        val pt1 = pathPoints[curSegmentIndex]
                        val pt2 = pathPoints[curSegmentIndex + 1]

                        val carX = pt1.x + (pt2.x - pt1.x) * segmentProg
                        val carY = pt1.y + (pt2.y - pt1.y) * segmentProg

                        drawCircle(
                            color = Color.Black,
                            radius = 16f,
                            center = Offset(carX, carY)
                        )
                        drawCircle(
                            color = AccentAmber,
                            radius = 12f,
                            center = Offset(carX, carY)
                        )
                    }

                    // Start/End Points marker dots
                    val pickupPt = pathPoints.first()
                    drawCircle(Color(0xFF2ED573), radius = 22f, center = Offset(pickupPt.x, pickupPt.y))
                    drawCircle(Color.White, radius = 8f, center = Offset(pickupPt.x, pickupPt.y))

                    val dropoffPt = pathPoints.last()
                    drawCircle(Color(0xFFFF4757), radius = 22f, center = Offset(dropoffPt.x, dropoffPt.y))
                    drawCircle(Color.White, radius = 8f, center = Offset(dropoffPt.x, dropoffPt.y))
                } else {
                    // Default stationary car markers representing simulated unoccupied idle cars in surrounding
                    drawCircle(AccentAmber.copy(0.4f), radius = 24f, center = Offset(width * 0.3f, height * 0.4f))
                    drawCircle(AccentAmber, radius = 8f, center = Offset(width * 0.3f, height * 0.4f))

                    drawCircle(AccentAmber.copy(0.4f), radius = 24f, center = Offset(width * 0.7f, height * 0.6f))
                    drawCircle(AccentAmber, radius = 8f, center = Offset(width * 0.7f, height * 0.6f))
                }
            }

            // Animated Overlay indicators representing pickup markers or drivers
            if (pickup.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp),
                    tonalElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Navigation, "Route", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (distance > 0) "${LocaleManager.getString("distance", language)}: $distance км" else "Маршрут жоспарлануда...",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }

        // --- LOWER TAXI PANEL CONTROL BOARD ---
        Surface(
            tonalElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                if (activeRide == null) {
                    // Booking Search Mode
                    Text(
                        text = LocaleManager.getString("select_pickup", language),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    OutlinedTextField(
                        value = pickup,
                        onValueChange = { 
                            viewModel.pickupQuery.value = it
                            viewModel.calculateEstimatedRide()
                        },
                        placeholder = { Text(LocaleManager.getString("pickup_placeholder", language)) },
                        leadingIcon = { Icon(Icons.Default.MyLocation, "Pickup", tint = SoftGreen) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        singleLine = true
                    )

                    Text(
                        text = LocaleManager.getString("select_dropoff", language),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    OutlinedTextField(
                        value = dropoff,
                        onValueChange = { 
                            viewModel.dropoffQuery.value = it
                            viewModel.calculateEstimatedRide()
                        },
                        placeholder = { Text(LocaleManager.getString("dropoff_placeholder", language)) },
                        leadingIcon = { Icon(Icons.Default.PinDrop, "Dropoff", tint = SoftRed) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        singleLine = true
                    )

                    if (isSearchingRoute) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp))
                    } else if (pickup.isNotBlank() && dropoff.isNotBlank() && price > 0) {
                        // Display Estimated Price Details
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = LocaleManager.getString("estimated_price", language),
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                )
                                Text(
                                    text = "${price.toInt()} ₸",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.requestTaxi() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.LocalTaxi, "Taxi")
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                LocaleManager.getString("call_taxi", language),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                } else {
                    // Active order details block
                    Text(
                        text = if (language == Language.Kazakh) "Тапсырыс күйі" else "Статус заказа",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                    
                    val statusText = when (activeRide?.status) {
                        "pending" -> LocaleManager.getString("searching_driver", language)
                        "accepted" -> LocaleManager.getString("driver_accepted", language)
                        "arrived" -> LocaleManager.getString("driver_arrived", language)
                        "started" -> LocaleManager.getString("trip_started", language)
                        else -> activeRide?.status ?: ""
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = statusText,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 3.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "${activeRide?.fromAddress} → ${activeRide?.toAddress}",
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${activeRide?.priceTenge?.toInt()} ₸",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    if (activeRide?.driverId != null) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(0.3f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Person, "Driver", tint = MaterialTheme.colorScheme.onPrimary)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = activeRide?.driverName ?: "",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = activeRide?.driverCarInfo ?: "",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { viewModel.cancelRide(activeRide!!) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = LocaleManager.getString("cancel_ride", language),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // --- DIALOG: TRIP HISTORY LIST SHEET ---
    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = { Text(LocaleManager.getString("history", language), fontWeight = FontWeight.Bold) },
            text = {
                Box(modifier = Modifier.sizeIn(maxHeight = 350.dp)) {
                    if (rideHistory.isEmpty()) {
                        Text(
                            text = LocaleManager.getString("history_empty", language),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    } else {
                        LazyColumn {
                            items(rideHistory) { ride ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = ride.status.uppercase(),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (ride.status == "completed") SoftGreen else SoftRed
                                            )
                                            Text(
                                                text = "${ride.priceTenge.toInt()} ₸",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = "${ride.fromAddress} → ${ride.toAddress}", fontSize = 13.sp)
                                        if (ride.driverName != null) {
                                            Text(
                                                text = "Driver: ${ride.driverName}",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onBackground.copy(0.6f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHistoryDialog = false }) {
                    Text("OK")
                }
            }
        )
    }

    // --- DIALOG: PROFILE TAB ---
    if (showProfileDialog) {
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text(LocaleManager.getString("profile", language), fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AccountCircle, "Profile", modifier = Modifier.size(52.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = passenger?.fullName ?: "", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(text = passenger?.phoneNumber ?: "", fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground.copy(0.6f))
                        }
                    }
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(text = "Аккаунт: Жолаушы (Passenger)", fontSize = 13.sp)
                    Text(text = "Қосымша нұсқасы: 1.0 (PRO)", fontSize = 13.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showProfileDialog = false }) {
                    Text("Жабу (Закрыть)")
                }
            }
        )
    }

    // --- DIALOG: AUTOMATIC RATING AND REVIEWS PANEL ---
    if (showReviewDialog) {
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = { Text(LocaleManager.getString("rating_title", language), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        LocaleManager.getString("add_review", language),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // 1 to 5 Stars selectors
                    Row(
                        modifier = Modifier.padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        for (star in 1..5) {
                            IconButton(onClick = { ratingChosen = star }) {
                                Icon(
                                    imageVector = if (star <= ratingChosen) Icons.Default.Star else Icons.Outlined.StarOutline,
                                    contentDescription = "Star $star",
                                    tint = AccentAmber,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = reviewComment,
                        onValueChange = { reviewComment = it },
                        placeholder = { Text(LocaleManager.getString("review_placeholder", language)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp),
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        lastCompletedRideId?.let { rideId ->
                            viewModel.submitTripReview(rideId, ratingChosen, reviewComment)
                        }
                        showReviewDialog = false
                        reviewComment = ""
                    }
                ) {
                    Text(LocaleManager.getString("submit_review", language))
                }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) {
                    Text("Өткізіп жіберу (Пропустить)")
                }
            }
        )
    }
}

// ==========================================
// 4. DRIVER REGISTRATION FLOW (PERSONAL, DOCUMENTS, VEHICLE)
// ==========================================
@Composable
fun DriverAuthScreen(viewModel: TaxiViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    val errorMsg by viewModel.authError.collectAsState()

    var isLoginMode by remember { mutableStateOf(false) }

    // Stepper Registration State
    var fullName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var emailAddress by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Simulated documents checklist
    var hasUploadedIdFront by remember { mutableStateOf(false) }
    var hasUploadedIdBack by remember { mutableStateOf(false) }
    var hasUploadedDriverLicense by remember { mutableStateOf(false) }
    var hasUploadedSelfie by remember { mutableStateOf(false) }

    // Vehicle values
    var carBrand by remember { mutableStateOf("") }
    var carModel by remember { mutableStateOf("") }
    var carPlate by remember { mutableStateOf("") }
    var carColor by remember { mutableStateOf("") }
    var hasUploadedCarPhoto by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (isLoginMode) LocaleManager.getString("login_button", language) + " (Жүргізуші)"
                   else LocaleManager.getString("driver_entrance", language),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text(
            text = if (isLoginMode) "Жүргізуші кабинетіне кіру" else "Жұмыс бастау үшін құжаттарды жүктеңіз",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Error card
        if (errorMsg != null) {
            val displayErr = when (errorMsg) {
                "error_fields_empty" -> LocaleManager.getString("error_fields_empty", language)
                "error_wrong_login" -> LocaleManager.getString("error_wrong_login", language)
                "driver_rejected_msg" -> LocaleManager.getString("driver_rejected_msg", language)
                else -> errorMsg ?: ""
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Text(
                    text = displayErr,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp),
                    fontSize = 14.sp,
                )
            }
        }

        if (isLoginMode) {
            // Driver Login Core Form
            Card(
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        label = { Text(LocaleManager.getString("phone_number", language)) },
                        leadingIcon = { Icon(Icons.Default.Phone, "Phone") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(LocaleManager.getString("password", language)) },
                        leadingIcon = { Icon(Icons.Default.Lock, "Pass") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            // driver registration flow
            // 1. PERSONAL DETAILS
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = LocaleManager.getString("personal_info", language),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text(LocaleManager.getString("full_name", language)) },
                        leadingIcon = { Icon(Icons.Default.Person, "Name") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        label = { Text(LocaleManager.getString("phone_number", language)) },
                        leadingIcon = { Icon(Icons.Default.Phone, "Phone") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = emailAddress,
                        onValueChange = { emailAddress = it },
                        label = { Text(LocaleManager.getString("email", language)) },
                        leadingIcon = { Icon(Icons.Default.Email, "Email") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(LocaleManager.getString("password", language)) },
                        leadingIcon = { Icon(Icons.Default.Lock, "Pass") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            // 2. DOCUMENT UPLOADER ATTACHERS
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = LocaleManager.getString("documents_info", language),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    DocumentUploadTile(
                        label = LocaleManager.getString("upload_id_front", language),
                        isUploaded = hasUploadedIdFront,
                        onUploadClick = { hasUploadedIdFront = !hasUploadedIdFront }
                    )

                    DocumentUploadTile(
                        label = LocaleManager.getString("upload_id_back", language),
                        isUploaded = hasUploadedIdBack,
                        onUploadClick = { hasUploadedIdBack = !hasUploadedIdBack }
                    )

                    DocumentUploadTile(
                        label = LocaleManager.getString("upload_driver_license", language),
                        isUploaded = hasUploadedDriverLicense,
                        onUploadClick = { hasUploadedDriverLicense = !hasUploadedDriverLicense }
                    )

                    DocumentUploadTile(
                        label = LocaleManager.getString("upload_selfie", language),
                        isUploaded = hasUploadedSelfie,
                        onUploadClick = { hasUploadedSelfie = !hasUploadedSelfie }
                    )
                }
            }

            // 3. VEHICLE DETAILS
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = LocaleManager.getString("vehicle_info", language),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    OutlinedTextField(
                        value = carBrand,
                        onValueChange = { carBrand = it },
                        label = { Text(LocaleManager.getString("car_brand", language)) },
                        leadingIcon = { Icon(Icons.Default.DirectionsCar, "CarBrand") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = carModel,
                        onValueChange = { carModel = it },
                        label = { Text(LocaleManager.getString("car_model", language)) },
                        leadingIcon = { Icon(Icons.Default.LogoDev, "CarModel") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = carPlate,
                        onValueChange = { carPlate = it },
                        label = { Text(LocaleManager.getString("car_plate", language)) },
                        leadingIcon = { Icon(Icons.Default.CreditCard, "CarPlate") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = carColor,
                        onValueChange = { carColor = it },
                        label = { Text(LocaleManager.getString("car_color", language)) },
                        leadingIcon = { Icon(Icons.Default.Palette, "CarColor") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        singleLine = true
                    )

                    DocumentUploadTile(
                        label = LocaleManager.getString("upload_car_photo", language),
                        isUploaded = hasUploadedCarPhoto,
                        onUploadClick = { hasUploadedCarPhoto = !hasUploadedCarPhoto }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Main execution triggers
        Button(
            onClick = {
                if (isLoginMode) {
                    viewModel.loginDriver(phoneNumber, password)
                } else {
                    viewModel.registerDriver(
                        fullName = fullName,
                        phone = phoneNumber,
                        email = emailAddress,
                        pass = password,
                        idFront = if (hasUploadedIdFront) "id_front.jpg" else "",
                        idBack = if (hasUploadedIdBack) "id_back.jpg" else "",
                        dLicense = if (hasUploadedDriverLicense) "driver_license.jpg" else "",
                        selfie = if (hasUploadedSelfie) "selfie.jpg" else "",
                        brand = carBrand,
                        model = carModel,
                        plate = carPlate,
                        color = carColor,
                        carPhoto = if (hasUploadedCarPhoto) "car.jpg" else ""
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = if (isLoginMode) LocaleManager.getString("login_button", language)
                       else LocaleManager.getString("register_button", language),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(
            onClick = {
                isLoginMode = !isLoginMode
                phoneNumber = ""
                password = ""
            }
        ) {
            Text(
                LocaleManager.getString(if (isLoginMode) "no_account" else "have_account", language),
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
fun DocumentUploadTile(label: String, isUploaded: Boolean, onUploadClick: () -> Unit) {
    Card(
        onClick = onUploadClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUploaded) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp, 
            if (isUploaded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isUploaded) Icons.Default.CheckCircle else Icons.Default.CloudUpload,
                    contentDescription = "Upload status",
                    tint = if (isUploaded) SoftGreen else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.fillMaxWidth(0.8f)
                )
            }
            Text(
                text = if (isUploaded) "OK" else "ADD",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (isUploaded) SoftGreen else MaterialTheme.colorScheme.primary
            )
        }
    }
}

// ==========================================
// 5. DRIVER PENDING APPROVAL LOCK SCREEN
// ==========================================
@Composable
fun DriverPendingApprovalScreen(viewModel: TaxiViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    val driver by viewModel.currentDriver.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.HourglassEmpty,
                contentDescription = "Hourglass pending",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(52.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = LocaleManager.getString("driver_pending_title", language),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = LocaleManager.getString("driver_pending_msg", language),
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(40.dp))

        // In-app bypass quick guidance panel or simulate approve directly
        Card(
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(0.3f)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "ТЕСТ КӨМЕКШІСІ (СИМУЛЯТОР)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (language == Language.Kazakh) {
                        "Осы жүргізушіні бірден мақұлдау үшін ТӨМЕНГІ БАТЫРМАНЫ басыңыз немесе жоғары оң жақ бұрыштағы әкімші (🛡️) панелін ашыңыз."
                    } else {
                        "Чтобы одобрить этого водителя моментально, нажмите КНОПКУ НИЖЕ или откройте панель администратора (🛡️) в правом верхнем углу."
                    },
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        driver?.let {
                            viewModel.setDriverStatus(it.id, "approved")
                        }
                    }
                ) {
                    Text(LocaleManager.getString("approve", language))
                }
            }
        }
    }
}

// ==========================================
// 6. DRIVER WORK ENGINE WITH ONLINE/OFFLINE CHANNELS
// ==========================================
@Composable
fun DriverHomeScreen(viewModel: TaxiViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    val driver by viewModel.currentDriver.collectAsState()
    val isOnline by viewModel.isDriverOnline.collectAsState()
    
    val availableRides by viewModel.availableActiveRides.collectAsState()
    val activeRide by viewModel.activeDriverRide.collectAsState()
    val driveHistory by viewModel.driverHistory.collectAsState()

    var showHistoryDialog by remember { mutableStateOf(false) }

    // Calculate daily earnings and complete totals
    val completedRides = driveHistory.filter { it.status == "completed" }
    val todayTotalIncome = completedRides.sumOf { it.priceTenge }

    Column(modifier = Modifier.fillMaxSize()) {
        // Driver header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = driver?.fullName ?: "",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "${driver?.carColor} ${driver?.carBrand} ${driver?.carModel} (${driver?.licensePlate})",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }

            TextButton(
                onClick = { showHistoryDialog = true },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.AutoMirrored.Filled.List, "history")
                Spacer(modifier = Modifier.width(4.dp))
                Text(LocaleManager.getString("history", language), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Online / Offline glowing toggler
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isOnline) SoftGreen.copy(0.12f) else MaterialTheme.colorScheme.surfaceVariant
            ),
            border = BorderStroke(1.dp, if (isOnline) SoftGreen else MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isOnline) LocaleManager.getString("online", language) else LocaleManager.getString("offline", language),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = if (isOnline) SoftGreen else MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (isOnline) "Жаңа тапсырыстар қабылдауға дайынсыз" else "Тапсырыс алу үшін желіге қосылыңыз",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }

                Switch(
                    checked = isOnline,
                    onCheckedChange = { viewModel.isDriverOnline.value = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = SoftGreen)
                )
            }
        }

        // Statistics Overview Board
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = LocaleManager.getString("daily_earnings", language), fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(0.6f))
                    Text(text = "${todayTotalIncome.toInt()} ₸", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SoftGreen)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = if (language == Language.Kazakh) "Сапарлар саны" else "Поездки", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(0.6f))
                    Text(text = "${completedRides.size}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Divider(modifier = Modifier.padding(16.dp))

        // Main orders viewport list
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (activeRide == null) {
                if (!isOnline) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (language == Language.Kazakh) "Қызметті бастау үшін желіге қосылыңыз!" else "Включите онлайн статус для работы!",
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center
                        )
                    }
                } else if (availableRides.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.HourglassEmpty, "Wait", modifier = Modifier.size(48.dp), tint = AccentAmber)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = LocaleManager.getString("no_orders", language),
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    // List available pending orders
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            text = LocaleManager.getString("incoming_orders", language) + " (${availableRides.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        LazyColumn {
                            items(availableRides) { ride ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(0.4f)),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(0.1f))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Person, "Passenger", tint = MaterialTheme.colorScheme.primary)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(text = ride.passengerName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            }
                                            Text(
                                                text = "${ride.priceTenge.toInt()} ₸",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = SoftGreen
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(text = "${ride.fromAddress} → ${ride.toAddress}", fontSize = 13.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${LocaleManager.getString("distance", language)}: ${ride.distanceKm} км",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Button(
                                            onClick = { viewModel.acceptRide(ride) },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                        ) {
                                            Icon(Icons.Default.Check, "Accept")
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(LocaleManager.getString("accept_order", language), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Active trip steering board
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (language == Language.Kazakh) "ТАПСЫРЫС СӘТТІ ҚАБЫЛДАНДЫ" else "АКТИВНЫЙ ЗАКАЗ ПРИНЯТ",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = activeRide?.passengerName ?: "", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text(text = activeRide?.passengerPhone ?: "", fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                            }

                            Text(
                                text = "${activeRide?.priceTenge?.toInt()} ₸",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftGreen
                            )
                        }

                        Divider()

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Маршрут: ${activeRide?.fromAddress} → ${activeRide?.toAddress}", fontSize = 13.sp)

                        Spacer(modifier = Modifier.height(16.dp))

                        val stateText = when (activeRide?.status) {
                            "accepted" -> "Жолаушыға бара жатырсыз"
                            "arrived" -> "Жолаушыны күтудесіз"
                            "started" -> "Сапар үстінде"
                            else -> ""
                        }
                        if (stateText.isNotEmpty()) {
                            Text(text = "Күйі: $stateText", color = MaterialTheme.colorScheme.primary, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                        }

                        // Stepper driving controls
                        when (activeRide?.status) {
                            "accepted" -> {
                                Button(
                                    onClick = { viewModel.arrivedAtPickup(activeRide!!) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(Icons.Default.PinDrop, "Arrived")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (language == Language.Kazakh) "Клиентке келдім" else "Прибыл на место", fontWeight = FontWeight.Bold)
                                }
                            }
                            "arrived" -> {
                                Button(
                                    onClick = { viewModel.startRide(activeRide!!) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = SoftGreen)
                                ) {
                                    Icon(Icons.Default.PlayArrow, "Start")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(LocaleManager.getString("start_trip", language), fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                            "started" -> {
                                Button(
                                    onClick = { viewModel.completeRide(activeRide!!) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(Icons.Default.DoneAll, "Complete")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(LocaleManager.getString("complete_trip", language), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIALOG: DRIVER'S TRIP HISTORY ---
    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = { Text(LocaleManager.getString("history", language), fontWeight = FontWeight.Bold) },
            text = {
                Box(modifier = Modifier.sizeIn(maxHeight = 350.dp)) {
                    if (driveHistory.isEmpty()) {
                        Text(
                            text = LocaleManager.getString("history_empty", language),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    } else {
                        LazyColumn {
                            items(driveHistory) { ride ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = ride.status.uppercase(),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (ride.status == "completed") SoftGreen else SoftRed
                                            )
                                            Text(
                                                text = "${ride.priceTenge.toInt()} ₸",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = "${ride.fromAddress} → ${ride.toAddress}", fontSize = 13.sp)
                                        Text(
                                            text = "Passenger: ${ride.passengerName}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onBackground.copy(0.6f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHistoryDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}

// ==========================================
// 7. SIMULATED ADMIN PANEL COMPONENT
// ==========================================
@Composable
fun AdminPanelScreen(viewModel: TaxiViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    val drivers by viewModel.allDriversList.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.VerifiedUser, "Admin", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = LocaleManager.getString("admin_bar", language),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Text(
            text = LocaleManager.getString("admin_desc", language),
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Divider()

        Spacer(modifier = Modifier.height(12.dp))

        if (drivers.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = LocaleManager.getString("admin_no_drivers", language),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(drivers) { dr ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        border = BorderStroke(
                            1.dp, 
                            when (dr.approvalStatus) {
                                "approved" -> SoftGreen.copy(0.6f)
                                "rejected" -> SoftRed.copy(0.6f)
                                else -> MaterialTheme.colorScheme.primary.copy(0.6f)
                            }
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Driver basic details
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = dr.fullName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = when (dr.approvalStatus) {
                                            "approved" -> SoftGreen.copy(0.12f)
                                            "rejected" -> SoftRed.copy(0.12f)
                                            else -> MaterialTheme.colorScheme.primary.copy(0.12f)
                                        }
                                    )
                                ) {
                                    Text(
                                        text = dr.approvalStatus.uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = when (dr.approvalStatus) {
                                            "approved" -> SoftGreen
                                            "rejected" -> SoftRed
                                            else -> MaterialTheme.colorScheme.primary
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Tel: ${dr.phoneNumber} | Email: ${dr.email}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(0.6f))
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(8.dp))

                            // Vehicle values
                            Text(text = "Көлік: ${dr.carColor} ${dr.carBrand} ${dr.carModel}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(text = "Мемлекеттік нөмір: ${dr.licensePlate}", fontSize = 13.sp)

                            Spacer(modifier = Modifier.height(10.dp))
                            
                            // Docs Checklist indicator
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                DocCheckBadge(label = "ID Front", isUploaded = dr.idCardFront.isNotEmpty())
                                DocCheckBadge(label = "ID Back", isUploaded = dr.idCardBack.isNotEmpty())
                                DocCheckBadge(label = "License", isUploaded = dr.driverLicense.isNotEmpty())
                                DocCheckBadge(label = "Selfie", isUploaded = dr.selfiePhoto.isNotEmpty())
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.setDriverStatus(dr.id, "approved") },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = SoftGreen),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("ОДОБРИТЬ", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }

                                Button(
                                    onClick = { viewModel.setDriverStatus(dr.id, "rejected") },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = SoftRed),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("ОТКЛОНИТЬ", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun DocCheckBadge(label: String, isUploaded: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (isUploaded) Icons.Default.CheckCircle else Icons.Default.Cancel,
            contentDescription = null,
            tint = if (isUploaded) SoftGreen else SoftRed,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
    }
}
