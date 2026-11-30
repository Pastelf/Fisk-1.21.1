package com.fiskmods.heroes.client.render.hero;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.pack.HeroPackLoader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * O renderer de um traje. O DEFAULT (sem textura) é usado por quem não tem renderer.
 * STUB(port): só o que o traje no corpo usa: textura, partes visíveis e o render() do script. Ficam para as próximas
 * camadas da Fase 5: luzes (getLightsTexture com a passada de brilho), opacidade, efeitos (HeroEffectJson/JS),
 * propriedades (HeroRenderProp), animações (applyAngles, applyRotations, applyFirstPerson), o tick do cliente e as
 * passadas (Pass). Port: o modelo não fica mais em cada renderer (ver ModelBipedMultiLayer.get).
 */
public class HeroRenderer {
   public static final Map<String, HeroRenderer> REGISTRY = new HashMap<>();
   public static final HeroRenderer DEFAULT = new HeroRenderer("fiskheroes");
   public final String domain;
   protected ResourceLocation[][] defaultTex = new ResourceLocation[4][2];

   public static void register(String key, HeroRenderer value) {
      REGISTRY.put(key, value);
   }

   public static HeroRenderer get(String key) {
      return key == null ? DEFAULT : HeroPackLoader.loaded().get(() -> REGISTRY.getOrDefault(key, DEFAULT)).orElse(DEFAULT);
   }

   public static HeroRenderer get(HeroIteration key, Entity entity) {
      return key == null
         ? DEFAULT
         : HeroPackLoader.loaded()
            .get(
               () -> key.isVanity() && entity instanceof Player player && !DisplayEntity.isInanimate(entity) && !key.hasVanity(player)
                     ? get(key.hero.getDefault().getName())
                     : get(key.getName())
            )
            .orElse(DEFAULT);
   }

   public HeroRenderer(String domain) {
      this.domain = domain;
   }

   public void loadTextures(ResourceProvider manager) throws IOException {
   }

   public ResourceLocation getResource(Entity entity, ItemStack stack, String key) {
      return null;
   }

   public ResourceLocation getTexture(ItemStack stack, Entity entity, int slot) {
      return null;
   }

   public ResourceLocation getLightsTexture(Entity entity, int slot) {
      return null;
   }

   public String[] getItemIcons() {
      return new String[4];
   }

   /** Mostra no modelo só as partes que este traje pede para a peça. A segunda camada acompanha a parte de base. */
   public void setupRenderLayers(ModelBipedMultiLayer model, int slot) {
      for (BodyPart part : BodyPart.values()) {
         part.getPart(model).visible = this.showModel(part, slot);
      }
   }

   public boolean showModel(BodyPart part, int slot) {
      return false;
   }

   public boolean fixHatLayer(Player player, int slot) {
      return false;
   }

   public void preRender(Entity entity, boolean hand) {
   }

   public ResourceLocation getDefaultTexture(int pass) {
      return pass == 0 || pass == 1 ? this.defaultTex[0][pass] : null;
   }
}
