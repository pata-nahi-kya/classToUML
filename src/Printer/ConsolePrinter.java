package Printer;

import Model.*;
import Relationship.RelationshipModel;
import Relationship.RelationshipType;
import Symbol.SymbolTable;
import Symbol.SymbolResolver;
import java.util.List;

public class ConsolePrinter {
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String CYAN = "\u001B[36m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String PURPLE = "\u001B[35m";
    private static final String RED = "\u001B[31m";
    private static final String GRAY = "\u001B[90m";

    public static void printProjectInfo(ProjectModel projectModel) {
        if (projectModel == null) return;
        System.out.println("\n" + BOLD + CYAN + "======================================================================" + RESET);
        System.out.println(BOLD + CYAN + " 🏗️ PROJECT ARCHITECTURE REPORT" + RESET);
        System.out.println(BOLD + CYAN + "======================================================================" + RESET);
        System.out.println(BOLD + "📦 Project Name : " + RESET + GREEN + projectModel.getProjectName() + RESET);
        System.out.println(BOLD + "🔑 Project ID : " + RESET + GRAY + projectModel.getProjectId() + RESET);
        System.out.println(CYAN + "----------------------------------------------------------------------" + RESET);

        List<PackageModel> packages = projectModel.getPackages();
        if (packages != null && !packages.isEmpty()) {
            for (int i = 0; i < packages.size(); i++) {
                boolean isLast = (i == packages.size() - 1);
                printPackageInfo(packages.get(i), "", isLast);
            }
        } else {
            System.out.println(GRAY + " [No packages discovered]" + RESET);
        }
        System.out.println(BOLD + CYAN + "======================================================================\n" + RESET);
    }

    private static void printPackageInfo(PackageModel packageModel, String prefix, boolean isLast) {
        if (packageModel == null) return;
        String marker = isLast ? "└── " : "├── ";
        System.out.println(prefix + marker + BOLD + PURPLE + "📂 PACKAGE: " + packageModel.getPackageName() + RESET);
        System.out.println(prefix + (isLast ? "    " : "│   ") + GRAY + "🆔 ID: " + packageModel.getPackageId() + RESET);

        List<ClassModel> classes = packageModel.getClasses();
        String childPrefix = prefix + (isLast ? "    " : "│   ");
        if (classes != null && !classes.isEmpty()) {
            for (int i = 0; i < classes.size(); i++) {
                boolean isLastChild = (i == classes.size() - 1);
                printClassInfo(classes.get(i), childPrefix, isLastChild);
            }
        }
    }

    private static void printClassInfo(ClassModel classModel, String prefix, boolean isLast) {
        if (classModel == null) return;
        String marker = isLast ? "└── " : "├── ";
        String currentPrefix = prefix + marker;
        String childPrefix = prefix + (isLast ? "    " : "│   ");

        String mods = formatModifiers(classModel.getModifiers());
        String typeStr = classModel.getClassType() != null ? classModel.getClassType().toString() : "CLASS";
        System.out.println(currentPrefix + mods + BOLD + YELLOW + typeStr + " " + classModel.getClassName() + RESET);
        System.out.println(childPrefix + GRAY + "🆔 ID: " + classModel.getClassId() + RESET);

        if (classModel.getSuperClassName() != null && !classModel.getSuperClassName().trim().isEmpty()) {
            System.out.println(childPrefix + RED + " 🔺 Extends: " + RESET + classModel.getSuperClassName());
        }
        List<String> interfaces = classModel.getImplementedInterfaces();
        if (interfaces != null && !interfaces.isEmpty()) {
            System.out.println(childPrefix + GREEN + " 🔌 Implements: " + RESET + String.join(", ", interfaces));
        }

        List<FieldModel> fields = classModel.getFields();
        List<MethodModel> methods = classModel.getMethods();
        int totalMembers = (fields != null ? fields.size() : 0) + (methods != null ? methods.size() : 0);
        int currentMemberIndex = 0;

        if (fields != null) {
            for (FieldModel field : fields) {
                currentMemberIndex++;
                boolean isLastMember = (currentMemberIndex == totalMembers);
                printFieldInfo(field, childPrefix, isLastMember);
            }
        }
        if (methods != null) {
            for (MethodModel method : methods) {
                currentMemberIndex++;
                boolean isLastMember = (currentMemberIndex == totalMembers);
                printMethodInfo(method, childPrefix, isLastMember);
            }
        }
    }

    private static void printFieldInfo(FieldModel fieldModel, String prefix, boolean isLast) {
        if (fieldModel == null) return;
        String marker = isLast ? "└── " : "├── ";
        String mods = formatModifiers(fieldModel.getModifiers());
        System.out.println(prefix + marker + mods + CYAN + fieldModel.getFieldType() + RESET + " " + BOLD + fieldModel.getFieldName() + RESET);
        System.out.println(prefix + (isLast ? "    " : "│   ") + GRAY + "🆔 ID: " + fieldModel.getFieldId() + RESET);
    }

    private static void printMethodInfo(MethodModel methodModel, String prefix, boolean isLast) {
        if (methodModel == null) return;
        String marker = isLast ? "└── " : "├── ";
        String currentPrefix = prefix + marker;
        String childPrefix = prefix + (isLast ? "    " : "│   ");
        String mods = formatModifiers(methodModel.getModifiers());

        StringBuilder paramSig = new StringBuilder();
        List<ParameterModel> parameters = methodModel.getParameters();
        if (parameters != null) {
            for (int i = 0; i < parameters.size(); i++) {
                ParameterModel p = parameters.get(i);
                paramSig.append(CYAN).append(p.getParameterType()).append(RESET).append(" ").append(p.getParameterName());
                if (i < parameters.size() - 1) paramSig.append(", ");
            }
        }
        System.out.println(currentPrefix + mods + GREEN + methodModel.getMethodReturnType() + RESET + " " + BOLD + methodModel.getMethodName() + RESET + "(" + paramSig + ")");
        System.out.println(childPrefix + GRAY + "🆔 ID: " + methodModel.getMethodId() + RESET);

        List<FieldModel> localFields = methodModel.getFields();
        List<String> calls = methodModel.getMethodCalls();
        int totalSubItems = (localFields != null ? localFields.size() : 0) + (calls != null ? calls.size() : 0);
        int itemIndex = 0;

        if (localFields != null) {
            for (FieldModel localVar : localFields) {
                itemIndex++;
                boolean isLastSub = (itemIndex == totalSubItems);
                String subMarker = isLastSub ? "└── " : "├── ";
                System.out.println(childPrefix + subMarker + GRAY + "[LocalVar] " + RESET + CYAN + localVar.getFieldType() + RESET + " " + localVar.getFieldName() + GRAY + " (ID: " + localVar.getFieldId() + ")" + RESET);
            }
        }
        if (calls != null) {
            for (String call : calls) {
                itemIndex++;
                boolean isLastSub = (itemIndex == totalSubItems);
                String subMarker = isLastSub ? "└── " : "├── ";
                System.out.println(childPrefix + subMarker + RED + "🚀 calls ➔ " + RESET + YELLOW + call + RESET);
            }
        }
    }

    private static String formatModifiers(List<String> modifiers) {
        if (modifiers == null || modifiers.isEmpty()) return "";
        return GRAY + "[" + String.join(", ", modifiers) + "] " + RESET;
    }

    public static void printRelationships(ProjectModel projectModel, SymbolTable symbolTable) {
        if (projectModel == null || symbolTable == null) return;
        System.out.println("\n" + BOLD + YELLOW + "======================================================================" + RESET);
        System.out.println(BOLD + YELLOW + " 🔀 RESOLVED KNOWLEDGE GRAPH RELATIONSHIPS" + RESET);
        System.out.println(BOLD + YELLOW + "======================================================================" + RESET);

        List<RelationshipModel> relationships = projectModel.getRelationships();
        if (relationships == null || relationships.isEmpty()) {
            System.out.println(GRAY + " [No global connections mapped yet]" + RESET);
            System.out.println(BOLD + YELLOW + "======================================================================\n" + RESET);
            return;
        }

        for (RelationshipModel rel : relationships) {
            String currentContextId = rel.getSourceId();
            String targetId = rel.getTargetId();
            String resolvedTargetId = targetId;

            // Call the refactored, shared SymbolResolver class method
            if (rel.getRelationshipType() == RelationshipType.CALLS) {
                resolvedTargetId = SymbolResolver.resolveTargetId(rel, symbolTable);
            }

            String typeColor = rel.getRelationshipType() == RelationshipType.CALLS ? RED : GREEN;
            String targetColor = resolvedTargetId.equals(targetId) && rel.getRelationshipType() == RelationshipType.CALLS ? GRAY : PURPLE;

            System.out.printf(" %s%s%s %s%s%s %s%s%s%n",
                    CYAN, currentContextId, RESET,
                    BOLD + typeColor, rel.getRelationshipType(), RESET,
                    targetColor, resolvedTargetId, RESET);
        }
        System.out.println(BOLD + YELLOW + "======================================================================\n" + RESET);
    }
}

