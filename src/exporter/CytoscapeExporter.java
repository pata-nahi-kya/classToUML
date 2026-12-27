// FILE: exporter/CytoscapeExporter.java
package exporter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import graph.GraphEdge;
import graph.GraphModel;
import graph.GraphNode;

import java.io.File;
import java.io.IOException;

public class CytoscapeExporter {

    public static void export(GraphModel graphModel, String outputPath) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode root = mapper.createObjectNode();
        ObjectNode elements = root.putObject("elements");

        ArrayNode nodesArray = elements.putArray("nodes");
        for (GraphNode node : graphModel.getNodes()) {
            ObjectNode wrapper = nodesArray.addObject();
            ObjectNode data = wrapper.putObject("data");
            data.put("id", node.getId());
            data.put("label", node.getLabel() != null ? node.getLabel() : node.getId());
            data.put("type", node.getType());
            if (node.getProperties() != null && !node.getProperties().isEmpty()) {
                data.put("properties", String.join(",", node.getProperties()));
            }
        }

        ArrayNode edgesArray = elements.putArray("edges");
        int edgeCounter = 0;
        for (GraphEdge edge : graphModel.getEdges()) {
            ObjectNode wrapper = edgesArray.addObject();
            ObjectNode data = wrapper.putObject("data");
            data.put("id", "e" + (edgeCounter++));
            data.put("source", edge.getSourceId());
            data.put("target", edge.getTargetId());
            data.put("label", edge.getRelationshipType());
            data.put("type", edge.getRelationshipType());
        }

        mapper.writerWithDefaultPrettyPrinter().writeValue(new File(outputPath), root);
        System.out.println("Cytoscape JSON written to: " + outputPath);
    }
}