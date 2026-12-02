# Design — 锐聘

Locked design system for the Spring Boot + Thymeleaf recruitment app. Future
Hallmark runs read this file first; pages defer to it. Amend intentionally.

## System

- Genre · modern-minimal with editorial restraint
- Product voice · modern, professional, trustworthy, clear
- Theme · custom (vibe: "campus recruitment workbench")
- Axes · warm paper / system sans / teal-blue accent

锐聘 is not a generic SaaS landing page. It should feel like a reliable campus
recruitment workspace: useful, calm, moderately dense, and comfortable for
students, recruiters, and administrators to use repeatedly.

## Macrostructure Family

- Marketing pages · Index + Search Feed
  Homepage and job browsing pages prioritize search, real positions, categories,
  and navigation. Avoid oversized hero sections and decorative proof bars.

- User pages · Workbench
  Left navigation + central task area. Add a right assistant panel only for
  resume completion, save state, or next-step guidance.

- Enterprise pages · Operations Table
  Left navigation + central tables, filters, and batch actions. Keep information
  dense and scannable.

- Admin pages · Console
  Fixed left navigation + breadcrumb/top utility row + central management area.
  Tables, status tags, and actions carry the interface.

- Detail pages · Detail Sheet
  Job and company detail pages use a readable content column with a clear action
  area. Sticky actions are allowed only when they do not cover content.

## Theme

```css
:root {
  --color-paper:      oklch(98% 0.012 92);
  --color-paper-2:    oklch(95% 0.018 96);
  --color-surface:    oklch(100% 0 0);
  --color-surface-2:  oklch(97% 0.012 220);

  --color-ink:        oklch(22% 0.035 250);
  --color-ink-2:      oklch(43% 0.035 245);
  --color-muted:      oklch(58% 0.026 245);
  --color-rule:       oklch(88% 0.018 238);

  --color-accent:     oklch(45% 0.105 218);
  --color-accent-2:   oklch(62% 0.13 178);
  --color-accent-ink: oklch(99% 0 0);
  --color-focus:      oklch(62% 0.13 178);

  --color-warning:    oklch(72% 0.13 72);
  --color-danger:     oklch(58% 0.17 28);
  --color-success:    oklch(58% 0.12 158);
}
```

Accent usage stays under 5% of a viewport. Use it for primary actions, active
navigation, progress, focus rings, and key status markers.

## Typography

- Display · `"Microsoft YaHei", "Segoe UI", system-ui, sans-serif`, weight 700,
  style normal
- Body · `"Microsoft YaHei", "Segoe UI", system-ui, sans-serif`, weight 400
- Mono · `ui-monospace, SFMono-Regular, Consolas, monospace`
- Display tracking · 0
- Heading rule · no italic headings, no oversized marketing type
- Type scale · `--text-display = clamp(2rem, 4vw, 3rem)`

## Spacing

Use a 4-point scale only. Pages use named tokens, never page-local raw spacing.

```css
:root {
  --space-3xs: 0.25rem;
  --space-2xs: 0.5rem;
  --space-xs:  0.75rem;
  --space-sm:  1rem;
  --space-md:  1.5rem;
  --space-lg:  2rem;
  --space-xl:  3rem;
  --space-2xl: 4rem;

  --text-xs: 0.75rem;
  --text-sm: 0.8125rem;
  --text-md: 0.9375rem;
  --text-lg: 1.125rem;
  --text-xl: 1.375rem;
  --text-2xl: 1.75rem;
  --text-display: clamp(2rem, 4vw, 3rem);
}
```

## Layout Rules

- Desktop default · left navigation + central content.
- Right assistant panels are optional and must earn their space.
- Public pages must show search or real content in the first viewport.
- Forms prioritize progress, required fields, save state, and submit action.
- Tables prioritize filtering, scanning, row actions, and status clarity.
- Avoid large empty hero sections, centered generic headings, and decorative
  card stacks.

## Components

### Navigation

- Left nav width · 232-248px on desktop.
- Active item · subtle filled background plus left rule.
- Groups · Public, 求职者, 企业, 系统管理.
- Mobile · collapse into a drawer or top nav; no horizontal page overflow.

### Buttons

```css
:root {
  --radius-button: 8px;
  --radius-input: 8px;
  --radius-card: 12px;
  --radius-panel: 16px;
  --radius-pill: 999px;
}
```

- Primary · filled `--color-accent`, `--color-accent-ink` text.
- Submit/success · may use `--color-accent-2`.
- Secondary · surface background, rule border, ink text.
- Danger · outline by default; filled only for confirmed destructive actions.
- Minimum tap target · 44px.
- Disabled/loading states preserve layout width.

### Forms

- Labels are always visible.
- Required state uses text plus symbol, not color alone.
- Error appears under the field and in a summary only when useful.
- Focus ring is instant, 2px, `--color-focus`.
- Captcha image has fixed width and height.
- Password visibility control must not resize the row.

### Cards

- Cards group tasks or repeated records; do not wrap every section in a card.
- Radius · 12px.
- Prefer borders and surface contrast over heavy shadows.
- No glass blur on app/admin pages.

### Tables

- Filters sit above tables in a compact toolbar.
- Row hover changes background only.
- Actions group at row end.
- At <= 767px, dense tables become record cards.

### Status Feedback

- Success · quiet inline confirmation.
- Error · close to source; global only for page-level failure.
- Warning · amber tag.
- Info · blue-grey tag.
- Avoid celebratory toasts.

## Motion Stance

- Motion · restrained.
- Animate only opacity and transform.
- No cursor particles, no infinite glow, no rotating search borders.
- Reduced motion · opacity-only, <= 150ms.

```css
:root {
  --ease-out: cubic-bezier(0.16, 1, 0.3, 1);
  --ease-in: cubic-bezier(0.7, 0, 0.84, 0);
  --ease-in-out: cubic-bezier(0.65, 0, 0.35, 1);

  --dur-fast: 160ms;
  --dur-base: 220ms;
  --dur-slow: 320ms;
}
```

## Responsive Rules

- Validate at 320px, 375px, 414px, 768px, and desktop.
- `html, body { overflow-x: clip; }`
- Use `minmax(0, 1fr)` in grids.
- Buttons and nav items must not wrap into two-line labels.
- Long headings use `overflow-wrap: anywhere`.
- Sticky sidebars become normal blocks below 1024px.
- Fixed save bars must add bottom padding to the content.
- Captcha rows remain usable at 320px.

## Page Type Assignments

- `/` homepage · Index + Search Feed
- `/jobs` · Search Results Workbench
- job detail · Detail Sheet
- company detail · Detail Sheet
- register/login · Compact Auth / Auth Workbench
- resume editor · Form Workbench + progress aside
- applications · Status List
- password · Account Form
- enterprise company info · Profile Maintenance
- enterprise job/apply pages · Operations Table
- admin login · Compact Auth
- admin dashboard/home · Console Overview
- admin list pages · Operations Table
- admin forms/profile · Account Form

## Per-page Allowances

- Public pages may use one restrained brand band or real image treatment.
- App and admin pages use no decorative enrichment.
- Detail pages may use one sticky action area if it does not cover content.
- No page may introduce a second accent hue or local theme.

## What Pages Must Share

- Wordmark treatment
- Left-navigation structure
- Font stack
- Color tokens
- Button voice
- Form states
- Alert states
- Card radius
- Table density
- Responsive breakpoints

## What Pages May Differ

- Public pages can be more open.
- Admin pages can be denser.
- Resume pages can use progress asides.
- Detail pages can use a narrower reading column.
- Enterprise pages can expose tenant/company context.

## Migration Notes

1. Replace the current black-purple glass theme with the paper / ink / teal
   system.
2. Remove Aurora, particle, MagicBento, and rotating search-border effects.
3. Collapse duplicate CSS into token-driven portal/admin styles.
4. Move inline styles out of Thymeleaf templates.
5. Convert login entry points into the shared navigation/account pattern.
6. Fix Thymeleaf boolean expressions to be null-safe.
7. Add shared states for hover, focus-visible, disabled, loading, error, and
   success.

## Reference DNA Amendment

This amendment folds the studied reference image into the existing system. It
does not replace the routing, layout, Thymeleaf, or business constraints above.
The source DNA is palette, surface hierarchy, component rhythm, and interaction
discipline only.

### Brand Color Tokens

The homepage should move further toward a cool, low-saturation recruitment
workspace. Deep teal and emerald are the only chromatic anchors. Yellow-green is
a derived highlight and must stay below 3% of any viewport.

```css
:root {
  --color-page: oklch(95.5% 0.025 195);
  --color-surface: oklch(98% 0.008 190);
  --color-surface-muted: oklch(92.5% 0.030 190);
  --color-sidebar: oklch(96.5% 0.018 185);

  --color-text-primary: oklch(20% 0.035 220);
  --color-text-secondary: oklch(38% 0.030 215);
  --color-text-muted: oklch(49% 0.026 215);
  --color-border: oklch(82% 0.025 205);

  --color-brand-surface: oklch(31% 0.095 205);
  --color-brand-surface-deep: oklch(24% 0.085 205);
  --color-primary: oklch(58% 0.150 160);
  --color-primary-hover: oklch(52% 0.155 160);
  --color-primary-active: oklch(45% 0.145 160);
  --color-highlight: oklch(84% 0.155 125);
  --color-focus: oklch(62% 0.145 170);
}
```

- `--color-page` replaces large black or purple page fields.
- `--color-brand-surface` is for controlled brand panels, not full-page
  backgrounds.
- `--color-primary` is for search, login, registration, and primary actions.
- `--color-highlight` is for small hot-search, selected, or status accents only.
- Do not use pure black or pure white for large opposing surfaces.

### Homepage Surface Hierarchy

- Page canvas: cool pale blue-green or blue-grey.
- Main content: near-white surface with visible borders, carrying search,
  categories, job lists, and business information.
- Left navigation: light sidebar surface, no internal scrollbar, no full login
  form.
- Optional right panel: deep teal brand surface only when it contains useful
  actions or guidance.
- Area ratio target: 65-75% main content, 12-18% brand/assistant surface, less
  than 6% primary interaction color, less than 3% yellow-green highlight.
- Prefer section flow, dividers, compact lists, and fixed-height rows over
  stacked oversized cards.

### Hallmark Advanced Components Allowed

- Light side rail / left navigation with a restrained active left rule.
- Compact search workbench with a strong input and one primary submit button.
- Horizontal information bands for real job categories, application guidance, or
  hot-search groups.
- Dense link lists with clear row dividers for job/category navigation.
- Compact account entry panel with login/register links, not embedded forms.
- Quiet status strip for real dynamic counts such as available jobs and verified
  companies.
- Optional deep-teal assistant panel for authenticated next steps, resume
  completion, or enterprise/admin entry.

### Microinteraction Rules

- Use at most three motion primitives on the homepage.
- Allowed primitives: button press, input focus, one-shot page-load reveal for
  the primary search area.
- Hover changes background, border, or text color; it must not move layout.
- Focus-visible appears instantly with a 2px ring using `--color-focus`.
- Buttons may use `translateY(1px)` on active press only.
- Search and form loading states preserve width and height.
- Reduced motion collapses spatial movement to opacity-only transitions of
  150ms or less.
- Never use `transition: all`; list the animated properties explicitly.
- Never animate width, height, padding, margin, top, left, scroll position, or
  container size.
- Success can be silent when the result is visible; errors must appear near the
  source and remain readable.

### Do Not Copy From The Reference

- Productivity metrics, work-efficiency copy, schedule metaphors, or work-hour
  cards.
- Employee avatar, personal profile panel, city name, city illustration, or
  watermark.
- Donut/ring statistics chart unless backed by a real product need and real
  data.
- The original right-panel proportion; Q-ITOffer's main search and job content
  must stay dominant.
- The exact text, city artwork, chart composition, and productivity dashboard
  rhythm.
- Large decorative gradients, fake KPI panels, fake activity timelines, or
  fabricated recruitment statistics.

### Homepage Restraint Limits

- One primary search module per first viewport.
- One compact data summary row for real dynamic counts.
- One left navigation system; do not duplicate the same destinations in top nav
  and left nav.
- One optional right-side emphasis panel on desktop; remove or stack it on
  smaller screens.
- No more than one deep-teal brand surface in the first viewport.
- No more than two horizontal accent bands visible at once.
- Ordinary navigation items, buttons, and category links should not all become
  pills.
- Card radius remains 8-12px for normal content; 999px is reserved for true
  chips or small status tags.
- Empty states must use real explanatory text, not decorative dashboard widgets.

## Full-site UI System

This section is the all-page contract. Homepage patterns are the brand baseline,
but pages must choose structures according to their business task instead of
copying the homepage layout.

### Canonical Tokens

All new UI CSS should consume these tokens by name. Existing `--home-*`,
`--blue`, `--navy`, and page-local values should be migrated into these names.

```css
:root {
  --color-page: oklch(95.5% 0.025 195);
  --color-surface: oklch(98% 0.008 190);
  --color-surface-muted: oklch(92.5% 0.030 190);
  --color-sidebar: oklch(96.5% 0.018 185);

  --color-brand-deep: oklch(31% 0.095 205);
  --color-brand-deeper: oklch(24% 0.085 205);
  --color-primary: oklch(58% 0.150 160);
  --color-primary-hover: oklch(52% 0.155 160);
  --color-primary-active: oklch(45% 0.145 160);
  --color-highlight: oklch(84% 0.155 125);

  --color-text-primary: oklch(20% 0.035 220);
  --color-text-secondary: oklch(38% 0.030 215);
  --color-text-muted: oklch(49% 0.026 215);
  --color-border: oklch(82% 0.025 205);
  --color-focus: oklch(62% 0.145 170);

  --color-success: oklch(55% 0.135 155);
  --color-warning: oklch(74% 0.135 85);
  --color-danger: oklch(55% 0.170 28);
  --color-info: oklch(52% 0.090 220);

  --font-display: "Microsoft YaHei", "Segoe UI", system-ui, sans-serif;
  --font-body: "Microsoft YaHei", "Segoe UI", system-ui, sans-serif;
  --font-mono: ui-monospace, SFMono-Regular, Consolas, monospace;

  --text-xs: 0.75rem;
  --text-sm: 0.8125rem;
  --text-md: 0.9375rem;
  --text-lg: 1.125rem;
  --text-xl: 1.375rem;
  --text-2xl: 1.75rem;
  --text-display: clamp(2rem, 4vw, 3rem);

  --space-3xs: 0.25rem;
  --space-2xs: 0.5rem;
  --space-xs: 0.75rem;
  --space-sm: 1rem;
  --space-md: 1.5rem;
  --space-lg: 2rem;
  --space-xl: 3rem;
  --space-2xl: 4rem;

  --radius-control: 8px;
  --radius-card: 12px;
  --radius-panel: 16px;
  --radius-pill: 999px;

  --shadow-none: none;
  --shadow-subtle: 0 8px 24px oklch(24% 0.04 220 / 0.08);

  --ease-out: cubic-bezier(0.16, 1, 0.3, 1);
  --ease-in: cubic-bezier(0.7, 0, 0.84, 0);
  --ease-in-out: cubic-bezier(0.65, 0, 0.35, 1);
  --dur-fast: 140ms;
  --dur-base: 180ms;
  --dur-slow: 260ms;
}
```

### Typography

- Display and headings use `--font-display`, weight 600-700, normal style.
- Body text uses `--font-body`, weight 400-500.
- Numeric summaries use `font-variant-numeric: tabular-nums`.
- No italic headings and no decorative uppercase English labels unless the text
  is a real system label.
- Body copy must pass 4.5:1 contrast; large headings must pass 3:1.

### Spacing

- Use the 4-point scale only.
- Page shells use `--space-md` to `--space-xl`.
- Dense tables and toolbars use `--space-2xs` to `--space-sm`.
- Do not introduce one-off `17px`, `23px`, or page-local spacing unless matching
  an existing fixed asset dimension.

### Radius, Borders, Shadows

- Inputs and buttons: `--radius-control`.
- Cards and repeated records: `--radius-card`.
- Large panels and auth shells: `--radius-panel`.
- Pills only for real chips, tags, and compact status states.
- Prefer 1px `--color-border` over shadows.
- Use `--shadow-subtle` only for floating overlays, dropdowns, and modal panels.
- No glass blur on public content, app pages, enterprise pages, or admin pages.

### Buttons

- Primary: filled `--color-primary`, hover `--color-primary-hover`, active
  `--color-primary-active`, readable text.
- Secondary: `--color-surface`, `--color-border`, `--color-text-primary`.
- Text button: no box, typographic underline or arrow.
- Danger: outline by default; filled only after explicit destructive intent.
- Disabled: opacity plus cursor and explanation when necessary.
- Loading: preserve width and height; replace label inline.
- Minimum target: 44px.

### Form Controls

- Labels are always visible; placeholders are examples, not labels.
- Inputs, selects, and textareas share height, border width, radius, and focus
  behavior.
- Focus ring appears instantly with `--color-focus`.
- Border width never changes between default, hover, focus, error, and disabled.
- Error uses color plus text; never color alone.
- Captcha images and refresh buttons require fixed width/height.
- Password visibility controls must reserve a fixed slot.

### Navigation

- Public pages use brand topbar plus optional left navigation when it improves
  browsing.
- User, enterprise, and admin pages use left navigation plus central content.
- Admin pages keep sidebar + top utility row, but colors and states must consume
  shared tokens.
- Active state uses a restrained left rule or subtle filled background.
- Avoid duplicate top and side nav with identical responsibility.
- No sidebar should create an accidental double-scroll unless it is a deliberate
  compact index list.

### Tables And Lists

- Admin and enterprise pages use Operations Table.
- Filters sit above tables in a compact toolbar.
- Row hover changes background only.
- Actions sit at row end and use shared button styles.
- Empty rows use shared empty state copy and spacing.
- Pagination uses shared compact controls.
- At small widths, dense tables become record cards or scroll within an
  explicitly labelled table region.

### Status Tags

- Success: `--color-success`, quiet inline confirmation.
- Warning: `--color-warning`, for pending or caution states.
- Danger: `--color-danger`, for failed or destructive states.
- Info: `--color-info`, for neutral metadata.
- Status must not rely on color alone; pair with text or an icon when important.

### Empty, Error, Loading

- Empty state: one-line reason plus one recovery action.
- Error state: close to source; global only for page-level failure.
- Success state: silent if the result is visible; no celebratory toasts.
- Loading state: skeleton for predictable lists/tables, inline loading for
  buttons and short actions.

### Responsive Breakpoints

- Required review widths: 320px, 375px, 414px, 768px, 1366px, 1440px, desktop.
- `html, body` should use `width: 100%` and `overflow-x: clip`.
- Use `minmax(0, 1fr)` in grids.
- Sticky sidebars become normal blocks below 1024px.
- Two-column forms collapse below 768px.
- Touch targets stay at least 44px.

### Microinteractions

- Default motion stance: restrained.
- Animate only `transform`, `opacity`, `background-color`, `border-color`,
  `color`, and `box-shadow`.
- Never use `transition: all`.
- No cursor followers, infinite gradient animation, universal card scale, or
  scroll-triggered reveals across every section.
- Focus rings do not animate.
- Page-level motion is limited to one purposeful entrance when it clarifies
  hierarchy.
- Respect `prefers-reduced-motion: reduce`.

### Hallmark Components

- Public homepage: H2 Split Diptych, H9 Custom Illustration Centerpiece, T4
  Numbered Stat Strip, Index-style Category List.
- Search/list pages: Search Results Workbench, dense filters, compact result
  cards.
- Detail pages: Detail Sheet with a clear action area.
- Auth pages: Compact Auth or Auth Workbench.
- Resume pages: Form Workbench with progress aside.
- Applicant status pages: Status List.
- Enterprise pages: Operations Table and Profile Maintenance.
- Admin pages: Console Overview, Operations Table, Account Form.
- Use at most four Hallmark component patterns per page.

### Prohibited AI-template Design

- Pure black full-page backgrounds.
- Purple-blue or purple-cyan gradient themes.
- Glassmorphism as a default surface.
- Bento Grid card piles for ordinary business pages.
- Huge centered hero headings on operational pages.
- Fake metrics, fake companies, fake success rates, fake logos.
- Decorative uppercase English section labels.
- Over-rounded pills on every link, nav item, and button.
- Low-contrast placeholder or helper text.
- Inline style patches for shared controls.
- Multiple unrelated color systems in the same page.

## Exports

`tokens.css` should become the source of truth after implementation begins.

```css
:root {
  --color-paper:      oklch(98% 0.012 92);
  --color-paper-2:    oklch(95% 0.018 96);
  --color-surface:    oklch(100% 0 0);
  --color-surface-2:  oklch(97% 0.012 220);
  --color-ink:        oklch(22% 0.035 250);
  --color-ink-2:      oklch(43% 0.035 245);
  --color-muted:      oklch(58% 0.026 245);
  --color-rule:       oklch(88% 0.018 238);
  --color-accent:     oklch(45% 0.105 218);
  --color-accent-2:   oklch(62% 0.13 178);
  --color-accent-ink: oklch(99% 0 0);
  --color-focus:      oklch(62% 0.13 178);
  --color-warning:    oklch(72% 0.13 72);
  --color-danger:     oklch(58% 0.17 28);
  --color-success:    oklch(58% 0.12 158);

  --font-display: "Microsoft YaHei", "Segoe UI", system-ui, sans-serif;
  --font-body: "Microsoft YaHei", "Segoe UI", system-ui, sans-serif;
  --font-mono: ui-monospace, SFMono-Regular, Consolas, monospace;

  --space-3xs: 0.25rem;
  --space-2xs: 0.5rem;
  --space-xs: 0.75rem;
  --space-sm: 1rem;
  --space-md: 1.5rem;
  --space-lg: 2rem;
  --space-xl: 3rem;
  --space-2xl: 4rem;

  --text-xs: 0.75rem;
  --text-sm: 0.8125rem;
  --text-md: 0.9375rem;
  --text-lg: 1.125rem;
  --text-xl: 1.375rem;
  --text-2xl: 1.75rem;
  --text-display: clamp(2rem, 4vw, 3rem);

  --ease-out: cubic-bezier(0.16, 1, 0.3, 1);
  --ease-in: cubic-bezier(0.7, 0, 0.84, 0);
  --ease-in-out: cubic-bezier(0.65, 0, 0.35, 1);

  --dur-fast: 160ms;
  --dur-base: 220ms;
  --dur-slow: 320ms;

  --radius-button: 8px;
  --radius-input: 8px;
  --radius-card: 12px;
  --radius-panel: 16px;
  --radius-pill: 999px;
}
```
