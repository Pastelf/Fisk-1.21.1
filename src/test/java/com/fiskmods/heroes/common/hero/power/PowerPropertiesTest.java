package com.fiskmods.heroes.common.hero.power;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fiskmods.heroes.common.damage.type.DamageTypeRegistry;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/**
 * Camada 3: toda propriedade de modifier usada nos 97 poderes do mod existe no PowerProperty e é lida
 * pelo JsonType dela sem aviso. (Os modifiers em si só entram na camada 4.)
 */
class PowerPropertiesTest {
    private static final Path POWERS = Path.of(System.getProperty("fiskheroes.projectDir", "."), "src/main/resources/assets/fiskheroes/data/powers");

    @BeforeAll
    static void init() {
        DamageTypeRegistry.INSTANCE.reset(); // o reload de heropacks começa assim (registra os tipos de dano padrão)
    }

    @TestFactory
    Stream<DynamicTest> everyPowerPropertyParses() throws IOException {
        List<Path> files;
        try (Stream<Path> walk = Files.list(POWERS)) {
            files = walk.filter(p -> p.toString().endsWith(".json")).sorted().toList();
        }
        assertEquals(97, files.size());
        return files.stream().map(file -> DynamicTest.dynamicTest(file.getFileName().toString(), () -> check(file)));
    }

    private static void check(Path file) throws IOException {
        HeroPackEngine.getWarnings().clear();
        HeroPackEngine.getNavigator().reset();
        List<String> problems = new ArrayList<>();
        int props = 0;

        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8); JsonReader in = new JsonReader(reader)) {
            in.setLenient(true);
            in.beginObject();
            while (in.hasNext()) {
                String name = in.nextName();
                if (name.equals("modifiers")) {
                    in.beginObject();
                    while (in.hasNext()) {
                        String modifier = in.nextName();
                        HeroPackEngine.getNavigator().push(modifier);
                        in.beginObject();
                        while (in.hasNext()) {
                            String propName = in.nextName();
                            PowerProperty<?> prop = PowerProperty.get(propName);
                            if (prop == null) {
                                problems.add(modifier + ": propriedade desconhecida " + propName);
                                in.skipValue();
                                continue;
                            }
                            JsonToken token = in.peek();
                            HeroPackEngine.getNavigator().push(propName);
                            Object value = prop.read(in);
                            HeroPackEngine.getNavigator().back();
                            props++;
                            if (value == null) {
                                problems.add(modifier + ": " + prop + " leu null (token " + token + ")");
                            }
                        }
                        in.endObject();
                        HeroPackEngine.getNavigator().back();
                    }
                    in.endObject();
                } else if (name.equals("hud")) {
                    in.beginArray();
                    while (in.hasNext()) {
                        PowerHud.read(in);
                    }
                    in.endArray();
                } else {
                    in.skipValue();
                }
            }
            in.endObject();
        }

        HeroPackEngine.getWarnings().forEach(w -> problems.add("aviso: " + w));
        assertTrue(problems.isEmpty(), String.join("\n", problems));
        assertNotNull(file);
        assertTrue(props >= 0);
    }
}
