# Schießsportverwaltung

Verwalten von Schießsportergebnissen, ursprünglich für den Schützenkreis Meppen geschrieben: Spielplan, Ergebnisse, Tabellen,
Einzelwertung und Ausgabe als PDF.

**[Anleitung mit Installation und Funktionen](https://chkater.github.io/schiesssportverwaltung/)** ·
**[Download](https://github.com/ChKater/schiesssportverwaltung/releases/latest)** (Windows, macOS, Linux)

![Hauptfenster](docs/bilder/hauptfenster.png)

Dies ist der Code eines alten Projekts, das ich nicht mehr aktiv weiterentwickle. Wenn ihr an dem Projekt
weiterarbeiten möchtet, forkt es und entwickelt es entsprechend weiter.

## Für Entwickler

Voraussetzung sind ein JDK 27 und für die Anleitung Python ab 3.13. Maven und die Python-Pakete werden
automatisch heruntergeladen. Unter Windows `mvnw.cmd` statt `./mvnw` verwenden.

| Befehl | Zweck |
|---|---|
| `./mvnw compile exec:exec` | Programm starten |
| `./mvnw verify` | bauen, testen (ohne Bildschirm möglich) und Anleitung erstellen; ohne Anleitung mit `-Dskip.docs` |
| `python3 docs/build.py target/docs` | nur die Anleitung erstellen, Ergebnis in `target/docs/html` |
| `./mvnw verify -Ppackage` | zusätzlich das Installationspaket für das eigene System in `target/installer` erstellen |

Für das Installationspaket werden zusätzlich benötigt: unter Windows das
[WiX Toolset](https://wixtoolset.org), unter Debian und Ubuntu `fakeroot`, für `.rpm`-Pakete
(`-Dinstaller.type=RPM`) `rpm-build` beziehungsweise `rpm`. Das JDK von Fedora kann keine Pakete erstellen,
das von [Adoptium](https://adoptium.net) schon.

Gibt es im Arbeitsverzeichnis eine `database.db`, wird sie verwendet, sonst die im
[Datenordner](docs/daten.md). Optional kann neben der Datenbank eine
`config.properties` mit `first_season_id=<Zahl>` liegen; sie legt die Nummer der ersten Saison einer neuen
Datenbank fest.

### Aufbau

| Paket | Inhalt |
|---|---|
| `model` | Saison, Mannschaften, Wettkämpfe und Berechnung der Tabellen |
| `schedule` | Spielplan |
| `persistence` | SQLite-Datenbank |
| `service` | geöffnete Saison, verbindet Oberfläche und Datenbank |
| `pdf` | PDF-Ausgabe |
| `help` | stellt dem Browser die Anleitung bereit |
| `ui` | JavaFX-Oberfläche |

Die Tests vergleichen Tabellen und PDFs mit [Referenzdaten](src/test/reference/README.md) der ursprünglichen
Version für Java 8.

### Anleitung

Die Anleitung liegt als Markdown in [docs](docs/index.md) und ist so auch auf GitHub lesbar. Sphinx erstellt
daraus mit dem Theme Shibuya die Webseiten, die das Programm mitbringt und unter **Hilfe → Anleitung**
öffnet. Änderungen auf `main` veröffentlicht der Workflow „User guide“ außerdem auf
[GitHub Pages](https://chkater.github.io/schiesssportverwaltung/). Neue Seiten müssen in `docs/_toc.yml` eingetragen werden. Fehlerhafte Verweise brechen den Build ab.

