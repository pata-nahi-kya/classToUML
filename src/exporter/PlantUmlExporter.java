package exporter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class PlantUmlExporter {

    // -------------------------------------------------------------------------
    // Entry point
    // -------------------------------------------------------------------------

    public static void export(String graphJsonPath, String outputPlantUmlPath) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(new File(graphJsonPath));

        JsonNode nodesArray = root.get("nodes");
        JsonNode edgesArray = root.get("edges");

        Map<String, JsonNode> nodeById = new LinkedHashMap<>();
        if (nodesArray != null) {
            for (JsonNode node : nodesArray) {
                String id = node.get("id").asText();
                nodeById.put(id, node);
            }
        }

        List<JsonNode> edges = new ArrayList<>();
        if (edgesArray != null) {
            for (JsonNode edge : edgesArray) {
                edges.add(edge);
            }
        }

        String plantUml = buildPlantUml(nodeById, edges);
        Files.writeString(Path.of(outputPlantUmlPath), plantUml);
        System.out.println("PlantUML written to: " + outputPlantUmlPath);
    }

    // -------------------------------------------------------------------------
    // Core builder
    // -------------------------------------------------------------------------

    private static String buildPlantUml(Map<String, JsonNode> nodeById, List<JsonNode> edges) {
        StringBuilder sb = new StringBuilder();

        // ---- Pass 1: build membership maps from structural edges ----

        Map<String, List<String>> packageClasses  = new LinkedHashMap<>();
        Map<String, List<String>> classMethods     = new LinkedHashMap<>();
        Map<String, List<String>> classFields      = new LinkedHashMap<>();
        Map<String, List<String>> methodLocalVars  = new LinkedHashMap<>();

        for (JsonNode edge : edges) {
            String source = edge.get("sourceId").asText();
            String target = edge.get("targetId").asText();
            String type   = edge.get("relationshipType").asText();

            switch (type) {
                case "contains_package" -> { /* not drawn */ }
                case "contains_class"   -> packageClasses
                        .computeIfAbsent(source, k -> new ArrayList<>()).add(target);
                case "contains_method"  -> classMethods
                        .computeIfAbsent(source, k -> new ArrayList<>()).add(target);
                case "has_field" -> {
                    if (source.contains("(")) {
                        methodLocalVars.computeIfAbsent(source, k -> new ArrayList<>()).add(target);
                    } else {
                        classFields.computeIfAbsent(source, k -> new ArrayList<>()).add(target);
                    }
                }
            }
        }

        // ---- Pass 2: collect semantic edges ----

        List<String[]> extendsEdges    = new ArrayList<>();
        List<String[]> implementsEdges = new ArrayList<>();

        // key = "sourceClass→targetClass", value = set of method labels called
        Map<String, Set<String>> callEdges = new LinkedHashMap<>();

        for (JsonNode edge : edges) {
            String source = edge.get("sourceId").asText();
            String target = edge.get("targetId").asText();
            String type   = edge.get("relationshipType").asText();

            switch (type) {
                case "EXTENDS"    -> extendsEdges.add(new String[]{source, target});
                case "IMPLEMENTS" -> implementsEdges.add(new String[]{source, target});
                case "CALLS" -> {
                    String sourceClass = extractClassFromId(source);
                    String targetClass = extractClassFromId(target);

                    // Skip if either side can't be resolved to a known internal node
                    if (sourceClass == null || targetClass == null) break;
                    if (!nodeById.containsKey(sourceClass)) break;
                    if (!nodeById.containsKey(targetClass)) break;
                    if (sourceClass.equals(targetClass)) break; // skip self-calls

                    String edgeKey    = sourceClass + "→" + targetClass;
                    String methodLabel = extractMethodLabel(target);
                    callEdges.computeIfAbsent(edgeKey, k -> new LinkedHashSet<>()).add(methodLabel);
                }
            }
        }

        // ---- Pass 3: emit PlantUML ----

        sb.append("@startuml\n\n");
        sb.append("skinparam classAttributeIconSize 0\n");
        sb.append("skinparam style strictuml\n");
        sb.append("skinparam packageStyle rectangle\n\n");

        // Emit classes grouped by package
        Set<String> classesEmitted = new HashSet<>();

        for (Map.Entry<String, List<String>> entry : packageClasses.entrySet()) {
            String packageId  = entry.getKey();
            List<String> classIds = entry.getValue();
            if (classIds.isEmpty()) continue;

            String packageName = extractSimpleName(packageId);
            sb.append("package ").append(packageName).append(" {\n\n");

            for (String classId : classIds) {
                emitClass(sb, classId, nodeById, classMethods, classFields);
                classesEmitted.add(classId);
            }

            sb.append("}\n\n");
        }

        // Any class not inside a package block
        for (Map.Entry<String, JsonNode> entry : nodeById.entrySet()) {
            String id     = entry.getKey();
            JsonNode node = entry.getValue();
            String type   = node.has("type") ? node.get("type").asText() : "";
            if (type.equals("class") && !classesEmitted.contains(id)) {
                emitClass(sb, id, nodeById, classMethods, classFields);
            }
        }

        // ---- Relationships ----

        sb.append("\n' === Inheritance ===\n");
        for (String[] rel : extendsEdges) {
            // Only emit if both sides are known internal nodes
            if (!nodeById.containsKey(rel[0]) || !nodeById.containsKey(rel[1])) continue;
            sb.append(extractSimpleName(rel[0]))
                    .append(" --|> ")
                    .append(extractSimpleName(rel[1]))
                    .append("\n");
        }

        sb.append("\n' === Interface implementation ===\n");
        for (String[] rel : implementsEdges) {
            if (!nodeById.containsKey(rel[0]) || !nodeById.containsKey(rel[1])) continue;
            sb.append(extractSimpleName(rel[0]))
                    .append(" ..|> ")
                    .append(extractSimpleName(rel[1]))
                    .append("\n");
        }

        sb.append("\n' === Method calls (class level) ===\n");
        for (Map.Entry<String, Set<String>> entry : callEdges.entrySet()) {
            String[] parts      = entry.getKey().split("→", 2);
            String sourceClass  = extractSimpleName(parts[0]);
            String targetClass  = extractSimpleName(parts[1]);
            String label        = String.join(", ", entry.getValue());
            sb.append(sourceClass)
                    .append(" ..> ")
                    .append(targetClass)
                    .append(" : ")
                    .append(label)
                    .append("\n");
        }

        sb.append("\n@enduml\n");
        return sb.toString();
    }

    // -------------------------------------------------------------------------
    // Class emitter
    // -------------------------------------------------------------------------

    private static void emitClass(
            StringBuilder sb,
            String classId,
            Map<String, JsonNode> nodeById,
            Map<String, List<String>> classMethods,
            Map<String, List<String>> classFields
    ) {
        JsonNode classNode = nodeById.get(classId);
        if (classNode == null) return;

        String simpleName = classNode.has("label")
                ? classNode.get("label").asText()
                : extractSimpleName(classId);

        // Determine PlantUML keyword from properties
        String keyword = "class";
        JsonNode props = classNode.get("properties");
        if (props != null) {
            for (JsonNode p : props) {
                switch (p.asText().toUpperCase()) {
                    case "INTERFACE"  -> keyword = "interface";
                    case "ENUM"       -> keyword = "enum";
                    case "ANNOTATION" -> keyword = "annotation";
                }
            }
        }

        sb.append("  ").append(keyword).append(" ").append(simpleName).append(" {\n");

        // Class-level fields
        List<String> fieldIds = classFields.getOrDefault(classId, Collections.emptyList());
        for (String fieldId : fieldIds) {
            JsonNode fieldNode = nodeById.get(fieldId);
            if (fieldNode == null) continue;
            String fieldName  = fieldNode.get("label").asText();
            String modifiers  = extractModifiers(fieldNode);
            sb.append("    ").append(modifiers).append(fieldName).append("\n");
        }

        if (!fieldIds.isEmpty()) sb.append("\n");

        // Methods
        List<String> methodIds = classMethods.getOrDefault(classId, Collections.emptyList());
        for (String methodId : methodIds) {
            JsonNode methodNode = nodeById.get(methodId);
            if (methodNode == null) continue;
            String methodName = methodNode.get("label").asText();
            String modifiers  = extractModifiers(methodNode);
            String params     = extractParamsFromId(methodId);
            sb.append("    ").append(modifiers).append(methodName)
                    .append("(").append(params).append(")").append("\n");
        }

        sb.append("  }\n\n");
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /**
     * "pkg.ClassName#methodName(...)" → "pkg.ClassName"
     * "pkg.ClassName"                 → "pkg.ClassName"
     * "System.out.println()"          → null  (no '#' = not an internal method ID)
     */
    private static String extractClassFromId(String id) {
        if (id == null) return null;
        int hash = id.indexOf('#');
        // A valid internal method/field ID always contains '#'
        // External calls like "System.out.println()" have no '#' so we reject them
        if (hash < 0) return null;
        return id.substring(0, hash);
    }

    /**
     * "pkg.sub.ClassName" → "ClassName"
     * "pkg.ClassName#methodName(String)" → "ClassName"  (class simple name)
     */
    private static String extractSimpleName(String id) {
        if (id == null) return "";
        // Strip method/field part
        int hash = id.indexOf('#');
        String classPath = hash > 0 ? id.substring(0, hash) : id;
        // Strip package
        int dot = classPath.lastIndexOf('.');
        return dot >= 0 ? classPath.substring(dot + 1) : classPath;
    }

    /**
     * "pkg.ClassName#log(String)" → "log(String)"
     * Used as the label on CALLS arrows.
     */
    private static String extractMethodLabel(String methodId) {
        if (methodId == null) return "";
        int hash = methodId.indexOf('#');
        if (hash >= 0) return methodId.substring(hash + 1);
        return methodId;
    }

    /**
     * "pkg.ClassName#methodName(String, int)" → "String, int"
     */
    private static String extractParamsFromId(String methodId) {
        if (methodId == null) return "";
        int open  = methodId.indexOf('(');
        int close = methodId.lastIndexOf(')');
        if (open < 0 || close <= open + 1) return "";
        return methodId.substring(open + 1, close).replace(",", ", ");
    }

    /**
     * Builds PlantUML visibility/modifier prefix from a node's properties list.
     * ["private", "static"] → "-{static} "
     */
    private static String extractModifiers(JsonNode node) {
        if (node == null || !node.has("properties")) return "";
        JsonNode props     = node.get("properties");
        boolean isStatic   = false;
        boolean isAbstract = false;
        String  visibility = "";

        for (JsonNode p : props) {
            switch (p.asText().toLowerCase()) {
                case "public"    -> visibility = "+";
                case "private"   -> visibility = "-";
                case "protected" -> visibility = "#";
                case "package"   -> visibility = "~";
                case "static"    -> isStatic   = true;
                case "abstract"  -> isAbstract = true;
            }
        }

        StringBuilder mod = new StringBuilder(visibility);
        if (isStatic)   mod.append("{static} ");
        if (isAbstract) mod.append("{abstract} ");
        return mod.toString();
    }

    // -------------------------------------------------------------------------
    // Standalone main
    // -------------------------------------------------------------------------

    public static void main(String[] args) throws IOException {
        if (args.length < 2) {
            System.err.println("Usage: java PlantUmlExporter <graph.json> <output.puml>");
            return;
        }
        export(args[0], args[1]);
    }
}