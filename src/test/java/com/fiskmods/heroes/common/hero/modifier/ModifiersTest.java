package com.fiskmods.heroes.common.hero.modifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.type.DamageTypeRegistry;
import com.fiskmods.heroes.common.hero.power.Power;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.PowerRegistry;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.pack.ReloadContainer;
import com.google.gson.stream.JsonReader;
import java.io.Reader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.pack.TestPacks;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Camada 4: os modifiers estão registrados com as propriedades deles, e os 97 poderes do mod carregam sem aviso. */
class ModifiersTest {
    private static final Path POWERS = Path.of(System.getProperty("fiskheroes.projectDir", "."), "src/main/resources/assets/fiskheroes/data/powers");

    @BeforeAll
    static void init() {
        DamageTypeRegistry.INSTANCE.reset();
    }

    @AfterAll
    static void restorePacks() throws Exception {
        TestPacks.reloadDefault();
    }

    @Test
    void everyModifierIsRegistered() throws Exception {
        int n = 0;
        for (Field field : Modifier.class.getFields()) {
            if (field.getType() == Modifier.class) {
                Modifier modifier = (Modifier)field.get(null);
                String name = "fiskheroes:" + field.getName().toLowerCase(Locale.ROOT);
                assertSame(modifier, Modifier.getModifierFromName(name), name);
                assertEquals(name, modifier.getName());
                n++;
            }
        }
        assertEquals(68, n);
        assertEquals(68, Modifier.REGISTRY.size());
        assertTrue(Modifier.HEAT_VISION instanceof ModifierHeatVision);
        assertTrue(Modifier.HEAT_VISION.getProperties().containsKey(PowerProperty.RANGE));
        // propriedades float registram uma regra multiplicadora por modifier
        assertNotNull(Rule.getFromName("fiskheroes:heat_vision.range"), () -> String.valueOf(Rule.REGISTRY.getKeys().stream().filter(k -> k.contains("heat")).toList()) + " / " + Rule.REGISTRY.size() + " / " + Modifier.HEAT_VISION.getProperties().keySet());
    }

    @Test
    void everyPowerLoads() throws Exception {
        HeroPackEngine.getWarnings().clear();
        HeroPackEngine.getNavigator().reset();
        ReloadContainer reload = new ReloadContainer();
        List<Path> files;
        try (Stream<Path> list = Files.list(POWERS)) {
            files = list.filter(p -> p.toString().endsWith(".json")).sorted().toList();
        }

        for (Path file : files) {
            String id = file.getFileName().toString().replace(".json", "");
            HeroPackEngine.getNavigator().push("fiskheroes:" + id);
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8); JsonReader in = new JsonReader(reader)) {
                in.setLenient(true);
                Power power = new Power.Adapter().deserialize(in);
                assertNotNull(power, id);
                assertTrue(power.size() > 0 || id.equals("none"), id + " sem modifiers");
                reload.powers.put(ResourceLocation.fromNamespaceAndPath("fiskheroes", id), power);
            }
            HeroPackEngine.getNavigator().back();
        }

        PowerRegistry.INSTANCE.reset();
        PowerRegistry.INSTANCE.inject(reload);
        assertEquals(97, PowerRegistry.size());
        assertEquals("fiskheroes:speed_force", PowerRegistry.get("speed_force").getName());
        assertTrue(PowerRegistry.get("speed_force").size() > 0);
        assertTrue(HeroPackEngine.getWarnings().isEmpty(), () -> String.join("\n", HeroPackEngine.getWarnings().stream().map(Object::toString).toList()));
    }
}
