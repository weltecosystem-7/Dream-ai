"use client";

import React, { useState } from "react";
import Link from "next/link";
import {
  ArrowLeft,
  Sparkles,
  Terminal,
  Cpu,
  Folder,
  FileCode,
  Layers,
  Play,
  Globe,
  CheckCircle2,
  Smartphone,
  Code,
  Download,
  ChevronRight,
  Share2,
  FileText,
  Key,
  ShieldCheck,
  RotateCcw,
  PlusCircle,
  Wrench
} from "lucide-react";

export default function CodeGeneratorIDE() {
  const [selectedFile, setSelectedFile] = useState("MainActivity.kt");
  const [selectedModel, setSelectedModel] = useState("gemini-3.5-flash");
  const [promptValue, setPromptValue] = useState("");
  const [activeRightTab, setActiveRightTab] = useState("preview"); // "preview", "publishing"
  const [publishingStep, setPublishingStep] = useState(1); // 1, 2, 3, 4
  const [keystoreGenerated, setKeystoreGenerated] = useState(false);
  const [bundleCompiled, setBundleCompiled] = useState(false);

  // Simulated visual elements added via Figma panel
  const [canvasComponents, setCanvasComponents] = useState([
    { id: "hero", label: "✨ Premium Landing Banner", desc: "Gradient hero title card with electric glows" },
    { id: "pricing", label: "💳 Stripe Secured Checkout Form", desc: "Dual-column payment gateway fields" },
    { id: "dashboard", label: "📊 Real-time Spark Chart", desc: "SVG canvas rendering telemetry drift lines" }
  ]);

  // Code files structure matching our Jetpack Compose platform
  const [filesCode, setFilesCode] = useState<Record<string, string>>({
    "MainActivity.kt": `package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.ui.screens.DashboardScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                DashboardScreen()
            }
        }
    }
}`,
    "Theme.kt": `package com.example.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

val CyberViolet = Color(0xFF8B5CF6)
val ElectricCyan = Color(0xFF00E5FF)
val SpaceDark = Color(0xFF0E0E14)

val DarkColorScheme = darkColorScheme(
    primary = CyberViolet,
    secondary = ElectricCyan,
    background = SpaceDark
)`,
    "GeminiApi.kt": `package com.example.data.api

import retrofit2.http.POST
import retrofit2.http.Body

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Body request: GeminiRequest
    ): GeminiResponse
}`,
    "AndroidManifest.xml": `<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-permission android:name="android.permission.INTERNET" />
    <application
        android:theme="@style/Theme.MyApplication"
        android:label="Dream AI SaaS">
        <activity android:name=".MainActivity" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>`
  });

  const handleRunAIEdit = () => {
    if (!promptValue.trim()) return;
    const modelSignature = `\n// Refactored by ${selectedModel} based on: "${promptValue}"\n`;

    setFilesCode(prev => ({
      ...prev,
      [selectedFile]: prev[selectedFile] + modelSignature + `// Injected responsive visual components matching your Figma layout\n`
    }));

    setPromptValue("");
    alert(`AI Agent successfully compiled edits to ${selectedFile}!`);
  };

  const handleAddComponent = (type: string) => {
    const labels: Record<string, string> = {
      button: "🎯 Dynamic Action CTA Button",
      input: "📝 Custom Inline Text Field",
      list: "🗂️ Interactive Lead Matrix Grid"
    };
    const descs: Record<string, string> = {
      button: "Neon hover animation with 8dp standard radius",
      input: "Fully accessible input field with custom validation",
      list: "Dynamic table displaying live synced leads details"
    };

    setCanvasComponents(prev => [
      ...prev,
      { id: Date.now().toString(), label: labels[type], desc: descs[type] }
    ]);
  };

  return (
    <div className="min-h-screen bg-[#0E0E14] text-[#F1F5F9] flex flex-col relative overflow-hidden">

      {/* Decorative spotlights */}
      <div className="absolute top-0 right-1/4 w-[400px] h-[400px] bg-cyan-500/5 rounded-full blur-[100px] pointer-events-none" />
      <div className="absolute bottom-0 left-1/4 w-[400px] h-[400px] bg-pink-500/5 rounded-full blur-[100px] pointer-events-none" />

      {/* Ribbon Header */}
      <header className="sticky top-0 z-40 glass-panel border-b border-white/5 px-6 py-3.5 flex items-center justify-between">
        <div className="flex items-center space-x-4">
          <Link href="/dashboard" className="text-slate-400 hover:text-white transition-colors flex items-center space-x-1.5 text-xs font-bold uppercase tracking-wider">
            <ArrowLeft className="h-4 w-4" />
            <span>Client Portal</span>
          </Link>
          <div className="h-4 w-[1px] bg-white/10" />
          <div className="flex items-center space-x-2">
            <span className="font-extrabold text-sm text-white">Figma-Cursor Studio Workspace</span>
            <span className="text-[9px] bg-cyan-400/10 text-cyan-400 border border-cyan-400/20 px-2 py-0.5 rounded-full font-bold">MONOREPO IDE</span>
          </div>
        </div>

        <div className="flex items-center space-x-4">
          <div className="bg-[#16161E] border border-white/5 px-3 py-1 rounded-lg text-xs font-bold text-slate-400 flex items-center space-x-1">
            <Smartphone className="h-4 w-4 text-pink-500" />
            <span>Target: Android APK Bundle</span>
          </div>
        </div>
      </header>

      {/* Main Split Interface */}
      <div className="flex-1 grid grid-cols-1 lg:grid-cols-12 gap-1 overflow-hidden">

        {/* --- PANEL 1: FIGMA / FLUTTERFLOW VISUAL BUILDER (3 cols) --- */}
        <div className="lg:col-span-3 border-r border-white/5 bg-[#12121A]/50 p-4 space-y-6 overflow-y-auto">
          <div className="space-y-1">
            <span className="text-[10px] font-extrabold text-pink-500 uppercase tracking-widest block">Visual Design</span>
            <h3 className="text-sm font-bold text-white uppercase">FlutterFlow Canvas</h3>
          </div>

          {/* Draggable Component Creators */}
          <div className="space-y-3">
            <span className="text-[10px] font-bold text-slate-500 uppercase tracking-wider block">Add UI Components</span>
            <div className="grid grid-cols-3 gap-2">
              <button
                onClick={() => handleAddComponent("button")}
                className="bg-white/5 hover:bg-white/10 border border-white/5 hover:border-violet-500 p-3 rounded-xl flex flex-col items-center justify-center text-center transition-all text-xs font-semibold space-y-1"
              >
                <PlusCircle className="h-4 w-4 text-violet-400" />
                <span>CTA Button</span>
              </button>
              <button
                onClick={() => handleAddComponent("input")}
                className="bg-white/5 hover:bg-white/10 border border-white/5 hover:border-cyan-400 p-3 rounded-xl flex flex-col items-center justify-center text-center transition-all text-xs font-semibold space-y-1"
              >
                <PlusCircle className="h-4 w-4 text-cyan-400" />
                <span>Input Field</span>
              </button>
              <button
                onClick={() => handleAddComponent("list")}
                className="bg-white/5 hover:bg-white/10 border border-white/5 hover:border-pink-500 p-3 rounded-xl flex flex-col items-center justify-center text-center transition-all text-xs font-semibold space-y-1"
              >
                <PlusCircle className="h-4 w-4 text-pink-500" />
                <span>Grid Table</span>
              </button>
            </div>
          </div>

          {/* Active Canvas Layout Node list */}
          <div className="space-y-3">
            <span className="text-[10px] font-bold text-slate-500 uppercase tracking-wider block">Interactive Components Grid</span>
            <div className="space-y-2">
              {canvasComponents.map((comp) => (
                <div key={comp.id} className="bg-[#16161E] border border-white/5 p-3.5 rounded-xl space-y-1.5 hover:border-violet-500/40 transition-all text-left">
                  <div className="flex justify-between items-center">
                    <span className="text-xs font-bold text-white">{comp.label}</span>
                    <button
                      onClick={() => {
                        setCanvasComponents(prev => prev.filter(c => c.id !== comp.id));
                      }}
                      className="text-[10px] text-red-400 hover:text-red-300"
                    >
                      Delete
                    </button>
                  </div>
                  <p className="text-[10px] text-slate-400 leading-normal">{comp.desc}</p>
                </div>
              ))}
            </div>
          </div>
        </div>

        {/* --- PANEL 2: VSCODE / CURSOR CODE GENERATOR (5 cols) --- */}
        <div className="lg:col-span-5 bg-[#0A0A0F] p-4 flex flex-col justify-between overflow-hidden border-r border-white/5">

          {/* File Tab selectors */}
          <div className="space-y-4 flex-1 flex flex-col justify-between">
            <div className="space-y-4">
              <div className="flex items-center justify-between">
                <span className="text-xs font-extrabold text-cyan-400 uppercase tracking-widest flex items-center space-x-1">
                  <Folder className="h-4 w-4 text-violet-400" />
                  <span>Monorepo Workspace</span>
                </span>
                <span className="text-[10px] text-slate-500 font-mono">/app/src/main/java/com/example</span>
              </div>

              {/* Tabs */}
              <div className="flex space-x-1.5 border-b border-white/5 overflow-x-auto pb-1">
                {Object.keys(filesCode).map((fileName) => (
                  <button
                    key={fileName}
                    onClick={() => setSelectedFile(fileName)}
                    className={`px-3 py-1.5 rounded-t-lg text-xs font-mono transition-all flex items-center space-x-1.5 ${
                      selectedFile === fileName
                        ? "bg-white/5 text-white border-b-2 border-violet-500"
                        : "text-slate-400 hover:text-slate-200"
                    }`}
                  >
                    <FileCode className="h-3.5 w-3.5 text-slate-500" />
                    <span>{fileName}</span>
                  </button>
                ))}
              </div>

              {/* Code editor block */}
              <div className="bg-[#050508] border border-white/5 rounded-2xl p-4 font-mono text-xs overflow-auto h-96 text-left relative">
                <pre className="text-emerald-400 leading-relaxed whitespace-pre-wrap">
                  {filesCode[selectedFile]}
                </pre>
              </div>
            </div>

            {/* Float inline AI prompt bar */}
            <div className="bg-[#16161E] border border-white/5 rounded-2xl p-3 space-y-3 mt-4">
              <div className="flex items-center justify-between text-[10px] text-slate-400">
                <span className="flex items-center space-x-1 font-bold">
                  <Sparkles className="h-3.5 w-3.5 text-violet-400 animate-pulse" />
                  <span>Cursor Inline Edit Agent (Ctrl + K)</span>
                </span>
                <select
                  value={selectedModel}
                  onChange={(e) => setSelectedModel(e.target.value)}
                  className="bg-black/40 border border-white/5 rounded px-1.5 py-0.5 text-slate-300 font-mono"
                >
                  <option value="gemini-3.5-flash">gemini-3.5-flash</option>
                  <option value="deepseek-r1">deepseek-r1</option>
                  <option value="gpt-4o">gpt-4o</option>
                </select>
              </div>

              <div className="flex space-x-2">
                <input
                  type="text"
                  value={promptValue}
                  onChange={(e) => setPromptValue(e.target.value)}
                  onKeyDown={(e) => e.key === "Enter" && handleRunAIEdit()}
                  placeholder="e.g. Add an elegant checkout screen using material cards..."
                  className="flex-1 bg-black/40 border border-white/5 focus:border-violet-500 rounded-xl px-4 py-2.5 text-xs text-white outline-none"
                />
                <button
                  onClick={handleRunAIEdit}
                  disabled={!promptValue.trim()}
                  className="bg-violet-600 hover:bg-violet-500 disabled:bg-slate-800 text-white text-xs font-bold px-4 py-2.5 rounded-xl transition-all"
                >
                  Generate ⚡
                </button>
              </div>
            </div>
          </div>
        </div>

        {/* --- PANEL 3: REAL-TIME SIMULATOR & STORE PUBLISHING AGENT (4 cols) --- */}
        <div className="lg:col-span-4 bg-[#12121A]/30 p-4 flex flex-col justify-between overflow-y-auto">

          <div className="space-y-6">
            {/* Split right tab selectors */}
            <div className="flex items-center bg-[#16161E] border border-white/5 p-1 rounded-xl">
              <button
                onClick={() => setActiveRightTab("preview")}
                className={`flex-1 text-center py-2 rounded-lg text-xs font-bold transition-all ${
                  activeRightTab === "preview" ? "bg-violet-600 text-white" : "text-slate-400"
                }`}
              >
                📱 Live APK View
              </button>
              <button
                onClick={() => setActiveRightTab("publishing")}
                className={`flex-1 text-center py-2 rounded-lg text-xs font-bold transition-all ${
                  activeRightTab === "publishing" ? "bg-violet-600 text-white" : "text-slate-400"
                }`}
              >
                🚀 App Store Agent
              </button>
            </div>

            {activeRightTab === "preview" ? (
              <div className="space-y-6 text-center">
                <div className="max-w-[240px] mx-auto rounded-3xl border-4 border-[#1F1F2B] bg-[#0E0E14] overflow-hidden shadow-2xl relative aspect-[9/16] p-3 text-left flex flex-col justify-between">
                  <div className="flex items-center justify-between text-[8px] text-slate-500 font-bold">
                    <span>9:41 AM</span>
                    <span>5G</span>
                  </div>

                  {/* Canvas elements mapping */}
                  <div className="flex-1 my-4 flex flex-col justify-start space-y-4">
                    <span className="text-[8px] bg-cyan-400/20 text-cyan-300 border border-cyan-400/20 px-2 py-0.5 rounded-full font-bold uppercase w-max">
                      LIVE RENDER PREVIEW
                    </span>

                    <div className="space-y-2">
                      {canvasComponents.map((comp) => (
                        <div key={comp.id} className="bg-[#16161E] border border-white/5 p-2 rounded-lg space-y-1">
                          <span className="block text-[9px] font-bold text-white">{comp.label}</span>
                          <span className="block text-[8px] text-slate-500">{comp.desc}</span>
                        </div>
                      ))}
                    </div>
                  </div>

                  <div className="w-16 h-1 bg-slate-700 rounded-full mx-auto" />
                </div>

                <div className="space-y-2">
                  <span className="text-xs font-bold block text-slate-400">Continuous Integration</span>
                  <div className="flex items-center justify-center space-x-2">
                    <span className="w-2.5 h-2.5 bg-emerald-500 rounded-full animate-ping" />
                    <span className="text-[10px] text-slate-500 font-mono">Syncing visual canvas structure to code...</span>
                  </div>
                </div>
              </div>
            ) : (
              <div className="space-y-5">
                <div className="space-y-1 text-left">
                  <span className="text-[10px] font-extrabold text-pink-500 uppercase tracking-widest block">Deployment Pipeline</span>
                  <h4 className="text-sm font-bold text-white uppercase">Play & App Store Agent</h4>
                  <p className="text-[11px] text-slate-400 leading-normal">
                    This automated agent compiles resources, packages bundles, generates release signatures, and prepares direct stores upload scripts.
                  </p>
                </div>

                {/* Steps tracker */}
                <div className="space-y-3">
                  {[
                    { step: 1, label: "Acquire Keystore release key" },
                    { step: 2, label: "Build production APK & .aab Bundle" },
                    { step: 3, label: "Verify Pre-Publish Compliance Checklist" },
                    { step: 4, label: "Initialize Fastlane upload schemas" }
                  ].map((s) => (
                    <div
                      key={s.step}
                      className={`p-3 rounded-xl border flex items-center justify-between text-left ${
                        publishingStep === s.step
                          ? "bg-violet-600/10 border-violet-500"
                          : publishingStep > s.step
                            ? "bg-[#16161E]/80 border-white/5 opacity-60"
                            : "bg-[#16161E]/30 border-white/5 opacity-40"
                      }`}
                    >
                      <div className="space-y-0.5">
                        <span className="block text-[10px] font-bold text-slate-400">STEP {s.step}</span>
                        <span className="text-xs font-bold text-white">{s.label}</span>
                      </div>
                      {publishingStep > s.step && (
                        <CheckCircle2 className="h-4 w-4 text-emerald-400" />
                      )}
                    </div>
                  ))}
                </div>

                {/* Steps logic controllers */}
                {publishingStep === 1 && (
                  <div className="bg-[#16161E] border border-white/5 p-4 rounded-xl space-y-3 text-left">
                    <span className="text-xs font-bold text-white flex items-center space-x-1">
                      <Key className="h-4 w-4 text-pink-500" />
                      <span>Android Cryptographic Release Keystore</span>
                    </span>
                    <p className="text-[10px] text-slate-400 leading-relaxed">
                      Before uploading to Google Play, the bundle must be secured with an elite private release signing key.
                    </p>
                    <button
                      onClick={() => {
                        setKeystoreGenerated(true);
                        setTimeout(() => {
                          setPublishingStep(2);
                        }, 1200);
                      }}
                      className="w-full bg-violet-600 hover:bg-violet-500 text-white text-xs font-bold py-2 rounded-lg"
                    >
                      {keystoreGenerated ? "Generating keystore.jks file..." : "Auto-Generate Private Keystore"}
                    </button>
                  </div>
                )}

                {publishingStep === 2 && (
                  <div className="bg-[#16161E] border border-white/5 p-4 rounded-xl space-y-3 text-left">
                    <span className="text-xs font-bold text-white flex items-center space-x-1">
                      <Wrench className="h-4 w-4 text-cyan-400" />
                      <span>Production AAB Compiler</span>
                    </span>
                    <p className="text-[10px] text-slate-400 leading-relaxed">
                      Optimize, compress assets, and bundle codebase into standard Play Store App Bundle (.aab).
                    </p>
                    <button
                      onClick={() => {
                        setBundleCompiled(true);
                        setTimeout(() => {
                          setPublishingStep(3);
                        }, 1500);
                      }}
                      className="w-full bg-cyan-400 hover:bg-cyan-300 text-black text-xs font-bold py-2 rounded-lg"
                    >
                      {bundleCompiled ? "Gradle assembling bundle..." : "Build Production AAB Bundle"}
                    </button>
                  </div>
                )}

                {publishingStep === 3 && (
                  <div className="bg-[#16161E] border border-white/5 p-4 rounded-xl space-y-3 text-left">
                    <span className="text-xs font-bold text-white flex items-center space-x-1">
                      <ShieldCheck className="h-4 w-4 text-emerald-400" />
                      <span>SaaS Compliance Verifier</span>
                    </span>
                    <div className="space-y-1.5 text-[10px] text-slate-300">
                      <div className="flex items-center space-x-1.5">
                        <CheckCircle2 className="h-3.5 w-3.5 text-emerald-400" />
                        <span>SDK level target API 34+ satisfied</span>
                      </div>
                      <div className="flex items-center space-x-1.5">
                        <CheckCircle2 className="h-3.5 w-3.5 text-emerald-400" />
                        <span>Signing key structure valid</span>
                      </div>
                      <div className="flex items-center space-x-1.5">
                        <CheckCircle2 className="h-3.5 w-3.5 text-emerald-400" />
                        <span>Local SQLite models optimized</span>
                      </div>
                    </div>
                    <button
                      onClick={() => setPublishingStep(4)}
                      className="w-full bg-violet-600 hover:bg-violet-500 text-white text-xs font-bold py-2 rounded-lg"
                    >
                      Checklist Complied -> Proceed
                    </button>
                  </div>
                )}

                {publishingStep === 4 && (
                  <div className="bg-[#16161E] border border-white/5 p-4 rounded-xl space-y-3 text-left">
                    <span className="text-xs font-bold text-white flex items-center space-x-1">
                      <RotateCcw className="h-4 w-4 text-violet-400 animate-spin" />
                      <span>Fastlane Deployment Script</span>
                    </span>
                    <p className="text-[10px] text-slate-400 leading-relaxed">
                      Upload direct to App Store Connect / Google Play developer console via secured fastlane action keys.
                    </p>
                    <div className="bg-black/80 p-2.5 rounded font-mono text-[9px] text-pink-400 overflow-x-auto">
                      lane :deploy_to_play_store do<br />
                      &nbsp;&nbsp;upload_to_play_store(track: 'beta', apk: 'app-release.apk')<br />
                      end
                    </div>
                    <button
                      onClick={() => {
                        alert("Uploading bundle securely to app stores!");
                        setPublishingStep(1);
                        setKeystoreGenerated(false);
                        setBundleCompiled(false);
                      }}
                      className="w-full bg-gradient-to-r from-violet-600 to-pink-600 hover:from-violet-500 hover:to-pink-500 text-white text-xs font-bold py-2 rounded-lg"
                    >
                      Execute Secured Stores Upload
                    </button>
                  </div>
                )}
              </div>
            )}
          </div>
        </div>

      </div>
    </div>
  );
}
