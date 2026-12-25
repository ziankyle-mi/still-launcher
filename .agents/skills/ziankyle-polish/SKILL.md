---
name: ziankyle-polish
description: >-
  Double-checker and final polish pass for Zian Kyle's design suite. Audits any
  UI built with ziankyle-design, ziankyle-modes, and ziankyle-typography—catching
  aesthetic drift, cramped framing, typography misses, mobile overflow, and code
  bloat—then tightens everything cleanly without redesigning.
---

# ziankyle-polish

Final quality gate and double-checker for Zian Kyle's design suite. Audit the built result—never guess from code alone—and polish what drifts without replacing the layout or adding clutter.

## 1. Aesthetic & Atmosphere Check (`ziankyle-design`)

- **Tonal polarity:** Warm archival paper (`#f7f6f2` neighborhood) or matte dark void (`#0b0b0c`–`#0e0f10`), warm-tinted muted ink (never cold dull gray), zero neon halos, zero glossy gradients.
- **Space & framing:** Interactive zones and previews fill their pane intentionally—never tiny cramped boxes stranded in huge dead space.
- **Zero clutter:** Strip out stray cards, nested boxes, eyebrow kickers, emoji icons, redundant borders, or decorative chrome that crept in during implementation.
- **Browser surfaces:** Confirm `::selection`, `caret-color`, `:focus-visible` / `:focus-within`, `text-underline-offset`, and scrollbars match the palette.

## 2. Mode Calibration Check (`ziankyle-modes`)

- **Personal:** Raw, understated, zero unnecessary chrome.
- **School:** Formal tone, clear navigation labels, readable `15–16px` body, clean figure captions (`fig. 01`), and subtle personal craft—never looks like a generic student template or an informal personal toy.
- **Freelance:** Client brand and usability goals intact, with clean spatial alignment and zero clutter underneath.

## 3. Typography Check (`ziankyle-typography`)

- Typeface matches what the site is about (formal serif/grotesque, urban GTA IV HUD grotesque, monospace tool, or client brand).
- Clear weight contrast (`700` vs. `400`), tight optical display tracking (`-0.02em` to `-0.03em`, floor `-0.04em`), `text-wrap: balance`, `60–72ch` prose measure, `tabular-nums` on all numbers, and `>=4.5:1` contrast (`>=3:1` large display).
- Self-hosted `.woff2` where practical; tight `line-height: 1` for dense character/halftone grids.

## 4. Real Render & Interaction Check

Inspect live desktop (`1440x900`) and mobile (`390x844`) renders and fix in priority order:

1. **Broken flows & errors:** Zero console errors, zero failed assets, working error/empty/loading/disabled states.
2. **Overflow & clipping:** Zero horizontal scrollbar on `390px` mobile, zero divider collisions, zero clipped text or exports.
3. **Focus & controls:** Clean visible focus rings (no overlapping adjacent brackets or labels), logical keyboard tab/arrow order, no drag-over flicker over child nodes.
4. **Motion:** Restrained ease-out transitions only; honors `prefers-reduced-motion: reduce`.

## 5. Slim Code Pass (Zero Bloatware)

- Merge duplicated event handlers or near-copy helpers; delete dead CSS, unused imports, leftover debug logs, and unrequested abstractions.
- Confirm resource cleanup (`URL.revokeObjectURL`, `ImageBitmap.close`, timer/listener teardown).
- Run typecheck, linter, tests, and production build before declaring done.
