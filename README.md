# App-Zügel – Der Zeitsperr-Kaiser (v0.1)

Kotlin/Android 12. Blockiert ausgewählte Apps für eine vordefinierte Dauer (15m–24h).
Der Zugriffsdienst (Accessibility) erkennt App-Starts und legt eine Vollbild-Sperre drüber.

## Build
1. Öffne das Projekt in **Android Studio (Giraffe/Koala+)**
2. Lass Gradle syncen, dann **Build > Build APK(s)**
3. Installiere die APK auf deinem Gerät (Android 12)

## Erforderlich
- **Einstellungen > Bedienungshilfen**: `App-Zügel` aktivieren
- (kein Overlay-Permit nötig; es wird eine Aktivität über Apps gelegt)

## DEV-Unlock
7x auf die Versionsanzeige **v0.1** tippen → „Ich habe keine Disziplin“ → alle Sperren löschen

## Hinweise
- Bestehende Sperren können erst nach Ablauf geändert werden
- Neue Apps können jederzeit zusätzlich gesperrt werden
- Das Deaktivieren des Zugriffsdienstes würde die Sperre aushebeln (OS-Limit). Für echten Selbstschutz: das Feature nicht anfassen :)
