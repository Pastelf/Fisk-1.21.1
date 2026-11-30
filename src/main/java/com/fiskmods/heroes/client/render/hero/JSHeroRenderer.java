package com.fiskmods.heroes.client.render.hero;

import com.fiskmods.heroes.client.animation.DefaultAnimation;
import com.fiskmods.heroes.client.pack.js.JSRendererClass;
import com.fiskmods.heroes.client.pack.js.hero.AnimationHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.StubResource;
import com.fiskmods.heroes.client.pack.js.hero.TickableResource;
import com.fiskmods.heroes.client.render.hero.property.HeroRenderProp;
import com.fiskmods.heroes.client.render.hero.property.RenderProps;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectJS;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffects;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.ResourceMap;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import com.fiskmods.heroes.pack.js.JSClassReader;
import com.fiskmods.heroes.pack.js.JSScript;
import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import javax.script.ScriptException;
import net.minecraft.server.packs.resources.ResourceProvider;

/**
 * O objeto que os scripts de renderer recebem em init(renderer).
 * STUB(port): os efeitos (HeroEffectJS) e as propriedades (HeroRenderProp) ainda não portados e os eventos de
 * animação (AnimationEventHolder) são {@link StubResource}s (Fase 5): os nomes são conferidos como no original e as
 * chamadas são aceitas, mas nada é desenhado. As animações (AnimationHolder) já são de verdade.
 */
@Accessor
public class JSHeroRenderer extends JSRendererClass<JSHeroRenderer> {
   public static final String RENDERER_DIR = "renderers/heroes/";
   public static final JSClassReader<JSHeroRenderer> READER = new JSClassReader<>(JSHeroRenderer::new, "renderers/heroes/");
   /** Os efeitos do HeroEffects do original. */
   public static final Set<String> EFFECTS = Set.of(
      "cape", "chest", "overlay", "wings", "ears", "metal_heat", "vibration", "antennae", "shield", "opening_mask", "arm_overlay", "booster", "model", "lines",
      "glowerlay", "wingsuit"
   );
   /** As propriedades do RenderProps do original. */
   public static final Set<String> PROPERTIES = Set.of(
      "camera_shake", "charged_beam", "cold_gun", "energy_blast", "energy_bolt", "energy_manipulation", "energy_projection", "equipment_wheel",
      "equipped_item", "forcefield", "gravity_manipulation", "heat_vision", "lightning_cast", "livery", "night_vision", "opacity", "particle_cloud",
      "particles", "repulsor_blast", "shadowdome", "spellcasting", "telekinesis", "telekinesis_chain", "teleportation", "tentacles", "trail", "webs"
   );
   BiFunction<JSEntity, String, String> texture;
   BiFunction<JSEntity, String, String> lights;
   final String[] itemIcons = new String[4];
   final boolean[][] showModel = new boolean[BodyPart.values().length][SlotType.values().length];
   final boolean[] fixHatLayer = new boolean[BodyPart.values().length];
   List<Object> effects = new ArrayList<>();
   List<HeroRenderProp> properties = new ArrayList<>();
   final Map<String, Object> animationEvents = new HashMap<>();
   final Map<String, AnimationHolder> customAnimations = new HashMap<>();
   final Map<DefaultAnimation, Float> defaultAnimPriorities = new EnumMap<>(DefaultAnimation.class);

   private JSHeroRenderer(ResourceProvider manager, String s, JSHeroRenderer parent) throws ScriptException {
      super(manager, s, parent);
   }

   @Override
   protected void load(ResourceProvider manager) throws IOException {
      super.load(manager);
   }

   JSScript getScript() {
      return this.script;
   }

   ResourceMap getResources() {
      return this.resources;
   }

   List<TickableResource> getTickables() {
      return this.tickables;
   }

   @Override
   protected JSClassReader<JSHeroRenderer> getReader() {
      return READER;
   }

   @Override
   protected String getTextureDir() {
      return "textures/heroes/";
   }

   @Accessor.ParamType("function(JSEntity, String): returns String")
   @Accessor.ParamNames({"func"})
   @Accessor.Desc("Sets the base textures to be used for the suit, per the given entity and render layer.\n\nCan only be invoked during the init() phase.")
   public void setTexture(BiFunction<JSEntity, String, String> func) {
      this.assertInit("setTexture");
      this.texture = func;
   }

   @Accessor.ParamType("function(JSEntity, String): returns String")
   @Accessor.ParamNames({"func"})
   @Accessor.Desc("Sets the light layer textures to be used for the suit, per the given entity and render layer.\n\nCan only be invoked during the init() phase.")
   public void setLights(BiFunction<JSEntity, String, String> func) {
      this.assertInit("setLights");
      this.lights = func;
   }

   @Accessor.ParamNames({"icons"})
   @Accessor.ParamDescs({"The name of the icon files in /textures/items/heroes/, with \"%s\" representing the id of the suit"})
   @Accessor.Desc("Sets the item icons to use for the suit in sequential order; helmet, chestplate, leggings, and boots.")
   public void setItemIcons(String... icons) {
      System.arraycopy(icons, 0, this.itemIcons, 0, Math.min(icons.length, this.itemIcons.length));
   }

   @Accessor.ParamNames({"slot", "icon"})
   @Accessor.ParamDescs({"The slot name of the armor piece whose item icon is being set", "The name of the icon file in /textures/items/heroes/, with \"%s\" representing the id of the suit"})
   @Accessor.Desc("Sets what item icon should be used for the armor piece of this suit for the given slot.")
   public void setItemIcon(String slotName, String icon) {
      try {
         this.itemIcons[SlotType.valueOf(slotName).ordinal()] = icon;
      } catch (IllegalArgumentException e) {
         throw new IllegalArgumentException(String.format("Unknown slot type '%s'", slotName), e);
      }
   }

   @Accessor.ParamNames({"slot", "parts"})
   @Accessor.ParamDescs({"The slot for which the body parts will be shown", "The body parts which will be shown"})
   @Accessor.Desc("Sets what body parts should be shown when rendering the armor piece of this suit for the given slot.")
   public void showModel(String slotName, String... parts) {
      SlotType slot;
      try {
         slot = SlotType.valueOf(slotName);
      } catch (IllegalArgumentException e) {
         throw new IllegalArgumentException(String.format("Unknown slot type '%s'", slotName), e);
      }

      for (int i = 0; i < BodyPart.values().length; i++) {
         this.showModel[i][slot.ordinal()] = false;
      }

      for (String s : parts) {
         BodyPart part = BodyPart.get(s);
         // Port: o original pegava o NullPointerException do part.ordinal() e acabava acusando o slot; aqui acusa a parte.
         if (part == null) {
            throw new IllegalArgumentException(String.format("Unknown body part '%s'", s));
         }

         this.showModel[part.ordinal()][slot.ordinal()] = true;
      }
   }

   @Accessor.ParamNames({"slots"})
   @Accessor.ParamDescs({"The slots of the armor pieces"})
   @Accessor.Desc("Sets what armor pieces of this suit will flatten the player skin's hat layer when worn.")
   public void fixHatLayer(String... slots) {
      for (int i = 0; i < this.fixHatLayer.length; i++) {
         this.fixHatLayer[i] = false;
      }

      for (String s : slots) {
         try {
            SlotType slot = SlotType.valueOf(s);
            this.fixHatLayer[slot.ordinal()] = true;
         } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(String.format("Unknown slot type '%s'", s), e);
         }
      }
   }

   @Accessor.ParamNames({"key"})
   @Accessor.ParamDescs({"The id of the hero renderer effect to create"})
   @Accessor.Desc("Creates a new hero renderer effect resource of the specified type.\n\nCan only be invoked during the init() phase.")
   public Object createEffect(String key) {
      this.assertInit("createEffect");
      if (!key.startsWith("fiskheroes:") || !EFFECTS.contains(key.substring(11))) {
         throw new IllegalArgumentException(String.format("Unknown hero effect '%s'", key));
      }

      HeroEffects.register();
      if (!HeroEffectJS.isRegistered(key)) {
         Object effect = new StubResource("EFFECT", key); // STUB(port): efeito ainda não portado (ver HeroEffects)
         this.effects.add(effect);
         return effect;
      }

      HeroEffectJS effect = HeroEffectJS.create(key);
      this.effects.add(effect);
      this.initQueue.add(effect);
      this.loadQueue.add(effect);
      return effect;
   }

   @Accessor.ParamNames({"key"})
   @Accessor.ParamDescs({"The id of the hero renderer property to bind"})
   @Accessor.Desc("Creates and binds a new hero renderer property resource of the specified type.\n\nCan only be invoked during the init() phase.")
   public Object bindProperty(String key) {
      this.assertInit("bindProperty");
      if (!key.startsWith("fiskheroes:") || !PROPERTIES.contains(key.substring(11))) {
         throw new RuntimeException(String.format("Unknown hero render property '%s'", key));
      }

      RenderProps.register();
      HeroRenderProp prop = HeroRenderProp.create(key);
      if (prop == null) {
         return new StubResource("PROPERTY", key); // STUB(port): propriedade ainda não portada
      }

      this.properties.add(prop);
      this.initQueue.add(prop);
      this.loadQueue.add(prop);
      return prop;
   }

   @Accessor.ParamNames({"key", "value"})
   @Accessor.ParamDescs({"The animation event trigger", "The animation event resource object"})
   @Accessor.Desc("Binds the specified animation event to the suit under the given animation event trigger.\n\nCan only be invoked during the init() phase.")
   public void addAnimationEvent(String key, Object value) {
      this.assertInit("addAnimationEvent");
      this.animationEvents.put(key, value);
   }

   @Accessor.ParamNames({"key", "value"})
   @Accessor.ParamDescs({"The arbitrary animation name", "The animation resource object"})
   @Accessor.Desc("Binds the specified animation to the suit. The name provided is arbitrary, and can be anything you choose; it just has to be unique. It's the same name you need to use when removing an animation.\n\nCan only be invoked during the init() phase.")
   public void addCustomAnimation(String key, AnimationHolder value) {
      this.assertInit("addCustomAnimation");
      this.customAnimations.put(key, value);
      HolderAccess.addDependant(value);
   }

   @Accessor.ParamNames({"key"})
   @Accessor.ParamDescs({"The arbitrary animation name"})
   @Accessor.Desc("Unbinds any animation added under the specified name, if any such animation exists.\n\nCan only be invoked during the init() phase.")
   public void removeCustomAnimation(String key) {
      this.assertInit("removeCustomAnimation");
      this.unbindResource(this.customAnimations.remove(key));
   }

   @Accessor.ParamNames({"key", "priority"})
   @Accessor.ParamDescs({"The default animation name", "The new priority to be assigned"})
   @Accessor.Desc("Changes the order in which the specified default player animation gets applied, relative to any other animations added by this suit.\n\nCan only be invoked during the init() phase.")
   public void reprioritizeDefaultAnimation(String key, float priority) {
      this.assertInit("reprioritizeDefaultAnimation");
      this.defaultAnimPriorities.put(DefaultAnimation.get(key), priority);
   }
}
