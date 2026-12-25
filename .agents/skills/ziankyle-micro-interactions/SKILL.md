---
name: ziankyle-micro-interactions
description: >-
  Subtle Apple-like micro-interactions, damped motion physics, and quiet state
  transitions for Zian Kyle's interfaces. Use when crafting hover/press feedback,
  tab underline shifts, toggle flips, copy confirmations, drag-over snaps, and
  loading settles without noisy animation bloat.
---

# ziankyle-micro-interactions

Give every state change quiet physical conviction—crisp, damped, and immediate like fine hardware, never bouncy, flashy, or distracting.

## 1. Motion Physics & Timing

- **Curve:** Exponential ease-out (`cubic-bezier(0.22, 1, 0.36, 1)`) or critically damped springs with zero overshoot. Never use linear motion or cartoon rubber bounce.
- **Durations:**
  - Micro-states (hover tint, ink shift, press depress, focus ring): `100–160ms`.
  - Component settles (image drop-in, tab underline shift, panel reveal, dark/light canvas flip): `180–260ms`.
  - Never exceed `300ms` for interactive UI controls.
- **Interruptibility:** Every transition must reverse cleanly mid-flight on rapid clicks, hovers, or drags.

## 2. Signature Micro-States

- **Press feedback:** Subtle physical depress (`transform: scale(0.985)` or `translateY(1px)`) on tactile buttons; instant crisp release.
- **Inline confirmation:** Calm in-place swap (`[copy]` -> `[copied]`, `added`, `saved`) resetting cleanly after `1400–1600ms` with `aria-live="polite"`. Avoid floating toast banners for single-click actions.
- **Tabs & active indicators:** Crisp ink transition and hairline underline (`text-underline-offset: 5–6px`) rather than loud sliding pill backgrounds.
- **Drop zones & frames:** Corner crop marks tighten inward (`4–5px`) and dashed hairlines lock solid on drag-over; newly loaded media enters with a `3px` subtle opacity settle (`200ms`).
- **Loading & busy states:** Subtle opacity dip (`0.65`) or quiet inline status text (`converting...`) instead of spinning neon loaders.

## 3. Restraint & Accessibility Guardrails

- **One authored moment per view:** Never animate every section identically on scroll or scatter ambient loops across the page.
- **GPU-only properties:** Animate `transform`, `opacity`, `color`, `border-color`, `background-color`, or `clip-path`—never layout properties (`width`, `height`, `top`, `left`).
- **Reduced motion:** Always include `@media (prefers-reduced-motion: reduce)` collapsing durations to near-zero while preserving clear visual state changes.
