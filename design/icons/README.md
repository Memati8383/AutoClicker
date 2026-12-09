# Graphite & Volt icon set

Custom icon set drawn for the Auto Clicker app.

- 24 × 24 grid, 1.7 px stroke, round caps and joins
- Single colour (`currentColor` in SVG, black in Android vectors) so the
  Compose `Icon(tint = …)` colour filter recolours every glyph
- Separate SVG source files plus matching Android VectorDrawables in
  `app/src/main/res/drawable/ic_*.xml`
- Regenerate everything with `python design/icons/generate_icons.py`
- Open `preview.html` for a live contact sheet (light/dark toggle)

## Files

- `ic_control.svg`
- `ic_sliders.svg`
- `ic_info.svg`
- `ic_play.svg`
- `ic_stop.svg`
- `ic_bolt.svg`
- `ic_check.svg`
- `ic_chevron_right.svg`
- `ic_expand_more.svg`
- `ic_close.svg`
- `ic_shield.svg`
- `ic_overlay.svg`
- `ic_timer.svg`
- `ic_gauge.svg`
- `ic_layers.svg`
- `ic_add.svg`
- `ic_remove.svg`
- `ic_settings.svg`
- `ic_sun.svg`
- `ic_moon.svg`
- `ic_globe.svg`
- `ic_help.svg`
- `ic_feedback.svg`
- `ic_instagram.svg`
- `ic_github.svg`
- `ic_mail.svg`
- `ic_folder.svg`
- `ic_code.svg`
- `ic_share.svg`
- `ic_logout.svg`
- `ic_send.svg`

## Android usage

```kotlin
Icon(
    painter = AppIcons.bolt,
    contentDescription = null,
    tint = MaterialTheme.colorScheme.primary,
)
```

`AppIcons` lives in `app/src/main/java/com/example/autoclicker/ui/icons/AppIcons.kt`.
