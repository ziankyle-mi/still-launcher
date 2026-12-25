---
name: ziankyle-design
description: >-
  Zian Kyle's personal aesthetic, atmosphere, spatial sensibility, and slim-code
  standard. Use when designing, styling, or refining Zian Kyle's apps, websites,
  or interfaces so they carry his taste without copying layouts from past projects.
---

# ziankyle-design

Capture Zian Kyle's aesthetic perspective—atmosphere, space, tonal contrast, and quiet precision—and adapt it naturally to whatever product is being built. **Never clone a previous project's layout or format.** Every app or site earns its own structure while feeling unmistakably his.

## Core Taste & Atmosphere

- **Quiet architectural restraint:** Generous breathing room, deliberate negative space, and calm pacing. The subject or work carries the screen; the interface steps back.
- **High-contrast editorial polarity:** Drawn to two complementary tonal worlds—never muddy mid-gray soup, never flashy neon:
  - **Warm archival light:** Warm off-white paper surfaces (`#f7f6f2` neighborhood), delicate hairline dividers (`#dcdad2`), stark charcoal-black ink (`#161614`), and warm-tinted secondary text (never cold generic gray).
  - **Matte dark void:** Deep obsidian backgrounds (`#0b0b0c`–`#0e0f10`) with crisp bone-white ink (`#eceae3`), sculptural light-on-dark contrast, and zero glowing halos or cyberpunk tropes.
- **Tactile print & graphic sensibility:** Appreciates halftone textures, sharp silhouettes, hairline rules, subtle drafting/crop marks, and crisp typographic hierarchy over glossy effects.
- **Zero visual noise:** Reject heavy card grids, nested boxes, gratuitous gradients, glassmorphism, floating modals for minor actions, eyebrow/kicker clichés, emoji-as-icons, and busy chrome.
- **Honest, understated controls:** Prefer lightweight, direct interactions that sit naturally in the composition instead of bulky widgets. Style overlooked browser surfaces (`::selection`, focus rings, carets, scrollbars, `tabular-nums`) to match the surface.
- **Restrained motion:** Smooth, minimal transitions (`ease-out`, short duration) that reinforce spatial clarity rather than draw attention to themselves. Always respect `prefers-reduced-motion`.

## Layout Principle (No Copy-Paste)

- **Adapt structure to the job:** A portfolio, utility tool, dashboard, and landing page should each have a layout native to its purpose.
- **Carry the feeling, not the template:** Preserve proportions, generous framing (interactive areas should feel intentional and well-scaled, never cramped inside dead space), clean alignment, and clear focal hierarchy without reusing fixed bars or widgets from past builds.

## Code Standard

- **Stack-agnostic, zero bloatware:** Use whatever stack fits the project—never force niche tools just for novelty, and never pull in heavy frameworks or libraries for trivial jobs.
- **Slim & modular:** Small, focused files with one clear responsibility, readable in one pass, no speculative abstractions, no pass-through wrappers, and clean resource lifecycle.

## Verification

Before wrapping up any UI:

1. Check real desktop (`1440x900`) and mobile (`390x844`) renders for clean spacing, zero overflow, legible contrast (`>=4.5:1`), and intentional framing.
2. Verify keyboard focus, interactive states, and zero console or runtime errors.
