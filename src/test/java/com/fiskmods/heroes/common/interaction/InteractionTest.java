package com.fiskmods.heroes.common.interaction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.interaction.key.KeyIndex;
import com.fiskmods.heroes.common.interaction.key.KeyPressBase;
import com.fiskmods.heroes.common.interaction.key.KeyReleaseBase;
import com.fiskmods.heroes.common.interaction.key.KeyReleaseToggleSpeed;
import com.fiskmods.heroes.pack.TestPacks;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Teclas de poder: registro das interações, formato de rede e o mapeamento número do herói → tecla. */
class InteractionTest {
    @BeforeAll
    static void init() throws Exception {
        TestPacks.reloadDefault();
    }

    @Test
    void registryHasKeyInteractionsWithSequentialIds() {
        assertFalse(Interaction.REGISTRY.isEmpty());
        for (int i = 0; i < Interaction.REGISTRY.size(); i++) {
            assertEquals(i, Interaction.REGISTRY.get(i).id());
            assertTrue(Interaction.getInteraction(i) == Interaction.REGISTRY.get(i));
        }
        assertNull(Interaction.getInteraction(-1));
        assertNull(Interaction.getInteraction(Interaction.REGISTRY.size()));
        // 38 interações de tecla no original (KeyPress*/KeyRelease*, contando as KeyPressToggleOptional).
        assertEquals(38, Interaction.REGISTRY.stream().filter(t -> t instanceof KeyPressBase || t instanceof KeyReleaseBase).count());
    }

    private static InteractionInfo roundTrip(InteractionInfo info) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        info.toBytes(buf);
        InteractionInfo read = new InteractionInfo(buf);
        assertEquals(0, buf.readableBytes());
        return read;
    }

    @Test
    void interactionInfoRoundTrip() {
        InteractionInfo release = roundTrip(new InteractionInfo(InteractionType.KEY_RELEASE, 0, 0, 0, 0, 37, KeyIndex.ABILITY_3));
        assertEquals(InteractionType.KEY_RELEASE, release.type);
        assertEquals(37, release.pressTime);
        assertEquals(KeyIndex.ABILITY_3, release.pressIndex);

        InteractionInfo block = roundTrip(new InteractionInfo(InteractionType.RIGHT_CLICK_BLOCK, -12, 64, 300, 3, 0, 0));
        assertEquals(-12, block.x);
        assertEquals(64, block.y);
        assertEquals(300, block.z);
        assertEquals(3, block.side);

        InteractionInfo press = roundTrip(new InteractionInfo(InteractionType.KEY_PRESS, 1, 2, 3, 4, 5, 6));
        assertEquals(InteractionType.KEY_PRESS, press.type);
        assertEquals(0, press.x);
        assertEquals(0, press.pressTime);
    }

    @Test
    void heroKeyNumbersMapToIndices() {
        assertEquals(KeyIndex.ABILITY_1, KeyIndex.fromHeroKey(1));
        assertEquals(KeyIndex.ABILITY_5, KeyIndex.fromHeroKey(5));
        assertEquals(KeyIndex.ATTACK, KeyIndex.fromHeroKey(-1));
        assertEquals(KeyIndex.NONE, KeyIndex.fromHeroKey(0));
        assertEquals(KeyIndex.NONE, KeyIndex.fromHeroKey(6));
    }

    @Test
    void flashSuperSpeedIsAbility1() {
        Hero flash = Hero.getHeroFromName("fiskheroes:the_flash");
        assertNotNull(flash);
        assertEquals(KeyIndex.ABILITY_1, flash.getKey("SUPER_SPEED"));
        assertEquals(KeyIndex.ABILITY_2, flash.getKey("SLOW_MOTION"));
        assertEquals(KeyIndex.NONE, flash.getKey("NAO_EXISTE"));
        // No servidor (e nos testes) a proxy comum nunca vê tecla apertada.
        assertFalse(KeyIndex.isDown(KeyIndex.ABILITY_1));
    }

    @Test
    void keyReleaseOnlyMatchesItsOwnKey() {
        Hero flash = Hero.getHeroFromName("fiskheroes:the_flash");
        KeyReleaseToggleSpeed release = (KeyReleaseToggleSpeed) Interaction.REGISTRY.stream()
            .filter(t -> t instanceof KeyReleaseToggleSpeed).findFirst().orElseThrow();
        InteractionInfo right = new InteractionInfo(InteractionType.KEY_RELEASE, 0, 0, 0, 0, 3, KeyIndex.ABILITY_1);
        InteractionInfo wrong = new InteractionInfo(InteractionType.KEY_RELEASE, 0, 0, 0, 0, 3, KeyIndex.ABILITY_2);
        assertTrue(release.clientRequirements(null, flash, right));
        assertFalse(release.clientRequirements(null, flash, wrong));
    }
}
