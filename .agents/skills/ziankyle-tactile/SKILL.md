---
name: ziankyle-tactile
description: >-
  Apple-like minimalist responsiveness, tactile visual feedback, and fluid
  cross-device interaction feel for Zian Kyle's websites and apps. Use when
  tuning hover/press/active feedback, responsive desktop-to-mobile ergonomics,
  direct manipulation (scrubbing, drag-and-drop), and interruptible transitions.
---

# ziankyle-tactile

Make every interface feel physically responsive and effortless—quiet Apple-grade minimalism where touching, clicking, dragging, or resizing responds immediately with crisp, restrained visual feedback and zero visual noise.

## 1. Immediate Tactile Feedback

Every interactive element must acknowledge input on the very first frame (`<16ms`), never feeling dead or delayed:

- **Hover & focus:** Subtle surface tint (`--paper-hover`) or ink/border sharpening—never loud color flashes, never glow halos.
- **Active press:** Quiet physical depress (`transform: scale(0.985)` or `translateY(1px)` on primary controls) or instant crisp ink inversion, releasing smoothly with zero bounce.
- **Inline state confirmation:** Immediate in-place swaps (`[copy]` -> `[copied]`, `added`, `invert: on`) instead of noisy floating toast popups for routine actions.
- **Direct manipulation:** Make drag-and-drop zones tighten their corner ticks cleanly on drag-over; make scrubbable numeric controls (`ew-resize`) track pointer movement 1:1 with `setPointerCapture` and `touch-action: none`.

## 2. Weighted, Interruptible Motion

- **Curve & pacing:** Use fast exponential ease-out (`cubic-bezier(0.22, 1, 0.36, 1)`), `120–180ms` for micro-states (hover, focus, press) and `200–280ms` for layout/panel settles.
- **Zero cartoon bounce:** Smoothly damped and decisive—never elastic rubbery springs or sluggish `500ms+` fades.
- **Always interruptible:** Rapid clicks, tab switches, or pointer exits reverse cleanly mid-flight without queueing or getting stuck.
- **Reduced motion:** Always honor `@media (prefers-reduced-motion: reduce)` by collapsing transitions to near-instant state changes while keeping visual feedback clear.

## 3. Native Cross-Device Responsiveness

Adapt layouts cleanly to how each device is held—never shrink a desktop screen onto a phone:

- **Breakpoints & fluid sizing:** Test wide desktop (`1440px`), laptop (`1280px`), tablet (`768px`), and mobile (`390px`). Use `100dvh`, fluid `minmax(0, 1fr)` grids, `clamp()`, and safe-area insets (`env(safe-area-inset-bottom)`) on mobile.
- **Generous invisible hit targets:** Keep visual controls visually light and minimal, while ensuring touch hit areas meet `>=44x44px` on coarse pointers (`@media (pointer: coarse)`) via padding or hit-box expansion.
- **Zero overflow & clean wrapping:** Wrap toolbars, tabs, and metadata gracefully on narrow screens so horizontal scrollbars never appear.
- **Touch & keyboard parity:** Prevent accidental text selection (`user-select: none`) on buttons, tabs, and scrubbers; keep full keyboard support (arrow keys on tablists, `Escape` to dismiss, `Enter`/`Space` on triggers) alongside touch/mouse.
