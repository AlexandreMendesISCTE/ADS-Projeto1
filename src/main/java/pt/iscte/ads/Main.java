package pt.iscte.ads;

import org.eclipse.jdt.core.dom.ASTParser;
import org.eclipse.jdt.core.dom.AST;
import org.eclipse.jdt.core.dom.CompilationUnit;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.out.println("Uso: java -jar ads-projeto1.jar <diretorio-ou-projeto-maven>");
            return;
        }

        Path root = Paths.get(args[0]).toAbsolutePath().normalize();
        if (!Files.exists(root) || !Files.isDirectory(root)) {
            System.err.println("Caminho inválido: " + root);
            System.exit(1);
        }

        List<Path> javaFiles = listJavaFiles(root);
        System.out.println("Encontrados " + javaFiles.size() + " ficheiros .java em " + root);

        for (Path file : javaFiles) {
            String source = Files.readString(file, StandardCharsets.UTF_8);
            CompilationUnit cu = parseToCompilationUnit(source);
            String unitName = cu.getTypeRoot() != null ? cu.getTypeRoot().getElementName() : file.getFileName().toString();
            System.out.println("- AST construída: " + unitName);
        }
    }

    private static List<Path> listJavaFiles(Path root) throws IOException {
        List<Path> files = new ArrayList<>();
        try (Stream<Path> stream = Files.walk(root)) {
            files = stream
                    .filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }
        return files;
    }

    private static CompilationUnit parseToCompilationUnit(String source) {
        ASTParser parser = ASTParser.newParser(AST.getJLSLatest());
        parser.setSource(source.toCharArray());
        parser.setKind(ASTParser.K_COMPILATION_UNIT);
        parser.setResolveBindings(false);
        parser.setBindingsRecovery(false);
        parser.setStatementsRecovery(true);
        return (CompilationUnit) parser.createAST(null);
    }
}


