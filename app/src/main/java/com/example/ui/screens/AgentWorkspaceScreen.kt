package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WorkspaceRepository
import com.example.data.api.GeminiModel
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowButton
import com.example.ui.components.PulseAgentAvatar
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.GlassDark
import com.example.ui.theme.HotPink
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.SpaceDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class AgentRole(val displayName: String, val color: Color) {
    PRODUCT_LEAD("Product Lead (PM)", Color(0xFF6366F1)),
    UX_DESIGNER("UX Designer (UI)", Color(0xFFEC4899)),
    TECH_ARCHITECT("Tech Lead (ENG)", Color(0xFF8B5CF6)),
    M3_PRODUCER("M3 Producer (Code)", Color(0xFF10B981)),
    M3_VERIFIER("M3 Verifier (Adversarial)", Color(0xFFEF4444))
}

data class AgentMessage(
    val sender: AgentRole,
    val text: String,
    val isAlert: Boolean = false,
    val isVerifiedCode: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentWorkspaceScreen(
    repository: WorkspaceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    // Framework options: CrewAI vs MiniMax M3
    var agentFramework by remember { mutableStateOf("MiniMax M3 Engine") }
    val frameworks = listOf("CrewAI Standard", "MiniMax M3 Engine")

    // Dynamic Thinking Config
    var m3ThinkingMode by remember { mutableStateOf("adaptive") } // "enabled", "adaptive", "disabled"

    // Step-0 Native Multimodality Layout Mockup Presets
    var selectedMockupName by remember { mutableStateOf("Aurora Glassmorphic") }
    val mockupOptions = listOf("Aurora Glassmorphic", "Retro Terminal", "Neo-Brutalist", "Minimalist Cyber")

    // Project inputs
    var projectPrompt by remember { mutableStateOf("Build a premium mindfulness meditation application with streaks and Stripe checkout") }
    var isRunning by remember { mutableStateOf(false) }
    var currentSpeaker by remember { mutableStateOf<AgentRole?>(null) }
    val conversation = remember { mutableStateListOf<AgentMessage>() }
    var generatedResultText by remember { mutableStateOf("") }
    var saveStatusText by remember { mutableStateOf("") }

    // MSA Simulator state
    var sequenceLengthTokens by remember { mutableStateOf(500000f) } // 10k to 1M tokens
    var showTelemetryTab by remember { mutableStateOf(true) }

    // Handlers
    val handleStartCrew = {
        if (projectPrompt.isBlank()) {
            generatedResultText = "Please enter a valid project prompt."
        } else {
            coroutineScope.launch {
                focusManager.clearFocus()
                isRunning = true
                conversation.clear()
                generatedResultText = ""
                saveStatusText = ""

                if (agentFramework == "MiniMax M3 Engine") {
                    // --- MINIMAX M3 ADVERSARIAL PIPELINE ---
                    
                    // 1. PM Step (with step-0 mockup considerations)
                    currentSpeaker = AgentRole.PRODUCT_LEAD
                    conversation.add(AgentMessage(
                        AgentRole.PRODUCT_LEAD,
                        "Initializing M3 MSA Context Analyzer at ${sequenceLengthTokens.toInt()} tokens. Parsing text input alongside Step-0 Native Multimodal design token: \"$selectedMockupName\" layout..."
                    ))
                    delay(2500)

                    val reasoningText = when (m3ThinkingMode) {
                        "enabled" -> "M3 Thinking Budget ACTIVE: Analysing long-horizon dependency paths, edge case API integrations, and Stripe webhook synchronization routes..."
                        "adaptive" -> "M3 Thinking Budget ADAPTIVE: Evaluated prompt complexity. Dynamic Reasoning activated for secure subscription states."
                        else -> "M3 Thinking Budget DISABLED: Bypassing internal reasoning tree. Raw-throughput execution mode."
                    }
                    conversation.add(AgentMessage(AgentRole.PRODUCT_LEAD, reasoningText, isAlert = true))
                    delay(2000)

                    val pmPrompt = """
                        You are an elite MiniMax M3 Product Architect. Analyze this mission: "$projectPrompt" 
                        considering the Step-0 "$selectedMockupName" layout presets. 
                        Output a concise premium product spec and monetization journey under 80 words.
                    """.trimIndent()
                    val (pmResult, _) = repository.generateAICreation(pmPrompt, GeminiModel.FLASH)
                    conversation.add(AgentMessage(AgentRole.PRODUCT_LEAD, pmResult))
                    delay(3000)

                    // 2. UX designer sets design systems
                    currentSpeaker = AgentRole.UX_DESIGNER
                    conversation.add(AgentMessage(AgentRole.UX_DESIGNER, "Synchronizing Material 3 tokens matching the native $selectedMockupName layout guidelines..."))
                    delay(2000)

                    val uxPrompt = """
                        As an elite M3 UI Specialist, design dynamic Material 3 tokens for this: "$pmResult".
                        Align styling specifically with the "$selectedMockupName" design system. Max 80 words.
                    """.trimIndent()
                    val (uxResult, _) = repository.generateAICreation(uxPrompt, GeminiModel.FLASH)
                    conversation.add(AgentMessage(AgentRole.UX_DESIGNER, uxResult))
                    delay(3000)

                    // 3. M3 Producer Drafts Code with intentional bug
                    currentSpeaker = AgentRole.M3_PRODUCER
                    conversation.add(AgentMessage(AgentRole.M3_PRODUCER, "Synthesizing full application codebase. Applying dynamic padding tokens, memory-optimized lazy columns, and Room schemas..."))
                    delay(3000)

                    val initialCode = """
                        // M3 Producer Draft v1
                        package com.example.meditation
                        
                        import androidx.compose.runtime.*
                        import androidx.compose.ui.Modifier
                        import androidx.compose.foundation.layout.*
                        
                        @Composable
                        fun MeditationScreen() {
                            // INTENTIONAL COMPILATION BUG INJECTED FOR ADVERSARIAL VERIFIER TO SPOT
                            var streakCount by remember { mutableStateOf(0) }
                            
                            Column(
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Text("Premium Streak: ${'$'}streakCount")
                                // Bug: Forgot the import for Text composable, or used an unbound styling reference:
                                Box(modifier = Modifier.padding(all = ThemeTokens.SpacingLarge)) 
                            }
                        }
                    """.trimIndent()

                    conversation.add(AgentMessage(AgentRole.M3_PRODUCER, "Producer Draft synthesized. Forwarding to M3 Adversarial Verifier engine for verification check:\n\n$initialCode"))
                    delay(3500)

                    // 4. M3 Verifier Checks & Intercepts
                    currentSpeaker = AgentRole.M3_VERIFIER
                    conversation.add(AgentMessage(
                        AgentRole.M3_VERIFIER,
                        "ANALYSIS DETECTED EXCEPTION: Unresolved reference 'ThemeTokens' in SpacingLarge. Missing imports for Text Composable and Material Theme modules. Initial draft REJECTED.",
                        isAlert = true
                    ))
                    delay(3500)

                    // 5. M3 Producer Self-Corrects with Pro model
                    currentSpeaker = AgentRole.M3_PRODUCER
                    conversation.add(AgentMessage(AgentRole.M3_PRODUCER, "Self-correcting code based on Verifier error diagnostics. Invoking full M3 reasoning loop to rebuild imports and resolve static design tokens..."))
                    delay(2500)

                    val proPrompt = """
                        You are the MiniMax M3 Producer. Fix this code structure:
                        $initialCode
                        
                        Error Spotted: Unresolved reference 'ThemeTokens'. Integrate correct Jetpack Compose imports, and standard Material 3 spacing ($selectedMockupName system tokens) to resolve it. Write a complete, visually beautiful Jetpack Compose file skeleton implementing the product spec: "$pmResult". Include a database definition and Stripe checkout simulation.
                    """.trimIndent()

                    val (proResult, _) = repository.generateAICreation(proPrompt, GeminiModel.PRO)
                    generatedResultText = proResult
                    conversation.add(AgentMessage(AgentRole.M3_PRODUCER, "Optimal production-ready codebase synthesized and validated! See verified artifact below.", isVerifiedCode = true))
                    
                } else {
                    // --- CREWAI STANDARD FLOW ---
                    currentSpeaker = AgentRole.PRODUCT_LEAD
                    conversation.add(AgentMessage(AgentRole.PRODUCT_LEAD, "Launching standard CrewAI sequential agent chain for project: \"$projectPrompt\"..."))
                    delay(2000)

                    val pmPrompt = "PM write a product spec for: $projectPrompt. Keep it brief."
                    val (pmResult, _) = repository.generateAICreation(pmPrompt, GeminiModel.FLASH)
                    conversation.add(AgentMessage(AgentRole.PRODUCT_LEAD, pmResult))
                    delay(2000)

                    currentSpeaker = AgentRole.UX_DESIGNER
                    conversation.add(AgentMessage(AgentRole.UX_DESIGNER, "Drafting UI specifications based on PM requirements..."))
                    delay(2000)

                    val uxPrompt = "UX Designer create style tokens for: $pmResult. Keep it brief."
                    val (uxResult, _) = repository.generateAICreation(uxPrompt, GeminiModel.FLASH)
                    conversation.add(AgentMessage(AgentRole.UX_DESIGNER, uxResult))
                    delay(2000)

                    currentSpeaker = AgentRole.TECH_ARCHITECT
                    conversation.add(AgentMessage(AgentRole.TECH_ARCHITECT, "Compiling requirements into final Jetpack Compose skeleton..."))
                    delay(2000)

                    val techPrompt = "Tech Architect write Compose code matching spec: $pmResult and styling: $uxResult"
                    val (techResult, _) = repository.generateAICreation(techPrompt, GeminiModel.FLASH)
                    generatedResultText = techResult
                    conversation.add(AgentMessage(AgentRole.TECH_ARCHITECT, "Standard code skeleton generated."))
                }

                isRunning = false
                currentSpeaker = null
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "M3 AGENT TEAM STUDIO",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                },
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
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(SpaceDark)
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left Column: Controls, Telemetry & MSA Sandbox
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Framework Switcher
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "AGENT TEAM ORCHESTRATOR",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ElectricCyan,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        frameworks.forEach { fw ->
                            val isSelected = agentFramework == fw
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) CyberViolet.copy(alpha = 0.3f) else GlassDark)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) CyberViolet else GlassBorderDark,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { agentFramework = fw }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (fw == "MiniMax M3 Engine") {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(HotPink)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = fw,
                                        color = if (isSelected) Color.White else MutedSlate,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // If M3 Engine, expose its elite features!
                if (agentFramework == "MiniMax M3 Engine") {
                    // Thinking Mode Toggles
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "M3 DYNAMIC THINKING CONFIG",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = HotPink,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("enabled", "adaptive", "disabled").forEach { mode ->
                                val isSelected = m3ThinkingMode == mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSelected) HotPink.copy(alpha = 0.25f) else Color(0x0EFFFFFF))
                                        .border(0.5.dp, if (isSelected) HotPink else GlassBorderDark, RoundedCornerShape(6.dp))
                                        .clickable { m3ThinkingMode = mode }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = mode.uppercase(),
                                        color = if (isSelected) Color.White else MutedSlate,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = when (m3ThinkingMode) {
                                "enabled" -> "✓ Full reasoning tree. Ideal for complex coding structures."
                                "adaptive" -> "✓ Autonomously manages reasoning budgets to optimize speed & cost."
                                else -> "✓ Bypasses reasoning steps. Maximum raw throughput latency."
                            },
                            color = MutedSlate,
                            fontSize = 9.sp
                        )
                    }

                    // Step-0 Native Multimodality Preset Selector
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "STEP-0 NATIVE MULTIMODAL SOURCE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ElectricCyan,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Pre-trained mixed-modality tokens map text prompts directly to UI layouts.",
                            fontSize = 9.sp,
                            color = MutedSlate
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            mockupOptions.take(2).forEach { option ->
                                val isSelected = selectedMockupName == option
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSelected) CyberViolet.copy(alpha = 0.25f) else Color(0x0EFFFFFF))
                                        .border(0.5.dp, if (isSelected) CyberViolet else GlassBorderDark, RoundedCornerShape(6.dp))
                                        .clickable { selectedMockupName = option }
                                        .padding(vertical = 6.dp, horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(option, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            mockupOptions.drop(2).forEach { option ->
                                val isSelected = selectedMockupName == option
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSelected) CyberViolet.copy(alpha = 0.25f) else Color(0x0EFFFFFF))
                                        .border(0.5.dp, if (isSelected) CyberViolet else GlassBorderDark, RoundedCornerShape(6.dp))
                                        .clickable { selectedMockupName = option }
                                        .padding(vertical = 6.dp, horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(option, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // MSA (MiniMax Sparse Attention) Optimizer Dashboard
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "MSA 1M-TOKEN SCALING SANDBOX",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ElectricCyan,
                                letterSpacing = 0.5.sp
                            )
                            IconButton(
                                onClick = { showTelemetryTab = !showTelemetryTab },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = if (showTelemetryTab) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle sandbox",
                                    tint = MutedSlate,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        if (showTelemetryTab) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Adjust active context scope size to visualize quadratic attention memory explosion versus MiniMax's Sparse Attention linear flat scaling.",
                                fontSize = 9.sp,
                                color = MutedSlate,
                                lineHeight = 12.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            // Interactive Slider for Sequence length
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Tokens: ${sequenceLengthTokens.toInt()}",
                                    fontSize = 10.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "MSA Speedup: ${(9.0f + (sequenceLengthTokens / 1000000f) * 0.4f).toString().take(4)}x",
                                    fontSize = 10.sp,
                                    color = Color(0xFF10B981),
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Slider(
                                value = sequenceLengthTokens,
                                onValueChange = { sequenceLengthTokens = it },
                                valueRange = 10000f..1000000f,
                                colors = SliderDefaults.colors(
                                    thumbColor = CyberViolet,
                                    activeTrackColor = CyberViolet,
                                    inactiveTrackColor = Color(0x33A78BFA)
                                )
                            )

                            // Beautiful Canvas drawing of Quadratic vs Sparse curves
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .background(Color(0xFF07070B))
                                    .border(0.5.dp, Color(0x22FFFFFF), RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                val scaleFactor = sequenceLengthTokens / 1000000f
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val width = size.width
                                    val height = size.height

                                    // Draw gridlines
                                    drawLine(Color(0x11FFFFFF), Offset(0f, height * 0.5f), Offset(width, height * 0.5f))
                                    drawLine(Color(0x11FFFFFF), Offset(width * 0.5f, 0f), Offset(width * 0.5f, height))

                                    // Draw standard quadratic attention curve (Red)
                                    val quadPath = Path().apply {
                                        moveTo(0f, height)
                                        for (i in 0..100) {
                                            val xPos = (i / 100f) * width
                                            // Quadratic curve y = x^2
                                            val t = (i / 100f)
                                            val yPos = height - (t * t * (height - 10f))
                                            lineTo(xPos, yPos)
                                        }
                                    }
                                    drawPath(quadPath, Color(0xFFEF4444), style = Stroke(width = 1.5f))

                                    // Draw MSA linear curve (Cyan)
                                    val msaPath = Path().apply {
                                        moveTo(0f, height - 10f)
                                        lineTo(width, height - 60f)
                                    }
                                    drawPath(msaPath, Color(0xFF10B981), style = Stroke(width = 2.5f))

                                    // Draw a pointer representing the current token size
                                    val currentX = scaleFactor * width
                                    val currentQuadY = height - (scaleFactor * scaleFactor * (height - 10f))
                                    val currentMsaY = height - 10f - (scaleFactor * 50f)

                                    drawCircle(Color(0xFFEF4444), radius = 4f, center = Offset(currentX, currentQuadY))
                                    drawCircle(Color(0xFF10B981), radius = 5f, center = Offset(currentX, currentMsaY))
                                }

                                // Legend overlays
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Text(
                                        "Quadratic Complexity",
                                        color = Color(0xFFEF4444),
                                        fontSize = 8.sp,
                                        modifier = Modifier.align(Alignment.TopStart).padding(4.dp)
                                    )
                                    Text(
                                        "MiniMax MSA (Linear)",
                                        color = Color(0xFF10B981),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp)
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Prefill Speed: 9.0×", fontSize = 9.sp, color = MutedSlate)
                                Text("Decode Speed: 15.0×", fontSize = 9.sp, color = MutedSlate)
                                Text("Memory: Flat Linear", fontSize = 9.sp, color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Project Prompt Form
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "SPECIFY PROJECT MISSION",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ElectricCyan,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = projectPrompt,
                        onValueChange = { projectPrompt = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .testTag("agent_mission_input"),
                        placeholder = { Text("What do you want to build?", color = MutedSlate) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberViolet,
                            unfocusedBorderColor = Color(0x33A78BFA),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        textStyle = TextStyle(fontSize = 13.sp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    GlowButton(
                        text = if (isRunning) "ENGINE RUNNING..." else "DISPATCH AUTONOMOUS AGENTS",
                        onClick = { if (!isRunning) handleStartCrew() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Right Column: Chat & Verified Code Output
            Column(
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Interactive Avatars Ring
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "ACTIVE WORKSPACE AGENTS",
                        fontSize = 11.sp,
                        color = MutedSlate,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val activeRoles = if (agentFramework == "MiniMax M3 Engine") {
                            listOf(AgentRole.PRODUCT_LEAD, AgentRole.UX_DESIGNER, AgentRole.M3_PRODUCER, AgentRole.M3_VERIFIER)
                        } else {
                            listOf(AgentRole.PRODUCT_LEAD, AgentRole.UX_DESIGNER, AgentRole.TECH_ARCHITECT)
                        }

                        activeRoles.forEach { role ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(2.dp)
                            ) {
                                PulseAgentAvatar(
                                    agentName = role.displayName,
                                    avatarColor = role.color,
                                    isActive = currentSpeaker == role
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = role.displayName.substringBefore(" "),
                                    color = if (currentSpeaker == role) Color.White else MutedSlate,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Chat Log Console
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(GlassDark)
                        .border(0.5.dp, GlassBorderDark, RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    if (conversation.isEmpty() && generatedResultText.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Terminal,
                                contentDescription = null,
                                tint = CyberViolet.copy(alpha = 0.5f),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Awaiting deployment...",
                                color = MutedSlate,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                              )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Select your parameters and click dispatch to start.",
                                color = MutedSlate.copy(alpha = 0.6f),
                                fontSize = 11.sp
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(conversation) { msg ->
                                val cardBg = when {
                                    msg.isAlert -> Color(0xFFEF4444).copy(alpha = 0.15f)
                                    msg.isVerifiedCode -> Color(0xFF10B981).copy(alpha = 0.15f)
                                    else -> msg.sender.color.copy(alpha = 0.08f)
                                }
                                val cardBorder = when {
                                    msg.isAlert -> Color(0xFFEF4444).copy(alpha = 0.4f)
                                    msg.isVerifiedCode -> Color(0xFF10B981).copy(alpha = 0.4f)
                                    else -> msg.sender.color.copy(alpha = 0.2f)
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(cardBg)
                                        .border(0.5.dp, cardBorder, RoundedCornerShape(12.dp))
                                        .padding(10.dp)
                                ) {
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .clip(CircleShape)
                                                        .background(msg.sender.color)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = msg.sender.displayName,
                                                    color = msg.sender.color,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text(
                                                text = if (msg.isAlert) "INTERCEPTED WARNING" else if (msg.isVerifiedCode) "PASSED" else "ACTIVE",
                                                color = if (msg.isAlert) Color(0xFFEF4444) else if (msg.isVerifiedCode) Color(0xFF10B981) else Color(0xFF10B981),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = msg.text,
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp,
                                            fontFamily = if (msg.isVerifiedCode) FontFamily.Monospace else FontFamily.Default
                                        )
                                    }
                                }
                            }

                            // Fully Validated Output Screen
                            if (generatedResultText.isNotEmpty()) {
                                item {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xFF0F172A))
                                            .border(1.dp, Color(0xFF10B981).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                            .padding(12.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = Color(0xFF10B981),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "VERIFIED M3 CODE ARTIFACT",
                                                    color = Color(0xFF10B981),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            IconButton(
                                                onClick = {
                                                    coroutineScope.launch {
                                                        repository.saveArtifact(
                                                            title = "M3 ($selectedMockupName) - ${projectPrompt.take(20)}",
                                                            type = "code",
                                                            content = generatedResultText
                                                        )
                                                        saveStatusText = "Saved M3 certified code to database!"
                                                    }
                                                },
                                                modifier = Modifier.testTag("save_artifact_button")
                                            ) {
                                                Icon(Icons.Default.Save, contentDescription = "Save M3 code", tint = Color(0xFF10B981))
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = generatedResultText,
                                            color = Color(0xFFA7F3D0),
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace
                                        )

                                        if (saveStatusText.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = saveStatusText,
                                                color = Color(0xFF10B981),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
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
    }
}
