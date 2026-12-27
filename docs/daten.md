# Daten sichern und übernehmen

Alle Daten stehen in einer einzigen Datei namens `database.db`:

| System | Ordner |
|---|---|
| Windows | `%APPDATA%\Schiesssportverwaltung` |
| macOS | `~/Library/Application Support/Schiesssportverwaltung` |
| Linux | `~/.local/share/Schiesssportverwaltung` |

So öffnest du den Ordner:

- **Windows:** Kopiere den Pfad aus der Tabelle in die Adresszeile des Explorers.
- **macOS:** Wähle im Finder **Gehe zu → Gehe zum Ordner …** und gib den Pfad ein.
- **Linux:** Drücke im Dateimanager Strg+L und gib den Pfad ein.

**Sichern:** Beende das Programm und kopiere `database.db`, zum Beispiel auf einen USB-Stick.

**Daten einer früheren Version oder eines anderen Computers übernehmen:**

1. Starte das neue Programm einmal und beende es wieder. Dadurch wird der Ordner angelegt.
2. Ersetze die `database.db` in diesem Ordner durch deine bisherige Datei.
3. Starte das Programm.

Die `database.db` der alten Version liegt in dem Ordner, aus dem das alte Programm gestartet wurde. Beim
ersten Öffnen legt das neue Programm daneben eine Kopie des alten Stands an: `database.db.backup`. Gibt es
diese Datei schon, heißt die Kopie `database.db.backup-2` und so weiter.
