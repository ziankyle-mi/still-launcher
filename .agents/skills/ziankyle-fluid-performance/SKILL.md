---
name: ziankyle-fluid-performance
description: >-
  Performance, zero-jank responsiveness, and fluid interaction standard for
  Zian Kyle's web apps and sites. Use when optimizing load speed, eliminating
  layout shift, offloading heavy work to Web Workers/WASM, tightening bundles,
  or tuning transitions so every UI feels instant and bloat-free.
---

# ziankyle-fluid-performance

Keep every app and website feeling immediate, quiet, and solid—zero layout jump, zero main-thread stutter, zero memory leaks, and zero dependency bloat.

## 1. Zero Layout Shift (CLS = 0)

- Always declare explicit `width`/`height` or `aspect-ratio` on images, videos, and canvases so nothing jumps on load.
- Self-host `.woff2` font subsets with `font-display: swap` and re-measure fitted layouts on `document.fonts.ready` when exact glyph width matters.
- Use `font-variant-numeric: tabular-nums` on every live counter, readout, timestamp, or scrubbable number so text never jitters horizontally.
- Reserve stable dimensions for async states instead of collapsing and expanding containers.

## 2. Main-Thread Fluidity & Memory Hygiene

- **Offload heavy compute:** Move pixel processing, parsing, search indexing, and WASM execution into a Web Worker; transfer `ArrayBuffer` payloads zero-copy instead of structured-cloning large arrays.
- **Cancel stale work:** Track a monotonic job counter on rapid input (sliders, scrubbers, live search, drag events) so out-of-order async results never overwrite newer state.
- **Zero churn under repeated load:** Reuse scratch canvases and deterministic linear-memory scratch buffers rather than allocating per frame or per slider tick.
- **Clean teardown:** Always revoke `URL.createObjectURL`, close `ImageBitmap`, disconnect `ResizeObserver` / `IntersectionObserver`, and clear timers/listeners on unmount or replacement.

## 3. Restrained, GPU-Friendly Motion

- Animate cheap composited properties (`transform`, `opacity`, `clip-path`) with crisp `120–220ms` ease-out timing—never animate layout-thrashing properties (`width`, `height`, `top`, `left`) during continuous interaction.
- Keep every transition interruptible so fast clicks, drags, or keyboard navigation never feel sluggish.
- Always honor `@media (prefers-reduced-motion: reduce)`.

## 4. Lean Payload & Asset Discipline

- Keep code stack-agnostic and bloat-free: never pull in a heavy library for what platform APIs or a few clean lines already solve.
- Resize and compress raster assets to their actual display dimensions before shipping; prefer crisp small SVGs for geometric icons and favicons.
- Verify production bundle size, zero failed requests, and zero console warnings before shipping.
