package com.umlviz.parser;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.AccessSpecifier;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.ConstructorDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.body.RecordDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.umlviz.exception.UmlParseException;
import com.umlviz.model.ClassInfo;
import com.umlviz.model.ClassKind;
import com.umlviz.model.FieldInfo;
import com.umlviz.model.MethodInfo;
import com.umlviz.model.ParameterInfo;
import com.umlviz.model.Visibility;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Reads one .java file with JavaParser (the AST) and fills ClassInfo boxes.
public class JavaFileParser {

    private final JavaParser parser;

    public JavaFileParser() {
        ParserConfiguration config = new ParserConfiguration();
        config.setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_17);
        this.parser = new JavaParser(config);
    }

    public List<ClassInfo> parse(Path file) {
        CompilationUnit unit = readTree(file);
        String packageName = unit.getPackageDeclaration()
                .map(p -> p.getNameAsString())
                .orElse("");

        List<ClassInfo> result = new ArrayList<>();
        for (ClassOrInterfaceDeclaration decl : unit.findAll(ClassOrInterfaceDeclaration.class)) {
            if (!decl.isLocalClassDeclaration()) {
                result.add(convertClassOrInterface(decl, packageName));
            }
        }
        for (EnumDeclaration decl : unit.findAll(EnumDeclaration.class)) {
            result.add(convertEnum(decl, packageName));
        }
        for (RecordDeclaration decl : unit.findAll(RecordDeclaration.class)) {
            result.add(convertRecord(decl, packageName));
        }
        return result;
    }

    // Step 1: text of the file -> AST (CompilationUnit is the root of the tree).
    private CompilationUnit readTree(Path file) {
        ParseResult<CompilationUnit> parsed;
        try {
            parsed = parser.parse(file);
        } catch (IOException e) {
            throw new UmlParseException("Could not read file " + file, e);
        }
        if (!parsed.isSuccessful() || parsed.getResult().isEmpty()) {
            throw new UmlParseException("Syntax errors in " + file + ": " + parsed.getProblems());
        }
        return parsed.getResult().get();
    }

    // Step 2a: class or interface node -> ClassInfo.
    private ClassInfo convertClassOrInterface(ClassOrInterfaceDeclaration decl, String packageName) {
        ClassKind kind = ClassKind.CLASS;
        if (decl.isInterface()) {
            kind = ClassKind.INTERFACE;
        } else if (decl.isAbstract()) {
            kind = ClassKind.ABSTRACT_CLASS;
        }

        String parentName = null;
        List<String> interfaceNames = new ArrayList<>();
        if (decl.isInterface()) {
            // "interface A extends B, C" -> B and C are parent interfaces
            interfaceNames.addAll(namesOf(decl.getExtendedTypes()));
        } else {
            if (!decl.getExtendedTypes().isEmpty()) {
                parentName = decl.getExtendedTypes().get(0).getNameAsString();
            }
            interfaceNames.addAll(namesOf(decl.getImplementedTypes()));
        }

        ClassInfo info = new ClassInfo(decl.getNameAsString(), packageName, kind,
                parentName, interfaceNames);
        fillMembers(info, decl, decl.isInterface());
        return info;
    }

    // Step 2b: enum node -> ClassInfo.
    private ClassInfo convertEnum(EnumDeclaration decl, String packageName) {
        ClassInfo info = new ClassInfo(decl.getNameAsString(), packageName, ClassKind.ENUM,
                null, namesOf(decl.getImplementedTypes()));
        fillMembers(info, decl, false);
        return info;
    }

    // Step 2c: record node -> ClassInfo (record components become private final fields).
    private ClassInfo convertRecord(RecordDeclaration decl, String packageName) {
        ClassInfo info = new ClassInfo(decl.getNameAsString(), packageName, ClassKind.RECORD,
                null, namesOf(decl.getImplementedTypes()));
        for (Parameter component : decl.getParameters()) {
            info.addField(new FieldInfo(component.getNameAsString(),
                    component.getTypeAsString(), Visibility.PRIVATE, false, true));
        }
        fillMembers(info, decl, false);
        return info;
    }

    // Step 3: fields, constructors and methods (same for every kind of type).
    private void fillMembers(ClassInfo info, TypeDeclaration<?> decl, boolean inInterface) {
        for (FieldDeclaration field : decl.getFields()) {
            Visibility visibility = toVisibility(field.getAccessSpecifier(), inInterface);
            // fields inside an interface are always static and final
            boolean isStatic = field.isStatic() || inInterface;
            boolean isFinal = field.isFinal() || inInterface;
            for (VariableDeclarator variable : field.getVariables()) {
                info.addField(new FieldInfo(variable.getNameAsString(),
                        variable.getTypeAsString(), visibility, isStatic, isFinal));
            }
        }
        for (ConstructorDeclaration ctor : decl.getConstructors()) {
            info.addMethod(new MethodInfo(ctor.getNameAsString(), "",
                    parametersOf(ctor.getParameters()),
                    toVisibility(ctor.getAccessSpecifier(), false),
                    false, false, true));
        }
        for (MethodDeclaration method : decl.getMethods()) {
            boolean isAbstract = method.isAbstract()
                    || (inInterface && method.getBody().isEmpty());
            info.addMethod(new MethodInfo(method.getNameAsString(),
                    method.getTypeAsString(), parametersOf(method.getParameters()),
                    toVisibility(method.getAccessSpecifier(), inInterface),
                    method.isStatic(), isAbstract, false));
        }
    }

    private List<String> namesOf(List<ClassOrInterfaceType> types) {
        List<String> names = new ArrayList<>();
        for (ClassOrInterfaceType type : types) {
            names.add(type.getNameAsString());
        }
        return names;
    }

    private List<ParameterInfo> parametersOf(List<Parameter> parameters) {
        List<ParameterInfo> result = new ArrayList<>();
        for (Parameter p : parameters) {
            result.add(new ParameterInfo(p.getNameAsString(), p.getTypeAsString()));
        }
        return result;
    }

    private Visibility toVisibility(AccessSpecifier access, boolean inInterface) {
        return switch (access) {
            case PUBLIC -> Visibility.PUBLIC;
            case PRIVATE -> Visibility.PRIVATE;
            case PROTECTED -> Visibility.PROTECTED;
            default -> inInterface ? Visibility.PUBLIC : Visibility.PACKAGE;
        };
    }
}
