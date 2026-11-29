package com.fiskmods.heroes.pack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.Heroes;
import com.fiskmods.heroes.common.hero.power.PowerRegistry;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/**
 * Meta da Fase 3: o reload de heropacks carrega, do jar do mod, os 67 heróis e os 97 poderes sem nenhum aviso.
 * Usa uma pasta fiskheroes/ vazia (nenhum heropack externo).
 */
class HeroPackLoadTest {
    @Test
    void loadsEveryHeroAndPower() throws Exception {
        Path dir = Files.createTempDirectory("fiskheroes-packs");
        HeroPackEngine.getWarnings().clear();
        HeroPackEngine.getNavigator().reset();

        int packs = HeroPackLoader.INSTANCE.reload(dir, true, null);

        assertTrue(HeroPackEngine.getWarnings().isEmpty(), () -> HeroPackEngine.getWarnings().size() + " aviso(s):\n"
                + String.join("\n", HeroPackEngine.getWarnings().stream().map(Object::toString).toList()));
        assertEquals(1, packs);
        assertEquals(67, Hero.REGISTRY.size());
        assertEquals(97, PowerRegistry.size());
        assertNotNull(HeroPackLoader.INSTANCE.getPack("fiskheroes"));

        // o @HeroSupplier preenche os campos de Heroes
        assertNotNull(Heroes.the_flash);
        assertSame(Heroes.the_flash, Hero.getHeroFromName("fiskheroes:the_flash"));
        // herói que usa implement() (arquivo externo speedster_base)
        assertNotNull(Hero.getHeroFromName("fiskheroes:kid_flash"));
        assertTrue(Hero.getHeroFromName("fiskheroes:kid_flash").getPowers().contains(PowerRegistry.get("fiskheroes:speed_force")));
        // variáveis dinâmicas do heropack.json
        assertNotNull(DataVar.getDataFromName("fiskheroes:dyn/intangibility_cooldown"));
    }
}
