# Aufgabe 01 – Ist-Analyse

## Umgebung

```
$ java -version   → openjdk 17.0.21.1
$ ./mvnw -v       → Apache Maven 3.9.5 (Parent-Wrapper), Module: 3.9.7
```

## Module

| Modul | artifactId | packaging | parent | Spring Boot | Port | spring.application.name |
|---|---|---|---|---|---|---|
| Parent | `ch.clip:bugtracker` | pom | spring-boot-starter-parent | 3.1.5 | – | – |
| eureka-server | `ch.clip:eureka-server` | jar | spring-boot-starter-parent | 3.3.3 | 8761 | – |
| UserManagement3 | `ch.bbw:UserManagement3` | jar | spring-boot-starter-parent | 3.3.3 | 0 (zufällig) | user-management-service |
| TicketManagement3 | `ch.bbw:TicketManagement3` | jar | spring-boot-starter-parent | 3.3.3 | 0 (zufällig) | ticket-management-service |
| ApplicationCatalog3 | `ch.bbw:bugtracker` | jar | spring-boot-starter-parent | 3.3.3 | 0 (zufällig) | application-catalog-service |

Rollen: Parent = Aggregator-POM, eureka-server = Service-Registry, die drei anderen = Microservices (Spring Data REST + H2).

## Gebaute Artefakte (`./mvnw clean package` pro Modul)

| Modul | JAR in `target/` | Grösse |
|---|---|---|
| eureka-server | `eureka-server-0.0.1-SNAPSHOT.jar` | 56.7 MB |
| UserManagement3 | `UserManagement3-0.0.1-SNAPSHOT.jar` | 78.2 MB |
| TicketManagement3 | `TicketManagement3-0.0.1-SNAPSHOT.jar` | 79.7 MB |
| ApplicationCatalog3 | `bugtracker-0.0.1-SNAPSHOT.jar` | 77.6 MB |

Alles Fat-JARs (Spring Boot `repackage`). Alle Builds und Tests sind grün.

`./mvnw clean package` im Parent baut nur 3 Module, und der Parent kommt **zuletzt**:

```
TicketManagement3 ... SUCCESS
UserManagement3 ..... SUCCESS
ApplicationCatalog3 . SUCCESS
bugwracker .......... SUCCESS
```

Der Parent ist hier nur Aggregator: Kein Modul erbt von ihm, sonst müsste er zuerst gebaut werden.

## Unstimmigkeiten

1. **eureka-server fehlt** in `<modules>` des Parents und wird im Reactor nie gebaut.
2. **Kein Modul erbt vom Parent.** Alle erben direkt von `spring-boot-starter-parent`. Die `<dependencies>` des Parents wirken also nirgends.
3. **Spring-Boot-Versionen gemischt:** Parent 3.1.5, Module 3.3.3.
4. **ApplicationCatalog3 heisst `ch.bbw:bugtracker`**, also gleiche artifactId wie der Parent (`ch.clip:bugtracker`). Das JAR heisst darum `bugtracker-0.0.1-SNAPSHOT.jar`.
5. **`spring-boot-starter-actuator` doppelt** im `<dependencies>` des Parents.
6. **Hart codierte Versionen:**
   - `h2` `2.3.232` in UserManagement3, TicketManagement3 und ApplicationCatalog3
   - `spring-boot-starter-data-jpa` / `-data-rest` `3.3.3` in ApplicationCatalog3
   - `spring-cloud-starter-netflix-eureka-client` `" 4.1.3"` (mit Leerzeichen) und `spring-cloud-commons` `4.1.4` in UserManagement3
7. **`spring-cloud.version` mehrfach** in eureka-server, TicketManagement3 und ApplicationCatalog3 definiert, jeweils mit eigener BOM. UserManagement3 hat gar keine BOM.
8. **groupId uneinheitlich:** `ch.clip` (Parent, eureka-server) und `ch.bbw` (Services).
9. **Parent-`<dependencies>` passen nicht für alle:** JPA, H2, Data-REST, devtools gelten für jedes Kind, eureka-server braucht sie aber nicht.
10. Kleinigkeiten: Parent-Name `bugwracker` (Tippfehler), ungenutztes asciidoctor/restdocs-Plugin im Parent, H2/JPA-Properties in eureka-server ohne passende Dependency, verschiedene Maven-Wrapper (3.9.5 / 3.9.7).

## Abhängigkeiten (`./mvnw dependency:tree`)

Ausgaben: [`tree-eureka-server.txt`](tree-eureka-server.txt), [`tree-UserManagement3.txt`](tree-UserManagement3.txt), [`tree-TicketManagement3.txt`](tree-TicketManagement3.txt), [`tree-ApplicationCatalog3.txt`](tree-ApplicationCatalog3.txt)

**6 direkte Abhängigkeiten sind in allen drei Microservices identisch** (gleiche Version und Scope):

| Dependency | Version | Scope |
|---|---|---|
| spring-boot-starter-actuator | 3.3.3 | compile |
| spring-boot-starter-data-jpa | 3.3.3 | compile |
| spring-boot-starter-data-rest | 3.3.3 | compile |
| spring-cloud-starter-netflix-eureka-client | 4.1.3 | compile |
| h2 | 2.3.232 | runtime |
| spring-boot-starter-test | 3.3.3 | test |

Das sind die Kandidaten für eine gemeinsame Konfiguration. eureka-server hat davon nur `spring-boot-starter-test`, darum gehören sie nicht direkt in die `<dependencies>` des Parents.

Unterschiede: devtools (User, Ticket), Lombok (Ticket), web/hateoas/Testcontainers (ApplicationCatalog), spring-cloud-commons (User).

## Erweiterung: `help:effective-pom`

`./mvnw help:effective-pom` in UserManagement3 erweitert die ca. 80 Zeilen der `pom.xml` auf mehrere tausend Zeilen. Von `spring-boot-starter-parent` / `spring-boot-dependencies` geerbt werden:

- **Properties:** `java.version=17` → `maven.compiler.release=17`, `project.build.sourceEncoding=UTF-8`, `resource.delimiter=@`
- **dependencyManagement:** rund 1500 Versionen (darum braucht man bei den meisten Starters keine `<version>`)
- **pluginManagement:** Versionen und Konfiguration für compiler, surefire, jar, spring-boot-maven-plugin (inkl. `repackage`), versions, enforcer usw.
- **Resource-Filtering** für `application*.properties/yml`
