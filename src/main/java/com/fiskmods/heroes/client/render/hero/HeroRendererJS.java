package com.fiskmods.heroes.client.render.hero;

import com.fiskmods.heroes.client.animation.AnimationState;
import com.fiskmods.heroes.client.animation.DefaultAnimation;
import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.animation.fsk.BodyAnimation;
import com.fiskmods.heroes.client.pack.js.hero.AnimationHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.render.hero.property.HeroRenderProp;
import com.fiskmods.heroes.client.render.hero.property.PropAccess;
import com.fiskmods.heroes.common.PrioritizedExecutor;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.Phase;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.Collection;
import java.util.function.BiConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import java.io.IOException;
import javax.script.ScriptException;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Renderer de traje feito por um script de renderers/heroes/.
 * STUB(port): textura, partes visíveis, ícones, o render() do script, as propriedades, o tick do cliente e as
 * animações do corpo (applyAngles, applyRotations) já valem. O baú de 1º de abril (HeroEffectChest), o pipeline de
 * efeitos (postRenderBody/postRenderArm) e as animações em 1ª pessoa e de evento entram nas próximas camadas da Fase 5.
 * Port: um erro numa animação para o renderer como um erro no render() (no original, a exceção subia para o render).
 */
public class HeroRendererJS extends HeroRenderer {
   public static final PrioritizedExecutor ANIMATIONS = new PrioritizedExecutor();
   private final JSHeroRenderer js;
   private Exception caughtException;
   private long lastWarning;

   public HeroRendererJS(String domain, JSHeroRenderer js) {
      super(domain);
      this.js = js;
   }

   @Override
   public void loadTextures(ResourceProvider manager) throws IOException {
      this.js.load(manager);
   }

   @Override
   public ResourceLocation getResource(Entity entity, ItemStack stack, String key) {
      return this.js.getResources().getResource(entity, stack, key);
   }

   @Override
   public ResourceLocation getTexture(ItemStack stack, Entity entity, int slot) {
      return this.js.texture != null
         ? (this.defaultTex[slot][0] = this.js.getResources().getResource(entity, stack, this.js.texture.apply(JSEntity.wrap(entity), SlotType.values()[slot].name())))
         : null;
   }

   @Override
   public ResourceLocation getLightsTexture(Entity entity, int slot) {
      return this.js.lights != null
         ? (this.defaultTex[slot][1] = this.js.getResources().getResource(entity, slot, this.js.lights.apply(JSEntity.wrap(entity), SlotType.values()[slot].name())))
         : null;
   }

   @Override
   public String[] getItemIcons() {
      return this.js.itemIcons;
   }

   @Override
   public boolean showModel(BodyPart part, int slot) {
      return this.js.showModel[part.ordinal()][slot];
   }

   @Override
   public boolean fixHatLayer(Player player, int slot) {
      return this.js.fixHatLayer[slot];
   }

   /**
    * Chama o render() do script. Port: o slot vem como parâmetro (no original era o model.armorSlot do modelo
    * compartilhado). Se o script der erro, ele para de rodar e o erro aparece no chat a cada segundo (no original, a cada 20 ticks do onClientTick).
    */
   public void preRender(Entity entity, int slot, boolean hand) {
      if (this.caughtException != null) {
         long now = System.currentTimeMillis();
         if (now - this.lastWarning >= 1000L) {
            this.lastWarning = now;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
               mc.player.displayClientMessage(Component.literal("Exception caught while executing Hero Renderer:").withStyle(ChatFormatting.RED), false);
               mc.player.displayClientMessage(Component.literal(String.valueOf(this.caughtException.getLocalizedMessage())).withStyle(ChatFormatting.RED), false);
            }
         }
      } else {
         try {
            this.js.getScript().invoke("render", JSEntity.wrap(entity), SlotType.values()[slot].name(), hand);
         } catch (ScriptException | NoSuchMethodException e) {
            this.caughtException = e;
            e.printStackTrace();
         }
      }
   }

   /** Port: o aviso do erro no chat é por tempo (preRender), então o contador warnTimer do original saiu daqui. */
   @Override
   public void onClientTick(LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
      if (this.caughtException == null) {
         try {
            this.js.properties.forEach(t -> PropAccess.onClientTick(t, entity, iter, slot, phase));
            this.js.getTickables().forEach(t -> HolderAccess.tick(t, entity, iter, slot, phase));
         } catch (RuntimeException e) {
            this.caughtException = e;
            e.printStackTrace();
         }
      }
   }

   @Override
   @SuppressWarnings("unchecked")
   public <T extends HeroRenderProp> Stream<T> getPropStream(Class<T> type, Predicate<T> p) {
      Stream<T> s = (Stream<T>)this.js.properties.stream().filter(type::isInstance);
      return p != null ? s.filter(p) : s;
   }

   @Override
   public Collection<AnimationHolder> getCustomAnimations() {
      return this.js.customAnimations.values();
   }

   @Override
   public Float getDefaultAnimationPriority(DefaultAnimation anim) {
      return this.js.defaultAnimPriorities.get(anim);
   }

   /**
    * Junta as animações que valem agora, em ordem de prioridade. Uma animação só entra se estiver ativa (setCondition)
    * e se algum dos dados dela for diferente de zero.
    * STUB(port): as animações de evento (AnimationState, ligadas por addAnimationEvent) entram com os eventos.
    */
   public void collectAnimations(Entity entity, AnimationState state, BiConsumer<BodyAnimation, float[]> custom) {
      ANIMATIONS.clear();

      for (AnimationHolder anim : this.getCustomAnimations()) {
         BodyAnimation bodyAnim;
         if (HolderAccess.isActive(anim, entity) && (bodyAnim = HolderAccess.get(anim)) != null) {
            float[] data = HolderAccess.getData(anim, entity);

            for (float f : data) {
               if (f != 0.0F) {
                  ANIMATIONS.add(anim.priority, () -> custom.accept(bodyAnim, data));
                  break;
               }
            }
         }
      }
   }

   @Override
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
      if (!pre && this.caughtException == null) {
         try {
            this.collectAnimations(
               entity,
               state,
               (anim, data) -> anim.apply(model, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch, motion, look, data)
            );
            // STUB(port): o soco e o arco reposicionados (DefaultAnimation.SWING/AIMING com reprioritizeDefaultAnimation) e as
            // animações dos itens animados (IAnimatedItem) entram com os itens; por enquanto o vanilla faz o soco e o arco.
            ANIMATIONS.run();
         } catch (RuntimeException e) {
            this.caughtException = e;
            e.printStackTrace();
         }
      }
   }

   @Override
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
      if (this.caughtException == null) {
         try {
            this.collectAnimations(
               entity,
               state,
               (anim, data) -> anim.apply(motion, look, gl, scale, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch, data)
            );
            ANIMATIONS.run();
         } catch (RuntimeException e) {
            this.caughtException = e;
            e.printStackTrace();
         }
      }
   }

   /** Usado pelos testes. */
   public JSHeroRenderer getScript() {
      return this.js;
   }
}
