package com.fiskmods.heroes.client;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.proxy.ClientProxy;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Entrada do lado cliente (substitui o ClientProxy). Registra a tela de configuração e o ClientProxy. */
@Mod(value = FiskHeroes.MODID, dist = Dist.CLIENT)
public class FiskHeroesClient {
    public FiskHeroesClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        FiskHeroes.proxy = new ClientProxy();
    }
}
