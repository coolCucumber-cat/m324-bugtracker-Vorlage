# Aufgabe 09 – CD-Pipeline

## `.github/workflows/release.yml`

| Schritt | Inhalt |
|---|---|
| Trigger | `push: tags: ['v*']` |
| Rechte | `contents: write` (Release erstellen), `packages: write` (deploy), sonst nichts |
| `setup-java@v4` | Temurin 17, `cache: maven`, `server-id: github`, `server-username: GITHUB_ACTOR`, `server-password: GITHUB_TOKEN` |
| Version | `./mvnw versions:set -DnewVersion="${GITHUB_REF_NAME#v}"` → aus `v1.0.1` wird `1.0.1` |
| Build | `./mvnw -B verify` (alle Module, Tests, Fat-JARs für das Release) |
| Deploy | `./mvnw -B -pl trackzilla-common -am deploy -DskipTests` mit `GITHUB_TOKEN: ${{ secrets.GITHUB_TOKEN }}` |
| Release (optional) | `softprops/action-gh-release@v2` hängt die 4 Fat-JARs an |

`setup-java` schreibt auf dem Runner eine `settings.xml` mit `<server><id>github</id>`. Benutzer und Passwort sind dort nur **Namen von Umgebungsvariablen**, die Werte setzt erst der Schritt über `env:`.
`GITHUB_TOKEN` erzeugt GitHub für jeden Lauf automatisch. Es gilt nur für dieses Repository und läuft nach dem Job ab, ein persönliches Token ist nicht nötig.

## Lauf mit Tag `v1.0.1`

```
$ git tag v1.0.1 && git push origin v1.0.1
 * [new tag]         v1.0.1 -> v1.0.1
```

Actions-Run `48267668917` (*release*) → **success**:

```
Reactor Summary for bugtracker 1.0.1: ... BUILD SUCCESS
Uploaded to github: ch/clip/bugtracker/1.0.1/bugtracker-1.0.1.pom
Uploaded to github: ch/clip/trackzilla-common/1.0.1/trackzilla-common-1.0.1.pom
Uploaded to github: ch/clip/trackzilla-common/1.0.1/trackzilla-common-1.0.1.jar
🎉 Release ready at https://github.com/coolCucumber-cat/m324-bugtracker-Vorlage/releases/tag/v1.0.1
```

*Packages* → `ch.clip.trackzilla-common`: `1.0.1`, `1.0.0`, `1.1.0-SNAPSHOT`.
*Releases* → `v1.0.1` mit `ApplicationCatalog3-1.0.1.jar`, `eureka-server-1.0.1.jar`, `TicketManagement3-1.0.1.jar`, `UserManagement3-1.0.1.jar`.

Die Version im Repository bleibt `1.1.0-SNAPSHOT`. `versions:set` ändert die POMs nur auf dem Runner und wird nicht committet.
Der Tag `v1.0.1` zeigt auf denselben Stand wie `main`, also mit dem neuen Feld `email`.

## Konsument aktualisiert

`trackzilla-reporting/pom.xml`: `trackzilla-common.version` → `1.0.1`.

```
$ ./mvnw -U clean package
Downloading from github: ch/clip/trackzilla-common/1.0.1/trackzilla-common-1.0.1.pom
Downloading from github: ch/clip/bugtracker/1.0.1/bugtracker-1.0.1.pom
Downloading from github: ch/clip/trackzilla-common/1.0.1/trackzilla-common-1.0.1.jar
BUILD SUCCESS

$ ./mvnw -q exec:java
  Mary Richards (SW-Engineer)  PersonDto[..., role=SW-Engineer, email=null]
```

Der Konsument musste nicht angepasst werden, obwohl `PersonDto` ein neues Feld hat: Der alte Konstruktor existiert weiter (MINOR, siehe Aufgabe 05).

## Ablauf

```mermaid
flowchart LR
    Dev["Developer<br/>git tag v1.0.1<br/>git push origin v1.0.1"]
    GH["GitHub<br/>Repository + Tag"]
    Act["GitHub Actions<br/>release.yml<br/>versions:set → verify → deploy"]
    Pkg[("GitHub Packages<br/>ch.clip:trackzilla-common:1.0.1")]
    Rel["GitHub Release<br/>v1.0.1 + 4 Fat-JARs"]
    Con["Konsument<br/>trackzilla-reporting<br/>./mvnw -U package"]

    Dev -->|push tag| GH
    GH -->|Trigger tags: v*| Act
    Act -->|mvn deploy<br/>GITHUB_TOKEN| Pkg
    Act -->|action-gh-release| Rel
    Pkg -->|Downloading from github| Con
```

## Erweiterung: SNAPSHOT bei Push, Release bei Tag

`.github/workflows/snapshot.yml` deployt bei jedem Push auf `main` den aktuellen SNAPSHOT:

```
Version: 1.1.0-SNAPSHOT
Uploaded to github: trackzilla-common-1.1.0-20261209.090839-4.jar
```

Die Trennung läuft über den **Trigger**: `snapshot.yml` reagiert auf `branches: [main]`, `release.yml` auf `tags: ['v*']`. Ein Tag-Push startet den Branch-Workflow nicht und umgekehrt.
Zusätzlich prüft `snapshot.yml`, dass die Version auf `-SNAPSHOT` endet. Sonst würde ein Push auf `main` eine Release-Version veröffentlichen, die dann nie mehr überschrieben werden kann.
