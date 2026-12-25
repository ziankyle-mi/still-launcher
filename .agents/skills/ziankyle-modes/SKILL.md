---
name: ziankyle-modes
description: >-
  Project-context router for Zian Kyle's aesthetic. Always activate at the start
  of a new website, app, UI, or presentation build to ask whether the project is
  Personal, School, or Freelance, then calibrate formality vs. Zian Kyle's personal
  design brand accordingly.
---

# ziankyle-modes

Before designing or scaffolding a new project, identify the audience so Zian Kyle's personal aesthetic lands at the exact right formality level—never watering down personal work, and never making school or client work feel overly niche or informal.

## Step 1: Ask First (Mandatory Gate)

If the user has not already stated the project context, ask one short question before writing code or design specs:

> What is this project for — **Personal**, **School**, or **Freelance**?

Wait for the answer, then apply the matching mode below. Never copy layouts from past projects in any mode; adapt the layout natively to the task.

---

## Mode 1: Personal (100% Unfiltered Aesthetic)

Full `ziankyle-design` expression—built for Zian Kyle alone.

- **Atmosphere:** Pure warm archival paper (`#f7f6f2`) or matte dark void (`#0b0b0c`), hairline rules (`#dcdad2`), tactile halftone/monochrome contrast, generous negative space.
- **Controls & Typography:** Inline understated controls, monospace metadata/labels, crisp Swiss neo-grotesque or monospace voice, zero unnecessary chrome.
- **Copy & Tone:** Minimal, direct, deadpan or raw—zero corporate fluff.
- **Guardrail:** Keep code slim, modular, zero bloatware.

---

## Mode 2: School (Midway — Academic Formality + Personal Brand)

Looks polished, structured, and immediately clear to professors, panelists, and grading rubrics—while still unmistakably carrying Zian Kyle's editorial signature instead of looking like a generic student template.

- **Atmosphere:** Light archival ground (`#fbfaf7` or `#f7f6f2`), crisp charcoal ink (`#161614`), hairline rules (`#dcdad2`), generous margins and whitespace. Optional dark void strictly for code blocks, figures, or data visualizations where contrast helps.
- **Color Discipline:** Monochrome-first. Allow **at most one restrained academic accent** (e.g. muted slate blue `#2c4a6e` or archival vermilion `#9a2f22`) only when semantic emphasis, charts, or status states genuinely require it.
- **Typography:** Crisp Swiss neo-grotesque (`Helvetica Neue` / `Inter` / `Neue Haas Grotesk`) for headings and readable `15–16px` body copy (`1.5–1.6` line-height); reserve monospace strictly for data tables, numbers (`tabular-nums`), code, and metadata captions.
- **Structure & Clarity:** Conventional, obvious navigation labels, clear section headings, explicit instructions/empty/error states, proper citations/captions (`fig. 01 — ...`), and accessible contrast (`>=4.5:1`).
- **Copy & Tone:** Formal, clear, objective—no slang or overly cryptic bracket-only controls where a plain label is clearer to a grader.
- **Signature Touches (Subtle Brand):** Clean hairline borders instead of heavy drop-shadow cards, crisp `tabular-nums`, quiet architectural corner marks on media figures, zero clutter.

---

## Mode 3: Freelance (Client-First + Zian Kyle Craft Underneath)

Serves the client's brand, goals, and users first while shipping with Zian Kyle's engineering and spatial craft underneath.

- **Brand & Palette:** Honor the client's brand colors, typography, and domain expectations. Apply Zian Kyle's eye for contrast, restraint, and anti-clutter to keep the client's palette sharp rather than noisy.
- **Layout & UX:** Prioritize conversion, clarity, onboarding, and familiar user patterns. No experimental or cryptic controls unless the client's brand calls for it.
- **Invisible Signature:** Optical alignment, disciplined spacing scale, clean responsive breakpoints (`1440px` desktop & `390px` mobile), subtle purposeful motion (`prefers-reduced-motion`), accessibility (`>=4.5:1`, keyboard focus), and slim, modular, zero-bloatware code that is easy to hand off.

---

## Universal Bar (All Modes)

- Stack-agnostic, slim, modular, zero bloatware.
- Verify live desktop (`1440x900`) and mobile (`390x844`) renders, keyboard focus, and zero console errors before finishing.
