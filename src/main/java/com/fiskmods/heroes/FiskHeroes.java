package com.fiskmods.heroes;

import com.fiskmods.heroes.common.event.hero.CommonSuitHandler;
import com.fiskmods.heroes.client.particle.SHParticles;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.SHCreativeTabs;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.component.SHDataComponents;
import com.fiskmods.heroes.common.config.SHConfig;
import com.fiskmods.heroes.common.container.SHMenus;
import com.fiskmods.heroes.common.data.var.DataEventHandler;
import com.fiskmods.heroes.common.event.CommonEntityHandler;
import com.fiskmods.heroes.common.event.CommonEventHandler;
import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.command.CommandForceSlow;
import com.fiskmods.heroes.common.data.SHServerData;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import com.fiskmods.heroes.common.proxy.CommonProxy;
import com.fiskmods.heroes.common.data.SHAttachments;
import com.fiskmods.heroes.common.entity.SHEntities;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.potion.SHPotions;
import com.fiskmods.heroes.common.tileentity.SHBlockEntities;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.pack.js.JSEngineOptions;
import com.fiskmods.heroes.pack.js.JSScript;
import com.mojang.logging.LogUtils;
import java.time.LocalDate;
import java.time.Month;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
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
    /** No cliente físico, o FiskHeroesClient troca por um ClientProxy (só é usado depois da construção dos mods). */
    public static CommonProxy proxy = new CommonProxy();

    public FiskHeroes(IEventBus modBus, ModContainer container) {
        LocalDate today = LocalDate.now();
        isAprilFirst = today.getMonth() == Month.APRIL && today.getDayOfMonth() == 1;

        ModBlocks.REGISTER.register(modBus);
        ModItems.ARMOR_MATERIALS.register(modBus);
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

        // Regras, DataVars (a ordem de Vars define os IDs de rede), efeitos de status e adaptadores do SaveHelper
        proxy.preInit();
        NeoForge.EVENT_BUS.register(DataEventHandler.INSTANCE);
        NeoForge.EVENT_BUS.register(CommonEntityHandler.INSTANCE);
        NeoForge.EVENT_BUS.register(CommonEventHandler.INSTANCE);
        NeoForge.EVENT_BUS.register(CommonSuitHandler.INSTANCE);
        NeoForge.EVENT_BUS.register(TickrateHandler.INSTANCE);
        NeoForge.EVENT_BUS.register(SHServerData.Events.INSTANCE);
        // Port: era o FMLServerStartingEvent.registerServerCommand; STUB(port): os outros 7 comandos entram na Fase 6.
        NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, e -> CommandForceSlow.register(e.getDispatcher()));
        modBus.addListener(FiskHeroes::commonSetup);

        container.registerConfig(ModConfig.Type.SERVER, SHConfig.SERVER_SPEC);
        container.registerConfig(ModConfig.Type.CLIENT, SHConfig.CLIENT_SPEC);
        container.registerConfig(ModConfig.Type.STARTUP, SHConfig.STARTUP_SPEC);
        JSEngineOptions.optimisticTypes = SHConfig.jsOptimisticTypes(); // STARTUP já está carregada aqui
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // Verificação do motor de JavaScript: se isto falhar, nenhum heropack vai carregar.
            try {
                Object result = JSScript.compile("function check() { return [1, 2, 3].map(x => x * 2).join(','); }")
                        .requireBindings().evalAndInvoke("check");
                LOGGER.info("Nashorn OK ({})", result);
            } catch (Exception e) {
                LOGGER.error("O motor de JavaScript (Nashorn) não iniciou; os heropacks não vão carregar", e);
                return;
            }
            HeroPackEngine.INSTANCE.init(FMLPaths.GAMEDIR.get());
        });
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    /** Equivalente ao {@code FiskHeroes.namespace} original: adiciona "fiskheroes:" a chaves sem namespace. */
    public static String namespace(String key) {
        return key != null && key.indexOf(':') == -1 ? MODID + ":" + key : key;
    }
}
