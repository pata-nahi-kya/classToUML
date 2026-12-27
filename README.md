# Code Knowledge Graph

Code Knowledge Graph is a Java static-analysis tool that scans Java source files and converts their structure into a connected knowledge graph.

The project uses JavaParser to extract classes, packages, fields, methods, parameters, local variables, inheritance, interface implementations, nested classes, and method calls. It then:

1. Prints a readable architecture report in the console.
2. Builds an in-memory graph of projects, packages, classes, members, and relationships.
3. Exports the graph as JSON, Cytoscape JSON, and PlantUML.

## How It Works

The analysis flow is:

```text
Java source files
  -> JavaFileParser
  -> Model objects (Project, Package, Class, Field, Method, Parameter)
  -> SymbolTable
  -> Relationship collection
  -> GraphBuilder
  -> Console / JSON / Cytoscape / PlantUML exporters
```

### Parsing

`JavaFileParser` recursively searches a directory for `.java` files. `JavaClassParser` and `JavaMethodParser` convert JavaParser syntax nodes into project model objects.

The parser records:

- Packages and classes
- Classes, interfaces, enums, and annotations
- Fields and method parameters
- Method local variables
- Class modifiers and member modifiers
- Nested classes
- Superclasses and implemented interfaces
- Method calls

### Symbol Resolution

`SymbolTable` indexes packages, classes, fields, methods, and local variables. `SymbolResolver` uses that index to:

- Resolve local variables and class fields to their declared types
- Resolve static class references
- Match method calls to method signatures
- Reduce unresolved calls to symbolic or external nodes

### Graph Construction

`GraphBuilder` creates nodes for projects, packages, classes, fields, methods, and parameters. It creates edges for containment and relationships such as:

- `contains_package`
- `contains_class`
- `contains_method`
- `has_field`
- `has_parameter`
- `EXTENDS`
- `IMPLEMENTS`
- `CALLS`
- `NESTED_IN`

## Project Structure

```text
src/
├── CLI/            Application entry point
├── Model/          Project, package, class, member, and relationship data models
├── Printer/        Console architecture report
├── Relationship/   Relationship types and relationship models
├── Symbol/         Symbol table and symbol resolution
├── exporter/       JSON, PlantUML, and Cytoscape exporters
├── graph/          In-memory graph nodes and edges
├── parser/         Java source parsing
├── scanner/        File scanning support
└── testproject/    Example Java project analyzed by the application
```

## Requirements

- JDK 21 or newer
- Maven
- Internet access during the first Maven dependency download

Dependencies:

- JavaParser Core `3.26.3`
- Jackson Databind `2.18.2`

## Running the Project

The source tree is not under Maven's default `src/main/java` directory, and `CLI.Main` currently has a fixed sample input path:

```text
src/testproject
```

Compile the source manually from the repository root:

```bash
mkdir -p target/classes

CP="$HOME/.m2/repository/com/github/javaparser/javaparser-core/3.26.3/javaparser-core-3.26.3.jar:$HOME/.m2/repository/com/fasterxml/jackson/core/jackson-databind/2.18.2/jackson-databind-2.18.2.jar:$HOME/.m2/repository/com/fasterxml/jackson/core/jackson-core/2.18.2/jackson-core-2.18.2.jar:$HOME/.m2/repository/com/fasterxml/jackson/core/jackson-annotations/2.18.2/jackson-annotations-2.18.2.jar"

javac -d target/classes -cp "$CP" $(find src -name "*.java")

java -cp "target/classes:$CP" CLI.Main
```

To analyze another project, change the `projectRoot` path in `CLI.Main` and recompile.

## Generated Files

After running `CLI.Main`, the following files are created in the repository root:

| File | Description |
|---|---|
| `graph.json` | Complete graph in a simple nodes-and-edges JSON format |
| `cytoscape.json` | Graph formatted for Cytoscape.js |
| `architecture_diagram.puml` | PlantUML class diagram for inheritance, implementation, packages, fields, methods, and method calls |

You can view `architecture_diagram.puml` with a PlantUML renderer or the PlantUML VS Code extension. `cytoscape.json` can be loaded by a Cytoscape-compatible viewer.

## Output Formats

### Console

`ConsolePrinter` prints:

- The discovered project and package hierarchy
- Classes and their members
- Modifiers and visibility
- Relationships and resolved targets

### Graph JSON

`graph.json` contains node labels, types, properties, and directed edges:

```json
{
  "nodes": [],
  "edges": []
}
```

### Cytoscape JSON

`cytoscape.json` uses Cytoscape.js elements:

```json
{
  "elements": {
    "nodes": [],
    "edges": []
  }
}
```

## Example Input

The sample project in `src/testproject` demonstrates classes, interfaces, inheritance, fields, methods, nested classes, services, repositories, and method calls.

## Limitations

- The input directory is currently hard-coded in `CLI.Main`.
- Analysis is static; it does not execute the source project.
- Method-call resolution is heuristic and can leave external or unresolved calls as symbolic nodes.
- Maven dependencies are declared, but the source layout is not configured as the default Maven source directory.
