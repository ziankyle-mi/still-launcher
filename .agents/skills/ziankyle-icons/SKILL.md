---
name: ziankyle-icons
description: >-
  Icon router and custom SVG fallback for Zian Kyle's projects. Automatically
  routes icon needs to the three closest free open-source SVG libraries matching
  Zian Kyle's Swiss architectural taste (Radix Icons, Phosphor Icons, Tabler Icons),
  and authors a clean true-transparent custom SVG whenever no library fits.
---

# ziankyle-icons

Keep iconography razor-sharp, consistent, and bloat-free. Never use Unicode emoji as UI icons, never mix icon libraries on the same screen, and never install a full icon pack if only 2–3 inline SVGs are needed.

## Step 1: Check If an Icon Is Needed

Before adding any icon, check whether plain text or an understated inline control (`[copy]`, `invert: off`, `·` tabs) is cleaner—especially in Personal tools. Add an icon only when it genuinely speeds up scanning or domain UX (e.g. cart bag, search, playback, pause, theme toggle).

## Step 2: Auto-Route to the 3 Free Open-Source Libraries (MIT)

Pick **one** library per project (copy only the needed SVGs or import tree-shaken icons—zero bloat):

1. **Radix Icons** (`@radix-ui/react-icons` / `radix-icons`, MIT)
   - **Best for:** Ultra-minimal tools, wikis, architectural hairlines, crisp `15x15` precision chrome.
   - **Feel:** Sharp, restrained, zero puffiness—closest match to Swiss hairline UI.
2. **Phosphor Icons** (`@phosphor-icons/*`, MIT — use `light` or `regular` weight)
   - **Best for:** Editorial apps, clothing storefronts, media/cinema apps, school projects, and freelance client sites.
   - **Feel:** Balanced optical geometry across 1,200+ clean icons.
3. **Tabler Icons** (`@tabler/icons*`, MIT — use `stroke-width="1.5"`)
   - **Best for:** Broad niche domains (finance, science, hardware, travel, specialized dashboards) when Radix or Phosphor lacks the symbol.
   - **Feel:** Clean geometric hairline stroke across 5,000+ symbols.

**Routing priority:** Radix (minimalist chrome) -> Phosphor (general/editorial/commerce) -> Tabler (specialized/niche coverage). Lock one family across the entire app so stroke weight and corner geometry stay uniform.

## Step 3: Custom Transparent SVG Fallback (Niche or Brand-Specific)

When none of the 3 sources has a fitting symbol—or you need a bespoke favicon, game glyph, or brand mark—author a clean **true-transparent SVG**:

- **Canvas:** Square `viewBox="0 0 24 24"` (or `0 0 64 64` for favicons), **zero background `<rect>`** (true alpha transparency).
- **Stroke & geometry:** `stroke="currentColor"`, `fill="none"`, consistent `stroke-width="1.5"` (or bold flat geometric solids/halftone grids for favicons), sharp `stroke-linecap="square"` and `stroke-linejoin="miter"` to match Zian Kyle's architectural aesthetic.
- **Scale check:** Keep paths minimal (under ~12 primitives) so the silhouette reads cleanly at `16px` and `20px`.
- **Accessibility:** Mark decorative icons `aria-hidden="true"`; give standalone icon buttons an explicit `aria-label`.
