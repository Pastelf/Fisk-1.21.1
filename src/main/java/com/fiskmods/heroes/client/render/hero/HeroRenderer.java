package com.fiskmods.heroes.client.render.hero;

import com.fiskmods.heroes.client.animation.AnimationState;
import com.fiskmods.heroes.client.animation.DefaultAnimation;
import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.js.hero.AnimationHolder;
import com.fiskmods.heroes.client.render.hero.property.HeroRenderProp;
import com.fiskmods.heroes.client.render.hero.property.PropAccess;
import com.fiskmods.heroes.client.render.hero.property.RenderPropOpacity;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.util.Phase;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.render.hero.effect.js.EffectRenderState;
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
 * STUB(port): textura, luzes, partes visíveis, o render() do script, as passadas (Pass) e as texturas dos efeitos
 * (bindTexture) já valem. Ficam para as próximas camadas da Fase 5: opacidade, os efeitos do formato antigo em JSON
 * (HeroEffectJson) e as animações em 1ª pessoa e de evento (applyFirstPerson, applyAnimation). Port: o modelo não
 * fica mais em cada renderer (ver ModelBipedMultiLayer.get).
 */
public class HeroRenderer {
   public static final Map<String, HeroRenderer> REGISTRY = new HashMap<>();
   public static final HeroRenderer DEFAULT = new HeroRenderer("fiskheroes");
   public final String domain;
   protected ResourceLocation[][] defaultTex = new ResourceLocation[4][2];
   /** A peça sendo desenhada agora (no original, o model.armorSlot do modelo do renderer). */
   public int renderSlot;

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
   public void setupRenderLayers(HumanoidModel<?> model, int slot) {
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

   /**
    * A opacidade do traje nesta peça (a propriedade opacity), 1 sem ela.
    * Port: era o preRender(entity, slot, pass), que multiplicava o alfa do GL; aqui quem desenha pede o valor.
    */
   public float getOpacity(Entity entity, int slot) {
      RenderPropOpacity opacity = this.getProp(RenderPropOpacity.class, entity);
      return opacity != null ? Math.min(PropAccess.getOpacity(opacity, entity, SlotType.values()[slot].name()), 1.0F) : 1.0F;
   }

   /** Se a pele do jogador continua à mostra (com o traje translúcido, ela some). Port: o slot era o model.armorSlot. */
   public boolean shouldRenderDefaultModel(Player player, int slot) {
      return this.getOpacity(player, slot) >= 1.0F;
   }

   public void preRender(Entity entity, boolean hand) {
   }

   public void onClientTick(LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
   }

   public <T extends HeroRenderProp> Stream<T> getPropStream(Class<T> type, Predicate<T> p) {
      return Stream.empty();
   }

   public <T extends HeroRenderProp> T getProp(Class<T> type, Entity entity) {
      return this.getProp(type, t -> PropAccess.isActive(t, entity));
   }

   public <T extends HeroRenderProp> List<T> getProps(Class<T> type, Entity entity) {
      return this.getProps(type, t -> PropAccess.isActive(t, entity));
   }

   public <T extends HeroRenderProp> T getProp(Class<T> type, Predicate<T> p) {
      return this.getPropStream(type, p).findFirst().orElse(null);
   }

   public <T extends HeroRenderProp> List<T> getProps(Class<T> type, Predicate<T> p) {
      return this.getPropStream(type, p).collect(Collectors.toList());
   }

   public <T extends HeroRenderProp> T getAnyProp(Class<T> type) {
      return this.getProp(type, (Predicate<T>)null);
   }

   public <T extends HeroRenderProp> List<T> getAllProps(Class<T> type) {
      return this.getProps(type, (Predicate<T>)null);
   }

   public Collection<AnimationHolder> getCustomAnimations() {
      return Collections.emptyList();
   }

   public Float getDefaultAnimationPriority(DefaultAnimation anim) {
      return null;
   }

   /**
    * Pose das partes do modelo. Port: o AnimationState (animações de evento, como as da teia) e o item na mão
    * continuam nos parâmetros para manter a assinatura, mas as animações de evento ainda não rodam.
    */
   public void applyAngles(
      LivingEntity entity,
      Vec3 motion,
      Vec3 look,
      boolean pre,
      HumanoidModel<?> model,
      AnimationState state,
      ItemStack heldItem,
      float aiming,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch
   ) {
   }

   public void applyRotations(
      LivingEntity entity,
      Vec3 motion,
      Vec3 look,
      GLProxy gl,
      AnimationState state,
      float scale,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch
   ) {
   }

   public boolean isPassTextured(int pass) {
      return pass == Pass.OVERLAY || pass != Pass.GLOW || this.getDefaultTexture(pass) != null;
   }

   /** Port: a peça é a que está sendo desenhada (renderSlot); no original era o model.armorSlot do modelo do renderer. */
   public ResourceLocation getDefaultTexture(int pass) {
      if (pass == Pass.OVERLAY) {
         pass = Pass.BASE;
      }

      return Pass.isTexturePass(pass) ? this.defaultTex[this.renderSlot][pass] : null;
   }

   /** Port: "ligar" a textura muda o estado do efeito que está sendo desenhado (EffectRenderState), no lugar do GL. */
   public void bindDefaultTexture(int pass) {
      ResourceLocation location = this.getDefaultTexture(pass);
      if (location != null && EffectRenderState.current != null) {
         EffectRenderState.current.texture = location;
      }
   }

   public void bindTexture(Entity entity, String key, int pass) {
      if (pass == Pass.OVERLAY) {
         pass = Pass.BASE;
      }

      if (Pass.isTexturePass(pass)) {
         if (key == null) {
            this.bindDefaultTexture(pass);
            return;
         }

         ResourceLocation location = this.getResource(entity, ItemStack.EMPTY, key);
         if (location != null && EffectRenderState.current != null) {
            EffectRenderState.current.texture = location;
         }
      }
   }

   public void bindTexture(Entity entity, MultiTexture key, int pass) {
      this.bindTexture(entity, key.get(pass), pass);
   }

   /** As passadas de render. Port: o detectPass (ler o estado do GL) saiu; quem desenha já sabe a passada. */
   public interface Pass {
      int BASE = 0;
      int GLOW = 1;
      int ENCHANTMENT = 2;
      int HURT = 3;
      int OVERLAY = 4;

      static boolean isTexturePass(int pass) {
         return pass == BASE || pass == GLOW;
      }
   }
}
