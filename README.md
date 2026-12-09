<div align="center">

<img src="design/appicon/png/ic_launcher_192.png" width="96" alt="Auto Clicker"/>

# Auto Clicker

**Android için hassas otomatik tıklama aracı**

Erişilebilirlik servisi üzerinden çalışan, tek veya çoklu hedefe sıralı tıklama yapan; yüzen paneli, ince aralık ayarları ve dahili CPS testiyle gelen bir otomasyon uygulaması.

[![Sürüm](https://img.shields.io/badge/s%C3%BCr%C3%BCm-v1.2-C9F55C?style=flat-square)](https://github.com/Memati8383/AutoClicker/releases/latest)
[![Lisans](https://img.shields.io/badge/lisans-MIT-3DA639?style=flat-square)](LICENSE)
[![API](https://img.shields.io/badge/API-24%2B-4C8BF5?style=flat-square)](#gereksinimler)
[![Platform](https://img.shields.io/badge/platform-Android-3DDC84?style=flat-square)](#)
[![Dil](https://img.shields.io/badge/dil-TR%20%2F%20EN-8E8E93?style=flat-square)](#)

[APK indir](https://github.com/Memati8383/AutoClicker/releases/latest) · [Özellikler](#özellikler) · [Kurulum](#kurulum) · [Kullanım](#kullanım) · [Derleme](#derleme)

</div>

---

## Ekran Görüntüleri

<div align="center">

| Kontrol | Ayarlar | CPS Testi |
| :---: | :---: | :---: |
| <img src="docs/screenshots/01-kontrol.png" width="220"/> | <img src="docs/screenshots/02-ayarlar.png" width="220"/> | <img src="docs/screenshots/03-cps-canli.png" width="220"/> |
| Başlat/durdur, canlı tık sayacı ve izin durumu | Mod, aralık, hızlı seçim ve durdurma koşulu | Canlı ölçüm, kalan süre ve ilerleme halkası |

| CPS Sonucu | Bilgi & Destek | Açık Tema |
| :---: | :---: | :---: |
| <img src="docs/screenshots/04-cps-sonuc.png" width="220"/> | <img src="docs/screenshots/05-bilgi.png" width="220"/> | <img src="docs/screenshots/06-acik-tema.png" width="220"/> |
| Ortalama CPS, hız kademesi ve kalıcı rekor | Kurulum adımları, kullanım ve bağlantılar | Graphite & Volt temasının açık varyantı |

| Yüzen Panel | | |
| :---: | :---: | :---: |
| <img src="docs/screenshots/07-yuzen-panel.png" width="220"/> | | |
| Uygulama üstünde kalan, sürüklenebilir kontrol paneli | | |

</div>

---

## Özellikler

| | |
| --- | --- |
| **Tek hedef** | Belirlediğin tek noktaya seçtiğin aralıkla tıklar. |
| **Çoklu hedef** | Sınırsız nokta ekle; tıklamalar sırayla hedefler arasında döner. |
| **Yüzen panel** | Uygulama kapalıyken de ekranda kalır; başlat, durdur, ayar ve kapat düğmeleri tek dokunuşta. |
| **Hassas aralık** | Milisaniye, saniye veya dakika cinsinden ayar; 0.1s – 5s arası hızlı seçim çipleri. |
| **Durdurma koşulu** | Süresiz, belirli süre veya belirli tıklama sayısı sonunda otomatik durur. |
| **CPS testi** | 5 / 10 / 20 saniyelik pencerelerde dokunma hızını ölçer; canlı CPS, kalan süre, hız kademesi ve kalıcı en iyi skor. |
| **Tema** | Koyu ve açık tema; sistem temasını izler, seçim kalıcıdır. |
| **Dil** | Türkçe ve İngilizce; tüm metinler tek yerden yönetilir. |
| **Geri bildirim** | Dokunuşlarda haptik, durum geçişlerinde kısa animasyonlar; sistem animasyonları kapalıysa süreler sıfırlanır. |

---

## Kurulum

1. [Son sürüm APK'yı indir](https://github.com/Memati8383/AutoClicker/releases/latest).
2. Telefonda **Ayarlar → Güvenlik → Bilinmeyen kaynaklardan yükle** seçeneğini aç.
3. APK'yı açıp kur.
4. Uygulamayı başlat ve izin adımlarını tamamla.

> Uygulama Play Store'da yayınlanmadığı için imzalı APK doğrudan dağıtılır.

### Gereksinimler

- Android 7.0 veya üzeri (API 24+)
- **Erişilebilirlik servisi** izni — tıklamaları gerçekleştirmek için
- **Ekran üstünde görüntüleme (overlay)** izni — yüzen panel için

---

## Kullanım

1. **Erişilebilirlik servisini aç** — Ayarlar → Erişilebilirlik → Auto Clicker.
2. **Overlay iznini ver** — Kontrol ekranındaki "Ekran Üstü" kartından.
3. **Yüzen paneli aç** — Ana ekrandaki anahtar ile.
4. **Hedefi belirle** — Tek hedefte işareti istediğin noktaya sürükle; çoklu hedefte panelden yeni nokta ekle.
5. **Hızı ayarla** — Ayarlar sekmesinden aralık birimini ve değerini seç.
6. **Başlat** — Paneldeki oynat düğmesine bas; sayaç canlı olarak artar.

### CPS testi

Alt menüdeki **CPS** sekmesinden 5, 10 veya 20 saniyelik bir pencere seç ve alana dokun. Sayaç ilk dokunuşta başlar; süre dolunca ortalama CPS, tık sayısı ve hız kademesi gösterilir. En iyi skor cihazda saklanır.

---

## Teknik

| Bileşen | Teknoloji |
| --- | --- |
| Dil | Kotlin |
| Arayüz | Jetpack Compose, Material 3 |
| Tıklama motoru | `AccessibilityService` + `GestureDescription.dispatchGesture` |
| Yüzen panel | `WindowManager` overlay + Compose |
| Durum yönetimi | `ViewModel`, `StateFlow`, `SharedPreferences` |
| Tasarım | Graphite & Volt — koyu grafit yüzeyler, volt-lime aksan, monospace sayılar |
| Minimum SDK | 24 (Android 7.0) |
| Hedef SDK | 36 |

### Proje yapısı

```
app/src/main/java/com/example/autoclicker/
├── MainActivity.kt                     # Kök layout, alt menü, tema/dil
├── AutoClickerViewModel.kt             # Ayarlar, izinler, tıklama durumu
├── AutoClickerAccessibilityService.kt  # Jest tabanlı tıklama motoru
├── FloatingOverlayService.kt           # Yüzen kontrol paneli
├── AppState.kt                         # Paylaşılan durum
├── Lang.kt                             # TR / EN metinleri
└── ui/
    ├── components/Common.kt            # Kart, çip, stepper, başlık bileşenleri
    ├── icons/AppIcons.kt               # SVG tabanlı ikon seti
    ├── screens/                        # Kontrol, Ayarlar, CPS, Bilgi
    └── theme/                          # Renk, tipografi, hareket
design/
├── icons/generate_icons.py             # İkon üretimi (SVG + VectorDrawable)
└── appicon/generate_app_icon.py        # Launcher ikonu üretimi
```

---

## Derleme

```bash
git clone https://github.com/Memati8383/AutoClicker.git
cd AutoClicker

# Hata ayıklama APK'sı
./gradlew assembleDebug

# İmzalı sürüm APK'sı
./gradlew assembleRelease
```

Çıktılar:

- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release.apk`

---

## SSS

**Tıklamalar çalışmıyor.**
Erişilebilirlik servisinin açık olduğunu doğrula. Bazı üreticiler (MIUI, ColorOS vb.) yeniden başlatma veya güncelleme sonrası servisi kapatır; ayardan tekrar etkinleştir.

**Yüzen panel görünmüyor.**
Ekran üstünde görüntüleme izni verilmemiş olabilir. Kontrol ekranındaki "Ekran Üstü" kartından izni aç.

**CPS testim rekoru kaydetmiyor.**
Skor yalnızca önceki en iyi değerden yüksekse güncellenir. Uygulama verilerini temizlemek kaydı da siler.

---

## Lisans

Bu proje [MIT lisansı](LICENSE) ile lisanslanmıştır.

<div align="center">
<sub>Graphite & Volt tasarım diliyle geliştirildi.</sub>
</div>
