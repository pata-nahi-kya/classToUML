package graph;

import java.util.List;

public class GraphNode {


    String id;
    String label;
    String type;
    List<String> properties;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<String> getProperties() {
        return properties;
    }

    public void setProperties(List<String> properties) {
        this.properties = properties;
    }

    public GraphNode(String id, String label, String type, List<String> properties) {
        this.id = id;
        this.label = label;
        this.type = type;
        this.properties = properties;
    }
}
