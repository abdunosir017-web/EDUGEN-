package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.database.*
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date

class MainActivity : ComponentActivity() {
    private val viewModel: EdCoinViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainScreen(viewModel)
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: EdCoinViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Handle incoming custom toast notifications
    LaunchedEffect(toastMessage) {
        toastMessage?.let { (msg, type) ->
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
            viewModel.clearToast()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (currentUser == null) {
            LoginScreen(viewModel)
        } else {
            AppNavigationContainer(viewModel, currentUser!!)
        }

        // Custom bottom-anchored beautiful snackbar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp)
        ) { snackbarData ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = EduNavy,
                    contentColor = EduWhite
                ),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Notification",
                        tint = EduOrangeB,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = snackbarData.visuals.message,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = EduWhite
                        )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(viewModel: EdCoinViewModel) {
    val loginError by viewModel.loginError.collectAsStateWithLifecycle()

    var selectedRole by remember { mutableStateOf("student") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(EduNavy, EduBlue)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Decorative background patterns
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFFF8C00).copy(alpha = 0.12f), Color.Transparent),
                        radius = 1200f
                    )
                )
        )

        Card(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(0.92f)
                .padding(vertical = 24.dp)
                .testTag("login_card"),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = EduWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 24.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    // Header logo
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(EduSky, EduOrange)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🎓",
                            fontSize = 36.sp,
                            modifier = Modifier.testTag("logo_emoji")
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "EDUGEN · Ed-Coin",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = EduText
                        )
                    )

                    Text(
                        text = "Maktab iqtisodiy platformasi",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            color = EduMuted
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }

                item {
                    // Role selectors
                    Text(
                        text = "Tizimdagi rolingiz:",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = EduText
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp),
                        horizontalArrangement = BoxArrangement(8.dp)
                    ) {
                        val roles = listOf(
                            Triple("student", "🎒", "O'quvchi"),
                            Triple("teacher", "👩‍🏫", "O'qituvchi"),
                            Triple("parent", "👨‍👩‍👧", "Ota-ona"),
                            Triple("admin", "🛡️", "Admin")
                        )

                        roles.forEach { (roleCode, emoji, label) ->
                            val isSelected = selectedRole == roleCode
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedRole = roleCode }
                                    .testTag("role_${roleCode}"),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) EduSkyLight else EduOffWhite
                                ),
                                border = if (isSelected) {
                                    androidx.compose.foundation.BorderStroke(2.dp, EduBlue)
                                } else {
                                    androidx.compose.foundation.BorderStroke(1.dp, EduBorder)
                                }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(text = emoji, fontSize = 20.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) EduBlue else EduText,
                                            fontSize = 9.sp
                                        ),
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    // Inputs
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Login") },
                        placeholder = { Text("Foydalanuvchi nomi") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("username_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EduSky,
                            unfocusedBorderColor = EduBorder
                        )
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Parol") },
                        placeholder = { Text("Parolingiz") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .testTag("password_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EduSky,
                            unfocusedBorderColor = EduBorder
                        )
                    )

                    if (loginError != null) {
                        Surface(
                            color = EduRedLight,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                        ) {
                            Text(
                                text = loginError!!,
                                color = EduRed,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.login(username, password, selectedRole) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("login_submit"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EduNavy)
                    ) {
                        Text(
                            text = "Kirish \u2192",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = EduWhite
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    Divider(color = EduBorder)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Tezkor kirish (demo)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = EduMuted
                        ),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Demo buttons flow layout
                    val scrollState = rememberScrollState()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(scrollState)
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val demos = listOf(
                            Triple("azizbek", "student1", "student"),
                            Triple("malika", "student2", "student"),
                            Triple("karimov", "pass1", "teacher"),
                            Triple("yusupova", "pass2", "teacher"),
                            Triple("aliyev_ota", "parent1", "parent"),
                            Triple("yusupov_ona", "parent2", "parent"),
                            Triple("abdunosirabdulazizov", "12345678", "admin")
                        )

                        demos.forEach { (u, p, r) ->
                            val emo = when (r) {
                                "student" -> "🎒"
                                "teacher" -> "👩‍🏫"
                                "parent" -> "👨‍👩‍👧"
                                else -> "🛡️"
                            }
                            SuggestionChip(
                                onClick = {
                                    username = u
                                    password = p
                                    selectedRole = r
                                    viewModel.login(u, p, r)
                                },
                                label = {
                                    Text(
                                        text = "$emo ${u.replace("_", " ").replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = EduText
                                        )
                                    )
                                },
                                shape = RoundedCornerShape(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppNavigationContainer(viewModel: EdCoinViewModel, user: UserEntity) {
    val currentPanel by viewModel.currentPanel.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBarSection(viewModel, user)
        },
        bottomBar = {
            BottomBarSection(viewModel, user)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(EduOffWhite)
        ) {
            when (user.role) {
                "student" -> StudentPanel(viewModel, user, currentPanel)
                "teacher" -> TeacherPanel(viewModel, user, currentPanel)
                "parent" -> ParentPanel(viewModel, user, currentPanel)
                "admin" -> AdminPanel(viewModel, user, currentPanel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarSection(viewModel: EdCoinViewModel, user: UserEntity) {
    CenterAlignedTopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(EduOrangeB)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "EDUGEN · Ed-Coin",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = EduWhite
                    )
                )
            }
        },
        actions = {
            IconButton(
                onClick = { viewModel.logout() },
                modifier = Modifier.testTag("logout_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Chiqish",
                    tint = EduWhite
                )
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = EduNavy
        )
    )
}

@Composable
fun BottomBarSection(viewModel: EdCoinViewModel, user: UserEntity) {
    val currentPanel by viewModel.currentPanel.collectAsStateWithLifecycle()

    val tabs = when (user.role) {
        "student" -> listOf(
            Triple("home", Icons.Default.Home, "Bosh sahifa"),
            Triple("wallet", Icons.Default.Wallet, "Hamyon"),
            Triple("auction", Icons.Default.Gavel, "Auktsion"),
            Triple("library", Icons.Default.Book, "Kutubxona")
        )
        "teacher" -> listOf(
            Triple("home", Icons.Default.Dashboard, "Panel"),
            Triple("history", Icons.Default.History, "Tarix")
        )
        "parent" -> listOf(
            Triple("home", Icons.Default.ChildCare, "Farzandim"),
            Triple("history", Icons.Default.History, "Tarix")
        )
        else -> listOf(
            Triple("home", Icons.Default.AdminPanelSettings, "Nazorat"),
            Triple("auction", Icons.Default.Gavel, "Auktsion")
        )
    }

    NavigationBar(
        containerColor = EduNavy,
        contentColor = EduWhite
    ) {
        tabs.forEach { (panel, icon, label) ->
            val isSelected = currentPanel == panel
            NavigationBarItem(
                selected = isSelected,
                onClick = { viewModel.switchPanel(panel) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) EduOrangeB else EduWhite.copy(alpha = 0.6f)
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) EduWhite else EduWhite.copy(alpha = 0.6f)
                        )
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = EduBlue
                )
            )
        }
    }
}

// ---------------- STUDENT PANEL ----------------
@Composable
fun StudentPanel(viewModel: EdCoinViewModel, user: UserEntity, currentPanel: String) {
    val usersList by viewModel.users.collectAsStateWithLifecycle()
    val transactionsList by viewModel.transactions.collectAsStateWithLifecycle()
    val auctionsList by viewModel.auctions.collectAsStateWithLifecycle()
    val booksList by viewModel.books.collectAsStateWithLifecycle()
    val myTxns by viewModel.getMyTransactions().collectAsStateWithLifecycle(initialValue = emptyList())
    val myOwnedBooks by viewModel.getMyOwnedBooks().collectAsStateWithLifecycle(initialValue = emptyList())

    // Update VM local user state
    LaunchedEffect(usersList) {
        viewModel.refreshCurrentUser()
    }

    when (currentPanel) {
        "home" -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    // Welcome Greet Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = EduNavy),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "Xush kelibsiz, ${user.name}!",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = EduWhite
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Sinf: ${user.cls ?: "Noma'lum"} · Bugungi holatingiz",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = EduWhite.copy(alpha = 0.7f)
                                )
                            )
                        }
                    }
                }

                item {
                    // Stat grid
                    val studentsRank = usersList.filter { it.role == "student" }
                        .sortedByDescending { it.coins }
                    val myRankIndex = studentsRank.indexOfFirst { it.id == user.id } + 1

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = BoxArrangement(12.dp)
                    ) {
                        StatTile(
                            title = "Balans",
                            value = "${user.coins} EC",
                            subtitle = "Ed-Coin",
                            borderColor = EduSky,
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            title = "Reyting",
                            value = "#$myRankIndex",
                            subtitle = "sinfda",
                            borderColor = EduOrange,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = BoxArrangement(12.dp)
                    ) {
                        val freshLevel = when {
                            user.coins >= 500 -> "⭐ Usta"
                            user.coins >= 300 -> "🥈 Tajribali"
                            user.coins >= 150 -> "🥉 O'rta"
                            else -> "🌱 Yangi"
                        }

                        StatTile(
                            title = "Daraja",
                            value = freshLevel,
                            subtitle = "faollik",
                            borderColor = EduGreen,
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            title = "Tranzaksiyalar",
                            value = "${myTxns.size}",
                            subtitle = "jami",
                            borderColor = EduNavy,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    // Row for Classroom Leaderboard & Recent Txns
                    Text(
                        text = "🏆 Sinf Reytingi",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = EduText
                        ),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = EduWhite),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EduBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            val sortedStudents = usersList.filter { it.role == "student" }
                                .sortedByDescending { it.coins }

                            sortedStudents.forEachIndexed { index, student ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp)
                                        .background(
                                            if (student.id == user.id) EduSkyLight else Color.Transparent,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Black,
                                            color = when (index) {
                                                0 -> Color(0xFFF5C542)
                                                1 -> Color(0xFF9E9E9E)
                                                2 -> Color(0xFFA1612A)
                                                else -> EduMuted
                                            }
                                        ),
                                        modifier = Modifier.width(30.dp)
                                    )

                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color(android.graphics.Color.parseColor(student.colorHex))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = student.av,
                                            color = EduWhite,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = student.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = EduText
                                            )
                                        )
                                        Text(
                                            text = "${student.cls} · ${
                                                when {
                                                    student.coins >= 500 -> "⭐ Usta"
                                                    student.coins >= 300 -> "🥈 Tajribali"
                                                    student.coins >= 150 -> "🥉 O'rta"
                                                    else -> "🌱 Yangi"
                                                }
                                            }",
                                            style = MaterialTheme.typography.bodySmall.copy(color = EduMuted)
                                        )
                                    }

                                    Text(
                                        text = "${student.coins} EC",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Black,
                                            color = EduBlue
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        "wallet" -> {
            StudentWalletPanel(viewModel, user, myTxns, usersList)
        }

        "auction" -> {
            StudentAuctionPanel(viewModel, user, auctionsList)
        }

        "library" -> {
            StudentLibraryPanel(viewModel, user, booksList, myOwnedBooks)
        }
    }
}

@Composable
fun StudentWalletPanel(
    viewModel: EdCoinViewModel,
    user: UserEntity,
    myTxns: List<TransactionEntity>,
    usersList: List<UserEntity>
) {
    var showTransferDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var showDepositHistoryDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Hamyon",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = EduText
                        )
                    )
                    Text(
                        text = "Coin boshqaruvi",
                        style = MaterialTheme.typography.bodyMedium.copy(color = EduMuted)
                    )
                }

                Button(
                    onClick = { showTransferDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = EduBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = "Yuborish")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("⚡ O'tkazma", fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            // Wallet Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = EduNavy)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(EduNavy, EduBlue)
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Text(
                            text = "Joriy balans",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = EduWhite.copy(alpha = 0.7f),
                                letterSpacing = 1.5.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${user.coins} EC",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = EduWhite,
                                fontSize = 42.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Sinf: ${user.cls ?: "9-A"}",
                                color = EduWhite.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Reyting: #1", // Dynamic binding can be done
                                color = EduWhite.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item {
            // Quick Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = BoxArrangement(12.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showDepositHistoryDialog = true },
                    colors = CardDefaults.cardColors(containerColor = EduWhite),
                    border = androidx.compose.foundation.BorderStroke(1.dp, EduBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("📥", fontSize = 32.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Kirimlar", fontWeight = FontWeight.Bold, color = EduGreen)
                        Text("Coin tarixi", fontSize = 10.sp, color = EduMuted)
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showWithdrawDialog = true },
                    colors = CardDefaults.cardColors(containerColor = EduWhite),
                    border = androidx.compose.foundation.BorderStroke(1.dp, EduBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("📤", fontSize = 32.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Xarajat", fontWeight = FontWeight.Bold, color = EduRed)
                        Text("Coin sarflash", fontSize = 10.sp, color = EduMuted)
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showTransferDialog = true },
                    colors = CardDefaults.cardColors(containerColor = EduWhite),
                    border = androidx.compose.foundation.BorderStroke(1.dp, EduBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("⚡", fontSize = 32.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("O'tkazma", fontWeight = FontWeight.Bold, color = EduBlue)
                        Text("Tezkor yuborish", fontSize = 10.sp, color = EduMuted)
                    }
                }
            }
        }

        item {
            Text(
                text = "📜 To'liq tranzaksiyalar tarixi",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = EduText
                ),
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        items(myTxns) { txn ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = EduWhite),
                border = androidx.compose.foundation.BorderStroke(1.dp, EduBorder)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isDeposit = txn.toId == user.id
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isDeposit) EduGreenLight else EduRedLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isDeposit) "📥" else "📤",
                            fontSize = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = txn.note,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = EduText
                            )
                        )
                        Text(
                            text = "${txn.date} · ${if (isDeposit) "Kimdan: " + txn.fromName else "Kimga: " + txn.toName}",
                            style = MaterialTheme.typography.bodySmall.copy(color = EduMuted)
                        )
                    }

                    Text(
                        text = "${if (isDeposit) "+" else "-"}${txn.amt} EC",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = if (isDeposit) EduGreen else EduRed
                        )
                    )
                }
            }
        }
    }

    // Transfers Dialog
    if (showTransferDialog) {
        var selectedToUser by remember { mutableStateOf("") }
        var amountStr by remember { mutableStateOf("") }
        var noteStr by remember { mutableStateOf("") }

        val students = usersList.filter { it.role == "student" && it.id != user.id }

        Dialog(
            onDismissRequest = { showTransferDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .padding(24.dp)
                    .testTag("transfer_dialog"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = EduWhite)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "⚡ Real-time O'tkazma",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = EduText
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Kimga", style = MaterialTheme.typography.labelSmall, color = EduMuted)
                    var expandedDropdown by remember { mutableStateOf(false) }
                    val selectedUserObj = students.find { it.id == selectedToUser }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedDropdown = true }
                            .border(1.5.dp, EduBorder, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = selectedUserObj?.let { "${it.name} (${it.cls})" } ?: "O'quvchini tanlang",
                            color = if (selectedUserObj != null) EduText else EduMuted
                        )
                        DropdownMenu(
                            expanded = expandedDropdown,
                            onDismissRequest = { expandedDropdown = false }
                        ) {
                            students.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text("${s.name} (${s.cls})") },
                                    onClick = {
                                        selectedToUser = s.id
                                        expandedDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("Miqdor (EC)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = noteStr,
                        onValueChange = { noteStr = it },
                        label = { Text("Izoh (Sababi)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showTransferDialog = false }) {
                            Text("Bekor", color = EduMuted)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (selectedToUser.isNotEmpty() && amountStr.isNotEmpty()) {
                                    val amt = amountStr.toIntOrNull() ?: 0
                                    viewModel.doTransfer(selectedToUser, amt, noteStr)
                                    showTransferDialog = false
                                } else {
                                    viewModel.showToast("Ma'lumotlarni to'liq kiriting", "error")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EduBlue),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Yuborish \u2192", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Withdraw Dialog
    if (showWithdrawDialog) {
        var amountStr by remember { mutableStateOf("") }
        var reasonStr by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showWithdrawDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .testTag("withdraw_dialog"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = EduWhite)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "📤 Coin sarflash",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = EduText
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = reasonStr,
                        onValueChange = { reasonStr = it },
                        label = { Text("Mahsulot / Sabab (Majburiy)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("Miqdor (EC)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showWithdrawDialog = false }) {
                            Text("Bekor", color = EduMuted)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val amt = amountStr.toIntOrNull() ?: 0
                                viewModel.doWithdraw(amt, reasonStr)
                                showWithdrawDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EduRed),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Sarflash", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Deposit History Dialog
    if (showDepositHistoryDialog) {
        val deposits = myTxns.filter { it.toId == user.id }

        Dialog(onDismissRequest = { showDepositHistoryDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = EduWhite)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "📥 Qabul qilingan coinlar",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = EduText
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (deposits.isEmpty()) {
                        Text(
                            text = "Hali kirim tranzaksiyalari yo'q.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = EduMuted),
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .heightIn(max = 300.dp)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(deposits) { d ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(EduGreenLight, RoundedCornerShape(8.dp))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(d.note, fontWeight = FontWeight.Bold, color = EduText)
                                        Text("Kimdan: ${d.fromName} · ${d.date}", fontSize = 10.sp, color = EduMuted)
                                    }
                                    Text("+$d.amt EC", fontWeight = FontWeight.Black, color = EduGreen)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showDepositHistoryDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = EduNavy),
                        modifier = Modifier.align(Alignment.End),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Yopish", color = EduWhite)
                    }
                }
            }
        }
    }
}

@Composable
fun StudentAuctionPanel(viewModel: EdCoinViewModel, user: UserEntity, auctions: List<AuctionEntity>) {
    var activeBidLotId by remember { mutableStateOf<String?>(null) }
    var showBidDialog by remember { mutableStateOf(false) }
    var bidAmountStr by remember { mutableStateOf("") }

    val activeLot = auctions.find { it.id == activeBidLotId }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "🔨 Auktsion",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = EduText
                    )
                )
                Text(
                    text = "Ed-Coinlar orqali maktab mahsulotlariga taklif bering",
                    style = MaterialTheme.typography.bodyMedium.copy(color = EduMuted)
                )
            }
        }

        item {
            Surface(
                color = EduOrangeLight,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, EduOrange)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⏱", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Real vaqt almashuvi faol. Har soniyada vaqt kamayib boradi!",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = EduOrange
                        )
                    )
                }
            }
        }

        items(auctions) { lot ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auction_item_${lot.id}"),
                colors = CardDefaults.cardColors(containerColor = EduWhite),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, EduBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(EduOffWhite),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(lot.emoji, fontSize = 28.sp)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                lot.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = EduText)
                            )
                            Text(lot.desc, style = MaterialTheme.typography.bodySmall.copy(color = EduMuted))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = EduBorder)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Boshlang'ich: ${lot.startPrice} EC", fontSize = 11.sp, color = EduMuted)
                            Text(
                                "Eng yuqori taklif: ${lot.currentBid} EC",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = EduOrange
                                )
                            )
                            lot.highestBidderName?.let {
                                Text("Taklif berdi: $it", fontSize = 10.sp, color = EduGreen)
                            }
                        }

                        // Timer Badge
                        val hrs = lot.timerSeconds / 3600
                        val mins = (lot.timerSeconds % 3600) / 60
                        val secs = lot.timerSeconds % 60
                        val timerStr = if (lot.timerSeconds > 0) {
                            String.format("%02d:%02d:%02d", hrs, mins, secs)
                        } else {
                            "Tugadi"
                        }

                        Surface(
                            color = if (lot.timerSeconds > 0) EduRedLight else EduBorder,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "⏱ $timerStr",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (lot.timerSeconds > 0) EduRed else EduMuted
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    if (lot.timerSeconds > 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                activeBidLotId = lot.id
                                bidAmountStr = "${lot.currentBid + 1}"
                                showBidDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EduOrange),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("🔨 Taklif berish", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showBidDialog && activeLot != null) {
        Dialog(onDismissRequest = { showBidDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = EduWhite)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "🔨 ${activeLot.name}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = EduText
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = EduSkyLight,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Joriy eng yuqori taklif: ${activeLot.currentBid} EC. Siz kiritadigan taklif bundan yuqori bo'lishi lozim.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = EduBlue),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = bidAmountStr,
                        onValueChange = { bidAmountStr = it },
                        label = { Text("Sizning taklifingiz (EC)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showBidDialog = false }) {
                            Text("Bekor", color = EduMuted)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val bid = bidAmountStr.toIntOrNull() ?: 0
                                viewModel.bidInAuction(activeLot.id, bid)
                                showBidDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EduOrange),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Taklif berish", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudentLibraryPanel(
    viewModel: EdCoinViewModel,
    user: UserEntity,
    books: List<BookEntity>,
    ownedList: List<BookOwnershipEntity>
) {
    var activeReadBook by remember { mutableStateOf<BookEntity?>(null) }

    if (activeReadBook != null) {
        // Book Reader Screen
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(EduWhite)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EduNavy)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = { activeReadBook = null }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Orqaga", tint = EduWhite)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = activeReadBook!!.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = EduWhite),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = activeReadBook!!.author,
                            style = MaterialTheme.typography.bodySmall.copy(color = EduWhite.copy(alpha = 0.7f)),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Button(
                    onClick = { activeReadBook = null },
                    colors = ButtonDefaults.buttonColors(containerColor = EduOrange),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Yopish", fontWeight = FontWeight.Bold)
                }
            }

            // Reader Body
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    // Title inside reader
                    Text(
                        text = "📖 " + activeReadBook!!.title,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = EduText
                        )
                    )
                    Text(
                        text = "Muallif: " + activeReadBook!!.author,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = EduMuted,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = EduBorder)
                }

                // Render paragraphs (safely stripping simple HTML paragraph tags)
                val paragraphs = activeReadBook!!.content.split("</p>", "</h3>", "</h4>")
                items(paragraphs) { p ->
                    val cleanText = p
                        .replace("<p>", "")
                        .replace("<h3>", "")
                        .replace("</h4>", "")
                        .replace("<h4>", "")
                        .replace("<b>", "")
                        .replace("</b>", "")
                        .replace("<p style=\"margin-bottom:14px;line-height:1.9\">", "")
                        .trim()

                    if (cleanText.isNotEmpty()) {
                        Text(
                            text = cleanText,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = EduText,
                                lineHeight = 28.sp
                            )
                        )
                    }
                }
            }
        }
    } else {
        // Library Grid
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "📚 Kutubxona",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = EduText
                        )
                    )
                    Text(
                        text = "Kitoblarni bepul o'qing va bilimingizni oshiring",
                        style = MaterialTheme.typography.bodyMedium.copy(color = EduMuted)
                    )
                }
            }

            item {
                Surface(
                    color = EduSkyLight,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, EduBlue)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("💡", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Har bir kitobni istalgan vaqtda mutolaa qilishingiz mumkin.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = EduBlue
                            )
                        )
                    }
                }
            }

            item {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 160.dp),
                    modifier = Modifier
                        .heightIn(max = 800.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(books) { book ->
                        val isOwned = ownedList.any { it.bookId == book.id } || book.price == 0

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isOwned) {
                                        activeReadBook = book
                                    } else {
                                        viewModel.buyFreeBook(book.id)
                                    }
                                }
                                .testTag("book_item_${book.id}"),
                            colors = CardDefaults.cardColors(containerColor = EduWhite),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, EduBorder)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp)
                                        .background(Color(android.graphics.Color.parseColor(book.colorHex))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(book.emoji, fontSize = 48.sp)
                                    // Lock/Unlock indicator
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(if (isOwned) EduGreen else Color.Black.copy(alpha = 0.35f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = if (isOwned) "✅" else "🔒", fontSize = 12.sp)
                                    }
                                }

                                Column(modifier = Modifier.padding(12.dp)) {
                                    Surface(
                                        color = EduSkyLight,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    ) {
                                        Text(
                                            text = book.category,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = EduBlue,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }

                                    Text(
                                        book.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = EduText),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        book.author,
                                        style = MaterialTheme.typography.bodySmall.copy(color = EduMuted),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Bepul",
                                            color = EduGreen,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp
                                        )

                                        Button(
                                            onClick = { activeReadBook = book },
                                            colors = ButtonDefaults.buttonColors(containerColor = EduBlue),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text("O'qish", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
}

// ---------------- TEACHER PANEL ----------------
@Composable
fun TeacherPanel(viewModel: EdCoinViewModel, user: UserEntity, currentPanel: String) {
    val usersList by viewModel.users.collectAsStateWithLifecycle()
    val transactionsList by viewModel.transactions.collectAsStateWithLifecycle()

    val myGives = transactionsList.filter { it.fromId == user.id }
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val todayAmount = myGives.filter { it.date == today }.sumOf { it.amt }
    val totalAmount = myGives.sumOf { it.amt }

    val students = usersList.filter { it.role == "student" }

    when (currentPanel) {
        "home" -> {
            var selectedStudentId by remember { mutableStateOf("") }
            var amountVal by remember { mutableStateOf(20) }
            var categoryVal by remember { mutableStateOf("Akademik") }
            var reasonVal by remember { mutableStateOf("") }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "O'qituvchi: ${user.name} (${user.subject ?: "Fannoma"})",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = EduText
                        )
                    )
                }

                item {
                    // Stat cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = BoxArrangement(12.dp)
                    ) {
                        StatTile(
                            title = "Bugun Berildi",
                            value = "$todayAmount EC",
                            subtitle = "Ed-Coin",
                            borderColor = EduOrange,
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            title = "Jami Berildi",
                            value = "$totalAmount EC",
                            subtitle = "Ed-Coin",
                            borderColor = EduGreen,
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            title = "Tranzaksiyalar",
                            value = "${myGives.size}",
                            subtitle = "soni",
                            borderColor = EduNavy,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    // Award Form Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("award_form"),
                        colors = CardDefaults.cardColors(containerColor = EduWhite),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EduBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "🎯 Coin berish",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = EduText
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "O'quvchini tanlang va rag'batlantirish miqdorini belgilang.",
                                style = MaterialTheme.typography.bodySmall.copy(color = EduMuted)
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // Student select
                            Text("O'quvchi", style = MaterialTheme.typography.labelSmall, color = EduMuted)
                            var expandedStudents by remember { mutableStateOf(false) }
                            val activeStudObj = students.find { it.id == selectedStudentId }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedStudents = true }
                                    .border(1.5.dp, EduBorder, RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = activeStudObj?.let { "${it.name} (${it.cls})" } ?: "O'quvchini tanlang",
                                    color = if (activeStudObj != null) EduText else EduMuted
                                )
                                DropdownMenu(
                                    expanded = expandedStudents,
                                    onDismissRequest = { expandedStudents = false }
                                ) {
                                    students.forEach { s ->
                                        DropdownMenuItem(
                                            text = { Text("${s.name} (${s.cls})") },
                                            onClick = {
                                                selectedStudentId = s.id
                                                expandedStudents = false
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Amount select
                            Text("Miqdor", style = MaterialTheme.typography.labelSmall, color = EduMuted)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = BoxArrangement(8.dp)
                            ) {
                                listOf(5, 10, 20, 50).forEach { amt ->
                                    val isSelected = amountVal == amt
                                    OutlinedButton(
                                        onClick = { amountVal = amt },
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (isSelected) EduSkyLight else Color.Transparent
                                        ),
                                        border = androidx.compose.foundation.BorderStroke(
                                            if (isSelected) 2.dp else 1.dp,
                                            if (isSelected) EduBlue else EduBorder
                                        ),
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            "+$amt EC",
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) EduBlue else EduText,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Category Select
                            Text("Kategoriya", style = MaterialTheme.typography.labelSmall, color = EduMuted)
                            var expandedCats by remember { mutableStateOf(false) }
                            val categories = listOf("Akademik", "Faollik", "Odob-axloq", "Ijodkorlik", "Jamoatchilik")

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedCats = true }
                                    .border(1.5.dp, EduBorder, RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            ) {
                                Text(text = categoryVal, color = EduText)
                                DropdownMenu(
                                    expanded = expandedCats,
                                    onDismissRequest = { expandedCats = false }
                                ) {
                                    categories.forEach { c ->
                                        DropdownMenuItem(
                                            text = { Text(c) },
                                            onClick = {
                                                categoryVal = c
                                                expandedCats = false
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Reason input
                            OutlinedTextField(
                                value = reasonVal,
                                onValueChange = { reasonVal = it },
                                label = { Text("Izoh (Majburiy)") },
                                placeholder = { Text("Nima uchun?") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("reason_input"),
                                shape = RoundedCornerShape(8.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = EduSky,
                                    unfocusedBorderColor = EduBorder
                                )
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    if (selectedStudentId.isNotEmpty() && reasonVal.trim().isNotEmpty()) {
                                        viewModel.teacherGiveCoins(selectedStudentId, amountVal, categoryVal, reasonVal)
                                        reasonVal = "" // Reset
                                    } else {
                                        viewModel.showToast("O'quvchini tanlang va izoh kiriting", "error")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("teacher_submit"),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EduBlue)
                            ) {
                                Text("✅ Rag'batlantirish", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                item {
                    // Sinf reytingi inside teacher view
                    Text(
                        text = "🏆 Sinf Reytingi (Sinflararo umumiy)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = EduText
                        ),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = EduWhite),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EduBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            students.sortedByDescending { it.coins }.forEachIndexed { idx, s ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("#${idx + 1}", modifier = Modifier.width(30.dp), fontWeight = FontWeight.Bold, color = EduMuted)
                                    Text(s.name, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold, color = EduText)
                                    Text("${s.coins} EC", fontWeight = FontWeight.Black, color = EduBlue)
                                }
                            }
                        }
                    }
                }
            }
        }

        "history" -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Tranzaksiya tarixi",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = EduText
                        )
                    )
                }

                if (myGives.isEmpty()) {
                    item {
                        Text(
                            text = "Siz tomonidan amalga oshirilgan coin o'tkazmalari yo'q.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = EduMuted),
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    }
                } else {
                    items(myGives) { txn ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = EduWhite),
                            border = androidx.compose.foundation.BorderStroke(1.dp, EduBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(EduSkyLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🎯")
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        txn.note,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = EduText
                                        )
                                    )
                                    Text(
                                        text = "${txn.date} · ${txn.toName}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = EduMuted)
                                    )
                                }

                                Surface(
                                    color = EduGreenLight,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        "+${txn.amt} EC",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Black,
                                            color = EduGreen
                                        ),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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

// ---------------- PARENT PANEL ----------------
@Composable
fun ParentPanel(viewModel: EdCoinViewModel, user: UserEntity, currentPanel: String) {
    val usersList by viewModel.users.collectAsStateWithLifecycle()
    val transactionsList by viewModel.transactions.collectAsStateWithLifecycle()

    val childObj = usersList.find { it.id == user.childId }

    if (childObj == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Farzand ma'lumoti topilmadi.", color = EduMuted)
        }
        return
    }

    val childTxns = transactionsList.filter { it.fromId == childObj.id || it.toId == childObj.id }
    val childRank = usersList.filter { it.role == "student" }.sortedByDescending { it.coins }
        .indexOfFirst { it.id == childObj.id } + 1

    val childLevel = when {
        childObj.coins >= 500 -> "⭐ Usta"
        childObj.coins >= 300 -> "🥈 Tajribali"
        childObj.coins >= 150 -> "🥉 O'rta"
        else -> "🌱 Yangi"
    }

    when (currentPanel) {
        "home" -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "Farzandim holati",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = EduText
                        )
                    )
                }

                item {
                    // Profile card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = EduWhite),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EduBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(childObj.colorHex))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(childObj.av, color = EduWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    childObj.name,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = EduText
                                    )
                                )
                                Text("Sinf: ${childObj.cls}", style = MaterialTheme.typography.bodyMedium.copy(color = EduMuted))
                                Surface(
                                    color = EduOrangeLight,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Text(
                                        childLevel,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = EduOrange,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text("Joriy balans", fontSize = 11.sp, color = EduMuted)
                                Text(
                                    "${childObj.coins} EC",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        color = EduBlue
                                    )
                                )
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = BoxArrangement(12.dp)
                    ) {
                        StatTile(
                            title = "Balans",
                            value = "${childObj.coins} EC",
                            subtitle = "Ed-Coin",
                            borderColor = EduSky,
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            title = "Sinf reytingi",
                            value = "#$childRank",
                            subtitle = "o'rin",
                            borderColor = EduOrange,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = BoxArrangement(12.dp)
                    ) {
                        StatTile(
                            title = "Daraja",
                            value = childLevel.split(" ")[0],
                            subtitle = childLevel.split(" ").getOrNull(1) ?: "",
                            borderColor = EduGreen,
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            title = "Tranzaksiyalar",
                            value = "${childTxns.size}",
                            subtitle = "jami",
                            borderColor = EduNavy,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Text(
                        text = "📋 So'nggi faoliyat",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = EduText
                        ),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                items(childTxns.take(5)) { txn ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = EduWhite),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EduBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isDeposit = txn.toId == childObj.id
                            Text(
                                text = if (isDeposit) "📥" else "📤",
                                fontSize = 24.sp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(txn.note, fontWeight = FontWeight.Bold, color = EduText)
                                Text("${txn.date} · ${if (isDeposit) "Kimdan: " + txn.fromName else "Kimga: " + txn.toName}", fontSize = 11.sp, color = EduMuted)
                            }
                            Text(
                                text = "${if (isDeposit) "+" else "-"}${txn.amt} EC",
                                color = if (isDeposit) EduGreen else EduRed,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }

        "history" -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "To'liq tarix",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = EduText
                        )
                    )
                    Text(
                        text = "${childObj.name}ning barcha tranzaksiyalari",
                        style = MaterialTheme.typography.bodyMedium.copy(color = EduMuted)
                    )
                }

                items(childTxns) { txn ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = EduWhite),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EduBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isDeposit = txn.toId == childObj.id
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (isDeposit) EduGreenLight else EduRedLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(if (isDeposit) "📥" else "📤", fontSize = 18.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(txn.note, fontWeight = FontWeight.Bold, color = EduText)
                                Text(
                                    "Tur: ${if (isDeposit) "Kirim" else "Xaraj"} · Kimdan/Kimga: ${if (isDeposit) txn.fromName else txn.toName}",
                                    fontSize = 11.sp,
                                    color = EduMuted
                                )
                            }
                            Text(
                                "${if (isDeposit) "+" else "-"}${txn.amt} EC",
                                color = if (isDeposit) EduGreen else EduRed,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------- ADMIN PANEL ----------------
@Composable
fun AdminPanel(viewModel: EdCoinViewModel, user: UserEntity, currentPanel: String) {
    val usersList by viewModel.users.collectAsStateWithLifecycle()
    val transactionsList by viewModel.transactions.collectAsStateWithLifecycle()
    val auctionsList by viewModel.auctions.collectAsStateWithLifecycle()
    val logsList by viewModel.logs.collectAsStateWithLifecycle()

    var showMintDialog by remember { mutableStateOf(false) }
    var showAddLotDialog by remember { mutableStateOf(false) }
    var showLogsCard by remember { mutableStateOf(false) }

    when (currentPanel) {
        "home" -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Nazorat markazi",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = EduText
                                )
                            )
                            Text(
                                text = "To'liq tizim nazorati",
                                style = MaterialTheme.typography.bodyMedium.copy(color = EduMuted)
                            )
                        }

                        Row {
                            Button(
                                onClick = { showMintDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = EduOrangeB),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("🪙 Coin", fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { showLogsCard = !showLogsCard },
                                colors = ButtonDefaults.buttonColors(containerColor = EduNavy),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("🔍 Audit", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                item {
                    Surface(
                        color = EduOrangeLight,
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EduOrange)
                    ) {
                        Text(
                            text = "⚠️ Admin nazorati: har bir xato tizim buzilishi sifatida qayd etiladi.",
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = EduOrange,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                item {
                    // Admin Stats
                    val students = usersList.filter { it.role == "student" }
                    val circulation = students.sumOf { it.coins }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = BoxArrangement(12.dp)
                    ) {
                        StatTile(
                            title = "O'quvchilar",
                            value = "${students.size}",
                            subtitle = "soni",
                            borderColor = EduSky,
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            title = "Muomaladagi EC",
                            value = "$circulation",
                            subtitle = "Ed-Coin jami",
                            borderColor = EduOrange,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = BoxArrangement(12.dp)
                    ) {
                        StatTile(
                            title = "Tranzaksiyalar",
                            value = "${transactionsList.size}",
                            subtitle = "jami",
                            borderColor = EduGreen,
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            title = "Tizim holati",
                            value = "Faol",
                            subtitle = "Muddatsiz",
                            borderColor = EduNavy,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (showLogsCard) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = EduWhite),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, EduBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("🔍 Audit jurnali", style = MaterialTheme.typography.titleMedium, color = EduText)
                                Spacer(modifier = Modifier.height(12.dp))

                                LazyColumn(
                                    modifier = Modifier
                                        .heightIn(max = 240.dp)
                                        .fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(logsList) { log ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    color = when (log.type) {
                                                        "violation" -> EduRedLight
                                                        "warn" -> EduOrangeLight
                                                        else -> EduOffWhite
                                                    },
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .padding(12.dp)
                                        ) {
                                            Text(
                                                text = when (log.type) {
                                                    "violation" -> "🚨"
                                                    "warn" -> "⚠️"
                                                    else -> "✅"
                                                },
                                                modifier = Modifier.padding(end = 8.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(log.msg, style = MaterialTheme.typography.bodyMedium, color = EduText)
                                                Text(log.time, fontSize = 10.sp, color = EduMuted)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "👥 Barcha foydalanuvchilar",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = EduText
                        ),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                items(usersList.filter { it.role != "admin" }) { u ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = EduWhite),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EduBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(u.colorHex))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(u.av, color = EduWhite, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(u.name, fontWeight = FontWeight.Bold, color = EduText)
                                val roleLabel = when (u.role) {
                                    "student" -> "O'quvchi (${u.cls})"
                                    "teacher" -> "O'qituvchi (${u.subject})"
                                    else -> "Ota-ona"
                                }
                                Text(roleLabel, fontSize = 11.sp, color = EduMuted)
                            }

                            if (u.role == "student") {
                                Text("${u.coins} EC", fontWeight = FontWeight.Black, color = EduBlue)
                            }
                        }
                    }
                }
            }
        }

        "auction" -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Auktsion boshqaruvi",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = EduText
                                )
                            )
                            Text(
                                text = "Auktsion lotlarini qo'shish va o'chirish",
                                style = MaterialTheme.typography.bodyMedium.copy(color = EduMuted)
                            )
                        }

                        Button(
                            onClick = { showAddLotDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = EduOrangeB),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("+ Lot qo'shish", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                items(auctionsList) { lot ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = EduWhite),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EduBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(EduOffWhite),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(lot.emoji, fontSize = 28.sp)
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(lot.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = EduText))
                                    Text(lot.desc, style = MaterialTheme.typography.bodySmall.copy(color = EduMuted))
                                }

                                IconButton(onClick = { viewModel.deleteAuctionLot(lot) }) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "O'chirish", tint = EduRed)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Divider(color = EduBorder)
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Boshlang'ich: ${lot.startPrice} EC", fontSize = 11.sp, color = EduMuted)
                                    Text("Eng yuqori taklif: ${lot.currentBid} EC", fontWeight = FontWeight.Black, color = EduOrange)
                                    lot.highestBidderName?.let {
                                        Text("Taklif berdi: $it", fontSize = 10.sp, color = EduGreen)
                                    }
                                }

                                val hrs = lot.timerSeconds / 3600
                                val mins = (lot.timerSeconds % 3600) / 60
                                val secs = lot.timerSeconds % 60
                                val timerStr = if (lot.timerSeconds > 0) {
                                    String.format("%02d:%02d:%02d", hrs, mins, secs)
                                } else {
                                    "Tugadi"
                                }

                                Surface(
                                    color = if (lot.timerSeconds > 0) EduRedLight else EduBorder,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        "⏱ $timerStr",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (lot.timerSeconds > 0) EduRed else EduMuted,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Mint/Adjust Coins Dialog
    if (showMintDialog) {
        val students = usersList.filter { it.role == "student" }
        var selectedStudentId by remember { mutableStateOf("") }
        var actionVal by remember { mutableStateOf("add") }
        var amountStr by remember { mutableStateOf("") }
        var reasonVal by remember { mutableStateOf("") }

        val activeStudObj = students.find { it.id == selectedStudentId }

        Dialog(onDismissRequest = { showMintDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .testTag("mint_dialog"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = EduWhite)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "🪙 Coin chiqarish / olish",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = EduText
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Foydalanuvchi", style = MaterialTheme.typography.labelSmall, color = EduMuted)
                    var expandedDropdown by remember { mutableStateOf(false) }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedDropdown = true }
                            .border(1.5.dp, EduBorder, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = activeStudObj?.let { "${it.name} (${it.cls})" } ?: "O'quvchini tanlang",
                            color = if (activeStudObj != null) EduText else EduMuted
                        )
                        DropdownMenu(
                            expanded = expandedDropdown,
                            onDismissRequest = { expandedDropdown = false }
                        ) {
                            students.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text("${s.name} (${s.cls})") },
                                    onClick = {
                                        selectedStudentId = s.id
                                        expandedDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = BoxArrangement(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Amal", style = MaterialTheme.typography.labelSmall, color = EduMuted)
                            var expandedActions by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedActions = true }
                                    .border(1.5.dp, EduBorder, RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            ) {
                                Text(if (actionVal == "add") "+ Qo'shish" else "− Olish", color = EduText)
                                DropdownMenu(
                                    expanded = expandedActions,
                                    onDismissRequest = { expandedActions = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("+ Qo'shish") },
                                        onClick = {
                                            actionVal = "add"
                                            expandedActions = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("− Olish") },
                                        onClick = {
                                            actionVal = "remove"
                                            expandedActions = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = amountStr,
                            onValueChange = { amountStr = it },
                            label = { Text("Miqdor") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = reasonVal,
                        onValueChange = { reasonVal = it },
                        label = { Text("Izoh (Majburiy)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showMintDialog = false }) {
                            Text("Bekor", color = EduMuted)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val amt = amountStr.toIntOrNull() ?: 0
                                viewModel.adminAdjustCoins(selectedStudentId, actionVal, amt, reasonVal)
                                showMintDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EduOrangeB),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Tasdiqlash", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Add Auction Lot Dialog
    if (showAddLotDialog) {
        var nameVal by remember { mutableStateOf("") }
        var priceStr by remember { mutableStateOf("") }
        var emojiVal by remember { mutableStateOf("") }
        var descVal by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showAddLotDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .testTag("add_lot_dialog"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = EduWhite)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "+ Yangi lot qo'shish",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = EduText
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = nameVal,
                        onValueChange = { nameVal = it },
                        label = { Text("Nomi") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = BoxArrangement(12.dp)
                    ) {
                        OutlinedTextField(
                            value = priceStr,
                            onValueChange = { priceStr = it },
                            label = { Text("Boshlang'ich narx") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = emojiVal,
                            onValueChange = { emojiVal = it },
                            label = { Text("Emoji") },
                            placeholder = { Text("🎁") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = descVal,
                        onValueChange = { descVal = it },
                        label = { Text("Tavsif (Qisqa)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showAddLotDialog = false }) {
                            Text("Bekor", color = EduMuted)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val price = priceStr.toIntOrNull() ?: 0
                                viewModel.addAuctionLot(nameVal, emojiVal, descVal, price)
                                showAddLotDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EduOrangeB),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Qo'shish", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ---------------- STYLISH COMPONENT: Stat Tile ----------------
@Composable
fun StatTile(
    title: String,
    value: String,
    subtitle: String,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .border(
                width = 1.dp,
                color = EduBorder,
                shape = RoundedCornerShape(14.dp)
            ),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = EduWhite)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = EduMuted,
                    letterSpacing = 1.2.sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    color = EduText,
                    fontSize = 24.sp
                )
            )
            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = EduMuted)
                )
            }
        }
    }
}

// Custom Row arrangement with standard space padding
@Composable
fun BoxArrangement(space: androidx.compose.ui.unit.Dp) = Arrangement.spacedBy(space)
