package com.fiskmods.heroes.pack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fiskmods.heroes.common.damage.type.DamageTypeRegistry;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.Tier;
import com.fiskmods.heroes.common.hero.power.Power;
import com.fiskmods.heroes.common.hero.power.PowerRegistry;
import com.fiskmods.heroes.pack.js.JSScript;
import com.google.gson.Gson;
import com.google.gson.stream.JsonReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

/**
 * Camada 5: os heróis que não usam implement() (45 dos 67) rodam o init(hero) do script, viram HeroJS e entram no
 * registro de heróis sem aviso. Os outros 22 dependem dos arquivos externos, que vêm com o loader (camada 6).
 */
class JSHeroTest {
    private static final Path DATA = Path.of(System.getProperty("fiskheroes.projectDir", "."), "src/main/resources/assets/fiskheroes/data");

    private static List<Path> list(String dir, String ext) throws Exception {
        try (Stream<Path> s = Files.list(DATA.resolve(dir))) {
            return s.filter(p -> p.toString().endsWith(ext)).sorted().toList();
        }
    }

    @AfterAll
    static void restorePacks() throws Exception {
        TestPacks.reloadDefault();
    }

    @Test
    void standaloneHeroesLoad() throws Exception {
        DamageTypeRegistry.INSTANCE.reset();
        // o loader (camada 6) lê isto do heropack.json; aqui é feito à mão
        Path packInfo = Path.of(System.getProperty("fiskheroes.projectDir", "."), "src/main/resources/heropack.json");
        Map<?, ?> info = new Gson().fromJson(Files.readString(packInfo, StandardCharsets.UTF_8), Map.class);
        DamageTypeRegistry.INSTANCE.process((Map<?, ?>)info.get("damageTypes"));
        HeroPackEngine.getWarnings().clear();
        HeroPackEngine.getNavigator().reset();
        ReloadContainer reload = new ReloadContainer();

        for (Path file : list("powers", ".json")) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8); JsonReader in = new JsonReader(reader)) {
                in.setLenient(true);
                reload.powers.put(ResourceLocation.fromNamespaceAndPath("fiskheroes", file.getFileName().toString().replace(".json", "")), new Power.Adapter().deserialize(in));
            }
        }
        PowerRegistry.INSTANCE.reset();
        PowerRegistry.INSTANCE.inject(reload);

        int n = 0;
        for (Path file : list("heroes", ".js")) {
            String raw = Files.readString(file, StandardCharsets.UTF_8);
            if (raw.contains("implement(")) {
                continue;
            }
            String id = file.getFileName().toString().replace(".js", "");
            HeroPackEngine.getNavigator().push("fiskheroes:" + id);
            JSScript script = JSScript.compile(raw).requireBindings();
            script.bind("implement", (Function<String, Object>)s -> {
                throw new IllegalStateException("implement() não esperado em " + id);
            });
            script.eval();
            JSHero hero = new JSHero();
            script.invoke("init", hero);
            reload.heroes.put(ResourceLocation.fromNamespaceAndPath("fiskheroes", id), hero.new HeroJS());
            HeroPackEngine.getNavigator().back();
            n++;
        }

        Hero.REGISTRY.reset();
        Hero.REGISTRY.inject(reload);
        assertEquals(45, n);
        assertEquals(45, Hero.REGISTRY.size());
        assertTrue(HeroPackEngine.getWarnings().isEmpty(), () -> String.join("\n", HeroPackEngine.getWarnings().stream().map(Object::toString).toList()));

        Hero hero = Hero.getHeroFromName("fiskheroes:batman_dceu");
        assertNotNull(hero);
        assertEquals("fiskheroes:batman_dceu", hero.getName());
        assertTrue(hero.getArmorSignature() != 0, "assinatura de armadura vazia");
        assertTrue(hero.getTier().compareTo(Tier.T1) >= 0);
        assertNotNull(hero.getDefault());
    }
}
