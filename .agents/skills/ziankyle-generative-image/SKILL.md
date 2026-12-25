---
name: ziankyle-generative-image
description: >-
  Visual art-direction rules for generating images, photography, editorial
  figures, mockups, game art, or favicons in Zian Kyle's aesthetic. Always
  activate before generating or authoring visual assets for Zian Kyle's sites
  and apps so generated imagery matches his palette, texture, and restraint.
---

# ziankyle-generative-image

Ensure every generated image, icon, favicon, hero visual, or mockup carries Zian Kyle's visual world—tactile, high-contrast, quiet, and intentional—never generic glossy AI art.

## 1. Choose the Right Medium First

- **Favicons, geometric marks & UI icons:** Prefer **native true-transparent SVG** over raster image generation. SVG guarantees true alpha transparency (zero opaque white box) and stays razor-sharp from `16x16` browser tabs up to `512x512`.
- **Photography, studio subjects, cinema stills, editorial figures & game scenes:** Use image generation (or real photography), directed strictly through the visual rules below. Never fake illustrations with sloppy inline SVG drawings.

## 2. Core Visual Direction

- **Background polarity (seamless integration):**
  - For light sites (**Swiss Paper**): shoot or compose subjects on a flat, uniform warm archival off-white ground (`#F7F6F2`) with soft even lighting and generous `20–25%` clean breathing margin so the asset sits naturally on the page.
  - For dark sites (**Dark Void**): use deep matte obsidian (`#0B0B0C`–`#0E0F10`) negative space with sharp directional bone-white (`#ECEAE3`) light and crisp shadows.
- **Disciplined color:** Default to stark monochrome, charcoal ink, warm paper, and tactile halftone/stipple print textures. When a subject brings natural color (e.g. a studio object or a moody film frame), let the subject carry the **only** color while keeping its surrounding ground calm and neutral.
- **Tactile print & architectural taste:** Draw from Swiss graphic design (Josef Müller-Brockmann, Dieter Rams), brutalist architecture, monochrome halftone printmaking, high-contrast black-and-white photography, or restrained 1990s cel-shaded cinema lighting when fitting the subject.

## 3. Mode Calibration (`ziankyle-modes`)

- **Personal:** Full monochrome, halftone stipple, archival paper or matte dark void, dramatic silhouettes, editorial print restraint.
- **School:** Clean, credible documentary photography, monochrome architectural/data figures, or warm archival editorial plates with clear subject legibility.
- **Freelance:** Adapt color palette and subject matter to the client's brand while preserving clean composition, natural lighting, generous framing, and zero visual clutter.

## 4. Hard Bans (Zero AI Slop)

Always exclude these from image prompts and outputs:

- Neon cyan/magenta cyberpunk glow, lens flares, glowing halos, or holographic gradients.
- Glossy 3D plastic renders, cartoon mobile-game buttons, or stock corporate smiles.
- Watermarks, floating marketing text, random gibberish labels, or fake UI badges stamped onto artwork.
- Cluttered backgrounds that fight the UI or cramped framing that crops the subject's edges.

## 5. Delivery Check

- Verify transparency (for favicons/cutouts) or exact ground match (`#F7F6F2` / `#0B0B0C`) so no unintended rectangular edge clashes with the page.
- Resize and compress generated raster assets to their actual display dimensions before adding them to `public/` or `assets/`.
