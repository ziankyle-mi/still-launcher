---
name: ziankyle-ship
description: >-
  Final packaging and launch skill for Zian Kyle's repositories and websites.
  Writes a crisp README in Zian Kyle's 60/40 humanizer voice, wires a clean
  transparent SVG favicon, sets minimal HTML meta/OG tags, checks .gitignore,
  verifies tests/lint/build, and prepares a clean GitHub push.
---

# ziankyle-ship

Package and ship any project cleanly—no half-finished repos, no missing favicons, no bloated boilerplate READMEs, no stray build artifacts pushed to GitHub.

## 1. README in Zian Kyle's Voice (`ziankyle-humanizer` + `ziankyle-modes`)

- **Opening line:** State plainly what the project does in 1–2 honest sentences (dry/direct for Personal, clear/formal for School, crisp/credible for Freelance). Zero AI marketing hype.
- **Keep it scannable:**
  - Short feature list (what it actually does—no vaporware).
  - Architecture or stack summary only if useful to a reader.
  - Exact copy-paste local commands (`install`, `dev`, `test`, `build`).
  - Live URL or screenshot link if deployed.
- **No README bloat:** Skip fake badges, walls of generic shields, or padded "Contributing / Roadmap" sections nobody asked for.

## 2. Favicon & Document Metadata

- **Transparent SVG favicon:** Ensure a crisp true-transparent `public/favicon.svg` (or equivalent) tuned to the project's palette is linked via `<link rel="icon" type="image/svg+xml" href="/favicon.svg" />`.
- **Clean `<head>` metadata:** Include `<title>`, `<meta name="description">`, `<meta name="theme-color">` matching the surface ground (`#f7f6f2` or `#0b0b0c`), and concise `og:title` / `og:description` tags.

## 3. Repo Hygiene & Pre-Push Verification

- **`.gitignore`:** Exclude `node_modules/`, `dist/`, `.DS_Store`, `.env*`, and local tool caches before staging.
- **Gate check:** Run typecheck, linter, unit tests, and production build; confirm zero errors.
- **Clean commit & push:** Review `git status --short` for stray files, write a short plain-English commit title, and push only when the user asks to push.
