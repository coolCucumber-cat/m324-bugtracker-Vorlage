# Aufgabe 08 – CI-Pipeline

## `.github/workflows/build.yml`

- Trigger: `push` und `pull_request` auf `main`
- `actions/checkout@v4`
- `actions/setup-java@v4`: Temurin, `cache: maven`
- `./mvnw -B verify`
- `actions/upload-artifact@v4`:
  - `surefire-reports-java<version>`: `**/target/surefire-reports`, mit `if: always()`, damit die Reports auch bei roten Tests hochgeladen werden
  - `service-jars`: `*/target/*.jar` ohne trackzilla-common (die vier Fat-JARs, ca. 260 MB)
- `permissions: contents: read` (minimal)
- **Erweiterung Matrix-Build:** `java: ['17', '21']` laufen parallel, `fail-fast: false` damit beide Ergebnisse sichtbar sind.

Badge in `README.md`:

```markdown
[![build](https://github.com/coolCucumber-cat/m324-bugtracker-Vorlage/actions/workflows/build.yml/badge.svg)](...)
```

Eingeführt über PR #1 (`feature/ci`), Commit `Aufgabe-08` danach direkt auf `main`.

## Pipeline grün

PR #1, Run `48266671282`: `build (Java 17)` und `build (Java 21)` → **success**.

## Laufzeit mit und ohne Cache

| Lauf | Maven-Cache | `Total time` (Java 17 / 21) | Job-Dauer | Downloads von Maven Central |
|---|---|---|---|---|
| PR #1 (erster Lauf) | `maven cache is not found` | 52.7 s / 45.7 s | 80 s / 62 s | 1712 |
| Push auf `main`, Re-Run | `Cache restored successfully` | 26.0 s / 25.0 s | 45 s / 37 s | 0 |

Mit Cache ist der Maven-Build etwa **halb so lang**, weil keine Abhängigkeit mehr heruntergeladen wird.
Hinweis: Der erste Push auf `main` lief noch ohne Cache. Ein Cache, der in einem PR-Lauf gespeichert wurde, gilt nur für diesen PR-Branch. `main` braucht einen eigenen ersten Lauf.

## Absichtlich roter Build

Branch `test/broken-build`, PR #2: In `PersonDtoTest` wird `"Richards, Mary"` erwartet.

```
[ERROR] PersonDtoTest.fullNameJoinsFirstAndLastName:14 expected: <Richards, Mary> but was: <Mary Richards>
[ERROR] Tests run: 5, Failures: 1, Errors: 0, Skipped: 0
[INFO] trackzilla-common .... FAILURE
BUILD FAILURE
```

Beide Jobs → **failure**. Die Services werden gar nicht mehr gebaut, weil sie von trackzilla-common abhängen.

**Branch-Protection** für `main` (*Settings → Branches*, hier per API gesetzt, erst nachdem alle Commits auf `main` waren):

- *Require status checks to pass*: `build (Java 17)`, `build (Java 21)`
- *Require branches to be up to date* (`strict: true`)

Merge-Versuch von PR #2:

```
$ gh pr view 2 --json mergeStateStatus
BLOCKED   (build (Java 17): FAILURE, build (Java 21): FAILURE)

$ gh pr merge 2 --merge
X Pull request #2 is not mergeable: the base branch policy prohibits the merge.
```

PR #2 wurde danach ungemergt geschlossen.

## Fragen

**Warum `-B` (Batch-Mode)?** Maven läuft nicht interaktiv (keine Rückfragen) und lässt Fortschrittsbalken und Farbcodes weg. Ohne `-B` füllen die Download-Fortschritte das Log mit tausenden Zeilen.

**Warum `verify` statt `package`?** `verify` kommt im Lebenszyklus nach `package` und führt zusätzlich die Integrationstests (`integration-test`, Failsafe) und Prüfungen (z. B. Enforcer, Coverage-Grenzen) aus. Im Gegensatz zu `install`/`deploy` schreibt `verify` nichts ins lokale oder entfernte Repository. Das ist genau, was CI prüfen soll: Ist der Stand korrekt, ohne etwas zu veröffentlichen?
