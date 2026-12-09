# Aufgabe 10 – Container-Image und Reflexion

## Image für TicketManagement3

**Problem 1: Image-Name.** `./mvnw -pl TicketManagement3 spring-boot:build-image` bricht ab:

```
Unable to parse name "TicketManagement3". Image name must be in the form '[domainHost:port/][path/]name',
with 'path' and 'name' containing only [a-z0-9][.][_][-]
```

Image-Namen müssen kleingeschrieben sein. Lösung im Parent (`pluginManagement`): `<name>trackzilla/${image.name}:${project.version}</name>`, jedes Service-Modul setzt `image.name` (z. B. `ticket-management`).

**Problem 2: Docker 29.** Danach:

```
Docker API call to '/var/run/docker.sock/v1.24/images/create?...' failed with status code 400 "Bad Request"
client version 1.24 is too old. Minimum supported API version is 1.40
```

Das Plugin von Spring Boot 3.3.3 spricht fest Docker-API 1.24, Docker 29 verlangt mindestens 1.40 bzw. 1.44 ([spring-boot#48050](https://github.com/spring-projects/spring-boot/issues/48050), behoben ab 3.4.12).
Lösung ohne Docker-Downgrade: nur für diesen Befehl das neuere Plugin aufrufen. Das JAR selbst wird weiter mit Spring Boot 3.3.3 gebaut.

```
$ ./mvnw -pl TicketManagement3 org.springframework.boot:spring-boot-maven-plugin:3.4.13:build-image
Building image 'docker.io/trackzilla/ticket-management:1.1.0-SNAPSHOT'
 > Pulled builder image 'paketobuildpacks/builder-jammy-base@sha256:7c07...'
 > Executing lifecycle version v0.21.30
Successfully built image 'docker.io/trackzilla/ticket-management:1.1.0-SNAPSHOT'
BUILD SUCCESS

$ docker images
trackzilla/ticket-management   1.1.0-SNAPSHOT   423MB   46 years ago
```

„46 years ago“: Buildpacks setzen das Erstelldatum fest auf 1980-01-01, damit gleiche Eingaben das gleiche Image ergeben (reproduzierbar).
Buildpacks: ca-certificates, bellsoft-liberica (JRE), syft (SBOM), executable-jar, spring-boot.

## Container starten

```
$ docker run -d --name ticket-management --network host \
    -e SERVER_PORT=8080 \
    -e EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://localhost:8761/eureka/ \
    trackzilla/ticket-management:1.1.0-SNAPSHOT

$ curl localhost:8080/actuator/health        → {"status":"UP"}
$ curl localhost:8080/tickets?size=1         → "totalElements" : 19
DiscoveryClient_TICKET-MANAGEMENT-SERVICE/... - registration status: 204
Eureka-Dashboard: TICKET-MANAGEMENT-SERVICE UP
```

Spring Boot liest Umgebungsvariablen als Properties: `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` → `eureka.client.serviceUrl.defaultZone`.

Hinweis: Mit `-p 8080:8080` und `host.docker.internal:host-gateway` lief der Service, erreichte Eureka auf dem Host aber nicht (`registering service...` ohne Antwort). Die Firewall des Hosts (NixOS) blockiert Verbindungen vom Docker-Netz zum Host. Mit `--network host` teilt der Container das Netz des Hosts.

## Erweiterung: Push nach ghcr.io

`release.yml` hat drei zusätzliche Schritte: Image bauen (Plugin 3.4.13, der Runner hat ebenfalls Docker 29), `docker/login-action` mit `GITHUB_TOKEN`, `docker tag` + `docker push`.
Tag `v1.1.0` → Run `48270049820` **success**:

- `ghcr.io/coolcucumber-cat/ticket-management:1.1.0` (Package *ticket-management*, mit dem Repository verknüpft)
- Maven-Package `ch.clip.trackzilla-common:1.1.0`
- Release `v1.1.0` mit den 4 Fat-JARs

```
$ docker pull ghcr.io/coolcucumber-cat/ticket-management:1.1.0
Status: Downloaded newer image for ghcr.io/coolcucumber-cat/ticket-management:1.1.0
```

## Reflexion

**1) Welche Artefakt-Typen gibt es in TrackZilla?**
Das **Library-JAR** `trackzilla-common` enthält nur unsere DTOs und wird in GitHub Packages (Maven-Repository) veröffentlicht, damit andere Projekte es als Dependency nutzen. Die **Fat-JARs** der vier Services enthalten alle Abhängigkeiten, starten mit `java -jar` und liegen als Release-Assets bei GitHub. Das **POM** des Parents ist ebenfalls ein Artefakt, ohne es kann trackzilla-common nicht aufgelöst werden. Das **OCI-Image** bündelt Fat-JAR, JRE und Betriebssystem-Basis und liegt in der Container-Registry (ghcr.io).

**2) Breaking Change in trackzilla-common, ein Service nutzt noch die alte Version?**
Solange der Service eine feste Release-Version (z. B. `1.0.1`) referenziert, passiert nichts: Releases sind unveränderlich, er baut weiter gegen genau diesen Stand. Darum muss ein Breaking Change als neue **MAJOR**-Version (`2.0.0`) erscheinen, damit niemand ihn versehentlich übernimmt. Gefährlich wird es bei SNAPSHOT-Abhängigkeiten (der nächste Build bricht) oder wenn Services zur Laufzeit JSON austauschen: Dann muss das Format eine Zeit lang alt und neu verstehen. In unserem Reactor nutzen alle Services `${project.version}`, ein Breaking Change fällt dort sofort im Build auf.

**3) Was gehört in den Parent, was ins Modul?**
In den Parent gehört, was für **alle** Module gleich sein soll: Java-Version, Versionen (`dependencyManagement`, BOMs, Properties wie `h2.version`), Plugin-Konfiguration (`pluginManagement`, Enforcer), `distributionManagement` und die Modulliste. Ins Modul gehört, was das Modul **konkret braucht**: seine `<dependencies>` (ohne Version), eigene Properties wie `maven.deploy.skip` oder `image.name`, Code und Konfiguration. `<dependencies>` im Parent nur, wenn wirklich jedes Modul sie braucht. Bei uns ist der Block leer, weil eureka-server anders ist als die Services.

**4) Sicherheitsrisiken bei Tokens und Dependencies?**
Ein Token im Repository oder im Log kann jeder benutzen, der es findet. Darum: nie committen (`settings.xml` liest `${env.GITHUB_TOKEN}`), in CI das kurzlebige `GITHUB_TOKEN` statt eines persönlichen Tokens, minimale `permissions` pro Workflow, Ablaufdatum setzen. Abhängigkeiten bringen fremden Code mit: bekannte Schwachstellen (siehe unten), Dependency Confusion (ein gleichnamiges Paket in einem anderen Repository) und manipulierte GitHub Actions. Gegenmittel: Versionen und Actions fest pinnen (am sichersten per Commit-SHA), Dependabot und regelmässige Updates.

## Erweiterung: Dependabot

`.github/dependabot.yml` (wöchentliche Update-PRs für Maven und GitHub Actions), Dependabot-Alerts per API eingeschaltet, und `dependency-graph.yml` übermittelt den aufgelösten Maven-Baum.
Ohne diese Übermittlung sah GitHub nur die POMs ohne Versionen (die kommen aus Spring Boot) und meldete 0 Alerts.

Ergebnis: **120 verschiedene Advisories** (12 critical, 49 high, 43 medium, 16 low), gezählt über alle 4 Service-POMs 463 Alerts. Alle sind **transitiv**, also nicht direkt von uns deklariert. Die meisten betreffen `tomcat-embed-core` 10.1.28, dazu spring-webmvc 6.1.12 und jackson-databind.

**Bewertung CVE-2025-24813** (critical, Tomcat < 10.1.35, „Potential RCE ... with partial PUT“):
Ausnutzbar ist die Lücke nur, wenn das Default-Servlet Schreibzugriff hat (`readonly=false`) und partielles PUT aktiv ist, für RCE zusätzlich Datei-Sessions. Spring Boot liefert keines davon, und wir konfigurieren es nicht. **Für TrackZilla im Moment nicht ausnutzbar.** Trotzdem nicht ignorieren: Die Masse der Alerts zeigt, dass Spring Boot 3.3.3 (August 2024) veraltet ist. Die Lösung ist ein Update von Spring Boot, nicht das Patchen einzelner Bibliotheken, denn das BOM hält Tomcat, Spring und Jackson zueinander kompatibel.
