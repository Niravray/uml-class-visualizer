import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.body.*;
import com.github.javaparser.ast.nodeTypes.NodeWithModifiers;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class JavaReader {

    private List<String> skipped = new ArrayList<>();

    public JavaReader() {
        StaticJavaParser.getParserConfiguration()
                .setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_17);
    }

    // accepts any mix of .java files, folders and .zip files
    public List<ClassInfo> read(List<File> uploads) throws UmlException {
        skipped.clear();
        List<Path> files = new ArrayList<>();
        for (File upload : uploads) {
            try {
                if (upload.getName().toLowerCase().endsWith(".zip")) {
                    addJavaFiles(unzip(upload), files);
                } else {
                    addJavaFiles(upload.toPath(), files);
                }
            } catch (IOException e) {
                throw new UmlException("Could not read " + upload.getName());
            }
        }
        if (files.isEmpty()) {
            throw new UmlException("No Java files found in what you uploaded.");
        }

        List<ClassInfo> classes = new ArrayList<>();
        for (Path file : files) {
            try {
                CompilationUnit unit = StaticJavaParser.parse(file);
                for (TypeDeclaration<?> type : unit.findAll(TypeDeclaration.class)) {
                    classes.add(readClass(type));
                }
            } catch (IOException | RuntimeException e) {
                // a broken file shouldn't stop the others
                skipped.add(file.getFileName().toString());
            }
        }
        return classes;
    }

    public List<String> getSkipped() {
        return skipped;
    }

    private void addJavaFiles(Path start, List<Path> files) throws IOException {
        try (Stream<Path> paths = Files.walk(start)) {
            paths.filter(p -> p.toString().endsWith(".java")).forEach(files::add);
        }
    }

    private Path unzip(File zip) throws IOException {
        Path target = Files.createTempDirectory("uml");
        try (ZipInputStream in = new ZipInputStream(new FileInputStream(zip))) {
            ZipEntry entry;
            while ((entry = in.getNextEntry()) != null) {
                if (entry.isDirectory() || !entry.getName().endsWith(".java")) {
                    continue;
                }
                Path file = target.resolve(entry.getName()).normalize();
                // never write outside our temporary folder
                if (!file.startsWith(target)) {
                    continue;
                }
                Files.createDirectories(file.getParent());
                Files.copy(in, file, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        return target;
    }

    private ClassInfo readClass(TypeDeclaration<?> type) {
        ClassInfo info = new ClassInfo(type.getNameAsString());

        if (type instanceof ClassOrInterfaceDeclaration c) {
            if (c.isInterface()) {
                info.kind = "interface";
                c.getExtendedTypes().forEach(t -> info.interfaces.add(t.getNameAsString()));
            } else {
                if (c.isAbstract()) {
                    info.kind = "abstract";
                }
                c.getExtendedTypes().forEach(t -> info.parent = t.getNameAsString());
                c.getImplementedTypes().forEach(t -> info.interfaces.add(t.getNameAsString()));
            }
        } else if (type instanceof EnumDeclaration e) {
            info.kind = "enum";
            e.getEntries().forEach(entry -> info.fields.add(entry.getNameAsString()));
        } else if (type instanceof RecordDeclaration r) {
            info.kind = "record";
            r.getParameters().forEach(p -> info.fields.add(p.getNameAsString() + " : " + p.getTypeAsString()));
        }

        for (FieldDeclaration field : type.getFields()) {
            for (VariableDeclarator variable : field.getVariables()) {
                info.fields.add(symbol(field) + " " + variable.getNameAsString() + " : " + variable.getTypeAsString());
                info.fieldNames.add(variable.getNameAsString());
                info.fieldTypes.add(variable.getTypeAsString());
            }
        }

        for (BodyDeclaration<?> member : type.getMembers()) {
            if (member instanceof ConstructorDeclaration constructor) {
                List<String> params = new ArrayList<>();
                for (Parameter p : constructor.getParameters()) {
                    params.add(p.getNameAsString() + " : " + p.getTypeAsString());
                    info.usedTypes.add(p.getTypeAsString());
                }
                info.methods.add(symbol(constructor) + " " + info.name + "(" + String.join(", ", params) + ")");
            }
        }

        for (MethodDeclaration method : type.getMethods()) {
            List<String> params = new ArrayList<>();
            for (Parameter p : method.getParameters()) {
                params.add(p.getNameAsString() + " : " + p.getTypeAsString());
                info.usedTypes.add(p.getTypeAsString());
            }
            info.usedTypes.add(method.getTypeAsString());
            // interface methods are public even when the word is left out
            String visibility = info.kind.equals("interface") ? "+" : symbol(method);
            info.methods.add(visibility + " " + method.getNameAsString()
                    + "(" + String.join(", ", params) + ") : " + method.getTypeAsString());
        }
        return info;
    }

    private String symbol(NodeWithModifiers<?> node) {
        if (node.hasModifier(Modifier.Keyword.PUBLIC)) return "+";
        if (node.hasModifier(Modifier.Keyword.PRIVATE)) return "-";
        if (node.hasModifier(Modifier.Keyword.PROTECTED)) return "#";
        return "~";
    }
}
