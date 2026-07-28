# ADR-001: Neuaufbau, Projektstruktur und Versionsstand

Status: akzeptiert (Phase 1)

## Kontext

Die Vorgaengerversionen scheiterten wiederholt am Build. Root-Cause-Analyse:

1. **ZIP-im-Repository-Workflow**: Das Projektarchiv wurde im CI entpackt, ohne den
   alten Ordner zu loeschen. Ergebnis: verschachtelte Quellduplikate und
   `Redeclaration`-Fehler ueber mehrere Versionen hinweg.
2. **Einzelmodul ohne Standard-Gradle-Struktur**: Fehler (z. B. Trailing-Lambda-
   Signaturen) waren statisch schwer zu finden und fielen erst im CI auf.
3. **ZIP-Auslieferung** mit teils zu langen Pfaden (Windows MAX_PATH).

## Entscheidung

- Quellcode liegt **direkt im Repository** (kein ZIP, kein Entpack-Schritt im Workflow).
- **Multi-Modul-Struktur** nach Clean Architecture:
  - `core:model` -- reines JVM-Modul: Datenmodelle, `UiModeResolver`,
    `PerformanceClassifier`. Ohne Android-Abhaengigkeiten -> alle Geraeteprofile
    sind ohne Emulator unit-testbar.
  - `core:device` -- Android-Implementierung der Erkennung (UiModeManager,
    Systemfeatures, InputDevices, MediaCodecList) + DataStore-Einstellungen.
  - `core:designsystem` -- Theme und Markenfarben.
  - `app` -- Shells (TV / Touch / Large), Navigation, ViewModel, Manifest.
- **Version Catalog** mit festgepinnten, kompatiblen Versionen:

  | Komponente | Version | Begruendung |
  |---|---|---|
  | Gradle | 8.10.2 | empfohlene Version fuer AGP 8.7.x |
  | AGP | 8.7.3 | stabil, kompatibel mit compileSdk 35 |
  | Kotlin | 2.0.21 | stabil; Compose-Compiler ist Kotlin-Plugin |
  | KSP | 2.0.21-1.0.28 | exakt zur Kotlin-Version passend |
  | Hilt | 2.52 | KSP-Unterstuetzung fuer Kotlin 2.0.x |
  | Compose BOM | 2024.12.01 | stabiler Stand, Material 3 + WindowSizeClass |
  | Navigation Compose | 2.8.5 | stabil |
  | DataStore | 1.1.1 | stabil |
  | tv-material | 1.0.0 | gepinnt, Einsatz ab Phase 4 |

- R8/Minify bleibt bis Phase 9 deaktiviert (Stabilitaet vor Optimierung).
- GMS-Erkennung ohne GMS-Bibliothek (reine Paketpruefung + `<queries>`), damit
  Fire TV ohne Google Play Services vollstaendig funktioniert.

## Konsequenzen

- Der CI-Workflow prueft vor jedem Build auf doppelte Klassendateien.
- Die APK wird vor den Tests gebaut; Tests und Lint blockieren das Artefakt nicht.
- Neue Quellen/Features werden als weitere Module ergaenzt (siehe Master-Plan Phase 2 ff.).
