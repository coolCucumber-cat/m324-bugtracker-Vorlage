# Aufgabe 02 – Parent-POM

Branch: `feature/parent-pom`

## Änderungen

**Parent (`pom.xml`)**
- erbt von `spring-boot-starter-parent:3.3.3` (vorher 3.1.5)
- `<modules>`: eureka-server, UserManagement3, TicketManagement3, ApplicationCatalog3
- Properties: `java.version=17`, `spring-cloud.version=2023.0.3`, `h2.version=2.3.232`
- `dependencyManagement`: `spring-cloud-dependencies`-BOM (nur noch hier)
- **kein `<dependencies>`-Block** mehr (auch der doppelte Actuator ist damit weg)
- Builder-Image für `spring-boot-maven-plugin` in `pluginManagement`, ungenutztes asciidoctor-Plugin entfernt
- Name `bugwracker` → `bugtracker`

**Module**
- `<parent>` = `ch.clip:bugtracker:0.0.1-SNAPSHOT`, `relativePath ../pom.xml`
- groupId und version werden vom Parent geerbt → alle sind jetzt `ch.clip`
- entfernte Versionen: h2 (3×), data-jpa/data-rest `3.3.3` (ApplicationCatalog3), eureka-client `" 4.1.3"` und spring-cloud-commons `4.1.4` (UserManagement3)
- entfernt: `spring-cloud.version` und die BOM in jedem Modul
- ApplicationCatalog3: `ch.bbw:bugtracker` → `ch.clip:ApplicationCatalog3`
- eureka-server: H2/JPA-Properties entfernt (keine passende Dependency)

## Entscheid: was kommt in `<dependencies>` des Parents?

**Nichts.** Alles in `<dependencies>` des Parents erhält *jedes* Modul. Actuator, Eureka-Client, JPA und H2 braucht eureka-server aber nicht (er ist selbst der Eureka-Server).
Stattdessen verwaltet der Parent nur die **Versionen** (`dependencyManagement`, Properties). Jedes Modul deklariert, was es braucht, ohne `<version>`.

## Kontrolle

`./mvnw clean verify` im Parent:

```
Reactor Summary for bugtracker 0.0.1-SNAPSHOT:
bugtracker ............. SUCCESS
eureka-server .......... SUCCESS
UserManagement3 ........ SUCCESS
TicketManagement3 ...... SUCCESS
ApplicationCatalog3 .... SUCCESS
BUILD SUCCESS
```

Der Parent wird jetzt **zuerst** gebaut (vorher zuletzt), weil alle Module von ihm erben.
Das JAR von ApplicationCatalog3 heisst jetzt `ApplicationCatalog3-0.0.1-SNAPSHOT.jar`.

Kontrolle mit `help:effective-pom` in TicketManagement3: `h2` hat Version `2.3.232` (aus dem Parent, Spring Boot allein hätte 2.2.224).

## Teilbuild `-pl` / `-am`

```
./mvnw -pl TicketManagement3 -am clean package
→ bugtracker SUCCESS, TicketManagement3 SUCCESS
```

- `-pl` (*projects*) baut nur die angegebenen Module.
- `-am` (*also make*) baut zusätzlich alle Module, von denen sie abhängen, hier den Parent.
- **Ohne `-am`** wird nur TicketManagement3 gebaut. Das klappt im Moment trotzdem, weil Maven den Parent über `relativePath` direkt aus `../pom.xml` liest. Sobald das Modul von einem anderen *Modul* abhängt (trackzilla-common, Aufgabe 04), schlägt der Build ohne `-am` fehl, wenn dieses nicht im lokalen Repository installiert ist.

## Erweiterung: maven-enforcer-plugin

Im Parent: `requireJavaVersion [17,)` und `requireMavenVersion [3.9,)`. Test mit Java 11:

```
Rule 0: RequireJavaVersion failed with message:
Detected JDK version 11.0.33-1 ... is not in the allowed range [17,).
BUILD FAILURE
```
