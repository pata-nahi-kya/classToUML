// FILE: CLI/Main.java
package CLI;

import Model.ProjectModel;
import Printer.ConsolePrinter;
import Symbol.SymbolTable;
import exporter.CytoscapeExporter;
import exporter.JsonExporter;
import exporter.PlantUmlExporter;
import graph.GraphBuilder;
import graph.GraphModel;
import parser.JavaFileParser;

import java.io.File;
import java.io.FileNotFoundException;

public class Main {
    public static void main(String[] args) throws FileNotFoundException {
        try {
            File projectRoot = new File("/home/rakshit/phase-1/Testing/src/testproject");
            String projectName = projectRoot.getName() + "isourprojectname";

            ProjectModel projectModel = new ProjectModel(projectName);
            SymbolTable symbolTable = new SymbolTable();

            JavaFileParser.processDirectory(projectRoot, projectModel, symbolTable);

            ConsolePrinter.printProjectInfo(projectModel);
            ConsolePrinter.printRelationships(projectModel, symbolTable);

            GraphBuilder graphBuilder = new GraphBuilder();
            GraphModel graphModel = graphBuilder.build(projectModel, symbolTable);

            JsonExporter.export(graphModel, "graph.json");
            PlantUmlExporter.export("graph.json", "architecture_diagram.puml");
            CytoscapeExporter.export(graphModel, "cytoscape.json");

        } catch (Exception e) {
            System.err.println("Execution parsing failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}