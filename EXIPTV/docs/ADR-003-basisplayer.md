# ADR-003: Basisplayer (Phase 3)

Status: akzeptiert

## Entscheidungen

1. **Media3 1.5.1** (exoplayer, exoplayer-hls, ui), gepinnt und kompatibel mit
   compileSdk 35 / Kotlin 2.0.21.
2. **PlayerController als Hilt-Singleton**: Der ExoPlayer lebt oberhalb der
   Compose-Navigation. PlayerView wird nur an- und abgedockt (`onRelease`),
   dadurch ueberlebt der Stream Shell-, Eingabe- und Fenstergroessenwechsel.
   Freigabe ausschliesslich bei `isFinishing` in `MainActivity.onDestroy`.
3. **Lazy-Erzeugung des Players**: entsteht erst bei der ersten Wiedergabe
   (Ruecksicht auf Low-End-Geraete beim App-Start).
4. **Streamformat-Erkennung in `core:source`** (reines JVM, 6 Tests) und
   expliziter MIME-Type am MediaItem: verhindert Fehlklassifikation bei URLs
   mit Query-Parametern (z. B. `?token=abc.ts`).
5. **Zapping ueber die Media3-Playlist**: Der Senderklick uebergibt die ganze
   Gruppe mit Startindex; Vor/Zurueck (Touch, D-Pad, Mediatasten) wechseln den
   Sender ohne eigene Zapping-Logik. Kanal-Hoch/Runter-Tasten und Mini-EPG
   folgen in Phase 4 mit der eigenen Playersteuerung.
6. **Fehlerbehandlung nach Fehlerklassen** (PlaybackException.errorCode) mit
   deutschen Meldungen und Retry; RTSP wird erkannt und sauber abgelehnt
   statt kryptisch zu scheitern.
7. **TV-Dateibrowser**: einfacher rekursiver Browser mit D-Pad-Fokus fuer
   Fire TV/Boxen ohne Dokument-Picker. READ_EXTERNAL_STORAGE nur bis API 32
   (maxSdkVersion); ab API 33 bleibt SAF der Weg. Bewusste Einschraenkung,
   kein MANAGE_EXTERNAL_STORAGE (Play-Richtlinien, Angriffsflaeche).
