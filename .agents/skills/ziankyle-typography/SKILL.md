---
name: ziankyle-typography
description: >-
  Adaptive typography skill for Zian Kyle's projects. Automatically chooses and
  calibrates font pairings, scale, tracking, and rhythm to fit what the site or
  app is about (from super-formal academic/editorial to stark urban/GTA IV HUD
  or monospace tools) while enforcing Zian Kyle's optical craft and zero clutter.
---

# ziankyle-typography

Adapt typography to **what the site or app is actually about**. Never force the same two fonts onto every project—match the voice to the domain and formality level, then execute it with Zian Kyle's spatial restraint, sharp hierarchy, and optical precision.

## Step 1: Match Voice to the Subject

Read the project's domain, audience, and formality first, then pick the fitting typographic voice:

- **Super Formal (academic papers, thesis, legal, finance, institutional, monographs):**
  - Classic editorial serif (`Newsreader`, `Source Serif 4`, `EB Garamond`, `STIX Two Text`) paired with a quiet neo-grotesque UI face (`Inter`, `Helvetica Neue`)—or disciplined Swiss neo-grotesque throughout.
  - Generous leading (`1.6–1.7`), `60–68ch` reading measure, formal title casing, crisp numbered captions (`fig. 01`), zero slang or quirky punctuation.
- **Editorial, Wikis, Portfolios & Urban Modern (GTA IV HUD / Liberty City spirit):**
  - Stark, tight-tracked Swiss neo-grotesque (`Helvetica Neue`, `Neue Haas Grotesk`, `Inter`, `Switzer`, `Archivo`) for bold authoritative headings and crisp monochrome UI.
  - Calm readable body (`15–16px`, `1.55` leading) paired with monospace strictly for metadata, indices, dates, and captions.
- **Tools, Utilities, Terminal & Print/ASCII Apps:**
  - Clean monospace (`JetBrains Mono`, `IBM Plex Mono`) for controls, dimensions, code, and grids (`line-height: 1` on dense character art), optionally paired with a sharp neo-grotesque title.
- **Media, Cinema, Games & Cultural Worlds:**
  - Match the world's real atmosphere (stark condensed grotesque, high-contrast display serif, or sculptural sans) while keeping HUD/metadata whisper-quiet.
  - Avoid parody or novelty fonts (such as `Pricedown`) unless explicitly asked for a one-off poster or joke header.
- **Freelance / Client Brands:**
  - Honor the client's brand typeface and industry tone while applying the craft rules below.

## Step 2: Universal Typographic Craft (Every Project)

Regardless of the chosen typeface, always hold this quality floor:

- **Obvious hierarchy:** Use clear size and weight steps (e.g. `700` display vs. `400` body) instead of muddy mid-weight differences.
- **Optical tracking:** Tight `-0.02em` to `-0.03em` on large display headings (floor `-0.04em`), neutral `0em` on body text, subtle `+0.04em` to `+0.06em` only on tiny uppercase labels when genuinely needed.
- **Balanced wrapping & measure:** Set `text-wrap: balance` on display headings; cap prose reading width at `60–72ch`.
- **Stable numbers:** Always apply `font-variant-numeric: tabular-nums` to counters, tables, timestamps, prices, dimensions, and progress indicators.
- **Restrained emphasis:** Prefer thin `1px` underlines (`text-underline-offset: 4–6px`), weight, or contrast over pill badges, highlight boxes, gradient text, or eyebrow kickers above headings.
- **Contrast & delivery:** Self-host `.woff2` font files (`font-display: swap`) where practical, hold `>=4.5:1` body contrast (`>=3:1` large display), and theme `::selection` and `caret-color` to match the surface.
