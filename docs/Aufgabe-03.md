# Aufgabe 03 – trackzilla-common

Branch: `feature/trackzilla-common`

## Modul

`trackzilla-common/pom.xml`: `ch.clip:trackzilla-common`, packaging `jar`, erbt vom Parent. Im Parent unter `<modules>` eingetragen.

- **Kein `spring-boot-maven-plugin`.** Sonst würde `repackage` ein Fat-JAR erzeugen, das niemand als Dependency nutzen kann.
- Abhängigkeiten: nur `jakarta.validation-api` (`provided`, für `@NotBlank`/`@NotNull`) und `junit-jupiter` (`test`). Die Versionen kommen aus Spring Boot.

Paket `ch.clip.trackzilla.common`, alles als `record`:

| Klasse | Felder | Zweck |
|---|---|---|
| `PersonDto` | id, firstName, lastName, role + `fullName()` | ersetzt `ownerName`/`ownerRole` in ApplicationCatalog3 |
| `TicketDto` | id, title, description, applicationId, personId | Ticket ohne JPA |
| `ErrorResponse` | timestamp, status, error, message, path + `of(...)` | einheitliches Fehlerformat |

Tests (JUnit 5): `PersonDtoTest` (3) und `ErrorResponseTest` (1), alle grün.

## Kontrolle

```
$ ./mvnw -pl trackzilla-common clean install
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
Installing .../trackzilla-common-0.0.1-SNAPSHOT.pom
Installing .../trackzilla-common-0.0.1-SNAPSHOT.jar
BUILD SUCCESS
```

```
$ ls ~/.m2/repository/ch/clip/trackzilla-common/0.0.1-SNAPSHOT/
maven-metadata-local.xml        # lokale Metadaten (z. B. letzte Aktualisierung)
_remote.repositories            # woher das Artefakt stammt (hier: lokal installiert)
trackzilla-common-0.0.1-SNAPSHOT.jar
trackzilla-common-0.0.1-SNAPSHOT.pom   # beschreibt die Abhängigkeiten der Library
```

```
$ jar tf trackzilla-common/target/trackzilla-common-0.0.1-SNAPSHOT.jar
META-INF/MANIFEST.MF
ch/clip/trackzilla/common/PersonDto.class
ch/clip/trackzilla/common/TicketDto.class
ch/clip/trackzilla/common/ErrorResponse.class
META-INF/maven/ch.clip/trackzilla-common/pom.xml
META-INF/maven/ch.clip/trackzilla-common/pom.properties
```

Paketstruktur korrekt: Die Klassen liegen direkt unter `ch/clip/trackzilla/common/`.

## Library-JAR gegen Fat-JAR

| | trackzilla-common | UserManagement3 |
|---|---|---|
| Grösse | 5.6 KB | 77.6 MB |
| Eigene Klassen | im Wurzelverzeichnis | unter `BOOT-INF/classes/` |
| Abhängigkeiten | nicht enthalten (stehen in der `.pom`) | 121 JARs unter `BOOT-INF/lib/` |
| `Main-Class` | keine | `org.springframework.boot.loader.launch.JarLauncher` |

Ein Library-JAR enthält nur den eigenen Code, die Abhängigkeiten löst der Konsument über die `.pom` selbst auf.
Ein Fat-JAR enthält zusätzlich alle Abhängigkeiten und den Spring-Boot-Loader und wird direkt mit `java -jar` gestartet.
Als Dependency taugt ein Fat-JAR nicht, weil seine Klassen unter `BOOT-INF/classes/` liegen und der Java-Classpath sie dort nicht findet.

## Erweiterung: Records

Die DTOs sind bereits `record`s (unveränderlich, `equals`/`hashCode`/`toString` gratis). Auf `module-info.java` (JPMS) habe ich verzichtet: Spring Boot arbeitet mit dem Classpath statt dem Modulpfad, Reflection (JPA, Jackson) braucht dann viele `opens`-Freigaben, und viele Bibliotheken haben keinen Modulnamen.
