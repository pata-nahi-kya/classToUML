package Model;

import Symbol.SymbolNode;

import java.util.ArrayList;
import java.util.List;

public class MethodModel implements SymbolNode {
    private String methodName;
    private String methodReturnType;
    private String ClassOrMethodId; // Parent Class ID or Parent Method ID (for local inner methods)
    private String methodId;
    private List<ParameterModel> parameters = new ArrayList<>();
    private List<FieldModel> fields = new ArrayList<>();
    private List<String> modifiers = new ArrayList<>();
    private List<String> methodCalls = new ArrayList<>();


    @Override
    public String getId() {
        return getMethodId();
    }
    public String getMethodId() {
        if (this.methodId != null && !this.methodId.isEmpty()) {
            return this.methodId;
        }

        String baseParent = (this.ClassOrMethodId == null || this.ClassOrMethodId.isEmpty()) ? "" : this.ClassOrMethodId.trim() + "#";
        String cleanMethodName = (this.methodName == null || this.methodName.isEmpty()) ? "unknownMethod" : this.methodName.trim();

        StringBuilder sb = new StringBuilder();
        sb.append(baseParent).append(cleanMethodName).append("(");

        if (this.parameters != null) {
            for (int i = 0; i < this.parameters.size(); i++) {
                ParameterModel param = this.parameters.get(i);
                String type = (param != null && param.getParameterType() != null) ? param.getParameterType().trim() : "UnknownType";
                sb.append(type);
                if (i < this.parameters.size() - 1) {
                    sb.append(",");
                }
            }
        }
        sb.append(")");

        this.methodId = sb.toString();
        return this.methodId;
    }

    public void setClassOrMethodId(String classOrMethodId) {
        this.ClassOrMethodId = classOrMethodId;
        this.methodId = null; // Invalidate cache if parent reference shifts
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
        this.methodId = null; // Invalidate cache if method name alters
    }

    public void setParameters(List<ParameterModel> parameters) {
        this.parameters = parameters != null ? parameters : new ArrayList<>();
        this.methodId = null; // Invalidate cache if parameter structure changes
    }

    public void addParameter(ParameterModel parameter) {
        this.parameters.add(parameter);
        this.methodId = null; // Invalidate cache since signature changed
    }

    public void setMethodId(String methodId) {
        this.methodId = methodId;
    }

    public String getClassOrMethodId() { return ClassOrMethodId; }
    public String getMethodName() { return methodName; }
    public String getMethodReturnType() { return methodReturnType; }
    public List<ParameterModel> getParameters() { return parameters; }
    public List<FieldModel> getFields() { return fields; }
    public List<String> getModifiers() { return modifiers; }
    public List<String> getMethodCalls() { return methodCalls; }

    public void setMethodReturnType(String methodReturnType) { this.methodReturnType = methodReturnType; }
    public void setFields(List<FieldModel> fields) { this.fields = fields != null ? fields : new ArrayList<>(); }
    public void setModifiers(List<String> modifiers) { this.modifiers = modifiers != null ? modifiers : new ArrayList<>(); }
    public void setMethodCalls(List<String> methodCalls) { this.methodCalls = methodCalls != null ? methodCalls : new ArrayList<>(); }

    public void addMethodCall(String callDescription) { this.methodCalls.add(callDescription); }
    public void addModifier(String modifier) { this.modifiers.add(modifier); }
    public void addField(FieldModel field) { this.fields.add(field); }
}
