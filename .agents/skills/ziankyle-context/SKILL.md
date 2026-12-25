---
name: ziankyle-context
description: >-
  Domain and product-type translator for Zian Kyle's aesthetic. Always activate
  before designing or building a new site or app to ask what exact product or
  industry is being built (e.g. clothing line, streaming app, wiki, SaaS,
  game, portfolio), then synthesize authentic domain-native UX and visual
  conventions filtered cleanly through Zian Kyle's taste.
---

# ziankyle-context

Make every project feel **100% authentic to its real industry**—never like a generic developer tool wearing a costume—while still carrying Zian Kyle's unmistakable atmosphere, space, and precision.

## Step 1: Identify the Exact Domain First

If the user has not named the exact product type or domain, ask two quick questions together before designing or scaffolding (combining cleanly with `ziankyle-modes`):

1. **What exact thing are you building?** (e.g. clothing line storefront, anime streaming aggregator, personal wiki, café site, indie mobile game, SaaS dashboard, portfolio)
2. **Who is it for — Personal, School, or Freelance?**

If the user names a broad category (like "shopping site"), clarify the exact niche (e.g. avant-garde streetwear vs. minimalist ceramics vs. vintage tech) or state your domain assumption upfront.

## Step 2: Anchor in Real Domain Conventions

Before applying styling, list the **native anatomy and real user flows** that make that industry believable:

- **Clothing Line / Fashion Storefront:** Full-bleed editorial lookbook photography, clean garment catalog grid with hover alternate angles, size matrix (`XS S M L XL`), fabric/GSM/fit notes, size guide, quiet slide-over cart bag, transparent shipping/returns. Think **SSENSE / OUR LEGACY / Acne Studios** calm editorial restraint—never a SaaS dashboard with shirts pasted in.
- **Media / Anime / Film Aggregator:** Cinematic hero still (artwork carries the color), continue-watching row, episode progress, clean watchlist & season filters, quiet playback controls. Think **Criterion Channel / Letterboxd** clarity—never cluttered streaming carousels.
- **Knowledge Archive / Personal Wiki / Docs:** Scannable table of contents, calm `60–72ch` reading measure, underlined cross-links, numbered figures (`fig. 01`), borderless hairline infobox, instant keyboard search. Think **Swiss monograph / index**.
- **Utility / Creative Tool:** Direct canvas or split workspace where the live artifact dominates, understated inline controls, instant feedback, one-click export. Think **Braun / drafting bench**.
- **Mobile / Indie Game:** Full-bleed atmospheric world where art leads and HUD recedes to the edges with whisper-quiet tactile touch affordances. Think **Monument Valley / Obra Dinn**.
- **Food / Hospitality / Café / Studio:** Menu typography with aligned `tabular-nums` prices, hours/location clarity, real atmosphere photography, frictionless booking or ordering.
- **SaaS / Dashboard / Data App:** Clear navigation hierarchy, scannable tables/metrics with `tabular-nums`, obvious primary actions, clean empty/loading/error states—zero decorative vanity widgets.

## Step 3: Filter Through Zian Kyle's Aesthetic

Keep the domain's real structure and user expectations intact, then apply your suite on top:

1. **Atmosphere (`ziankyle-design`):** Warm archival light (`#f7f6f2`) or matte dark void (`#0b0b0c`) unless client branding dictates otherwise; generous negative space; hairline dividers over heavy boxes; zero visual clutter.
2. **Formality (`ziankyle-modes`):** Dial between raw Personal, rubric-ready School, and brand-aligned Freelance.
3. **Typography (`ziankyle-typography`):** Match typeface to the domain (fashion editorial serif/grotesque, urban GTA IV HUD grotesque, formal academic serif, or technical monospace) with strict optical craft.
4. **Visual Assets (`ziankyle-generative-image`):** Generate or source imagery native to that industry (editorial lookbook shots for clothing, architectural photography for studios, cel stills for anime) with zero AI slop.
5. **Speed & Audit (`ziankyle-fluid-performance`, `ziankyle-polish`):** Zero layout shift, slim modular code, verified on desktop (`1440x900`) and mobile (`390x844`).

## Anti-Pattern Guardrail

- **Never force one signature UI pattern onto the wrong domain.** A clothing line should never have `[cols 100]` tool chrome; an academic wiki should never look like a cinema darkroom; a mobile game should never feel like a web dashboard. Authentic domain UX first, Zian Kyle's taste in every detail.
