// FILE: Model/ClassModel.java
package Model;

import Symbol.SymbolNode;

import java.util.ArrayList;
import java.util.List;

public class ClassModel implements SymbolNode {
    String className;
    ClassType classType;
    String packageId;
    List<MethodModel> methods = new ArrayList<>();
    List<FieldModel> fields = new ArrayList<>();
    List<String> implementedInterfaces = new ArrayList<>();
    String superClassName;
    private List<String> modifiers = new ArrayList<>();
    private List<ClassModel> nestedClasses = new ArrayList<>();
    String classId;

    @Override
    public String getId() {
        return classId;
    }

    public void setPackageId(String packageId) {
        this.packageId = packageId;
    }

    public String getPackageId() {
        return packageId;
    }

    public String getClassId() {
        if (this.classId != null && !this.classId.isEmpty()) {
            return this.classId;
        }
        String basePackage = (this.packageId == null || this.packageId.isEmpty()) ? "" : this.packageId.trim() + ".";
        String cleanClass = (this.className == null || this.className.isEmpty()) ? "UnknownClass" : this.className.trim();
        this.classId = basePackage + cleanClass;
        return this.classId;
    }

    public String getClassName() {
        return className;
    }

    public ClassType getClassType() {
        return classType;
    }

    public List<MethodModel> getMethods() {
        return methods;
    }

    public List<FieldModel> getFields() {
        return fields;
    }

    public List<String> getImplementedInterfaces() {
        return implementedInterfaces;
    }

    public String getSuperClassName() {
        return superClassName;
    }

    public List<String> getModifiers() { return modifiers; }

    public void addModifier(String modifier) { this.modifiers.add(modifier); }

    public List<ClassModel> getNestedClasses() { return nestedClasses; }

    public void addNestedClass(ClassModel nestedClass) {
        if (nestedClass != null) this.nestedClasses.add(nestedClass);
    }

    public void setSuperClassName(String superClassName) {
        this.superClassName = superClassName;
    }

    public void addImplementedInterface(String implementedInterface) {
        this.implementedInterfaces.add(implementedInterface);
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public void setClassType(ClassType classType) {
        this.classType = classType;
    }

    public void addMethods(MethodModel method) {
        this.methods.add(method);
    }

    public void addFields(FieldModel field) {
        this.fields.add(field);
    }
}