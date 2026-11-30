package com.fiskmods.heroes.client.render.hero;

import com.fiskmods.heroes.client.animation.AnimationState;
import com.fiskmods.heroes.client.animation.DefaultAnimation;
import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.js.hero.AnimationHolder;
import com.fiskmods.heroes.client.render.hero.property.HeroRenderProp;
import com.fiskmods.heroes.client.render.hero.property.PropAccess;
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
 * propriedades (HeroRenderProp), as animações em 1ª pessoa e de evento (applyFirstPerson, applyAnimation), o tick do
 * cliente e as passadas (Pass). Port: o modelo não fica mais em cada renderer (ver ModelBipedMultiLayer.get).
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

   public ResourceLocation getDefaultTexture(int pass) {
      return pass == 0 || pass == 1 ? this.defaultTex[0][pass] : null;
   }
}
