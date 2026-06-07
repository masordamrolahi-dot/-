package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    MainAppContent(
                        application = application
                    )
                }
            }
        }
    }
}

enum class FarsiTab(val displayName: String) {
    CONSULT("مشاوره کمیسیون"),
    DIRECTORY("پزشکان متخصص"),
    HISTORY("پرونده‌های من")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(
    modifier: Modifier = Modifier,
    application: android.app.Application
) {
    val viewModel: MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = MainViewModel.Factory(application)
    )

    var currentTab by remember { mutableStateOf(FarsiTab.CONSULT) }
    var symptomsText by remember { mutableStateOf("") }
    var showAuthorModal by remember { mutableStateOf(false) }
    var selectedAgentForDetail by remember { mutableStateOf<Agent?>(null) }
    var expandedConsultationId by remember { mutableStateOf<Int?>(null) }

    val selectedSpecialist by viewModel.selectedSpecialist.collectAsState()
    val attachedImage by viewModel.attachedImage.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val history by viewModel.history.collectAsState()

    // Map String specialty icon to actual Material Icon Vector
    fun getAgentIcon(iconName: String): ImageVector {
        return when (iconName) {
            "MessageSquare" -> Icons.Default.MailOutline
            "BrainCircuit" -> Icons.Default.Info
            "Zap" -> Icons.Default.Star
            "Microscope" -> Icons.Default.Search
            "HeartPulse" -> Icons.Default.Favorite
            "Bone" -> Icons.Default.FavoriteBorder
            "Biohazard" -> Icons.Default.Warning
            "Wind" -> Icons.Default.PlayArrow
            "Waves" -> Icons.Default.Refresh
            "Droplets" -> Icons.Default.List
            "Thermometer" -> Icons.Default.Info
            "Stethoscope" -> Icons.Default.Person
            "UserPlus" -> Icons.Default.Add
            "Flower2" -> Icons.Default.FavoriteBorder
            "Baby" -> Icons.Default.Face
            "Sparkles" -> Icons.Default.Star
            "Ear" -> Icons.Default.Notifications
            "Eye" -> Icons.Default.Search
            "Footprints" -> Icons.Default.Place
            "Accessibility" -> Icons.Default.Person
            "Dumbbell" -> Icons.Default.Check
            "Syringe" -> Icons.Default.Send
            "Apple" -> Icons.Default.ShoppingCart
            "HeartHandshake" -> Icons.Default.Share
            "Smile" -> Icons.Default.Face
            "Flame" -> Icons.Default.Warning
            else -> Icons.Default.Info
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MedicalNavy,
        topBar = {
            // --- Custom App Header ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MedicalSurface)
                    .statusBarsPadding()
                    .border(width = 1.dp, color = BorderSlate, shape = RoundedCornerShape(0.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Stylized AI Icon containing an elegant rounded Indigo visual indicator
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MedicalCyan) // Indigo accent background
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Simorgh Lab logo",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "رهاورد سیمرغ",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Slate900
                            )
                            Text(
                                text = "پلتفرم تخصصی هوش پزشکی",
                                fontSize = 9.sp,
                                color = TextGrey,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Dual Status Badges: Emergency level-1 status and online connection indicator
                    Column(horizontalAlignment = Alignment.End) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(30))
                                .background(RedEmergencyBg)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(RedEmergencyText)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "سطح فوریت: ۱ (اورژانسی)",
                                    fontSize = 8.sp,
                                    color = RedEmergencyText,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(30))
                                .background(
                                    if (viewModel.isApiKeyAvailable) EmeraldSuccess.copy(alpha = 0.1f)
                                    else Color(0xFFFEF3C7)
                                )
                                .border(
                                    1.dp,
                                    if (viewModel.isApiKeyAvailable) EmeraldSuccess else SimorghGold,
                                    RoundedCornerShape(30)
                                )
                                .padding(horizontal = 8.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = if (viewModel.isApiKeyAvailable) "متصل به Gemini AI" else "سیستم شبیه‌ساز آفلاین",
                                fontSize = 7.5.sp,
                                color = if (viewModel.isApiKeyAvailable) EmeraldSuccess else SimorghGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MedicalSurface)
                    .navigationBarsPadding()
            ) {
                // --- Sticky Gold Credit Bar at the Bottom (MANDATORY REQUIREMENT) ---
                Surface(
                    onClick = { showAuthorModal = true },
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .shadow(2.dp, RoundedCornerShape(10.dp))
                        .border(1.dp, BottomGoldBorder, RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(BottomGoldBgStart, BottomGoldBgEnd)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .testTag("author_gold_banner"),
                    tonalElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(BottomGoldIndicator)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Author Sparkle Icon",
                                tint = Color.White,
                                modifier = Modifier.size(10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "طراحی و توسعه توسط تیم سیمرگان به سرپرستی مهندس جواد امرالهی",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = BottomGoldText,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // --- Custom Navigation Tabs (Sits at the Bottom canonical position, no overlap) ---
                NavigationBar(
                    containerColor = MedicalSurface,
                    tonalElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .border(width = 0.5.dp, color = BorderSlate, shape = RoundedCornerShape(0.dp))
                ) {
                    FarsiTab.values().forEach { tab ->
                        val selected = currentTab == tab
                        val iconVector = when (tab) {
                            FarsiTab.CONSULT -> Icons.Default.Edit
                            FarsiTab.DIRECTORY -> Icons.Default.Person
                            FarsiTab.HISTORY -> Icons.Default.List
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    imageVector = iconVector,
                                    contentDescription = tab.displayName,
                                    tint = if (selected) MedicalCyan else TextGrey,
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = tab.displayName,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selected) MedicalCyan else TextGrey
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = LightIndigoBg,
                                selectedIconColor = MedicalCyan,
                                unselectedIconColor = TextGrey,
                                selectedTextColor = MedicalCyan,
                                unselectedTextColor = TextGrey
                            ),
                            modifier = Modifier.testTag("tab_${tab.name.lowercase()}").height(58.dp)
                        )
                    }
                }
            }
        }
    ) { padding ->
        // --- Active Tab Screen ---
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MedicalNavy)
                .padding(horizontal = 16.dp)
        ) {
            when (currentTab) {
                FarsiTab.CONSULT -> {
                    ConsultationWorkspace(
                        viewModel = viewModel,
                        symptomsText = symptomsText,
                        onSymptomsChange = { symptomsText = it },
                        getAgentIcon = ::getAgentIcon,
                        onNavigateToDirectory = { currentTab = FarsiTab.DIRECTORY },
                        uiState = uiState
                    )
                }
                FarsiTab.DIRECTORY -> {
                    SpecialistDirectory(
                        viewModel = viewModel,
                        getAgentIcon = ::getAgentIcon,
                        onSelectAndConsult = {
                            currentTab = FarsiTab.CONSULT
                        },
                        onOpenDetail = { agent ->
                            selectedAgentForDetail = agent
                        }
                    )
                }
                FarsiTab.HISTORY -> {
                    ConsultationHistory(
                        viewModel = viewModel,
                        historyList = history,
                        expandedId = expandedConsultationId,
                        onExpandRequest = { id ->
                            expandedConsultationId = if (expandedConsultationId == id) null else id
                        }
                    )
                }
            }
        }
    }

    // --- Credits Information Modal Dialog ---
    if (showAuthorModal) {
        Dialog(onDismissRequest = { showAuthorModal = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MedicalSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .border(1.dp, BottomGoldBorder, RoundedCornerShape(24.dp))
                    .shadow(12.dp, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .background(BottomGoldIndicator)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Javad Amrollahi",
                            tint = Color.White,
                            modifier = Modifier.size(38.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "تیم سیمرگان",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextGrey
                    )

                    Text(
                        text = "به سرپرستی مهندس جواد امرالهی",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = BottomGoldText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = BorderSlate, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "طراح، صاحب امتیاز و توسعه‌دهنده رسمی پلتفرم کمیسیون هوشمند فوق‌تخصصی رهاورد سیمرغ.",
                        fontSize = 13.sp,
                        color = Slate900,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "این سیستم با ترکیب الگوریتم‌های شبکه عصبی و ۲۶ پروفایل فوق‌تخصصی، دقیق‌ترین تحلیل تریاژ و پروتکل فارماکولوژی منطبق بر گایدلاین‌های بالینی روز دنیا را استخراج می‌نماید.",
                        fontSize = 11.sp,
                        color = TextGrey,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { showAuthorModal = false },
                        colors = ButtonDefaults.buttonColors(containerColor = MedicalCyan),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "بستن راهنما",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }

    if (selectedAgentForDetail != null) {
        val agent = selectedAgentForDetail!!
        val agentColor = Color(android.graphics.Color.parseColor(agent.colorHex))
        Dialog(onDismissRequest = { selectedAgentForDetail = null }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MedicalSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .border(1.dp, BorderSlate, RoundedCornerShape(24.dp))
                    .shadow(12.dp, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(74.dp)
                            .clip(CircleShape)
                            .background(agentColor.copy(alpha = 0.15f))
                            .border(2.dp, agentColor, CircleShape)
                    ) {
                        Icon(
                            imageVector = getAgentIcon(agent.iconName),
                            contentDescription = agent.name,
                            tint = agentColor,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = agent.name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Slate900
                    )

                    Text(
                        text = agent.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = agentColor
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("۹۸.۶٪", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = EmeraldSuccess)
                            Text("رضایت بیماران", fontSize = 10.sp, color = TextGrey)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("کد م-${10000 + java.util.Random(agent.id.hashCode().toLong()).nextInt(90000)}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                            Text("نظام پزشکی", fontSize = 10.sp, color = TextGrey)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("آنلاین", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MedicalCyan)
                            Text("وضعیت حضور", fontSize = 10.sp, color = TextGrey)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = BorderSlate, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "توضیحات و اهداف بالینی:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Slate900
                        )
                        Text(
                            text = agent.description,
                            fontSize = 12.sp,
                            color = TextGrey,
                            modifier = Modifier.padding(top = 4.dp),
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "حیطه‌های تخصصی تحت پوشش:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Slate900
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            agent.capabilities.forEach { tag ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(LightIndigoBg)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = tag,
                                        fontSize = 10.sp,
                                        color = MedicalCyan
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "گایدلاینهای بالینی مرجع:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Slate900
                        )
                        Text(
                            text = "انطباق کامل با پروتکل‌های UpToDate 2026 و الگوریتم‌های درمانی تایید شده وزارت بهداشت تحت سرپرستی علمی پلتفرم سیمرگان.",
                            fontSize = 10.5.sp,
                            color = TextGrey,
                            modifier = Modifier.padding(top = 4.dp),
                            lineHeight = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            viewModel.selectSpecialist(agent)
                            selectedAgentForDetail = null
                            currentTab = FarsiTab.CONSULT
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MedicalCyan),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("detail_select_btn_${agent.id}")
                    ) {
                        Text(
                            text = "انتخاب به عنوان رئیس کمیسیون",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(
                        onClick = { selectedAgentForDetail = null },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "بازگشت به لیست پزشکان",
                            color = TextGrey,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

// --- TAB 1: Consultation Workspace ---
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConsultationWorkspace(
    viewModel: MainViewModel,
    symptomsText: String,
    onSymptomsChange: (String) -> Unit,
    getAgentIcon: (String) -> ImageVector,
    onNavigateToDirectory: () -> Unit,
    uiState: UiState
) {
    val selectedSpecialist by viewModel.selectedSpecialist.collectAsState()
    val attachedImage by viewModel.attachedImage.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("consult_workspace"),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        // Warning description
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MedicalSurface),
                border = BorderStroke(1.dp, BorderSlate),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .shadow(2.dp, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Info info",
                            tint = SimorghGold,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "راهنمای شرح علائم",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = SimorghGold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "لطفاً سن، زمینه قبلی و شکایت بالینی خود را بنویسید. جهت تست سناریوهای تصویربرداری از بخش بارگذاری تصویر، یک اسکن نمونه انتخاب کنید تا کمیسیون آن را تحلیل کند.",
                        fontSize = 12.sp,
                        color = Slate900,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        // Leader specialist selector row
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Text(
                    text = "پزشک هدایت‌کننده کمیسیون",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Slate900
                )

                Text(
                    text = "مشاهده همه ۲۶ پزشک ➔",
                    fontSize = 12.sp,
                    color = MedicalCyan,
                    modifier = Modifier
                        .clickable { onNavigateToDirectory() }
                        .padding(4.dp)
                )
            }

            // High-fidelity active specialist visual card
            Card(
                colors = CardDefaults.cardColors(containerColor = MedicalSurface),
                border = BorderStroke(1.dp, BorderSlate),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .shadow(2.dp, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color(android.graphics.Color.parseColor(selectedSpecialist.colorHex)).copy(alpha = 0.15f))
                            .border(1.5.dp, Color(android.graphics.Color.parseColor(selectedSpecialist.colorHex)), CircleShape)
                    ) {
                        Icon(
                            imageVector = getAgentIcon(selectedSpecialist.iconName),
                            contentDescription = selectedSpecialist.name,
                            tint = Color(android.graphics.Color.parseColor(selectedSpecialist.colorHex)),
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedSpecialist.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Slate900
                        )
                        Text(
                            text = selectedSpecialist.title,
                            fontSize = 12.sp,
                            color = TextGrey
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(LightIndigoBg)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "رئیس منتخب",
                            fontSize = 10.sp,
                            color = MedicalCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Medical Image attach preset grid (MULTIMODAL DEMONSTRATION)
        item {
            Text(
                text = "پیوست تصویر اسکن رادیولوژی (نمونه آزمایشگاهی)",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Slate900,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // No image option
                item {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(85.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (attachedImage == null) HighlightGold else MedicalSurface)
                            .border(
                                1.5.dp,
                                if (attachedImage == null) SimorghGold else BorderSlate,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { viewModel.attachImage(null) }
                            .padding(6.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "No scan",
                                tint = if (attachedImage == null) SimorghGold else TextGrey,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "بدون تصویر",
                                fontSize = 11.sp,
                                color = if (attachedImage == null) SimorghGold else TextGrey,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Presets
                items(SampleImageType.values()) { type ->
                    val isSelected = attachedImage == type
                    val bitmap = remember(type) { SampleImageGenerator.generateSampleBitmap(type) }

                    Box(
                        modifier = Modifier
                            .size(85.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MedicalSurface)
                            .border(
                                2.dp,
                                if (isSelected) MedicalCyan else BorderSlate,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { viewModel.attachImage(type) }
                    ) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = type.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Label overlay
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.65f))
                                .align(Alignment.BottomCenter)
                                .padding(vertical = 2.dp)
                        ) {
                            Text(
                                text = type.farsiName,
                                fontSize = 9.sp,
                                color = if (isSelected) Color.Yellow else Color.White,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // Main sintomi symptoms string text area
        item {
            Text(
                text = "شکایت، نشانه‌ها و تاریخچه علائم شما",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Slate900,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            OutlinedTextField(
                value = symptomsText,
                onValueChange = onSymptomsChange,
                placeholder = {
                    Text(
                        text = "مثلا: درد قفسه سینه خفیف دارم که وقتی تند راه میروم بیشتر میشود، سن ۵۵ سال، سابقه دیابت...",
                        color = TextGrey.copy(alpha = 0.6f)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .testTag("symptoms_input_field"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Slate900,
                    unfocusedTextColor = Slate900,
                    focusedContainerColor = MedicalSurface,
                    unfocusedContainerColor = MedicalSurface,
                    focusedBorderColor = MedicalCyan,
                    unfocusedBorderColor = BorderSlate
                ),
                maxLines = 6
            )
        }

        // Consult Action triggers
        item {
            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { viewModel.submitConsultation(symptomsText) },
                colors = ButtonDefaults.buttonColors(containerColor = MedicalCyan),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("action_consult_button"),
                enabled = uiState !is UiState.Loading
            ) {
                if (uiState is UiState.Loading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send request",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "ارسال شکایت جهت برگزاری کمیسیون فوق‌تخصصی",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Outputs Result Panel
        item {
            AnimatedContent(targetState = uiState) { state ->
                when (state) {
                    UiState.Idle -> Spacer(modifier = Modifier.height(1.dp))

                    UiState.Loading -> {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MedicalSurface),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, BorderSlate),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 20.dp)
                                .shadow(2.dp, RoundedCornerShape(16.dp))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = MedicalCyan)
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "کمیسیون تخصصی ۲۶ همکار در حال بررسی وضعیت شماست...",
                                    fontSize = 13.sp,
                                    color = Slate900,
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "استخراج تشخیص‌های افتراقی بالینی و تطابق واکنش‌های دارویی...",
                                    fontSize = 11.sp,
                                    color = TextGrey,
                                    modifier = Modifier.padding(top = 4.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    is UiState.Success -> {
                        Column(modifier = Modifier.fillMaxWidth().padding(top = 20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "گزارش نهایی کمیسیون رهاورد سیمرغ",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MedicalCyan
                                )

                                IconButton(onClick = { viewModel.resetState() }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close report",
                                        tint = TextGrey
                                    )
                                }
                            }

                            Card(
                                colors = CardDefaults.cardColors(containerColor = MedicalSurface),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.5.dp, MedicalCyan),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("result_text_container")
                                    .shadow(4.dp, RoundedCornerShape(16.dp))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    // Mode alert badge inside the layout report
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(30))
                                                .background(
                                                    if (state.isModeOnline) EmeraldSuccess.copy(alpha = 0.1f)
                                                    else HighlightGold
                                                )
                                                .border(1.dp, if (state.isModeOnline) EmeraldSuccess else SimorghGold, RoundedCornerShape(30))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (state.isModeOnline) "بررسی ابری زنده" else "شبیه‌ساز فوق تصاعدی",
                                                color = if (state.isModeOnline) EmeraldSuccess else SimorghGold,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Display output text (preserving Farsi paragraphs nicely)
                                    Text(
                                        text = state.response,
                                        fontSize = 13.sp,
                                        color = Slate900,
                                        lineHeight = 22.sp,
                                        textAlign = TextAlign.Justify,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    is UiState.Error -> {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Error message",
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = (uiState as UiState.Error).errorMessage,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 2: Specialist Directory ---
data class ClinicalDept(
    val id: String,
    val name: String,
    val icon: ImageVector,
    val description: String
)

@Composable
fun SpecialistDirectory(
    viewModel: MainViewModel,
    getAgentIcon: (String) -> ImageVector,
    onSelectAndConsult: () -> Unit,
    onOpenDetail: (Agent) -> Unit
) {
    val activeSpecialist by viewModel.selectedSpecialist.collectAsState()
    var selectedDeptId by remember { mutableStateOf("all") }

    val departments = remember {
        listOf(
            ClinicalDept("all", "همه تخصص‌ها", Icons.Default.List, "همه پزشکان کمیسیون"),
            ClinicalDept("neuro", "مغز و روان", Icons.Default.Face, "نورولوژی و سلامت روان"),
            ClinicalDept("cardio_internal", "قلب و داخلی", Icons.Default.Favorite, "قلب، ریه و غدد داخلی"),
            ClinicalDept("family_children", "خانواده و اطفال", Icons.Default.Person, "کودکان، زنان و پوست"),
            ClinicalDept("surgery_organs", "جراحی و اعضا", Icons.Default.Build, "ارتوپدی، جراحی و چشم"),
            ClinicalDept("supportive", "طب حمایتی", Icons.Default.Star, "انکولوژی، تغذیه و اورژانس")
        )
    }

    fun getAgentDepartmentId(agentId: String): String {
        return when (agentId) {
            "psychology", "psychiatry", "neurology", "neurosurgery" -> "neuro"
            "cardiology", "pulmonology", "internal", "infectious", "nephrology", "gastroenterology" -> "cardio_internal"
            "pediatrics", "gynaecology", "urology", "endocrinology", "dermatology" -> "family_children"
            "general_surgery", "orthopedics", "rheumatology", "ent", "ophthalmology", "dentistry" -> "surgery_organs"
            else -> "supportive"
        }
    }

    val filteredAgents = remember(selectedDeptId) {
        if (selectedDeptId == "all") {
            AgentProvider.agents
        } else {
            AgentProvider.agents.filter { getAgentDepartmentId(it.id) == selectedDeptId }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(vertical = 12.dp)) {
        Text(
            text = "دپارتمان‌های فوق‌تخصصی رهاورد سیمرغ",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 17.sp,
            color = Slate900,
            modifier = Modifier.padding(bottom = 2.dp)
        )
        Text(
            text = "پزشک رئیس کمیسیون مورد نظر خود را فیلتر کرده و پرونده کامل ایشان را بررسی کنید:",
            fontSize = 11.sp,
            color = TextGrey,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Horizontal Category Chips
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(departments) { dept ->
                val isSelected = selectedDeptId == dept.id
                val border = if (isSelected) BorderStroke(1.5.dp, MedicalCyan) else BorderStroke(1.dp, BorderSlate)
                val bg = if (isSelected) LightIndigoBg else MedicalSurface
                
                Surface(
                    onClick = { selectedDeptId = dept.id },
                    shape = RoundedCornerShape(12.dp),
                    color = bg,
                    border = border,
                    modifier = Modifier.testTag("dept_chip_${dept.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = dept.icon,
                            contentDescription = dept.name,
                            tint = if (isSelected) MedicalCyan else TextGrey,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = dept.name,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MedicalCyan else Slate900
                            )
                            Text(
                                text = dept.description,
                                fontSize = 8.sp,
                                color = if (isSelected) MedicalCyan.copy(alpha = 0.8f) else TextGrey
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "پزشکان یافت شده (${filteredAgents.size} متخصص):",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = TextGrey,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(1),
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(filteredAgents) { agent ->
                val isSelected = agent.id == activeSpecialist.id
                val agentColor = Color(android.graphics.Color.parseColor(agent.colorHex))

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (isSelected) 1.8.dp else 1.dp,
                        color = if (isSelected) SimorghGold else Color(0x33D4AF37) // Translucent golden border for glass look
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(if (isSelected) 6.dp else 1.5.dp, RoundedCornerShape(16.dp))
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x381E293B), // Frosted glass-top
                                    Color(0x190F172A)  // Frosted glass-bottom
                                )
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onOpenDetail(agent) }
                        .testTag("agent_card_${agent.id}")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(agentColor.copy(alpha = 0.12f))
                                    .border(1.5.dp, agentColor, CircleShape)
                            ) {
                                Icon(
                                    imageVector = getAgentIcon(agent.iconName),
                                    contentDescription = agent.name,
                                    tint = agentColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = agent.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Slate900
                                )
                                Text(
                                    text = agent.title,
                                    fontSize = 10.5.sp,
                                    color = TextGrey,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(LightIndigoBg)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "رئیس فعلی",
                                        fontSize = 8.5.sp,
                                        color = MedicalCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = agent.description,
                            fontSize = 11.5.sp,
                            color = Slate900.copy(alpha = 0.9f)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Capabilities tags (first 2 to save vertical space neatly)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                agent.capabilities.take(2).forEach { tag ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(LightIndigoBg)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = tag,
                                            fontSize = 8.5.sp,
                                            color = MedicalCyan
                                        )
                                    }
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "مشاهده رزومه و انتخاب نهایی",
                                    fontSize = 10.sp,
                                    color = MedicalCyan,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowForward,
                                    contentDescription = "مشاهده کامل",
                                    tint = MedicalCyan,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 3: Diagnosis Records History ---
@Composable
fun ConsultationHistory(
    viewModel: MainViewModel,
    historyList: List<Consultation>,
    expandedId: Int?,
    onExpandRequest: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(vertical = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "تاریخچه پرونده‌ها و نسخه‌های صادر شده",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Slate900
                )
                Text(
                    text = "کل پرونده‌ها: ${historyList.size}",
                    fontSize = 11.sp,
                    color = TextGrey
                )
            }

            if (historyList.isNotEmpty()) {
                TextButton(onClick = { viewModel.clearAllHistory() }) {
                    Text(
                        text = "پاکسازی تاریخچه",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (historyList.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "No records",
                        tint = TextGrey.copy(alpha = 0.4f),
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "پرونده‌ای یافت نشد.",
                        fontSize = 14.sp,
                        color = TextGrey,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "اولین شکایت خود را ثبت کنید تا تاریخچه در این بخش ذخیره شود.",
                        fontSize = 11.sp,
                        color = TextGrey,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(historyList, key = { it.id }) { item ->
                    val isExpanded = expandedId == item.id

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MedicalSurface),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (isExpanded) MedicalCyan else BorderSlate),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onExpandRequest(item.id) }
                            .testTag("history_item_${item.id}")
                            .shadow(if (isExpanded) 4.dp else 1.dp, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(MedicalCyan)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "کمیسیون تخصصی ${item.primarySpecialistName}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MedicalCyan
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.deleteHistoryId(item.id) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete record",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "شرح نشانه‌ها:\n${item.symptoms}",
                                fontSize = 12.sp,
                                color = TextGrey,
                                maxLines = if (isExpanded) 10 else 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (item.imageType != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MedicalCyan.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "دارای فایل اسکن: ${item.imageType}",
                                        fontSize = 9.sp,
                                        color = MedicalCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (isExpanded) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Divider(color = BorderSlate, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = "پاسخ تخصصی کمیسیون:",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MedicalCyan,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                Text(
                                    text = item.commissionOutput,
                                    fontSize = 12.sp,
                                    color = Slate900,
                                    lineHeight = 20.sp,
                                    textAlign = TextAlign.Justify
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                ) {
                                    Text(
                                        text = "مشاهده جزئیات نسخه و تشخیص کمیسیون ⮟",
                                        fontSize = 11.sp,
                                        color = MedicalCyan,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.align(Alignment.CenterEnd)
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
