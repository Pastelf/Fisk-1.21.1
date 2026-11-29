package com.fiskmods.heroes.client.sound;

import com.fiskmods.heroes.FiskHeroes;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Sons. Na 1.21 os SoundEvents precisam ser registrados (nos dois lados), além do sounds.json.
 * Fica no mesmo pacote do original ({@code client/sound}) para facilitar o port, mas é comum.
 */
public final class SHSounds {
    public static final DeferredRegister<SoundEvent> REGISTER = DeferredRegister.create(Registries.SOUND_EVENT, FiskHeroes.MODID);

    private SHSounds() {
    }
}
