# Nixie Client 2.0.0

Fabric-Client-Mod für Minecraft Java 1.21.11 (Java 21). Rechte Shift öffnet das NXY-Menü.

Server: **NXY SMP – nxysmp.penguhost.com**

## Neue 2.0-Funktionen
- Cosmetics: Farbthemen, Partikel-Trails, Treffer-Effekte und stilisierte Flügel-HUD-Cosmetics.
- Clientseitiges Haustier: auswählbare Begleiter, Alter und Bindungswert. Es wächst lokal pro Spielminute, solange das Haustier-Modul aktiv ist.
- Streamer-Modus: blendet Koordinaten aus und bietet eine Einstellung für Pay-Hinweise. Eine zuverlässige Erkennung fremder `/pay`-Transaktionen setzt Chat-/Serverdaten voraus und wird hier nicht vorgetäuscht.
- Auction-House-Hinweis `/ah` und Ranglisten-Hinweis. Reale Angebote, Käufe und globale Ranglisten können nur vom Server geliefert werden; diese Mod erfindet keine Serverdaten.
- Einstellbare Module und Tastenbelegung; Konfiguration in `config/nixie-client.properties`.

## Installation
1. Minecraft Java 1.21.11 mit Fabric Loader und Fabric API installieren.
2. Die Datei `nixie-client-2.0.0.jar` aus `build/libs` in den `mods`-Ordner legen.
3. Mit Java 21 starten.

## Build
Mit Gradle 9.2.1 und Java 21: `gradle build`. Die fertige Mod liegt in `build/libs`.
