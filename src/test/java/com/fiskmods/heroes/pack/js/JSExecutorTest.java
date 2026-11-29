package com.fiskmods.heroes.pack.js;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import javax.script.ScriptException;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

/** Garante que o Nashorn standalone roda os scripts dos heropacks como o Nashorn do Java 8 rodava. */
class JSExecutorTest {
    private static final Path ASSETS = Path.of(System.getProperty("fiskheroes.projectDir", "."), "src/main/resources/assets");

    @Test
    void runsFunctionsAndBindings() throws Exception {
        JSScript script = JSScript.compile("function init(x) { return x * factor; }").requireBindings();
        script.bind("factor", 3);
        script.eval();
        assertEquals(6.0, ((Number) script.invoke("init", 2)).doubleValue());
    }

    @Test
    void convertsArrowFunctions() throws Exception {
        JSScript script = JSScript.compile("var f = (a, b) => a + b; var g = x => { return x * 2; }; function t() { return g(f(1, 2)); }")
                .requireBindings();
        script.eval();
        assertEquals(6.0, ((Number) script.invoke("t")).doubleValue());
    }

    @Test
    void blocksJavaAccess() throws Exception {
        JSScript script = JSScript.compile("function t() { return Java.type('java.lang.System'); }").requireBindings();
        script.eval();
        assertThrows(ScriptException.class, () -> script.invoke("t"));
    }

    @TestFactory
    Stream<DynamicTest> everyHeropackScriptCompiles() throws IOException {
        List<Path> files;
        try (Stream<Path> walk = Files.walk(ASSETS)) {
            files = walk.filter(p -> p.toString().endsWith(".js")).sorted().toList();
        }
        return files.stream().map(file -> DynamicTest.dynamicTest(ASSETS.relativize(file).toString(),
                () -> JSExecutor.compile(Files.readString(file, StandardCharsets.UTF_8))));
    }
}
