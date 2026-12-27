package Model;

import Symbol.SymbolNode;

import java.util.ArrayList;
import java.util.List;

public class PackageModel implements SymbolNode {
    String packageName;
    String packageId;
    String projectId;
    List<ClassModel> classes = new ArrayList<>();
    public String getPackageName() {
        return packageName;
    }
    public List<ClassModel> getClasses() {
        return classes;
    }
    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }
    public void setClasses(List<ClassModel> classes) {
        this.classes = classes;
    }
    public void  addClass(ClassModel classModel) {
        this.classes.add(classModel);
    }
    public PackageModel(String packageName) {
        this.packageName = packageName;
    }
    public void setPackageId(String packageId) {
        this.packageId = packageId;
    }
    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }
    @Override
    public String getId(){
        return getPackageId();
    }
    public String getPackageId() {
        if (this.packageId != null && !this.packageId.isEmpty()) {
            return this.packageId;
        }
        String baseProject = (this.projectId == null || this.projectId.isEmpty()) ? "" : this.projectId.trim() + ".";
        String cleanPackage = (this.packageName == null || this.packageName.isEmpty()) ? "unnamedpackage" : this.packageName.trim();
        if (!baseProject.isEmpty() && cleanPackage.startsWith(this.projectId)) {
            this.packageId = cleanPackage;
        } else {
            this.packageId = baseProject + cleanPackage;
        }
        return this.packageId;
    }

}
