# Figma AI Design Brief — Sky Diver

---

## 1. Art Style & Color Palette

Sky Diver uses a **layered atmospheric realism** style — clean vector silhouettes with soft painterly gradients, giving the feel of a stylized travel poster in motion. Each of the three zones has its own dominant palette, but they share a unified visual language of bold shapes, depth-of-field blur on distant elements, and neon-tinged atmospheric glow. The overall mood shifts from serene and airy (Clouds) to electric and threatening (Storm) to deep and ominous (Underground). Fonts feel sporty and kinetic — bold condensed letterforms with slight italics to suggest speed and freefall.

**Primary palette:**
- `#B3E5FC` — sky blue (Clouds zone base)
- `#1A1A3E` — deep navy (Storm/Underground base)
- `#F4A261` — warm amber (coin/reward accent)
- `#E63946` — danger red (hazard/collision flash)

**Accent:**
- `#00E5FF` — electric cyan (Storm lightning, UI glow)
- `#A8FF78` — lime green (Underground bioluminescence)

**Font mood:** Bold condensed sans-serif (e.g. Orbitron or Stormfaze). Headers in uppercase, slight letter-spacing, drop-shadow or outer glow for legibility over busy backgrounds.

---

## 2. App Icon — icon_512.png (512×512px)

**Background:** Deep radial gradient from `#1A1A3E` at the center expanding outward to `#0D0D2B` at the edges, suggesting infinite sky depth.

**Central symbol:** A stylized skydiver silhouette in spread-eagle freefall pose, viewed from slightly above-front. The figure wears a vivid orange-and-white jumpsuit with a streaking motion trail dissolving upward. A glowing parachute-pack detail sits on the diver's back as a small accent shape.

**Glow/shadow:** Concentric soft cyan halo (`#00E5FF`, 40% opacity) radiates from behind the figure, creating a speed-burst atmosphere. A warm amber light source from below casts a subtle upward rim light on the diver's underside. Long vertical speed lines in white (5% opacity) streak vertically across the full canvas, reinforcing freefall velocity.

**Mood:** Thrilling, high-altitude, slightly dangerous — the feeling of terminal velocity with style.

---

## 3. UI Screens (480×854 portrait)

---

### MainMenuScreen

**A) BACKGROUND IMAGE**
Full-sky vertical panorama: upper third is a bright daytime sky in `#B3E5FC` fading to pure white at the very top, populated with soft volumetric cumulus clouds layered at three depths (large near, medium mid, small distant). The lower two-thirds transitions through increasingly deep blues toward `#1A2A4A`, hinting at the zones below. A silhouetted skydiver figure falls dead-center in mid-canvas, tiny against the vast sky, with a white contrail streaking upward from them. No text. A blank decorative banner frame — wide pill-shaped, bordered with a 3px amber stroke, interior completely empty — floats in the upper-center region at approximately Y=180–280px. A second narrower empty rectangular frame with rounded corners and a faint cyan inner glow sits at approximately Y=680–740px for a score/tagline area.

**B) BUTTON LAYOUT**
```
TITLE LABEL "SKY DIVER"  | top-Y=120px | x=centered | size=340x80
PLAY                      | top-Y=320px | x=centered | size=280x64
LEADERBOARD               | top-Y=410px | x=centered | size=280x56
POWER-UPS                 | top-Y=484px | x=centered | size=280x56
SETTINGS                  | top-Y=558px | x=centered | size=280x56
HIGH SCORE label          | top-Y=692px | x=centered | size=240x40
```

---

### ZoneInfoScreen

**A) BACKGROUND IMAGE**
Full-bleed cinematic zone reveal card. Background is a deep radial vignette in the zone's dominant color (artist should render three variants: Clouds = `#B3E5FC` to `#6AB8D4`, Storm = `#1A1A3E` to `#2D0050` with crackling edge lightning bolts, Underground = `#0D1F0D` to `#001A00` with faint bioluminescent root patterns). Large decorative empty card frame centered on canvas — thick rounded rectangle outline, gradient-stroked border (amber top → cyan bottom), interior blank, occupying roughly 60px margins from all sides. Atmospheric particle effects (cloud wisps, electric sparks, or glowing spores depending on zone) drift behind the card frame. No text anywhere.

**B) BUTTON LAYOUT**
```
ZONE NUMBER label "ZONE 1"  | top-Y=200px | x=centered | size=200x48
ZONE NAME label "CLOUDS"    | top-Y=262px | x=centered | size=320x72
ZONE DESCRIPTION label      | top-Y=360px | x=centered | size=360x80
CONTINUE                    | top-Y=620px | x=centered | size=280x64
```

---

### CloudZoneScreen

**A) BACKGROUND IMAGE**
Bright, airy gameplay backdrop. Sky gradient: `#E8F4FD` at very top transitioning to `#6AAFE6` at bottom. Three parallax cloud layers: foreground wisps in pure white at 90% opacity (large, slightly blurred), mid-layer in `#D0EAFB` (medium puffs), background in `#B3E5FC` (tiny distant formations). Diagonal soft sunbeams in cream-white (8% opacity) sweep from upper-left. Atmospheric haze thickens toward the bottom edge. No platforms, no diver, no UI. A narrow empty HUD bar frame at the very top (Y=0–60px) with a faint white inner glow border — blank inside.

**B) BUTTON LAYOUT**
```
DISTANCE label              | top-Y=12px  | x=centered        | size=160x36
SCORE VALUE label           | top-Y=48px  | x=centered        | size=200x32
PAUSE                       | top-Y=12px  | x=right@16px      | size=48x48
POWER-UP SLOT 1             | top-Y=760px | x=left@20px       | size=72x72
POWER-UP SLOT 2             | top-Y=760px | x=left@104px      | size=72x72
POWER-UP SLOT 3             | top-Y=760px | x=left@188px      | size=72x72
```

---

### StormZoneScreen

**A) BACKGROUND IMAGE**
Dark, turbulent gameplay backdrop. Deep gradient from `#0A0A1E` at top to `#1A0030` at bottom. Roiling storm clouds in dark purples and greys fill the upper 60% — volumetric, textured, backlit by internal lightning flashes rendered as diffuse bright patches in `#00E5FF` and `#7B2FBE`. Multiple visible lightning bolt silhouettes streak diagonally in the background (white core, cyan halo). Heavy rain rendered as thin diagonal white streaks at 15% opacity covering the full canvas. The bottom edge fades to absolute black. Same blank HUD bar frame at top as CloudZoneScreen, this time with a cyan neon border glow.

**B) BUTTON LAYOUT**
```
DISTANCE label              | top-Y=12px  | x=centered        | size=160x36
SCORE VALUE label           | top-Y=48px  | x=centered        | size=200x32
PAUSE                       | top-Y=12px  | x=right@16px      | size=48x48
POWER-UP SLOT 1             | top-Y=760px | x=left@20px       | size=72x72
POWER-UP SLOT 2             | top-Y=760px | x=left@104px      | size=72x72
POWER-UP SLOT 3             | top-Y=760px | x=left@188px      | size=72x72
```

---

### UndergroundScreen

**A) BACKGROUND IMAGE**
Subterranean gameplay backdrop. Rich near-black gradient `#050F05` at top to `#001A08` at bottom. Cave wall texture silhouettes on left and right edges — jagged rock formations in dark charcoal. Scattered bioluminescent elements: glowing mushroom cap shapes, root tendrils with soft `#A8FF78` halos, small floating spore particles in warm amber `#F4A261`. A faint central ambient glow pool at mid-canvas in deep teal (`#004D40`, 25% opacity) simulates an underground light source. The overall feel is beautiful and slightly eerie. Same blank HUD bar frame at top, this time with a lime-green border glow.

**B) BUTTON LAYOUT**
```
DISTANCE label              | top-Y=12px  | x=centered        | size=160x36
SCORE VALUE label           | top-Y=48px  | x=centered        | size=200x32
PAUSE                       | top-Y=12px  | x=right@16px      | size=48x48
POWER-UP SLOT 1             | top-Y=760px | x=left@20px       | size=72x72
POWER-UP SLOT 2             | top-Y=760px | x=left@104px      | size=72x72
POWER-UP SLOT 3             | top-Y=760px | x=left@188px      | size=72x72
```

---

### GameOverScreen

**A) BACKGROUND IMAGE**
Dramatic impact atmosphere. Full canvas dark vignette: center is a muted warm `#3D1A00`, edges bleed to `#0D0D0D`. A cracked/shattered ground texture spans the bottom quarter — stylized geometric cracks radiating from a central impact point, rendered in dark amber lines on near-black. Dust particles drift upward from the impact zone in warm ochre tones. A large decorative empty panel frame (rounded rectangle, amber stroke, subtle inner shadow) sits center-canvas from Y=200–620px — completely blank interior for score content. Red-orange radial flash glow lingers at the very bottom edge.

**B) BUTTON LAYOUT**
```
GAME OVER label             | top-Y=140px | x=centered        | size=320x72
DISTANCE label              | top-Y=250px | x=centered        | size=220x40
DISTANCE VALUE label        | top-Y=298px | x=centered        | size=280x64
BEST label                  | top-Y=382px | x=centered        | size=180x36
BEST VALUE label            | top-Y=420px | x=centered        | size=220x48
PLAY AGAIN                  | top-Y=640px | x=centered        | size=280x64
MAIN MENU                   | top-Y=724px | x=centered        | size=280x56
```

---

### LeaderboardScreen

**A) BACKGROUND IMAGE**
Trophy-room atmosphere. Dark navy-to-indigo gradient `#0D0D2B` to `#1A1A4E`. Subtle star-field pattern (tiny white dots, 60% opacity) covers the full canvas. A decorative trophy silhouette outline (not filled — just a faint gold stroke shape) centered at upper-mid canvas, softly glowing in amber. A tall empty scrollable list frame — rounded rectangle with a 2px gold border and very faint `#F4A261` inner fill at 8% opacity — runs from Y=200–740px, interior fully blank. A decorative crown motif border accent at the top of the list frame. Wide empty header banner frame at Y=100–190px.

**B) BUTTON LAYOUT**
```
LEADERBOARD label           | top-Y=30px  | x=centered        | size=300x60
RANK column header          | top-Y=208px | x=left@40px       | size=60x32
NAME column header          | top-Y=208px | x=left@120px      | size=160x32
SCORE column header         | top-Y=208px | x=right@40px      | size=120x32
ROW 1–10 labels             | top-Y=250px | x=centered        | size=400x44  (×10, 48px gap)
BACK                        | top-Y=762px | x=centered        | size=200x52
```

---

### PowerUpScreen

**A) BACKGROUND IMAGE**
Inventory showcase backdrop. Mid-depth sky blue `#1A3A5C` to `#0D1F3C` gradient, vertical. Three large circular "slot" frames arranged in a triangular layout — each circle is an empty decorative ring (4px white stroke, soft outer glow in the power-up's thematic color: cyan for parachute, amber for magnet, lime for shield), centered on canvas. The parachute slot sits top-center (~Y=200), magnet bottom-left (~Y=500), shield bottom-right (~Y=500). Soft ambient particle effects (floating sparkles in each slot's color) drift within each ring area. A wide empty rectangular banner frame at Y=80–150px for the section title area.

**B) BUTTON LAYOUT**
```
POWER-UPS label             | top-Y=30px  | x=centered        | size=300x60
PARACHUTE slot label        | top-Y=180px | x=centered        | size=160x160
PARACHUTE NAME label        | top-Y=350px | x=centered        | size=200x36
PARACHUTE DESC label        | top-Y=394px | x=centered        | size=320x48
MAGNET slot label           | top-Y=460px | x=left@60px       | size=140x140
MAGNET NAME label           | top-Y=612px | x=left@40px       | size=180x32
SHIELD slot label           | top-Y=460px | x=right@60px      | size=140x140
SHIELD NAME label           | top-Y=612px | x=right@40px      | size=180x32
BACK                        | top-Y=762px | x=centered        | size=200x52
```

---

### SettingsScreen

**A) BACKGROUND IMAGE**
Clean, calm settings atmosphere. Soft gradient `#1A2A3A` to `#0D1A28`, very subtle. A grid of faint horizontal lines (1px, `#FFFFFF` at 5% opacity) suggests an engineering/tech panel aesthetic. A large empty settings panel frame (rounded rectangle, 2px white border at 20% opacity, slight inner glow) spans Y=120–720px. Inside the panel, four empty horizontal row dividers (thin lines at 30% opacity) create visual sections for each setting option at roughly Y=210, 330, 450, 570. Wide empty header area at Y=30–110px.

**B) BUTTON LAYOUT**
```
SETTINGS label              | top-Y=30px  | x=centered        | size=280x60
MUSIC label                 | top-Y=148px | x=left@40px       | size=160x44
MUSIC TOGGLE                | top-Y=148px | x=right@40px      | size=80x44
SFX label                   | top-Y=268px | x=left@40px       | size=160x44
SFX TOGGLE                  | top-Y=268px | x=right@40px      | size=80x44
TILT SENSITIVITY label      | top-Y=388px | x=left@40px       | size=220x44
TILT SLIDER                 | top-Y=388px | x=right@40px      | size=140x44
VIBRATION label             | top-Y=508px | x=left@40px       | size=200x44
VIBRATION TOGGLE            | top-Y=508px | x=right@40px      | size=80x44
BACK                        | top-Y=762px | x=centered        | size=200x52
```

---

### TutorialScreen

**A) BACKGROUND IMAGE**
Instructional overlay atmosphere layered over the CloudZoneScreen background (same sky art). A large translucent dark overlay panel — rounded rectangle, `#000000` at 70% opacity — covers the center of the canvas from Y=150–700px. Inside the overlay, three decorative empty icon-circle frames (outlined circles, 80px diameter, white 2px stroke) sit in a vertical column at Y=240, 380, 520 — these will hold tilt-direction arrow icons drawn by code. Two thin horizontal dividers separate the three instruction rows. The top of the overlay has a decorative banner-shape empty frame for the tutorial heading.

**B) BUTTON LAYOUT**
```
TUTORIAL label              | top-Y=162px | x=centered        | size=260x52
TILT LEFT icon frame        | top-Y=220px | x=left@60px       | size=80x80
TILT LEFT desc label        | top-Y=238px | x=left@160px      | size=240x44
TILT RIGHT icon frame       | top-Y=360px | x=left@60px       | size=80x80
TILT RIGHT desc label       | top-Y=378px | x=left@160px      | size=240x44
AVOID PLATFORMS icon frame  | top-Y=500px | x=left@60px       | size=80x80
AVOID desc label            | top-Y=518px | x=left@160px      | size=240x44
GOT IT                      | top-Y=720px | x=centered        | size=280x64
```

---

## 4. Export Checklist

```
- icon_512.png (512x512)
- ui/screen_mainmenu.png (480x854)
- ui/screen_zoneinfo.png (480x854)
- ui/screen_cloudzone.png (480x854)
- ui/screen_stormzone.png (480x854)
- ui/screen_underground.png (480x854)
- ui/screen_gameover.png (480x854)
- ui/screen_leaderboard.png (480x854)
- ui/screen_powerup.png (480x854)
- ui/screen_settings.png (480x854)
- ui/screen_tutorial.png (480x854)
- feature_banner.png (1024x500)
```

---

## 5. Feature Banner — feature_banner.png (1024×500 landscape)

A wide cinematic banner split into three atmospheric depth planes. The background fills the full canvas with a dramatic vertical sky panorama compressed into landscape: top 40% is brilliant daytime sky in `#B3E5FC` with shafts of god-rays, mid section transitions through storm cloud purples `#2D0050`, and the bottom 20% glows with underground bioluminescent greens `#002200` — all three zones stacked, representing the full journey. The game title **"SKY DIVER"** is rendered in massive bold condensed letters (Stormfaze or Orbitron style), left-of-center at mid-canvas height, white fill with a strong `#00E5FF` outer glow and subtle amber drop shadow — impactful and legible at thumbnail scale. In the right two-thirds of the banner, the main character skydiver in orange-and-white jumpsuit falls in spread-eagle pose, viewed slightly from the front-above, with a long white contrail streaming upward. Surrounding the diver are the three power-up icons in mid-flight: a glowing parachute unfurling above, a magnetic field aura in amber, a cyan energy shield ripple. Depth is reinforced by cloud wisps overlapping the diver's contrail in the foreground. No device frame, no rounded corners, no letterbox bars — full bleed to all four edges.