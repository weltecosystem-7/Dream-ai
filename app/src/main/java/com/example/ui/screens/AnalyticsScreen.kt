package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Delete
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WorkspaceRepository
import com.example.data.db.WorkspaceArtifact
import com.example.ui.components.CanvasSparkChart
import com.example.ui.components.GlassCard
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GlassDark
import com.example.ui.theme.HotPink
import com.example.ui.theme.SpaceDark
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    repository: WorkspaceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val savedArtifactsState = repository.allArtifacts.collectAsState(initial = emptyList())
    val artifacts = savedArtifactsState.value

    // Compute stats
    val totalCreations = artifacts.size
    val codeCount = artifacts.count { it.type == "code" || it.type == "website" }
    val brandCount = artifacts.count { it.type == "branding" || it.type == "logo" }
    val sheetCount = artifacts.count { it.type == "spreadsheet" }
    val chatCount = artifacts.count { it.type == "chat" }

    var selectedArtifactForDetail by remember { mutableStateOf<WorkspaceArtifact?>(null) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("PLATFORM METRICS & REPO", fontSize = 17.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = SpaceDark,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SpaceDark)
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Metrics Stats Grid
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("TOTAL LOCAL ARTIFACTS", color = HotPink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("$totalCreations Saved", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    }

                    // Spark chart of total creations saved over time
                    Box(modifier = Modifier.size(100.dp, 40.dp)) {
                        CanvasSparkChart(
                            data = listOf(1f, 3f, 2f, 5f, 4f, 8f, 7f, 10f),
                            modifier = Modifier.fillMaxSize(),
                            color = HotPink
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Divider(color = Color(0x1FA78BFA), thickness = 0.5.dp)
                Spacer(modifier = Modifier.height(14.dp))

                // Segmented Resource Bar
                Text(
                    text = "RESOURCE DENSITY SEGMENTATION BARS",
                    color = ElectricCyan,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                if (totalCreations > 0) {
                    val codePct = codeCount.toFloat() / totalCreations
                    val brandPct = brandCount.toFloat() / totalCreations
                    val sheetPct = sheetCount.toFloat() / totalCreations
                    val chatPct = chatCount.toFloat() / totalCreations

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color(0xFF2E2E3E))
                    ) {
                        if (codePct > 0) {
                            Box(modifier = Modifier.weight(codePct).fillMaxHeight().background(ElectricCyan))
                        }
                        if (brandPct > 0) {
                            Box(modifier = Modifier.weight(brandPct).fillMaxHeight().background(HotPink))
                        }
                        if (sheetPct > 0) {
                            Box(modifier = Modifier.weight(sheetPct).fillMaxHeight().background(Color(0xFF10B981)))
                        }
                        if (chatPct > 0) {
                            Box(modifier = Modifier.weight(chatPct).fillMaxHeight().background(Color(0xFFF59E0B)))
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color(0xFF2E2E3E))
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Breakdown stats with detailed progress bars
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val itemsList = listOf(
                        Triple("Code/Web", codeCount, ElectricCyan),
                        Triple("Brand Kits", brandCount, HotPink),
                        Triple("Spreadsheets", sheetCount, Color(0xFF10B981)),
                        Triple("Chats", chatCount, Color(0xFFF59E0B))
                    )

                    itemsList.forEach { (label, count, color) ->
                        val ratio = if (totalCreations > 0) count.toFloat() / totalCreations else 0f
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                    )
                                    Text(label, color = MutedSlate, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                                }
                                Text(
                                    text = "$count (${(ratio * 100).toInt()}%)",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            // Progress bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color(0x14FFFFFF))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(if (ratio > 0f) ratio else 0.001f)
                                        .fillMaxHeight()
                                        .background(color)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Saved Repository Items Title
            Text(
                text = "PERSISTED LOCAL REPOSITORY",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MutedSlate,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Database Repository List
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (artifacts.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, tint = MutedSlate, modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No saved artifacts found.", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Go to the workshops and save your creations.", color = MutedSlate, fontSize = 11.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(artifacts) { artifact ->
                            val colorScheme = when (artifact.type) {
                                "code", "website" -> ElectricCyan
                                "branding", "logo" -> HotPink
                                "spreadsheet" -> Color(0xFF10B981)
                                "chat" -> Color(0xFFF59E0B)
                                else -> CyberViolet
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GlassDark)
                                    .border(0.5.dp, colorScheme.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                    .clickable { selectedArtifactForDetail = artifact }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    // Bullet representation of item type
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(colorScheme)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column {
                                        Text(
                                            text = artifact.title,
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Type: ${artifact.type.uppercase()} | Saved via local Room DB",
                                            color = MutedSlate,
                                            fontSize = 10.sp
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = "View detail",
                                        tint = MutedSlate,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    IconButton(
                                        onClick = {
                                            coroutineScope.launch {
                                                repository.deleteArtifactById(artifact.id)
                                                if (selectedArtifactForDetail?.id == artifact.id) {
                                                    selectedArtifactForDetail = null
                                                }
                                            }
                                        },
                                        modifier = Modifier.testTag("delete_artifact_${artifact.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Delete,
                                            contentDescription = "Delete",
                                            tint = Color(0xFFEF4444),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Detail Panel bottom sheet popup simulation
            AnimatedVisibility(
                visible = selectedArtifactForDetail != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                selectedArtifactForDetail?.let { artifact ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.75f)
                            .testTag("artifact_detail_panel")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "METADATA REPO INSPECTOR",
                                color = CyberViolet,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { selectedArtifactForDetail = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                            }
                        }

                        Text(
                            text = artifact.title,
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "PERSISTED SCHEMA FIELD: ${artifact.type.uppercase()}",
                            color = MutedSlate,
                            fontSize = 10.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF0D0A1B))
                                .padding(10.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = artifact.content,
                                color = Color(0xFFCBD5E1),
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
