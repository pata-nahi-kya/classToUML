// FILE: exporter/JsonExporter.java
package exporter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import graph.GraphEdge;
import graph.GraphModel;
import graph.GraphNode;

import java.io.File;
import java.io.IOException;

public class JsonExporter {

    public static void export(GraphModel graphModel, String outputPath) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode root = mapper.createObjectNode();

        ArrayNode nodesArray = root.putArray("nodes");
        for (GraphNode node : graphModel.getNodes()) {
            ObjectNode nodeJson = nodesArray.addObject();
            nodeJson.put("id", node.getId());
            nodeJson.put("label", node.getLabel());
            nodeJson.put("type", node.getType());
            ArrayNode propsArray = nodeJson.putArray("properties");
            if (node.getProperties() != null) {
                for (String prop : node.getProperties()) {
                    propsArray.add(prop);
                }
            }
        }

        ArrayNode edgesArray = root.putArray("edges");
        for (GraphEdge edge : graphModel.getEdges()) {
            ObjectNode edgeJson = edgesArray.addObject();
            edgeJson.put("sourceId", edge.getSourceId());
            edgeJson.put("targetId", edge.getTargetId());
            edgeJson.put("relationshipType", edge.getRelationshipType());
        }

        mapper.writerWithDefaultPrettyPrinter().writeValue(new File(outputPath), root);
        System.out.println("Graph JSON written to: " + outputPath);
    }
}