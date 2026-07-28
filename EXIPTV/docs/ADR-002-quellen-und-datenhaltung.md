# ADR-002: Quellenverwaltung und Datenhaltung (Phase 2)

Status: akzeptiert

## Entscheidungen

1. **Parser und Xtream-Logik als reines JVM-Modul** (`core:source`), analog zu
   ADR-001: vollstaendig ohne Emulator testbar (21 Unit-Tests).
2. **Room 2.6.1 via KSP** (`core:data`): bewaehrte Kombination mit
   Kotlin 2.0.21 / KSP 2.0.21-1.0.28. `exportSchema = false` bis Phase 9.
3. **OkHttp 4.12.0 + kotlinx-serialization-json 1.7.3** statt Retrofit:
   weniger Abhaengigkeiten, elementbasierte JSON-Auswertung, weil Xtream-Server
   Zahlen mal als String, mal als Number liefern.
4. **Kein org.json**: ist im JVM-Unit-Test nur ein Stub (Lehre aus dem Altprojekt).
5. **Eingefuegter M3U-Text wird als interne Datei gespeichert**, nicht als
   TEXT-Spalte: SQLite-CursorWindow (2 MB) wuerde grosse Playlists beim Lesen
   crashen lassen.
6. **`usesCleartextTraffic=true`**: IPTV-Portale und -Streams sind ueberwiegend
   http://; ohne das Flag blockiert Android 9+ jede Verbindung.
7. **Xtream-Streamcontainer vorerst fest `.m3u8`** (HLS); ein einstellbares
   Ausgabeformat (ts/m3u8) folgt mit dem Player in Phase 3.
8. **Dateiauswahl ueber SAF** mit `takePersistableUriPermission`; ein eigener
   Dateibrowser fuer Fire TV/Boxen ohne Dokument-Picker folgt in Phase 3.
