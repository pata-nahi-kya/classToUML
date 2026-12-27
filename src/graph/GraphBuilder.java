// FILE: graph/GraphBuilder.java
package graph;

import Model.*;
import Relationship.RelationshipModel;
import Relationship.RelationshipType;
import Symbol.SymbolTable;
import Symbol.SymbolResolver;

import java.util.ArrayList;
import java.util.List;

public class GraphBuilder {

    private GraphModel graphModel;

    public GraphModel build(ProjectModel projectModel, SymbolTable symbolTable) {
        this.graphModel = new GraphModel();
        if (projectModel != null) {
            projectBuilder(projectModel, symbolTable);
        }
        return this.graphModel;
    }

    public GraphModel build(ProjectModel projectModel) {
        return build(projectModel, null);
    }

    private void addNode(String id, String name, String type, List<String> properties) {
        GraphNode node = new GraphNode(id, name, type, properties != null ? properties : new ArrayList<>());
        this.graphModel.addNode(node);
    }

    private void addEdge(String sourceId, String targetId, String type) {
        this.graphModel.addEdge(new GraphEdge(sourceId, targetId, type));
    }

    private void projectBuilder(ProjectModel projectModel, SymbolTable symbolTable) {
        if (projectModel == null) return;

        addNode(projectModel.getProjectId(), projectModel.getProjectName(), "project", new ArrayList<>());

        if (projectModel.getPackages() != null) {
            for (PackageModel packageModel : projectModel.getPackages()) {
                packageBuilder(packageModel, symbolTable);
                addEdge(projectModel.getProjectId(), packageModel.getPackageId(), "contains_package");
            }
        }

        if (projectModel.getRelationships() != null) {
            for (RelationshipModel rel : projectModel.getRelationships()) {
                String targetId = rel.getTargetId();
                if (symbolTable != null) {
                    switch (rel.getRelationshipType()) {
                        case CALLS -> targetId = SymbolResolver.resolveTargetId(rel, symbolTable);
                        case EXTENDS, IMPLEMENTS -> {
                            String qualified = SymbolResolver.findFullyQualifiedClass(symbolTable, rel.getTargetId());
                            if (qualified != null) targetId = qualified;
                        }
                        default -> { /* NESTED_IN target is already fully qualified */ }
                    }
                }
                // Prevent dangling edges (e.g. calls to external/JDK code) by
                // materializing a lightweight placeholder node for cytoscape/plantuml.
                if (!this.graphModel.containsNode(targetId)) {
                    addNode(targetId, targetId, "external", new ArrayList<>());
                }
                addEdge(rel.getSourceId(), targetId, rel.getRelationshipType().toString());
            }
        }
    }

    private void packageBuilder(PackageModel packageModel, SymbolTable symbolTable) {
        if (packageModel == null) return;
        addNode(packageModel.getPackageId(), packageModel.getPackageName(), "package", new ArrayList<>());
        if (packageModel.getClasses() != null) {
            for (ClassModel classModel : packageModel.getClasses()) {
                classBuilder(classModel, symbolTable);
                addEdge(packageModel.getPackageId(), classModel.getClassId(), "contains_class");
            }
        }
    }

    private void classBuilder(ClassModel classModel, SymbolTable symbolTable) {
        if (classModel == null) return;
        List<String> properties = new ArrayList<>();
        if (classModel.getClassType() != null) {
            properties.add(classModel.getClassType().toString());
        }
        addNode(classModel.getClassId(), classModel.getClassName(), "class", properties);

        if (classModel.getFields() != null) {
            for (FieldModel fieldModel : classModel.getFields()) {
                fieldBuilder(fieldModel);
                addEdge(classModel.getClassId(), fieldModel.getFieldId(), "has_field");
            }
        }

        if (classModel.getMethods() != null) {
            for (MethodModel methodModel : classModel.getMethods()) {
                methodBuilder(methodModel, symbolTable);
                addEdge(classModel.getClassId(), methodModel.getMethodId(), "contains_method");
            }
        }
        // Nested classes are registered as package siblings (see JavaFileParser)
        // and link back here via a NESTED_IN relationship edge.
    }

    private void methodBuilder(MethodModel methodModel, SymbolTable symbolTable) {
        if (methodModel == null) return;
        addNode(methodModel.getMethodId(), methodModel.getMethodName(), "method", methodModel.getModifiers());

        if (methodModel.getParameters() != null) {
            for (ParameterModel paramModel : methodModel.getParameters()) {
                parameterBuilder(paramModel);
                addEdge(methodModel.getMethodId(), paramModel.getParameterId(), "has_parameter");
            }
        }

        if (methodModel.getFields() != null) {
            for (FieldModel fieldModel : methodModel.getFields()) {
                fieldBuilder(fieldModel);
                addEdge(methodModel.getMethodId(), fieldModel.getFieldId(), "has_field");
            }
        }
    }

    private void fieldBuilder(FieldModel fieldModel) {
        if (fieldModel == null) return;
        addNode(fieldModel.getFieldId(), fieldModel.getFieldName(), "field", fieldModel.getModifiers());
    }

    private void parameterBuilder(ParameterModel parameterModel) {
        if (parameterModel == null) return;
        addNode(parameterModel.getParameterId(), parameterModel.getParameterName(), "parameter", new ArrayList<>());
    }
}