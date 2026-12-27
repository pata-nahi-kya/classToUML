// FILE: graph/GraphModel.java
package graph;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class GraphModel {
    private final Map<String, GraphNode> nodesById = new LinkedHashMap<>();
    private final Map<String, GraphEdge> edgesByKey = new LinkedHashMap<>();

    public void addNode(GraphNode node) {
        if (node == null || node.getId() == null) return;
        nodesById.putIfAbsent(node.getId(), node);
    }

    public void addEdge(GraphEdge edge) {
        if (edge == null || edge.getSourceId() == null || edge.getTargetId() == null
                || edge.getRelationshipType() == null) return;
        String key = edge.getSourceId() + "|" + edge.getTargetId() + "|" + edge.getRelationshipType();
        edgesByKey.putIfAbsent(key, edge);
    }

    public boolean containsNode(String nodeId) {
        return nodeId != null && nodesById.containsKey(nodeId);
    }

    public GraphNode getNode(String nodeId) {
        return nodeId == null ? null : nodesById.get(nodeId);
    }

    public Collection<GraphNode> getNodes() {
        return nodesById.values();
    }

    public Collection<GraphEdge> getEdges() {
        return edgesByKey.values();
    }
}