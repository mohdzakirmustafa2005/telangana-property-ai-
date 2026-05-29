package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.ChatMessageEntity
import com.example.data.model.Property
import com.example.data.model.PropertyType
import com.example.ui.viewmodel.RealEstateViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: RealEstateViewModel) {
    var selectedTab by remember { mutableStateOf(0) }

    // Collect Room Flows
    val savedPropertyIds by viewModel.savedPropertyIds.collectAsStateWithLifecycle()
    val inquiries by viewModel.inquiriesList.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Telangana Property AI",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Mana AI Real Estate Guide • TS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                actions = {
                    if (selectedTab == 1) { // Chat Screen
                        IconButton(
                            onClick = { viewModel.clearChat() },
                            modifier = Modifier.testTag("clear_chat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Clear Chat History",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(imageVector = if (selectedTab == 0) Icons.Filled.Home else Icons.Outlined.Home, contentDescription = "Listings") },
                    label = { Text("Listings", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("nav_listings")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(imageVector = if (selectedTab == 1) Icons.Filled.Chat else Icons.Outlined.Chat, contentDescription = "AI Advisor") },
                    label = { Text("TS AI Chat", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("nav_chat")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(imageVector = if (selectedTab == 2) Icons.Filled.PostAdd else Icons.Outlined.PostAdd, contentDescription = "Ad Copy") },
                    label = { Text("Ad Creator", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("nav_ad_composer")
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(imageVector = if (selectedTab == 3) Icons.Filled.Calculate else Icons.Outlined.Calculate, contentDescription = "Calculators") },
                    label = { Text("TS Calculators", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("nav_calculators")
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(imageVector = if (selectedTab == 4) Icons.Filled.ContactMail else Icons.Outlined.ContactMail, contentDescription = "Saved/Leads") },
                    label = { Text("My Area", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("nav_profile")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (selectedTab) {
                0 -> ListingsTabScreen(
                    viewModel = viewModel,
                    savedPropertyIds = savedPropertyIds
                )
                1 -> ChatTabScreen(
                    viewModel = viewModel,
                    chatMessages = chatMessages
                )
                2 -> AdCopyTabScreen(
                    viewModel = viewModel
                )
                3 -> CalculatorsTabScreen()
                4 -> ProfileTabScreen(
                    viewModel = viewModel,
                    inquiries = inquiries,
                    savedPropertyIds = savedPropertyIds
                )
            }
        }
    }
}

// ==========================================
// TAB 1: PROPERTY LISTINGS & AI ASSESSMENT
// ==========================================
@Composable
fun ListingsTabScreen(
    viewModel: RealEstateViewModel,
    savedPropertyIds: List<String>
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedPropertyType by remember { mutableStateOf<PropertyType?>(null) }
    var selectedPropertyForDetails by remember { mutableStateOf<Property?>(null) }

    val filteredList = viewModel.propertiesList.filter { property ->
        val matchesSearch = property.title.contains(searchQuery, ignoreCase = true) ||
                property.location.contains(searchQuery, ignoreCase = true) ||
                property.city.contains(searchQuery, ignoreCase = true)
        val matchesType = selectedPropertyType == null || property.type == selectedPropertyType
        matchesSearch && matchesType
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search & Slogan Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            Color.Transparent
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Column {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search Kukatpally, Warangal, GP layouts...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("listings_search_bar"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
            }
        }

        // Horizontal TS Property Types Chips
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedPropertyType == null,
                    onClick = { selectedPropertyType = null },
                    label = { Text("All Properties") },
                    modifier = Modifier.testTag("chip_all")
                )
            }
            items(PropertyType.values()) { type ->
                val typeLabel = when (type) {
                    PropertyType.FLAT -> "Flats"
                    PropertyType.VILLA -> "Villas"
                    PropertyType.PLOT -> "Open Plots"
                    PropertyType.FARMLAND -> "Farm Land"
                    PropertyType.COMMERCIAL -> "Commercial"
                    PropertyType.RENTAL -> "Rentals"
                }
                FilterChip(
                    selected = selectedPropertyType == type,
                    onClick = { selectedPropertyType = type },
                    label = { Text(typeLabel) },
                    modifier = Modifier.testTag("chip_${type.name.lowercase()}")
                )
            }
        }

        // Listings List
        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.HomeWork,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "No properties match your selection.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Try a different area or search keyword.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    Text(
                        text = "Featured Telangana Listings",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                items(filteredList) { property ->
                    val isSaved = savedPropertyIds.contains(property.id)
                    PropertyListItemCard(
                        property = property,
                        isSaved = isSaved,
                        onToggleSave = { viewModel.toggleBookmark(property.id) },
                        onViewDetails = { selectedPropertyForDetails = property }
                    )
                }
            }
        }
    }

    // Modal Details Dialog & AI Assessment Form
    selectedPropertyForDetails?.let { property ->
        PropertyDetailModalDialog(
            property = property,
            viewModel = viewModel,
            isSaved = savedPropertyIds.contains(property.id),
            onToggleSave = { viewModel.toggleBookmark(property.id) },
            onDismiss = { selectedPropertyForDetails = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertyListItemCard(
    property: Property,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onViewDetails: () -> Unit
) {
    Card(
        onClick = onViewDetails,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("property_card_${property.id}"),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            // Gradient Header depicting type
            val gradientColors = when (property.type) {
                PropertyType.FLAT -> listOf(Color(0xFF005B4F), Color(0xFF008374))
                PropertyType.VILLA -> listOf(Color(0xFF5D4037), Color(0xFF8D6E63))
                PropertyType.PLOT -> listOf(Color(0xFF33691E), Color(0xFF558B2F))
                PropertyType.FARMLAND -> listOf(Color(0xFF1B5E20), Color(0xFF2E7D32))
                PropertyType.COMMERCIAL -> listOf(Color(0xFFE65100), Color(0xFFEF6C00))
                PropertyType.RENTAL -> listOf(Color(0xFF0D47A1), Color(0xFF1565C0))
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .background(Brush.horizontalGradient(gradientColors))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    // Type Badge
                    Surface(
                        color = Color.White.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = property.type.name,
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    // Bookmark
                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(100.dp))
                            .size(36.dp)
                            .testTag("bookmark_btn_${property.id}")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Save Property",
                            tint = if (isSaved) Color.Red else Color.White
                        )
                    }
                }
                // Location Short Layout on top of gradient
                Text(
                    text = property.city,
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.BottomStart)
                )
            }

            // Body
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = property.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = property.price,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = property.location,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Detail Specs row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SquareFoot,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(property.area, style = MaterialTheme.typography.bodySmall)
                    }

                    // Approval Chip
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = property.approvalType,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    if (property.reraApproved) {
                        Surface(
                            color = Color(0xFFD4EDDA),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "RERA Approved",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF155724),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertyDetailModalDialog(
    property: Property,
    viewModel: RealEstateViewModel,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onDismiss: () -> Unit
) {
    var showLeadForm by remember { mutableStateOf(false) }

    // Lead Form States
    var clientName by remember { mutableStateOf("") }
    var clientPhone by remember { mutableStateOf("") }
    var clientEmail by remember { mutableStateOf("") }
    var clientRemarks by remember { mutableStateOf("Interested in ${property.title} in ${property.location}. Please share pricing details.") }
    var showingLeadSuccess by remember { mutableStateOf(false) }

    // AI Assessment States
    val assessments by viewModel.assessmentResult.collectAsStateWithLifecycle()
    val loadingAssessments by viewModel.assessmentLoading.collectAsStateWithLifecycle()

    val currentAssessment = assessments[property.id] ?: ""
    val isAssessing = loadingAssessments[property.id] ?: false

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Diagonal header block representing property style
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.surface
                                )
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.align(Alignment.BottomStart)) {
                        Text(
                            text = property.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(4.dp))
                            Text(property.location, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .background(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                                RoundedCornerShape(100.dp)
                            )
                            .size(32.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                    }
                }

                // Core Property Info
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = property.price,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = property.area,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Landmarks & Connectivity:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    property.landmarks.forEach { landmark ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(landmark, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Description:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = property.description,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.15f
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // TS Details list
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Approval Authority", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(property.approvalType, style = MaterialTheme.typography.bodyMedium)
                            }
                            Divider(modifier = Modifier.padding(vertical = 6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("TS Stamp Duty Estimate", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(property.stampDutyEstimate, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.tertiary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // ==========================================
                    // EXTENSION: EXPERT AI QUALITY ASSESSMENT BLOCK (GEMINI)
                    // ==========================================
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.QueryStats,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "AI Valuation & Quality Check",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Analyze TS layout approval rules, regional infrastructure valuation trends, and generate custom tips using Gemini 3.5.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            if (currentAssessment.isEmpty() && !isAssessing) {
                                Button(
                                    onClick = { viewModel.runPropertyAIReview(property) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("run_ai_assessment_${property.id}"),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Analyze with Telangana Property AI")
                                }
                            } else if (isAssessing) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Evaluating HMDA/DTCP layouts...", style = MaterialTheme.typography.bodySmall)
                                }
                            } else {
                                // Renders markdown response
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = currentAssessment,
                                            style = MaterialTheme.typography.bodyMedium,
                                            lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.15f
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        OutlinedButton(
                                            onClick = { viewModel.runPropertyAIReview(property) },
                                            modifier = Modifier.fillMaxWidth(),
                                            contentPadding = PaddingValues(vertical = 4.dp)
                                        ) {
                                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Re-Analyze Layout")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // LEAD GENERATION BROKER FORM
                    if (!showLeadForm) {
                        Button(
                            onClick = { showLeadForm = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("btn_show_lead_form"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.ContactPhone, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Connect Verified TS Broker")
                        }
                    } else {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "Request Instant Callback",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    "We submit this lead to a verified local agent in ${property.city}.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                if (showingLeadSuccess) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.OfflinePin,
                                            contentDescription = null,
                                            modifier = Modifier.size(48.dp),
                                            tint = Color(0xFF2E7D32)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            "Lead Submitted Successfully!",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF2E7D32)
                                        )
                                        Text(
                                            "Our system saved this lead offline. View details on the Profile tab and check your phone for verification.",
                                            style = MaterialTheme.typography.bodySmall,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        OutlinedButton(onClick = {
                                            showingLeadSuccess = false
                                            showLeadForm = false
                                        }) {
                                            Text("Close Form")
                                        }
                                    }
                                } else {
                                    OutlinedTextField(
                                        value = clientName,
                                        onValueChange = { clientName = it },
                                        label = { Text("Your Name") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("lead_input_name")
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedTextField(
                                        value = clientPhone,
                                        onValueChange = { clientPhone = it },
                                        label = { Text("Telangana Contact Phone") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("lead_input_phone")
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedTextField(
                                        value = clientEmail,
                                        onValueChange = { clientEmail = it },
                                        label = { Text("Email (Optional)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("lead_input_email")
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedTextField(
                                        value = clientRemarks,
                                        onValueChange = { clientRemarks = it },
                                        label = { Text("Specific inquiries/Remarks") },
                                        maxLines = 3,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("lead_input_remarks")
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { showLeadForm = false },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Cancel")
                                        }
                                        Button(
                                            onClick = {
                                                if (clientName.trim().isNotEmpty() && clientPhone.trim().isNotEmpty()) {
                                                    viewModel.submitBrokerLead(
                                                        propertyId = property.id,
                                                        propertyTitle = property.title,
                                                        propertyPrice = property.price,
                                                        propertyLocation = property.location,
                                                        name = clientName,
                                                        phone = clientPhone,
                                                        email = clientEmail,
                                                        remarks = clientRemarks,
                                                        onSuccess = {
                                                            showingLeadSuccess = true
                                                            clientName = ""
                                                            clientPhone = ""
                                                            clientEmail = ""
                                                        }
                                                    )
                                                }
                                            },
                                            enabled = clientName.trim().isNotEmpty() && clientPhone.trim().isNotEmpty(),
                                            modifier = Modifier
                                                .weight(1.5f)
                                                .testTag("lead_submit_btn")
                                        ) {
                                            Text("Submit Lead")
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


// ==========================================
// TAB 2: SPECIALIZED AI DISCUSSION BOT (CHAT)
// ==========================================
@Composable
fun ChatTabScreen(
    viewModel: RealEstateViewModel,
    chatMessages: List<ChatMessageEntity>
) {
    var rawText by remember { mutableStateOf("") }
    val isThinking by viewModel.chatLoading.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        // Chat Thread
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (chatMessages.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.SupportAgent,
                        contentDescription = null,
                        modifier = Modifier.size(72.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Namaskaram! Telangana Property AI",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Ask me anything about buying flats, commercial plots, land registration processes, stamp duty (7.5%), DTCP / HMDA differences, or write listings. Over 100+ TS locations supported.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        "Frequently Asked Questions:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Chips for instant queries
                    viewModel.sampleChatTemplates.forEach { template ->
                        OutlinedCard(
                            onClick = { viewModel.sendChatMessage(template) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.HelpOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = template,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().testTag("chat_messages_list"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(chatMessages) { message ->
                        val isUser = message.role == "user"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 16.dp,
                                            topEnd = 16.dp,
                                            bottomStart = if (isUser) 16.dp else 2.dp,
                                            bottomEnd = if (isUser) 2.dp else 16.dp
                                        )
                                    )
                                    .background(
                                        if (isUser) MaterialTheme.colorScheme.secondaryContainer
                                        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                    )
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text(
                                        text = if (isUser) "You" else "Mana Property AI",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isUser) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = message.messageText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.15f
                                    )
                                }
                            }
                        }
                    }

                    if (isThinking) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(
                                            MaterialTheme.colorScheme.surfaceVariant,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .padding(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text("AI typing (Telugu layout analysis)...", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Input Dock
        Surface(
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .windowInsetsPadding(WindowInsets.ime),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    placeholder = { Text("Ask about HMDA, DTCP, or Land rules...") },
                    maxLines = 4,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_text_input"),
                    shape = RoundedCornerShape(24.dp)
                )

                IconButton(
                    onClick = {
                        if (rawText.trim().isNotEmpty()) {
                            viewModel.sendChatMessage(rawText)
                            rawText = ""
                        }
                    },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(100.dp))
                        .size(48.dp)
                        .testTag("send_chat_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send prompt",
                        tint = Color.White
                    )
                }
            }
        }
    }
}


// ==========================================
// TAB 3: AI LISTING WRITER & AD CREATOR TOOL
// ==========================================
@Composable
fun AdCopyTabScreen(
    viewModel: RealEstateViewModel
) {
    val clipboardManager: ClipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    val outputCopy by viewModel.generatedAdCopy.collectAsStateWithLifecycle()
    val isGenerating by viewModel.adCopyLoading.collectAsStateWithLifecycle()

    // Form states
    var propType by remember { mutableStateOf("Flat") }
    var propLocation by remember { mutableStateOf("") }
    var propAreaSize by remember { mutableStateOf("") }
    var propPriceEstimate by remember { mutableStateOf("") }
    var propLandmarksUsps by remember { mutableStateOf("") }
    var contactNoForAd by remember { mutableStateOf("") }

    val typesDropdown = listOf("Flat", "Villa", "Plot", "Farm Land", "Commercial", "Rental Home")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            "AI Real Estate Ad & Copy Writer",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "Generate premium WhatsApp posts, shortdescriptions, and caption hooks loaded with Telangana emojis and negotiation triggers.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Prop parameters builder:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Type Dropdown simulation
                Text("Property Categorization:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(typesDropdown) { type ->
                        val isSelected = propType == type
                        FilterChip(
                            selected = isSelected,
                            onClick = { propType = type },
                            label = { Text(type) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = propLocation,
                    onValueChange = { propLocation = it },
                    label = { Text("Telangana Location (e.g. Kokapet, Gachibowli)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ad_input_location")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = propAreaSize,
                        onValueChange = { propAreaSize = it },
                        label = { Text("Area Size (e.g. 200 Sq Yds)") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ad_input_area")
                    )

                    OutlinedTextField(
                        value = propPriceEstimate,
                        onValueChange = { propPriceEstimate = it },
                        label = { Text("Target Price (e.g. ₹60L)") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ad_input_price")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = propLandmarksUsps,
                    onValueChange = { propLandmarksUsps = it },
                    label = { Text("Key USPs & Landmarks (e.g. Near Metro, HMDA layout)") },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ad_input_landmarks")
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = contactNoForAd,
                    onValueChange = { contactNoForAd = it },
                    label = { Text("Contact Phone number for buyers") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ad_input_contact")
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (propLocation.trim().isNotEmpty() && propPriceEstimate.trim().isNotEmpty()) {
                            viewModel.generateAd(
                                type = propType,
                                location = propLocation,
                                area = propAreaSize,
                                keyLandmarks = propLandmarksUsps,
                                price = propPriceEstimate,
                                contactNum = contactNoForAd
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("btn_generate_ad_copy"),
                    enabled = propLocation.trim().isNotEmpty() && propPriceEstimate.trim().isNotEmpty()
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Drafting TS Material...")
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Build WhatsApp Listing Upgrade")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Generated Ad Copy view
        if (outputCopy.isNotEmpty()) {
            Text(
                "Your AI Marketing Copy Kit:",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedCard(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Upgrade Material Content", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        IconButton(onClick = {
                            clipboardManager.setText(AnnotatedString(outputCopy))
                            ToastHelper.show(context, "Copied entire marketing kit to clipboard!")
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy text")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = outputCopy,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.15f
                    )
                }
            }
        }
    }
}


// ==========================================
// TAB 4: CALCULATORS (STAMP DUTY & HOME LOAN)
// ==========================================
@Composable
fun CalculatorsTabScreen() {
    var calcTab by remember { mutableStateOf(0) } // 0: Stamp Duty, 1: Home Loan, 2: Loan Eligibility

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Text(
            "Telangana Financial Planners",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "Calculate offline local government registration taxes, estimate dynamic mortgage loan EMIs, and verify banking home loan eligibility.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(12.dp))

        TabRow(selectedTabIndex = calcTab) {
            Tab(selected = calcTab == 0, onClick = { calcTab = 0 }, modifier = Modifier.testTag("tab_stamp_duty")) {
                Text("Stamp Duty", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
            }
            Tab(selected = calcTab == 1, onClick = { calcTab = 1 }, modifier = Modifier.testTag("tab_home_loan_emi")) {
                Text("Loan EMI", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
            }
            Tab(selected = calcTab == 2, onClick = { calcTab = 2 }, modifier = Modifier.testTag("tab_loan_eligibility")) {
                Text("Eligibility", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (calcTab) {
            0 -> StampDutyCalculatorCard()
            1 -> HomeLoanEMICalculatorCard()
            2 -> LoanEligibilityCalculatorCard()
        }
    }
}

@Composable
fun StampDutyCalculatorCard() {
    var rawPropertyValue by remember { mutableStateOf("5000000") } // Default ₹50 Lakhs
    val propertyValue = rawPropertyValue.toDoubleOrNull() ?: 0.0

    // Telangana Registration Rates (Total: 7.5%)
    // Stamp Duty: 4%
    // Transfer Duty (Mutation): 1.5%
    // Registration Fee: 2%
    val stampDuty = propertyValue * 0.04
    val transferDuty = propertyValue * 0.015
    val registrationFee = propertyValue * 0.02
    val totalGovtTax = stampDuty + transferDuty + registrationFee

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 0
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Stamp Duty & Registration Estimator",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = rawPropertyValue,
                onValueChange = { rawPropertyValue = it },
                label = { Text("Property Final/Market Value (INR ₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calc_input_property_value")
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Telangana Registration Cost Breakdown:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Stamp Duty (4.0%):", style = MaterialTheme.typography.bodyMedium)
                Text(currencyFormat.format(stampDuty), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Transfer Duty (1.5%):", style = MaterialTheme.typography.bodyMedium)
                Text(currencyFormat.format(transferDuty), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Registration Fee (2.0%):", style = MaterialTheme.typography.bodyMedium)
                Text(currencyFormat.format(registrationFee), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            }

            Divider(modifier = Modifier.padding(vertical = 12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Total Registration Cost (7.5%):",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = currencyFormat.format(totalGovtTax),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Guideline: Registration is calculated on either the Government Guideline Value or actual purchase agreement value (whichever is higher). Verify layout registration availability via Dharani Portal or EC.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
fun HomeLoanEMICalculatorCard() {
    var rawAmount by remember { mutableStateOf("4000000") } // ₹40 Lakhs
    var rawRate by remember { mutableStateOf("8.5") } // 8.5%
    var rawTenure by remember { mutableStateOf("20") } // 20 years

    val amount = rawAmount.toDoubleOrNull() ?: 0.0
    val rate = rawRate.toDoubleOrNull() ?: 0.0
    val tenureYears = rawTenure.toDoubleOrNull() ?: 0.0

    // EMI Calculation formula
    // Monthly rate = r / (12 * 100)
    // Months = y * 12
    // EMI = [P x r x (1+r)^N] / [(1+r)^N - 1]
    val monthlyRate = (rate / 12) / 100
    val totalMonths = tenureYears * 12

    val emi = if (amount > 0 && monthlyRate > 0 && totalMonths > 0) {
        (amount * monthlyRate * Math.pow(1 + monthlyRate, totalMonths)) / (Math.pow(1 + monthlyRate, totalMonths) - 1)
    } else {
        0.0
    }

    val totalPayable = if (emi > 0) emi * totalMonths else 0.0
    val totalInterest = if (totalPayable > 0) totalPayable - amount else 0.0

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 0
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "EMI Mortgage Calculator",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = rawAmount,
                onValueChange = { rawAmount = it },
                label = { Text("Loan Principal Amount (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calc_input_loan_amount")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = rawRate,
                    onValueChange = { rawRate = it },
                    label = { Text("Interest Rate (% p.a.)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("calc_input_interest_rate")
                )

                OutlinedTextField(
                    value = rawTenure,
                    onValueChange = { rawTenure = it },
                    label = { Text("Tenure (Years)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("calc_input_tenure")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.08f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("ESTIMATED MONTHLY EMI", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${currencyFormat.format(emi)} / mo",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Principal Loan:", style = MaterialTheme.typography.bodyMedium)
                Text(currencyFormat.format(amount), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total Interest Payable:", style = MaterialTheme.typography.bodyMedium)
                Text(currencyFormat.format(totalInterest), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total Overall Payable:", style = MaterialTheme.typography.bodyMedium)
                Text(currencyFormat.format(totalPayable), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanEligibilityCalculatorCard() {
    var rawIncome by remember { mutableStateOf("80000") } // monthly net income
    var rawDebts by remember { mutableStateOf("15000") } // existing monthly debt
    var rawRate by remember { mutableStateOf("8.5") } // interest rate
    var rawTenure by remember { mutableStateOf("20") } // tenure years
    var selectedFoirIndex by remember { mutableStateOf(1) } // Default 55% FOIR

    val foirValues = listOf(0.50, 0.55, 0.60)
    val foirLabels = listOf("50% (Conservative)", "55% (Moderate)", "60% (Aggressive)")
    val foirValue = foirValues[selectedFoirIndex]

    val monthlyIncome = rawIncome.toDoubleOrNull() ?: 0.0
    val existingDebts = rawDebts.toDoubleOrNull() ?: 0.0
    val interestRate = (rawRate.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
    val tenureYears = (rawTenure.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 50.0) // Cap tenure at 50 years to prevent numeric overflow

    // Net disposable income for EMI under FOIR guideline
    val maxTotalEmiAllowed = monthlyIncome * foirValue
    val netAffordableEmi = (maxTotalEmiAllowed - existingDebts).coerceAtLeast(0.0)

    val monthlyRate = (interestRate / 12) / 100
    val totalMonths = tenureYears * 12

    // principal loan = P = (EMI * [(1+r)^N - 1]) / (r * (1+r)^N)
    var eligibleLoanAmount = if (netAffordableEmi > 0 && monthlyRate > 0 && totalMonths > 0) {
        val calculated = (netAffordableEmi * (Math.pow(1 + monthlyRate, totalMonths) - 1)) / (monthlyRate * Math.pow(1 + monthlyRate, totalMonths))
        if (calculated.isNaN() || calculated.isInfinite()) 0.0 else calculated
    } else {
        0.0
    }
    eligibleLoanAmount = eligibleLoanAmount.coerceIn(0.0, 1_000_000_000.0) // Limit to ₹100 Crores max for safety

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 0
    }

    // Helper to format in lakhs or crores if large
    val formattedLakhsOrCrores = when {
        eligibleLoanAmount >= 10000000 -> {
            val crores = eligibleLoanAmount / 10000000
            String.format(Locale.US, "₹%.2f Crores", crores)
        }
        eligibleLoanAmount >= 100000 -> {
            val lakhs = eligibleLoanAmount / 100000
            String.format(Locale.US, "₹%.2f Lakhs", lakhs)
        }
        else -> currencyFormat.format(eligibleLoanAmount)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Home Loan Eligibility Estimator",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))

            // net monthly income
            OutlinedTextField(
                value = rawIncome,
                onValueChange = { rawIncome = it },
                label = { Text("Your Net Monthly Income (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calc_input_monthly_income")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // existing monthly debts
            OutlinedTextField(
                value = rawDebts,
                onValueChange = { rawDebts = it },
                label = { Text("Existing Monthly EMIs / Debts (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calc_input_existing_debts")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // FOIR Selector Rows
            Text(
                text = "Fixed Obligation to Income Ratio (FOIR):",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                foirValues.forEachIndexed { index, value ->
                    val isSelected = selectedFoirIndex == index
                    val textPercentage = "${(value * 100).toInt()}%"
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedFoirIndex = index },
                        label = { Text(textPercentage) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chip_foir_${(value * 100).toInt()}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
            Text(
                text = "FOIR tier chosen: ${foirLabels[selectedFoirIndex]}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = rawRate,
                    onValueChange = { rawRate = it },
                    label = { Text("Interest Rate (% p.a.)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("calc_input_eligibility_interest_rate")
                )

                OutlinedTextField(
                    value = rawTenure,
                    onValueChange = { rawTenure = it },
                    label = { Text("Tenure (Years)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("calc_input_eligibility_tenure")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Eligible Outcome Section
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.20f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("MAXIMUM HOME LOAN ELIGIBILITY ESTIMATE", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formattedLakhsOrCrores,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "(Appx. ${currencyFormat.format(eligibleLoanAmount)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Breakdown
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("FOIR Max Monthly EMI Limit:", style = MaterialTheme.typography.bodyMedium)
                Text(currencyFormat.format(maxTotalEmiAllowed), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Less Net Existing Monthly EMIs:", style = MaterialTheme.typography.bodyMedium)
                Text("- ${currencyFormat.format(existingDebts)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.error)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Max Affordable New Home EMI:", style = MaterialTheme.typography.bodyMedium)
                Text(currencyFormat.format(netAffordableEmi), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            // Health check indicators based on disposable income
            val ratio = if (monthlyIncome > 0) existingDebts / monthlyIncome else 0.0
            val (statusText, statusColor, statusDesc) = when {
                ratio > 0.5 -> Triple("High Debt Ratio", Color(0xFFC62828), "Your current monthly debt is >50% of your income. Eligibility is highly restricted. Try paying off older debts.")
                ratio > 0.3 -> Triple("Moderate Debt Ratio", Color(0xFFE65100), "Deductions of 30-50% exist. Moderate eligibility. Consider adding a co-applicant to boost score.")
                else -> Triple("Excellent Debt Status", Color(0xFF2E7D32), "Low debt burden (<30% of income). Banks will look very favorably on your loan application!")
            }

            Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
                Icon(
                    imageVector = when {
                        ratio > 0.5 -> Icons.Default.Warning
                        ratio > 0.3 -> Icons.Default.TrendingFlat
                        else -> Icons.Default.CheckCircle
                    },
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(statusText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = statusColor)
                    Text(statusDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "TS Bank Tip: A high CIBIL score (750+), stable salary/ITR statements in Telangana (Hyderabad, Warangal directories), and HMDA/RERA-approved layouts dramatically ease home loan disbursals.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}


// ==========================================
// TAB 5: SAVED BOOKMARKS & SUBMITTED LEADS
// ==========================================
@Composable
fun ProfileTabScreen(
    viewModel: RealEstateViewModel,
    inquiries: List<com.example.data.local.InquiryEntity>,
    savedPropertyIds: List<String>
) {
    var profileSectionTab by remember { mutableStateOf(0) } // 0: Leads, 1: Bookmarks
    val context = LocalContext.current

    val bookmarkedProperties = viewModel.propertiesList.filter { savedPropertyIds.contains(it.id) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // User Title Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(100.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("My Telangana Portfolio", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Local leads tracker & bookmarks", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Sub tabs
        TabRow(selectedTabIndex = profileSectionTab) {
            Tab(selected = profileSectionTab == 0, onClick = { profileSectionTab = 0 }) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.ContactMail,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (profileSectionTab == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Sent Inquiries (${inquiries.size})", fontWeight = FontWeight.Bold)
                }
            }
            Tab(selected = profileSectionTab == 1, onClick = { profileSectionTab = 1 }) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (profileSectionTab == 1) Color.Red else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Bookmarks (${bookmarkedProperties.size})", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (profileSectionTab == 0) {
            // Sent Lead List from Room database
            if (inquiries.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.MailOutline,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "No Submitted inquiries yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Inquire about listed properties to submit local leads.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth().testTag("sent_leads_list"),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(inquiries) { lead ->
                        var showDetailsOfLead by remember { mutableStateOf(false) }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("lead_id_${lead.id}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = lead.propertyTitle,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = lead.propertyLocation,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(
                                        onClick = { viewModel.deleteInquiry(lead.id) },
                                        modifier = Modifier.size(36.dp).testTag("delete_lead_btn_${lead.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Cancel Inquiry",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Divider(modifier = Modifier.padding(vertical = 8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Lead Name: ${lead.userName}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                    Text("Status: Pending", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }

                                Text(
                                    text = "Submitted Lead: ${SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(lead.timestamp))}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )

                                if (showDetailsOfLead) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("Phone: ${lead.userPhone}", style = MaterialTheme.typography.bodySmall)
                                    Text("Email: ${lead.userEmail.ifEmpty { "N/A" }}", style = MaterialTheme.typography.bodySmall)
                                    Text("Remarks: ${lead.remarks}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                                }

                                TextButton(
                                    onClick = { showDetailsOfLead = !showDetailsOfLead },
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text(if (showDetailsOfLead) "Hide info" else "Show submitted info")
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Bookmarks Sub list
            if (bookmarkedProperties.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = Color.Red.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "No bookmarked properties.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Explore Listings and tap interest heart icon.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(bookmarkedProperties) { property ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            onClick = { /* Open detailed directly or keep list simple */ },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(property.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text(property.location, style = MaterialTheme.typography.bodySmall)
                                    Text(property.price, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                                }
                                IconButton(onClick = { viewModel.toggleBookmark(property.id) }) {
                                    Icon(Icons.Filled.Favorite, contentDescription = null, tint = Color.Red)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// --- Helper Toast Class ---
object ToastHelper {
    fun show(context: android.content.Context, msg: String) {
        android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
    }
}
