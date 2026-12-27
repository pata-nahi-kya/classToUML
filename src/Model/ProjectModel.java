package Model;

import Relationship.RelationshipModel;
import Relationship.RelationshipType;
import Symbol.SymbolNode;

import java.util.ArrayList;
import java.util.List;

public class ProjectModel implements SymbolNode {
    String projectName;
    String projectId;
    List<PackageModel> packages = new ArrayList<>();
    private List<RelationshipModel> relationships = new ArrayList<>();

    public String getProjectName() {
        return projectName;
    }

    public List<PackageModel> getPackages() {
        return packages;
    }
    public void addRelationship(String sourceId, String targetId, RelationshipType type) {
        if (sourceId == null || targetId == null || type == null) return;
        for (RelationshipModel existing : this.relationships) {
            if (existing.getSourceId().equals(sourceId)
                    && existing.getTargetId().equals(targetId)
                    && existing.getRelationshipType() == type) {
                return; // already registered, skip
            }
        }
        this.relationships.add(new RelationshipModel(sourceId, targetId, type));
    }

    @Override
    public String getId(){
        return getProjectId();
    }

    public List<RelationshipModel> getRelationships() { return relationships; }

    public ProjectModel(String projectName) {
        this.projectName = projectName;
    }

    public String getProjectId() {
        this.projectId = (projectName == null) ? "unnamed" : projectName.trim();
        return this.projectId;
    }


    public void addPackage(PackageModel packageModel) {
        this.packages.add(packageModel);
    }
}
