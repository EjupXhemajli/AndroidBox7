# EXIPTV 3.2.0 einspielen - Schritt fuer Schritt

Dieses Paket enthaelt alles Noetige:

- Ordner `EXIPTV`  -> der komplette App-Quellcode (Phase 3)
- `.github/workflows/main.yml` -> der Bau-Workflow (zeigt Fehler jetzt im Klartext)
- diese Anleitung

## Schritt 1: ZIP entpacken

Rechtsklick auf die ZIP-Datei -> "Alle extrahieren".

## Schritt 2: Quellcode hochladen

1. Im Browser das GitHub-Repository oeffnen (AndroidBox7).
2. Oben rechts auf **Add file -> Upload files** klicken.
3. Aus dem entpackten Paket den kompletten Ordner **EXIPTV** in das
   Browserfenster ziehen (den Ordner selbst, nicht nur seinen Inhalt).
4. Unten auf den gruenen Knopf **Commit changes** klicken.
5. Warten, bis der Upload fertig ist (kann bei ~160 Dateien eine Minute dauern).

Vorhandene alte Dateien werden dabei automatisch ueberschrieben.
Nichts muss vorher geloescht werden.

## Schritt 3: Workflow-Datei ersetzen

1. Im Repository auf den Ordner **.github** klicken, dann **workflows**,
   dann auf **main.yml**.
2. Oben rechts auf das **Stift-Symbol** (Edit) klicken.
3. Alles markieren (Strg+A) und loeschen.
4. Aus dem entpackten Paket die Datei `.github/workflows/main.yml` mit dem
   **Editor** (Rechtsklick -> Oeffnen mit -> Editor) oeffnen, alles kopieren
   (Strg+A, Strg+C) und im Browser einfuegen (Strg+V).
5. Oben rechts auf **Commit changes** klicken.

## Schritt 4: Ergebnis pruefen

1. Oben im Repository auf den Reiter **Actions** klicken.
2. Den obersten Lauf anklicken und warten (ca. 3-6 Minuten).

**Wenn der Lauf GRUEN ist:**
Unten unter "Artifacts" auf **EXIPTV-debug-apk** klicken -> die APK wird
heruntergeladen und kann auf dem Geraet installiert werden.

**Wenn der Lauf ROT ist:**
Links auf **build** klicken, dann auf den Schritt
**"Compile-Fehler anzeigen"**. Dort stehen die Fehler im Klartext
(wenige Zeilen). Davon bitte einen Screenshot machen und mir schicken -
dann behebe ich genau diese Stellen.
