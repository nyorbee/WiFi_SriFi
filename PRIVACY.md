# WiFi SriFi – Privacy Policy

*Last updated: 21 December 2026*

WiFi SriFi is a free, open-source app made by an independent developer (nyorbee / IT Guy). This policy explains what the app does with your data. The short version: **nothing leaves your phone, except when you run the optional speed test yourself.**

## The developer collects nothing

- The app contains no ads, analytics, crash reporting or any third-party libraries.
- There are no accounts and no sign-in.
- The developer receives no data of any kind from the app.
- The app connects to the Internet **only** when you tap *Start* in the Speed test tab. Everything else works offline.

## Speed test (optional) – Measurement Lab (M-Lab)

The speed test is run by [Measurement Lab (M-Lab)](https://www.measurementlab.net/), an open Internet research platform, using its NDT7 test. Before the first test the app asks for your consent. When you run a test:

- the app asks M-Lab's Locate service for the nearest test server and then downloads and uploads test data to it for about 20 seconds;
- **M-Lab receives your public IP address** (assigned by your Internet provider) together with the test results (speed, latency, technical TCP statistics) and the app name and version;
- **M-Lab publishes this data in an open research database and keeps it indefinitely.** Location is derived from the IP address, to roughly city level. See the [M-Lab privacy policy](https://www.measurementlab.net/privacy/);
- WiFi SriFi does **not** send network names (SSID), AP addresses (BSSID), your AP list, GPS position or any device identifiers;
- the result is also saved in the app's test history on your phone, together with the AP name, band and signal at the time of the test.

If you don't want this, simply don't use the speed test – the rest of the app never connects to the Internet.

## What the app reads on your phone, and why

| What | Why | Where it stays |
|---|---|---|
| Wi-Fi connection details (BSSID, SSID, frequency, signal, link speed, IP, gateway, DNS) | To show which access point you're connected to | Only on the screen, in memory |
| Nearby Wi-Fi networks (Wi-Fi scan results) | The Nearby list, channel usage and sticky-client warning | Only in memory |
| Location permission | Android only gives apps the BSSID and Wi-Fi scan results when location permission is granted and location is turned on. The app **never reads your GPS position or coordinates** | – |
| Your AP list (names you give to access points) and settings | So the app remembers your names and options | In the app's private storage on your phone |
| Speed test history | So you can compare results between APs and bands | In the app's private storage on your phone |

If you turn on **background monitoring**, the app runs a foreground service with a visible notification to keep reading the Wi-Fi connection while the screen is off. It stops when you turn the option off or tap *Stop* in the notification.

## Files you export

When you export or share your AP list, the app writes a plain text file to your Downloads folder or hands it to the app you pick in the share menu. What happens to it after that is up to you. Import only reads the file you choose.

## Deleting your data

Clearing the app's data or uninstalling the app removes your AP list, speed test history and settings. Data already published by M-Lab is governed by the M-Lab privacy policy.

## Children

The app is not directed at children and does not knowingly collect any data from anyone.

## Changes

If this policy changes, the new version will be published here with a new date.

## Contact

GitHub: [github.com/nyorbee/WiFi_SriFi](https://github.com/nyorbee/WiFi_SriFi) (open an issue)

---

# WiFi SriFi – Polityka prywatności

*Ostatnia aktualizacja: 21 grudnia 2026*

WiFi SriFi to darmowa aplikacja open source tworzona przez niezależnego autora (nyorbee / IT Guy). W skrócie: **nic nie opuszcza twojego telefonu, chyba że sam uruchomisz opcjonalny test prędkości.**

## Autor niczego nie zbiera

- Aplikacja nie zawiera reklam, analityki, raportów o błędach ani bibliotek firm trzecich.
- Nie ma kont ani logowania.
- Autor nie otrzymuje z aplikacji żadnych danych.
- Aplikacja łączy się z internetem **wyłącznie** po naciśnięciu *Start* w zakładce Test. Wszystko inne działa offline.

## Test prędkości (opcjonalny) – Measurement Lab (M-Lab)

Test wykonuje [Measurement Lab (M-Lab)](https://www.measurementlab.net/), otwarta platforma badawcza, testem NDT7. Przed pierwszym testem aplikacja prosi o zgodę. Podczas testu:

- aplikacja pyta usługę Locate M-Lab o najbliższy serwer, a potem przez ok. 20 sekund pobiera i wysyła do niego dane testowe;
- **M-Lab otrzymuje twój publiczny adres IP** (nadany przez operatora) razem z wynikiem testu (prędkość, opóźnienie, techniczne statystyki TCP) oraz nazwą i wersją aplikacji;
- **M-Lab publikuje te dane w otwartej bazie badawczej i przechowuje je bezterminowo.** Lokalizacja jest wyliczana z adresu IP, z dokładnością mniej więcej do miasta. Zobacz [politykę prywatności M-Lab](https://www.measurementlab.net/privacy/);
- WiFi SriFi **nie** wysyła nazw sieci (SSID), adresów AP (BSSID), twojej listy AP, pozycji GPS ani identyfikatorów urządzenia;
- wynik zapisuje się też w historii testów na telefonie, razem z nazwą AP, pasmem i sygnałem z chwili testu.

Jeśli tego nie chcesz, po prostu nie korzystaj z testu – reszta aplikacji nigdy nie łączy się z internetem.

## Co aplikacja odczytuje w telefonie i po co

| Co | Po co | Gdzie zostaje |
|---|---|---|
| Dane połączenia Wi-Fi (BSSID, SSID, częstotliwość, sygnał, prędkość, IP, brama, DNS) | Żeby pokazać, z którym punktem dostępowym jesteś połączony | Tylko na ekranie, w pamięci |
| Sieci w pobliżu (wyniki skanowania Wi-Fi) | Lista „W pobliżu”, zajętość kanałów, ostrzeżenie o przyklejeniu | Tylko w pamięci |
| Uprawnienie do lokalizacji | Android udostępnia aplikacjom BSSID i wyniki skanowania tylko przy przyznanej lokalizacji i włączonej lokalizacji. Aplikacja **nigdy nie odczytuje pozycji GPS ani współrzędnych** | – |
| Twoja lista AP (nazwy nadane punktom dostępowym) i ustawienia | Żeby aplikacja pamiętała nazwy i opcje | W prywatnej pamięci aplikacji na telefonie |
| Historia testów prędkości | Żeby porównywać wyniki między AP i pasmami | W prywatnej pamięci aplikacji na telefonie |

Po włączeniu **monitorowania w tle** aplikacja uruchamia usługę pierwszoplanową z widocznym powiadomieniem, żeby czytać połączenie Wi-Fi przy wygaszonym ekranie. Kończy się po wyłączeniu opcji albo dotknięciu *Zatrzymaj* w powiadomieniu.

## Eksportowane pliki

Przy eksporcie lub udostępnianiu listy AP aplikacja zapisuje zwykły plik tekstowy w folderze Pobrane albo przekazuje go aplikacji wybranej w menu udostępniania. Co dalej się z nim dzieje, zależy od ciebie. Import odczytuje tylko wskazany przez ciebie plik.

## Usuwanie danych

Wyczyszczenie danych aplikacji lub jej odinstalowanie usuwa listę AP, historię testów i ustawienia. Dane opublikowane już przez M-Lab podlegają polityce prywatności M-Lab.

## Dzieci

Aplikacja nie jest skierowana do dzieci i od nikogo nie zbiera danych.

## Zmiany

Jeśli polityka się zmieni, nowa wersja pojawi się tutaj z nową datą.

## Kontakt

GitHub: [github.com/nyorbee/WiFi_SriFi](https://github.com/nyorbee/WiFi_SriFi) (zgłoś issue)
