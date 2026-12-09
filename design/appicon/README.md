# Launcher icon

Graphite & Volt app icon, generated from a single script.

| File | Purpose |
| --- | --- |
| `generate_app_icon.py` | Source of truth: writes SVG, VectorDrawables and legacy WebP bitmaps |
| `ic_launcher.svg` | Full icon (rounded square) for previews and reuse |
| `ic_launcher_foreground.svg` | Adaptive foreground layer only |
| `ic_launcher_monochrome.svg` | Themed icon layer (Android 13+) |
| `preview.html` | Contact sheet at launcher sizes, dark and light |
| `png/` | Rendered previews (48–512 px) used by `preview.html` |

```bash
python design/appicon/generate_app_icon.py
```

Writes:

- `res/drawable/ic_launcher_background.xml`
- `res/drawable/ic_launcher_foreground.xml`
- `res/drawable/ic_launcher_monochrome.xml`
- `res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher{,_round}.webp`
