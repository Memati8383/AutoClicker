#!/usr/bin/env python3
"""
Graphite & Volt icon set generator.

Writes one SVG per icon to design/icons/ and a matching Android
VectorDrawable to app/src/main/res/drawable/.

Grid: 24 x 24, stroke: 1.7, caps/joins: round.
All icons are single-colour so Android's Icon(tint = ...) can recolour them.
"""

from pathlib import Path

ROOT = Path(__file__).resolve().parent
SVG_DIR = ROOT
DRAWABLE_DIR = ROOT.parent.parent / "app" / "src" / "main" / "res" / "drawable"

STROKE = 1.7
VIEWBOX = 24

# Each icon is a list of (path_data, mode) where mode is "s" (stroke) or "f" (fill).
ICONS = {
    # ── Navigation / brand ───────────────────────────────────
    "control": [
        ("M12 4.9a7.1 7.1 0 1 0 0 14.2 7.1 7.1 0 1 0 0-14.2Z", "s"),
        ("M12 10.35a1.65 1.65 0 1 0 0 3.3 1.65 1.65 0 1 0 0-3.3Z", "f"),
        ("M12 2.2v2.5M12 19.3v2.5M2.2 12h2.5M19.3 12h2.5", "s"),
    ],
    "sliders": [
        ("M3.4 6.4h17.2M3.4 12h17.2M3.4 17.6h17.2", "s"),
        ("M14.9 4.45a1.95 1.95 0 1 0 0 3.9 1.95 1.95 0 1 0 0-3.9Z", "f"),
        ("M8.9 10.05a1.95 1.95 0 1 0 0 3.9 1.95 1.95 0 1 0 0-3.9Z", "f"),
        ("M16.3 15.65a1.95 1.95 0 1 0 0 3.9 1.95 1.95 0 1 0 0-3.9Z", "f"),
    ],
    "info": [
        ("M12 3.1a8.9 8.9 0 1 0 0 17.8 8.9 8.9 0 1 0 0-17.8Z", "s"),
        ("M12 10.9v6", "s"),
        ("M12 7.05a1.15 1.15 0 1 0 0 2.3 1.15 1.15 0 1 0 0-2.3Z", "f"),
    ],

    # ── Playback ─────────────────────────────────────────────
    "play": [
        ("M8.3 5.4 18.9 12 8.3 18.6Z", "f"),
    ],
    "stop": [
        ("M9.6 6.6h4.8a3 3 0 0 1 3 3v4.8a3 3 0 0 1-3 3H9.6a3 3 0 0 1-3-3V9.6a3 3 0 0 1 3-3Z", "f"),
    ],
    "bolt": [
        ("M13.45 2.2 5.7 12.9h5.15l-.9 8.9 8.05-11.15h-5.3l.85-8.45Z", "f"),
    ],
    "check": [
        ("M4.8 12.5 9.6 17.3 19.2 6.7", "s2"),
    ],
    "chevron_right": [
        ("M9.2 5.4 15.9 12 9.2 18.6", "s2"),
    ],
    "expand_more": [
        ("M5.4 9.2 12 15.8 18.6 9.2", "s2"),
    ],
    "close": [
        ("M6.4 6.4 17.6 17.6M17.6 6.4 6.4 17.6", "s2"),
    ],

    # ── Configuration ────────────────────────────────────────
    "shield": [
        ("M12 2.7 19.2 5.4v5.9c0 4.4-2.9 7.7-7.2 10-4.3-2.3-7.2-5.6-7.2-10V5.4Z", "s"),
        ("M8.6 11.7 11 14.1l4.6-4.8", "s2"),
    ],
    "overlay": [
        ("M6.1 4.2h10.2a2.4 2.4 0 0 1 2.4 2.4v9a2.4 2.4 0 0 1-2.4 2.4H6.1a2.4 2.4 0 0 1-2.4-2.4v-9a2.4 2.4 0 0 1 2.4-2.4Z", "s"),
        ("M13.4 11.3h5.1a2.1 2.1 0 0 1 2.1 2.1v4.7a2.1 2.1 0 0 1-2.1 2.1h-5.1a2.1 2.1 0 0 1-2.1-2.1v-4.7a2.1 2.1 0 0 1 2.1-2.1Z", "f"),
    ],
    "timer": [
        ("M12 6.4a7.2 7.2 0 1 0 0 14.4 7.2 7.2 0 1 0 0-14.4Z", "s"),
        ("M10 2.7h4M12 2.7v3.9M12 9.9v3.7l3.1 1.8", "s"),
    ],
    "gauge": [
        ("M4 17.2a8 8 0 0 1 16 0", "s"),
        ("M12 17.2l4.5-5.9", "s"),
        ("M12 15.6a1.6 1.6 0 1 0 0 3.2 1.6 1.6 0 1 0 0-3.2Z", "f"),
    ],
    "layers": [
        ("M12 3.4 20.6 8 12 12.6 3.4 8Z", "s"),
        ("M3.4 12.2 12 16.8l8.6-4.6M3.4 16.2 12 20.8l8.6-4.6", "s"),
    ],
    "add": [
        ("M12 5.4v13.2M5.4 12h13.2", "s2"),
    ],
    "remove": [
        ("M5.4 12h13.2", "s2"),
    ],
    "settings": [
        ("M21.36 10.68 L21.36 13.32 L18.87 13.97 L18.25 15.47 L19.55 17.69 L17.69 19.55 L15.47 18.25 L13.97 18.87 L13.32 21.36 L10.68 21.36 L10.03 18.87 L8.53 18.25 L6.31 19.55 L4.45 17.69 L5.75 15.47 L5.13 13.97 L2.64 13.32 L2.64 10.68 L5.13 10.03 L5.75 8.53 L4.45 6.31 L6.31 4.45 L8.53 5.75 L10.03 5.13 L10.68 2.64 L13.32 2.64 L13.97 5.13 L15.47 5.75 L17.69 4.45 L19.55 6.31 L18.25 8.53 L18.87 10.03 Z", "s"),
        ("M12 9.35a2.65 2.65 0 1 0 0 5.3 2.65 2.65 0 1 0 0-5.3Z", "s"),
    ],

    # ── Appearance / language ────────────────────────────────
    "sun": [
        ("M12 7.9a4.1 4.1 0 1 0 0 8.2 4.1 4.1 0 1 0 0-8.2Z", "s"),
        ("M12 2.2v2.2M12 19.6v2.2M2.2 12h2.2M19.6 12h2.2M5.1 5.1l1.6 1.6M17.3 17.3l1.6 1.6M18.9 5.1l-1.6 1.6M6.7 17.3l-1.6 1.6", "s"),
    ],
    "moon": [
        ("M20.2 14.2A8.6 8.6 0 1 1 9.8 3.8a6.9 6.9 0 0 0 10.4 10.4Z", "s"),
    ],
    "globe": [
        ("M12 3.1a8.9 8.9 0 1 0 0 17.8 8.9 8.9 0 1 0 0-17.8Z", "s"),
        ("M12 3.1c2.5 2.1 3.9 5.2 3.9 8.9s-1.4 6.8-3.9 8.9c-2.5-2.1-3.9-5.2-3.9-8.9S9.5 5.2 12 3.1Z", "s"),
        ("M3.4 12h17.2", "s"),
    ],

    # ── Support / about ──────────────────────────────────────
    "help": [
        ("M12 3.1a8.9 8.9 0 1 0 0 17.8 8.9 8.9 0 1 0 0-17.8Z", "s"),
        ("M9.4 9.3c0-1.6 1.2-2.8 2.8-2.8s2.8 1.1 2.8 2.7c0 2.1-2.9 2.2-2.9 4.4", "s"),
        ("M12.1 16.5a1.1 1.1 0 1 0 0 2.2 1.1 1.1 0 1 0 0-2.2Z", "f"),
    ],
    "feedback": [
        ("M6.4 4.4h11.2a3 3 0 0 1 3 3v6.4a3 3 0 0 1-3 3h-4.7L8.2 20.6v-3.8H6.4a3 3 0 0 1-3-3V7.4a3 3 0 0 1 3-3Z", "s"),
        ("M8.5 10.05a.95.95 0 1 0 0 1.9.95.95 0 1 0 0-1.9ZM12 10.05a.95.95 0 1 0 0 1.9.95.95 0 1 0 0-1.9ZM15.5 10.05a.95.95 0 1 0 0 1.9.95.95 0 1 0 0-1.9Z", "f"),
    ],
    "instagram": [
        ("M8 3.6h8a4.4 4.4 0 0 1 4.4 4.4v8a4.4 4.4 0 0 1-4.4 4.4H8a4.4 4.4 0 0 1-4.4-4.4V8A4.4 4.4 0 0 1 8 3.6Z", "s"),
        ("M12 7.9a4.1 4.1 0 1 0 0 8.2 4.1 4.1 0 1 0 0-8.2Z", "s"),
        ("M16.85 5.95a1.15 1.15 0 1 0 0 2.3 1.15 1.15 0 1 0 0-2.3Z", "f"),
    ],
    "github": [
        ("M12 .5C5.73.5.5 5.73.5 12c0 5.08 3.29 9.39 7.86 10.91.58.11.79-.25.79-.56 0-.28-.01-1.02-.02-2-3.2.7-3.88-1.54-3.88-1.54-.53-1.34-1.29-1.7-1.29-1.7-1.05-.72.08-.71.08-.71 1.17.08 1.79 1.2 1.79 1.2 1.03 1.77 2.7 1.26 3.36.96.1-.75.4-1.26.73-1.55-2.56-.29-5.26-1.28-5.26-5.7 0-1.26.45-2.29 1.19-3.1-.12-.29-.52-1.46.11-3.05 0 0 .97-.31 3.18 1.18a11.1 11.1 0 0 1 5.8 0c2.2-1.49 3.17-1.18 3.17-1.18.63 1.59.23 2.76.11 3.05.74.81 1.19 1.84 1.19 3.1 0 4.43-2.7 5.41-5.27 5.69.41.36.78 1.06.78 2.14 0 1.55-.01 2.8-.01 3.18 0 .31.21.68.8.56A11.51 11.51 0 0 0 23.5 12C23.5 5.73 18.27.5 12 .5Z", "f"),
    ],
    "mail": [
        ("M7 5.4h10a3.6 3.6 0 0 1 3.6 3.6v6a3.6 3.6 0 0 1-3.6 3.6H7A3.6 3.6 0 0 1 3.4 15V9A3.6 3.6 0 0 1 7 5.4Z", "s"),
        ("M4.2 7.6 12 13.2l7.8-5.6", "s"),
    ],
    "folder": [
        ("M3.6 7.4a2.9 2.9 0 0 1 2.9-2.9h3.2l2.3 2.6h5.5a2.9 2.9 0 0 1 2.9 2.9v6.6a2.9 2.9 0 0 1-2.9 2.9H6.5a2.9 2.9 0 0 1-2.9-2.9Z", "s"),
    ],
    "code": [
        ("M8.3 7.9 4.2 12l4.1 4.1M15.7 7.9 19.8 12l-4.1 4.1", "s"),
        ("M13.4 5.4 10.6 18.6", "s"),
    ],
    "share": [
        ("M6.2 9.8a2.2 2.2 0 1 0 0 4.4 2.2 2.2 0 1 0 0-4.4Z", "s"),
        ("M17.4 3.4a2.2 2.2 0 1 0 0 4.4 2.2 2.2 0 1 0 0-4.4Z", "s"),
        ("M17.4 16.2a2.2 2.2 0 1 0 0 4.4 2.2 2.2 0 1 0 0-4.4Z", "s"),
        ("M8.2 10.9 15.4 6.7M8.2 13.1 15.4 17.3", "s"),
    ],
    "logout": [
        ("M13.8 4.4H7.2a2.4 2.4 0 0 0-2.4 2.4v10.4a2.4 2.4 0 0 0 2.4 2.4h6.6", "s"),
        ("M10.6 12h9.8M17.2 8.9 20.3 12l-3.1 3.1", "s"),
    ],
    "send": [
        ("M21.2 2.9 14.2 21l-3.1-7.1L3.4 10.5Z", "s"),
        ("M11.1 13.9 21.2 2.9", "s"),
    ],
}


def svg_for(name, paths):
    body = []
    for d, mode in paths:
        if mode.startswith("f"):
            body.append(f'  <path d="{d}" fill="currentColor" stroke="none"/>')
        else:
            width = STROKE
            if mode == "s2":
                width = 2.0
            body.append(f'  <path d="{d}" stroke-width="{width}"/>')
    return (
        '<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" '
        'viewBox="0 0 24 24" fill="none" stroke="currentColor" '
        f'stroke-width="{STROKE}" stroke-linecap="round" stroke-linejoin="round">\n'
        + "\n".join(body)
        + "\n</svg>\n"
    )


def xml_for(name, paths):
    body = []
    for d, mode in paths:
        if mode.startswith("f"):
            body.append(
                '    <path\n'
                f'        android:pathData="{d}"\n'
                '        android:fillColor="#FF000000" />'
            )
        else:
            width = STROKE
            if mode == "s2":
                width = 2.0
            body.append(
                '    <path\n'
                f'        android:pathData="{d}"\n'
                '        android:fillColor="@android:color/transparent"\n'
                '        android:strokeColor="#FF000000"\n'
                f'        android:strokeWidth="{width}"\n'
                '        android:strokeLineCap="round"\n'
                '        android:strokeLineJoin="round" />'
            )
    return (
        '<?xml version="1.0" encoding="utf-8"?>\n'
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
        '    android:width="24dp"\n'
        '    android:height="24dp"\n'
        '    android:viewportWidth="24"\n'
        '    android:viewportHeight="24">\n'
        + "\n".join(body)
        + "\n</vector>\n"
    )


def preview_html():
    cards = []
    for name, paths in ICONS.items():
        cards.append(
            f'      <figure class="card">\n'
            f'        <div class="glyph">{svg_for(name, paths).split(">", 1)[1].rsplit("</svg>", 1)[0]}</div>\n'
            f'        <figcaption>ic_{name}</figcaption>\n'
            f'      </figure>'
        )
    return f"""<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8" />
<meta name="viewport" content="width=device-width, initial-scale=1" />
<title>Graphite &amp; Volt — icon set</title>
<style>
  :root {{
    --bg: #0e1114; --surface: #171c20; --line: #2a3138;
    --fg: #e8ece6; --muted: #8d9a95; --accent: #c9f55c;
  }}
  body.light {{
    --bg: #f4f5ef; --surface: #ffffff; --line: #dfe3d8;
    --fg: #10140f; --muted: #5c675d; --accent: #4b6b0d;
  }}
  * {{ box-sizing: border-box; }}
  body {{
    margin: 0; padding: 40px 28px 64px; background: var(--bg); color: var(--fg);
    font: 14px/1.5 ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
    transition: background .3s ease, color .3s ease;
  }}
  header {{ display: flex; align-items: end; justify-content: space-between; gap: 24px; margin-bottom: 28px; }}
  h1 {{ margin: 0; font-size: 26px; letter-spacing: -.5px; }}
  p.sub {{ margin: 6px 0 0; color: var(--muted); }}
  button {{
    background: var(--surface); color: var(--fg); border: 1px solid var(--line);
    border-radius: 999px; padding: 9px 16px; font: inherit; cursor: pointer;
  }}
  button:hover {{ border-color: var(--accent); color: var(--accent); }}
  .grid {{
    display: grid; grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
    gap: 12px;
  }}
  .card {{
    margin: 0; padding: 18px 14px 12px; background: var(--surface);
    border: 1px solid var(--line); border-radius: 18px;
    display: flex; flex-direction: column; align-items: center; gap: 12px;
    transition: transform .18s cubic-bezier(.23,1,.32,1), border-color .18s ease;
  }}
  .card:hover {{ transform: translateY(-2px); border-color: var(--accent); }}
  .glyph {{ color: var(--accent); display: grid; place-items: center; }}
  .glyph svg {{ width: 34px; height: 34px; display: block; }}
  figcaption {{ color: var(--muted); font-size: 11px; letter-spacing: .2px; }}
</style>
</head>
<body>
  <header>
    <div>
      <h1>Graphite &amp; Volt — icons</h1>
      <p class="sub">{len(ICONS)} icons · 24×24 grid · 1.7 stroke · one colour, tinted in app</p>
    </div>
    <button onclick="document.body.classList.toggle('light')">toggle theme</button>
  </header>
  <main class="grid">
{chr(10).join(cards)}
  </main>
</body>
</html>
"""


def readme_md():
    names = "\n".join(f"- `ic_{name}.svg`" for name in ICONS)
    return f"""# Graphite & Volt icon set

Custom icon set drawn for the Auto Clicker app.

- 24 × 24 grid, 1.7 px stroke, round caps and joins
- Single colour (`currentColor` in SVG, black in Android vectors) so the
  Compose `Icon(tint = …)` colour filter recolours every glyph
- Separate SVG source files plus matching Android VectorDrawables in
  `app/src/main/res/drawable/ic_*.xml`
- Regenerate everything with `python design/icons/generate_icons.py`
- Open `preview.html` for a live contact sheet (light/dark toggle)

## Files

{names}

## Android usage

```kotlin
Icon(
    painter = AppIcons.bolt,
    contentDescription = null,
    tint = MaterialTheme.colorScheme.primary,
)
```

`AppIcons` lives in `app/src/main/java/com/example/autoclicker/ui/icons/AppIcons.kt`.
"""


def main():
    DRAWABLE_DIR.mkdir(parents=True, exist_ok=True)
    for name, paths in ICONS.items():
        (SVG_DIR / f"ic_{name}.svg").write_text(svg_for(name, paths), encoding="utf-8")
        (DRAWABLE_DIR / f"ic_{name}.xml").write_text(xml_for(name, paths), encoding="utf-8")
    (SVG_DIR / "preview.html").write_text(preview_html(), encoding="utf-8")
    (SVG_DIR / "README.md").write_text(readme_md(), encoding="utf-8")
    print(f"generated {len(ICONS)} icons")



if __name__ == "__main__":
    main()
