# Aufgabe 05 – Versionierung

## Release 1.0.0

```
$ ./mvnw versions:set -DnewVersion=1.0.0 -DgenerateBackupPoms=false
$ git diff --stat
 ApplicationCatalog3/pom.xml | 2 +-
 TicketManagement3/pom.xml   | 2 +-
 UserManagement3/pom.xml     | 2 +-
 eureka-server/pom.xml       | 2 +-
 pom.xml                     | 2 +-
 trackzilla-common/pom.xml   | 2 +-
```

Geändert wird nur je eine Zeile: im Parent `<version>`, in den 5 Modulen die `<version>` im `<parent>`-Block. Die Module selbst haben keine eigene Version (geerbt), und trackzilla-common wird über `${project.version}` automatisch mitgezogen.

```
$ ./mvnw clean install
Reactor Summary for bugtracker 1.0.0: ... BUILD SUCCESS

ApplicationCatalog3/target/ApplicationCatalog3-1.0.0.jar
eureka-server/target/eureka-server-1.0.0.jar
TicketManagement3/target/TicketManagement3-1.0.0.jar
trackzilla-common/target/trackzilla-common-1.0.0.jar
UserManagement3/target/UserManagement3-1.0.0.jar
```

```
$ git commit -m "Aufgabe-05: Release 1.0.0"
$ git tag -a v1.0.0 -m "Release 1.0.0"
$ git push origin v1.0.0
 * [new tag]         v1.0.0 -> v1.0.0
```

## Weiterentwicklung 1.1.0-SNAPSHOT

```
$ ./mvnw versions:set -DnewVersion=1.1.0-SNAPSHOT -DgenerateBackupPoms=false
```

Danach `PersonDto` um `email` erweitert (siehe unten). Dieser Commit (`Aufgabe-05`) liegt nach dem Tag.

## SemVer: neues Feld `email` in `PersonDto`

**MINOR (1.0.0 → 1.1.0).** Eine neue Funktion, die bestehenden Code nicht bricht.

Achtung bei Records: Ein neues Feld ändert den kanonischen Konstruktor. Ohne Vorkehrung würde jeder Aufruf `new PersonDto(id, first, last, role)` nicht mehr kompilieren, das wäre ein **MAJOR**.
Darum bleibt der alte 4-Parameter-Konstruktor erhalten (`email = null`). Beweis: ApplicationCatalog3 ruft weiterhin den alten Konstruktor auf und baut unverändert.

**Feld entfernen oder umbenennen: MAJOR (→ 2.0.0).** Konsumenten, die `role()` aufrufen oder `role` im JSON erwarten, brechen.

**Bugfix ohne API-Änderung** (z. B. `fullName()` trimmt Leerzeichen): **PATCH**.

## Release gegen SNAPSHOT

Ein **SNAPSHOT** ist ein laufender Entwicklungsstand. Maven erwartet, dass er sich ändert, und lädt ihn regelmässig neu (bzw. mit `-U`).
Ein **Release** ist ein Versprechen: `1.0.0` bedeutet überall und für immer genau denselben Code. Maven lädt ein Release nur einmal herunter und speichert es im Cache.
Würde man `1.0.0` überschreiben, hätten zwei Konsumenten unter derselben Version verschiedenen Code, Builds wären nicht reproduzierbar und Fehler nicht mehr nachvollziehbar. Eine Korrektur wird darum als neue Version (`1.0.1`) veröffentlicht.
