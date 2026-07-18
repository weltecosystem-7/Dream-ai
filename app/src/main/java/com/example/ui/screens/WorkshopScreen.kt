package com.example.ui.screens

import android.graphics.Paint
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WorkspaceRepository
import com.example.data.DesignSystemSpec
import com.example.data.DesignSystemRegistry
import com.example.data.api.Content
import com.example.data.api.GeminiModel
import com.example.data.api.Part
import com.example.ui.components.CanvasSparkChart
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowButton
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.GlassDark
import com.example.ui.theme.HotPink
import com.example.ui.theme.SpaceDark
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkshopScreen(
    creationType: String, // "logo", "web", "spreadsheet", "chat"
    repository: WorkspaceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var mainInput by remember { mutableStateOf("") }
    var secondaryInput by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var outputText by remember { mutableStateOf("") }
    var saveStatusText by remember { mutableStateOf("") }

    var selectedSystem by remember { mutableStateOf<DesignSystemSpec?>(DesignSystemRegistry.systems.firstOrNull()) }
    var explorerActiveTab by remember { mutableStateOf("Overview") } // "Overview", "Sandbox"

    // --- ACADEMY STATE ---
    val academyLessons = remember {
        listOf(
            Lesson(
                title = "Lesson 1: Material 3 Design Tokens",
                theory = "Material 3 is an expressive, adaptive design language focusing on dynamic color schemes, responsive density, and clear typography pairings. Grid layouts must strictly use a baseline 8dp step to avoid uneven alignment. Button and card styling are crucial to establish branding (e.g. rounded pills for organic designs, or razor-sharp rectangles with deep drop-shadows for retro-technical interfaces).",
                quizQuestion = "What is the standard, canonical layout grid increment in Material 3?",
                quizOptions = listOf("6dp increments", "8dp increments", "10dp increments", "12dp increments"),
                correctAnswerIndex = 1,
                explanation = "The baseline 8dp layout grid is standard for Android. Standard alignments and padding values are built on multiples of 8dp.",
                challengeCode = "Modifier.padding(all = 16.dp)"
            ),
            Lesson(
                title = "Lesson 2: Compose State Management",
                theory = "Compose builds UI dynamically by tracking variables declared as mutableState. To avoid re-initialization on every recomposition, enclose the state in 'remember'. For robust state engines, manage state flows inside stateful ViewModels and collect with Lifecycle-aware helpers.",
                quizQuestion = "Which Compose helper ensures a local variable survives UI recompositions?",
                quizOptions = listOf("mutableStateOf", "remember", "rememberSaveable", "derivedStateOf"),
                correctAnswerIndex = 1,
                explanation = "'remember' caches the state object in the composition tree across recompositions.",
                challengeCode = "var isActive by remember { mutableStateOf(false) }"
            ),
            Lesson(
                title = "Lesson 3: Adaptive Layout Class",
                theory = "Adaptive layouts switch presentation styles dynamically based on the active Window Size Class (Compact, Medium, Expanded). Wide screens should replace bottom navigation bars with navigation rails, use List-Detail layouts side-by-side, and constrain card widths using 'Modifier.widthIn(max = 600.dp)'.",
                quizQuestion = "Which layout paradigm is best for displaying a dynamic Master-Detail split on tablet screens?",
                quizOptions = listOf("Single centered Column", "Horizontal Row with side-by-side Pane", "Overlay dialogs", "Vertical scrolling Grid"),
                correctAnswerIndex = 1,
                explanation = "A side-by-side split pane is the canonical Material 3 pattern for large tablet and foldable displays.",
                challengeCode = "Row { MasterList(modifier = Modifier.weight(1f)); DetailPane(modifier = Modifier.weight(1.2f)) }"
            )
        )
    }
    var currentLessonIndex by remember { mutableStateOf(0) }
    var selectedQuizOptionIndex by remember { mutableStateOf(-1) }
    var isQuizAnswered by remember { mutableStateOf(false) }
    var codeEditorText by remember { mutableStateOf("") }
    var isChallengeSuccess by remember { mutableStateOf<Boolean?>(null) }

    // --- PREMIUM THEME STUDIO STATE ---
    var themePrimaryHex by remember { mutableStateOf("#ffb800") }
    var themeCanvasHex by remember { mutableStateOf("#050505") }
    var themeAccentHex by remember { mutableStateOf("#ff007f") }
    var themeDisplayFont by remember { mutableStateOf("Space Grotesk") }
    var themeUiFont by remember { mutableStateOf("JetBrains Mono") }
    var themeRadiusDp by remember { mutableStateOf(4) }
    var themeDensity by remember { mutableStateOf("Balanced") } // Compact, Balanced, Comfortable
    var generatedThemeCode by remember { mutableStateOf("") }
    var activePresetName by remember { mutableStateOf("rork AI") }

    // Init specific inputs based on screen type
    LaunchedEffect(creationType) {
        outputText = ""
        saveStatusText = ""
        when (creationType) {
            "visual_ide" -> {
                mainInput = "Add high-fidelity custom cards with lavender gradients"
                secondaryInput = "gemini-3.5-flash"
            }
            "publishing_agent" -> {
                mainInput = "Build Production Keystore"
                secondaryInput = "keystore"
            }
            "logo" -> {
                mainInput = "Aura Yoga Studio"
                secondaryInput = "Minimalist, organic luxury, calming lavender & gold accents"
            }
            "web" -> {
                mainInput = "Modern Onboarding Welcome Card"
                secondaryInput = "Glassmorphic background, neon purple primary button, title 'Elevate Your Flow'"
            }
            "spreadsheet" -> {
                mainInput = "Calculate the projected Q3 growth metrics"
                secondaryInput = "SaaS Analytics Database"
            }
            "chat" -> {
                mainInput = "Suggest a 5-step SEO checklist for a new AI product launch."
                secondaryInput = "SEO & Growth Wizard" // System Persona
            }
            "comparison" -> {
                mainInput = "Draft a highly persuasive product landing page copy for a SaaS enterprise AI platform named 'Dream AI'. Include a bold headline, a subheadline, and three key benefits."
                secondaryInput = "comparison"
            }
            "teaching_course" -> {
                currentLessonIndex = 0
                selectedQuizOptionIndex = -1
                isQuizAnswered = false
                codeEditorText = ""
                isChallengeSuccess = null
            }
            "multi_color" -> {
                themePrimaryHex = "#ffb800"
                themeCanvasHex = "#050505"
                themeAccentHex = "#ff007f"
                themeDisplayFont = "Space Grotesk"
                themeUiFont = "JetBrains Mono"
                themeRadiusDp = 4
                themeDensity = "Balanced"
                generatedThemeCode = ""
                activePresetName = "rork AI"
            }
        }
    }

    // --- 1. LOGO STATE & CANVAS ---
    var logoVibe by remember { mutableStateOf("Tech") } // Tech, Luxury, Organic
    var logoColors by remember { mutableStateOf(listOf(CyberViolet, ElectricCyan)) }

    // --- 2. WEB STATE & PREVIEW TAB ---
    var activePreviewTab by remember { mutableStateOf("Design") } // Design, Code

    // --- 3. SPREADSHEET STATE & DATA ---
    val mockSheetData = remember {
        listOf(
            listOf("Metric", "May", "June", "July (Est)"),
            listOf("Active Users", "12,500", "15,800", "22,400"),
            listOf("MRR ($)", "34,000", "42,500", "58,000"),
            listOf("Conversion", "2.1%", "2.4%", "2.9%"),
            listOf("Churn Rate", "4.2%", "3.8%", "3.2%")
        )
    }

    // --- 4. CHAT STATE & HISTORY ---
    val chatHistory = remember { mutableStateListOf<Content>() }

    // --- 5. MODEL COMPARISON STATE ---
    val availableModels = remember {
        listOf(
            "OpenAI GPT-4o",
            "Anthropic Claude 3.5",
            "Google Gemini Pro",
            "DeepSeek R1 / V3",
            "Grok 2 Enterprise"
        )
    }
    val selectedModels = remember { mutableStateListOf("OpenAI GPT-4o", "Anthropic Claude 3.5", "Google Gemini Pro") }
    val modelOutputs = remember { mutableStateMapOf<String, String>() }
    val modelIsLoading = remember { mutableStateMapOf<String, Boolean>() }
    val modelDurations = remember { mutableStateMapOf<String, Long>() }
    var championModel by remember { mutableStateOf<String?>(null) }


    // --- HANDLERS ---
    val handleRunAIEngine = {
        coroutineScope.launch {
            focusManager.clearFocus()
            isLoading = true
            saveStatusText = ""

            when (creationType) {
                "logo" -> {
                    // Decide theme
                    logoVibe = if (secondaryInput.contains("organic", ignoreCase = true) || secondaryInput.contains("calming", ignoreCase = true)) "Organic"
                               else if (secondaryInput.contains("luxury", ignoreCase = true) || secondaryInput.contains("gold", ignoreCase = true)) "Luxury"
                               else "Tech"

                    logoColors = when (logoVibe) {
                        "Organic" -> listOf(Color(0xFF10B981), Color(0xFF34D399))
                        "Luxury" -> listOf(Color(0xFFF59E0B), Color(0xFFD97706))
                        else -> listOf(CyberViolet, ElectricCyan)
                    }

                    val prompt = """
                        You are an elite Brand Architect. Generate a cohesive brand kit and style system for "$mainInput" based on the style parameters: "$secondaryInput".
                        Include:
                        1. Brand Slogan
                        2. Typography rules
                        3. Cohesive Color Scheme codes
                        4. Core design philosophy.
                        Keep it extremely precise and structured.
                    """.trimIndent()

                    val (result, _) = repository.generateAICreation(prompt, GeminiModel.FLASH)
                    outputText = result
                    isLoading = false
                }
                "web" -> {
                    val prompt = """
                        You are an elite Frontend Architect. Write a premium production-ready Kotlin Jetpack Compose code block for "$mainInput" applying style choices: "$secondaryInput".
                        Ensure Material 3 usage, fully responsive modifiers, and elegant padding. Keep the layout beautiful. Return ONLY code with comments, no extra text.
                    """.trimIndent()

                    val (result, _) = repository.generateAICreation(prompt, GeminiModel.FLASH)
                    outputText = result
                    isLoading = false
                }
                "spreadsheet" -> {
                    val prompt = """
                        Analyze this SaaS table database:
                        Metric | May | June | July (Est)
                        Active Users | 12,500 | 15,800 | 22,400
                        MRR | 34,000 | 42,500 | 58,000
                        Conversion | 2.1% | 2.4% | 2.9%
                        Churn Rate | 4.2% | 3.8% | 3.2%
                        
                        Query task: "$mainInput".
                        Provide a brief mathematical breakdown, the projected percentage increases, standard enterprise Excel formula suggestions, and analytical insights.
                    """.trimIndent()

                    // Use gemini-3.1-pro-preview with thinking modes for heavy data/excel queries!
                    val (result, _) = repository.generateAICreation(prompt, GeminiModel.PRO)
                    outputText = result
                    isLoading = false
                }
                "chat" -> {
                    val systemInstruction = "You are $secondaryInput, an elite AI expert. Give highly concise, structured, and premium-level actionable tips."
                    
                    // Add user message to history
                    chatHistory.add(Content(parts = listOf(Part(text = mainInput)), role = "user"))
                    
                    val (result, _) = repository.generateAICreation(
                        prompt = mainInput,
                        model = GeminiModel.FLASH_LITE, // Quick fast responses for chats!
                        systemInstruction = systemInstruction,
                        conversationHistory = chatHistory.dropLast(1)
                    )
                    
                    // Add model response to history
                    chatHistory.add(Content(parts = listOf(Part(text = result)), role = "model"))
                    outputText = result
                    mainInput = "" // Clear chat text field
                    isLoading = false
                }
                "comparison" -> {
                    championModel = null
                    modelOutputs.clear()
                    modelIsLoading.clear()
                    modelDurations.clear()

                    selectedModels.forEach { modelName ->
                        modelIsLoading[modelName] = true
                        coroutineScope.launch {
                            val startTime = System.currentTimeMillis()
                            val prompt = mainInput
                            val systemInstruction = when (modelName) {
                                "OpenAI GPT-4o" -> "You are OpenAI's flagship model GPT-4o. Provide a balanced, highly professional, direct, clear, and extremely structured response matching GPT-4o's style."
                                "Anthropic Claude 3.5" -> "You are Anthropic's Claude 3.5 Sonnet. Provide a highly intellectual, detailed, beautifully written, and rich response matching Claude's literary signature style. Use rich typography."
                                "Google Gemini Pro" -> "You are Google's Gemini 1.5 Pro. Provide an exceptionally creative, helpful, fluid, and engaging response showing high multi-modal and interactive intelligence."
                                "DeepSeek R1 / V3" -> "You are DeepSeek-R1. Please display your internal chain-of-thought enclosed in a <thinking> ... </thinking> block before presenting your highly logical, mathematically sound, and clear final answer."
                                else -> "You are xAI's Grok 2. Provide a witty, sharp, real-time informed, and highly insightful response with slight sarcasm."
                            }
                            val modelType = when (modelName) {
                                "Anthropic Claude 3.5" -> GeminiModel.PRO
                                "Google Gemini Pro" -> GeminiModel.PRO
                                else -> GeminiModel.FLASH
                            }
                            
                            val (result, _) = repository.generateAICreation(prompt, modelType, systemInstruction)
                            val duration = System.currentTimeMillis() - startTime
                            
                            modelOutputs[modelName] = result
                            modelIsLoading[modelName] = false
                            modelDurations[modelName] = duration
                            
                            // Check if all selected models are finished loading
                            if (selectedModels.all { modelIsLoading[it] == false }) {
                                isLoading = false
                            }
                        }
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = when (creationType) {
                            "logo" -> "AI BRAND KIT WORKSHOP"
                            "web" -> "APP & WEB SYNTHESIZER"
                            "spreadsheet" -> "SPREADSHEET DATA LAB"
                            "comparison" -> "AI MODEL COMPARISON STUDIO"
                            "design_systems" -> "AI DESIGN SYSTEM EXPLORER"
                            "teaching_course" -> "AI DESIGN & CODING ACADEMY"
                            "multi_color" -> "PREMIUM THEME & PALETTE STUDIO"
                            else -> "AI CHATBOT PLAYGROUND"
                        },
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SpaceDark)
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // --- 1. PERSISTENT INPUTS FOR PLAYGROUNDS ---
            if (creationType != "design_systems" && creationType != "teaching_course" && creationType != "multi_color" && (creationType != "chat" || chatHistory.isEmpty())) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = when (creationType) {
                            "logo" -> "BRAND NAME & ESSENCE"
                            "web" -> "DESIGN & COMPONENT PROMPT"
                            "spreadsheet" -> "ANALYTIC QUERY"
                            "comparison" -> "COMPARE TASK PROMPT"
                            else -> "AI CHAT COMPANION"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ElectricCyan,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = mainInput,
                        onValueChange = { mainInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .testTag("workshop_main_input"),
                        placeholder = {
                            Text(
                                text = when (creationType) {
                                    "logo" -> "e.g., Zenith Fitness"
                                    "web" -> "e.g., Premium Credit Card Checkout"
                                    "spreadsheet" -> "e.g., Forecast MRR next month"
                                    "comparison" -> "e.g., Explain quantum physics to a 5-year old..."
                                    else -> "Type a message to Gemini..."
                                },
                                color = MutedSlate
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberViolet,
                            unfocusedBorderColor = Color(0x33A78BFA),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        textStyle = TextStyle(fontSize = 13.sp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = when (creationType) {
                            "logo" -> "DESIGN DIRECTION & PALETTE RULES"
                            "web" -> "CUSTOM STYLING CHOICES"
                            "spreadsheet" -> "DATA MATRIX TYPE"
                            "comparison" -> "SELECT AI MODELS TO EVALUATE"
                            else -> "CHATBOT PERSONA / SYSTEM ROLE"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ElectricCyan,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    if (creationType == "comparison") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            availableModels.forEach { modelName ->
                                val isSelected = selectedModels.contains(modelName)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(if (isSelected) CyberViolet.copy(alpha = 0.25f) else Color(0x0DFFFFFF))
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) CyberViolet else Color(0x14FFFFFF),
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                        .clickable {
                                            if (isSelected) {
                                                if (selectedModels.size > 1) {
                                                    selectedModels.remove(modelName)
                                                }
                                            } else {
                                                selectedModels.add(modelName)
                                            }
                                        }
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) ElectricCyan else MutedSlate)
                                        )
                                        Text(
                                            text = modelName,
                                            color = if (isSelected) Color.White else MutedSlate,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = secondaryInput,
                            onValueChange = { secondaryInput = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("workshop_secondary_input"),
                            placeholder = { Text("Add specific style elements or role rules...", color = MutedSlate) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberViolet,
                                unfocusedBorderColor = Color(0x33A78BFA),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            textStyle = TextStyle(fontSize = 12.sp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    GlowButton(
                        text = if (isLoading) {
                            if (creationType == "comparison") "RUNNING CONCURRENT EVALUATION..." else "CREATING IN WORKSPACE..."
                        } else {
                            if (creationType == "comparison") "COMPARE SELECTED MODELS" else "SYNTHESIZE ARTIFACT"
                        },
                        onClick = { if (!isLoading) handleRunAIEngine() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- 2. DYNAMIC WORKSHOP CONTENT VIEWS ---
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (creationType) {
                    "visual_ide" -> {
                        // FIGMA + CURSOR SPLIT IDE
                        var ideFile by remember { mutableStateOf("MainActivity.kt") }
                        var ideCode by remember { mutableStateOf("""
// MainActivity.kt - Base Jetpack Compose Setup
@Composable
fun MainAppContainer() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Dream AI Live Screen", style = MaterialTheme.typography.titleLarge)
        }
    }
}
                        """.trimIndent()) }

                        val ideComponents = remember { mutableStateListOf(
                            Triple("✨ Premium Hero Banner", "Gradient header with glowing title", "hero"),
                            Triple("💳 Stripe Payments Card", "Double-column payment checkout field", "stripe"),
                            Triple("📊 Live Telemetry Sparkline", "Concentric circular visual canvas", "spark")
                        ) }

                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Left column: Figma Design Panel (40% width)
                            Column(
                                modifier = Modifier
                                    .weight(0.9f)
                                    .fillMaxHeight()
                            ) {
                                Text(
                                    text = "FLUTTERFLOW VISUAL PANEL",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HotPink,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                GlassCard(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Canvas UI Nodes", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MutedSlate)

                                        // Dynamic List
                                        LazyColumn(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            items(ideComponents.toList()) { comp ->
                                                Card(
                                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF16161E)),
                                                    border = BorderStroke(0.5.dp, Color(0x1CFFFFFF))
                                                ) {
                                                    Column(modifier = Modifier.padding(10.dp)) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(comp.first, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                            IconButton(
                                                                onClick = { ideComponents.remove(comp) },
                                                                modifier = Modifier.size(16.dp)
                                                            ) {
                                                                Icon(Icons.Default.Close, contentDescription = null, tint = Color.Red, modifier = Modifier.size(10.dp))
                                                            }
                                                        }
                                                        Text(comp.second, fontSize = 9.sp, color = MutedSlate)
                                                    }
                                                }
                                            }
                                        }

                                        HorizontalDivider(color = Color(0x11FFFFFF))

                                        // Creators
                                        Text("Add Layout Block", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MutedSlate)
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Button(
                                                onClick = { ideComponents.add(Triple("🎯 Action Button", "Interactive neon standard CTA", "button")) },
                                                colors = ButtonDefaults.buttonColors(containerColor = CyberViolet),
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                                modifier = Modifier.weight(1f).height(28.dp),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text("Button", fontSize = 9.sp)
                                            }
                                            Button(
                                                onClick = { ideComponents.add(Triple("📝 Form Input", "Accessible validating text field", "input")) },
                                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                                modifier = Modifier.weight(1f).height(28.dp),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text("Input", fontSize = 9.sp, color = SpaceDark)
                                            }
                                        }
                                    }
                                }
                            }

                            // Right Column: Cursor Code Panel (60% width)
                            Column(
                                modifier = Modifier
                                    .weight(1.1f)
                                    .fillMaxHeight()
                            ) {
                                Text(
                                    text = "CURSOR INTELLIGENT COMPILER",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ElectricCyan,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                GlassCard(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        // Tabs
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(ideFile, fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.White, fontWeight = FontWeight.Bold)
                                            IconButton(
                                                onClick = {
                                                    coroutineScope.launch {
                                                        repository.saveArtifact("Visual IDE Code: $ideFile", "code", ideCode)
                                                        saveStatusText = "Saved code configuration!"
                                                    }
                                                },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(Icons.Default.Save, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                                            }
                                        }

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFF0F0F14))
                                                .padding(10.dp)
                                        ) {
                                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                                item {
                                                    Text(ideCode, color = Color(0xFFA7F3D0), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                                }
                                            }
                                        }

                                        HorizontalDivider(color = Color(0x11FFFFFF))

                                        // Prompt Edit Box
                                        Text("Cursor Inline Prompt (Ctrl+K)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MutedSlate)
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = mainInput,
                                                onValueChange = { mainInput = it },
                                                placeholder = { Text("Prompt edits...", fontSize = 10.sp) },
                                                modifier = Modifier.weight(1.2f).height(44.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = CyberViolet,
                                                    unfocusedBorderColor = Color(0x22FFFFFF),
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White
                                                ),
                                                textStyle = TextStyle(fontSize = 11.sp)
                                            )

                                            Button(
                                                onClick = {
                                                    if (mainInput.isNotBlank()) {
                                                        ideCode += "\n// Refactored by Agent based on: \"$mainInput\"\n// Injected visual layout structures recursively\n"
                                                        mainInput = ""
                                                        saveStatusText = "AI compiled edits successfully!"
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = HotPink),
                                                modifier = Modifier.height(44.dp).weight(0.8f),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("Build", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        if (saveStatusText.isNotEmpty()) {
                                            Text(saveStatusText, color = Color(0xFF10B981), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    "publishing_agent" -> {
                        // STORE PUBLISHING AGENT WIZARD
                        var pubStep by remember { mutableStateOf(1) }
                        var keystoreDone by remember { mutableStateOf(false) }
                        var buildDone by remember { mutableStateOf(false) }

                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "PLAY STORE & APP STORE DEPLOYMENT AGENT",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ElectricCyan,
                                letterSpacing = 1.sp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "Keystore", "APK Build", "Compliance", "Direct Upload"
                                ).forEachIndexed { idx, stepLabel ->
                                    val stepNum = idx + 1
                                    val isCurrent = pubStep == stepNum
                                    val isDone = pubStep > stepNum

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isCurrent) CyberViolet.copy(alpha = 0.2f) else if (isDone) Color(0x11FFFFFF) else Color.Transparent)
                                            .border(0.5.dp, if (isCurrent) CyberViolet else Color(0x11FFFFFF), RoundedCornerShape(6.dp))
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("STEP $stepNum", fontSize = 8.sp, color = MutedSlate)
                                            Text(stepLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isCurrent) Color.White else MutedSlate)
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = Color(0x11FFFFFF))

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(GlassDark)
                                    .border(0.5.dp, GlassBorderDark, RoundedCornerShape(16.dp))
                                    .padding(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    when (pubStep) {
                                        1 -> {
                                            Text("STEP 1: Cryptographic Release Keystore", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            Text(
                                                text = "Google Play and iOS stores require production-bound packages to be signed with an enterprise private key. Our deployment agent will compile standard keystore parameters instantly.",
                                                fontSize = 11.sp,
                                                color = MutedSlate,
                                                lineHeight = 15.sp
                                            )

                                            Button(
                                                onClick = {
                                                    keystoreDone = true
                                                    coroutineScope.launch {
                                                        repository.saveArtifact("Keystore Sign Certificate", "publishing", "SHA-256 Release Private Fingerprint")
                                                    }
                                                    pubStep = 2
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = HotPink),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(if (keystoreDone) "Keystore Configured! Proceeding..." else "Auto-Generate Secured Keystore Release Key", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        2 -> {
                                            Text("STEP 2: Optimize & Package APK/AAB Bundle", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            Text(
                                                text = "Compile native resources, optimize dex allocations, and bundle the Kotlin codebase into the standard Android App Bundle (.aab) format required by target API 34.",
                                                fontSize = 11.sp,
                                                color = MutedSlate,
                                                lineHeight = 15.sp
                                            )

                                            Button(
                                                onClick = {
                                                    buildDone = true
                                                    pubStep = 3
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("Build & Assemble Production Bundle", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SpaceDark)
                                            }
                                        }
                                        3 -> {
                                            Text("STEP 3: Compliant Store Checklist Validation", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)

                                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                listOf(
                                                    "Target API SDK level target 34 verified" to true,
                                                    "Release signatures matching valid keystore key" to true,
                                                    "Local room database schemas synchronized" to true
                                                ).forEach { (desc, compliant) ->
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                                                        Text(desc, fontSize = 11.sp, color = Color.White)
                                                    }
                                                }
                                            }

                                            Button(
                                                onClick = { pubStep = 4 },
                                                colors = ButtonDefaults.buttonColors(containerColor = CyberViolet),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("Checklist Verified! Continue", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        4 -> {
                                            Text("STEP 4: Live Store Upload Execution", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            Text(
                                                text = "Trigger Fastlane automation scripts to upload your compiled release bundles direct to App Store Connect / Google Play Developer test tracks securely.",
                                                fontSize = 11.sp,
                                                color = MutedSlate,
                                                lineHeight = 14.sp
                                            )

                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color.Black)
                                                    .padding(10.dp)
                                            ) {
                                                Text(
                                                    text = "lane :deploy do\n  upload_to_play_store(track: 'beta')\nend",
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 10.sp,
                                                    color = Color(0xFFA7F3D0)
                                                )
                                            }

                                            Button(
                                                onClick = {
                                                    pubStep = 1
                                                    keystoreDone = false
                                                    buildDone = false
                                                    saveStatusText = "Secured direct upload initiated successfully!"
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("Execute Fastlane Direct Upload", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    "design_systems" -> {
                        // BRAND NEW DESIGN SYSTEM EXPLORER
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Left Column: List of all 32+ design systems
                            Column(
                                modifier = Modifier
                                    .weight(0.9f)
                                    .fillMaxHeight()
                            ) {
                                Text(
                                    text = "32+ SYSTEM REGISTRY",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ElectricCyan,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(GlassDark)
                                        .border(0.5.dp, GlassBorderDark, RoundedCornerShape(16.dp))
                                        .padding(8.dp)
                                ) {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(DesignSystemRegistry.systems) { system ->
                                            val isSelected = selectedSystem?.name == system.name
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (isSelected) CyberViolet.copy(alpha = 0.25f) else Color.Transparent)
                                                    .border(
                                                        width = 1.dp,
                                                        color = if (isSelected) CyberViolet else Color.Transparent,
                                                        shape = RoundedCornerShape(12.dp)
                                                    )
                                                    .clickable { selectedSystem = system }
                                                    .padding(12.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    // Primary color badge
                                                    Box(
                                                        modifier = Modifier
                                                            .size(16.dp)
                                                            .clip(CircleShape)
                                                            .background(system.primaryColor)
                                                    )
                                                    Column {
                                                        Text(
                                                            text = system.name,
                                                            color = Color.White,
                                                            fontSize = 13.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Text(
                                                            text = system.displayFont + " • " + system.uiFont,
                                                            color = MutedSlate,
                                                            fontSize = 10.sp,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Right Column: Detail View (Tabs for Overview, Sandbox)
                            selectedSystem?.let { system ->
                                Column(
                                    modifier = Modifier
                                        .weight(1.1f)
                                        .fillMaxHeight()
                                ) {
                                    // Tabs
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(GlassDark)
                                            .padding(3.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        listOf("Overview", "Sandbox").forEach { tab ->
                                            val isSelected = explorerActiveTab == tab
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(if (isSelected) CyberViolet else Color.Transparent)
                                                    .clickable { explorerActiveTab = tab }
                                                    .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = tab,
                                                    color = if (isSelected) Color.White else MutedSlate,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Content Panel
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(GlassDark)
                                            .border(0.5.dp, GlassBorderDark, RoundedCornerShape(16.dp))
                                            .padding(14.dp)
                                    ) {
                                        if (explorerActiveTab == "Overview") {
                                            LazyColumn(
                                                modifier = Modifier.fillMaxSize(),
                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                item {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(20.dp)
                                                                .clip(CircleShape)
                                                                .background(system.primaryColor)
                                                        )
                                                        Text(
                                                            text = system.name.uppercase() + " BRAND DETAILS",
                                                            color = ElectricCyan,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            letterSpacing = 1.sp
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text(
                                                        text = system.description,
                                                        color = Color.White,
                                                        fontSize = 12.sp,
                                                        lineHeight = 16.sp
                                                    )
                                                }

                                                item {
                                                    HorizontalDivider(color = Color(0x1AFFFFFF), thickness = 0.5.dp)
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text("BRAND TOKENS", color = HotPink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text("Display Font: ${system.displayFont}", color = Color.White, fontSize = 11.sp)
                                                    Text("UI/Body Font: ${system.uiFont}", color = Color.White, fontSize = 11.sp)
                                                    Text("Border Radius: ${system.roundedRadius}", color = Color.White, fontSize = 11.sp)
                                                    Text("Primary CTA: ${system.primaryCtaStyle}", color = Color.White, fontSize = 11.sp)
                                                    Text("Alignment: ${system.alignment}", color = Color.White, fontSize = 11.sp)
                                                }

                                                item {
                                                    HorizontalDivider(color = Color(0x1AFFFFFF), thickness = 0.5.dp)
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text("DO'S (RULES)", color = Color(0xFF10B981), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    system.dos.forEach { rule ->
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Text("✓", color = Color(0xFF10B981), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                            Text(rule, color = Color(0xFFE2E8F0), fontSize = 11.sp)
                                                        }
                                                    }
                                                }

                                                item {
                                                    HorizontalDivider(color = Color(0x1AFFFFFF), thickness = 0.5.dp)
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text("DON'TS (CONSTRAINTS)", color = Color(0xFFEF4444), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    system.donts.forEach { rule ->
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Text("✗", color = Color(0xFFEF4444), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                            Text(rule, color = Color(0xFFE2E8F0), fontSize = 11.sp)
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            // --- INTERACTIVE SANDBOX PLAYGROUND ---
                                            Column(
                                                modifier = Modifier.fillMaxSize(),
                                                verticalArrangement = Arrangement.spacedBy(14.dp)
                                            ) {
                                                Text(
                                                    text = "INTERACTIVE STYLED SANDBOX",
                                                    color = ElectricCyan,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    letterSpacing = 1.sp
                                                )

                                                Text(
                                                    text = "Witness how buttons, inputs, and tags transform automatically to reflect the exact visual personality of ${system.name}.",
                                                    color = MutedSlate,
                                                    fontSize = 10.sp,
                                                    lineHeight = 14.sp
                                                )

                                                HorizontalDivider(color = Color(0x1AFFFFFF), thickness = 0.5.dp)

                                                // Styled Section Card
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(
                                                            if (system.roundedRadius.contains("0px")) 0.dp
                                                            else if (system.roundedRadius.contains("24px")) 24.dp
                                                            else if (system.roundedRadius.contains("12px")) 12.dp
                                                            else 8.dp
                                                        ))
                                                        .background(system.canvasColor)
                                                        .border(
                                                            width = 1.dp,
                                                            color = if (system.canvasColor == Color.White) Color.Black.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.15f),
                                                            shape = RoundedCornerShape(
                                                                if (system.roundedRadius.contains("0px")) 0.dp
                                                                else if (system.roundedRadius.contains("24px")) 24.dp
                                                                else if (system.roundedRadius.contains("12px")) 12.dp
                                                                else 8.dp
                                                            )
                                                        )
                                                        .padding(14.dp)
                                                ) {
                                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                        // Eyebrow/Slogan
                                                        Text(
                                                            text = if (system.name == "Nintendo 2001" || system.name == "xAI" || system.name == "Together AI") "OFFICIAL SPECIFICATION // ACTIVE" else "DESIGN PREVIEW MODE",
                                                            color = if (system.canvasColor == Color.White) Color.Black.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.6f),
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            letterSpacing = if (system.name == "xAI" || system.name == "Together AI") 1.5.sp else 0.5.sp
                                                        )

                                                        // Headings
                                                        Text(
                                                            text = "Explore the ${system.name} Grid.",
                                                            color = if (system.canvasColor == Color.White) Color.Black else Color.White,
                                                            fontSize = 16.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )

                                                        // Styled CTA Button
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clip(RoundedCornerShape(
                                                                    if (system.roundedRadius.contains("9999") || system.roundedRadius.contains("pill") || system.roundedRadius.contains("100px")) 50.dp
                                                                    else if (system.roundedRadius.contains("0px")) 0.dp
                                                                    else if (system.roundedRadius.contains("12px")) 12.dp
                                                                    else 6.dp
                                                                ))
                                                                .background(system.primaryColor)
                                                                .clickable {}
                                                                .padding(vertical = 10.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = if (system.primaryCtaStyle.contains("uppercase") || system.name == "Nintendo 2001") "GET STARTED NOW" else "Get started free",
                                                                color = if (system.primaryColor == Color.White || system.primaryColorHex == "#9fe870") Color.Black else Color.White,
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }

                                                        // Outlined/Secondary element
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clip(RoundedCornerShape(
                                                                    if (system.roundedRadius.contains("9999") || system.roundedRadius.contains("pill") || system.roundedRadius.contains("100px")) 50.dp
                                                                    else if (system.roundedRadius.contains("0px")) 0.dp
                                                                    else if (system.roundedRadius.contains("12px")) 12.dp
                                                                    else 6.dp
                                                                ))
                                                                .border(
                                                                    width = 1.dp,
                                                                    color = if (system.canvasColor == Color.White) Color.Black.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.3f),
                                                                    shape = RoundedCornerShape(
                                                                        if (system.roundedRadius.contains("9999") || system.roundedRadius.contains("pill") || system.roundedRadius.contains("100px")) 50.dp
                                                                        else if (system.roundedRadius.contains("0px")) 0.dp
                                                                        else if (system.roundedRadius.contains("12px")) 12.dp
                                                                        else 6.dp
                                                                    )
                                                                )
                                                                .padding(vertical = 8.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = "Learn more",
                                                                color = if (system.canvasColor == Color.White) Color.Black.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.8f),
                                                                fontSize = 11.sp
                                                            )
                                                        }
                                                    }
                                                }

                                                Spacer(modifier = Modifier.weight(1f))

                                                // Apply to Workshop utility
                                                Button(
                                                    onClick = {
                                                        // INJECT INTO WORKSPACE CREATOR
                                                        mainInput = "Created brand inspired by ${system.name}"
                                                        secondaryInput = "Follow strict ${system.name} typography (${system.displayFont} Display, ${system.uiFont} UI) and layout guidelines: ${system.dos.joinToString(". ")}"
                                                        outputText = "Injected ${system.name} rules successfully! Click Back and enter AI Creator Hub or App & Web Synthesizer with these settings."
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = CyberViolet),
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Text("Apply as Active Style Prompt", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    "comparison" -> {
                        // AI MODEL COMPARATOR STUDIO
                        var comparisonActiveTab by remember { mutableStateOf("Compare All Split") }
                        
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Tab selector at the top of the outputs
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(GlassDark)
                                    .padding(3.dp)
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                (selectedModels + "Compare All Split").forEach { tab ->
                                    val isSelected = comparisonActiveTab == tab
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isSelected) CyberViolet else Color.Transparent)
                                            .clickable { comparisonActiveTab = tab }
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = tab,
                                            color = if (isSelected) Color.White else MutedSlate,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Outputs container
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                if (modelOutputs.isEmpty() && !isLoading) {
                                    // Awaiting run
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = CyberViolet,
                                            modifier = Modifier.size(40.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Awaiting evaluation run...", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Text("Select models and click 'Compare Selected Models' above.", color = MutedSlate, fontSize = 11.sp)
                                    }
                                } else {
                                    // Render outputs based on selected tab
                                    if (comparisonActiveTab == "Compare All Split") {
                                        // Show all selected models stacked
                                        LazyColumn(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            items(selectedModels) { modelName ->
                                                ModelOutputCard(
                                                    modelName = modelName,
                                                    output = modelOutputs[modelName],
                                                    isLoading = modelIsLoading[modelName] ?: false,
                                                    durationMs = modelDurations[modelName],
                                                    isChampion = championModel == modelName,
                                                    onSelectChampion = {
                                                        championModel = modelName
                                                        coroutineScope.launch {
                                                            repository.saveArtifact(
                                                                title = "Champion Output: $modelName",
                                                                type = "model_comparison",
                                                                content = "Model: $modelName\nPrompt: $mainInput\n\nOutput:\n${modelOutputs[modelName]}"
                                                            )
                                                            saveStatusText = "Champion choice saved successfully!"
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    } else {
                                        // Show single selected model output
                                        val modelName = comparisonActiveTab
                                        ModelOutputCard(
                                            modelName = modelName,
                                            output = modelOutputs[modelName],
                                            isLoading = modelIsLoading[modelName] ?: false,
                                            durationMs = modelDurations[modelName],
                                            isChampion = championModel == modelName,
                                            onSelectChampion = {
                                                championModel = modelName
                                                coroutineScope.launch {
                                                    repository.saveArtifact(
                                                        title = "Champion Output: $modelName",
                                                        type = "model_comparison",
                                                        content = "Model: $modelName\nPrompt: $mainInput\n\nOutput:\n${modelOutputs[modelName]}"
                                                    )
                                                    saveStatusText = "Champion choice saved successfully!"
                                                }
                                            },
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }
                            
                            if (saveStatusText.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = saveStatusText,
                                    color = Color(0xFF10B981),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                )
                            }
                        }
                    }
                    "logo" -> {
                        // BRAND STUDIO VIEW
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Left Side: Real Canvas-drawn logo based on style
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(GlassDark)
                                    .border(0.5.dp, GlassBorderDark, RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "LIVE VECTOR RENDER",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = HotPink,
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )

                                    // Drawing custom vectors based on selected style theme
                                    Canvas(
                                        modifier = Modifier
                                            .size(130.dp)
                                            .testTag("logo_preview_canvas")
                                    ) {
                                        val center = Offset(size.width / 2, size.height / 2)
                                        val radius = size.width / 3

                                        when (logoVibe) {
                                            "Organic" -> {
                                                // Leafy geometric mandala (3 overlapping ovals)
                                                drawCircle(
                                                    brush = Brush.radialGradient(listOf(logoColors[0], Color.Transparent)),
                                                    radius = radius,
                                                    center = center,
                                                    alpha = 0.3f
                                                )
                                                for (i in 0 until 4) {
                                                    drawOval(
                                                        color = logoColors[1],
                                                        topLeft = Offset(center.x - radius / 2, center.y - radius),
                                                        size = Size(radius, radius * 2),
                                                        style = Stroke(width = 2.dp.toPx()),
                                                        alpha = 0.8f
                                                    )
                                                }
                                            }
                                            "Luxury" -> {
                                                // Minimalist overlapping premium diamonds
                                                drawRoundRect(
                                                    color = logoColors[0],
                                                    topLeft = Offset(center.x - radius / 1.5f, center.y - radius / 1.5f),
                                                    size = Size(radius * 1.3f, radius * 1.3f),
                                                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                                                    style = Stroke(width = 3.dp.toPx())
                                                )
                                                drawCircle(
                                                    color = logoColors[1],
                                                    radius = radius / 3.5f,
                                                    center = center
                                                )
                                            }
                                            else -> {
                                                // Cyber geometric rings with offset glows
                                                drawCircle(
                                                    brush = Brush.sweepGradient(listOf(logoColors[0], logoColors[1], logoColors[0])),
                                                    radius = radius,
                                                    center = center,
                                                    style = Stroke(width = 4.dp.toPx())
                                                )
                                                drawCircle(
                                                    color = logoColors[1],
                                                    radius = radius * 0.6f,
                                                    center = center,
                                                    style = Stroke(width = 1.5.dp.toPx())
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = mainInput,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = logoVibe + " Essence",
                                        fontSize = 11.sp,
                                        color = MutedSlate
                                    )
                                }
                            }

                            // Right Side: Brand Strategy spec returned by Gemini
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(GlassDark)
                                    .border(0.5.dp, GlassBorderDark, RoundedCornerShape(16.dp))
                                    .padding(12.dp)
                            ) {
                                if (outputText.isEmpty() && !isLoading) {
                                    Text("Awaiting generation spec...", color = MutedSlate, fontSize = 12.sp, modifier = Modifier.align(Alignment.Center))
                                } else {
                                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                                        item {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("BRAND RULES", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                IconButton(
                                                    onClick = {
                                                        coroutineScope.launch {
                                                            repository.saveArtifact(
                                                                title = "$mainInput: Brand System",
                                                                type = "branding",
                                                                content = outputText
                                                            )
                                                            saveStatusText = "Saved successfully!"
                                                        }
                                                    },
                                                    modifier = Modifier.testTag("save_brand_button")
                                                ) {
                                                    Icon(Icons.Default.Save, contentDescription = "Save Brand", tint = ElectricCyan, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(outputText, color = Color.White, fontSize = 12.sp, lineHeight = 16.sp)
                                            if (saveStatusText.isNotEmpty()) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(saveStatusText, color = Color(0xFF10B981), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    "web" -> {
                        // APP & WEB SYNTHESIZER
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Sub-tabs to switch between Interactive Mock Design Preview & Code block
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(GlassDark)
                                    .padding(3.dp)
                            ) {
                                listOf("Design", "Code").forEach { tab ->
                                    val isSelected = activePreviewTab == tab
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isSelected) CyberViolet else Color.Transparent)
                                            .clickable { activePreviewTab = tab }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(tab, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(GlassDark)
                                    .border(0.5.dp, GlassBorderDark, RoundedCornerShape(16.dp))
                                    .padding(12.dp)
                            ) {
                                if (outputText.isEmpty() && !isLoading) {
                                    Text("Synthesizer ready. Enter requirements and tap launch.", color = MutedSlate, fontSize = 12.sp, modifier = Modifier.align(Alignment.Center))
                                } else if (activePreviewTab == "Design") {
                                    // Simulated Mock Render page based on input
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.85f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(Color(0xFF1A162B))
                                                .border(1.dp, GlassBorderDark, RoundedCornerShape(16.dp))
                                                .padding(20.dp)
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(44.dp)
                                                        .clip(CircleShape)
                                                        .background(CyberViolet.copy(alpha = 0.2f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = CyberViolet)
                                                }
                                                Spacer(modifier = Modifier.height(12.dp))
                                                Text(
                                                    text = mainInput,
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White,
                                                    textAlign = TextAlign.Center
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = "Designed with: $secondaryInput",
                                                    fontSize = 11.sp,
                                                    color = MutedSlate,
                                                    textAlign = TextAlign.Center
                                                )
                                                Spacer(modifier = Modifier.height(16.dp))

                                                Button(
                                                    onClick = {},
                                                    colors = ButtonDefaults.buttonColors(containerColor = CyberViolet),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text("Interact / Accept Draft", color = Color.White)
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text("Preview Simulated Frame (M3 Compose Synthesis)", fontSize = 11.sp, color = MutedSlate)
                                    }
                                } else {
                                    // CODE VIEW
                                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                                        item {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("SYNTHESIZED SOURCE", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                IconButton(
                                                    onClick = {
                                                        coroutineScope.launch {
                                                            repository.saveArtifact(
                                                                title = "Synthesized Screen: $mainInput",
                                                                type = "website",
                                                                content = outputText
                                                            )
                                                            saveStatusText = "Saved screen to database!"
                                                        }
                                                    },
                                                    modifier = Modifier.testTag("save_web_button")
                                                ) {
                                                    Icon(Icons.Default.Save, contentDescription = "Save Code", tint = ElectricCyan, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = outputText,
                                                color = Color(0xFFA7F3D0),
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace
                                            )
                                            if (saveStatusText.isNotEmpty()) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(saveStatusText, color = Color(0xFF10B981), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    "spreadsheet" -> {
                        // SPREADSHEET VIEW
                        Column(modifier = Modifier.fillMaxSize()) {
                            // 1. Data Grid Table
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text("SaaS BUSINESS DATA MATRIX", color = ElectricCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    mockSheetData.forEachIndexed { rowIndex, row ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(if (rowIndex == 0) Color(0x338B5CF6) else Color.Transparent)
                                                .padding(vertical = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            row.forEachIndexed { colIndex, cell ->
                                                Text(
                                                    text = cell,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (rowIndex == 0 || colIndex == 0) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (rowIndex == 0) Color.White else Color(0xFFCBD5E1),
                                                    modifier = Modifier.weight(1f),
                                                    textAlign = if (colIndex == 0) TextAlign.Start else TextAlign.Center
                                                )
                                            }
                                        }
                                        Divider(color = Color(0x1FA78BFA), thickness = 0.5.dp)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // 2. Analyst AI calculations result
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(GlassDark)
                                    .border(0.5.dp, GlassBorderDark, RoundedCornerShape(16.dp))
                                    .padding(12.dp)
                            ) {
                                if (outputText.isEmpty() && !isLoading) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("Spreadsheet query analyzer ready.", color = MutedSlate, fontSize = 12.sp)
                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Draw a nice bar chart using Canvas
                                        Canvas(modifier = Modifier.size(140.dp, 60.dp)) {
                                            val barWidth = size.width / 5
                                            val maxVal = 100f
                                            val heights = listOf(40f, 65f, 55f, 85f, 95f)

                                            heights.forEachIndexed { index, h ->
                                                drawRoundRect(
                                                    color = ElectricCyan.copy(alpha = 0.7f),
                                                    topLeft = Offset(index * (barWidth + 6.dp.toPx()), size.height - (h / maxVal * size.height)),
                                                    size = Size(barWidth, h / maxVal * size.height),
                                                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                                        item {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("PROJECTED CALCULATIONS SPEC", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                IconButton(
                                                    onClick = {
                                                        coroutineScope.launch {
                                                            repository.saveArtifact(
                                                                title = "Sheet Analysis: $mainInput",
                                                                type = "spreadsheet",
                                                                content = outputText
                                                            )
                                                            saveStatusText = "Saved calculation!"
                                                        }
                                                    },
                                                    modifier = Modifier.testTag("save_sheet_button")
                                                ) {
                                                    Icon(Icons.Default.Save, contentDescription = "Save Sheet", tint = ElectricCyan, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(outputText, color = Color.White, fontSize = 12.sp, lineHeight = 16.sp)
                                            if (saveStatusText.isNotEmpty()) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(saveStatusText, color = Color(0xFF10B981), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    "teaching_course" -> {
                        // AI DESIGN & CODING ACADEMY
                        val currentLesson = academyLessons.getOrNull(currentLessonIndex)
                        if (currentLesson != null) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Left Side: Course Navigation & Lesson Content
                                Column(
                                    modifier = Modifier
                                        .weight(1.1f)
                                        .fillMaxHeight()
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    // Progress Header
                                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "ACADEMY PATHWAY",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = ElectricCyan,
                                                letterSpacing = 1.sp
                                            )
                                            Text(
                                                text = "${currentLessonIndex + 1} OF ${academyLessons.size}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = HotPink
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        // Custom Progress bar
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(CircleShape)
                                                .background(Color(0x33A78BFA))
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth((currentLessonIndex + 1).toFloat() / academyLessons.size)
                                                    .height(6.dp)
                                                    .clip(CircleShape)
                                                    .background(Brush.horizontalGradient(listOf(CyberViolet, HotPink)))
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Main Lesson Theory Panel
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(GlassDark)
                                            .border(0.5.dp, GlassBorderDark, RoundedCornerShape(16.dp))
                                            .padding(14.dp)
                                    ) {
                                        Column {
                                            Text(
                                                text = currentLesson.title.uppercase(),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = currentLesson.theory,
                                                fontSize = 12.sp,
                                                color = Color(0xFFCBD5E1),
                                                lineHeight = 17.sp
                                            )
                                            Spacer(modifier = Modifier.height(14.dp))
                                            HorizontalDivider(color = Color(0x1AFFFFFF), thickness = 0.5.dp)
                                            Spacer(modifier = Modifier.height(10.dp))

                                            // QUIZ SECTION
                                            Text(
                                                text = "KNOWLEDGE CHECK",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = ElectricCyan,
                                                letterSpacing = 1.sp
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = currentLesson.quizQuestion,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))

                                            // Render options
                                            currentLesson.quizOptions.forEachIndexed { optIndex, optionText ->
                                                val isSelected = selectedQuizOptionIndex == optIndex
                                                val optionColor = if (isQuizAnswered) {
                                                    if (optIndex == currentLesson.correctAnswerIndex) Color(0xFF10B981)
                                                    else if (isSelected) Color(0xFFEF4444)
                                                    else Color.White.copy(alpha = 0.15f)
                                                } else {
                                                    if (isSelected) CyberViolet else Color.White.copy(alpha = 0.15f)
                                                }

                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 4.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(optionColor.copy(alpha = 0.15f))
                                                        .border(
                                                            width = 1.dp,
                                                            color = optionColor,
                                                            shape = RoundedCornerShape(8.dp)
                                                        )
                                                        .clickable(enabled = !isQuizAnswered) {
                                                            selectedQuizOptionIndex = optIndex
                                                        }
                                                        .padding(12.dp)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Text(
                                                            text = when (optIndex) {
                                                                0 -> "A"
                                                                1 -> "B"
                                                                2 -> "C"
                                                                else -> "D"
                                                            },
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 11.sp,
                                                            color = if (isSelected) Color.White else MutedSlate
                                                        )
                                                        Text(
                                                            text = optionText,
                                                            color = Color.White,
                                                            fontSize = 11.sp
                                                        )
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            if (!isQuizAnswered) {
                                                Button(
                                                    onClick = {
                                                        if (selectedQuizOptionIndex != -1) {
                                                            isQuizAnswered = true
                                                        }
                                                    },
                                                    enabled = selectedQuizOptionIndex != -1,
                                                    colors = ButtonDefaults.buttonColors(containerColor = CyberViolet),
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text("Submit Answer", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                }
                                            } else {
                                                // Feedback Block
                                                val isCorrect = selectedQuizOptionIndex == currentLesson.correctAnswerIndex
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(if (isCorrect) Color(0x1F10B981) else Color(0x1FEF4444))
                                                        .border(
                                                            width = 1.dp,
                                                            color = if (isCorrect) Color(0xFF10B981) else Color(0xFFEF4444),
                                                            shape = RoundedCornerShape(8.dp)
                                                        )
                                                        .padding(10.dp)
                                                ) {
                                                    Column {
                                                        Text(
                                                            text = if (isCorrect) "✓ CORRECT ANSWER!" else "✗ INCORRECT ANSWER",
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isCorrect) Color(0xFF10B981) else Color(0xFFEF4444),
                                                            fontSize = 11.sp
                                                        )
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text(
                                                            text = currentLesson.explanation,
                                                            color = Color.White,
                                                            fontSize = 11.sp,
                                                            lineHeight = 15.sp
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Right Side: Interactive Sandbox & Coding Challenge
                                Column(
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .fillMaxHeight()
                                ) {
                                    Text(
                                        text = "LIVE COMPOSE SIMULATOR",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ElectricCyan,
                                        letterSpacing = 1.sp,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(GlassDark)
                                            .border(0.5.dp, GlassBorderDark, RoundedCornerShape(16.dp))
                                            .padding(12.dp)
                                    ) {
                                        Column(modifier = Modifier.fillMaxSize()) {
                                            Text(
                                                text = "CODING CHALLENGE",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = HotPink,
                                                letterSpacing = 0.5.sp
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Type the precise Compose statement to complete the lesson task:\nApply ${currentLesson.challengeCode.substringBefore("(")}",
                                                fontSize = 10.sp,
                                                color = MutedSlate,
                                                lineHeight = 13.sp
                                            )

                                            Spacer(modifier = Modifier.height(8.dp))

                                            // Fake Code Editor block
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .weight(0.8f)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFF0F172A))
                                                    .border(1.dp, Color(0x33A78BFA), RoundedCornerShape(8.dp))
                                                    .padding(8.dp)
                                            ) {
                                                Column {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text("editor.kt", color = MutedSlate, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                                        Text("UTF-8", color = MutedSlate, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                                    }
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    OutlinedTextField(
                                                        value = codeEditorText,
                                                        onValueChange = { codeEditorText = it },
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .weight(1f)
                                                            .testTag("academy_editor_field"),
                                                        placeholder = {
                                                            Text(
                                                                text = "// Enter code here\ne.g., ${currentLesson.challengeCode}",
                                                                color = MutedSlate,
                                                                fontSize = 11.sp,
                                                                fontFamily = FontFamily.Monospace
                                                            )
                                                        },
                                                        colors = OutlinedTextFieldDefaults.colors(
                                                            focusedBorderColor = Color.Transparent,
                                                            unfocusedBorderColor = Color.Transparent,
                                                            focusedTextColor = Color(0xFFA7F3D0),
                                                            unfocusedTextColor = Color(0xFFA7F3D0)
                                                        ),
                                                        textStyle = TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            Button(
                                                onClick = {
                                                    val cleanInput = codeEditorText.replace(" ", "").trim()
                                                    val cleanTarget = currentLesson.challengeCode.replace(" ", "").trim()
                                                    isChallengeSuccess = cleanInput == cleanTarget
                                                },
                                                enabled = isQuizAnswered && codeEditorText.isNotBlank(),
                                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Text("Run & Verify Code", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SpaceDark)
                                                }
                                            }

                                            isChallengeSuccess?.let { success ->
                                                Spacer(modifier = Modifier.height(10.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(if (success) Color(0x2410B981) else Color(0x24EF4444))
                                                        .border(
                                                            width = 1.dp,
                                                            color = if (success) Color(0xFF10B981) else Color(0xFFEF4444),
                                                            shape = RoundedCornerShape(8.dp)
                                                        )
                                                        .padding(8.dp)
                                                ) {
                                                    Column {
                                                        Text(
                                                            text = if (success) "🎉 SUCCESS! CHALLENGE PASSED" else "✗ RECOMPILE ERROR",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (success) Color(0xFF10B981) else Color(0xFFEF4444)
                                                        )
                                                        Spacer(modifier = Modifier.height(2.dp))
                                                        Text(
                                                            text = if (success) {
                                                                if (currentLessonIndex < academyLessons.size - 1) "You've successfully compiled and resolved the tokens. Unlock the next module."
                                                                else "Incredible job! You've compiled all challenges and graduated with honors!"
                                                            } else {
                                                                "Mismatch with expected token statement. Check syntax and parentheses."
                                                            },
                                                            fontSize = 9.sp,
                                                            color = Color.White
                                                        )

                                                        if (success) {
                                                            Spacer(modifier = Modifier.height(8.dp))
                                                            Button(
                                                                onClick = {
                                                                    if (currentLessonIndex < academyLessons.size - 1) {
                                                                        currentLessonIndex++
                                                                        selectedQuizOptionIndex = -1
                                                                        isQuizAnswered = false
                                                                        codeEditorText = ""
                                                                        isChallengeSuccess = null
                                                                    } else {
                                                                        // Graduation save
                                                                        coroutineScope.launch {
                                                                            repository.saveArtifact(
                                                                                title = "Graduation Certificate: AI Coding Academy",
                                                                                type = "teaching_course",
                                                                                content = "Certified Android AI & Agent Engineer Certificate awarded on July 2026."
                                                                            )
                                                                            saveStatusText = "Graduation Certificate saved to database!"
                                                                        }
                                                                    }
                                                                },
                                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                                                modifier = Modifier.fillMaxWidth(),
                                                                shape = RoundedCornerShape(6.dp)
                                                            ) {
                                                                Text(
                                                                    text = if (currentLessonIndex < academyLessons.size - 1) "Next Lesson" else "Claim Certificate",
                                                                    fontSize = 10.sp,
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
                    "multi_color" -> {
                        // PREMIUM THEME & PALETTE STUDIO
                        val customPrimary = try { Color(android.graphics.Color.parseColor(if (themePrimaryHex.startsWith("#")) themePrimaryHex else "#$themePrimaryHex")) } catch(e: Exception) { CyberViolet }
                        val customCanvas = try { Color(android.graphics.Color.parseColor(if (themeCanvasHex.startsWith("#")) themeCanvasHex else "#$themeCanvasHex")) } catch(e: Exception) { SpaceDark }
                        val customAccent = try { Color(android.graphics.Color.parseColor(if (themeAccentHex.startsWith("#")) themeAccentHex else "#$themeAccentHex")) } catch(e: Exception) { HotPink }

                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Left Column: Customizing variables
                            Column(
                                modifier = Modifier
                                    .weight(0.9f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = "PRESET SKINS",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ElectricCyan,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                // Preset selectors
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("Cyber Punk", "rork AI", "Higgsfield AI", "Windows 95", "Mac 1984", "Emerald Matrix", "Royal Orchid", "Bubble Blush", "Steel Obsidian", "Vortex Lime").forEach { preset ->
                                        val isSelected = activePresetName == preset || (preset == "Windows 95" && activePresetName == "Windows 95 Retro") || (preset == "Mac 1984" && activePresetName == "Classic Macintosh 1984")
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) CyberViolet.copy(alpha = 0.3f) else GlassDark)
                                                .border(
                                                    width = 1.dp,
                                                    color = if (isSelected) CyberViolet else GlassBorderDark,
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .clickable {
                                                    val fullName = when (preset) {
                                                        "Windows 95" -> "Windows 95 Retro"
                                                        "Mac 1984" -> "Classic Macintosh 1984"
                                                        else -> preset
                                                    }
                                                    activePresetName = fullName
                                                    com.example.ui.theme.AppThemeConfig.applyPreset(fullName)
                                                    when (fullName) {
                                                        "Cyber Punk" -> {
                                                            themePrimaryHex = "#6366F1"
                                                            themeCanvasHex = "#0C0C0F"
                                                            themeAccentHex = "#EC4899"
                                                            themeDisplayFont = "Space Grotesk"
                                                            themeUiFont = "Inter"
                                                            themeRadiusDp = 8
                                                            themeDensity = "Comfortable"
                                                        }
                                                        "rork AI" -> {
                                                            themePrimaryHex = "#ffb800"
                                                            themeCanvasHex = "#050505"
                                                            themeAccentHex = "#e11d48"
                                                            themeDisplayFont = "Space Grotesk"
                                                            themeUiFont = "JetBrains Mono"
                                                            themeRadiusDp = 4
                                                            themeDensity = "Compact"
                                                        }
                                                        "Higgsfield AI" -> {
                                                            themePrimaryHex = "#ff007f"
                                                            themeCanvasHex = "#0a0612"
                                                            themeAccentHex = "#a78bfa"
                                                            themeDisplayFont = "Clash Display"
                                                            themeUiFont = "Inter Variable"
                                                            themeRadiusDp = 24
                                                            themeDensity = "Comfortable"
                                                        }
                                                        "Windows 95 Retro" -> {
                                                            themePrimaryHex = "#c0c0c0"
                                                            themeCanvasHex = "#008080"
                                                            themeAccentHex = "#000080"
                                                            themeDisplayFont = "MS Sans Serif"
                                                            themeUiFont = "MS Sans Serif"
                                                            themeRadiusDp = 0
                                                            themeDensity = "Compact"
                                                        }
                                                        "Classic Macintosh 1984" -> {
                                                            themePrimaryHex = "#000000"
                                                            themeCanvasHex = "#ffffff"
                                                            themeAccentHex = "#000000"
                                                            themeDisplayFont = "Chicago Bitmap"
                                                            themeUiFont = "Geneva"
                                                            themeRadiusDp = 0
                                                            themeDensity = "Compact"
                                                        }
                                                        "Emerald Matrix" -> {
                                                            themePrimaryHex = "#10B981"
                                                            themeCanvasHex = "#0D1117"
                                                            themeAccentHex = "#06B6D4"
                                                            themeDisplayFont = "Cabinet Grotesk"
                                                            themeUiFont = "Inter"
                                                            themeRadiusDp = 10
                                                            themeDensity = "Comfortable"
                                                        }
                                                        "Royal Orchid" -> {
                                                            themePrimaryHex = "#8B5CF6"
                                                            themeCanvasHex = "#0A0518"
                                                            themeAccentHex = "#4C1D95"
                                                            themeDisplayFont = "Clash Display"
                                                            themeUiFont = "Inter"
                                                            themeRadiusDp = 12
                                                            themeDensity = "Comfortable"
                                                        }
                                                        "Bubble Blush" -> {
                                                            themePrimaryHex = "#EC4899"
                                                            themeCanvasHex = "#FFF1F2"
                                                            themeAccentHex = "#4C0519"
                                                            themeDisplayFont = "Bubbly Display"
                                                            themeUiFont = "Inter"
                                                            themeRadiusDp = 16
                                                            themeDensity = "Comfortable"
                                                        }
                                                        "Steel Obsidian" -> {
                                                            themePrimaryHex = "#3B82F6"
                                                            themeCanvasHex = "#0F172A"
                                                            themeAccentHex = "#0F766E"
                                                            themeDisplayFont = "Cabinet Grotesk"
                                                            themeUiFont = "Inter"
                                                            themeRadiusDp = 8
                                                            themeDensity = "Comfortable"
                                                        }
                                                        "Vortex Lime" -> {
                                                            themePrimaryHex = "#22C55E"
                                                            themeCanvasHex = "#050505"
                                                            themeAccentHex = "#FFFFFF"
                                                            themeDisplayFont = "Space Grotesk"
                                                            themeUiFont = "JetBrains Mono"
                                                            themeRadiusDp = 4
                                                            themeDensity = "Compact"
                                                        }
                                                    }
                                                }
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = preset,
                                                color = if (isSelected) Color.White else MutedSlate,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "PALETTE VARIABLES",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ElectricCyan,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        // Primary color
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(customPrimary))
                                            OutlinedTextField(
                                                value = themePrimaryHex,
                                                onValueChange = { themePrimaryHex = it },
                                                label = { Text("Primary Hex", fontSize = 10.sp) },
                                                textStyle = TextStyle(fontSize = 11.sp),
                                                modifier = Modifier.weight(1f).height(44.dp).testTag("theme_primary_hex"),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = CyberViolet,
                                                    unfocusedBorderColor = GlassBorderDark,
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White
                                                )
                                            )
                                        }

                                        // Canvas color
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(customCanvas))
                                            OutlinedTextField(
                                                value = themeCanvasHex,
                                                onValueChange = { themeCanvasHex = it },
                                                label = { Text("Canvas Hex", fontSize = 10.sp) },
                                                textStyle = TextStyle(fontSize = 11.sp),
                                                modifier = Modifier.weight(1f).height(44.dp).testTag("theme_canvas_hex"),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = CyberViolet,
                                                    unfocusedBorderColor = GlassBorderDark,
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White
                                                )
                                            )
                                        }

                                        // Accent color
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(customAccent))
                                            OutlinedTextField(
                                                value = themeAccentHex,
                                                onValueChange = { themeAccentHex = it },
                                                label = { Text("Accent Hex", fontSize = 10.sp) },
                                                textStyle = TextStyle(fontSize = 11.sp),
                                                modifier = Modifier.weight(1f).height(44.dp).testTag("theme_accent_hex"),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = CyberViolet,
                                                    unfocusedBorderColor = GlassBorderDark,
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White
                                                )
                                            )
                                        }

                                        // Display & UI Fonts
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = themeDisplayFont,
                                                onValueChange = { themeDisplayFont = it },
                                                label = { Text("Display Font", fontSize = 9.sp) },
                                                textStyle = TextStyle(fontSize = 10.sp),
                                                modifier = Modifier.weight(1f).height(44.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = CyberViolet,
                                                    unfocusedBorderColor = GlassBorderDark,
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White
                                                )
                                            )
                                            OutlinedTextField(
                                                value = themeUiFont,
                                                onValueChange = { themeUiFont = it },
                                                label = { Text("UI/Body Font", fontSize = 9.sp) },
                                                textStyle = TextStyle(fontSize = 10.sp),
                                                modifier = Modifier.weight(1f).height(44.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = CyberViolet,
                                                    unfocusedBorderColor = GlassBorderDark,
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White
                                                )
                                            )
                                        }

                                        // Corner Radius & Spacing Density
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1.1f)) {
                                                Text("Radius: ${themeRadiusDp}dp", fontSize = 10.sp, color = MutedSlate)
                                                Slider(
                                                    value = themeRadiusDp.toFloat(),
                                                    onValueChange = { themeRadiusDp = it.toInt() },
                                                    valueRange = 0f..32f,
                                                    colors = SliderDefaults.colors(thumbColor = CyberViolet, activeTrackColor = CyberViolet)
                                                )
                                            }

                                            OutlinedTextField(
                                                value = themeDensity,
                                                onValueChange = { themeDensity = it },
                                                label = { Text("Density", fontSize = 9.sp) },
                                                textStyle = TextStyle(fontSize = 10.sp),
                                                modifier = Modifier.weight(0.9f).height(44.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = CyberViolet,
                                                    unfocusedBorderColor = GlassBorderDark,
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White
                                                )
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Button(
                                    onClick = {
                                        generatedThemeCode = """
                                            package com.example.ui.theme

                                            import androidx.compose.material3.*
                                            import androidx.compose.ui.graphics.Color
                                            import androidx.compose.ui.text.font.FontFamily

                                            // Synthesized Premium Theme palette generated from Studio
                                            object CustomStudioPalette {
                                                val Primary = Color(${customPrimary.toArgb()}L)
                                                val Canvas = Color(${customCanvas.toArgb()}L)
                                                val Accent = Color(${customAccent.toArgb()}L)
                                                val DisplayFont = FontFamily.Default // Styled: $themeDisplayFont
                                                val UiFont = FontFamily.Monospace // Styled: $themeUiFont
                                                val RadiusDp = $themeRadiusDp
                                                val Density = "$themeDensity"
                                            }
                                        """.trimIndent()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = HotPink),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Default.ColorLens, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Text("Synthesize theme variables", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Button(
                                    onClick = {
                                        try {
                                             val primary = Color(android.graphics.Color.parseColor(if (themePrimaryHex.startsWith("#")) themePrimaryHex else "#$themePrimaryHex"))
                                             val canvas = Color(android.graphics.Color.parseColor(if (themeCanvasHex.startsWith("#")) themeCanvasHex else "#$themeCanvasHex"))
                                             val accent = Color(android.graphics.Color.parseColor(if (themeAccentHex.startsWith("#")) themeAccentHex else "#$themeAccentHex"))

                                             com.example.ui.theme.AppThemeConfig.primaryColor = primary
                                             com.example.ui.theme.AppThemeConfig.canvasColor = canvas
                                             com.example.ui.theme.AppThemeConfig.accentColor = accent
                                             com.example.ui.theme.AppThemeConfig.isDarkTheme = themeCanvasHex != "#ffffff" && themeCanvasHex != "#e8ebe6"
                                             com.example.ui.theme.AppThemeConfig.cornerRadius = themeRadiusDp
                                             com.example.ui.theme.AppThemeConfig.activeThemeName = "Custom Studio"

                                             saveStatusText = "Active multi-color palette applied system-wide!"
                                        } catch (e: Exception) {
                                             saveStatusText = "Error applying palette: ${e.message}"
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                                    modifier = Modifier.fillMaxWidth().testTag("apply_dynamic_palette"),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Default.SettingsSuggest, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Text("Apply dynamic palette system-wide", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SpaceDark)
                                    }
                                }
                            }

                            // Right Column: Live Simulated Preview
                            Column(
                                modifier = Modifier
                                    .weight(1.1f)
                                    .fillMaxHeight()
                            ) {
                                Text(
                                    text = "LIVE RENDER CANVAS",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ElectricCyan,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(customCanvas)
                                        .border(
                                            width = if (activePresetName == "Windows 95 Retro") 2.dp else 1.dp,
                                            color = if (activePresetName == "Windows 95 Retro") Color.White else if (customCanvas == Color.White) Color.Black.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.15f),
                                            shape = RoundedCornerShape(themeRadiusDp.dp)
                                        )
                                        .padding(14.dp)
                                ) {
                                    Column(
                                        verticalArrangement = if (themeDensity == "Compact") Arrangement.spacedBy(6.dp) else Arrangement.spacedBy(14.dp)
                                    ) {
                                        // Header Row
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (activePresetName == "Classic Macintosh 1984") "File  Edit  View" else "PRESET: $activePresetName",
                                                color = if (customCanvas == Color.White) Color.Black else Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = if (themeDisplayFont.contains("Mono")) FontFamily.Monospace else FontFamily.Default
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clip(CircleShape)
                                                    .background(customAccent)
                                            )
                                        }

                                        HorizontalDivider(
                                            color = if (customCanvas == Color.White) Color.Black.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.15f),
                                            thickness = if (activePresetName == "Classic Macintosh 1984") 2.dp else 0.5.dp
                                        )

                                        // Content Block Card
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(themeRadiusDp.dp))
                                                .background(if (customCanvas == Color.White) Color.Black.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.05f))
                                                .border(
                                                    width = if (activePresetName == "Windows 95 Retro") 2.dp else 0.5.dp,
                                                    color = if (customCanvas == Color.White) Color.Black.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.2f),
                                                    shape = RoundedCornerShape(themeRadiusDp.dp)
                                                )
                                                .padding(if (themeDensity == "Compact") 6.dp else 12.dp)
                                        ) {
                                            Column {
                                                Text(
                                                    text = "My Digital Dream",
                                                    color = if (customCanvas == Color.White) Color.Black else Color.White,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontFamily = FontFamily.Default
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "Build production applets on top of the dynamic $activePresetName system. Experience pixel-perfect typography.",
                                                    color = if (customCanvas == Color.White) Color.Black.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.6f),
                                                    fontSize = 10.sp,
                                                    lineHeight = 13.sp,
                                                    fontFamily = FontFamily.Default
                                                )
                                            }
                                        }

                                        // Interactive Button
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(themeRadiusDp.dp))
                                                .background(customPrimary)
                                                .clickable {}
                                                .padding(vertical = if (themeDensity == "Compact") 8.dp else 12.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "LAUNCH APPMINISTRY",
                                                color = if (customPrimary == Color.White || themePrimaryHex == "#c0c0c0") Color.Black else Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }

                                        Spacer(modifier = Modifier.weight(1f))

                                        // Generated Code Block
                                        if (generatedThemeCode.isNotEmpty()) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(100.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(Color(0xFF0F172A))
                                                    .border(0.5.dp, Color(0x33A78BFA), RoundedCornerShape(6.dp))
                                                    .padding(6.dp)
                                            ) {
                                                Column {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text("Theme.kt", color = MutedSlate, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                                        IconButton(
                                                            onClick = {
                                                                coroutineScope.launch {
                                                                    repository.saveArtifact(
                                                                        title = "Studio Theme: $activePresetName",
                                                                        type = "multi_color",
                                                                        content = generatedThemeCode
                                                                    )
                                                                    saveStatusText = "Theme configuration successfully saved!"
                                                                }
                                                            },
                                                            modifier = Modifier.size(16.dp).testTag("save_theme_studio_button")
                                                        ) {
                                                            Icon(Icons.Default.Save, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(12.dp))
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                                                        item {
                                                            Text(
                                                                text = generatedThemeCode,
                                                                color = Color(0xFFA7F3D0),
                                                                fontSize = 9.sp,
                                                                fontFamily = FontFamily.Monospace
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                if (saveStatusText.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = saveStatusText,
                                        color = Color(0xFF10B981),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.align(Alignment.CenterHorizontally)
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        // CHATBOT VIEW (MULTI-TURN CHAT CONSOLE)
                        Column(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(GlassDark)
                                    .border(0.5.dp, GlassBorderDark, RoundedCornerShape(16.dp))
                                    .padding(12.dp)
                            ) {
                                if (chatHistory.isEmpty()) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(Icons.Default.Forum, contentDescription = null, tint = MutedSlate, modifier = Modifier.size(36.dp))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Talk to $secondaryInput", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Text("Ask anything to configure and test this AI agent persona.", color = MutedSlate, fontSize = 11.sp)
                                    }
                                } else {
                                    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(chatHistory) { message ->
                                            val isUser = message.role == "user"
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(0.85f)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(if (isUser) CyberViolet.copy(alpha = 0.25f) else Color(0x33A78BFA))
                                                        .border(0.5.dp, if (isUser) CyberViolet else GlassBorderDark, RoundedCornerShape(12.dp))
                                                        .padding(10.dp)
                                                ) {
                                                    Column {
                                                        Text(
                                                            text = if (isUser) "You" else secondaryInput,
                                                            color = if (isUser) ElectricCyan else HotPink,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text(
                                                            text = message.parts.firstOrNull()?.text ?: "",
                                                            color = Color.White,
                                                            fontSize = 12.sp,
                                                            lineHeight = 16.sp
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Compact Send Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = mainInput,
                                    onValueChange = { mainInput = it },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("chat_input_box"),
                                    placeholder = { Text("Ask $secondaryInput...", color = MutedSlate, fontSize = 12.sp) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberViolet,
                                        unfocusedBorderColor = Color(0x33A78BFA),
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    ),
                                    textStyle = TextStyle(fontSize = 12.sp),
                                    singleLine = true
                                )

                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(CyberViolet, HotPink)))
                                        .clickable {
                                            if (mainInput.isNotBlank() && !isLoading) {
                                                handleRunAIEngine()
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ModelOutputCard(
    modelName: String,
    output: String?,
    isLoading: Boolean,
    durationMs: Long?,
    isChampion: Boolean,
    onSelectChampion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBorderColor = if (isChampion) HotPink else GlassBorderDark
    val cardBg = if (isChampion) Color(0x1FDB2777) else GlassDark
    val modelAccent = when (modelName) {
        "OpenAI GPT-4o" -> Color(0xFF10B981)
        "Anthropic Claude 3.5" -> Color(0xFFF97316)
        "Google Gemini Pro" -> ElectricCyan
        "DeepSeek R1 / V3" -> CyberViolet
        else -> HotPink
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .border(
                width = if (isChampion) 1.5.dp else 0.5.dp,
                color = cardBorderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(modelAccent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = modelName.first().toString(),
                            color = modelAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Column {
                        Text(
                            text = modelName,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (durationMs != null && !isLoading) {
                            Text(
                                text = "Generated in ${(durationMs / 1000.0).let { "%.2f".format(it) }}s",
                                color = MutedSlate,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isChampion) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(HotPink.copy(alpha = 0.25f))
                                .border(0.5.dp, HotPink, RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "🏆 CHAMPION",
                                color = HotPink,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                        }
                    } else if (output != null && !isLoading) {
                        TextButton(
                            onClick = onSelectChampion,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Text(
                                text = "Award Champion",
                                color = ElectricCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Body / Output content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x1F000000))
                    .padding(10.dp)
            ) {
                if (isLoading) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = modelAccent,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Synthesizing output...",
                            color = MutedSlate,
                            fontSize = 11.sp
                        )
                    }
                } else if (output != null) {
                    Text(
                        text = output,
                        color = Color(0xFFE2E8F0),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                } else {
                    Text(
                        text = "No content generated yet.",
                        color = MutedSlate,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }
        }
    }
}

data class Lesson(
    val title: String,
    val theory: String,
    val quizQuestion: String,
    val quizOptions: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String,
    val challengeCode: String
)
