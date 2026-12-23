# CS193T Study Companion (`AI Tezgâhı`)

> **Download Android APK:** [Latest Release (`v0.2.0`)](https://github.com/kardanadm/cs193t-study-companion/releases/latest) — Works offline out of the box via **3. Tutor** (Offline Guide Mode).
> 

An independent, non-commercial, trilingual (**Turkish / English / Russian**) Android study companion built around Stanford's public **CS193T: Thinking with AI** course (taught by Dr. Cynthia Bailey).

> **Disclaimer:** This is an unofficial personal learning project created to study CS193T through hands-on experimentation. It is not affiliated with or endorsed by Stanford University. No original Stanford PDFs, lecture recordings, or copyrighted slide images are redistributed in this repository—all lessons link directly to the official course pages and Stanford Online YouTube lectures.

---

## Why This App Exists

Watching lectures passively isn't how everyone learns best. This companion turns CS193T concepts into **interactive diagrams**, **hands-on prompting labs**, and an **in-app step-by-step guide**—designed especially for self-learners who learn by clicking, testing, and breaking things, including non-English speakers (every English lecture example is paired with clear Turkish and Russian translations).

## Screenshots

| Lecture 1 — Interactive Diagram & Official Sources | Lecture 1 — Guardrail Stress-Test Lab (Live) |
| :---: | :---: |
| ![Lecture 1 Context Overflow & Sources](docs/screenshots/01-lecture1-diagram-sources.jpg) | ![Lecture 1 Stress-Test Lab](docs/screenshots/02-lecture1-lab-stress-test.jpg) |

| Lecture 1 — Cross-Model Compare & Reflection | Lecture 2 — Observability & Lost in the Middle |
| :---: | :---: |
| ![Lecture 1 Saved Comparisons & Reflection](docs/screenshots/03-lecture1-lab-compare-reflection.jpg) | ![Lecture 2 Observability & Lost in the Middle Diagrams](docs/screenshots/04-lecture2-diagrams.jpg) |

| Offline Guide Mode (EN — No API Key Required) | Offline Guide Mode (TR — With Inline Translations) |
| :---: | :---: |
| ![Offline Guide Mode English](docs/screenshots/05-offline-guide-en.jpg) | ![Offline Guide Mode Turkish](docs/screenshots/06-offline-guide-tr.jpg) |

## Current Progress

| Module | Topic | Status | Included Features |
| :--- | :--- | :--- | :--- |
| **Lecture 1** | Introduction to AI (*Assignment 1: AI Foundations*) | ✅ Ready | 6-part lesson (Full / Quick mode), 4 interactive diagrams (AI Timeline, Neural Net & Black Box, Context Probabilities, 7-Token Overflow), Guardrail Stress-Test Lab + Cross-Model Comparison, Reflections (Honor Code, Smoke Detector, Anthropomorphism), Online & Offline Tutor |
| **Lecture 2** | Core Prompting, Trust & Context (*Assignment 2: Models + Prompting*) | ✅ Ready | 6-part lesson (Full / Quick mode), 4 interactive diagrams (Scope of Work vs. Bare Prompt, 20-Page PDF Observability Catch, Lost in the Middle & Context Rot Curve, Task-to-Tool Resource Matcher), Sustainability Pilot Blind Comparison, 4-Mode Prompting Lab (*Interview Me*, *How Am I Perceived?*, *Scope of Work*, *Prompt Postmortem*), Reflections, Online & Offline Tutor |
| **Lectures 3–9** | AI Memory & RAG, Research Panel, Agents & MCP, Vibe Coding & Evals, AI Costs, etc. | 🚧 In Progress | Following the official Stanford Online CS193T lecture sequence |

## Key Features

* **Works Immediately Without an API Key (Offline Guide Mode):** The **Tutor** tab runs completely offline out of the box with curated, step-by-step lecture walkthroughs (`Continue →` progression) and 3 challenging self-check questions per lecture—synced to both **Full Lesson** and **Quick Summary** modes.
* **Bring Your Own API Key (Live Mode):** Adding your own API key in the **Engines** tab (e.g., Google Gemini or OpenRouter free-tier models) automatically unlocks live streaming Tutor conversations, multi-turn Lab stress tests, and TA-style reflection critiques.
* **Free Cross-Model Comparison:** Compare how different models respond to the same prompt—either by switching models under a single API key or by pasting replies from free web chats via **Add External Reply**.
* **Trilingual Learning (TR / EN / RU):** Full interface and curriculum localization, with inline translations for English prompt examples so concepts stay clear without needing English fluency.
* **Tablet & Rotation Friendly:** Built with Kotlin and Jetpack Compose; preserves scroll positions, diagram states, saved comparisons, and chat history across screen rotation and tab navigation.

## Official Stanford CS193T Sources

All content in this companion is grounded in the publicly available Stanford CS193T materials:
* [Stanford CS193T Course Website](https://web.stanford.edu/class/archive/cs/cs193t/cs193t.1272/)
* [Lecture 1: How AI Chatbots Work (Stanford Online YouTube)](https://www.youtube.com/watch?v=I7zvCSGMkoc)
* [Lecture 2: How to Prompt AI Well: Trust, Evidence & Context Rot (Stanford Online YouTube)](https://www.youtube.com/watch?v=Qhf1mp74tbk)

## Building from Source

* **Stack:** Android (Kotlin, Jetpack Compose, Material 3)
* **Build:** Open in Android Studio or build via Gradle (`./gradlew assembleDebug`) / GitHub Actions workflow.
* **Privacy:** No backend server, no telemetry, and no hardcoded API keys. Any API key you enter stays locally on your device.

## Feedback Welcome

If you are studying CS193T—or teaching/TA-ing it—issues and pedagogical feedback are very welcome: does this hands-on format stay faithful to the spirit of *Thinking with AI*, or do you spot concepts that could be represented more accurately?
