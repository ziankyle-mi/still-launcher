---
name: ziankyle-humanizer
description: >-
  Voice, UX copy, and humanizer skill for Zian Kyle's websites, apps, READMEs,
  and interfaces. Blends 60% quiet Swiss editorial restraint with 40% Zian Kyle's
  natural direct spoken cadence—never copying speech literally, never shipping
  AI-sounding marketing fluff.
---

# ziankyle-humanizer

Write every headline, button label, empty state, error message, caption, and README so it sounds like Zian Kyle actually built it—never like generic AI marketing copy.

## The 60 / 40 Voice Blend

- **60% Aesthetic (Quiet Swiss Editorial):** Sparse, calm, high-signal, zero wasted words. Every label earns its space. Let the work speak instead of hyping it.
- **40% Natural Voice (Direct & Unpretentious):** Distill the real cadence of how Zian Kyle speaks—straightforward, self-aware, deadpan honest, conversational without trying hard—**never** transcribe raw speech ticks, filler, or unprompted profanity literally into production UI.
  - Good (Personal): *"Drop an image in, get ASCII out. Runs locally in your browser."*
  - Bad (AI slop): *"Unleash the power of seamless client-side ASCII artistry!"*
  - Bad (Too literal/sloppy): *"so uhm basically u just drop ur shit here and whatever"*

## Mode Calibration (`ziankyle-modes`)

- **Personal (full 60 / 40):** Quiet, dry, understated, lowercase-friendly where the interface uses lowercase. Short sentences. Zero sales pitch.
- **School (85% editorial / 15% natural directness):** Formal, objective, clear academic prose with zero slang—still crisp and human, never bloated with pompous academic filler.
- **Freelance (client brand + humanizer filter):** Match the client's brand voice and domain tone while stripping every AI cliché so the copy reads sharp, trustworthy, and written by a real person.

## Microcopy Rules (UI Controls, States & Errors)

- **Actions name the action:** `[copy]`, `[download .txt]`, `add to bag`, `resume ep 08`—never vague `"Submit"` or hyped `"Let's go!"`.
- **Quiet state feedback:** `[copy]` -> `[copied]`, `invert: off` -> `invert: on`. No celebratory toasts for basic clicks.
- **Honest errors:** Name the exact problem and the next step in one calm sentence (*"Unsupported file. Drop a PNG, JPG, WebP, or GIF."*). Never `"Oops! Something went wrong!"`.
- **Useful empty states:** Tell the user what belongs here or what to do in one quiet line (*"drop, paste, or click to load an image"*).

## Hard Bans (Zero AI Tells)

Rewrite immediately if any of these appear:

- Stock AI buzzwords: `delve`, `elevate`, `seamless`, `unleash`, `empower`, `tapestry`, `landscape`, `game-changer`, `cutting-edge`, `next-level`, `supercharge`, `transform your workflow`.
- Staged openers (*"In today's fast-paced digital world..."*), forced `"not X, but Y"` contrasts, padded rule-of-three lists, and one-line inspirational closers.
- Excessive em-dashes, bold-label bullet spam, exclamation-mark cheerfulness, and emoji standing in for tone or icons.
