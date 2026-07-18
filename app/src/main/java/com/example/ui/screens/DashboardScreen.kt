package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.WorkspaceRepository
import com.example.data.api.GeminiModel
import com.example.data.api.Content
import com.example.data.api.Part
import com.example.ui.components.CanvasSparkChart
import com.example.ui.components.GlassCard
import com.example.ui.theme.AppThemeConfig
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HotPink
import com.example.ui.theme.SpaceDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ToolSuite(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val route: String,
    val color: Color,
    val badge: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    repository: WorkspaceRepository,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    var searchPrompt by remember { mutableStateOf("") }
    
    // Switch between Client's All-in-One Console ("portal") and individual workspaces ("explore")
    var currentMode by remember { mutableStateOf("portal") }

    // Multi-Model Selection and Thinking states (Gemini / Claude / ChatGPT)
    var selectedModel by remember { mutableStateOf("♊ Gemini 3.5 Flash") }
    var showModelDropdown by remember { mutableStateOf(false) }
    var isThinkingExtended by remember { mutableStateOf(true) }
    var showAppsBottomSheet by remember { mutableStateOf(false) }

    // Onboarding Quiz & Daily Goals States
    var hasCompletedQuiz by remember { mutableStateOf(false) }
    var showQuizDialog by remember { mutableStateOf(false) }
    var quizStep by remember { mutableStateOf(1) } // 1, 2, 3
    var answerDiscoverability by remember { mutableStateOf("") }
    var answerObjective by remember { mutableStateOf("") }
    var answerTheme by remember { mutableStateOf("") }

    // Nova Prime Token State
    var hasActiveToken by remember { mutableStateOf(false) }
    var tokenTimeLeftSeconds by remember { mutableStateOf(7200) } // 2 hours

    // Daily Goals Complete Status
    var goalBrandCompleted by remember { mutableStateOf(false) }
    var goalChatCompleted by remember { mutableStateOf(false) }
    var goalDesignCompleted by remember { mutableStateOf(false) }

    // Let's count completed daily goals
    val completedGoalsCount = remember(goalBrandCompleted, goalChatCompleted, goalDesignCompleted) {
        (if (goalBrandCompleted) 1 else 0) + (if (goalChatCompleted) 1 else 0) + (if (goalDesignCompleted) 1 else 0)
    }

    // Trigger token countdown
    LaunchedEffect(hasActiveToken) {
        if (hasActiveToken) {
            while (tokenTimeLeftSeconds > 0) {
                delay(1000)
                tokenTimeLeftSeconds -= 1
            }
            hasActiveToken = false
        }
    }


    // --- MEGA ALL-IN-ONE PIPELINE STATE ---
    var clientPrompt by remember { mutableStateOf("") }
    var isCompilingAll by remember { mutableStateOf(false) }
    var currentPipelineStep by remember { mutableStateOf(0) } // 0 = Idle, 1..7 = steps, 8 = Success

    // Compiled assets
    var generatedProjectTitle by remember { mutableStateOf("DreamObservability SaaS") }
    var generatedGoal by remember { mutableStateOf("A continuous, real-time observability & telemetry brand built on deep midnight slate backdrops, electric neon cyan accents, and hand-drawn stickers. Tracks LLM latency, token spending, and drift metrics.") }

    var genSlogan by remember { mutableStateOf("Continuous telemetry for the frontier-AI era.") }
    var genAudience by remember { mutableStateOf("Enterprise DevOps, ML Engineers, and AI Product Owners.") }
    var genLogoConcept by remember { mutableStateOf("A sleek futuristic neon hexagon with concentric circular radar waveforms pulsing outwards.") }

    var genMainScreenDesign by remember { mutableStateOf("Interactive telemetry control deck displaying live LLM request rates, real-time pipeline status cards, and action buttons to reboot servers.") }
    var genKotlinCode by remember { mutableStateOf("""
// Synthesized Observability Telemetry Card
@Composable
fun TelemetryScreen() {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Observability Node-Alpha", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusIndicator(label = "Latency", value = "12ms", active = true)
            StatusIndicator(label = "GPU Load", value = "42%", active = true)
        }
    }
}
    """.trimIndent()) }

    var genModelGemini by remember { mutableStateOf("A bold, fast, and light landing page headline: 'Telemetry that keeps up with your agents.'") }
    var genModelGpt by remember { mutableStateOf("A technical, feature-focused value prop: 'Observe. Analyze. Restructure. Your complete LLM pipeline in a single pane.'") }
    var genModelClaude by remember { mutableStateOf("An elegant, strategic overview: 'Bridge the visibility gap. Experience sub-millisecond instrumentation designed specifically for next-generation intelligence grids.'") }

    var genAgentPm by remember { mutableStateOf("Define core telemetry schemas (latency, cost, token tracking) and construct n8n pipeline specs.") }
    var genAgentArch by remember { mutableStateOf("Develop a glassmorphic dashboard screen in Jetpack Compose utilizing space-slate themes and glowing neon charts.") }
    var genAgentDev by remember { mutableStateOf("Wire up Room database persistence and telemetry streaming web-sockets.") }

    var genSqlSchema by remember { mutableStateOf("CREATE TABLE telemetry_metrics (\n  id INTEGER PRIMARY KEY,\n  agent_id TEXT,\n  latency_ms INTEGER,\n  token_cost REAL,\n  timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP\n);") }
    var genFormula by remember { mutableStateOf("MRR Growth = (New SaaS Clients * ARPU) + Expansion Revenue - Churn Loss") }

    var genBotName by remember { mutableStateOf("Observability & DevOps Wizard") }
    var genBotInstruction by remember { mutableStateOf("You are an expert site reliability engineer and LLM observability architect. You guide enterprise clients on setting up telemetry, logging token consumption, and optimizing prompt latency.") }

    var genThemePrimary by remember { mutableStateOf("#00E5FF") }
    var genThemeCanvas by remember { mutableStateOf("#0E0E14") }
    var genThemeAccent by remember { mutableStateOf("#FF007F") }

    var activeOutputTab by remember { mutableStateOf("Branding") } // "Branding", "App UI", "Comparisons", "Crew AI", "DB & Analytics", "Live Chat", "Theme/Specs"

    // Chatbot live messages
    val chatMessages = remember { mutableStateListOf(
        "bot" to "Hello! I am your newly synthesized Observability & DevOps Wizard. Ask me anything about configuring your telemetry nodes!"
    ) }
    var chatInput by remember { mutableStateOf("") }
    var isChatSending by remember { mutableStateOf(false) }

    // Observe when pipeline executes successfully, mark the branding goal as completed
    LaunchedEffect(currentPipelineStep) {
        if (currentPipelineStep == 8) {
            goalBrandCompleted = true
        }
    }

    // Observe chatbot messages size to mark the chat goal as completed
    LaunchedEffect(chatMessages.size) {
        if (chatMessages.size > 2) {
            goalChatCompleted = true
        }
    }

    val suites = remember {
        listOf(
            ToolSuite(
                title = "AI Creator Hub",
                description = "Build Brand Kits, write logos, and synthesize marketing graphics with Gemini.",
                icon = Icons.Default.Palette,
                route = "workshop/logo",
                color = HotPink,
                badge = "Hot"
            ),
            ToolSuite(
                title = "AI Model Comparative Studio",
                description = "Select multiple top models (GPT-4o, Claude 3.5, Gemini Pro, DeepSeek R1). Evaluate outputs side-by-side in real-time.",
                icon = Icons.Default.CompareArrows,
                route = "workshop/comparison",
                color = Color(0xFF38BDF8),
                badge = "New"
            ),
            ToolSuite(
                title = "AI Multi-Agent Team",
                description = "Deploy CrewAI & AutoGen agent grids (PM, Designer, Engineer) to plan projects.",
                icon = Icons.Default.Groups,
                route = "agent_workspace",
                color = CyberViolet,
                badge = "Multi-Agent"
            ),
            ToolSuite(
                title = "App & Web Synthesizer",
                description = "Input requirements, generate fully responsive Kotlin/HTML screens, and render them.",
                icon = Icons.Default.Code,
                route = "workshop/web",
                color = ElectricCyan,
                badge = "Real-time"
            ),
            ToolSuite(
                title = "Cursor & Figma Visual IDE",
                description = "Experience a dual-pane Cursor & Figma IDE with a drag-and-drop UI component canvas, file explorer, and model compilers.",
                icon = Icons.Default.IntegrationInstructions,
                route = "workshop/visual_ide",
                color = Color(0xFFF43F5E),
                badge = "Cursor IDE"
            ),
            ToolSuite(
                title = "Store Publishing Agent",
                description = "Automated publishing workflow walking through keystore generation, AAB compilation, release checklists, and App Store uploads.",
                icon = Icons.Default.CloudUpload,
                route = "workshop/publishing_agent",
                color = Color(0xFF38BDF8),
                badge = "Deploy Agent"
            ),
            ToolSuite(
                title = "Spreadsheet Analyst",
                description = "Analyze databases, write formulas, and build charts using Gemini-3.1-pro reasoning.",
                icon = Icons.Default.Analytics,
                route = "workshop/spreadsheet",
                color = Color(0xFF10B981)
            ),
            ToolSuite(
                title = "AI Chatbot Sandbox",
                description = "Configure custom multi-turn chatbots with system instructions and roles.",
                icon = Icons.Default.ChatBubble,
                route = "workshop/chat",
                color = Color(0xFFF59E0B)
            ),
            ToolSuite(
                title = "AI Design System Explorer",
                description = "Browse and apply 32+ world-class developer & consumer brand design systems (Notion, Stripe, SpaceX, Raycast, and more).",
                icon = Icons.Default.Brush,
                route = "workshop/design_systems",
                color = CyberViolet,
                badge = "Interactive"
            ),
            ToolSuite(
                title = "Interactive AI Academy",
                description = "Master Jetpack Compose, Material 3, and AI agent engineering with structured lessons, interactive quizzes, and coding challenges.",
                icon = Icons.Default.School,
                route = "workshop/teaching_course",
                color = Color(0xFF8B5CF6),
                badge = "Academy"
            ),
            ToolSuite(
                title = "Premium Theme & Palette Studio",
                description = "Design custom palettes with vintage retro skins (Mac 1984, Windows 95) and neon models (rork AI, Higgsfield AI). Output themes directly.",
                icon = Icons.Default.ColorLens,
                route = "workshop/multi_color",
                color = Color(0xFFF43F5E),
                badge = "Premium"
            ),
            ToolSuite(
                title = "Global Platform telemetry",
                description = "Observe SaaS pipelines, credits, and role-based workspace collaboration logs.",
                icon = Icons.Default.Dns,
                route = "analytics",
                color = Color(0xFF3B82F6)
            )
        )
    }

    // Filter suites based on search query
    val filteredSuites = remember(searchPrompt) {
        if (searchPrompt.isBlank()) suites else {
            suites.filter {
                it.title.contains(searchPrompt, ignoreCase = true) ||
                        it.description.contains(searchPrompt, ignoreCase = true)
            }
        }
    }

    // Streaming simulated system logs to show the active "living" platform
    val logs = remember { mutableStateListOf<String>() }
    LaunchedEffect(Unit) {
        val sampleLogs = listOf(
            "🚀 System: Spinup n8n automation pipelines [OK]",
            "🤖 CrewAI: UX Designer starting wireframe iteration...",
            "⚙️ Web Builder: Synthesized 240 lines of Jetpack Compose UI",
            "🛡️ Security Proxy: Injected Gemini-3.5-flash keys securely",
            "📊 Analytics: CPU core consumption stabilized at 12%",
            "💬 Multi-Agent: Product Manager handoff to Kotlin Architect [SUCCESS]",
            "🔑 Database: Syncing saved creations to local Room database..."
        )
        logs.addAll(sampleLogs)
        while (true) {
            delay(4000)
            if (logs.size > 15) logs.removeAt(0)
            logs.add("⚡ Pipeline: Orchestrated trigger on agent grid [UTC ${System.currentTimeMillis() % 100000}]")
        }
    }

    // Mega Orchestrator Pipeline Compiler function
    suspend fun executePipeline(promptText: String) {
        val prompt = promptText.trim().ifEmpty { "Enterprise AI Observability Platform" }
        isCompilingAll = true
        
        // Animated pipeline states
        currentPipelineStep = 1
        delay(600)
        currentPipelineStep = 2
        delay(600)
        currentPipelineStep = 3
        delay(600)
        currentPipelineStep = 4
        delay(600)
        currentPipelineStep = 5
        delay(600)
        currentPipelineStep = 6
        delay(600)
        currentPipelineStep = 7
        delay(600)

        var apiSuccess = false
        var responseText = ""

        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val activeModel = when (selectedModel) {
                    "♊ Gemini 3.1 Flash-Lite" -> GeminiModel.FLASH_LITE
                    "♊ Gemini 3.1 Pro (Thinking)" -> GeminiModel.PRO
                    "🧠 DeepSeek R1 Thinking" -> GeminiModel.PRO
                    else -> GeminiModel.FLASH
                }
                val customSystemInstruction = when (selectedModel) {
                    "💬 GPT-4o Omniscience" -> "You are OpenAI's GPT-4o. Provide incredibly structured, concise, and feature-focused engineering assets."
                    "🎨 Claude 3.5 Sonnet" -> "You are Anthropic's Claude 3.5 Sonnet. Provide elegant, beautiful, and deeply strategic copy and design specs."
                    "🧠 DeepSeek R1 Thinking" -> "You are DeepSeek-R1. Include detailed reasoning traces or technical deep-dives for each block."
                    else -> "You are an elite full-stack AI orchestrator. Return your output EXACTLY in the structured delimiter format specified in the prompt."
                }
                val (resultText, _) = repository.generateAICreation(
                    prompt = """
                        Generate comprehensive AI assets for this startup/concept prompt: "$prompt".
                        Please return the assets in this EXACT format with clear delimiters so I can parse them:
                        
                        [PROJECT_TITLE]
                        (A catchy short name)
                        [GOAL]
                        (A concise description of the goal)
                        [SLOGAN]
                        (Slogan)
                        [AUDIENCE]
                        (Target audience)
                        [LOGO]
                        (Visual logo sketch description)
                        [SCREEN_DESIGN]
                        (Visual main screen layout design)
                        [KOTLIN_CODE]
                        (A small snippet of Jetpack Compose code)
                        [GEMINI_OUT]
                        (A headline/copy by Gemini model)
                        [GPT4_OUT]
                        (A headline/copy by GPT-4o model)
                        [CLAUDE_OUT]
                        (A headline/copy by Claude 3.5 model)
                        [AGENT_PM]
                        (Tasks for Project Manager)
                        [AGENT_ARCH]
                        (Tasks for UX Architect)
                        [AGENT_DEV]
                        (Tasks for Developer)
                        [SQL_SCHEMA]
                        (SQL query schema)
                        [FORMULA]
                        (Mathematical formula/metric)
                        [BOT_NAME]
                        (Chatbot persona name)
                        [BOT_INSTRUCTION]
                        (Chatbot system instructions)
                        [THEME_PRIMARY]
                        (Hex color e.g. #ffaa00)
                        [THEME_CANVAS]
                        (Hex color e.g. #111111)
                        [THEME_ACCENT]
                        (Hex color e.g. #ff007f)
                    """.trimIndent(),
                    model = activeModel,
                    systemInstruction = customSystemInstruction
                )
                if (resultText.isNotEmpty() && !resultText.startsWith("Error") && !resultText.startsWith("API Key")) {
                    responseText = resultText
                    apiSuccess = true
                }
            } catch (e: Exception) {
                // fall back gracefully
            }
        }

        if (apiSuccess) {
            fun extractBlock(tag: String, default: String): String {
                val startTag = "[$tag]"
                val startIndex = responseText.indexOf(startTag)
                if (startIndex == -1) return default
                val contentStart = startIndex + startTag.length
                var endIndex = responseText.indexOf("[", contentStart)
                if (endIndex == -1) endIndex = responseText.length
                return responseText.substring(contentStart, endIndex).trim()
            }

            generatedProjectTitle = extractBlock("PROJECT_TITLE", prompt + " App")
            generatedGoal = extractBlock("GOAL", "A custom integrated solution for $prompt")
            genSlogan = extractBlock("SLOGAN", "Powered by Dream AI Orchestrator.")
            genAudience = extractBlock("AUDIENCE", "Target clients and automated system consumers.")
            genLogoConcept = extractBlock("LOGO", "A visual layout matching $prompt")
            genMainScreenDesign = extractBlock("SCREEN_DESIGN", "Interactive dashboard centering custom assets.")
            genKotlinCode = extractBlock("KOTLIN_CODE", "// Compose Code\n@Composable\nfun MyGeneratedView() { ... }")
            genModelGemini = extractBlock("GEMINI_OUT", "Fast, light copy.")
            genModelGpt = extractBlock("GPT4_OUT", "Technical detail copy.")
            genModelClaude = extractBlock("CLAUDE_OUT", "Creative, deep copy.")
            genAgentPm = extractBlock("AGENT_PM", "Configure pipeline logs.")
            genAgentArch = extractBlock("AGENT_ARCH", "Mock wireframes.")
            genAgentDev = extractBlock("AGENT_DEV", "Establish Room db schema.")
            genSqlSchema = extractBlock("SQL_SCHEMA", "CREATE TABLE generated_metrics (...)")
            genFormula = extractBlock("FORMULA", "Revenue = Conversions * ARPU")
            genBotName = extractBlock("BOT_NAME", "System Bot")
            genBotInstruction = extractBlock("BOT_INSTRUCTION", "You are a helpful assistant.")
            genThemePrimary = extractBlock("THEME_PRIMARY", "#6366F1")
            genThemeCanvas = extractBlock("THEME_CANVAS", "#0E0E14")
            genThemeAccent = extractBlock("THEME_ACCENT", "#EC4899")
        } else {
            // Intelligent high-fidelity fallback generator matching prompt keywords
            val lower = prompt.lowercase()
            if (lower.contains("coffee") || lower.contains("cafe") || lower.contains("retail") || lower.contains("beans")) {
                generatedProjectTitle = "CozyBeans Platform"
                generatedGoal = "A cozy, premium coffee retail platform combining real-time bean freshness telemetry, automated supply-chain ordering, and coffee-sourcing insights."
                genSlogan = "Savor the trace. Experience coffee from soil to cup in real-time."
                genAudience = "Artisanal coffee shops, high-horizon roasters, and luxury caffeine lovers."
                genLogoConcept = "A warm, stylized circular brown coffee bean vector overlayed with glowing golden latitude grid-lines."
                genMainScreenDesign = "A coffee-house display screen with cozy wood-grain design, listing premium organic origins, a real-time roast temperature spark line, and an ordering slot."
                genKotlinCode = """
@Composable
fun CozyBeansOrderScreen() {
    Column(modifier = Modifier.background(Color(0xFF2B1B17)).padding(16.dp)) {
        Text("Active Roaster Temp: 198°C", color = Color(0xFFFFD700))
        Button(onClick = { /* order */ }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC68E17))) {
            Text("Dispense Cozy Latte", color = Color.White)
        }
    }
}
                """.trimIndent()
                genModelGemini = "CozyBeans puts micro-telemetry inside your favorite cup."
                genModelGpt = "Automate temperature-drift logging on high-density roasting channels."
                genModelClaude = "A beautifully balanced retail experience. Where local heritage meets sub-second IoT tracking."
                genAgentPm = "Develop fresh coffee telemetry schema and roasting threshold rules."
                genAgentArch = "Draft vintage wood-palette wireframes for mobile and checkout tablet."
                genAgentDev = "Configure Room DB bean-inventory cache and connect temperature sensor API."
                genSqlSchema = "CREATE TABLE coffee_roasts (\n  id INTEGER PRIMARY KEY,\n  bean_origin TEXT,\n  roast_level TEXT,\n  temp_celsius REAL,\n  timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP\n);"
                genFormula = "Bean Freshness Score = 100 - (Days Since Roast * 2.5) - (Humidity % * 0.4)"
                genBotName = "Cozy Cafe Barista"
                genBotInstruction = "You are a warm, highly knowledgeable head barista at CozyBeans. You suggest custom roast blends, explain bean origins, and recommend brewing methods."
                genThemePrimary = "#D2B48C"
                genThemeCanvas = "#1B120C"
                genThemeAccent = "#F4A460"
            } else if (lower.contains("health") || lower.contains("fit") || lower.contains("gym") || lower.contains("coach") || lower.contains("metabolic")) {
                generatedProjectTitle = "PulseZen AI"
                generatedGoal = "An elite, responsive physical biometric workspace integrating telemetry sensor data, daily workout generation, and customized hydration tracking."
                genSlogan = "Sync your rhythm. Dominate your performance."
                genAudience = "Athletes, high-performance biohackers, and mindfulness coaching practitioners."
                genLogoConcept = "An electric lime double-helix strand overlapping with a hot-pink pulsing heartbeat waveform."
                genMainScreenDesign = "A metabolic dashboard layout showing dynamic VO2 peak values, daily calorie progress circles, and personalized workout cards."
                genKotlinCode = """
@Composable
fun PulseMetricsCard() {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))) {
        Row(modifier = Modifier.padding(16.dp)) {
            Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.Red)
            Text("Biometric Pulse: 72 BPM", color = Color.White)
        }
    }
}
                """.trimIndent()
                genModelGemini = "Biometric telemetry built for high-altitude endurance loops."
                genModelGpt = "Aggregate wearable API data pools and compile calorie targets in real-time."
                genModelClaude = "Transforming movement into medicine. Track, synthesize, and adjust your lifestyle via adaptive neural feedback."
                genAgentPm = "Outline workout schemas and specify health-sensor integration thresholds."
                genAgentArch = "Wireframe dynamic progress graphs and dark high-contrast biometric charts."
                genAgentDev = "Set up Google Fit API handlers and implement Room DB workout logging."
                genSqlSchema = "CREATE TABLE biometric_logs (\n  id INTEGER PRIMARY KEY,\n  heart_rate INTEGER,\n  active_calories REAL,\n  sleep_hours REAL,\n  timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP\n);"
                genFormula = "Caloric Budget = (BMR * Activity Multiplier) - Workout Burn + Deficit Goal"
                genBotName = "Elite Performance Coach"
                genBotInstruction = "You are an elite, highly encouraging athletic and nutrition coach. You design workout routines, answer recovery queries, and calculate optimal hydration levels."
                genThemePrimary = "#ADFF2F"
                genThemeCanvas = "#050B14"
                genThemeAccent = "#FF00FF"
            } else if (lower.contains("fashion") || lower.contains("design") || lower.contains("style") || lower.contains("luxury") || lower.contains("boutique")) {
                generatedProjectTitle = "AuraAtelier Suite"
                generatedGoal = "A luxury fashion design and production console. Generates visual fabric patterns, compares designer styles, and manages material logistics."
                genSlogan = "Haute couture, synthesized."
                genAudience = "Luxury clothing brands, independent boutique owners, and digital apparel designers."
                genLogoConcept = "A sleek minimalist gold outline of an abstract mannequin head flanked by elegant serif typography."
                genMainScreenDesign = "A digital fabric studio workspace showcasing vector pattern panels, dynamic palette selections, and a premium catalog preview."
                genKotlinCode = """
@Composable
fun FabricStudioItem() {
    Box(modifier = Modifier.size(80.dp).background(Color(0xFFE6C280)).border(1.dp, Color.White)) {
        Text("Silk Brocade Pattern", color = Color.Black, fontSize = 9.sp)
    }
}
                """.trimIndent()
                genModelGemini = "AuraAtelier bridges traditional premium craftsmanship and frontier design models."
                genModelGpt = "Structure catalog item hierarchies and export material consumption specifications."
                genModelClaude = "Where textile traditions breathe on digital canvas. Elevate your brand with customized generative luxury templates."
                genAgentPm = "Create catalog item milestones and organize fashion-week launch timeline."
                genAgentArch = "Design clean off-white high-contrast visual grids and serif brand guidelines."
                genAgentDev = "Wire up SVG vector asset generation and implement Room DB fabric cache."
                genSqlSchema = "CREATE TABLE boutique_items (\n  id INTEGER PRIMARY KEY,\n  item_name TEXT,\n  fabric_type TEXT,\n  production_cost REAL,\n  timestamp TIMESTAMP\n);"
                genFormula = "Production Price = (Material Cost * 1.5) + Labor + Designer Premium Markup"
                genBotName = "Aura Luxury Stylist"
                genBotInstruction = "You are an experienced, sophisticated luxury fashion stylist and designer. You advise clients on clothing pairings, material sustainability, and custom sizes."
                genThemePrimary = "#D4AF37"
                genThemeCanvas = "#0D0D0D"
                genThemeAccent = "#E6C280"
            } else {
                // Universal default (AI Observability Suite!)
                generatedProjectTitle = "DreamObservability SaaS"
                generatedGoal = "A continuous, real-time observability & telemetry brand built on deep midnight slate backdrops, electric neon cyan accents, and hand-drawn stickers. Tracks LLM latency, token spending, and drift metrics."
                genSlogan = "Continuous telemetry for the frontier-AI era."
                genAudience = "Enterprise DevOps, ML Engineers, and AI Product Owners."
                genLogoConcept = "A sleek futuristic neon hexagon with concentric circular radar waveforms pulsing outwards."
                genMainScreenDesign = "Interactive telemetry control deck displaying live LLM request rates, real-time pipeline status cards, and action buttons to reboot servers."
                genKotlinCode = """
// Synthesized Observability Telemetry Card
@Composable
fun TelemetryScreen() {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Observability Node-Alpha", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusIndicator(label = "Latency", value = "12ms", active = true)
            StatusIndicator(label = "GPU Load", value = "42%", active = true)
        }
    }
}
                """.trimIndent()
                genModelGemini = "A bold, fast, and light landing page headline: 'Telemetry that keeps up with your agents.'"
                genModelGpt = "A technical, feature-focused value prop: 'Observe. Analyze. Restructure. Your complete LLM pipeline in a single pane.'"
                genModelClaude = "An elegant, strategic overview: 'Bridge the visibility gap. Experience sub-millisecond instrumentation designed specifically for next-generation intelligence grids.'"
                genAgentPm = "Define core telemetry schemas (latency, cost, token tracking) and construct n8n pipeline specs."
                genAgentArch = "Develop a glassmorphic dashboard screen in Jetpack Compose utilizing space-slate themes and glowing neon charts."
                genAgentDev = "Wire up Room database persistence and telemetry streaming web-sockets."
                genSqlSchema = "CREATE TABLE telemetry_metrics (\n  id INTEGER PRIMARY KEY,\n  agent_id TEXT,\n  latency_ms INTEGER,\n  token_cost REAL,\n  timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP\n);"
                genFormula = "MRR Growth = (New SaaS Clients * ARPU) + Expansion Revenue - Churn Loss"
                genBotName = "Observability & DevOps Wizard"
                genBotInstruction = "You are an expert site reliability engineer and LLM observability architect. You guide enterprise clients on setting up telemetry, logging token consumption, and optimizing prompt latency."
                genThemePrimary = "#00E5FF"
                genThemeCanvas = "#0E0E14"
                genThemeAccent = "#FF007F"
            }
        }

        // Save complete compiled bundle into Room Database for analytics/viewing
        try {
            val bundleJson = """
                {
                  "projectTitle": "$generatedProjectTitle",
                  "goal": "$generatedGoal",
                  "slogan": "$genSlogan",
                  "audience": "$genAudience",
                  "logo": "$genLogoConcept",
                  "screenDesign": "$genMainScreenDesign",
                  "kotlinCode": "${genKotlinCode.replace("\n", "\\n").replace("\"", "\\\"")}",
                  "gemini": "$genModelGemini",
                  "gpt": "$genModelGpt",
                  "claude": "$genModelClaude",
                  "agentPm": "$genAgentPm",
                  "agentArch": "$genAgentArch",
                  "agentDev": "$genAgentDev",
                  "sqlSchema": "${genSqlSchema.replace("\n", "\\n").replace("\"", "\\\"")}",
                  "formula": "$genFormula",
                  "botName": "$genBotName",
                  "botInstruction": "$genBotInstruction",
                  "themePrimary": "$genThemePrimary",
                  "themeCanvas": "$genThemeCanvas",
                  "themeAccent": "$genThemeAccent"
                }
            """.trimIndent()
            repository.saveArtifact(
                title = generatedProjectTitle,
                type = "client_mega_bundle",
                content = bundleJson
            )
        } catch (e: Exception) {
            // safe check
        }

        // Reset live chatbot testing
        chatMessages.clear()
        chatMessages.add("bot" to "Hello! I am your newly synthesized $genBotName. Ask me anything about $generatedProjectTitle!")

        currentPipelineStep = 8
        isCompilingAll = false
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SpaceDark)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
    ) {
        // App Header
        item {
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left: Model Dropdown
                    Box {
                        Surface(
                            onClick = { showModelDropdown = true },
                            color = Color(0xFF16161E),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(0.5.dp, Color(0x33FFFFFF)),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = selectedModel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = MutedSlate,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showModelDropdown,
                            onDismissRequest = { showModelDropdown = false },
                            modifier = Modifier.background(Color(0xFF16161E))
                        ) {
                            listOf(
                                "♊ Gemini 3.1 Flash-Lite",
                                "♊ Gemini 3.5 Flash",
                                "♊ Gemini 3.1 Pro (Thinking)",
                                "💬 GPT-4o Omniscience",
                                "🎨 Claude 3.5 Sonnet",
                                "🧠 DeepSeek R1 Thinking"
                            ).forEach { modelName ->
                                DropdownMenuItem(
                                    text = { Text(modelName, color = Color.White, fontSize = 12.sp) },
                                    onClick = {
                                        selectedModel = modelName
                                        showModelDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    // Right: Apps Button and Profile Icon
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Quick Apps Menu launcher (ChatGPT style)
                        IconButton(
                            onClick = { showAppsBottomSheet = true },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF16161E))
                                .border(0.5.dp, CyberViolet.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Apps,
                                contentDescription = "Quick Apps Menu",
                                tint = ElectricCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // User profile badge with "HA" (HAK ARTS)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .border(2.dp, CyberViolet.copy(alpha = 0.3f), CircleShape)
                                .background(Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF475569)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "HA",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                // Extended Thinking toggle (glowing Gemini style)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = if (isThinkingExtended) HotPink else MutedSlate,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Extended Reasoning Level",
                            fontSize = 11.sp,
                            color = if (isThinkingExtended) Color.White else MutedSlate
                        )
                    }
                    Switch(
                        checked = isThinkingExtended,
                        onCheckedChange = { isThinkingExtended = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CyberViolet,
                            checkedTrackColor = CyberViolet.copy(alpha = 0.4f),
                            uncheckedThumbColor = Color.DarkGray,
                            uncheckedTrackColor = Color.Black
                        )
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Gemini-style Title: "What's next, HAK ARTS?"
                Text(
                    text = "What's next, HAK ARTS?",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                    style = LocalTextStyle.current.copy(
                        brush = Brush.linearGradient(
                            colors = listOf(ElectricCyan, HotPink, CyberViolet)
                        )
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Enterprise multi-model platform orchestrated with local SQLite database.",
                    fontSize = 11.sp,
                    color = MutedSlate
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Mode Selector Segmented Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF16161E))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        "portal" to "⚡ Client's All-in-One Console",
                        "explore" to "Explore Product Suites (10)"
                    ).forEach { (mode, label) ->
                        val isSelected = currentMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) CyberViolet else Color.Transparent)
                                .clickable { currentMode = mode }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) Color.White else MutedSlate,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        // Mode specific render
        if (currentMode == "portal") {
            // --- ONBOARDING QUIZ & DAILY QUESTS CARD ---
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_quests_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = HotPink,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "QUESTS & FREE ACCESS PASS",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ElectricCyan,
                                    letterSpacing = 1.sp
                                )
                            }
                            // Show active theme
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CyberViolet.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "THEME: ${com.example.ui.theme.AppThemeConfig.activeThemeName.uppercase()}",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberViolet
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Elite token countdown area
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF16161E))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (hasActiveToken) Color(0xFF10B981).copy(alpha = 0.2f) else Color(0x1AFFFFFF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (hasActiveToken) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (hasActiveToken) Color(0xFF10B981) else MutedSlate,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (hasActiveToken) "NOVA ELITE TOKEN ACTIVE" else "NO TOKEN PRESENT",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (hasActiveToken) Color(0xFF10B981) else MutedSlate
                                    )
                                    Text(
                                        text = if (hasActiveToken) "All premium suites & tools unlocked!" else "Complete onboarding to claim access",
                                        fontSize = 10.sp,
                                        color = MutedSlate
                                    )
                                }
                            }

                            // Countdown text
                            if (hasActiveToken) {
                                val hours = tokenTimeLeftSeconds / 3600
                                val minutes = (tokenTimeLeftSeconds % 3600) / 60
                                val seconds = tokenTimeLeftSeconds % 60
                                val timeStr = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "TIME REMAINING",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = HotPink
                                    )
                                    Text(
                                        text = timeStr,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            } else {
                                Button(
                                    onClick = {
                                        quizStep = 1
                                        showQuizDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = HotPink),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.height(32.dp),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text("CLAIM PASS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Daily Quests Metrics
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🎯 DAILY GOALS PROGRESS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "$completedGoalsCount/3 COMPLETED",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = ElectricCyan
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Progress bar
                        LinearProgressIndicator(
                            progress = completedGoalsCount / 3.0f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = ElectricCyan,
                            trackColor = Color(0xFF16161E)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Goals checklist
                        val goals = listOf(
                            Triple("Synthesize a complete AI workspace", goalBrandCompleted, "Execute the pipeline or compile a brand"),
                            Triple("Configure custom chatbot system", goalChatCompleted, "Send a message in the custom Chatbot tab below"),
                            Triple("Explore 32+ premium Design Systems", goalDesignCompleted, "Open individual tools in the 'Explore' menu")
                        )

                        goals.forEachIndexed { i, (title, isDone, sub) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isDone) Color(0xFF10B981) else MutedSlate,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = title,
                                        fontSize = 11.sp,
                                        fontWeight = if (isDone) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isDone) Color(0xFFE2E8F0) else MutedSlate
                                    )
                                    Text(
                                        text = sub,
                                        fontSize = 9.sp,
                                        color = MutedSlate
                                    )
                                }
                            }
                        }

                        // Achievement / Token claim extension
                        if (hasCompletedQuiz) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Want to refresh your preference?",
                                    fontSize = 10.sp,
                                    color = MutedSlate
                                )
                                Text(
                                    text = "Retake Quiz",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberViolet,
                                    modifier = Modifier.clickable {
                                        quizStep = 1
                                        showQuizDialog = true
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // --- MODE 1: CLIENT'S DIRECT ONE-CLICK MEGA CONSOLE ---
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                            Text(
                                text = "ENTERPRISE ONE-CLICK AI AUTOMATION",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = ElectricCyan,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Describe your business idea or system. We will compile a complete brand kit, multi-model strategic copy, UX wireframe, Database SQL architecture, and a dynamic Chatbot agent instantly.",
                                fontSize = 11.sp,
                                color = MutedSlate,
                                lineHeight = 15.sp
                            )
                            
                            Spacer(modifier = Modifier.height(14.dp))
                            
                            // Preset chips
                            Text("QUICK START PRESETS:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "🛡️ Enterprise AI Observability Platform",
                                    "☕ Cozy Wood-Caramel Coffee App",
                                    "💪 Biometric Metabolic Fitness Coach",
                                    "🎨 Luxury Gold Fashion Design Suite"
                                ).forEach { preset ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF232330))
                                            .border(0.5.dp, Color(0x33FFFFFF), RoundedCornerShape(8.dp))
                                            .clickable { clientPrompt = preset }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(preset, color = Color.White, fontSize = 11.sp)
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(14.dp))
                            
                            // Text Input Area
                            OutlinedTextField(
                                value = clientPrompt,
                                onValueChange = { clientPrompt = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("client_portal_input"),
                                placeholder = { Text("What do you want to build today?...", color = MutedSlate, fontSize = 13.sp) },
                                singleLine = false,
                                maxLines = 3,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = CyberViolet,
                                    unfocusedBorderColor = Color(0x33FFFFFF)
                                )
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Execute button
                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        executePipeline(clientPrompt)
                                    }
                                },
                                enabled = !isCompilingAll,
                                colors = ButtonDefaults.buttonColors(containerColor = CyberViolet),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("execute_pipeline_btn")
                            ) {
                                if (isCompilingAll) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("ORCHESTRATING PIPELINE...", color = Color.White, fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("⚡ EXECUTE ALL DIRECTLY & EASY", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    
                    // Pipeline Progress Console
                    if (isCompilingAll || currentPipelineStep > 0) {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(4.dp)) {
                                Text(
                                    text = "ORCHESTRATION PIPELINE ENGINE STATE",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HotPink,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                
                                val steps = listOf(
                                    "Initialize Workspace & Telemetry Context",
                                    "Synthesize Brand Identity, Logo & Slogan",
                                    "Compile Responsive Screen UI & Kotlin Code",
                                    "Evaluate Comparative Copy (GPT/Claude/Gemini)",
                                    "Deploy Multi-Agent Grid (PM, UX, Dev)",
                                    "Generate Spreadsheet DB & SQL Analytics Schema",
                                    "Spawn Custom Chatbot Persona & Save Workspace"
                                )
                                
                                steps.forEachIndexed { idx, stepLabel ->
                                    val stepNum = idx + 1
                                    val isDone = currentPipelineStep > stepNum || currentPipelineStep == 8
                                    val isActive = currentPipelineStep == stepNum
                                    
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = if (isDone) Color(0xFF10B981) else if (isActive) CyberViolet else MutedSlate,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "[$stepNum/7] $stepLabel",
                                            fontSize = 11.sp,
                                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isDone) Color(0xFFA7F3D0) else if (isActive) Color.White else MutedSlate
                                        )
                                    }
                                }
                            }
                        }
                    }
                    
                    // Output visualizers (when pipeline finishes or initial setup is active)
                    if (currentPipelineStep == 8 || currentPipelineStep == 0) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "ACTIVE WORKSPACE: $generatedProjectTitle",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            // Scrollable output tabs
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Branding", "App UI", "Comparisons", "Crew AI", "DB & Analytics", "Live Chat", "Theme/Specs", "Premium Vault").forEach { tab ->
                                    val isSel = activeOutputTab == tab
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSel) CyberViolet else Color(0xFF16161E))
                                            .border(0.5.dp, if (isSel) CyberViolet else Color(0x33FFFFFF), RoundedCornerShape(8.dp))
                                            .clickable { activeOutputTab = tab }
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = tab,
                                            color = if (isSel) Color.White else MutedSlate,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // Render Tab content
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                when (activeOutputTab) {
                                    "Branding" -> {
                                        Column(modifier = Modifier.padding(4.dp)) {
                                            Text("BRAND IDENTITY & LOGO SPEC", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ElectricCyan)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            
                                            // Mock Visual Logo Container
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(100.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Color(0xFF0F0F14))
                                                    .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(12.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Icon(
                                                        imageVector = Icons.Default.AutoAwesome,
                                                        contentDescription = null,
                                                        tint = try { Color(android.graphics.Color.parseColor(genThemePrimary)) } catch(e: Exception) { CyberViolet },
                                                        modifier = Modifier.size(32.dp)
                                                    )
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text(
                                                        text = generatedProjectTitle.uppercase(),
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = Color.White,
                                                        letterSpacing = 2.sp
                                                    )
                                                }
                                            }
                                            
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text("Slogan:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MutedSlate)
                                            Text(genSlogan, fontSize = 13.sp, color = Color.White, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                                            
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Target Audience:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MutedSlate)
                                            Text(genAudience, fontSize = 12.sp, color = Color.White)
                                            
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Logo Concept:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MutedSlate)
                                            Text(genLogoConcept, fontSize = 12.sp, color = Color.White)
                                        }
                                    }
                                    "App UI" -> {
                                        Column(modifier = Modifier.padding(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("GENERATIVE KOTLIN APP UI", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ElectricCyan)
                                                IconButton(
                                                    onClick = {
                                                        clipboardManager.setText(AnnotatedString(genKotlinCode))
                                                    },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy code", tint = MutedSlate, modifier = Modifier.size(14.dp))
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(genMainScreenDesign, fontSize = 12.sp, color = Color.White)
                                            Spacer(modifier = Modifier.height(10.dp))
                                            
                                            // Mock Screen Render representation
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(try { Color(android.graphics.Color.parseColor(genThemeCanvas)) } catch(e: Exception) { Color(0xFF090D16) })
                                                    .border(1.dp, try { Color(android.graphics.Color.parseColor(genThemePrimary)).copy(alpha = 0.3f) } catch(e: Exception) { CyberViolet }, RoundedCornerShape(12.dp))
                                                    .padding(16.dp)
                                            ) {
                                                Column(modifier = Modifier.fillMaxWidth()) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(generatedProjectTitle, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                                        Box(
                                                            modifier = Modifier
                                                                .size(8.dp)
                                                                .clip(CircleShape)
                                                                .background(Color(0xFF10B981))
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.height(12.dp))
                                                    
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(try { Color(android.graphics.Color.parseColor(genThemePrimary)).copy(alpha = 0.12f) } catch(e: Exception) { CyberViolet.copy(alpha = 0.12f) })
                                                            .border(0.5.dp, try { Color(android.graphics.Color.parseColor(genThemePrimary)).copy(alpha = 0.25f) } catch(e: Exception) { CyberViolet }, RoundedCornerShape(8.dp))
                                                            .padding(12.dp)
                                                    ) {
                                                        Column {
                                                            Text("PROMPT-SYNTHESIZED LIVE DECK", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = try { Color(android.graphics.Color.parseColor(genThemePrimary)) } catch(e: Exception) { CyberViolet })
                                                            Spacer(modifier = Modifier.height(4.dp))
                                                            Text(genMainScreenDesign, fontSize = 11.sp, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                                        }
                                                    }
                                                    
                                                    Spacer(modifier = Modifier.height(14.dp))
                                                    
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Button(
                                                            onClick = {},
                                                            colors = ButtonDefaults.buttonColors(containerColor = try { Color(android.graphics.Color.parseColor(genThemePrimary)) } catch(e: Exception) { CyberViolet }),
                                                            shape = RoundedCornerShape(8.dp),
                                                            modifier = Modifier.weight(1f).height(36.dp)
                                                        ) {
                                                            Text("Primary Action", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                                        }
                                                        Button(
                                                            onClick = {},
                                                            colors = ButtonDefaults.buttonColors(containerColor = try { Color(android.graphics.Color.parseColor(genThemeAccent)).copy(alpha = 0.2f) } catch(e: Exception) { HotPink.copy(alpha = 0.2f) }),
                                                            shape = RoundedCornerShape(8.dp),
                                                            border = BorderStroke(0.5.dp, try { Color(android.graphics.Color.parseColor(genThemeAccent)) } catch(e: Exception) { HotPink }),
                                                            modifier = Modifier.weight(1f).height(36.dp)
                                                        ) {
                                                            Text("Secondary", fontSize = 11.sp, color = Color.White)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    "Comparisons" -> {
                                        Column(modifier = Modifier.padding(4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text("TRIPLE-MODEL COMPARATIVE COPY STUDIO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ElectricCyan)
                                            
                                            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF16161E)), border = BorderStroke(0.5.dp, Color(0xFF38BDF8))) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF38BDF8)))
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text("GEMINI-3.5-FLASH", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8))
                                                    }
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(genModelGemini, fontSize = 11.sp, color = Color.White)
                                                }
                                            }
                                            
                                            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF16161E)), border = BorderStroke(0.5.dp, Color(0xFFA78BFA))) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFA78BFA)))
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text("CLAUDE-3.5-SONNET", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFA78BFA))
                                                    }
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(genModelClaude, fontSize = 11.sp, color = Color.White)
                                                }
                                            }
                                            
                                            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF16161E)), border = BorderStroke(0.5.dp, Color(0xFF10B981))) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF10B981)))
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text("GPT-4O ENTERPRISE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                                                    }
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(genModelGpt, fontSize = 11.sp, color = Color.White)
                                                }
                                            }
                                        }
                                    }
                                    "Crew AI" -> {
                                        Column(modifier = Modifier.padding(4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text("MULTI-AGENT CREW AUTOMATION PLAN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ElectricCyan)
                                            
                                            listOf(
                                                Triple("Product Manager", genAgentPm, Color(0xFF10B981)),
                                                Triple("UX Lead Architect", genAgentArch, Color(0xFF3B82F6)),
                                                Triple("Kotlin Engineer", genAgentDev, CyberViolet)
                                            ).forEach { (role, task, color) ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color(0xFF16161E))
                                                        .padding(10.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .width(4.dp)
                                                            .height(36.dp)
                                                            .clip(RoundedCornerShape(2.dp))
                                                            .background(color)
                                                    )
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Column {
                                                        Text(role, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
                                                        Spacer(modifier = Modifier.height(2.dp))
                                                        Text(task, fontSize = 11.sp, color = Color.White)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    "DB & Analytics" -> {
                                        Column(modifier = Modifier.padding(4.dp)) {
                                            Text("DATABASE SCHEMA & METRICS FORMULA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ElectricCyan)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            
                                            Text("SaaS Mathematical Growth Formula:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MutedSlate)
                                            Text(genFormula, fontSize = 12.sp, color = Color.White, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                                            
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text("Postgres / SQLite Database Schema:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MutedSlate)
                                            
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFF0F0F14))
                                                    .padding(10.dp)
                                            ) {
                                                Text(
                                                    text = genSqlSchema,
                                                    fontSize = 11.sp,
                                                    color = Color(0xFFA7F3D0),
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            }
                                        }
                                    }
                                    "Live Chat" -> {
                                        Column(modifier = Modifier.padding(4.dp)) {
                                            Text("INTEGRATED CHATBOT AGENT PREVIEW", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ElectricCyan)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text("Live testing for customized chatbot persona: $genBotName", fontSize = 10.sp, color = MutedSlate)
                                            Spacer(modifier = Modifier.height(10.dp))
                                            
                                            // Message bubble list
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(180.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFF0F0F14))
                                                    .border(0.5.dp, Color(0x1AFFFFFF), RoundedCornerShape(8.dp))
                                                    .padding(8.dp)
                                            ) {
                                                LazyColumn(
                                                    modifier = Modifier.fillMaxSize(),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    items(chatMessages.toList()) { msg ->
                                                        val isBot = msg.first == "bot"
                                                        Column(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalAlignment = if (isBot) Alignment.Start else Alignment.End
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .clip(RoundedCornerShape(
                                                                        topStart = 12.dp,
                                                                        topEnd = 12.dp,
                                                                        bottomStart = if (isBot) 0.dp else 12.dp,
                                                                        bottomEnd = if (isBot) 12.dp else 0.dp
                                                                    ))
                                                                    .background(if (isBot) Color(0xFF1E1B4B) else CyberViolet)
                                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                                            ) {
                                                                Text(msg.second, color = Color.White, fontSize = 12.sp)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            
                                            Spacer(modifier = Modifier.height(8.dp))
                                            
                                            // Chat input bar
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                OutlinedTextField(
                                                    value = chatInput,
                                                    onValueChange = { chatInput = it },
                                                    placeholder = { Text("Ask your customized agent...", fontSize = 12.sp) },
                                                    modifier = Modifier.weight(1f),
                                                    singleLine = true,
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedTextColor = Color.White,
                                                        unfocusedTextColor = Color.White,
                                                        focusedBorderColor = CyberViolet,
                                                        unfocusedBorderColor = Color(0x33FFFFFF)
                                                    )
                                                )
                                                IconButton(
                                                    onClick = {
                                                        if (chatInput.isNotBlank()) {
                                                            val userText = chatInput
                                                            chatMessages.add("user" to userText)
                                                            chatInput = ""
                                                            coroutineScope.launch {
                                                                isChatSending = true
                                                                val activeModel = when (selectedModel) {
                                                                    "♊ Gemini 3.1 Flash-Lite" -> GeminiModel.FLASH_LITE
                                                                    "♊ Gemini 3.1 Pro (Thinking)" -> GeminiModel.PRO
                                                                    "🧠 DeepSeek R1 Thinking" -> GeminiModel.PRO
                                                                    else -> GeminiModel.FLASH
                                                                }
                                                                val (ans, _) = repository.generateAICreation(
                                                                    prompt = userText,
                                                                    model = activeModel,
                                                                    systemInstruction = genBotInstruction,
                                                                    enableSearch = false,
                                                                    conversationHistory = chatMessages.map { Content(parts = listOf(Part(text = it.second)), role = if (it.first == "bot") "model" else "user") }
                                                                )
                                                                chatMessages.add("bot" to ans)
                                                                isChatSending = false
                                                            }
                                                        }
                                                    },
                                                    enabled = !isChatSending,
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(CyberViolet)
                                                ) {
                                                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                                                }
                                            }
                                        }
                                    }
                                    "Theme/Specs" -> {
                                        Column(modifier = Modifier.padding(4.dp)) {
                                            Text("BRAND COLOR TOKENS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ElectricCyan)
                                            Spacer(modifier = Modifier.height(10.dp))
                                            
                                            // Dynamic Theme apply
                                            Button(
                                                onClick = {
                                                    try {
                                                        AppThemeConfig.activeThemeName = generatedProjectTitle
                                                        AppThemeConfig.primaryColor = Color(android.graphics.Color.parseColor(genThemePrimary))
                                                        AppThemeConfig.canvasColor = Color(android.graphics.Color.parseColor(genThemeCanvas))
                                                        AppThemeConfig.accentColor = Color(android.graphics.Color.parseColor(genThemeAccent))
                                                        AppThemeConfig.isDarkTheme = true
                                                        AppThemeConfig.cornerRadius = 12
                                                    } catch (e: Exception) {
                                                        // Fall back
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = CyberViolet),
                                                modifier = Modifier.fillMaxWidth().testTag("apply_theme_button")
                                            ) {
                                                Icon(Icons.Default.Brush, contentDescription = null, tint = Color.White)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Apply Generated Theme to App", fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                            
                                            Spacer(modifier = Modifier.height(14.dp))
                                            
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                listOf(
                                                    "Primary" to genThemePrimary,
                                                    "Canvas" to genThemeCanvas,
                                                    "Accent" to genThemeAccent
                                                ).forEach { (label, hex) ->
                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(40.dp)
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(
                                                                    try {
                                                                        Color(android.graphics.Color.parseColor(hex))
                                                                    } catch(e: Exception) {
                                                                        CyberViolet
                                                                    }
                                                                )
                                                                .border(0.5.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                                        )
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                        Text(hex, fontSize = 9.sp, color = MutedSlate)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    "Premium Vault" -> {
                                        Column(modifier = Modifier.padding(4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Text(
                                                text = "NOVA PRIME • CREATOR EMPIRE VAULT",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = ElectricCyan,
                                                letterSpacing = 1.sp
                                            )
                                            
                                            Text(
                                                text = "Accelerate your AI agency. Unlock premium models, master guides, and custom n8n workspace templates directly via secured checkout options.",
                                                fontSize = 11.sp,
                                                color = MutedSlate,
                                                lineHeight = 14.sp
                                            )
                                            
                                            Divider(color = Color(0x11FFFFFF), thickness = 0.5.dp)
                                            
                                            Text(
                                                text = "SELECT AN ELITE BUSINESS SUITE PACK",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                            
                                            var selectedPlan by remember { mutableStateOf("mega_bundle") }
                                            
                                            val plans = listOf(
                                                Triple("vault_2026", "Creator Empire Vault 2026", "$10.00"),
                                                Triple("nova_prime", "NOVA PRIME AI Income System", "$25.00"),
                                                Triple("mega_bundle", "The 4-in-1 AI Income Mega Bundle", "$47.00")
                                            )
                                            
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                plans.forEach { (planId, planName, planPrice) ->
                                                    val isPlanSel = selectedPlan == planId
                                                    Card(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clickable { selectedPlan = planId },
                                                        colors = CardDefaults.cardColors(
                                                            containerColor = if (isPlanSel) CyberViolet.copy(alpha = 0.15f) else Color(0xFF16161E)
                                                        ),
                                                        border = BorderStroke(
                                                            width = if (isPlanSel) 1.5.dp else 0.5.dp,
                                                            color = if (isPlanSel) CyberViolet else Color(0x33FFFFFF)
                                                        )
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(10.dp),
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Text(
                                                                text = planName,
                                                                fontSize = 9.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (isPlanSel) Color.White else MutedSlate,
                                                                maxLines = 2,
                                                                overflow = TextOverflow.Ellipsis,
                                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                                            )
                                                            Text(
                                                                text = planPrice,
                                                                fontSize = 14.sp,
                                                                fontWeight = FontWeight.Black,
                                                                color = if (isPlanSel) HotPink else Color.White
                                                            )
                                                            if (planId == "mega_bundle") {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .clip(RoundedCornerShape(4.dp))
                                                                        .background(HotPink.copy(alpha = 0.2f))
                                                                        .border(0.5.dp, HotPink, RoundedCornerShape(4.dp))
                                                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                                                ) {
                                                                    Text("BEST VALUE", fontSize = 7.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            
                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F0F14)),
                                                border = BorderStroke(0.5.dp, Color(0x22FFFFFF))
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text("SECURE PAYMENT PORTAL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ElectricCyan)
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(12.dp))
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text("End-to-End Cryptographic SSL", fontSize = 9.sp, color = Color(0xFF10B981))
                                                        }
                                                    }
                                                    
                                                    var paymentMethod by remember { mutableStateOf("paypal") }
                                                    
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(Color(0xFF1E1E26))
                                                            .padding(2.dp)
                                                    ) {
                                                        listOf("paypal" to "PayPal Gateway", "bank" to "Sri Lanka Bank Wire").forEach { (method, label) ->
                                                            val isMethodSel = paymentMethod == method
                                                            Box(
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .clip(RoundedCornerShape(6.dp))
                                                                    .background(if (isMethodSel) CyberViolet else Color.Transparent)
                                                                    .clickable { paymentMethod = method }
                                                                    .padding(vertical = 6.dp),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Text(
                                                                    text = label,
                                                                    color = if (isMethodSel) Color.White else MutedSlate,
                                                                    fontSize = 10.sp,
                                                                    fontWeight = FontWeight.Bold
                                                                )
                                                            }
                                                        }
                                                    }
                                                    
                                                    if (paymentMethod == "paypal") {
                                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                            Text("Recipient PayPal Address:", fontSize = 9.sp, color = MutedSlate)
                                                            Row(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .clip(RoundedCornerShape(6.dp))
                                                                    .background(Color(0xFF16161E))
                                                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Text("weltecosystem@gmail.com", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Medium)
                                                                IconButton(
                                                                    onClick = { clipboardManager.setText(AnnotatedString("weltecosystem@gmail.com")) },
                                                                    modifier = Modifier.size(24.dp)
                                                                ) {
                                                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy PayPal", tint = ElectricCyan, modifier = Modifier.size(14.dp))
                                                                }
                                                            }
                                                            Text("Instructions: Send the payment amount using your selected package price above to this PayPal address. Please enter your active email address in the transaction notes. Your activation license key will be delivered instantly.", fontSize = 9.sp, color = MutedSlate, lineHeight = 12.sp)
                                                        }
                                                    } else {
                                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                            Text("Local Bank Wire Details (Commercial Bank Sri Lanka):", fontSize = 9.sp, color = MutedSlate)
                                                            
                                                            val bankDetails = listOf(
                                                                "Account Name" to "MASTER MOHAMED ASIF AHAMAD HAKEEM",
                                                                "Account Number" to "8022405704",
                                                                "Currency" to "LKR (Sri Lankan Rupee)",
                                                                "Bank Name" to "Commercial Bank PLC",
                                                                "Branch" to "Main Office Branch, Colombo"
                                                            )
                                                            
                                                            bankDetails.forEach { (key, value) ->
                                                                Row(
                                                                    modifier = Modifier
                                                                        .fillMaxWidth()
                                                                        .clip(RoundedCornerShape(6.dp))
                                                                        .background(Color(0xFF16161E))
                                                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                                    verticalAlignment = Alignment.CenterVertically
                                                                ) {
                                                                    Column {
                                                                        Text(key, fontSize = 8.sp, color = MutedSlate)
                                                                        Text(value, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                                                                    }
                                                                    IconButton(
                                                                        onClick = { clipboardManager.setText(AnnotatedString(value)) },
                                                                        modifier = Modifier.size(20.dp)
                                                                    ) {
                                                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy $key", tint = ElectricCyan, modifier = Modifier.size(12.dp))
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            
                                            Text(
                                                text = "DAILY STRATEGIC INSPIRATION BOARD",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                            
                                            val quotes = listOf(
                                                Pair("The future belongs to those who build. Synthesize your ideas, automate your pipeline, and claim your empire.", "Creator Empire Vault"),
                                                Pair("Your startup doesn't need a million dollars; it needs absolute, relentless focus on sub-second value creation.", "Nova Prime System"),
                                                Pair("Don't wait for opportunity. Orchestrate it with modern AI systems and pure execution.", "The 30-Day Wealth Sprint"),
                                                Pair("Code is the leverage, AI is the amplifier, but your vision is the ultimate engine of growth.", "Ahamad Hakeem"),
                                                Pair("A scale-up is simply a sequence of automated decisions executed flawlessly in real-time.", "Premium Enterprise Portal")
                                            )
                                            
                                            var activeQuoteIdx by remember { mutableStateOf(0) }
                                            
                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = Color(0xFF16161E)),
                                                border = BorderStroke(0.5.dp, CyberViolet.copy(alpha = 0.5f))
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = HotPink, modifier = Modifier.size(16.dp))
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text("CREATOR QUOTE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = HotPink)
                                                        }
                                                        Row(
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            IconButton(
                                                                onClick = {
                                                                    activeQuoteIdx = (activeQuoteIdx - 1 + quotes.size) % quotes.size
                                                                },
                                                                modifier = Modifier.size(24.dp)
                                                            ) {
                                                                Icon(Icons.Default.ArrowBack, contentDescription = "Previous quote", tint = Color.White, modifier = Modifier.size(12.dp))
                                                            }
                                                            Text("${activeQuoteIdx + 1}/${quotes.size}", fontSize = 9.sp, color = MutedSlate)
                                                            IconButton(
                                                                onClick = {
                                                                    activeQuoteIdx = (activeQuoteIdx + 1) % quotes.size
                                                                },
                                                                modifier = Modifier.size(24.dp)
                                                            ) {
                                                                Icon(Icons.Default.ArrowForward, contentDescription = "Next quote", tint = Color.White, modifier = Modifier.size(12.dp))
                                                            }
                                                        }
                                                    }
                                                    Text(
                                                        text = "\"${quotes[activeQuoteIdx].first}\"",
                                                        fontSize = 12.sp,
                                                        color = Color.White,
                                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                                        lineHeight = 16.sp
                                                    )
                                                    Text(
                                                        text = "— Source: ${quotes[activeQuoteIdx].second}",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = ElectricCyan,
                                                        modifier = Modifier.align(Alignment.End)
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
        } else {
            // --- MODE 2: THE ORIGINAL ELITE TELEMETRY & PRODUCT WORKSPACES GRID ---
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1.2f)) {
                            Text(
                                text = "LIVE SYSTEM TELEMETRY",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ElectricCyan,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "6 Specialized Workspaces",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.GeneratingTokens,
                                    contentDescription = null,
                                    tint = HotPink,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "982.4K API Tokens Pool Available",
                                    fontSize = 11.sp,
                                    color = MutedSlate
                                )
                            }
                        }

                        // Live drawing Canvas line chart Spark chart
                        Box(
                            modifier = Modifier
                                .weight(0.8f)
                                .height(50.dp)
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CanvasSparkChart(
                                data = listOf(10f, 25f, 15f, 45f, 30f, 65f, 50f, 85f, 60f, 95f),
                                modifier = Modifier.fillMaxSize(),
                                color = ElectricCyan
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = Color(0x11FFFFFF), thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "M3 HIGH-HORIZON RESOURCE UTILIZATION",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberViolet,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // 3 Live Active Telemetry Progress Bars
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Bar 1
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.Memory, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(11.dp))
                                    Text("MSA prefill attention throughput (1M tokens)", fontSize = 9.sp, color = MutedSlate)
                                }
                                Text("15x Speedup", fontSize = 9.sp, color = ElectricCyan, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color(0x14FFFFFF))) {
                                Box(modifier = Modifier.fillMaxWidth(0.85f).fillMaxHeight().background(ElectricCyan))
                            }
                        }

                        // Bar 2
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.Code, contentDescription = null, tint = CyberViolet, modifier = Modifier.size(11.dp))
                                    Text("Dynamic Think-Chain Agent recursion depth", fontSize = 9.sp, color = MutedSlate)
                                }
                                Text("Step-0 Active", fontSize = 9.sp, color = CyberViolet, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color(0x14FFFFFF))) {
                                Box(modifier = Modifier.fillMaxWidth(0.68f).fillMaxHeight().background(CyberViolet))
                            }
                        }

                        // Bar 3
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = HotPink, modifier = Modifier.size(11.dp))
                                    Text("Multi-channel visual asset synthesizer", fontSize = 9.sp, color = MutedSlate)
                                }
                                Text("98.2% Peak", fontSize = 9.sp, color = HotPink, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color(0x14FFFFFF))) {
                                Box(modifier = Modifier.fillMaxWidth(0.92f).fillMaxHeight().background(HotPink))
                            }
                        }
                    }
                }
            }

            // Product Workspaces Section Header
            item {
                Text(
                    text = "CREATIVE ENGINE SPACES",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MutedSlate,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // Grid of Suites
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    filteredSuites.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { suite ->
                                Box(modifier = Modifier.weight(1f)) {
                                    GlassCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(170.dp)
                                            .testTag("suite_card_${suite.title.replace(" ", "_")}"),
                                        onClick = {
                                            goalDesignCompleted = true
                                            onNavigate(suite.route)
                                        }
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize()) {
                                            Column {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(suite.color.copy(alpha = 0.15f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = suite.icon,
                                                        contentDescription = null,
                                                        tint = suite.color,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(10.dp))
                                                Text(
                                                    text = suite.title,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = suite.description,
                                                    fontSize = 11.sp,
                                                    color = MutedSlate,
                                                    maxLines = 4,
                                                    lineHeight = 14.sp,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }

                                            // Badge if present
                                            if (suite.badge != null) {
                                                Surface(
                                                    modifier = Modifier.align(Alignment.TopEnd),
                                                    color = suite.color.copy(alpha = 0.25f),
                                                    shape = RoundedCornerShape(4.dp),
                                                    border = BorderStroke(0.5.dp, suite.color)
                                                ) {
                                                    Text(
                                                        text = suite.badge,
                                                        color = Color.White,
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (pair.size < 2) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Active Agent Activity Log Section
            item {
                Text(
                    text = "ACTIVE ORCHESTRATOR PIPELINE LOG",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MutedSlate,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            // Scrolling Pipeline Logs
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        logs.takeLast(4).reversed().forEach { log ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (log.contains("[SUCCESS]") || log.contains("[OK]")) Color(0xFF10B981)
                                            else CyberViolet
                                        )
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = log,
                                    color = if (log.contains("SUCCESS") || log.contains("OK")) Color(0xFFA7F3D0) else Color(0xFFCBD5E1),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQuizDialog) {
        AlertDialog(
            onDismissRequest = { showQuizDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = HotPink,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Elite Onboarding Quiz",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Step progress text
                    Text(
                        text = "STEP $quizStep OF 3",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ElectricCyan,
                        letterSpacing = 1.sp
                    )

                    when (quizStep) {
                        1 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "How did you hear about us?",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                
                                val options = listOf(
                                    "📺 YouTube Creator Empire",
                                    "🐦 Twitter / X Tech Hub",
                                    "⭐ GitHub Trending & Repos",
                                    "🤖 n8n Automation Community",
                                    "🔍 Google Search or Tech Blog"
                                )
                                options.forEach { option ->
                                    val isSelected = answerDiscoverability == option
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { answerDiscoverability = option }
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) CyberViolet else Color(0x33FFFFFF),
                                                shape = RoundedCornerShape(8.dp)
                                            ),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) CyberViolet.copy(alpha = 0.2f) else Color(0xFF16161E)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { answerDiscoverability = option },
                                                colors = RadioButtonDefaults.colors(selectedColor = CyberViolet)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(option, color = Color.White, fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }
                        2 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "What is your primary AI goal?",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))

                                val options = listOf(
                                    "🏢 Launch an AI Automation Agency",
                                    "🔗 Build Custom n8n Workflows",
                                    "📱 Prototype High-Performance App UIs",
                                    "📊 Perform Spreadsheet Data Analytics"
                                )
                                options.forEach { option ->
                                    val isSelected = answerObjective == option
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { answerObjective = option }
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) CyberViolet else Color(0x33FFFFFF),
                                                shape = RoundedCornerShape(8.dp)
                                            ),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) CyberViolet.copy(alpha = 0.2f) else Color(0xFF16161E)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { answerObjective = option },
                                                colors = RadioButtonDefaults.colors(selectedColor = CyberViolet)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(option, color = Color.White, fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }
                        3 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Select your premium starting theme preset:",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))

                                val options = listOf(
                                    "Royal Orchid (Deep Purple / Indigo)",
                                    "Bubble Blush (Rosy Pink / Pastel Cloud)",
                                    "Steel Obsidian (Steel Blue / Metallic Slate)",
                                    "Vortex Lime (Vivid Green / Deep Black)"
                                )
                                options.forEach { option ->
                                    val isSelected = answerTheme == option
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { answerTheme = option }
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) CyberViolet else Color(0x33FFFFFF),
                                                shape = RoundedCornerShape(8.dp)
                                            ),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) CyberViolet.copy(alpha = 0.2f) else Color(0xFF16161E)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { answerTheme = option },
                                                colors = RadioButtonDefaults.colors(selectedColor = CyberViolet)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(option, color = Color.White, fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (quizStep < 3) {
                            quizStep += 1
                        } else {
                            // Finish quiz, apply theme and reward token
                            hasCompletedQuiz = true
                            hasActiveToken = true
                            tokenTimeLeftSeconds = 7200 // 2 hours
                            
                            val mappedTheme = when (answerTheme) {
                                "Royal Orchid (Deep Purple / Indigo)" -> "Royal Orchid"
                                "Bubble Blush (Rosy Pink / Pastel Cloud)" -> "Bubble Blush"
                                "Steel Obsidian (Steel Blue / Metallic Slate)" -> "Steel Obsidian"
                                "Vortex Lime (Vivid Green / Deep Black)" -> "Vortex Lime"
                                else -> "Cyber Punk"
                            }
                            com.example.ui.theme.AppThemeConfig.applyPreset(mappedTheme)
                            
                            // Save to Local database
                            coroutineScope.launch {
                                repository.saveArtifact(
                                    title = "Onboarding Complete: $answerObjective",
                                    type = "branding",
                                    content = "Thank you for joining via $answerDiscoverability! Goal of choice: $answerObjective. Style selected: $mappedTheme. A free VIP Token has been credited."
                                )
                            }
                            showQuizDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberViolet),
                    enabled = when (quizStep) {
                        1 -> answerDiscoverability.isNotEmpty()
                        2 -> answerObjective.isNotEmpty()
                        3 -> answerTheme.isNotEmpty()
                        else -> false
                    }
                ) {
                    Text(
                        text = if (quizStep < 3) "Next Step ->" else "Claim Pass 🪙",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuizDialog = false }) {
                    Text("Skip", color = MutedSlate)
                }
            },
            containerColor = Color(0xFF0F0F14),
            shape = RoundedCornerShape(16.dp)
        )
    }

    if (showAppsBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAppsBottomSheet = false },
            containerColor = Color(0xFF0F0F14),
            dragHandle = { BottomSheetDefaults.DragHandle(color = Color.White.copy(alpha = 0.4f)) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Sheet title
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Apps Catalog",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Explore & launch specialized workspaces",
                            fontSize = 11.sp,
                            color = MutedSlate
                        )
                    }
                    IconButton(
                        onClick = { showAppsBottomSheet = false },
                        modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFF16161E))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }

                // Search Bar placeholder (ChatGPT style)
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    placeholder = { Text("Search 10+ workspaces...", fontSize = 12.sp, color = MutedSlate) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = false,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MutedSlate, modifier = Modifier.size(16.dp)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberViolet,
                        unfocusedBorderColor = Color(0x33FFFFFF),
                        disabledBorderColor = Color(0x22FFFFFF),
                        disabledContainerColor = Color(0xFF16161E)
                    )
                )

                // App category tabs
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "Creative", "Search & Reasoning", "Infrastructure", "Developer").forEach { category ->
                        val isSelected = category == "All"
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) CyberViolet else Color(0xFF16161E),
                            border = BorderStroke(0.5.dp, if (isSelected) CyberViolet else Color(0x33FFFFFF))
                        ) {
                            Text(
                                text = category,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Grid or list of curated apps (as in ChatGPT video)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Category: Curated Creation Engines
                    Text(
                        text = "CURATED WORKSPACES",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = ElectricCyan,
                        letterSpacing = 1.sp
                    )

                    listOf(
                        Triple("Logo & Brand Kit Engine", "Synthesize SVG paths, color matrices, and design assets", "workshop/logo"),
                        Triple("Web App Canvas Sandbox", "Interact with Compose UI templates, wireframes, and view specifications", "workshop/web"),
                        Triple("Social Copywriter Suite", "Synthesize high-conversion comparative copy across model architectures", "workshop/social"),
                        Triple("Courseware Curriculum Maker", "Create multi-level pedagogical course guides and system documentation", "workshop/teaching_course")
                    ).forEach { (title, description, route) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF16161E))
                                .clickable {
                                    showAppsBottomSheet = false
                                    onNavigate(route)
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CyberViolet.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = CyberViolet, modifier = Modifier.size(18.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(description, fontSize = 11.sp, color = MutedSlate)
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MutedSlate, modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Category: Secondary Infrastructure Utilities
                    Text(
                        text = "UTILITIES & API INTEGRATIONS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = HotPink,
                        letterSpacing = 1.sp
                    )

                    listOf(
                        Triple("Live Chat Agent Sandbox", "Live test synthesized multi-agent chat personas", "portal"),
                        Triple("Schema & Analytics Formulator", "Examine metrics formulas and active Postgres schema", "portal"),
                        Triple("Team Crew Planner", "Review active PM, UX Architect, and Kotlin developer tasks", "portal")
                    ).forEach { (title, description, modeKey) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF16161E))
                                .clickable {
                                    showAppsBottomSheet = false
                                    currentMode = modeKey
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(HotPink.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Settings, contentDescription = null, tint = HotPink, modifier = Modifier.size(18.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(description, fontSize = 11.sp, color = MutedSlate)
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MutedSlate, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

val MutedSlate = Color(0xFF94A3B8)
