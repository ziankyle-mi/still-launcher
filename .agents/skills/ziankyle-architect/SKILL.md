---
name: ziankyle-architect
description: >-
  Master orchestrator for Zian Kyle's entire 13-skill design suite. Activate
  whenever building a new full-fledged website, multi-page app, storefront,
  wiki, tool, or game from scratch so every phase—context, formality mode,
  aesthetic, typography, copy/voice, icons, imagery, tactile responsiveness,
  micro-interactions, fluid performance, final polish, and repo shipping—runs
  in the exact right order automatically.
---

# ziankyle-architect

Single entry point for end-to-end builds in Zian Kyle's design suite. Orchestrates all twelve companion skills in order so every new project feels native to its industry, unmistakably his in atmosphere, voice, and tactile feel, and ships clean with slim zero-bloat code.

## Full Build Pipeline

Execute these six phases in order. Never skip Phase 1 or Phase 6.

### Phase 1 — Discovery Gate (`ziankyle-context` + `ziankyle-modes`)
Ask one combined question upfront (unless already answered):
> What exact product or industry are you building, and is it **Personal**, **School**, or **Freelance**?

Lock in two things before designing anything:
- The **real native conventions and user flows** of that exact domain (e.g. lookbook + size matrix + slide-over bag for a clothing line; TOC + citations + infobox for a wiki; hero still + episode progress for anime streaming).
- The **formality tier** (raw Personal, rubric-ready School, or client-first Freelance).

### Phase 2 — Slim Modular Blueprint
Design the application structure before writing files:
- Map routes/pages, core user flows, shared state boundaries, and a minimal flat file tree (one clear job per file, zero speculative abstractions, zero layout copy-pasting from past builds).
- Pick the leanest stack that fits the job—never force niche tools for novelty, and never pull in heavy frameworks or libraries for simple jobs.

### Phase 3 — Visual, Typographic & Copy System (`ziankyle-design` + `ziankyle-typography` + `ziankyle-humanizer`)
- Define semantic tokens first: warm archival paper (`#f7f6f2`) or matte dark void (`#0b0b0c`) unless client brand dictates otherwise, hairline dividers (`#dcdad2`), warm-tinted muted ink (`>=4.5:1`), and themed browser surfaces (`::selection`, `caret-color`, `:focus-visible`, scrollbars).
- Choose typography matched to what the site is about (formal editorial serif, urban GTA IV HUD Swiss neo-grotesque, monospace utility, or client brand) with clear weight jumps, optical tracking, `text-wrap: balance`, and `tabular-nums`.
- Write all headlines, labels, empty states, errors, and README copy through `ziankyle-humanizer` (60% quiet editorial restraint / 40% natural direct cadence, mode-calibrated, zero AI slop).

### Phase 4 — Icons, Favicon & Visual Assets (`ziankyle-icons` + `ziankyle-generative-image`)
- Route icons to **one** MIT family per project (`Radix Icons` -> `Phosphor Icons` -> `Tabler Icons`) or author a clean true-transparent custom SVG for niche symbols. Never use emoji as UI icons.
- Create a crisp true-transparent SVG favicon tuned to the project's palette.
- Direct any generated photography, editorial figures, or scenes to match the surface ground and domain with zero AI slop (no neon glow, no glossy 3D plastic, no watermarks).

### Phase 5 — Build, Tactile Feel, Micro-Interactions & Performance (`ziankyle-tactile` + `ziankyle-micro-interactions` + `ziankyle-fluid-performance`)
- Implement clean, modular pages and flows covering default, hover, focus, active, loading, empty, and error states.
- Apply `ziankyle-tactile` + `ziankyle-micro-interactions`: native desktop-to-mobile ergonomics (`>=44px` touch targets on coarse pointers, `100dvh`, zero overflow), crisp direct manipulation, and quiet damped micro-states (`100–260ms`, interruptible, `prefers-reduced-motion`).
- Apply `ziankyle-fluid-performance`: `CLS = 0` (explicit image dimensions/aspect ratios, self-hosted `.woff2`), offload heavy work to Web Workers/WASM when needed, cancel stale async jobs, reuse scratch buffers, and clean up resources on unmount.

### Phase 6 — Double-Check & Ship (`ziankyle-polish` + `ziankyle-ship`)
- Run typecheck, linter, unit tests, and production build.
- Inspect real rendered **desktop (`1440x900`)** and **mobile (`390x844`)** views: fix any horizontal overflow, clipping, cramped framing, focus-ring overlap, contrast miss, or console/network error.
- Delete dead CSS, unused imports, and duplicate helpers.
- Finish with `ziankyle-ship`: crisp README in your voice, verified transparent SVG favicon, minimal `<head>`/OG tags, clean `.gitignore`, and clean GitHub commit when requested.
