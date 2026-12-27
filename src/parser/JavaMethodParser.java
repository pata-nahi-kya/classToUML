// FILE: parser/JavaMethodParser.java
package parser;

import Model.ClassModel;
import Model.FieldModel;
import Model.MethodModel;
import Model.ParameterModel;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.MethodCallExpr;

import java.util.ArrayList;
import java.util.List;

public class JavaMethodParser {

    public static void parseMethod(MethodDeclaration methodDeclaration, ClassModel classModel) {
        MethodModel methodModel = new MethodModel();
        methodModel.setMethodName(methodDeclaration.getNameAsString());
        methodModel.setMethodReturnType(methodDeclaration.getTypeAsString());
        methodModel.setClassOrMethodId(classModel.getClassId());
        methodDeclaration.getModifiers().forEach(mod -> methodModel.addModifier(mod.getKeyword().asString()));
        classModel.addMethods(methodModel);

        // Add all parameters first, then stamp them with the FINAL method signature id.
        // (Previously each parameter captured methodId mid-loop, before its own type
        // had been appended, so parameters ended up pointing at inconsistent parent ids.)
        List<ParameterModel> parameterModels = new ArrayList<>();
        for (Parameter par : methodDeclaration.getParameters()) {
            ParameterModel parameterModel = new ParameterModel();
            parameterModel.setParameterName(par.getNameAsString());
            parameterModel.setParameterType(par.getTypeAsString());
            parameterModels.add(parameterModel);
            methodModel.addParameter(parameterModel);
        }
        String finalMethodId = methodModel.getMethodId();
        for (ParameterModel parameterModel : parameterModels) {
            parameterModel.setMethodId(finalMethodId);
        }

        // Local variables, using the now-stable methodId
        methodDeclaration.findAll(VariableDeclarator.class).forEach(var -> {
            FieldModel fieldModel = new FieldModel();
            fieldModel.setFieldName(var.getNameAsString());
            fieldModel.setFieldType(var.getTypeAsString());
            fieldModel.setClassOrMethodId(finalMethodId);
            methodModel.addField(fieldModel);
        });

        // Method calls — single pass (previously duplicated, doubling every CALLS edge)
        methodDeclaration.findAll(MethodCallExpr.class).forEach(methodCall -> {
            StringBuilder callSignature = new StringBuilder();
            methodCall.getScope().ifPresent(scope -> callSignature.append(scope.toString()).append("."));
            callSignature.append(methodCall.getNameAsString()).append("()");
            methodModel.addMethodCall(callSignature.toString());
        });
    }
}