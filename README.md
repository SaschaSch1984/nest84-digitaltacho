# NEST84 DigitalTacho

**Ein GPS-Tacho für Android im schwarz-goldenen NEST84-Design.** Entstanden aus dem privaten SimsonSpeed-Projekt, jetzt als herstellerunabhängige Open-Source-Vorschau.

DigitalTacho is an Android GPS speedometer and offline ride journal, built with Kotlin and Jetpack Compose. The interface is currently German.

## Funktionen / Features

- Digitale und analoge Geschwindigkeitsanzeige mit GPS-Status und Höchstgeschwindigkeit
- Fahrtdauer, Strecke und Durchschnittsgeschwindigkeit
- Lokales Fahrtenbuch mit bearbeitbaren Titeln, Notizen und CSV-/Text-Export
- Gemischrechner für Zweitaktmotoren
- Nachtmodus, Hoch-/Querformat und optional eigenes Hintergrundbild
- Optionales Online-Wetter, standardmäßig deaktiviert
- Optionaler manueller Fahrtensync über einen separat konfigurierten HTTPS-Server; in der Standardversion nicht verfügbar

## Hardware und System / Requirements

| Voraussetzung | Details |
| --- | --- |
| Smartphone | Android 8.0 (API 26) oder neuer, GPS/GNSS und Google Play-Dienste |
| Standort | Genauer Standort für die GPS-Geschwindigkeit; im Freien mit freier Sicht zum Himmel testen |
| Internet | Für den lokalen Tacho und das Fahrtenbuch nicht erforderlich; für Wetter oder bewusst konfigurierten Sync erforderlich |
| Entwicklung | JDK 21, Android Studio mit AGP 9.2.1-Unterstützung, Android SDK 36.1 (API 36, Minor 1) |
| Zubehör | Kein ESP32, OBD-Adapter, zusätzlicher Sensor oder Raspberry Pi erforderlich |

**Sicherheit:** Das Projekt ist eine experimentelle Anzeige, kein geeichter oder zugelassener Fahrzeugtacho. GPS-Ausfälle und Messfehler sind möglich. Nicht während der Fahrt bedienen; fahrzeugseitige Pflichtinstrumente bleiben maßgeblich.

## Build from source

1. Repository klonen und in Android Studio öffnen.
2. JDK 21 sowie das Android SDK (36.1) und passende Build Tools über den SDK Manager installieren.
3. Im Projektordner:

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Unter Windows: `gradlew.bat testDebugUnitTest lintDebug assembleDebug`. Das Debug-APK liegt nach erfolgreichem Build unter `app/build/outputs/apk/debug/`. Es ist kein signiertes Produktionsrelease und ersetzt die bisherige private App nicht automatisch.

**Status:** Öffentlich geprüfte Quellcode-Vorschau auf Basis der echten Version 0.4.9 (7. Oktober 2026). Der ursprüngliche Prüfbericht meldete 31 bestandene Unit-Tests und keine Lintfehler; dies ist keine Aussage über den neuen öffentlichen Stand. Aktuelle Builds und Tests: [GitHub Actions](../../actions). Siehe [TESTING.md](TESTING.md).

## Datenschutz und eigener Sync-Server

Das Fahrtenbuch wird lokal gespeichert. Die öffentliche Standardkonfiguration hat **keinen** Fahrtensync-Endpoint und enthält keine Zugangsdaten. Die App besitzt Netzwerkberechtigung für optionale Funktionen. Details und Grenzen: [PRIVACY.md](PRIVACY.md).

Ein Betreiber kann den Client für einen eigenen, separat abgesicherten, zum Protokoll kompatiblen HTTPS-Server bauen:

```bash
./gradlew assembleDebug -PdigitalTachoSyncBaseUrl=https://example.invalid/
```

Das ist ein nicht erreichbarer Platzhalter – der Betreiber ersetzt ihn durch seinen eigenen Server. Das Serverprojekt und seine Authentifizierung sind nicht Teil dieses Repositories. Eine Sicherheitsprüfung des Backends ist vor produktiver Nutzung erforderlich.

## Mitmachen / Contributing

Fehler, Vorschläge und Verbesserungen sind willkommen: [Issues](../../issues). Bitte keine persönlichen Fahrtdaten, Schlüssel, Fotos oder genauen Standortangaben in Issues oder Pull Requests teilen. Siehe [ROADMAP.md](ROADMAP.md) und [CONTRIBUTING.md](CONTRIBUTING.md).

## Lizenz / License

NEST84-eigener Quellcode und eigene Vektorgrafiken: [MIT](LICENSE). Mitgelieferte Drittbestandteile (Orbitron-Schrift und Gradle-Wrapper) haben eigene Lizenzen, siehe [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md). Android/Google-Play-Dienste und weitere Build-Abhängigkeiten werden separat bezogen und unterliegen ihren jeweiligen Bedingungen. Keine Verbindung zu einem Fahrzeughersteller.

[NEST84 – Ideen bauen. Technik leben.](https://nest84.de/)
