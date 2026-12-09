# Aufgabe 07 – Artefakt aus GitHub Packages konsumieren

Branch: `feature/reporting`

## Projekt `trackzilla-reporting`

Liegt im Ordner `trackzilla-reporting/`, ist aber **ein eigenständiges Projekt**: kein `<parent>`, nicht in den `<modules>` des Bugtrackers, eigener Maven-Wrapper. Der Reactor kennt es also nicht und muss trackzilla-common aus dem Remote-Repository holen.

```xml
<repositories>
  <repository>
    <id>github</id>   <!-- = <server><id> in ~/.m2/settings.xml -->
    <url>https://maven.pkg.github.com/coolcucumber-cat/m324-bugtracker-Vorlage</url>
  </repository>
</repositories>

<dependency>
  <groupId>ch.clip</groupId>
  <artifactId>trackzilla-common</artifactId>
  <version>1.0.0</version>
</dependency>
```

`ReportingApp.main` gibt zwei `PersonDto` aus. GitHub Packages verlangt auch für öffentliche Maven-Packages ein Token zum Lesen.

## Download aus dem Remote

```
$ rm -rf ~/.m2/repository/ch/clip/trackzilla-common ~/.m2/repository/ch/clip/bugtracker
$ GITHUB_TOKEN=$(gh auth token) ./mvnw -U clean package
Downloading from github: .../ch/clip/trackzilla-common/1.0.0/trackzilla-common-1.0.0.pom
Downloading from github: .../ch/clip/bugtracker/1.0.0/bugtracker-1.0.0.pom
Downloading from github: .../ch/clip/trackzilla-common/1.0.0/trackzilla-common-1.0.0.jar
BUILD SUCCESS

$ ./mvnw -q exec:java
TrackZilla Report
  Mary Richards (SW-Engineer)  PersonDto[id=1, firstName=Mary, lastName=Richards, role=SW-Engineer]
  Toya Stewart (UX-Engineer)  PersonDto[id=2, firstName=Toya, lastName=Stewart, role=UX-Engineer]
```

Der Parent-POM `bugtracker-1.0.0.pom` wird mitgeladen, weil trackzilla-common von ihm erbt. Darum muss er mit `-am` veröffentlicht werden (Aufgabe 06).
`~/.m2/repository/ch/clip/trackzilla-common/1.0.0/_remote.repositories` vermerkt `>github` als Herkunft.

## Fehlerfälle

Vor jedem Versuch den lokalen Cache gelöscht.

| Fall | Meldung |
|---|---|
| Falsche Repository-id (`github-falsch`) | `Could not transfer artifact ...:pom:1.0.0 from/to github-falsch (...): status code: 401, reason phrase: Unauthorized (401)` |
| Ungültiges Token | `... from/to github (...): status code: 401, reason phrase: Unauthorized (401)` |
| Kein Token (`GITHUB_TOKEN` nicht gesetzt) | `... status code: 401, reason phrase: Unauthorized (401)` |
| Falsche Version (`9.9.9`) | `Could not find artifact ch.clip:trackzilla-common:jar:9.9.9 in github (...)` |

Bei der falschen id findet Maven keinen passenden `<server>` in `settings.xml` und schickt die Anfrage **ohne Zugangsdaten**. Darum sieht das gleich aus wie ein fehlendes oder abgelaufenes Token.

## `-U` und Cache

Maven merkt sich auch **fehlgeschlagene** Downloads (`*.lastUpdated`) und versucht es erst nach dem Update-Intervall (Standard: täglich) wieder. Nach einer Korrektur (Token, id) erzwingt `-U` die erneute Prüfung. Bei hartnäckigen Problemen hilft es, den Ordner im lokalen Repository zu löschen.
