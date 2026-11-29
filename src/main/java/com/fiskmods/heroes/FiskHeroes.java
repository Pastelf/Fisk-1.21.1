package com.fiskmods.heroes;

import com.fiskmods.heroes.client.particle.SHParticles;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.SHCreativeTabs;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.component.SHDataComponents;
import com.fiskmods.heroes.common.config.SHConfig;
import com.fiskmods.heroes.common.container.SHMenus;
import com.fiskmods.heroes.common.data.SHAttachments;
import com.fiskmods.heroes.common.entity.SHEntities;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.potion.SHPotions;
import com.fiskmods.heroes.common.tileentity.SHBlockEntities;
import com.mojang.logging.LogUtils;
import java.time.LocalDate;
import java.time.Month;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

/**
 * Fisk's Superheroes — port do 1.7.10 (2.4.0) para NeoForge 1.21.1.
 * Mod original por FiskFille.
 */
@Mod(FiskHeroes.MODID)
public class FiskHeroes {
    public static final String MODID = "fiskheroes";
    public static final String NAME = "Fisk's Superheroes";
    public static final String VERSION = "2.4.0";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static boolean isAprilFirst;

    public FiskHeroes(IEventBus modBus, ModContainer container) {
        LocalDate today = LocalDate.now();
        isAprilFirst = today.getMonth() == Month.APRIL && today.getDayOfMonth() == 1;

        ModBlocks.REGISTER.register(modBus);
        ModItems.REGISTER.register(modBus);
        SHDataComponents.REGISTER.register(modBus);
        SHEntities.REGISTER.register(modBus);
        SHBlockEntities.REGISTER.register(modBus);
        SHMenus.REGISTER.register(modBus);
        SHSounds.REGISTER.register(modBus);
        SHParticles.REGISTER.register(modBus);
        SHPotions.REGISTER.register(modBus);
        SHAttachments.REGISTER.register(modBus);
        SHCreativeTabs.REGISTER.register(modBus);

        modBus.addListener(SHNetworkManager::register);

        container.registerConfig(ModConfig.Type.SERVER, SHConfig.SERVER_SPEC);
        container.registerConfig(ModConfig.Type.CLIENT, SHConfig.CLIENT_SPEC);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    /** Equivalente ao {@code FiskHeroes.namespace} original: adiciona "fiskheroes:" a chaves sem namespace. */
    public static String namespace(String key) {
        return key != null && key.indexOf(':') == -1 ? MODID + ":" + key : key;
    }
}
