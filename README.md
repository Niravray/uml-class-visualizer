# UML Class Visualizer

A desktop app that reads Java source code and draws a UML class diagram from it:
classes, fields, methods, and the relationships between them (inheritance, interfaces,
associations, dependencies).

> Status: work in progress. The shared data model and exceptions are done; the parser,
> relationship resolver, diagram drawing, GUI and exporters are being built.

## How it works

```
Folder -> Parser (AST) -> Resolver -> Layout/Drawing -> GUI
                                                     -> Exporters (PNG, SVG, PlantUML, Mermaid)
```

1. **Parser** reads every `.java` file and builds an abstract syntax tree (AST) with
   [JavaParser](https://javaparser.org/).
2. **Model** (`com.umlviz.model`) stores what was found: `ClassInfo`, `FieldInfo`,
   `MethodInfo`, `Relationship`.
3. **Resolver** works out which classes are connected, and how.
4. **Drawing and GUI** show the diagram; **exporters** save it.

## Requirements

- Java 17 or newer
- Maven 3.8 or newer

## Build and test

```bash
mvn clean test
```

## Project layout

| Package | Purpose |
|---|---|
| `com.umlviz.model` | Data classes and enums shared by everything |
| `com.umlviz.exception` | Custom exceptions (`UmlToolException` and subclasses) |
| `com.umlviz.parser` | File scanner and AST visitor |
| `com.umlviz.analysis` | Relationship detection |
| `com.umlviz.render` | Layout and drawing |
| `com.umlviz.gui` | Swing user interface |
| `com.umlviz.export` | PNG, SVG, PlantUML and Mermaid export, save and load |

`sample-projects/` holds small Java projects with known correct results (see each
folder's `EXPECTED.md`) for testing the parser and resolver.

## Team

Add your names and roles here.

## License

MIT, see [LICENSE](LICENSE).
