# Installation

Lade die Datei für dein System von der
[Download-Seite](https://github.com/ChKater/schiesssportverwaltung/releases/latest) herunter. Java
muss nicht installiert sein.

| System | Datei |
|---|---|
| Windows | `.msi` |
| macOS mit Apple-Chip (M1 oder neuer) | `-apple-silicon.dmg` |
| macOS mit Intel-Prozessor | `-intel.dmg` |
| Ubuntu, Debian, Linux Mint | `.deb` |
| Fedora, openSUSE | `.rpm` |

Die Programme sind nicht signiert. Windows und macOS warnen deshalb beim ersten Start. Lade die Datei
nur von der oben verlinkten Seite herunter.

## Windows

1. Öffne die `.msi`-Datei mit einem Doppelklick.
2. Erscheint „Der Computer wurde durch Windows geschützt“, klicke auf **Weitere Informationen** und dann
   auf **Trotzdem ausführen**.
3. Folge dem Installationsprogramm. Administratorrechte sind nicht nötig.
4. Starte „Schiesssportverwaltung“ über das Startmenü.

*Aktualisieren:* Installiere die neue `.msi`-Datei einfach darüber.
*Entfernen:* Einstellungen → Apps → Schiesssportverwaltung → Deinstallieren.

## macOS

Welchen Prozessor dein Mac hat, steht unter **Apple-Menü → Über diesen Mac**.

1. Öffne die `.dmg`-Datei und ziehe das Programm in den Ordner **Programme**.
2. Starte es. Beim ersten Mal meldet macOS, dass das Programm nicht überprüft werden konnte. Schließe die
   Meldung.
3. Öffne **Systemeinstellungen → Datenschutz & Sicherheit** und klicke unten auf **Dennoch öffnen**.

*Aktualisieren:* Ziehe die neue Version in den Ordner Programme und ersetze die alte.
*Entfernen:* Ziehe das Programm in den Papierkorb.

## Linux

Öffne ein Terminal in dem Ordner mit der heruntergeladenen Datei.

Ubuntu, Debian, Linux Mint:

```bash
sudo apt install ./schiesssportverwaltung_*.deb
```

Fedora:

```bash
sudo dnf install ./schiesssportverwaltung-*.rpm
```

Danach findest du „Schiesssportverwaltung“ im Anwendungsmenü.

*Aktualisieren:* Führe denselben Befehl mit der neuen Datei aus.
*Entfernen:* `sudo apt remove schiesssportverwaltung` oder `sudo dnf remove schiesssportverwaltung`.
