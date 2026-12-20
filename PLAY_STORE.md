# WiFi SriFi – Google Play

Everything needed to publish the app in Play Console. Graphics are in [`play/`](play/).

## App details

| Field | Value |
|---|---|
| Package | `pl.nyorbee.wifisrifi` |
| App name | WiFi SriFi |
| Default language | Polish (pl-PL), second listing: English (en-US) |
| App or game | App |
| Free or paid | Free |
| Category | Tools |
| Tags | Wi-Fi, Network tools |
| Contact e-mail | *(your public developer e-mail)* |
| Website | https://github.com/nyorbee/WiFi_SriFi |
| Privacy policy | https://github.com/nyorbee/WiFi_SriFi/blob/main/PRIVACY.md |

## Store listing – Polski (pl-PL)

**Nazwa (max 30):**
```
WiFi SriFi
```

**Krótki opis (max 80):**
```
Z którym AP jesteś połączony? Nazwa, pasmo, sygnał i odległość na żywo.
```

**Pełny opis (max 4000):**
```
Chodzisz po budynku i chcesz wiedzieć, z którym punktem dostępowym jest połączony telefon? WiFi SriFi pokazuje to na żywo: nazwę AP, pasmo (2,4 / 5 / 6 GHz), siłę sygnału i prędkość połączenia. Działa z każdym producentem, a dla Aruby ma dodatkowy tryb, który przelicza BSSID na MAC przewodowy AP widoczny w panelu.

Każdy AP nadaje kilka SSID na dwóch lub trzech radiach i każde ma własny BSSID. Zwykłe aplikacje Wi-Fi pokazują te adresy, ale nie mówią, do którego fizycznego urządzenia należą. Tu nazywasz AP raz, a aplikacja rozpoznaje go na każdym paśmie i w każdej sieci.

NA ŻYWO
• Nazwa AP, wyraźne oznaczenie pasma, kanał i szerokość kanału, SSID, BSSID i producent
• Sygnał w % i dBm, kolorowy pasek i przybliżona odległość od AP
• Prędkość od routera i do routera, maksymalna prędkość łącza, standard Wi-Fi (4/5/6/6E/7), IP, brama, DNS
• Ostrzeżenie, gdy router przy dobrym sygnale utknie na minimalnej prędkości
• Dźwięk i/lub wibracja przy przełączeniu na inny AP oraz historia przełączeń

W POBLIŻU
• Wszystkie AP w zasięgu z pasmem, sygnałem, odległością i producentem
• Grupowanie po urządzeniu: wszystkie SSID i pasma jednego AP w jednym wierszu
• Dotknij AP, żeby go nazwać – aplikacja podpowie pozostałe BSSID-y tego samego urządzenia

WIĘCEJ
• Wykres sygnału z ostatnich 5 minut z zaznaczonymi przełączeniami
• Zajętość kanałów 2,4 / 5 / 6 GHz
• Monitorowanie w tle z powiadomieniem pokazującym aktualny AP (opcja)
• Wykrywanie „przyklejenia” do słabszego AP (opcja)
• Kafelek w szybkich ustawieniach
• Ekran nie gaśnie podczas obchodu (opcja)
• Eksport, udostępnianie i import listy AP
• Tryb Aruba: MAC przewodowy AP wyliczony z BSSID
• Polski i angielski

PRYWATNOŚĆ
Aplikacja nie ma uprawnienia do internetu, nie ma reklam ani analityki. Nic nie opuszcza telefonu. Uprawnienie do lokalizacji jest potrzebne tylko dlatego, że Android bez niego ukrywa BSSID – aplikacja nie odczytuje twojej pozycji.

Darmowa i open source: github.com/nyorbee/WiFi_SriFi
```

## Store listing – English (en-US)

**Name (max 30):**
```
WiFi SriFi
```

**Short description (max 80):**
```
Which AP are you on? Live name, band, signal and distance for any access point.
```

**Full description (max 4000):**
```
Walking around a building and need to know which access point your phone is connected to? WiFi SriFi shows it live: the AP name, band (2.4 / 5 / 6 GHz), signal strength and link speed. It works with any vendor, and for Aruba there's an extra mode that converts the BSSID back to the AP's wired MAC from your controller panel.

Every AP broadcasts several SSIDs on two or three radios, and each one has its own BSSID. Regular Wi-Fi apps show those addresses but not which physical device they belong to. Here you name an AP once, and the app recognises it on every band and every network.

LIVE
• AP name, a clear band badge, channel and width, SSID, BSSID and vendor
• Signal in % and dBm, a coloured bar and a rough distance to the AP
• Rate from and to the router, max link rate, Wi-Fi standard (4/5/6/6E/7), IP, gateway, DNS
• A warning when the router gets stuck at its minimum rate despite a good signal
• Sound and/or vibration when you roam to another AP, plus a roaming history

NEARBY
• Every AP in range with band, signal, distance and vendor
• Group by device: all SSIDs and bands of one AP in a single row
• Tap an AP to name it – the app suggests the other BSSIDs of the same device

MORE
• Signal chart for the last 5 minutes with every switch marked
• Channel usage on 2.4 / 5 / 6 GHz
• Background monitoring with a notification showing the current AP (optional)
• Sticky-client detection (optional)
• Quick Settings tile
• Keep the screen on during walk-throughs (optional)
• Export, share and import your AP list
• Aruba mode: the AP's wired MAC calculated from the BSSID
• Polish and English

PRIVACY
The app has no internet permission, no ads and no analytics. Nothing leaves your phone. Location permission is needed only because Android hides the BSSID without it – the app never reads your position.

Free and open source: github.com/nyorbee/WiFi_SriFi
```

## Graphics (`play/`)

| Asset | File | Size |
|---|---|---|
| App icon | `play/icon-512.png` | 512×512 |
| Feature graphic | `play/feature-pl.png`, `play/feature-en.png` | 1024×500 |
| Phone screenshots PL | `play/screenshots-pl/1_live.png` … `5_settings.png` | 1080×1920 |
| Phone screenshots EN | `play/screenshots-en/1_live.png` … `5_settings.png` | 1080×1920 |

All screenshots use made-up network names and addresses.

## App content (Policy → App content)

**Privacy policy:** the URL above.

**Ads:** No, the app doesn't contain ads.

**App access:** All functionality is available without special access (no login).

**Target audience:** 18 and over (simplest; the app is a tool for adults and the distance labels contain swearing).

**Content rating (IARC questionnaire):**
- Category: *Utility, Productivity, Communication, or Other*
- Violence, sexuality, gambling, drugs: No
- **Crude language / profanity: Yes.** The distance labels use swear words in both languages ("W chuj blisko", "Far as fuck"). Expect a rating around PEGI 12 / Teen. Answer honestly – an incorrect answer can get the app removed.
- User interaction / sharing content with others: No
- Shares user location with other users: No
- Digital purchases: No

**Data safety:**
- Does your app collect or share any of the required user data types? **No**
  - Wi-Fi details and the AP list are processed only on the device and never transmitted, so under Google's definition they are not "collected".
- Is all of the user data encrypted in transit? – not applicable (nothing is sent)
- Do you provide a way for users to request that their data is deleted? – not applicable

**Government apps / Financial features / Health / News:** No.

## Sensitive permissions

### Location (`ACCESS_FINE_LOCATION`)
No separate declaration is needed: the app does **not** request background location (`ACCESS_BACKGROUND_LOCATION`). Location is only used while the app is open or while the user-started foreground service shows a notification.

### Foreground service (`FOREGROUND_SERVICE_LOCATION`)
Play Console → App content → **Foreground service permissions**. Pick type **Location** and describe:

> When the user turns on "Background monitoring", the app starts a foreground service that reads the current Wi-Fi connection (BSSID, band, signal) every 2 seconds and shows it in a notification. It alerts the user with a sound or vibration when the phone roams to another access point, so the user can walk around a building with the screen off. Android only gives the BSSID to apps that hold location permission, which is why the service type is location. The service is started and stopped by the user (settings switch or the Stop button in the notification). No location coordinates are read and nothing is sent off the device.

**Video:** a short screen recording (upload to YouTube as *unlisted*): open Settings → turn on Background monitoring → show the notification → turn off the screen and walk to another AP (or switch networks) → show the alert / updated notification → tap Stop.

## App signing

In **Setup → App signing**, when creating the first release choose **Use your own key** (export and upload with the PEPK tool, as with TakeTheBluePill). Then the Play version and the GitHub APK share the same signature and update each other.

## Release

1. Android Studio → **Build → Generate Signed App Bundle or APK → Android App Bundle**, your keystore, build variant **release**.
2. Upload `app/release/app-release.aab` to **Testing → Closed testing** (new personal accounts need **12 testers for 14 days** before production; reuse the "testy" tester list).
3. Release name: `3.0 (30)`.
4. Release notes:

```
<pl-PL>
Pierwsze wydanie w Google Play. W zakładce W pobliżu wszystkie SSID i pasma jednego AP mogą być w jednym wierszu, w obu trybach.
</pl-PL>
<en-US>
First release on Google Play. Nearby can group all SSIDs and bands of one AP into a single row, in both modes.
</en-US>
```

5. After 14 days: **Production → Create new release**, promote the same build.

Bump `versionCode` in `app/build.gradle` before every upload – Play rejects a code it has already seen.
