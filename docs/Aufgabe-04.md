# Aufgabe 04 – trackzilla-common einbinden

Branch: `feature/use-common`

## Umsetzung

**Parent:** Die Version wird nur hier gepflegt.

```xml
<dependencyManagement>
  ...
  <dependency>
    <groupId>ch.clip</groupId>
    <artifactId>trackzilla-common</artifactId>
    <version>${project.version}</version>
  </dependency>
```

**UserManagement3, TicketManagement3, ApplicationCatalog3:** Dependency **ohne** `<version>`.

```xml
<dependency>
  <groupId>ch.clip</groupId>
  <artifactId>trackzilla-common</artifactId>
</dependency>
```

**ApplicationCatalog3:** Die beiden Felder `@Transient ownerName` / `ownerRole` sind durch ein `@Transient PersonDto owner` ersetzt.
`getOwnerName()` liefert `owner.fullName()`, `getOwnerRole()` liefert `owner.role()`. `demoData` erzeugt die Besitzer als `PersonDto`:

```java
PersonDto owner1 = new PersonDto(1, "john", "Doe", "Business - Owner");
Application app1 = new Application("Bug Tracker", "An app to track defects.", owner1);
```

## REST-Antwort bleibt gleich

`GET /applications` und `POST /applications` (mit `ownerName`/`ownerRole`) vor und nach der Änderung aufgenommen und mit `diff` verglichen: **identisch**.

```json
{ "name": "X", "description": "Y", "ownerName": "Jeff Stone", "ownerRole": "Dev", "ownerId": 3, "_links": { ... } }
```

Hinweis: Bei `GET` sind `ownerName`/`ownerRole` schon in der Vorlage `null`, weil `@Transient`-Felder nicht in der Datenbank gespeichert werden. Das ist unverändert.

## Eureka-Dashboard

Eureka-Server und die drei Services aus den Fat-JARs gestartet. `http://localhost:8761`:

| Application | Status |
|---|---|
| APPLICATION-CATALOG-SERVICE | UP (1) |
| TICKET-MANAGEMENT-SERVICE | UP (1) |
| USER-MANAGEMENT-SERVICE | UP (1) |

## Reactor-Reihenfolge

`./mvnw clean verify`:

```
bugtracker .......... SUCCESS
trackzilla-common ... SUCCESS
eureka-server ....... SUCCESS
UserManagement3 ..... SUCCESS
TicketManagement3 ... SUCCESS
ApplicationCatalog3 . SUCCESS
```

trackzilla-common steht vor den Services, weil sie davon abhängen: Maven muss das JAR zuerst bauen, sonst können die Services nicht kompilieren.

**Fehler provoziert:** `trackzilla-common` in `<modules>` ganz nach hinten gesetzt. Neue Reihenfolge:

```
bugtracker, eureka-server, trackzilla-common, UserManagement3, TicketManagement3, ApplicationCatalog3
```

Maven sortiert nach Abhängigkeiten. `<modules>` gibt nur die Reihenfolge für Module **ohne** Abhängigkeit untereinander vor (eureka-server rutscht nach vorn), trackzilla-common kommt trotzdem vor den Services.

## Einzelnes Modul ohne Reactor

```
$ rm -rf ~/.m2/repository/ch/clip
$ cd TicketManagement3 && ../mvnw package
Could not find artifact ch.clip:trackzilla-common:jar:0.0.1-SNAPSHOT
BUILD FAILURE
```

Ohne Reactor sieht Maven nur dieses eine Modul und sucht trackzilla-common im lokalen Repository (`~/.m2`) und auf Maven Central, wo es nicht liegt.
Nach `./mvnw install` im Parent liegt es in `~/.m2` → `BUILD SUCCESS`. Darum baut man (und die CI) immer vom Parent aus.

## Scopes

| Scope | Kompilieren | Tests | Im Fat-JAR | Beispiel bei uns |
|---|---|---|---|---|
| `compile` (Standard) | ✓ | ✓ | ✓ | trackzilla-common, data-jpa, eureka-client |
| `provided` | ✓ | ✓ | ✗ | Lombok (nur Annotation-Processing), `jakarta.validation-api` in trackzilla-common (liefert der Konsument) |
| `runtime` | ✗ | ✓ | ✓ | H2 (der Code spricht nur JDBC/JPA an, der Treiber wird erst zur Laufzeit gebraucht) |
| `test` | ✗ | ✓ | ✗ | spring-boot-starter-test, junit-jupiter |

Kontrolle: `jar tf UserManagement3/target/*.jar` enthält `BOOT-INF/lib/trackzilla-common-0.0.1-SNAPSHOT.jar`.
