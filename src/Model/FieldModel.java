package Model;

import Symbol.SymbolNode;

import java.util.ArrayList;
import java.util.List;

public class FieldModel implements SymbolNode {
    private String fieldName;
    private String fieldType;
    private String classOrMethodId;
    private String fieldId;
    private List<String> modifiers = new ArrayList<>();


    @Override
    public String getId() {
        return getFieldId();
    }
    public String getFieldId() {
        if (this.fieldId != null && !this.fieldId.isEmpty()) {
            return this.fieldId;
        }

        String cleanParent = (this.classOrMethodId == null) ? "" : this.classOrMethodId.trim();
        String cleanFieldName = (this.fieldName == null || this.fieldName.isEmpty()) ? "unknownField" : this.fieldName.trim();

        String separator = "";
        if (!cleanParent.isEmpty()) {
            separator = cleanParent.contains("(") && cleanParent.contains(")") ? "$" : "#";
        }

        this.fieldId = cleanParent + separator + cleanFieldName;
        return this.fieldId;
    }

    public void setClassOrMethodId(String classOrMethodId) {
        this.classOrMethodId = classOrMethodId;
        this.fieldId = null;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
        this.fieldId = null;
    }

    public void setFieldId(String fieldId) {
        this.fieldId = fieldId;
    }

    public String getClassOrMethodId() { return classOrMethodId; }
    public String getFieldName() { return fieldName; }
    public String getFieldType() { return fieldType; }
    public List<String> getModifiers() { return modifiers; }

    public void setFieldType(String fieldType) { this.fieldType = fieldType; }
    public void setModifiers(List<String> modifiers) { this.modifiers = modifiers != null ? modifiers : new ArrayList<>(); }
    public void addModifier(String modifier) { this.modifiers.add(modifier); }
}
