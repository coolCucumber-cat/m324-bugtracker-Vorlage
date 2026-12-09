# trackzilla-reporting

Separates Maven-Projekt (kein Modul des Bugtrackers), das `ch.clip:trackzilla-common` aus GitHub Packages lädt.

```
GITHUB_TOKEN=$(gh auth token) ./mvnw -U clean package
GITHUB_TOKEN=$(gh auth token) ./mvnw -q exec:java
```

Voraussetzung: `~/.m2/settings.xml` mit `<server><id>github</id>` (siehe `docs/Aufgabe-06.md`).
