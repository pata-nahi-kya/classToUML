// FILE: parser/JavaClassParser.java
package parser;

import Model.ClassModel;
import Model.ClassType;
import com.github.javaparser.ast.body.*;

public class JavaClassParser {

    public static ClassModel parseTypeDeclaration(TypeDeclaration<?> type, String packageId) {
        ClassType typeLabel = getClassType(type);
        ClassModel classModel = new ClassModel();
        classModel.setClassType(typeLabel);
        classModel.setClassName(type.getNameAsString());
        classModel.setPackageId(packageId);

        type.getModifiers().forEach(mod -> classModel.addModifier(mod.getKeyword().asString()));

        if (type instanceof ClassOrInterfaceDeclaration classOrInterfaceDeclaration) {
            if (!classOrInterfaceDeclaration.getExtendedTypes().isEmpty()) {
                String superClassName = classOrInterfaceDeclaration.getExtendedTypes().get(0).getNameAsString();
                classModel.setSuperClassName(superClassName);
            }
            if (!classOrInterfaceDeclaration.getImplementedTypes().isEmpty()) {
                classOrInterfaceDeclaration.getImplementedTypes().forEach(implementedInterface -> {
                    String interfaceName = implementedInterface.getNameAsString();
                    classModel.addImplementedInterface(interfaceName);
                });
            }
        }

        for (FieldDeclaration fieldDeclaration : type.getFields()) {
            JavaFieldParser.fieldParser(fieldDeclaration, classModel);
        }

        for (MethodDeclaration methodDeclaration : type.getMethods()) {
            JavaMethodParser.parseMethod(methodDeclaration, classModel);
        }

        // Nested types are now kept (previously parsed then silently discarded)
        for (BodyDeclaration<?> memberType : type.getMembers()) {
            if (memberType instanceof TypeDeclaration<?> nestedType) {
                ClassModel nestedClassModel = parseTypeDeclaration(nestedType, classModel.getClassId());
                classModel.addNestedClass(nestedClassModel);
            }
        }

        return classModel;
    }

    private static ClassType getClassType(TypeDeclaration<?> type) {
        ClassType typeLabel;
        switch (type) {
            case ClassOrInterfaceDeclaration classOrInterfaceDeclaration ->
                    typeLabel = classOrInterfaceDeclaration.isInterface() ? ClassType.INTERFACE : ClassType.CLASS;
            case EnumDeclaration enumDeclaration -> typeLabel = ClassType.ENUM;
            case AnnotationDeclaration annotationDeclaration -> typeLabel = ClassType.ANNOTATION;
            default -> typeLabel = ClassType.UNKNOWN;
        }
        return typeLabel;
    }
}