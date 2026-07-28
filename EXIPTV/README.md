# EXIPTV

Nativer Android-IPTV-Player (Kotlin, Jetpack Compose, spaeter Media3) mit
automatischer Geraeteerkennung und adaptiver Bedienung fuer Smartphone, Tablet,
Android TV, Google TV, Fire TV, TV-Boxen und Chromebooks.

**Projektstand: Phase 3** -- kompilierbares Multi-Modul-Grundgeruest mit dem
Schwerpunkt aus Kapitel 5 des Master-Prompts (Geraeteerkennung und adaptive Shells).

## Enthalten (Phase 1)

- `DeviceCapabilityManager`: Erkennung ueber reale Geraetefaehigkeiten
  (UiModeManager, Leanback/Fire-TV/Google-TV/ARC-Systemfeatures, registrierte
  InputDevices, ActivityManager, MediaCodecList). Reagiert zur Laufzeit auf
  An-/Abstecken von Fernbedienung, Tastatur, Maus und Gamepad.
- `UiModeResolver` + `PerformanceClassifier` als **reine, unit-getestete Logik**
  (19 Tests, ohne Emulator lauffaehig).
- Drei adaptive Shells: **TV** (D-Pad, sichtbarer Fokus, Overscan-Abstaende,
  Zurueck -> Startseite), **Smartphone** (Bottom Navigation),
  **Large/Hybrid** (Navigation Rail fuer Tablet, Foldable, Desktop, Hybrid).
- `InputModeController`: verfolgt die zuletzt aktive Eingabemethode
  (Touch/D-Pad/Tastatur/Maus/Gamepad) ueber die Activity-Dispatch-Ebene.
- Einstellungen -> **Geraet und Bedienung**: zeigt das erkannte Profil
  (inkl. HEVC/AV1/VP9-Hardwaredecoder, PiP, Google Play Services) und erlaubt
  die manuelle Ueberschreibung des Oberflaechenmodus (persistiert via DataStore).
- Fire-TV-tauglich: keine GMS-Abhaengigkeit, Leanback- und Touch-Features optional.

## Build (ausschliesslich GitHub Actions)

1. Repository-Inhalt committen und pushen (siehe unten).
2. Der Workflow `.github/workflows/android-ci.yml` startet automatisch.
3. Artefakt **EXIPTV-debug-apk** unter "Actions -> Lauf -> Artifacts" herunterladen.

### In ein GitHub-Repository bringen

```bash
git init
git add -A
git commit -m "EXIPTV 3.0.0 - Phase 1: Grundgeruest mit Geraeteerkennung"
git branch -M main
git remote add origin https://github.com/<BENUTZER>/<REPO>.git
git push -u origin main --force
```

Wichtig bei Browser-Upload statt git: Der Ordner `.github` (fuehrender Punkt)
wird beim Drag-and-Drop unter Windows haeufig uebersprungen -- danach im
GitHub-Webeditor pruefen, dass `.github/workflows/android-ci.yml` vorhanden ist.
Der Workflow setzt `chmod +x gradlew` selbst, ein verlorenes Executable-Bit ist
daher unkritisch.

## Struktur

```text
app                  Shells (TV/Touch/Large), Navigation, ViewModel, Manifest
core/model           Datenmodelle + reine Entscheidungslogik (JVM, unit-getestet)
core/device          Android-Geraeteerkennung, InputModeController, DataStore
core/designsystem    Theme und Markenfarben
docs                 Architekturentscheidungen (ADR)
```

## Enthalten (Phase 2)

- `core:source` (reines JVM-Modul, 21 Unit-Tests): toleranter M3U-Parser
  (url-tvg/x-tvg-url, #EXTGRP, tvg-chno, BOM/CRLF, EXTVLCOPT/KODIPROP werden
  uebersprungen, Deduplizierung), Xtream-Erkennung aus get.php-/player_api-Links
  inkl. prozentkodierter Zugangsdaten, robuste player_api-Auswertung
  (Zahlen als String ODER Number), HTTP-Fetcher mit Timeout und Groessenlimit.
- `core:data`: Room-Datenbank (Quellen + Sender, ON DELETE CASCADE),
  `SourceRepository` mit vollstaendiger Importpipeline und Statusverwaltung.
  Eingefuegter M3U-Text wird als interne Datei gespeichert (SQLite-Cursor-Limit).
- Quellen-Verwaltung in der App: vier Eingabewege (URL mit Xtream-Autoerkennung,
  Xtream-Zugangsdaten mit Anmeldepruefung, Text einfuegen, Datei via
  Systemdateiauswahl mit dauerhafter Berechtigung). Status, Senderanzahl,
  Fehleranzeige, Aktualisieren und Loeschen je Quelle.
- Live-Senderliste nach Gruppen, per Touch und D-Pad bedienbar (Fokusrahmen).
- Die EPG-URL (url-tvg bzw. xmltv.php) wird bereits je Quelle gespeichert und
  in Phase 4 (EPG) ausgewertet.

## Enthalten (Phase 3)

- `core:player`: Media3 1.5.1 mit Singleton-`PlayerController` -- der laufende
  Stream ueberlebt Navigations-, Eingabe- und Konfigurationswechsel
  (Akzeptanzkriterien 6-8 der Geraeteanpassung). HTTP-Quelle mit User-Agent,
  Timeouts und protokolluebergreifenden Redirects.
- Streamformat-Erkennung als reine JVM-Logik (`StreamFormatDetector`, 6 Tests):
  HLS (.m3u8), DASH (.mpd), RTSP (mit klarer Fehlermeldung), sonst
  progressiv (deckt Xtream-.ts ab). MIME-Type wird explizit gesetzt,
  damit ExoPlayer nicht raten muss.
- Vollbild-Player: Sendername-Overlay, Puffer-Anzeige, deutsche Fehlermeldungen
  nach Fehlerklasse (Netz, HTTP, Format, Decoder, Live-Fenster) mit
  "Erneut versuchen". Zurueck stoppt und fuehrt zur Liste.
- Zapping: Ein Senderklick startet die ganze Gruppe als Playlist --
  Vor/Zurueck in der Playersteuerung wechseln den Sender.
- Eingebauter, D-Pad-bedienbarer Dateibrowser fuer Fire TV und Boxen ohne
  Systemdateiauswahl (Laufzeitberechtigung bis API 32), zusaetzlich zur SAF-Auswahl.
- Player wird nur beim echten Beenden der App freigegeben (isFinishing),
  nicht bei Konfigurationswechseln.

## Naechste Phasen (Master-Plan)

- Phase 4: Live-TV-Feinschliff (Mini-EPG, Senderliste im Player, Zifferwahl),
  XMLTV-EPG, Compose for TV (tv-material bereits gepinnt)
- Phase 5 ff.: Stabilisierung, VOD, Timeshift/DVR, Sicherheit, Release
