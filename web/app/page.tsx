"use client";

import React, { useState } from "react";
import Link from "next/link";
import {
  Sparkles,
  Layers,
  Terminal,
  Cpu,
  Database,
  ChevronRight,
  ShieldCheck,
  Globe,
  Zap,
  Code,
  TrendingUp,
  MessageSquare,
  ArrowRight,
  Monitor,
  Phone,
  CheckCircle2,
  DollarSign,
  Palette,
  Heart
} from "lucide-react";

export default function LandingPage() {
  const [activePlan, setActivePlan] = useState<"monthly" | "annual">("monthly");
  const [selectedModel, setSelectedModel] = useState("gemini-3.5-flash");

  const categories = [
    {
      title: "Design & Creative Systems",
      color: "from-pink-500 to-rose-500",
      products: [
        "AI Website Builder", "AI Mobile App Builder", "AI Logo Generator",
        "AI Brand Kit Generator", "AI Image Generator", "AI Video Generator",
        "AI Motion Graphics Generator", "AI Presentation Generator", "AI UI/UX Designer"
      ]
    },
    {
      title: "Code, Reasoning & Data",
      color: "from-violet-500 to-indigo-500",
      products: [
        "AI Code Generator", "AI Chatbot Builder", "AI Agent Builder",
        "AI Workflow Automation", "AI Spreadsheet Assistant", "AI Document Generator"
      ]
    },
    {
      title: "Enterprise Strategy & CRM",
      color: "from-cyan-500 to-teal-500",
      products: [
        "AI Calendar & Booking", "AI CRM System", "AI Email Assistant",
        "AI Marketing Generator", "AI Social Media Content", "AI SEO Assistant",
        "AI Data Analytics Dashboard", "Team Collaboration Workspace"
      ]
    }
  ];

  const models = [
    { id: "gemini-3.5-flash", name: "Gemini 3.5 Flash", speed: "100%", quality: "Great", cost: "Low" },
    { id: "gemini-3.1-pro", name: "Gemini 3.1 Pro (Thinking)", speed: "75%", quality: "Elite", cost: "Medium" },
    { id: "gpt-4o", name: "GPT-4o Omniscience", speed: "92%", quality: "Excellent", cost: "High" },
    { id: "claude-3.5-sonnet", name: "Claude 3.5 Sonnet", speed: "80%", quality: "Artistic", cost: "High" },
    { id: "deepseek-r1", name: "DeepSeek R1 Thinking", speed: "65%", quality: "Expert Logic", cost: "Extremely Low" }
  ];

  return (
    <div className="min-h-screen bg-[#0E0E14] text-[#F1F5F9] relative overflow-hidden">
      {/* Decorative ambient background glows */}
      <div className="absolute top-0 left-1/4 w-[500px] h-[500px] bg-violet-600/10 rounded-full blur-[120px] pointer-events-none" />
      <div className="absolute top-1/3 right-1/4 w-[600px] h-[600px] bg-cyan-500/10 rounded-full blur-[150px] pointer-events-none" />
      <div className="absolute bottom-10 left-10 w-[400px] h-[400px] bg-rose-500/10 rounded-full blur-[100px] pointer-events-none" />

      {/* Navigation Header */}
      <header className="sticky top-0 z-50 glass-panel-heavy border-b border-white/5 px-6 lg:px-12 py-4">
        <div className="max-w-7xl mx-auto flex items-center justify-between">
          <div className="flex items-center space-x-3">
            <div className="bg-gradient-to-tr from-violet-600 via-pink-500 to-cyan-400 p-2 rounded-xl shadow-lg shadow-violet-500/20">
              <Sparkles className="h-6 w-6 text-white" />
            </div>
            <div>
              <span className="font-extrabold text-2xl tracking-tight bg-gradient-to-r from-cyan-400 via-pink-500 to-violet-500 bg-clip-text text-transparent">
                Dream AI
              </span>
              <span className="block text-[8px] tracking-[0.2em] uppercase font-bold text-violet-400/80">Ecosystem</span>
            </div>
          </div>

          <nav className="hidden md:flex items-center space-x-8 text-sm font-semibold text-slate-300">
            <a href="#products" className="hover:text-white transition-colors">Ecosystem Products</a>
            <a href="#models" className="hover:text-white transition-colors">Supported Models</a>
            <a href="#pricing" className="hover:text-white transition-colors">Premium Plans</a>
            <Link href="/code-generator" className="text-cyan-400 hover:text-cyan-300 transition-colors flex items-center space-x-1">
              <Code className="h-4 w-4" />
              <span>Cursor IDE Workspace</span>
            </Link>
          </nav>

          <div className="flex items-center space-x-4">
            <Link
              href="/dashboard"
              className="text-sm font-bold text-slate-300 hover:text-white px-4 py-2 hover:bg-white/5 rounded-lg transition-all"
            >
              Sign In
            </Link>
            <Link
              href="/dashboard"
              className="relative inline-flex items-center justify-center p-0.5 mb-2 mr-2 overflow-hidden text-xs font-bold text-white rounded-xl group bg-gradient-to-br from-cyan-500 via-pink-500 to-violet-600 group-hover:from-cyan-500 group-hover:to-violet-600 focus:ring-2 focus:outline-none focus:ring-violet-800"
            >
              <span className="relative px-5 py-2 transition-all ease-in duration-75 bg-[#0E0E14] rounded-xl group-hover:bg-opacity-0">
                Launch Workspace
              </span>
            </Link>
          </div>
        </div>
      </header>

      {/* Hero Section */}
      <section className="relative pt-20 pb-16 lg:pt-28 lg:pb-24 px-6 lg:px-12 text-center max-w-7xl mx-auto">
        <div className="inline-flex items-center space-x-2 bg-white/5 border border-white/10 px-4 py-1.5 rounded-full text-xs font-bold text-violet-400 mb-8 backdrop-blur-md">
          <Zap className="h-4 w-4 text-cyan-400 animate-pulse" />
          <span>NOW REINFORCED WITH DEEPSEEK R1 COGNITIVE REASONING</span>
        </div>

        <h1 className="text-4xl sm:text-6xl lg:text-7xl font-black tracking-tight leading-none mb-6">
          The Ultimate Enterprise <br />
          <span className="bg-gradient-to-r from-cyan-400 via-pink-500 to-violet-500 bg-clip-text text-transparent">
            AI Creation Engine
          </span>
        </h1>

        <p className="max-w-3xl mx-auto text-slate-400 text-base sm:text-lg lg:text-xl mb-12 leading-relaxed">
          Unlock 37 ultra-premium creation suites integrated into a single high-performance workspace.
          Deploy multi-agent teams, design responsive screens, synthesize Vector Logos, forecast metrics,
          and publish directly to Google Play and Apple App Stores in real-time.
        </p>

        <div className="flex flex-col sm:flex-row items-center justify-center gap-4 sm:gap-6">
          <Link
            href="/dashboard"
            className="w-full sm:w-auto bg-gradient-to-r from-violet-600 to-pink-600 hover:from-violet-500 hover:to-pink-500 text-white font-extrabold px-8 py-4 rounded-xl shadow-lg shadow-violet-600/20 hover:shadow-violet-600/40 transition-all flex items-center justify-center space-x-3 text-base"
          >
            <span>Launch All-In-One Dashboard</span>
            <ArrowRight className="h-5 w-5" />
          </Link>
          <Link
            href="/code-generator"
            className="w-full sm:w-auto bg-white/5 border border-white/10 hover:border-violet-500/50 hover:bg-white/10 text-white font-bold px-8 py-4 rounded-xl transition-all flex items-center justify-center space-x-3 text-base"
          >
            <Code className="h-5 w-5 text-cyan-400" />
            <span>Figma & Cursor Studio</span>
          </Link>
        </div>

        {/* Dashboard Mockup Showcase */}
        <div className="mt-16 lg:mt-24 relative rounded-2xl border border-white/10 bg-[#16161E]/80 backdrop-blur-md overflow-hidden shadow-2xl p-4 lg:p-6">
          <div className="flex items-center justify-between border-b border-white/5 pb-4 mb-4">
            <div className="flex items-center space-x-2">
              <span className="w-3 h-3 bg-red-500 rounded-full" />
              <span className="w-3 h-3 bg-yellow-500 rounded-full" />
              <span className="w-3 h-3 bg-green-500 rounded-full" />
              <span className="text-[10px] text-slate-500 font-mono pl-2">dream-ai-node-alpha // active</span>
            </div>
            <div className="flex items-center space-x-4">
              <span className="text-xs font-bold text-cyan-400">982.4K Tokens Available</span>
              <span className="text-[10px] bg-emerald-500/20 text-emerald-400 px-2 py-0.5 rounded-full font-bold">ONLINE</span>
            </div>
          </div>
          <div className="aspect-[16/9] w-full bg-[#0E0E14] rounded-xl border border-white/5 flex flex-col md:flex-row text-left overflow-hidden">
            {/* Sidebar Mock */}
            <div className="w-full md:w-56 border-r border-white/5 p-4 space-y-4 text-xs font-medium text-slate-400">
              <div className="text-[10px] uppercase tracking-wider font-extrabold text-slate-500">Workspace</div>
              <div className="bg-violet-600/10 text-violet-300 p-2 rounded-lg flex items-center space-x-2 border border-violet-500/20">
                <Sparkles className="h-4 w-4 text-violet-400" />
                <span className="font-bold">Client Portal</span>
              </div>
              <div className="p-2 hover:bg-white/5 rounded-lg flex items-center space-x-2 cursor-pointer transition-colors">
                <Code className="h-4 w-4" />
                <span>Cursor AI Studio</span>
              </div>
              <div className="p-2 hover:bg-white/5 rounded-lg flex items-center space-x-2 cursor-pointer transition-colors">
                <Layers className="h-4 w-4" />
                <span>32+ Design Systems</span>
              </div>
              <div className="p-2 hover:bg-white/5 rounded-lg flex items-center space-x-2 cursor-pointer transition-colors">
                <Database className="h-4 w-4" />
                <span>Local SQLite DB</span>
              </div>
            </div>

            {/* Content Mock */}
            <div className="flex-1 p-6 space-y-6 overflow-y-auto">
              <div className="flex justify-between items-center border-b border-white/5 pb-4">
                <div>
                  <h3 className="text-lg font-bold text-white">Observability Dashboard</h3>
                  <p className="text-xs text-slate-500">Continuous telemetry & visual synthesis console</p>
                </div>
                <div className="bg-white/5 border border-white/10 px-3 py-1 rounded-lg text-xs font-semibold text-slate-300">
                  ⚡ Auto-Synthesizing Enabled
                </div>
              </div>

              {/* Grid cards */}
              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                <div className="bg-[#16161E] border border-white/5 p-4 rounded-xl space-y-2">
                  <span className="text-[10px] font-bold text-cyan-400">METABOLIC METRIC</span>
                  <div className="text-xl font-black">PulseZen AI</div>
                  <div className="w-full bg-white/5 h-1.5 rounded-full overflow-hidden">
                    <div className="w-[85%] h-full bg-cyan-400" />
                  </div>
                  <span className="text-[10px] text-slate-500 block">85% Optimization Capacity</span>
                </div>
                <div className="bg-[#16161E] border border-white/5 p-4 rounded-xl space-y-2">
                  <span className="text-[10px] font-bold text-pink-500">BRAND CODES</span>
                  <div className="text-xl font-black">AuraAtelier</div>
                  <div className="w-full bg-white/5 h-1.5 rounded-full overflow-hidden">
                    <div className="w-[72%] h-full bg-pink-500" />
                  </div>
                  <span className="text-[10px] text-slate-500 block">72% Identity Uniformity</span>
                </div>
                <div className="bg-[#16161E] border border-white/5 p-4 rounded-xl space-y-2">
                  <span className="text-[10px] font-bold text-violet-400">DATABASE INTEGRATION</span>
                  <div className="text-xl font-black">Room SQLite</div>
                  <div className="w-full bg-white/5 h-1.5 rounded-full overflow-hidden">
                    <div className="w-[98%] h-full bg-violet-400" />
                  </div>
                  <span className="text-[10px] text-slate-500 block">98% Synchronization Sync</span>
                </div>
              </div>

              {/* Prompt bar */}
              <div className="bg-white/5 border border-white/10 p-3 rounded-xl flex items-center justify-between">
                <div className="text-xs text-slate-400 flex items-center space-x-2">
                  <Terminal className="h-4 w-4 text-violet-400" />
                  <span>Prompt: </span>
                  <span className="text-white font-medium italic">"An organic luxury yoga brand with soothing purple lavender vibes..."</span>
                </div>
                <span className="text-[10px] bg-violet-500/20 text-violet-300 px-2.5 py-1 rounded-full font-bold">
                  COMPILE ⚡
                </span>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* 37 Ecosystem Products Grid */}
      <section id="products" className="py-20 px-6 lg:px-12 max-w-7xl mx-auto relative z-10 border-t border-white/5">
        <div className="text-center mb-16">
          <h2 className="text-3xl sm:text-5xl font-extrabold mb-4">
            37 Specialized Products, <br />
            <span className="bg-gradient-to-r from-cyan-400 to-violet-500 bg-clip-text text-transparent">
              One Unified Ecosystem
            </span>
          </h2>
          <p className="text-slate-400 max-w-2xl mx-auto text-sm sm:text-base">
            No fragmented tools or tab-switching. Seamlessly transition design tokens, assets, formulas, and prompt states across our integrated suites.
          </p>
        </div>

        <div className="space-y-16">
          {categories.map((cat, idx) => (
            <div key={idx} className="space-y-6">
              <div className="flex items-center space-x-3">
                <div className={`h-1.5 w-10 rounded-full bg-gradient-to-r ${cat.color}`} />
                <h3 className="text-lg font-extrabold uppercase tracking-widest text-slate-200">
                  {cat.title}
                </h3>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
                {cat.products.map((prod, pIdx) => (
                  <div key={pIdx} className="glass-card rounded-2xl p-6 flex items-start space-x-4">
                    <div className={`p-2.5 rounded-xl bg-gradient-to-br ${cat.color} bg-opacity-10 text-white`}>
                      <Cpu className="h-5 w-5" />
                    </div>
                    <div className="space-y-1">
                      <h4 className="font-bold text-white text-base">{prod}</h4>
                      <p className="text-xs text-slate-400 leading-normal">
                        Enterprise AI models optimized specifically for executing and scaling {prod.toLowerCase()} requirements seamlessly.
                      </p>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          ))}
        </div>
      </section>

      {/* Multi-Model Comparison Studio Showcase */}
      <section id="models" className="py-20 px-6 lg:px-12 max-w-7xl mx-auto border-t border-white/5">
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-12 items-center">
          <div className="lg:col-span-5 space-y-6">
            <span className="text-xs font-extrabold uppercase tracking-widest text-cyan-400">MULTIPLE MODEL HIGHWAY</span>
            <h2 className="text-3xl sm:text-5xl font-extrabold leading-tight">
              Compare & Route <br />
              Outputs In Real-time
            </h2>
            <p className="text-slate-400 text-sm sm:text-base leading-relaxed">
              Why bind your workflows to a single model? Dream AI routes tasks to Google Gemini, OpenAI GPT, Anthropic Claude, or DeepSeek R1 based on latency budgets and logical complexity. Select a model to evaluate performance metrics:
            </p>

            <div className="space-y-3">
              {models.map((model) => (
                <button
                  key={model.id}
                  onClick={() => setSelectedModel(model.id)}
                  className={`w-full text-left p-3 rounded-xl border transition-all flex items-center justify-between ${
                    selectedModel === model.id
                      ? "bg-violet-600/15 border-violet-500 text-white"
                      : "bg-[#16161E]/50 border-white/5 text-slate-400 hover:border-white/10"
                  }`}
                >
                  <span className="font-bold text-sm">{model.name}</span>
                  <ChevronRight className="h-4 w-4" />
                </button>
              ))}
            </div>
          </div>

          <div className="lg:col-span-7 bg-[#16161E]/80 border border-white/10 rounded-2xl p-6 space-y-6">
            <div className="flex justify-between items-center border-b border-white/5 pb-4">
              <span className="text-xs font-bold text-slate-400">ACTIVE MODEL SPECIFICATIONS</span>
              <span className="text-[10px] text-cyan-400 font-mono">Status: CALIBRATED</span>
            </div>

            {/* Model details */}
            {models.map((model) => {
              if (model.id !== selectedModel) return null;
              return (
                <div key={model.id} className="space-y-6 animate-fadeIn">
                  <div className="grid grid-cols-3 gap-4 text-center">
                    <div className="bg-[#0E0E14] border border-white/5 p-4 rounded-xl">
                      <span className="text-[10px] text-slate-500 uppercase block font-bold mb-1">Latency Speed</span>
                      <span className="text-lg font-black text-white">{model.speed}</span>
                    </div>
                    <div className="bg-[#0E0E14] border border-white/5 p-4 rounded-xl">
                      <span className="text-[10px] text-slate-500 uppercase block font-bold mb-1">Quality Score</span>
                      <span className="text-lg font-black text-pink-500">{model.quality}</span>
                    </div>
                    <div className="bg-[#0E0E14] border border-white/5 p-4 rounded-xl">
                      <span className="text-[10px] text-slate-500 uppercase block font-bold mb-1">Execution Cost</span>
                      <span className="text-lg font-black text-cyan-400">{model.cost}</span>
                    </div>
                  </div>

                  <div className="bg-[#0E0E14] border border-white/5 p-4 rounded-xl space-y-3">
                    <div className="flex items-center space-x-2 text-xs font-bold text-violet-400">
                      <CheckCircle2 className="h-4 w-4 text-emerald-400" />
                      <span>RECOMMENDED SAAS WORKFLOWS:</span>
                    </div>
                    <p className="text-xs text-slate-400 leading-relaxed">
                      {model.id === "gemini-3.5-flash" && "Ultra-fast text & visual synthesis, bulk catalog copywriting, and fast multi-turn customer chat assistants."}
                      {model.id === "gemini-3.1-pro" && "High-complexity mathematical forecasting, custom n8n workspace triggers, and complete SQLite database query synthesis."}
                      {model.id === "gpt-4o" && "Rigid structural schema execution, multi-file Cursor code updates, and detailed API documentation generation."}
                      {model.id === "claude-3.5-sonnet" && "Elegant marketing copy, high-fidelity landing page designs, and beautiful visual brand guidelines."}
                      {model.id === "deepseek-r1" && "Deep step-by-step math reasoning logic, complex algorithm debugging, and cost-effective bulk code translation."}
                    </p>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </section>

      {/* SaaS Pricing Plans Section */}
      <section id="pricing" className="py-20 px-6 lg:px-12 max-w-7xl mx-auto border-t border-white/5">
        <div className="text-center mb-16">
          <span className="text-xs font-extrabold uppercase tracking-widest text-pink-500">PREMIUM BILLING</span>
          <h2 className="text-3xl sm:text-5xl font-extrabold mt-2 mb-4">
            Calibrated Enterprise Pricing
          </h2>
          <p className="text-slate-400 max-w-lg mx-auto text-sm sm:text-base">
            Select an elite licensing pack and instantly unlock state-of-the-art multi-agent code tools and infinite visual synthesizers.
          </p>

          {/* Monthly / Annual Toggle */}
          <div className="mt-8 inline-flex items-center p-1 rounded-xl bg-white/5 border border-white/10">
            <button
              onClick={() => setActivePlan("monthly")}
              className={`px-4 py-1.5 rounded-lg text-xs font-bold transition-all ${
                activePlan === "monthly" ? "bg-violet-600 text-white" : "text-slate-400 hover:text-white"
              }`}
            >
              Monthly Billing
            </button>
            <button
              onClick={() => setActivePlan("annual")}
              className={`px-4 py-1.5 rounded-lg text-xs font-bold transition-all ${
                activePlan === "annual" ? "bg-violet-600 text-white" : "text-slate-400 hover:text-white"
              }`}
            >
              Annual Save 20%
            </button>
          </div>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-8 items-stretch">
          {/* Plan 1 */}
          <div className="glass-card rounded-2xl p-8 flex flex-col justify-between">
            <div className="space-y-4">
              <span className="text-xs font-bold text-slate-500 uppercase tracking-widest">Creator Empire Vault 2026</span>
              <div className="flex items-baseline space-x-1">
                <span className="text-4xl font-black text-white">
                  {activePlan === "monthly" ? "$10.00" : "$8.00"}
                </span>
                <span className="text-xs text-slate-500">/ month</span>
              </div>
              <p className="text-xs text-slate-400">
                Unlock specialized video templates, responsive layout guidelines, and basic Gemini generation pools.
              </p>
              <div className="border-t border-white/5 pt-4 space-y-3 text-xs">
                <div className="flex items-center space-x-2 text-slate-300">
                  <CheckCircle2 className="h-4 w-4 text-cyan-400" />
                  <span>37 Unified Products Suite</span>
                </div>
                <div className="flex items-center space-x-2 text-slate-300">
                  <CheckCircle2 className="h-4 w-4 text-cyan-400" />
                  <span>500K Monthly Token Pool</span>
                </div>
                <div className="flex items-center space-x-2 text-slate-300">
                  <CheckCircle2 className="h-4 w-4 text-cyan-400" />
                  <span>PayPal and Wire Support</span>
                </div>
              </div>
            </div>
            <Link
              href="/dashboard"
              className="mt-8 w-full py-3 bg-white/5 border border-white/10 hover:border-violet-500/50 text-white rounded-xl text-center text-xs font-bold transition-all block"
            >
              Get Started Free
            </Link>
          </div>

          {/* Plan 2 - Featured */}
          <div className="glass-card rounded-2xl p-8 border-violet-500 relative flex flex-col justify-between overflow-hidden shadow-xl shadow-violet-500/5">
            <div className="absolute top-0 right-0 bg-violet-600 text-white px-3 py-1 rounded-bl-xl text-[10px] font-black tracking-widest">
              POPULAR
            </div>
            <div className="space-y-4">
              <span className="text-xs font-bold text-violet-400 uppercase tracking-widest">NOVA PRIME AI Income System</span>
              <div className="flex items-baseline space-x-1">
                <span className="text-4xl font-black text-white">
                  {activePlan === "monthly" ? "$25.00" : "$20.00"}
                </span>
                <span className="text-xs text-slate-500">/ month</span>
              </div>
              <p className="text-xs text-slate-400">
                Deploy multi-agent planners, trigger automatic n8n schemas, and access 32+ design registries with real-time UI previews.
              </p>
              <div className="border-t border-white/5 pt-4 space-y-3 text-xs">
                <div className="flex items-center space-x-2 text-slate-300">
                  <CheckCircle2 className="h-4 w-4 text-pink-500" />
                  <span>Cursor IDE split-view</span>
                </div>
                <div className="flex items-center space-x-2 text-slate-300">
                  <CheckCircle2 className="h-4 w-4 text-pink-500" />
                  <span>Play Store & iOS App Agent</span>
                </div>
                <div className="flex items-center space-x-2 text-slate-300">
                  <CheckCircle2 className="h-4 w-4 text-pink-500" />
                  <span>2M Monthly Token Pool</span>
                </div>
                <div className="flex items-center space-x-2 text-slate-300">
                  <CheckCircle2 className="h-4 w-4 text-pink-500" />
                  <span>Priority Model Router</span>
                </div>
              </div>
            </div>
            <Link
              href="/dashboard"
              className="mt-8 w-full py-3 bg-gradient-to-r from-violet-600 to-pink-600 hover:from-violet-500 hover:to-pink-500 text-white font-extrabold rounded-xl text-center text-xs transition-all block"
            >
              Access Nova Prime Now
            </Link>
          </div>

          {/* Plan 3 */}
          <div className="glass-card rounded-2xl p-8 flex flex-col justify-between">
            <div className="space-y-4">
              <span className="text-xs font-bold text-slate-500 uppercase tracking-widest">The 4-in-1 AI Mega Bundle</span>
              <div className="flex items-baseline space-x-1">
                <span className="text-4xl font-black text-white">
                  {activePlan === "monthly" ? "$47.00" : "$38.00"}
                </span>
                <span className="text-xs text-slate-500">/ month</span>
              </div>
              <p className="text-xs text-slate-400">
                Unlock unrestricted multi-model routing (including deep reasoning arrays), 24/7 dedicated support, and white-label agency exports.
              </p>
              <div className="border-t border-white/5 pt-4 space-y-3 text-xs">
                <div className="flex items-center space-x-2 text-slate-300">
                  <CheckCircle2 className="h-4 w-4 text-cyan-400" />
                  <span>Unlimited Custom Agents</span>
                </div>
                <div className="flex items-center space-x-2 text-slate-300">
                  <CheckCircle2 className="h-4 w-4 text-cyan-400" />
                  <span>Infinite Token Pool</span>
                </div>
                <div className="flex items-center space-x-2 text-slate-300">
                  <CheckCircle2 className="h-4 w-4 text-cyan-400" />
                  <span>Pre-Publish keystore generation</span>
                </div>
                <div className="flex items-center space-x-2 text-slate-300">
                  <CheckCircle2 className="h-4 w-4 text-cyan-400" />
                  <span>White-label visual exports</span>
                </div>
              </div>
            </div>
            <Link
              href="/dashboard"
              className="mt-8 w-full py-3 bg-white/5 border border-white/10 hover:border-violet-500/50 text-white rounded-xl text-center text-xs font-bold transition-all block"
            >
              Acquire Mega License
            </Link>
          </div>
        </div>
      </section>

      {/* Footer credits area */}
      <footer className="border-t border-white/5 py-12 px-6 lg:px-12 max-w-7xl mx-auto text-center text-xs text-slate-500 space-y-4">
        <div className="flex items-center justify-center space-x-2 text-slate-400">
          <Sparkles className="h-4 w-4 text-cyan-400" />
          <span className="font-bold">Dream AI Enterprise Platform</span>
        </div>
        <p className="max-w-md mx-auto leading-relaxed">
          Crafted under premium multi-model architectures. Fully integrated with secure SQLite persistence, and designed for next-generation intelligence-grid scalability.
        </p>
        <div className="pt-4 flex items-center justify-center space-x-6 text-[10px] uppercase font-bold tracking-wider text-slate-400">
          <span>HAK ARTS CREDENTIALS</span>
          <span>•</span>
          <span>AHAMAD HAKEEM LABS</span>
          <span>•</span>
          <span>SECURE END-TO-END CRYPTO SSL</span>
        </div>
        <div className="pt-2 text-[9px] text-slate-600 flex items-center justify-center space-x-1">
          <span>Made with</span>
          <Heart className="h-3 w-3 text-pink-500 fill-pink-500" />
          <span>by Senior Software & AI Researchers</span>
        </div>
      </footer>
    </div>
  );
}
