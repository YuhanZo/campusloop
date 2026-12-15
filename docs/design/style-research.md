# CampusLoop Visual Style Research: Otome-Game-Inspired Design

Status: research draft (December 2026). Audience: front-end developer building the CampusLoop React storefront.
Scope: general visual language of Chinese otome (乙女) mobile games, translated into an original, accessible e-commerce design system.

> **Source note.** Public, written UI/UX breakdowns of these games are scarce. The web sources found (listed in section 9) cover art direction, presentation, and themes. They also include official-site CSS, which we sampled for real colours. Some statements about common UI patterns come from widely known store screenshots and trailers rather than a written source. Section 9 flags them as *observation*. Treat them as design inspiration, not documented fact.

---

## 1. Overview

### Shared visual language of the genre
| Trait | What it looks like in the games | Why it matters for us |
|---|---|---|
| Character-first, "female gaze" presentation | Large illustrations or 3D cards fill the screen, and the UI sits around them as a light frame (otome.com, Pocket Gamer) | Our "hero" is the **product photo**. UI chrome should frame it, not compete with it |
| Collectible cards with rarity frames | Card tiers (e.g. Mr Love's N to SP, eight tiers; Wikipedia) shown with distinct frames, foil and glow | A ready metaphor for **condition badges** and item cards |
| Phone/chat simulation | In-game phone with messages, calls and a Moments-style feed (Wikipedia: Mr Love; Xiaomi review of Light and Night) | Seller card and contact page can borrow the "message bubble" look |
| Elegant, "non-cheap" polish | Reviewers praise elegant login screens, refined check-in pages and dynamic light effects (17173, Xiaomi) | Restraint: thin lines, soft shadows and one accent metal (gold) |
| Atmosphere through light | Light/shadow effects, glows, gradients and sparkles on key screens | Subtle gradients and a small "glint" motif, used sparingly |
| Known weakness: crowded screens | Critics say Light and Night's home screen is packed and features are poorly grouped (17173 2025 review) | A store must stay **scannable**. Ornament never crowds out price, stock or the button |

### What distinguishes each title
- **光与夜之恋 Light and Night (Tencent / Aurora Studios, 2021).** Its theme is a duality of **light and night**. Story choices are tagged "light" or "night" (Xiaomi review, otome.com). Reviewers describe a main menu split into a **bright half and a dark half** with a rippling, water-like boundary between them. The bright side holds core features such as gacha, story and shop, while the night side unlocks later. The heroine is a **fashion designer** in a modern Eastern metropolis, so outfits and styling are central (Gaming on Phone). Card series use themed looks, such as golden vintage or film-poster styles (Tencent News 2025). **Takeaway:** a two-tone day/night system on a refined, fashion-magazine base.
- **恋与制作人 Mr Love: Queen's Choice (Papergames, 2017).** The genre's template for 2D illustrated cards, the phone/chat system and an urban setting with superpowers (Wikipedia). Its visual tone is soft and romantic. *Observation:* pastel pink and lavender UI with white panels.
- **恋与深空 Love and Deepspace (Papergames/Infold, 2024).** The first major **3D** otome game, with a sci-fi city (Linkon) and first-person immersion. Its UI has touch Easter eggs such as poking, shaking and blowing (Wikipedia, Pocket Gamer interview). Its official website CSS uses neutral greys (#4A4A4A, #EDEDED), deep teal (#2B5757 and #387070), crimson (#D3321F and #962416) and translucent white overlays. That is a cooler, more cinematic palette than the pastel norm.
- **未定事件簿 Tears of Themis (miHoYo/HoYoverse, 2020).** A legal and detective setting. Its official site uses a **deep navy** (#242C44) with periwinkle blue (#5770DE, #ACBAFF) and light grey. *Observation:* an orderly, document-like UI with clean lines.
- **世界之外 Beyond the World (NetEase, 2024).** Built on "infinite-flow" story worlds with many different settings. Coverage focuses on monetisation and AI-art controversies, not UI (Jiemian, 17173). Its main lesson is a **risk**: a community notices generic or AI-made art and punishes it.

---

## 2. Colour

### Typical genre palettes
| Game | Palette character | Evidence |
|---|---|---|
| Light and Night | Ivory and warm light set against midnight indigo, with gold accents for vintage card themes | Reviews of the light/dark menu; "golden" card series |
| Mr Love | Blush pink, lavender, white | Observation |
| Love and Deepspace | Charcoal and grey, deep teal, crimson, translucent white | Official site CSS |
| Tears of Themis | Navy #242C44, periwinkle #5770DE / #ACBAFF, grey | Official site CSS |

### Proposed CampusLoop palette ("Dawn & Dusk", the recommended direction)
| Token | Hex | Use |
|---|---|---|
| `--color-bg` | `#FBF8F4` | Page background (pearl cream, the "light" side) |
| `--color-surface` | `#FFFFFF` | Cards, forms, drawers |
| `--color-surface-alt` | `#F3EEF8` | Lavender mist: section bands, selected rows, step background |
| `--color-night` | `#1E1838` | Night side: header-on-scroll option, footer, hero band, confirmation banner |
| `--color-primary` | `#4B3A8C` | Twilight violet: primary buttons, links, active step |
| `--color-primary-hover` | `#3A2C70` | Hover and pressed state |
| `--color-accent-gold` | `#C9A24B` | **Decorative only** (lines, stars, frame corners). Never use it for text on light backgrounds |
| `--color-accent-gold-text` | `#8A6A1F` | Gold text on light backgrounds (e.g. "Like New" label) |
| `--color-gold-on-night` | `#E2C27A` | Gold text and icons on night surfaces |
| `--color-rose` | `#B04A6E` | Secondary accent: sale tags, wishlist heart, "Fandom" category |
| `--color-text` | `#2A2238` | Body text |
| `--color-text-muted` | `#5E5670` | Secondary text, meta, captions |
| `--color-text-on-night` | `#F5F0FF` | Text on `--color-night` |
| `--color-text-muted-on-night` | `#C9BEE0` | Muted text on night surfaces |
| `--color-border` | `#E3DAEC` | Decorative card borders and dividers (not for controls) |
| `--color-border-strong` | `#8E7FA6` | Form input borders and control outlines (meets the 3:1 non-text minimum) |
| `--color-success` / bg | `#2E7D5B` / text `#1F5C43` on `#E3F4EC` | In stock, order placed |
| `--color-warning` / bg | `#9A6700` / text `#7A5200` on `#FDF1D6` | Only 1 left, "Fair" condition |
| `--color-error` / bg | `#B3261E` / text `#8C1D18` on `#FBE4E2` | Validation errors, sold out |

### Contrast checks (WCAG 2.x relative luminance, computed with a script)
| Foreground on background | Ratio | Result |
|---|---|---|
| Text #2A2238 on bg #FBF8F4 | **14.33:1** | AA/AAA |
| Text #2A2238 on surface #FFFFFF | 15.17:1 | AA/AAA |
| Text #2A2238 on surface-alt #F3EEF8 | 13.29:1 | AA/AAA |
| Muted #5E5670 on #FBF8F4 / #FFFFFF / #F3EEF8 | 6.52 / 6.91 / 6.05:1 | AA |
| Button text #FFFFFF on primary #4B3A8C | **9.20:1** | AA/AAA |
| #FFFFFF on primary-hover #3A2C70 | 11.84:1 | AA/AAA |
| Link #4B3A8C on #FBF8F4 / #FFFFFF | 8.69 / 9.20:1 | AA/AAA |
| Gold text #8A6A1F on #FFFFFF / #FBF8F4 | 5.05 / 4.77:1 | AA (normal text) |
| Decorative gold #C9A24B on #FFFFFF | 2.40:1 | **Fails for text**, so use it only for decoration |
| Dark text #2A2238 on gold #C9A24B (gold badge fill) | 6.32:1 | AA |
| Rose #B04A6E on #FFFFFF (also white on rose) | 5.18:1 | AA |
| #F5F0FF on night #1E1838 | 15.12:1 | AA/AAA |
| Gold #E2C27A on night #1E1838 | 9.84:1 | AA/AAA |
| Muted #C9BEE0 on night #1E1838 | 9.59:1 | AA/AAA |
| Success / warning / error on #FFFFFF | 5.00 / 4.87 / 6.54:1 | AA |
| Status text on its tinted bg (success / warning / error) | 6.90 / 6.17 / 7.51:1 | AA |
| Input border #8E7FA6 on #FFFFFF / #FBF8F4 | 3.66 / 3.46:1 | Meets 1.4.11 non-text (3:1) |
| Decorative border #E3DAEC on #FFFFFF | 1.35:1 | Decoration only; never the only edge of an input |

Rule: never use colour alone for condition, stock or errors. Always pair it with a text label or icon.

---

## 3. Typography

**What the games do.** The Chinese UIs pair a clean sans-serif for UI and dialogue with decorative display lettering for titles and logos. The Tears of Themis site falls back to Microsoft YaHei/STHeiti. Logos often use calligraphic or high-contrast serif styles. *Observation:* English versions and promos lean on elegant high-contrast serifs or thin spaced capitals for titles, with a neutral sans for body text.

**Proposal for an English site (all free on Google Fonts):**
| Role | Font | Weights | Sizes (mobile → desktop) | Notes |
|---|---|---|---|---|
| Display / H1 | **Cormorant Garamond** | 600, 700 | 32 → 48px, line-height 1.15 | Elegant high-contrast serif with the "romance novel" feel. Too thin below 20px, so use it only for headings |
| H2 / H3 | Cormorant Garamond | 600 | 24 → 32px / 20 → 24px | Use 600 or heavier for readability |
| Body / UI | **Nunito Sans** | 400, 600, 700 | 16px base (never below 14px), line-height 1.6 | Soft, round, very readable; works for forms |
| Prices / numbers | Nunito Sans 700 + `font-variant-numeric: tabular-nums` | 700 | 18 → 20px on cards, 28px on detail page | Keeps price columns aligned in the cart |
| Eyebrow / labels | Nunito Sans 700, uppercase, `letter-spacing: .12em` | 700 | 12–13px | Echoes the spaced-capital look of game menus |
| Optional flourish | **Great Vibes** (script) | 400 | ≥ 28px | At most one or two decorative words (e.g. "with love" on the confirmation page). Never for UI text |

Alternatives: Playfair Display (headings) with Lato or Inter (body). Load only the weights you use and set `font-display: swap`.

---

## 4. UI components and motifs → e-commerce translation

### Motifs observed
- **Frames:** thin metallic (gold) lines with ornamented corners, double rules, and rarity-coloured card edges.
- **Cards:** tall portrait cards with full-bleed art, a name plate at the bottom and a rarity badge in a top corner.
- **Buttons:** pill or rounded-rectangle shapes, gradient or solid fill, often with a thin inner highlight line. Secondary buttons are outline-only.
- **Glass and blur:** translucent white or dark panels over artwork (LADS site CSS uses `rgba(255,255,255,.15–.25)` overlays).
- **Light motifs:** four-point sparkles, stars, moons, lens glints and soft radial glows (Light and Night's light/night theme; "dynamic light effects" in reviews).
- **Dividers:** a hairline with a small centre diamond or star.
- **Badges:** small ribbon or tag shapes and rarity letters.
- **Phone UI:** chat bubbles, avatars and notification dots.

### Mapping to CampusLoop
| Element | Concrete spec |
|---|---|
| **Nav bar** | 64px, `--color-surface` at 85% opacity with `backdrop-filter: blur(12px)` (solid fallback). Wordmark in Cormorant 700 with a small 4-point star glyph (original SVG). Links in Nunito Sans 600. Cart icon with a violet count dot. Optional day/night accent: a 2px gradient underline from `#C9A24B` to `#4B3A8C` |
| **Product card** | White surface, 12px radius, 1px `--color-border`, shadow `0 2px 8px rgba(42,34,56,.06)`. Portrait image 4:5 with a 1px inset gold hairline (`outline: 1px solid rgba(201,162,75,.5); outline-offset: -6px`) that suggests a card frame. Condition badge top-left. Title 2 lines max, price large and bold in `--color-text` (not gold), seller school in muted text. Whole card clickable, with a visible focus ring |
| **Condition badges** ("rarity" metaphor) | Pill, 12px uppercase label and text always present. **New**: gold fill `#C9A24B` with text `#2A2238` and a ✦ icon. **Like New**: white with `#8A6A1F` text and gold border. **Good**: `#ECE6F7` bg with `#3A2C70` text. **Fair**: `#FDF1D6` bg with `#7A5200` text. Shape and label carry the meaning, so colour is not needed |
| **Stock / sold out** | Green "In stock" and amber "Only 1 left" text chips. Sold out: image desaturated plus a "Sold" ribbon in error colours, and the Add button disabled with a text reason |
| **Item detail** | Large gallery left (top on mobile), info panel right with H1, price, condition badge, a short "condition notes" list, then the primary button. Use a "Details" divider with a centre star |
| **Seller card** | Styled like a phone contact or chat card: round avatar with a soft violet ring, name, school and year, "Usually replies in…", a speech-bubble quote ("Used for one semester, no highlights") with the bubble tail in `--color-surface-alt`, and a "Message seller" outline button |
| **Cart drawer** | Slides from the right (full screen on mobile). Panel in `--color-surface`, with a header band in `--color-night` and `--color-text-on-night` and a small moon icon ("Your bag"). Line items with thumbnail, qty stepper (44px touch targets) and remove link. Sticky footer with subtotal (tabular numbers) and a full-width primary "Checkout" button |
| **Checkout steps** | 4-step indicator (Customer → Shipping → Payment → Review) drawn as **stars on a thin line**: completed = filled gold star with ✓, current = violet filled circle with number and `aria-current="step"`, upcoming = outlined. Labels always visible as text. Forms in single-column white cards on `--color-bg` with 16px inputs, visible labels, 8px radius and 1px `#8E7FA6` borders, plus a 3px violet focus ring |
| **Review step** | A summary "receipt card" with a gold double-rule frame (decorative) and plain, highly legible rows |
| **Confirmation page** | The "reward" moment, borrowed from gacha results without the gambling. A night-band hero (`#1E1838`) with a one-time sparkle burst, the heading "Order confirmed" in Cormorant and an optional Great Vibes "thank you". Order number in large tabular text with a copy button. Next-step cards (pickup, contact seller) |
| **Buttons** | Primary: violet fill, white text, 999px pill or 10px radius, 44px minimum height, optional subtle top highlight `inset 0 1px 0 rgba(255,255,255,.2)`. Secondary: white with violet 1.5px border. Ghost: text-only. Avoid gold-filled CTAs, because the 2.40:1 white-on-gold contrast fails |
| **Dividers / section titles** | Eyebrow label, Cormorant H2, and a hairline with a centred ✦ (CSS `::before`/`::after`) |
| **Footer** | `--color-night` background, muted lavender text, gold-on-night link hovers, a faint star-field (CSS radial-gradient dots at about 8% opacity), About/Contact links and a small "made by students" line |
| **Iconography** | One outline icon set at 1.5px stroke (e.g. Lucide or Phosphor). Add only two or three custom ornaments, all original SVGs: 4-point star, crescent moon, small diamond |
| **Gradients** | Hero only: `linear-gradient(135deg, #FBF8F4 0%, #F3EEF8 55%, #4B3A8C 140%)`, or a dusk band `#4B3A8C → #1E1838`. Never put body text over a strong gradient |

---

## 5. Motion and interaction

The games use heavy motion: card-flip reveals, particle bursts, parallax and full-screen transitions. A store needs motion that is **short, purposeful and cheap** (animate only `transform` and `opacity`).

| Interaction | Spec | Keep? |
|---|---|---|
| Product card hover | `translateY(-3px)`, shadow deepens, gold inner frame fades from 50% to 100% opacity. 180ms ease-out | Yes |
| Card "glint" | A diagonal light sweep (pseudo-element gradient moving across) on hover, once, 600ms | Optional, desktop only |
| Button press | `scale(.98)`, 100ms. Hover darkens to `--primary-hover` | Yes |
| Add to cart | Cart count dot pops (`scale 1 → 1.25 → 1`, 250ms) plus an `aria-live` "Added to bag" toast | Yes |
| Cart drawer | Slides in 240ms `cubic-bezier(.2,.8,.2,1)`, backdrop fades in. Trap focus; Esc closes | Yes |
| Checkout step change | Star fills with a 200ms scale and the content fades and slides 8px | Yes |
| Confirmation | One sparkle burst (6–10 CSS-animated SVG stars, <1s, no loop) | Yes, once |
| Page transitions, parallax, looping particles, autoplay video, Live2D-style idle animation | — | **No**: heavy and distracting, and they hurt performance on student phones |

```css
@media (prefers-reduced-motion: reduce) {
  *, *::before, *::after { animation-duration: .01ms !important; animation-iteration-count: 1 !important;
    transition-duration: .01ms !important; scroll-behavior: auto !important; }
  .sparkle, .glint { display: none; }
}
```
Never convey information through motion alone. Every animated state change also has a text or ARIA equivalent.

---

## 6. Layout: a store first, otome second

- **Hierarchy per card:** image → title → **price (largest text)** → condition → seller. Ornament stays at the edges (frame, corner badge) and never between the price and the button.
- **Ornament budget:** about one decorative motif per viewport section. Body areas, forms and the cart stay plain white with generous spacing. The "otome" feeling lives in the hero, section titles, badges, footer and confirmation page.
- **Mobile-first grid:** 2-column product grid at 360–599px (12px gap), 3 at ≥600px, 4 at ≥1024px. Max content width 1200px. Base spacing scale 4/8/12/16/24/32/48.
- **Sticky actions:** on mobile item detail, use a sticky bottom bar with price and "Add to bag". In checkout, show a sticky total plus "Continue".
- **Forms:** single column, labels above fields, 16px inputs (prevents iOS zoom), `autocomplete` attributes, inline errors in error colour with an icon and text, and the error summary at the top on submit.
- **Touch targets** ≥ 44×44px. Focus ring `outline: 3px solid #4B3A8C; outline-offset: 2px` (on night surfaces use `#E2C27A`).
- **Search** stays prominent in the header on desktop and opens full-width under the header on mobile.
- **Images:** consistent aspect ratio (4:5) with `object-fit: cover`, lazy-loaded, with a lavender `#F3EEF8` placeholder.

---

## 7. What to avoid

**Legal and originality**
- Do not use any game's characters, illustrations, CGs, 3D renders, screenshots, logos, UI sprites, fonts extracted from the games, music or names (光与夜之恋, Light and Night, Love and Deepspace, Mr Love, Tears of Themis, 世界之外, character names) anywhere on the site, in assets or in product listings. Fandom merch listings should use generic, photographed items only.
- Do not recreate a specific screen layout one-to-one (e.g. the Light and Night split main menu). Use the **idea** of day/night duality, not its composition.
- All ornaments (stars, moons, frames) are drawn from scratch as simple SVG or CSS. Fonts come from Google Fonts under the OFL.
- Avoid gacha mechanics such as randomised rewards and "pull" language. They do not fit a marketplace, and the monetisation of 世界之外 drew public backlash.

**Usability risks**
- **Ornament overload:** critics already call genre home screens crowded (17173). Keep price, stock and the button visually dominant.
- **Low contrast:** pastel-on-white and gold-on-white text fail AA (gold #C9A24B on white is 2.40:1). Muted lavender borders are too faint to mark inputs.
- **Thin display serifs at small sizes:** Cormorant below 20px becomes illegible.
- **Text over images or gradients:** add a solid scrim or keep text off imagery.
- **Heavy animation and effects:** particles, blur on many layers and large background videos drain battery. `backdrop-filter` only on the nav bar.
- **Gendered or exclusionary tone:** CampusLoop serves all students. Keep the romance aesthetic as *elegance and warmth*, not pink-only or "for girls" copy.

---

## 8. Three style directions

### A. "Dawn & Dusk" (recommended)
*Inspired by the light/night duality.* Pearl-cream daylight pages with midnight-violet "night" bands (header accent, cart header, footer, confirmation hero).
- **Palette:** bg `#FBF8F4`, surface `#FFFFFF`, primary `#4B3A8C`, night `#1E1838`, gold `#C9A24B` (decor) / `#8A6A1F` (text), rose `#B04A6E`, text `#2A2238` (full table in section 2).
- **Fonts:** Cormorant Garamond 600/700 + Nunito Sans 400/600/700.
- **Signature details:** (1) inset gold hairline frames on product cards. (2) Star-shaped checkout steps that fill in gold. (3) Night-band footer with a faint star field. (4) A one-time sparkle burst on the confirmation page.

### B. "Rose Letter"
*Soft romantic stationery, closer to the pastel Mr Love mood.*
- **Palette:** bg `#FFF7F4`, surface `#FFFFFF`, primary `#9E3F60` (white text 6.30:1), blush tint `#F9E3EA`, lavender `#ECE6F7`, text `#3D2B33` (12.48:1 on bg). Note: the lighter rose `#C0577A` gives only 4.30:1 with white text, so use it for large text or decoration only.
- **Fonts:** Playfair Display 600 + Nunito 400/700.
- **Signature details:** envelope- and wax-seal-style confirmation card, ribbon-shaped condition tags, chat-bubble seller card, scalloped section dividers.
- **Risk:** reads as narrowly "girly" for a general campus audience. Pink-heavy surfaces tire the eye.

### C. "Starlit Archive"
*A cool, cinematic night theme, nodding to the navy and teal of Tears of Themis and Love and Deepspace.*
- **Palette:** bg `#141B33` (dark mode), text `#E8EEFF` (14.67:1), muted `#B8C3E6` (9.71:1), primary button `#3F5BD8` with white text (5.68:1), or periwinkle `#9FB4FF` with dark text (8.46:1), gold `#E6C98A` (10.60:1).
- **Fonts:** Cinzel 600 for short headings (capitals only) + Inter 400/600.
- **Signature details:** glass panels over a star field, "case file" item-detail tabs, constellation-line checkout steps, glowing focus rings.
- **Risk:** full dark mode makes product photos and long forms harder to scan. It is heavier on blur and effects.

### Recommendation: A, "Dawn & Dusk"
1. **It captures the most distinctive idea** of the reference game, Light and Night's light/night duality, as an original colour concept rather than a copied asset.
2. **It is the most usable for a store.** Light, neutral surfaces keep product photos true to colour and forms readable. Dark is reserved for framing moments.
3. **It is accessible by construction.** Every text pairing in section 2 passes AA (most pass AAA), and gold is restricted to decoration.
4. **It is gender-neutral and elegant.** Violet, cream and gold feel "romantic-premium" without being pink-only, which fits a mixed student audience.
5. **It is cheap to build.** Everything is CSS tokens, two Google Fonts, three small SVGs and CSS transitions, with no images required for the theme.

Suggested CSS tokens starter:
```css
:root{
  --color-bg:#FBF8F4; --color-surface:#FFFFFF; --color-surface-alt:#F3EEF8; --color-night:#1E1838;
  --color-primary:#4B3A8C; --color-primary-hover:#3A2C70; --color-gold:#C9A24B; --color-gold-text:#8A6A1F;
  --color-gold-on-night:#E2C27A; --color-rose:#B04A6E; --color-text:#2A2238; --color-text-muted:#5E5670;
  --color-text-on-night:#F5F0FF; --color-border:#E3DAEC; --color-border-strong:#8E7FA6;
  --color-success:#2E7D5B; --color-warning:#9A6700; --color-error:#B3261E;
  --font-display:"Cormorant Garamond",Georgia,serif; --font-body:"Nunito Sans",system-ui,sans-serif;
  --radius-sm:8px; --radius-md:12px; --radius-pill:999px;
  --shadow-card:0 2px 8px rgba(42,34,56,.06); --shadow-hover:0 8px 24px rgba(42,34,56,.12);
}
```

---

## 9. Sources

Used (accessed December 2026):
- Xiaomi Game Center review of Light and Night (art, light/night choices, phone UI, colour-coded attributes): https://game.xiaomi.com/viewpoint/1270322523_1617873184598_9
- 17173, critical review of Light and Night, 2025 (crowded UI, dated art criticism): https://news.17173.com/z/gyyzl/content/07282025/171009317.shtml
- Tencent News, 2025 article on Light and Night card themes (golden vintage, film-inspired cards): https://news.qq.com/rain/a/20251022A05LSQ00
- Gaming on Phone, Light and Night SEA launch (setting, fashion-designer heroine, phone interactions): https://gamingonphone.com/news/light-and-night-finally-arrives-in-sea-bringing-an-immersive-romance-experience-to-mobile/
- otome.com, Light and Night market analysis (female-gaze design, dynamic CGs, outfits): https://otome.com/2025/03/07/light-and-night-market-analysis/
- Wikipedia, Love and Deepspace: https://en.wikipedia.org/wiki/Love_and_Deepspace
- Wikipedia, Mr Love: Queen's Choice (phone system, card rarity tiers): https://en.wikipedia.org/wiki/Mr_Love:_Queen%27s_Choice
- Pocket Gamer, Love and Deepspace developer interview (interface design and touch Easter eggs): https://www.pocketgamer.com/love-and-deepspace/developer-interview
- Pocket Gamer, Love and Deepspace review: https://www.pocketgamer.com/love-and-deepspace/review
- Love and Deepspace official site and stylesheet (colour sampling): https://www.loveanddeepspace.com/ , https://www.loveanddeepspace.com/assets/index-B_f2Ggms.css
- Tears of Themis official site (colour and font sampling from inline styles): https://tot.hoyoverse.com/en-us/
- R Game Lounge, essay on Love and Deepspace and otome games (2D vs 3D context): https://rgamelounge.substack.com/p/0af
- Xiaomi Game Center and 17173 / Jiemian on 世界之外 (reception, AI-art controversy): https://game.xiaomi.com/viewpoint/1520975985_1706152659861_100 , https://www.jiemian.com/article/10723923.html
- daisyUI trend pages (general Art Deco / gold-accent UI conventions): https://trends.daisyui.com/trend/art-deco/ , https://trends.daisyui.com/trend/whimsigothic/
- Contrast ratios: computed locally with the WCAG 2.x relative-luminance formula (https://www.w3.org/TR/WCAG21/#dfn-contrast-ratio)

Could not access or not useful:
- The official Light and Night website (no reachable qq.com URL found) and Mr Love/Papergames official sites (no response).
- Utrecht University thesis on Light and Night (HTTP 403).
- 36Kr industry article (blocked by a bot check).
- No published, detailed UI/UX teardown of any of these games was found. Statements marked *observation* (pastel Mr Love UI, Tears of Themis document-like layout, gold-frame rarity cards, spaced-capital English titles) are general genre observations, not cited facts.
