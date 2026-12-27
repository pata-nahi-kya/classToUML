package parser;

import Model.ClassModel;
import Model.FieldModel;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;

public class JavaFieldParser {

    public static void fieldParser(FieldDeclaration fieldDeclaration, ClassModel classModel ) {



        for (VariableDeclarator variableDeclarator : fieldDeclaration.getVariables()) {
            FieldModel fieldModel = new FieldModel();
            fieldModel.setClassOrMethodId(classModel.getClassId());
            fieldModel.setFieldName(variableDeclarator.getNameAsString());
            fieldModel.setFieldType(variableDeclarator.getTypeAsString());
            fieldModel.setClassOrMethodId(classModel.getClassId());
            fieldDeclaration.getModifiers().forEach(mod -> fieldModel.addModifier(mod.getKeyword().asString()));
            classModel.addFields(fieldModel);

        }
    }


}
