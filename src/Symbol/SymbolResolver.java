package Symbol;


import Model.FieldModel;
import Model.MethodModel;
import Relationship.RelationshipModel;

public class SymbolResolver {

    /**
     * Resolves a vague method call or relationship target to a fully qualified symbol path.
     */
    public static String resolveTargetId(RelationshipModel rel, SymbolTable symbolTable) {
        if (rel == null || symbolTable == null) {
            return rel != null ? rel.getTargetId() : null;
        }

        String currentContextId = rel.getSourceId();
        String targetId = rel.getTargetId();

        // Extract class scope safely from the source execution context string
        String currentClassId = currentContextId.contains("#")
                ? currentContextId.split("#")[0]
                : currentContextId;

        // CASE A: Scope exists explicitly (e.g., "userRepository.save()" or "Logger.log()")
        if (targetId.contains(".")) {
            int lastDot = targetId.lastIndexOf(".");
            String scope = targetId.substring(0, lastDot);
            String methodPart = targetId.substring(lastDot + 1);
            String cleanMethodName = methodPart.replace("()", "");

            // Step 1: scope is a variable/field — resolve its declared type, then match method
            String resolvedTypeName = resolveTypeInContext(symbolTable, currentContextId, scope);
            if (resolvedTypeName != null) {
                return matchMethodSignature(resolvedTypeName, cleanMethodName, symbolTable);
            }

            // Step 2: scope is a static class reference — match directly
            String qualifiedClassPath = findFullyQualifiedClass(symbolTable, scope);
            if (qualifiedClassPath != null) {
                return matchMethodSignature(qualifiedClassPath, cleanMethodName, symbolTable);
            }

            // Step 3: scope resolved to nothing — scope itself might be a type name used
            // as a variable name (e.g. "userService" for type "UserService").
            // Try capitalising the first letter and resolving as a class name.
            String scopeAsType = Character.toUpperCase(scope.charAt(0)) + scope.substring(1);
            String inferredClass = findFullyQualifiedClass(symbolTable, scopeAsType);
            if (inferredClass != null) {
                return matchMethodSignature(inferredClass, cleanMethodName, symbolTable);
            }
        }

        // CASE B: Implied execution scope (e.g., "validate()" -> evaluates to "this.validate()")
        else {
            String cleanMethodName = targetId.replace("()", "");
            return matchMethodSignature(currentClassId, cleanMethodName, symbolTable);
        }

        return targetId; // Fallback to raw target if unresolved
    }

    /**
     * Resolves a variable or expression token type based on active parsing block contexts.
     */
    public static String resolveTypeInContext(SymbolTable symbolTable, String activeContextId, String variableName) {
        if (symbolTable == null || activeContextId == null || variableName == null) return null;

        if (variableName.equals("this")) {
            return activeContextId.contains("#") ? activeContextId.split("#")[0] : activeContextId;
        }

        // 1. Check local variable scope
        String localVarKey = activeContextId + "$" + variableName;
        if (symbolTable.contains(localVarKey)) {
            SymbolNode node = symbolTable.find(localVarKey);
            if (node instanceof FieldModel) return ((FieldModel) node).getFieldType();
        }

        // 2. Check outer class field level fallback scope
        String classId = activeContextId.contains("#") ? activeContextId.split("#")[0] : activeContextId;
        String classFieldKey = classId + "#" + variableName;
        if (symbolTable.contains(classFieldKey)) {
            SymbolNode node = symbolTable.find(classFieldKey);
            if (node instanceof FieldModel) return ((FieldModel) node).getFieldType();
        }

        return null;
    }

    /**
     * Maps simple class references back to complete domain paths inside the tracking scope.
     */
    public static String findFullyQualifiedClass(SymbolTable symbolTable, String simpleClassName) {
        if (symbolTable == null || simpleClassName == null) return null;

        for (String key : symbolTable.keySet()) {
            if (!key.contains("#") && !key.contains("$")) {
                if (key.equals(simpleClassName) || key.endsWith("." + simpleClassName)) {
                    return key;
                }
            }
        }
        return null;
    }

    /**
     * Scans the symbol table keys to match a base lookup signature prefix.
     */
    private static String matchMethodSignature(String classId, String methodName, SymbolTable symbolTable) {
        String lookUpPrefix = classId + "#" + methodName + "(";

        for (String symbolKey : symbolTable.keySet()) {
            if (symbolKey.startsWith(lookUpPrefix)) {
                SymbolNode node = symbolTable.find(symbolKey);
                if (node instanceof MethodModel) {
                    return symbolKey;
                }
            }
        }
        return classId + "#" + methodName + "()";
    }
}

