package Relationship;

public class RelationshipModel {
    private String sourceId;
    private String targetId;
    private RelationshipType relationshipType;

    public void setRelationshipType(RelationshipType relationshipType) {
        this.relationshipType = relationshipType;
    }



    public void setSourceId(String sourceId) {
        this.sourceId = sourceId;
    }

    public void setTargetId(String targetId) {
        this.targetId = targetId;
    }

    public RelationshipModel(String sourceId, String targetId, RelationshipType relationshipType) {
        this.sourceId = sourceId;
        this.targetId = targetId;
        this.relationshipType = relationshipType;
    }

    public String getSourceId() {
        return sourceId;
    }

    public String getTargetId() {
        return targetId;
    }

    public RelationshipType getRelationshipType() {
        return relationshipType;
    }



}
