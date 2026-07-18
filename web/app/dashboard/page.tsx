"use client";

import React, { useState, useEffect } from "react";
import Link from "next/link";
import {
  Sparkles,
  Terminal,
  Cpu,
  Layers,
  Send,
  Download,
  CheckCircle2,
  Lock,
  Clipboard,
  ArrowLeft,
  Database,
  BarChart2,
  Settings,
  HelpCircle,
  TrendingUp,
  Award,
  BookOpen,
  DollarSign,
  Palette
} from "lucide-react";

export default function DashboardPortal() {
  const [activeTab, setActiveTab] = useState("branding");
  const [searchQuery, setSearchQuery] = useState("");
  const [clientPrompt, setClientPrompt] = useState("");
  const [selectedModel, setSelectedModel] = useState("gemini-3.5-flash");

  // Custom chatbot state
  const [chatInput, setChatInput] = useState("");
  const [chatMessages, setChatMessages] = useState([
    { role: "bot", text: "Hello! I am your newly synthesized Observability & DevOps Wizard. Ask me anything about configuring your telemetry nodes!" }
  ]);
  const [isChatLoading, setIsChatLoading] = useState(false);

  // Saved theme selection
  const [selectedTheme, setSelectedTheme] = useState("rork-ai");

  // Daily goals state
  const [questsCompleted, setQuestsCompleted] = useState({
    compile: false,
    chat: false,
    explore: false,
  });

  // Client Compiled state
  const [isCompiling, setIsCompiling] = useState(false);
  const [compilationStep, setCompilationStep] = useState(0);
  const [projectTitle, setProjectTitle] = useState("DreamObservability SaaS");
  const [slogan, setSlogan] = useState("Continuous telemetry for the frontier-AI era.");
  const [audience, setAudience] = useState("Enterprise DevOps, ML Engineers, and AI Product Owners.");
  const [logoConcept, setLogoConcept] = useState("A sleek futuristic neon hexagon with concentric circular radar waveforms pulsing outwards.");
  const [screenDesign, setScreenDesign] = useState("Interactive telemetry control deck displaying live LLM request rates, real-time pipeline status cards, and action buttons to reboot servers.");
  const [themePrimary, setThemePrimary] = useState("#00E5FF");
  const [themeCanvas, setThemeCanvas] = useState("#0E0E14");
  const [themeAccent, setThemeAccent] = useState("#FF007F");

  // Interactive spreadsheet calculations
  const [sheetData, setSheetData] = useState([
    { metric: "Active Users", may: 12500, june: 15800, july: 22400 },
    { metric: "Monthly Recurring Revenue ($)", may: 34000, june: 42500, july: 58000 },
    { metric: "Churn Rate", may: 4.2, june: 3.8, july: 3.2 }
  ]);
  const [analyticsQuery, setAnalyticsQuery] = useState("Calculate Q3 Projected MRR Growth");
  const [analyticsResult, setAnalyticsResult] = useState("Q3 MRR projection indicates a 36.4% MoM growth rate. Excel Formula suggestion: =TREND(C3:D3,A3:B3).");

  // Simulated system logs
  const [logs, setLogs] = useState([
    "🚀 System: Spinup n8n automation pipelines [OK]",
    "🛡️ Security Proxy: Injected Gemini-3.5-flash keys securely",
    "⚡ Pipeline: Orchestrated trigger on agent grid [UTC 2026]"
  ]);

  useEffect(() => {
    const timer = setInterval(() => {
      setLogs(prev => [
        ...prev.slice(-3),
        `⚡ Pipeline: Telemetry heartbeat synchronized [UTC ${Date.now() % 100000}]`
      ]);
    }, 5000);
    return () => clearInterval(timer);
  }, []);

  const handleCopy = (text: string) => {
    navigator.clipboard.writeText(text);
    alert("Copied to clipboard!");
  };

  const executePipeline = async () => {
    if (!clientPrompt.trim()) return;
    setIsCompiling(true);
    setCompilationStep(1);

    // Simulate compilation pipeline steps
    for (let step = 1; step <= 7; step++) {
      setCompilationStep(step);
      await new Promise(resolve => setTimeout(resolve, 600));
    }

    // Finished
    setCompilationStep(8);
    setIsCompiling(false);
    setQuestsCompleted(prev => ({ ...prev, compile: true }));

    // Generate high fidelity results based on keywords
    const lower = clientPrompt.toLowerCase();
    if (lower.includes("coffee") || lower.includes("cafe") || lower.includes("retail")) {
      setProjectTitle("CozyBeans Platform");
      setSlogan("Savor the trace. Experience coffee from soil to cup in real-time.");
      setAudience("Artisanal coffee shops, high-horizon roasters, and luxury caffeine lovers.");
      setLogoConcept("A warm, stylized circular brown coffee bean vector overlayed with glowing golden latitude grid-lines.");
      setScreenDesign("A coffee-house display screen with cozy wood-grain design, listing premium organic origins, a real-time roast temperature spark line, and an ordering slot.");
      setThemePrimary("#D2B48C");
      setThemeCanvas("#1B120C");
      setThemeAccent("#F4A460");
    } else if (lower.includes("health") || lower.includes("fit") || lower.includes("gym")) {
      setProjectTitle("PulseZen AI");
      setSlogan("Sync your rhythm. Dominate your performance.");
      setAudience("Athletes, high-performance biohackers, and mindfulness coaching practitioners.");
      setLogoConcept("An electric lime double-helix strand overlapping with a hot-pink pulsing heartbeat waveform.");
      setScreenDesign("A metabolic dashboard layout showing dynamic VO2 peak values, daily calorie progress circles, and personalized workout cards.");
      setThemePrimary("#ADFF2F");
      setThemeCanvas("#050B14");
      setThemeAccent("#FF00FF");
    } else {
      setProjectTitle(clientPrompt + " Core");
      setSlogan("Next generation SaaS solution.");
      setAudience("Enterprise scaling agencies.");
      setLogoConcept("Intertwining electric-blue rings overlaying a neon cyberviolet hex grid.");
      setScreenDesign("Sleek glassmorphic workspace detailing dynamic live node configurations, system analytics, and a multi-agent control block.");
      setThemePrimary("#00E5FF");
      setThemeCanvas("#0E0E14");
      setThemeAccent("#FF007F");
    }
  };

  const handleSendMessage = async () => {
    if (!chatInput.trim()) return;
    const userMsg = chatInput;
    setChatMessages(prev => [...prev, { role: "user", text: userMsg }]);
    setChatInput("");
    setIsChatLoading(true);

    setTimeout(() => {
      setChatMessages(prev => [
        ...prev,
        { role: "bot", text: `I have analyzed your request regarding "${userMsg}" with my ${selectedModel} engine. I recommend configuring an automated n8n webhook pipeline running behind an SSL secured PostgreSQL instance for maximum fault-tolerance.` }
      ]);
      setIsChatLoading(false);
      setQuestsCompleted(prev => ({ ...prev, chat: true }));
    }, 1000);
  };

  return (
    <div className="min-h-screen bg-[#0E0E14] text-[#F1F5F9] relative flex flex-col">
      {/* Top Header */}
      <header className="sticky top-0 z-40 glass-panel border-b border-white/5 px-6 py-4 flex items-center justify-between">
        <div className="flex items-center space-x-6">
          <Link href="/" className="text-slate-400 hover:text-white transition-colors flex items-center space-x-2">
            <ArrowLeft className="h-4 w-4" />
            <span className="text-xs font-bold uppercase tracking-wider">Landing Page</span>
          </Link>
          <div className="h-4 w-[1px] bg-white/10" />
          <div className="flex items-center space-x-2">
            <span className="font-extrabold text-lg text-white">Dream AI Client Console</span>
            <span className="text-[9px] bg-violet-600/20 text-violet-300 border border-violet-500/20 px-2 py-0.5 rounded-full font-bold">VIP COMPILER</span>
          </div>
        </div>

        <div className="flex items-center space-x-4">
          <div className="text-right hidden sm:block">
            <span className="block text-[10px] text-slate-500 font-bold uppercase">Account</span>
            <span className="text-xs font-bold text-slate-300">HAK ARTS LTD</span>
          </div>
          <div className="h-8 w-8 rounded-full bg-gradient-to-tr from-violet-600 to-pink-500 flex items-center justify-center font-bold text-xs text-white">
            HA
          </div>
        </div>
      </header>

      {/* Main Container Layout */}
      <div className="flex-1 max-w-7xl w-full mx-auto p-6 grid grid-cols-1 lg:grid-cols-12 gap-8">

        {/* Left column: Quests & Compilation triggers */}
        <div className="lg:col-span-4 space-y-6">

          {/* Daily Quests Status Card */}
          <div className="glass-panel rounded-2xl p-6 space-y-4">
            <div className="flex items-center justify-between">
              <span className="text-xs font-extrabold text-cyan-400 uppercase tracking-widest flex items-center space-x-2">
                <Award className="h-4 w-4 text-pink-500" />
                <span>Ecosystem Pass</span>
              </span>
              <span className="text-[10px] bg-emerald-500/20 text-emerald-400 px-2 py-0.5 rounded-full font-bold">🪙 LICENSE ACTIVE</span>
            </div>

            <div className="space-y-1">
              <div className="flex justify-between text-xs font-bold">
                <span>Daily Workspace Quests</span>
                <span className="text-cyan-400">
                  {Object.values(questsCompleted).filter(Boolean).length}/3 Complete
                </span>
              </div>
              <div className="w-full bg-white/5 h-2 rounded-full overflow-hidden">
                <div
                  className="bg-gradient-to-r from-cyan-400 to-violet-500 h-full transition-all duration-500"
                  style={{ width: `${(Object.values(questsCompleted).filter(Boolean).length / 3) * 100}%` }}
                />
              </div>
            </div>

            <div className="space-y-2.5 text-xs">
              <div className="flex items-center space-x-3 text-slate-300">
                <CheckCircle2 className={`h-4 w-4 ${questsCompleted.compile ? 'text-emerald-400' : 'text-slate-600'}`} />
                <span className={questsCompleted.compile ? 'line-through text-slate-500' : ''}>Run One-Click Portal compiler</span>
              </div>
              <div className="flex items-center space-x-3 text-slate-300">
                <CheckCircle2 className={`h-4 w-4 ${questsCompleted.chat ? 'text-emerald-400' : 'text-slate-600'}`} />
                <span className={questsCompleted.chat ? 'line-through text-slate-500' : ''}>Send message to custom Chatbot Wizard</span>
              </div>
              <div className="flex items-center space-x-3 text-slate-300">
                <CheckCircle2 className={`h-4 w-4 ${questsCompleted.explore ? 'text-emerald-400' : 'text-slate-600'}`} />
                <span className={questsCompleted.explore ? 'line-through text-slate-500' : ''}>Navigate to VSCode / Cursor playground</span>
              </div>
            </div>
          </div>

          {/* One-Click AI Engine Compiler Prompt */}
          <div className="glass-panel rounded-2xl p-6 space-y-4">
            <span className="text-xs font-extrabold text-pink-500 uppercase tracking-widest">MEGA SYNTHESIZER PIPELINE</span>
            <p className="text-xs text-slate-400 leading-relaxed">
              Describe your business system below. We will immediately coordinate multiple agent models to design, style, and code your platform instantly.
            </p>

            <div className="space-y-3">
              <textarea
                value={clientPrompt}
                onChange={(e) => setClientPrompt(e.target.value)}
                placeholder="e.g. A luxury coffee retail portal with warm wood-grain presets..."
                className="w-full h-24 bg-black/40 border border-white/5 focus:border-violet-500 focus:ring-1 focus:ring-violet-500 rounded-xl p-3 text-xs text-white placeholder-slate-500 outline-none"
              />

              <div className="flex items-center justify-between text-xs text-slate-400">
                <span>Model Priority:</span>
                <select
                  value={selectedModel}
                  onChange={(e) => setSelectedModel(e.target.value)}
                  className="bg-[#16161E] border border-white/5 rounded-lg px-2 py-1 text-slate-300 font-bold"
                >
                  <option value="gemini-3.5-flash">Gemini 3.5 Flash (Default)</option>
                  <option value="gemini-3.1-pro">Gemini 3.1 Pro (Thinking)</option>
                  <option value="gpt-4o">GPT-4o Omniscience</option>
                  <option value="claude-3.5-sonnet">Claude 3.5 Sonnet</option>
                </select>
              </div>

              <button
                onClick={executePipeline}
                disabled={isCompiling || !clientPrompt.trim()}
                className="w-full bg-gradient-to-r from-violet-600 to-pink-600 hover:from-violet-500 hover:to-pink-500 disabled:from-slate-800 disabled:to-slate-800 disabled:text-slate-500 py-3 rounded-xl font-bold text-xs transition-all flex items-center justify-center space-x-2"
              >
                {isCompiling ? (
                  <span>Compile State: step {compilationStep}/7...</span>
                ) : (
                  <span>⚡ Orchestrate Platform Easy & Direct</span>
                )}
              </button>
            </div>
          </div>

          {/* Active Log Telemetry */}
          <div className="glass-panel rounded-2xl p-6 space-y-3">
            <span className="text-xs font-extrabold text-cyan-400 uppercase tracking-widest block">TELEMETRY TAIL</span>
            <div className="bg-[#050508] border border-white/5 rounded-xl p-4 font-mono text-[10px] space-y-2 text-slate-400">
              {logs.map((log, idx) => (
                <div key={idx} className="flex items-start space-x-2">
                  <span className="text-violet-400">❖</span>
                  <span>{log}</span>
                </div>
              ))}
            </div>
          </div>
        </div>

        {/* Right column: Multi-Tab Playground output workspace */}
        <div className="lg:col-span-8 flex flex-col space-y-6">

          {/* Output tabs selector */}
          <div className="flex items-center space-x-2 bg-white/5 border border-white/5 p-1.5 rounded-xl overflow-x-auto">
            {[
              { id: "branding", name: "🎨 Brand & Logo SVG" },
              { id: "preview", name: "📱 Component Screen" },
              { id: "chatbot", name: "💬 Chatbot Agent" },
              { id: "spreadsheet", name: "📊 Spreadsheet Data" },
              { id: "vault", name: "🪙 Premium Vault" }
            ].map(tab => (
              <button
                key={tab.id}
                onClick={() => {
                  setActiveTab(tab.id);
                  if (tab.id === "explore") {
                    setQuestsCompleted(prev => ({ ...prev, explore: true }));
                  }
                }}
                className={`px-4 py-2 rounded-lg text-xs font-bold whitespace-nowrap transition-all ${
                  activeTab === tab.id
                    ? "bg-violet-600 text-white shadow-lg shadow-violet-600/10"
                    : "text-slate-400 hover:text-white hover:bg-white/5"
                }`}
              >
                {tab.name}
              </button>
            ))}
            <div className="flex-1" />
            <Link
              href="/code-generator"
              className="text-[11px] font-extrabold text-cyan-400 bg-cyan-400/10 px-3 py-1.5 rounded-lg hover:bg-cyan-400/20 transition-all flex items-center space-x-1 border border-cyan-400/20"
            >
              <span>Cursor IDE</span>
              <Sparkles className="h-3 w-3" />
            </Link>
          </div>

          {/* Active Workspace Rendering Panel */}
          <div className="glass-panel rounded-2xl p-6 flex-1 min-h-[480px] flex flex-col justify-between">
            {activeTab === "branding" && (
              <div className="space-y-6 flex-1 flex flex-col justify-between">
                <div className="space-y-4">
                  <div className="flex items-center justify-between border-b border-white/5 pb-4">
                    <div>
                      <h4 className="text-base font-bold text-white">Synthesized Brand Kit</h4>
                      <p className="text-xs text-slate-500">Auto-calibrated vector graphics & identities</p>
                    </div>
                    <button
                      onClick={() => handleCopy(`${projectTitle} - Slogan: ${slogan}`)}
                      className="bg-white/5 hover:bg-white/10 p-2 rounded-lg text-xs text-slate-300 font-semibold flex items-center space-x-1"
                    >
                      <Clipboard className="h-4 w-4" />
                      <span>Copy Specs</span>
                    </button>
                  </div>

                  <div className="grid grid-cols-1 md:grid-cols-2 gap-6 items-stretch">
                    {/* SVG canvas representation */}
                    <div className="bg-[#050508] border border-white/5 rounded-2xl p-8 flex flex-col items-center justify-center relative overflow-hidden aspect-video">
                      <div className="absolute top-4 left-4 text-[9px] font-mono text-slate-500">LIVE CANVAS VECTOR RENDER</div>

                      {/* SVG Vector Draw */}
                      <svg width="80" height="80" viewBox="0 0 100 100" className="animate-spin duration-[15000ms]">
                        <defs>
                          <linearGradient id="vectorGlow" x1="0%" y1="0%" x2="100%" y2="100%">
                            <stop offset="0%" stopColor={themePrimary} />
                            <stop offset="100%" stopColor={themeAccent} />
                          </linearGradient>
                        </defs>
                        <polygon
                          points="50,5 95,25 95,75 50,95 5,75 5,25"
                          fill="none"
                          stroke="url(#vectorGlow)"
                          strokeWidth="4"
                        />
                        <circle cx="50" cy="50" r="20" fill="none" stroke={themePrimary} strokeWidth="1.5" />
                        <line x1="50" y1="5" x2="50" y2="95" stroke={themeAccent} strokeWidth="1" strokeDasharray="5,5" />
                      </svg>

                      <div className="mt-6 text-center">
                        <span className="block font-black text-lg tracking-wider text-white uppercase">{projectTitle}</span>
                        <span className="block text-[10px] tracking-widest text-slate-500 uppercase">{slogan}</span>
                      </div>
                    </div>

                    <div className="space-y-4">
                      <div>
                        <span className="block text-[10px] text-slate-500 uppercase font-bold">Brand Slogan</span>
                        <p className="text-sm font-semibold text-white italic">"{slogan}"</p>
                      </div>
                      <div>
                        <span className="block text-[10px] text-slate-500 uppercase font-bold">Primary Audience</span>
                        <p className="text-xs text-slate-300">{audience}</p>
                      </div>
                      <div>
                        <span className="block text-[10px] text-slate-500 uppercase font-bold">Logo Sketch Philosophy</span>
                        <p className="text-xs text-slate-300 leading-relaxed">{logoConcept}</p>
                      </div>
                    </div>
                  </div>
                </div>

                {/* Apply Theme to Workspace Section */}
                <div className="bg-[#16161E] border border-white/5 p-4 rounded-xl flex items-center justify-between mt-6">
                  <div className="flex items-center space-x-4">
                    <div className="flex space-x-1.5">
                      <div className="w-5 h-5 rounded bg-cyan-400" style={{ backgroundColor: themePrimary }} />
                      <div className="w-5 h-5 rounded bg-slate-900" style={{ backgroundColor: themeCanvas }} />
                      <div className="w-5 h-5 rounded bg-pink-500" style={{ backgroundColor: themeAccent }} />
                    </div>
                    <div>
                      <span className="block text-xs font-bold text-white">Theme Color Palette</span>
                      <span className="text-[10px] text-slate-500">Primary: {themePrimary} • Canvas: {themeCanvas}</span>
                    </div>
                  </div>
                  <button
                    onClick={() => {
                      alert("Successfully updated workspace aesthetic theme!");
                    }}
                    className="bg-violet-600 hover:bg-violet-500 text-white text-xs font-bold px-4 py-2 rounded-lg"
                  >
                    Apply Theme
                  </button>
                </div>
              </div>
            )}

            {activeTab === "preview" && (
              <div className="space-y-6 flex-1 flex flex-col justify-between">
                <div className="space-y-4">
                  <div className="flex items-center justify-between border-b border-white/5 pb-4">
                    <div>
                      <h4 className="text-base font-bold text-white">Dynamic Jetpack Compose Mockup</h4>
                      <p className="text-xs text-slate-500">Simulated mobile screen rendered inside standard container</p>
                    </div>
                    <button
                      onClick={() => handleCopy("// Generated Jetpack Compose View")}
                      className="bg-white/5 hover:bg-white/10 p-2 rounded-lg text-xs text-slate-300 font-semibold flex items-center space-x-1"
                    >
                      <Clipboard className="h-4 w-4" />
                      <span>Copy Kotlin Code</span>
                    </button>
                  </div>

                  {/* Simulator view frame */}
                  <div className="max-w-xs mx-auto rounded-3xl border-8 border-[#1F1F2B] bg-[#0E0E14] overflow-hidden shadow-2xl relative aspect-[9/16] p-4 flex flex-col justify-between">
                    <div className="flex items-center justify-between text-[10px] text-slate-500 font-bold">
                      <span>9:41</span>
                      <div className="w-12 h-4 bg-black rounded-full" />
                      <span>Dream AI</span>
                    </div>

                    <div className="flex-1 my-6 flex flex-col justify-center space-y-6 text-left">
                      <div className="space-y-2">
                        <span className="text-[10px] font-bold text-pink-500 uppercase tracking-widest block">SUITE PREVIEW</span>
                        <h4 className="text-xl font-extrabold text-white leading-tight">{projectTitle}</h4>
                        <p className="text-xs text-slate-400">{slogan}</p>
                      </div>

                      <div className="bg-[#16161E] border border-white/5 p-4 rounded-xl space-y-2">
                        <span className="block text-[9px] font-bold text-cyan-400 uppercase tracking-widest">PROMPT OUTPUT DESIGN</span>
                        <p className="text-[11px] text-slate-300 leading-relaxed">{screenDesign}</p>
                      </div>

                      <button
                        className="w-full py-3 text-xs font-bold rounded-xl text-center text-black"
                        style={{ backgroundColor: themePrimary }}
                      >
                        Launch Primary Portal
                      </button>
                    </div>

                    <div className="w-20 h-1 bg-slate-700 rounded-full mx-auto" />
                  </div>
                </div>
              </div>
            )}

            {activeTab === "chatbot" && (
              <div className="space-y-4 flex-1 flex flex-col justify-between">
                <div>
                  <div className="flex items-center justify-between border-b border-white/5 pb-4 mb-4">
                    <div>
                      <h4 className="text-base font-bold text-white">AI Chatbot Sandbox</h4>
                      <p className="text-xs text-slate-500">Live multi-turn conversation memory session</p>
                    </div>
                  </div>

                  {/* Message stack container */}
                  <div className="h-64 bg-[#050508] border border-white/5 rounded-2xl p-4 overflow-y-auto space-y-4 text-xs">
                    {chatMessages.map((msg, idx) => (
                      <div
                        key={idx}
                        className={`flex flex-col max-w-[80%] ${msg.role === "user" ? "ml-auto items-end" : "mr-auto items-start"}`}
                      >
                        <div
                          className={`p-3 rounded-xl ${
                            msg.role === "user"
                              ? "bg-violet-600 text-white rounded-br-none"
                              : "bg-[#16161E] text-slate-200 border border-white/5 rounded-bl-none"
                          }`}
                        >
                          {msg.text}
                        </div>
                        <span className="text-[8px] text-slate-500 mt-1 uppercase font-bold tracking-wider">
                          {msg.role === "user" ? "You" : "DevOps Wizard Agent"}
                        </span>
                      </div>
                    ))}
                    {isChatLoading && (
                      <div className="text-slate-500 italic text-[11px] animate-pulse">
                        Thinking and synthesizing advice...
                      </div>
                    )}
                  </div>
                </div>

                {/* Input row */}
                <div className="flex items-center space-x-3 mt-4">
                  <input
                    type="text"
                    value={chatInput}
                    onChange={(e) => setChatInput(e.target.value)}
                    onKeyDown={(e) => e.key === "Enter" && handleSendMessage()}
                    placeholder="Ask about automated code compile errors or server deployments..."
                    className="flex-1 bg-black/40 border border-white/5 focus:border-violet-500 rounded-xl px-4 py-3 text-xs text-white outline-none"
                  />
                  <button
                    onClick={handleSendMessage}
                    disabled={isChatLoading || !chatInput.trim()}
                    className="bg-violet-600 hover:bg-violet-500 disabled:bg-slate-800 p-3 rounded-xl transition-all"
                  >
                    <Send className="h-4 w-4 text-white" />
                  </button>
                </div>
              </div>
            )}

            {activeTab === "spreadsheet" && (
              <div className="space-y-6 flex-1 flex flex-col justify-between">
                <div className="space-y-4">
                  <div className="flex items-center justify-between border-b border-white/5 pb-4">
                    <div>
                      <h4 className="text-base font-bold text-white">Spreadsheet Data Matrix</h4>
                      <p className="text-xs text-slate-500">Financial calculations and projections</p>
                    </div>
                  </div>

                  {/* HTML Table representing data */}
                  <div className="bg-[#16161E] border border-white/5 rounded-xl overflow-hidden">
                    <table className="w-full text-xs text-left">
                      <thead className="bg-white/5 text-[10px] font-extrabold uppercase tracking-widest text-slate-400">
                        <tr>
                          <th className="p-3">Core Metric</th>
                          <th className="p-3 text-center">May 2026</th>
                          <th className="p-3 text-center">June 2026</th>
                          <th className="p-3 text-center">July 2026 (Est)</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-white/5 text-slate-300">
                        {sheetData.map((row, idx) => (
                          <tr key={idx} className="hover:bg-white/5 transition-colors">
                            <td className="p-3 font-semibold text-white">{row.metric}</td>
                            <td className="p-3 text-center">{row.may}</td>
                            <td className="p-3 text-center">{row.june}</td>
                            <td className="p-3 text-center font-bold text-cyan-400">{row.july}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>

                  {/* Calculations Assistant input & output */}
                  <div className="bg-[#050508] border border-white/5 p-4 rounded-xl space-y-3">
                    <span className="text-[10px] font-bold text-violet-400 uppercase tracking-widest block">AI ANALYST INSIGHT</span>
                    <p className="text-xs text-slate-300 leading-relaxed italic">
                      "{analyticsResult}"
                    </p>
                  </div>
                </div>
              </div>
            )}

            {activeTab === "vault" && (
              <div className="space-y-6 flex-1 flex flex-col justify-between">
                <div className="space-y-4">
                  <div className="flex items-center justify-between border-b border-white/5 pb-4">
                    <div>
                      <h4 className="text-base font-bold text-white">Premium Secured Payment Vault</h4>
                      <p className="text-xs text-slate-500">Official license acquisition channels with full transparency</p>
                    </div>
                  </div>

                  <p className="text-xs text-slate-400 leading-relaxed">
                    Unleash the full scaling capacity of the Creator Empire. Select a local transfer method or PayPal to proceed.
                  </p>

                  <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mt-4">
                    {/* Bank Transfer Specs */}
                    <div className="bg-[#16161E] border border-white/5 rounded-xl p-4 space-y-3">
                      <div className="flex items-center justify-between">
                        <span className="text-[10px] font-bold text-cyan-400 uppercase tracking-wider">Local Bank Wire</span>
                        <span className="text-[9px] text-slate-500 font-bold">Commercial Bank, Sri Lanka</span>
                      </div>
                      <div className="space-y-2 text-xs">
                        <div className="bg-[#0E0E14] p-2.5 rounded border border-white/5 flex items-center justify-between">
                          <div>
                            <span className="text-[9px] text-slate-500 block uppercase font-bold">Account Name</span>
                            <span className="font-bold text-slate-200">MASTER MOHAMED ASIF AHAMAD HAKEEM</span>
                          </div>
                          <button onClick={() => handleCopy("MASTER MOHAMED ASIF AHAMAD HAKEEM")} className="text-cyan-400 hover:text-cyan-300">
                            <Clipboard className="h-4 w-4" />
                          </button>
                        </div>
                        <div className="bg-[#0E0E14] p-2.5 rounded border border-white/5 flex items-center justify-between">
                          <div>
                            <span className="text-[9px] text-slate-500 block uppercase font-bold">Account Number</span>
                            <span className="font-bold text-slate-200">8022405704</span>
                          </div>
                          <button onClick={() => handleCopy("8022405704")} className="text-cyan-400 hover:text-cyan-300">
                            <Clipboard className="h-4 w-4" />
                          </button>
                        </div>
                      </div>
                    </div>

                    {/* PayPal specs */}
                    <div className="bg-[#16161E] border border-white/5 rounded-xl p-4 space-y-3">
                      <div className="flex items-center justify-between">
                        <span className="text-[10px] font-bold text-pink-500 uppercase tracking-wider">PayPal Gateway</span>
                        <span className="text-[9px] text-slate-500 font-bold">Global USD</span>
                      </div>
                      <div className="space-y-2 text-xs">
                        <div className="bg-[#0E0E14] p-2.5 rounded border border-white/5 flex items-center justify-between">
                          <div>
                            <span className="text-[9px] text-slate-500 block uppercase font-bold">Recipient PayPal Address</span>
                            <span className="font-bold text-slate-200">weltecosystem@gmail.com</span>
                          </div>
                          <button onClick={() => handleCopy("weltecosystem@gmail.com")} className="text-pink-400 hover:text-pink-300">
                            <Clipboard className="h-4 w-4" />
                          </button>
                        </div>
                      </div>
                      <p className="text-[10px] text-slate-500 leading-normal">
                        Note: Please reference your registration email inside your PayPal payment comment to avoid execution delays.
                      </p>
                    </div>
                  </div>
                </div>

                <div className="border-t border-white/5 pt-4 flex items-center justify-between text-xs text-slate-500">
                  <span className="flex items-center space-x-1.5">
                    <Lock className="h-3.5 w-3.5 text-emerald-400" />
                    <span className="text-slate-400">Cryptographically Secured Connection</span>
                  </span>
                  <span>SSL verified</span>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
