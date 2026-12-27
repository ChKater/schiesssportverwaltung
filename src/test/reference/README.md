# Reference data

`src/test/resources/reference` was created with the original Java 8 code (commit `3ea6781`) and
documents its behaviour. The tests compare the current code with it. All names are made up.

| File | Content |
|---|---|
| `database.db` | three seasons written by the original code (sqlite-jdbc 3.7.15) |
| `season-N.txt` | matches, standings after each week, individual rankings |
| `season-N.pdf` | PDF export (PDFBox 1.8.6) |

Do not regenerate these files with newer code. To recreate them with the old code: JDK 8 with
JavaFX, the original `src` and `lib`, but ControlsFX 8.0.6 instead of the checked-in 8.40.10 (which
does not compile). Compile `ReferenceGenerator.java` against it and run it with a display in a
directory containing `images/Logo.jpg` and a `config.properties` with `first_season_id=1`.
