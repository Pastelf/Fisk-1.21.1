package com.fiskmods.heroes.client;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.keybinds.SHKeyBinds;
import com.fiskmods.heroes.common.config.SHConfig;
import com.fiskmods.heroes.common.event.ClientEventHandler;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.render.hero.HeroArmorItemModel;
import com.fiskmods.heroes.client.render.hero.HeroEffectLayer;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import com.fiskmods.heroes.client.render.effect.EffectTrail;
import com.fiskmods.heroes.client.render.hero.HeroArmorClientExtensions;
import com.fiskmods.heroes.client.render.hero.property.RenderProps;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import com.fiskmods.heroes.common.event.ClientInputHandler;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.NeoForge;
import com.fiskmods.heroes.common.proxy.ClientProxy;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Entrada do lado cliente (substitui o ClientProxy). Registra a tela de configuração, o ClientProxy e as teclas. */
@Mod(value = FiskHeroes.MODID, dist = Dist.CLIENT)
public class FiskHeroesClient {
    public FiskHeroesClient(ModContainer container, IEventBus modBus) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        FiskHeroes.proxy = new ClientProxy();
        modBus.addListener(SHKeyBinds::register);
        modBus.addListener(ModConfigEvent.Loading.class, e -> onConfig(e.getConfig()));
        modBus.addListener(ModConfigEvent.Reloading.class, e -> onConfig(e.getConfig()));
        NeoForge.EVENT_BUS.register(ClientInputHandler.INSTANCE);
        NeoForge.EVENT_BUS.register(ClientRenderHandler.INSTANCE);
        NeoForge.EVENT_BUS.register(ClientEventHandler.INSTANCE);
        // Rastro dos speedsters e tremor da câmera (Fase 5).
        NeoForge.EVENT_BUS.register(EffectTrail.INSTANCE);
        // Efeitos presos às entidades no mundo (feixes da visão de calor, projeção de energia, raio carregado).
        NeoForge.EVENT_BUS.register(com.fiskmods.heroes.client.render.effect.EffectRenderHandler.INSTANCE);
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, e -> TrailHandler.onClientTick());
        // O cache das texturas compostas (.tx.json) vale um tick.
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, e -> SHResourceHandler.onClientTick());
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, e -> TrailHandler.clear());
        NeoForge.EVENT_BUS.addListener(ViewportEvent.ComputeCameraAngles.class, CameraHandler::orient);
        RenderProps.register();

        // Traje no corpo: o modelo dos trajes, a extensão de cliente das 4 peças e a leitura dos renderers a cada
        // reload de recursos (F3+T). Port: era o SHResourceHandler (IResourceManagerReloadListener) do 1.7.10.
        modBus.addListener(EntityRenderersEvent.RegisterLayerDefinitions.class,
                e -> e.registerLayerDefinition(ModelBipedMultiLayer.LAYER, ModelBipedMultiLayer::createLayer));
        // Efeitos dos renderers e luzes dos trajes, numa camada do jogador depois da armadura (Fase 5).
        modBus.addListener(EntityRenderersEvent.AddLayers.class, e -> {
            for (PlayerSkin.Model skin : e.getSkins()) {
                if (e.getSkin(skin) instanceof PlayerRenderer renderer) {
                    renderer.addLayer(new HeroEffectLayer(renderer));
                }
            }
        });
        // Ícones dos trajes no inventário, por herói (setItemIcons dos renderers).
        modBus.addListener(ModelEvent.RegisterAdditional.class, HeroArmorItemModel::registerAdditional);
        modBus.addListener(ModelEvent.ModifyBakingResult.class, HeroArmorItemModel::modifyBakingResult);
        modBus.addListener(RegisterClientExtensionsEvent.class, e -> {
            for (var piece : ModItems.heroArmor) {
                e.registerItem(HeroArmorClientExtensions.INSTANCE, piece.get());
            }
        });
        modBus.addListener(RegisterClientReloadListenersEvent.class, e -> e.registerReloadListener((ResourceManagerReloadListener)manager -> {
            // Na primeira carga os heróis podem ainda não existir; aí quem lê é o onHeroPacksLoaded da ClientProxy.
            if (!HeroIteration.getValues().isEmpty()) {
                HeroRendererLoader.load(manager);
            }
        }));
    }

    private static void onConfig(ModConfig config) {
        if (config.getSpec() == SHConfig.CLIENT_SPEC) {
            SHKeyBinds.onConfigLoad();
        }
    }
}
