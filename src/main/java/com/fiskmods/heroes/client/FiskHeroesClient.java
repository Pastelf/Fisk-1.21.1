package com.fiskmods.heroes.client;

import com.fiskmods.heroes.FiskHeroes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Entrada do lado cliente (substitui o ClientProxy). Por enquanto só registra a tela de configuração. */
@Mod(value = FiskHeroes.MODID, dist = Dist.CLIENT)
public class FiskHeroesClient {
    public FiskHeroesClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
