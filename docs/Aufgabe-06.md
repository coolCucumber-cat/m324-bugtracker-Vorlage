# Aufgabe 06 – Deploy nach GitHub Packages

Repository: `coolCucumber-cat/m324-bugtracker-Vorlage` (statt `trackzilla`, der Name ist frei wählbar).
Branch: `feature/github-packages`

## Konfiguration

**Parent (`pom.xml`):**

```xml
<distributionManagement>
  <repository>
    <id>github</id>
    <url>https://maven.pkg.github.com/coolcucumber-cat/m324-bugtracker-Vorlage</url>
  </repository>
  <snapshotRepository> (gleiche id und URL) </snapshotRepository>
</distributionManagement>
```

Der Owner in der URL muss kleingeschrieben sein.

**`~/.m2/settings.xml`** (nicht im Repository, Rechte `600`):

```xml
<server>
  <id>github</id>                          <!-- = id in distributionManagement -->
  <username>coolCucumber-cat</username>
  <password>${env.GITHUB_TOKEN}</password>  <!-- Token nicht in der Datei -->
</server>
```

Das Token steht nicht in der Datei, sondern wird pro Befehl aus der Umgebung gelesen:

```
GITHUB_TOKEN=$(gh auth token) ./mvnw -pl trackzilla-common -am deploy
```

Token-Rechte: `write:packages` (enthält `read:packages`), vergeben mit `gh auth refresh -s write:packages,read:packages`.

**Fat-JARs nicht veröffentlichen:** In eureka-server, UserManagement3, TicketManagement3 und ApplicationCatalog3:

```xml
<properties>
  <maven.deploy.skip>true</maven.deploy.skip>
</properties>
```

Kontrolle mit `./mvnw deploy` über den ganzen Reactor: Nur trackzilla-common (und der Parent-POM) werden hochgeladen, die vier Services melden `Skipping artifact deployment`.

## Warum `-am`?

`-pl trackzilla-common` allein lädt nur trackzilla-common hoch. Dessen `.pom` verweist aber auf den Parent `ch.clip:bugtracker`. Fehlt dieser im Repository, kann ein Konsument trackzilla-common nicht auflösen (`Non-resolvable parent POM`). Mit `-am` wird der Parent-POM mit veröffentlicht.

## Ergebnis

```
Uploaded to github: .../ch/clip/bugtracker/1.0.0/bugtracker-1.0.0.pom
Uploaded to github: .../ch/clip/trackzilla-common/1.0.0/trackzilla-common-1.0.0.pom
Uploaded to github: .../ch/clip/trackzilla-common/1.0.0/trackzilla-common-1.0.0.jar
BUILD SUCCESS
```

Unter *Packages* im Repository:

| Package | Versionen |
|---|---|
| `ch.clip.trackzilla-common` | 1.0.0, 1.1.0-SNAPSHOT |
| `ch.clip.bugtracker` (Parent-POM) | 1.0.0, 1.1.0-SNAPSHOT |

`1.0.0` wurde aus dem Tag `v1.0.0` deployt (`git worktree add ... v1.0.0`). Der Tag hat noch kein `distributionManagement`, darum dort mit `-DaltDeploymentRepository=github::https://maven.pkg.github.com/coolcucumber-cat/m324-bugtracker-Vorlage`.

## Zweimal deployen

**Release 1.0.0, zweiter Deploy:**

```
Could not transfer artifact ch.clip:bugtracker:pom:1.0.0 from/to github:
status code: 409, reason phrase: Conflict (409)
BUILD FAILURE
```

GitHub lehnt das Überschreiben eines Releases ab. Eine Release-Version ist unveränderlich: Ein Fehler wird mit einer neuen Version (`1.0.1`) behoben, nicht durch erneutes Hochladen.

**SNAPSHOT 1.1.0-SNAPSHOT, zweimal deployt:** beide Male `BUILD SUCCESS`. Maven hängt einen Zeitstempel und eine Build-Nummer an:

```
trackzilla-common-1.1.0-20261209.085749-1.jar
trackzilla-common-1.1.0-20261209.085815-2.jar
```

`1.1.0-SNAPSHOT` zeigt jeweils auf den neusten Stand.
