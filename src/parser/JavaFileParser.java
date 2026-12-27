// FILE: parser/JavaFileParser.java
package parser;

import Model.*;
import Relationship.RelationshipType;
import Symbol.SymbolTable;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.PackageDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;

import java.io.File;
import java.util.Optional;

public class JavaFileParser {

    public static void processDirectory(File directory, ProjectModel projectModel, SymbolTable symbolTable) {
        File[] files = directory.listFiles();
        if (files == null) return;
        for (File file : files) {
            if (file.isDirectory()) {
                processDirectory(file, projectModel, symbolTable);
            } else if (file.getName().endsWith(".java")) {
                processJavaFile(file, projectModel, symbolTable);
            }
        }
    }

    private static void processJavaFile(File sourceFile, ProjectModel projectModel, SymbolTable symbolTable) {
        try {
            CompilationUnit cu = StaticJavaParser.parse(sourceFile);
            Optional<PackageDeclaration> packageDeclaration = cu.getPackageDeclaration();
            String packageName = packageDeclaration.isPresent() ? packageDeclaration.get().getNameAsString() : "default";

            PackageModel packageModel = projectModel.getPackages().stream()
                    .filter(p -> p.getPackageName().equals(packageName))
                    .findFirst()
                    .orElseGet(() -> {
                        PackageModel newPackage = new PackageModel(packageName);
                        newPackage.setProjectId(projectModel.getProjectId());
                        symbolTable.register(newPackage);
                        projectModel.addPackage(newPackage);
                        return newPackage;
                    });

            for (TypeDeclaration<?> type : cu.getTypes()) {
                ClassModel classModel = JavaClassParser.parseTypeDeclaration(type, packageModel.getPackageId());
                registerClassHierarchy(classModel, packageModel, projectModel, symbolTable, null);
            }
        } catch (Exception e) {
            System.err.println("Failed to parse file " + sourceFile.getAbsolutePath() + ": " + e.getMessage());
        }
    }

    /**
     * Registers a class, and recursively any nested classes, into the package,
     * symbol table, and relationship graph. Nested classes get an extra
     * NESTED_IN relationship pointing back at their enclosing class instead of
     * being silently dropped.
     */
    private static void registerClassHierarchy(ClassModel classModel, PackageModel packageModel,
                                               ProjectModel projectModel, SymbolTable symbolTable,
                                               String outerClassId) {
        if (classModel == null) return;

        packageModel.addClass(classModel);
        symbolTable.register(classModel);
        String sourceClassId = classModel.getClassId();

        if (outerClassId != null) {
            projectModel.addRelationship(sourceClassId, outerClassId, RelationshipType.NESTED_IN);
        }

        if (classModel.getSuperClassName() != null && !classModel.getSuperClassName().trim().isEmpty()) {
            projectModel.addRelationship(sourceClassId, classModel.getSuperClassName().trim(), RelationshipType.EXTENDS);
        }

        if (classModel.getImplementedInterfaces() != null) {
            for (String iface : classModel.getImplementedInterfaces()) {
                projectModel.addRelationship(sourceClassId, iface.trim(), RelationshipType.IMPLEMENTS);
            }
        }

        if (classModel.getFields() != null) {
            for (FieldModel fieldModel : classModel.getFields()) {
                symbolTable.register(fieldModel);
            }
        }

        if (classModel.getMethods() != null) {
            for (MethodModel method : classModel.getMethods()) {
                symbolTable.register(method);
                if (method.getFields() != null) {
                    for (FieldModel field : method.getFields()) {
                        symbolTable.register(field);
                    }
                }
                String sourceMethodId = method.getMethodId();
                if (method.getMethodCalls() != null) {
                    for (String rawCallTrace : method.getMethodCalls()) {
                        projectModel.addRelationship(sourceMethodId, rawCallTrace, RelationshipType.CALLS);
                    }
                }
            }
        }

        if (classModel.getNestedClasses() != null) {
            for (ClassModel nested : classModel.getNestedClasses()) {
                registerClassHierarchy(nested, packageModel, projectModel, symbolTable, sourceClassId);
            }
        }
    }
}