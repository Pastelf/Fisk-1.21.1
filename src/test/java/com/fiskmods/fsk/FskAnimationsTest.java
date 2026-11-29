package com.fiskmods.fsk;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/** Compila e executa todas as animações .fsk do mod com a linguagem portada. */
class FskAnimationsTest {
    private static final Path ASSETS = Path.of(System.getProperty("fiskheroes.projectDir", "."), "src/main/resources/assets");

    @TestFactory
    Stream<DynamicTest> everyAnimationCompilesAndRuns() throws IOException {
        List<Path> files;
        try (Stream<Path> walk = Files.walk(ASSETS)) {
            files = walk.filter(p -> p.toString().endsWith(".fsk")).sorted().toList();
        }
        return files.stream().map(file -> DynamicTest.dynamicTest(ASSETS.relativize(file).toString(), () -> {
            String raw = Files.readString(file, StandardCharsets.UTF_8);
            Script script = Compiler.compile(raw);
            assertNotNull(script);
            script.addListener((name, args) -> { }).run();
        }));
    }
}
