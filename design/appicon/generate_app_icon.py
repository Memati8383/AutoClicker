#!/usr/bin/env python3
"""Graphite & Volt launcher icon generator.

Single source of truth for the app icon:
  * design/appicon/ic_launcher.svg            full icon (preview / portability)
  * design/appicon/ic_launcher_foreground.svg adaptive foreground only
  * design/appicon/preview.html               size + theme contact sheet
  * res/drawable/ic_launcher_background.xml   adaptive background
  * res/drawable/ic_launcher_foreground.xml   adaptive foreground
  * res/drawable/ic_launcher_monochrome.xml   themed (Android 13+) layer
  * res/mipmap-*/ic_launcher(.webp|_round.webp) legacy bitmaps
"""

import math
from pathlib import Path

from PIL import Image, ImageDraw, ImageOps

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / "app" / "src" / "main" / "res"
DESIGN = Path(__file__).resolve().parent

GRAPHITE_CENTER = (22, 29, 34)
GRAPHITE_EDGE = (9, 13, 16)
VOLT_TOP = (214, 250, 114)
VOLT_BOTTOM = (180, 230, 71)
INK = (16, 21, 15)
VOLT = (201, 245, 92)

DISC_R = 25.6
RING_R = 13.6
CROSS_IN = 16.3
CROSS_OUT = 21.6
DOT_R = 3.7
PULSE_IN = 28.4
PULSE_OUT = 31.0


def polar(r, deg):
    rad = math.radians(deg)
    return 54 + r * math.cos(rad), 54 + r * math.sin(rad)


def segments(r_in, r_out, angles):
    out = []
    for a in angles:
        x1, y1 = polar(r_in, a)
        x2, y2 = polar(r_out, a)
        out.append((round(x1, 2), round(y1, 2), round(x2, 2), round(y2, 2)))
    return out


CROSS = segments(CROSS_IN, CROSS_OUT, (0, 90, 180, 270))
PULSE = segments(PULSE_IN, PULSE_OUT, range(0, 360, 45))


def circle_path(cx, cy, r):
    return f"M{cx},{cy - r}a{r},{r} 0 1,0 0,{2 * r}a{r},{r} 0 1,0 0,{-2 * r}Z"


def seg_path(segs):
    return " ".join(f"M{x1},{y1}L{x2},{y2}" for x1, y1, x2, y2 in segs)


# ── SVG ──────────────────────────────────────────────────────────────────────

def svg(full: bool) -> str:
    bg = f'<rect width="108" height="108" rx="24" fill="url(#bg)"/>' if full else ""
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="108" height="108" viewBox="0 0 108 108">
  <defs>
    <radialGradient id="bg" cx="54" cy="54" r="74" gradientUnits="userSpaceOnUse">
      <stop offset="0" stop-color="#161D22"/>
      <stop offset="1" stop-color="#090D10"/>
    </radialGradient>
    <linearGradient id="volt" x1="41" y1="29" x2="67" y2="79" gradientUnits="userSpaceOnUse">
      <stop offset="0" stop-color="#D6FA72"/>
      <stop offset="1" stop-color="#B4E647"/>
    </linearGradient>
  </defs>
  {bg}
  <circle cx="54" cy="54" r="{DISC_R}" fill="url(#volt)"/>
  <g stroke="#C9F55C" stroke-opacity="0.55" stroke-width="2.0" stroke-linecap="round">
    <path d="{seg_path(PULSE)}"/>
  </g>
  <g fill="none" stroke="{INK}" stroke-width="2.7" stroke-linecap="round">
    <circle cx="54" cy="54" r="{RING_R}"/>
    <path d="{seg_path(CROSS)}" stroke-width="3.0"/>
  </g>
  <circle cx="54" cy="54" r="{DOT_R}" fill="{INK}"/>
</svg>
'''


def monochrome_svg() -> str:
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="108" height="108" viewBox="0 0 108 108">
  <g fill="none" stroke="#FFFFFF" stroke-linecap="round">
    <circle cx="54" cy="54" r="{DISC_R}" stroke-width="3.0"/>
    <circle cx="54" cy="54" r="{RING_R}" stroke-width="2.7"/>
    <path d="{seg_path(CROSS)}" stroke-width="3.0"/>
    <path d="{seg_path(PULSE)}" stroke-width="2.2" stroke-opacity="0.75"/>
  </g>
  <circle cx="54" cy="54" r="{DOT_R}" fill="#FFFFFF"/>
</svg>
'''


# ── Vector drawables ─────────────────────────────────────────────────────────

def vector(inner: str) -> str:
    return f'''<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
{inner}</vector>
'''


BACKGROUND_XML = '''    <path android:pathData="M0,0h108v108h-108z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:type="radial"
                android:centerX="54"
                android:centerY="54"
                android:gradientRadius="74">
                <item android:offset="0" android:color="#FF161D22" />
                <item android:offset="1" android:color="#FF090D10" />
            </gradient>
        </aapt:attr>
    </path>
'''

FOREGROUND_XML = f'''    <path android:pathData="{circle_path(54, 54, DISC_R)}">
        <aapt:attr name="android:fillColor">
            <gradient
                android:type="linear"
                android:startX="41"
                android:startY="29"
                android:endX="67"
                android:endY="79">
                <item android:offset="0" android:color="#FFD6FA72" />
                <item android:offset="1" android:color="#FFB4E647" />
            </gradient>
        </aapt:attr>
    </path>
    <path
        android:pathData="{seg_path(PULSE)}"
        android:strokeColor="#8CC9F55C"
        android:strokeWidth="2.0"
        android:strokeLineCap="round" />
    <path
        android:pathData="{circle_path(54, 54, RING_R)}"
        android:strokeColor="#FF10150F"
        android:strokeWidth="2.7"
        android:fillColor="#00000000" />
    <path
        android:pathData="{seg_path(CROSS)}"
        android:strokeColor="#FF10150F"
        android:strokeWidth="3.0"
        android:strokeLineCap="round" />
    <path
        android:pathData="{circle_path(54, 54, DOT_R)}"
        android:fillColor="#FF10150F" />
'''

MONO_XML = f'''    <path
        android:pathData="{circle_path(54, 54, DISC_R)}"
        android:strokeColor="#FFFFFFFF"
        android:strokeWidth="3.0"
        android:fillColor="#00000000" />
    <path
        android:pathData="{circle_path(54, 54, RING_R)}"
        android:strokeColor="#FFFFFFFF"
        android:strokeWidth="2.7"
        android:fillColor="#00000000" />
    <path
        android:pathData="{seg_path(CROSS)}"
        android:strokeColor="#FFFFFFFF"
        android:strokeWidth="3.0"
        android:strokeLineCap="round" />
    <path
        android:pathData="{seg_path(PULSE)}"
        android:strokeColor="#BFFFFFFF"
        android:strokeWidth="2.0"
        android:strokeLineCap="round" />
    <path
        android:pathData="{circle_path(54, 54, DOT_R)}"
        android:fillColor="#FFFFFFFF" />
'''


# ── Raster legacy layers ─────────────────────────────────────────────────────

def radial_bg(size):
    grad = Image.radial_gradient("L").resize((size, size), Image.LANCZOS)
    return ImageOps.colorize(grad, black=GRAPHITE_CENTER, white=GRAPHITE_EDGE).convert("RGBA")


def vertical_gradient(size, top, bottom):
    img = Image.new("RGBA", (size, size))
    for y in range(size):
        t = y / max(1, size - 1)
        img.paste(
            tuple(round(top[i] + (bottom[i] - top[i]) * t) for i in range(3)) + (255,),
            (0, y, size, y + 1),
        )
    return img


def render(size: int, round_icon: bool) -> Image.Image:
    s = size * 4  # supersample
    k = s / 108.0

    canvas = Image.new("RGBA", (s, s), (0, 0, 0, 0))

    # Background mask (round or squircle-ish rounded square).
    mask = Image.new("L", (s, s), 0)
    md = ImageDraw.Draw(mask)
    if round_icon:
        md.ellipse((0, 0, s - 1, s - 1), fill=255)
    else:
        md.rounded_rectangle((0, 0, s - 1, s - 1), radius=22 * k, fill=255)

    canvas.paste(radial_bg(s), (0, 0), mask)

    # Volt disc with a soft vertical gradient.
    disc_mask = Image.new("L", (s, s), 0)
    ImageDraw.Draw(disc_mask).ellipse(
        ((54 - DISC_R) * k, (54 - DISC_R) * k, (54 + DISC_R) * k, (54 + DISC_R) * k),
        fill=255,
    )
    canvas.paste(vertical_gradient(s, VOLT_TOP, VOLT_BOTTOM), (0, 0), disc_mask)

    d = ImageDraw.Draw(canvas)

    def line(seg, width, fill):
        x1, y1, x2, y2 = seg
        d.line(
            (x1 * k, y1 * k, x2 * k, y2 * k),
            fill=fill,
            width=max(1, round(width * k)),
            joint="curve",
        )
        r = width * k / 2
        for x, y in ((x1, y1), (x2, y2)):
            d.ellipse((x * k - r, y * k - r, x * k + r, y * k + r), fill=fill)

    for seg in PULSE:
        line(seg, 2.0, VOLT + (140,))

    ring_w = 2.7 * k
    d.ellipse(
        (
            (54 - RING_R) * k - ring_w / 2,
            (54 - RING_R) * k - ring_w / 2,
            (54 + RING_R) * k + ring_w / 2,
            (54 + RING_R) * k + ring_w / 2,
        ),
        outline=INK + (255,),
        width=max(1, round(ring_w)),
    )

    for seg in CROSS:
        line(seg, 3.0, INK + (255,))

    dot = DOT_R * k
    d.ellipse((54 * k - dot, 54 * k - dot, 54 * k + dot, 54 * k + dot), fill=INK + (255,))

    return canvas.resize((size, size), Image.LANCZOS)


# ── Preview page ─────────────────────────────────────────────────────────────

PREVIEW = f'''<!doctype html>
<html lang="en">
<meta charset="utf-8">
<title>Auto Clicker — app icon</title>
<style>
  :root {{ color-scheme: dark; }}
  body {{ margin: 0; font: 15px/1.5 ui-sans-serif, system-ui, sans-serif; background: #0b0f11; color: #e8ece6; }}
  main {{ max-width: 880px; margin: 0 auto; padding: 56px 24px 96px; }}
  h1 {{ font-size: 24px; letter-spacing: -0.02em; margin: 0 0 4px; }}
  p {{ margin: 0 0 32px; color: #8d9a95; }}
  h2 {{ font-size: 11px; text-transform: uppercase; letter-spacing: .16em; color: #8d9a95; margin: 40px 0 14px; }}
  .row {{ display: flex; align-items: end; gap: 28px; flex-wrap: wrap; }}
  figure {{ margin: 0; text-align: center; }}
  figure img {{ display: block; border-radius: 22%; }}
  figcaption {{ margin-top: 8px; font: 11px ui-monospace, monospace; color: #8d9a95; }}
  .light {{ background: #f4f5ef; border-radius: 20px; padding: 28px; }}
  .light figcaption {{ color: #5d6660; }}
  .hero {{ display: flex; gap: 32px; align-items: center; flex-wrap: wrap; }}
  .hero img {{ border-radius: 22%; box-shadow: 0 18px 40px rgba(0,0,0,.45); }}
</style>
<main>
  <h1>Auto Clicker — launcher icon</h1>
  <p>Graphite surface, volt target mark. Adaptive icon + legacy raster + monochrome layer.</p>

  <div class="hero">
    <img src="ic_launcher.svg" alt="app icon" width="160" height="160">
    <div>
      <h2 style="margin-top:0">Source</h2>
      <p style="margin:0">ic_launcher.svg · ic_launcher_foreground.svg<br>Generated by generate_app_icon.py</p>
    </div>
  </div>

  <h2>Launcher sizes (dark)</h2>
  <div class="row">
    {''.join(f'<figure><img src="png/ic_launcher_{s}.png" width="{s}" height="{s}"><figcaption>{s}px</figcaption></figure>' for s in (192, 96, 48))}
  </div>

  <h2>Launcher sizes (light)</h2>
  <div class="light">
    <div class="row">
      {''.join(f'<figure><img src="png/ic_launcher_{s}.png" width="{s}" height="{s}"><figcaption>{s}px</figcaption></figure>' for s in (192, 96, 48))}
      <figure><img src="png/ic_launcher_round_192.png" width="96" height="96"><figcaption>round</figcaption></figure>
    </div>
  </div>
</main>
</html>
'''


def main():
    (DESIGN / "png").mkdir(exist_ok=True)

    full = svg(True)
    fg = svg(False)
    mono_svg = monochrome_svg()

    (DESIGN / "ic_launcher.svg").write_text(full, encoding="utf-8")
    (DESIGN / "ic_launcher_foreground.svg").write_text(fg, encoding="utf-8")
    (DESIGN / "ic_launcher_monochrome.svg").write_text(mono_svg, encoding="utf-8")
    (DESIGN / "preview.html").write_text(PREVIEW, encoding="utf-8")

    (RES / "drawable" / "ic_launcher_background.xml").write_text(
        vector(BACKGROUND_XML), encoding="utf-8")
    (RES / "drawable" / "ic_launcher_foreground.xml").write_text(
        vector(FOREGROUND_XML), encoding="utf-8")
    (RES / "drawable" / "ic_launcher_monochrome.xml").write_text(
        vector(MONO_XML), encoding="utf-8")

    sizes = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
    for folder, size in sizes.items():
        target = RES / f"mipmap-{folder}"
        target.mkdir(exist_ok=True)
        render(size, round_icon=False).save(
            target / "ic_launcher.webp", "WEBP", quality=94, method=6)
        render(size, round_icon=True).save(
            target / "ic_launcher_round.webp", "WEBP", quality=94, method=6)

    for size in (512, 192, 96, 48):
        render(size, round_icon=False).save(DESIGN / "png" / f"ic_launcher_{size}.png")
        render(size, round_icon=True).save(DESIGN / "png" / f"ic_launcher_round_{size}.png")

    print("generated launcher icon (svg, vector, webp)")


if __name__ == "__main__":
    main()
