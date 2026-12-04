package com.fiskmods.heroes.client.render.hero;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.render.SHRenderTypes;
import com.fiskmods.heroes.client.render.hero.effect.js.EffectAccess;
import com.fiskmods.heroes.client.render.hero.effect.js.EffectRenderState;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectMetalHeat;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectCape;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectModel;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectOverlay;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectPipeline;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectRenderer;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectShield;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectLines;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectJS;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectChest;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectEars;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectAntennae;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectOpeningMask;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectArmOverlay;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectWingsuit;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectWings;
import com.fiskmods.heroes.client.WingPair;
import com.fiskmods.heroes.client.animation.fsk.AnimationType;
import com.fiskmods.heroes.client.animation.fsk.FskAnimation;
import com.fiskmods.heroes.client.animation.fsk.IAnimation;
import com.fiskmods.heroes.client.pack.js.hero.WingAnimationHolder;
import com.fiskmods.heroes.client.pack.json.beam.BeamAspect;
import com.fiskmods.heroes.client.pack.json.beam.BeamRendererLaser;
import com.fiskmods.heroes.client.pack.json.beam.BeamRendererLightning;
import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.client.pack.json.shape.JsonShape;
import com.fiskmods.heroes.client.pack.json.shape.ShapeDataFormat;
import org.joml.Vector2f;
import org.joml.Vector3f;
import com.fiskmods.heroes.client.pack.js.hero.BeamConstlnHolder;
import com.fiskmods.heroes.client.render.effect.EffectBeam;
import com.fiskmods.heroes.client.render.hero.property.BeamRenderData;
import com.fiskmods.heroes.client.render.hero.property.RenderPropChargedBeam;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import com.fiskmods.heroes.client.animation.fsk.BodyAnimation;
import com.fiskmods.heroes.client.pack.js.hero.AnimationHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.CubeOffset;
import com.fiskmods.heroes.client.pack.js.hero.CapePhysicsHolder;
import com.fiskmods.heroes.client.pack.js.hero.MeshHolder;
import com.fiskmods.heroes.client.pack.js.hero.ModelAnimationHolder;
import com.fiskmods.heroes.client.pack.js.hero.ModelHolder;
import com.fiskmods.heroes.client.pack.json.model.AbstractTblModelRenderer;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.render.hero.property.PropAccess;
import com.fiskmods.heroes.client.render.hero.property.RenderPropCameraShake;
import com.fiskmods.heroes.client.render.hero.property.RenderPropTrail;
import com.fiskmods.heroes.client.render.hero.property.RenderPropOpacity;
import com.fiskmods.heroes.client.render.hero.property.RenderPropForcefield;
import com.fiskmods.heroes.client.render.hero.property.RenderPropGravityManip;
import com.fiskmods.heroes.client.render.hero.property.RenderPropLivery;
import com.fiskmods.heroes.client.render.hero.property.RenderPropCloud;
import com.fiskmods.heroes.client.render.hero.property.RenderPropNightVision;
import com.fiskmods.heroes.client.pack.json.cloud.JsonCloud;
import com.fiskmods.heroes.client.pack.json.particles.JsonParticles;
import com.fiskmods.heroes.client.pack.json.particles.ParticleEmitter;
import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.render.hero.property.RenderPropParticles;
import com.fiskmods.heroes.client.pack.json.cloud.ParticleColors;
import com.fiskmods.heroes.client.model.ModelSphere;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.pack.TestPacks;
import com.fiskmods.heroes.pack.accessor.entity.JSPlayer;
import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Fase 5, traje no corpo: os renderers (renderers/heroes/*.js) de todas as iterações carregam e rodam o init() sem
 * erro, o do Flash escolhe as texturas e as partes certas para cada peça, e as animações .fsk carregam e mexem no
 * modelo.
 */
class HeroRenderersTest {
   /** Lê direto de src/main/resources, como o resource pack do mod no jogo. */
   static final ResourceProvider RESOURCES = location -> {
      Path path = Path.of(System.getProperty("fiskheroes.projectDir"), "src/main/resources/assets", location.getNamespace(), location.getPath());
      return Files.isRegularFile(path) ? Optional.of(new Resource(null, () -> Files.newInputStream(path))) : Optional.empty();
   };

   @BeforeAll
   static void init() throws Exception {
      TestPacks.reloadDefault();
      JSHeroRenderer.READER.clearCache();
   }

   @Test
   void allRenderersLoad() throws Exception {
      List<String> failures = new ArrayList<>();
      int loaded = 0;
      for (HeroIteration iter : HeroIteration.getValues()) {
         try {
            JSHeroRenderer js = JSHeroRenderer.READER.read(RESOURCES, iter.getRegistryName(), iter.getName());
            js.load(RESOURCES);
            loaded++;
         } catch (FileNotFoundException e) {
            // iteração sem renderer próprio: usa o padrão, como no original
         } catch (Exception e) {
            failures.add(iter.getName() + ": " + e);
         }
      }

      assertTrue(failures.isEmpty(), "renderers com erro:\n" + String.join("\n", failures));
      // 130 scripts, menos os 16 externos e os 3 que só servem de base (hero_basic, iron_man_base, killer_frost_base, spider_man_base)
      assertTrue(loaded >= 100, "só " + loaded + " renderers carregaram");
   }

   /** Fase 5: cada herói acha a textura do próprio traje (sem ela, a peça cai na armadura vanilla). */
   @Test
   void allSuitTexturesExist() throws Exception {
      List<String> missing = new ArrayList<>();
      int checked = 0;
      for (HeroIteration iter : HeroIteration.getValues()) {
         JSHeroRenderer js;
         try {
            js = JSHeroRenderer.READER.read(RESOURCES, iter.getRegistryName(), iter.getName());
         } catch (FileNotFoundException e) {
            continue;
         }

         js.load(RESOURCES);
         // todas as texturas do loadTextures; nas compostas (.tx.json), as de cada combinação de valores
         for (String key : js.getResources().getResourceKeys()) {
            if (js.getResources().getResourceVar(key) instanceof com.fiskmods.heroes.client.pack.json.hero.ResourceVarTx tx) {
               checked++;
               missing.addAll(checkComposite(iter.getName() + " \"" + key + "\"", tx));
               continue;
            }

            ResourceLocation location = js.getResources().getResource(null, ItemStack.EMPTY, key);
            checked++;
            if (location == null || RESOURCES.getResource(location).isEmpty()) {
               missing.add(iter.getName() + " \"" + key + "\": " + location);
            }
         }

         // e a textura que o setTexture escolhe para cada peça (com o jogador nulo; os scripts que olham o
         // equipamento do jogador não rodam sem um de verdade e ficam de fora)
         for (SlotType slot : SlotType.values()) {
            ResourceLocation location;
            try {
               location = texture(js, slot);
            } catch (RuntimeException e) {
               break;
            }

            if (location == null) {
               missing.add(iter.getName() + " " + slot + ": sem textura (cai na armadura vanilla)");
            }
         }
      }

      assertTrue(missing.isEmpty(), "texturas de traje que faltam:\n" + String.join("\n", missing));
      assertTrue(checked >= 380, "só " + checked + " texturas conferidas");
   }

   /**
    * Uma textura composta: em cada combinação dos valores dos getters, a textura existe ou, se é gerada ("in"/"out"),
    * a imagem é montada com todas as operações (lê a entrada, as texturas de cada operação e o stitcher).
    */
   private static List<String> checkComposite(String name, com.fiskmods.heroes.client.pack.json.hero.ResourceVarTx tx) {
      List<String> missing = new ArrayList<>();
      for (java.util.Map<String, String> perm : tx.generatePermutations()) {
         Object[] args = perm.values().toArray();
         if (tx.path instanceof com.fiskmods.heroes.client.pack.json.hero.TexturePathModifier mod) {
            try {
               com.fiskmods.heroes.client.texture.TextureHelper.Image image = mod.createTexture(tx, args).compose(RESOURCES);
               if (image.width() < 16 || image.height() < 16) {
                  missing.add(name + " " + perm + ": imagem gerada de " + image.width() + "x" + image.height());
               }
            } catch (Exception e) {
               missing.add(name + " " + perm + ": " + e);
            }
         } else {
            ResourceLocation location = ResourceLocation.parse(tx.path.formatPath(args));
            if (RESOURCES.getResource(location).isEmpty()) {
               missing.add(name + " " + perm + ": " + location);
            }
         }
      }

      return missing;
   }

   /**
    * As operações das texturas compostas, pixel a pixel: o XOR apaga onde a outra tem alfa, o OR cobre, o HUE gira o
    * matiz (vermelho + 120° = verde) e o stitcher do capacete do mk46 recostura a cabeça do traje em 64x32.
    */
   @Test
   void compositeTextureOperations() throws Exception {
      assertEquals(0, com.fiskmods.heroes.client.texture.TextureOperation.XOR.apply(0xFF123456, 0x80000000));
      assertEquals(0xFF123456, com.fiskmods.heroes.client.texture.TextureOperation.XOR.apply(0xFF123456, 0x00FFFFFF));
      assertEquals(0xFFABCDEF, com.fiskmods.heroes.client.texture.TextureOperation.OR.apply(0xFF123456, 0xFFABCDEF));
      var red = new com.fiskmods.heroes.client.texture.TextureHelper.Image(1, 1, new int[]{0xFFFF0000});
      assertEquals(0xFF00FF00, com.fiskmods.heroes.client.texture.TextureHelper.hueShiftTexture(red, 120.0F).get(0, 0));
      var stitcher = com.fiskmods.heroes.client.pack.json.stitcher.JsonTextureStitcher.READER.read(RESOURCES, ResourceLocation.parse("fiskheroes:mk46_helmet"));
      var in = new com.fiskmods.heroes.client.texture.TextureHelper.Image(64, 64);
      for (int i = 0; i < in.data().length; i++) {
         in.data()[i] = 0xFF000000 | i;
      }

      var out = stitcher.restitch(in);
      assertEquals(64, out.width());
      assertEquals(32, out.height());
      assertEquals(in.get(6, 8), out.get(0, 2), "o primeiro pedaço (6, 8) vai para (0, 2)");
   }

   /** Fase 5: o ícone que cada herói pede para cada peça (setItemIcons) tem a textura e o modelo de item. */
   @Test
   void allItemIconsExist() throws Exception {
      List<String> missing = new ArrayList<>();
      int checked = 0;
      for (HeroIteration iter : HeroIteration.getValues()) {
         JSHeroRenderer js;
         try {
            js = JSHeroRenderer.READER.read(RESOURCES, iter.getRegistryName(), iter.getName());
         } catch (FileNotFoundException e) {
            continue;
         }

         for (SlotType slot : SlotType.values()) {
            if (!iter.hero.hasPieceOfSet(slot.ordinal())) {
               continue; // o herói não tem esta peça
            }

            String icon = js.itemIcons[slot.ordinal()];
            if (icon == null) {
               missing.add(iter.getName() + " " + slot + ": sem ícone");
               continue;
            }

            String name = String.format(icon, iter.getRegistryName().getPath());
            checked++;
            if (RESOURCES.getResource(ResourceLocation.parse("fiskheroes:textures/item/heroes/" + name + ".png")).isEmpty()
               || RESOURCES.getResource(ResourceLocation.parse("fiskheroes:models/item/heroes/" + name + ".json")).isEmpty()) {
               missing.add(iter.getName() + " " + slot + ": " + name);
            }
         }
      }

      assertTrue(missing.isEmpty(), "ícones que faltam:\n" + String.join("\n", missing));
      assertTrue(checked >= 380, "só " + checked + " ícones conferidos");
   }

   @Test
   void flashPicksTexturesAndParts() throws Exception {
      HeroIteration flash = HeroIteration.get("fiskheroes:the_flash");
      assertNotNull(flash, "o Flash não carregou");
      JSHeroRenderer js = JSHeroRenderer.READER.read(RESOURCES, flash.getRegistryName(), flash.getName());
      js.load(RESOURCES);

      ResourceLocation layer1 = ResourceLocation.parse("fiskheroes:textures/heroes/the_flash_layer1.png");
      ResourceLocation layer2 = ResourceLocation.parse("fiskheroes:textures/heroes/the_flash_layer2.png");
      // máscara fechada (o jogador nulo responde 0 para mask_open_timer2): capacete na layer1, calça na layer2
      assertEquals(layer1, texture(js, SlotType.HELMET));
      assertEquals(layer1, texture(js, SlotType.CHESTPLATE));
      assertEquals(layer2, texture(js, SlotType.LEGGINGS));
      assertEquals(layer1, texture(js, SlotType.BOOTS));
      assertTrue(RESOURCES.getResource(layer1).isPresent() && RESOURCES.getResource(layer2).isPresent(), "faltam as texturas do Flash");

      // as partes do hero_basic, que o Flash estende
      assertArrayEquals(parts(BodyPart.HEAD, BodyPart.HEADWEAR), shown(js, SlotType.HELMET));
      assertArrayEquals(parts(BodyPart.BODY, BodyPart.RIGHT_ARM, BodyPart.LEFT_ARM), shown(js, SlotType.CHESTPLATE));
      assertArrayEquals(parts(BodyPart.BODY, BodyPart.RIGHT_LEG, BodyPart.LEFT_LEG), shown(js, SlotType.LEGGINGS));
      assertArrayEquals(parts(BodyPart.RIGHT_LEG, BodyPart.LEFT_LEG), shown(js, SlotType.BOOTS));
      assertTrue(js.fixHatLayer[SlotType.HELMET.ordinal()], "o capacete do Flash achata a camada do chapéu");
      assertEquals("%s_1", js.itemIcons[1]);
   }


   /** As animações do Flash: as do hero_basic, a da máscara e a corrida do speedster_utils. */
   @Test
   void flashAnimationsLoadAndMoveTheModel() throws Exception {
      HeroIteration flash = HeroIteration.get("fiskheroes:the_flash");
      JSHeroRenderer js = JSHeroRenderer.READER.read(RESOURCES, flash.getRegistryName(), flash.getName());
      js.load(RESOURCES);

      for (String key : List.of(
         "basic.PROP_FLIGHT", "basic.BLOCKING", "basic.AIMING", "basic.DUAL_AIMING", "basic.ENERGY_PROJ", "basic.HEAT_VISION", "basic.CHARGED_BEAM",
         "flash.MASK", "speedster.SPRINT"
      )) {
         AnimationHolder holder = js.customAnimations.get(key);
         assertNotNull(holder, "falta a animação " + key);
         assertNotNull(HolderAccess.get(holder), "a animação " + key + " não carregou");
      }

      assertEquals(-10.0F, js.customAnimations.get("basic.PROP_FLIGHT").priority);
      assertEquals(10.0F, js.customAnimations.get("basic.AIMING").priority);

      // remove_cowl no meio (data 0,5 → sin(pi/2) = 1): cabeça a 30° e braços levantados a -210°
      HumanoidModel<?> model = model();
      HolderAccess.get(js.customAnimations.get("flash.MASK")).apply(model, 0, 0, 0, 0, 0, 0, Vec3.ZERO, new Vec3(0, 0, 1), 0.5F);
      assertEquals(Math.toRadians(30), model.head.xRot, 1.0E-4);
      assertEquals(Math.toRadians(-210), model.rightArm.xRot, 1.0E-4);
      assertEquals(Math.toRadians(-210), model.leftArm.xRot, 1.0E-4);
      assertEquals(2.0F + 1.0F, model.rightArm.y, 1.0E-4, "o braço desce 1{x} (y cresce para baixo), com x = 1·sin(1,5pi - pi) = 1");

      // speedster_sprint correndo (data 1): cabeça baixa 10° e o corpo gira com o balanço dos braços
      model = model();
      BodyAnimation sprint = HolderAccess.get(js.customAnimations.get("speedster.SPRINT"));
      sprint.apply(model, 1.0F, 1.0F, 0, 0, 0, 0, Vec3.ZERO, new Vec3(0, 0, 1), 1.0F);
      assertEquals(Math.toRadians(-10), model.head.xRot, 1.0E-4);
      assertEquals(-0.4 * Math.cos(0.6662 - 0.3), model.body.yRot, 1.0E-4);

      // e inclina o corpo inteiro: translate (0, 0, 0,1) e rotate (-10°, eixo X)
      List<String> calls = new ArrayList<>();
      sprint.apply(Vec3.ZERO, new Vec3(0, 0, 1), new GLProxy() {
         @Override
         public void translate(double x, double y, double z) {
            calls.add(String.format(java.util.Locale.ROOT, "translate %.2f %.2f %.2f", x, y, z));
         }

         @Override
         public void rotate(double angle, double x, double y, double z) {
            calls.add(String.format(java.util.Locale.ROOT, "rotate %.2f %.2f %.2f %.2f", angle, x, y, z));
         }
      }, 1.0F, 0, 0, 0, 0, 0, 0, 1.0F);
      assertEquals(List.of("translate 0.00 0.00 0.10", "rotate -10.00 1.00 0.00 0.00"), calls);
   }

   /** Todas as animações .fsk e .anim.json que os renderers criam carregam (sem isso o herói cai no modelo padrão). */
   @Test
   void allRendererAnimationsLoad() throws Exception {
      int count = 0;
      for (HeroIteration iter : HeroIteration.getValues()) {
         JSHeroRenderer js;
         try {
            js = JSHeroRenderer.READER.read(RESOURCES, iter.getRegistryName(), iter.getName());
         } catch (FileNotFoundException e) {
            continue;
         }

         js.load(RESOURCES);
         for (var e : js.customAnimations.entrySet()) {
            assertNotNull(HolderAccess.get(e.getValue()), iter.getName() + ": " + e.getKey() + " não carregou");
            count++;
         }
      }

      assertTrue(count > 500, "só " + count + " animações");
   }

   /** As propriedades do Flash (do speedster_utils) agora são de verdade: o tremor da câmera e o rastro lightning_gold. */
   @Test
   void flashBindsCameraShakeAndTrail() throws Exception {
      HeroIteration flash = HeroIteration.get("fiskheroes:the_flash");
      JSHeroRenderer js = JSHeroRenderer.READER.read(RESOURCES, flash.getRegistryName(), flash.getName());
      js.load(RESOURCES);
      HeroRendererJS renderer = new HeroRendererJS("fiskheroes", js);

      List<RenderPropCameraShake> shakes = renderer.getAllProps(RenderPropCameraShake.class);
      assertEquals(1, shakes.size());
      assertEquals(0.05F, shakes.get(0).intensity, 1.0E-6F);
      RenderPropTrail trail = renderer.getAnyProp(RenderPropTrail.class);
      assertNotNull(trail, "o Flash não ligou o rastro");
      assertEquals(0xFF4D00, PropAccess.getTrail(trail).lightning.get().getColor(), "o rastro do Flash não é o lightning_gold");
   }

   /**
    * Efeitos: o overlay do visor do Raio Negro vira um efeito de verdade e o render() do capacete o põe na fila da
    * peça (só com a fila aberta, como no render de um jogador). O metal_heat do Cidadão de Aço desenha, na passada de
    * brilho, a textura "metal" somada (aditiva) só em cima do traje (profundidade igual, sem escrever), na cor do calor.
    */
   @Test
   void effectsQueueAndRenderWithTheirState() throws Exception {
      HeroIteration lightning = HeroIteration.get("fiskheroes:black_lightning");
      JSHeroRenderer js = JSHeroRenderer.READER.read(RESOURCES, lightning.getRegistryName(), lightning.getName());
      js.load(RESOURCES);
      HeroRendererJS renderer = new HeroRendererJS("fiskheroes", js);
      assertTrue(js.effects.stream().anyMatch(HeroEffectOverlay.class::isInstance), "o overlay do Raio Negro ainda é stub");

      renderer.preRender(null, SlotType.HELMET.ordinal(), false); // sem fila aberta: não guarda nada
      HeroEffectPipeline.State state = HeroEffectPipeline.push();
      try {
         renderer.preRender(null, SlotType.HELMET.ordinal(), false);
         renderer.preRender(null, SlotType.CHESTPLATE.ordinal(), false);
         assertEquals(1, state.get(SlotType.HELMET.ordinal()).size(), "o visor não entrou na fila do capacete");
         assertTrue(state.get(SlotType.CHESTPLATE.ordinal()).isEmpty());
         assertEquals(SlotType.CHESTPLATE.ordinal(), state.lastSlot);
      } finally {
         HeroEffectPipeline.pop();
      }

      HeroIteration steel = HeroIteration.get("fiskheroes:citizen_steel");
      JSHeroRenderer steelJs = JSHeroRenderer.READER.read(RESOURCES, steel.getRegistryName(), steel.getName());
      steelJs.load(RESOURCES);
      HeroRendererJS steelRenderer = new HeroRendererJS("fiskheroes", steelJs);
      HeroEffectMetalHeat heat = (HeroEffectMetalHeat)steelJs.effects.stream().filter(HeroEffectMetalHeat.class::isInstance).findFirst().orElseThrow();
      state = HeroEffectPipeline.push();
      try {
         EffectAccess.contextualize(heat, steelRenderer);
         steelRenderer.renderSlot = SlotType.CHESTPLATE.ordinal();
         heat.opacity = 0.5F;
         heat.render();
         List<HeroEffectRenderer> queue = state.get(SlotType.CHESTPLATE.ordinal());
         assertEquals(1, queue.size());

         List<RenderType> types = new ArrayList<>();
         List<Integer> colors = new ArrayList<>();
         MultiBufferSource buffers = type -> {
            types.add(type);
            return new VertexConsumer() {
               @Override
               public VertexConsumer addVertex(float x, float y, float z) {
                  return this;
               }

               @Override
               public VertexConsumer setColor(int r, int g, int b, int a) {
                  colors.add(a << 24 | r << 16 | g << 8 | b);
                  return this;
               }

               @Override
               public VertexConsumer setUv(float u, float v) {
                  return this;
               }

               @Override
               public VertexConsumer setUv1(int u, int v) {
                  return this;
               }

               @Override
               public VertexConsumer setUv2(int u, int v) {
                  return this;
               }

               @Override
               public VertexConsumer setNormal(float x, float y, float z) {
                  return this;
               }
            };
         };
         ResourceLocation layer1 = ResourceLocation.parse("fiskheroes:textures/heroes/citizen_steel_layer1.png");
         ResourceLocation metal = ResourceLocation.parse("fiskheroes:textures/heroes/citizen_steel_metal.png");
         ModelBipedMultiLayer model = new ModelBipedMultiLayer(ModelBipedMultiLayer.createLayer().bakeRoot());
         EffectRenderState.current = new EffectRenderState(new PoseStack(), buffers, 0, 0).reset(false, layer1);
         steelRenderer.renderEffects(queue, model, null, SlotType.CHESTPLATE.ordinal(), HeroRenderer.Pass.BASE);
         assertTrue(types.isEmpty(), "o metal_heat desenhou na passada normal");

         EffectRenderState.current.reset(true, layer1);
         steelRenderer.renderEffects(queue, model, null, SlotType.CHESTPLATE.ordinal(), HeroRenderer.Pass.GLOW);
         assertEquals(List.of(SHRenderTypes.heroEffect(metal, true, true, true, false, false)), List.copyOf(new java.util.LinkedHashSet<>(types)));
         assertEquals(0x7FFFBF7F, colors.get(0), "cor do calor com metade da opacidade");
         assertTrue(EffectRenderState.current.depthMask && !EffectRenderState.current.additive, "o metal_heat não devolveu o estado");
      } finally {
         EffectRenderState.current = null;
         HeroEffectPipeline.pop();
      }
   }

   /**
    * A joia do Visão: um overlay com a textura "stone" só na passada de brilho, com a opacidade do beam_charge. Cheio,
    * desenha a cabeça com a textura da joia na passada de brilho, e nada na normal.
    */
   @Test
   void visionStoneGlowsInTheGlowPass() throws Exception {
      HeroIteration vision = HeroIteration.get("fiskheroes:vision");
      JSHeroRenderer js = JSHeroRenderer.READER.read(RESOURCES, vision.getRegistryName(), vision.getName());
      js.load(RESOURCES);
      HeroRendererJS renderer = new HeroRendererJS("fiskheroes", js);
      HeroEffectOverlay stone = (HeroEffectOverlay)js.effects.stream().filter(HeroEffectOverlay.class::isInstance).findFirst().orElseThrow();
      HeroEffectPipeline.State state = HeroEffectPipeline.push();
      try {
         EffectAccess.contextualize(stone, renderer);
         renderer.renderSlot = SlotType.HELMET.ordinal();
         // O render() do script, com o raio carregado (beam_charge = 1), põe a joia na fila do capacete.
         com.fiskmods.heroes.pack.accessor.entity.JSEntity charged = new com.fiskmods.heroes.pack.accessor.entity.JSEntity() {
            @Override
            public Object getInterpolatedData(String key) {
               return key.equals("fiskheroes:beam_charge") ? 1.0F : super.getInterpolatedData(key);
            }
         };
         js.getScript().invoke("render", charged, "HELMET", false);
         assertEquals(1.0F, stone.opacity, "a opacidade da joia não seguiu o beam_charge");
         List<HeroEffectRenderer> queue = state.get(SlotType.HELMET.ordinal());
         assertEquals(1, queue.size(), "a joia não entrou na fila do capacete");

         List<RenderType> types = new ArrayList<>();
         int[] vertices = new int[1];
         MultiBufferSource buffers = type -> {
            types.add(type);
            return new VertexConsumer() {
               @Override
               public VertexConsumer addVertex(float x, float y, float z) {
                  vertices[0]++;
                  return this;
               }

               @Override
               public VertexConsumer setColor(int r, int g, int b, int a) {
                  return this;
               }

               @Override
               public VertexConsumer setUv(float u, float v) {
                  return this;
               }

               @Override
               public VertexConsumer setUv1(int u, int v) {
                  return this;
               }

               @Override
               public VertexConsumer setUv2(int u, int v) {
                  return this;
               }

               @Override
               public VertexConsumer setNormal(float x, float y, float z) {
                  return this;
               }
            };
         };
         ResourceLocation layer1 = ResourceLocation.parse("fiskheroes:textures/heroes/vision_layer1.png");
         ResourceLocation texture = ResourceLocation.parse("fiskheroes:textures/heroes/vision_stone.png");
         ModelBipedMultiLayer model = new ModelBipedMultiLayer(ModelBipedMultiLayer.createLayer().bakeRoot());
         renderer.setupRenderLayers(model, SlotType.HELMET.ordinal());
         EffectRenderState.current = new EffectRenderState(new PoseStack(), buffers, 0, 0).reset(false, layer1);
         renderer.renderEffects(queue, model, null, SlotType.HELMET.ordinal(), HeroRenderer.Pass.BASE);
         assertTrue(types.isEmpty(), "a joia desenhou na passada normal");

         EffectRenderState.current.reset(true, layer1);
         renderer.renderEffects(queue, model, null, SlotType.HELMET.ordinal(), HeroRenderer.Pass.GLOW);
         assertTrue(!types.isEmpty() && types.stream().allMatch(t -> t.toString().contains(texture.toString())), "a joia não usou a textura dela: " + types);
         assertTrue(vertices[0] > 0, "a joia não desenhou nada");
      } finally {
         EffectRenderState.current = null;
         HeroEffectPipeline.pop();
      }
   }

   /**
    * O shield (a lâmina do Agent Liberty, presa no braço direito) desenha o escudo retrátil com a textura "blade", com
    * cull, na passada normal; com o braço escondido nesta peça, não desenha nada. Aberto pela metade, o modelo encolhe.
    */
   @Test
   void shieldRendersOnTheAnchorPart() throws Exception {
      HeroIteration liberty = HeroIteration.get("fiskheroes:agent_liberty");
      JSHeroRenderer js = JSHeroRenderer.READER.read(RESOURCES, liberty.getRegistryName(), liberty.getName());
      js.load(RESOURCES);
      HeroRendererJS renderer = new HeroRendererJS("fiskheroes", js);
      HeroEffectShield blade = (HeroEffectShield)js.effects.stream().filter(HeroEffectShield.class::isInstance).findFirst().orElseThrow();
      ResourceLocation texture = ResourceLocation.parse("fiskheroes:textures/heroes/agent_liberty_blade.png");
      ModelBipedMultiLayer model = new ModelBipedMultiLayer(ModelBipedMultiLayer.createLayer().bakeRoot());
      List<RenderType> types = new ArrayList<>();
      List<float[]> vertices = new ArrayList<>();
      MultiBufferSource buffers = type -> {
         types.add(type);
         return new VertexConsumer() {
            @Override
            public VertexConsumer addVertex(float x, float y, float z) {
               vertices.add(new float[]{x, y, z});
               return this;
            }

            @Override
            public VertexConsumer setColor(int r, int g, int b, int a) {
               return this;
            }

            @Override
            public VertexConsumer setUv(float u, float v) {
               return this;
            }

            @Override
            public VertexConsumer setUv1(int u, int v) {
               return this;
            }

            @Override
            public VertexConsumer setUv2(int u, int v) {
               return this;
            }

            @Override
            public VertexConsumer setNormal(float x, float y, float z) {
               return this;
            }
         };
      };

      HeroEffectPipeline.State state = HeroEffectPipeline.push();
      try {
         EffectAccess.contextualize(blade, renderer);
         renderer.renderSlot = SlotType.CHESTPLATE.ordinal();
         blade.unfold = 1.0F;
         blade.render();
         blade.unfold = 0.5F;
         blade.render();
         List<HeroEffectRenderer> queue = state.get(SlotType.CHESTPLATE.ordinal());
         assertEquals(2, queue.size());
         EffectRenderState.current = new EffectRenderState(new PoseStack(), buffers, 0, 0);

         EffectRenderState.current.reset(false, null);
         renderer.renderEffects(queue.subList(0, 1), model, null, SlotType.CHESTPLATE.ordinal(), HeroRenderer.Pass.BASE);
         assertEquals(List.of(SHRenderTypes.heroEffect(texture, false, false, false, true, true)), List.copyOf(new java.util.LinkedHashSet<>(types)));
         assertEquals(6 * (1 + 2 * 2) * 8, vertices.size(), "o escudo pequeno tem 6 segmentos de espinha, cada um com 2 lados de 2 partes, de 8 vértices");
         assertTrue(!EffectRenderState.current.cull, "o shield não devolveu o cull");
         float open = spread(vertices);

         vertices.clear();
         renderer.renderEffects(queue.subList(1, 2), model, null, SlotType.CHESTPLATE.ordinal(), HeroRenderer.Pass.BASE);
         assertTrue(spread(vertices) < open, "pela metade, o escudo não encolheu");

         vertices.clear();
         model.rightArm.visible = false;
         renderer.renderEffects(queue, model, null, SlotType.CHESTPLATE.ordinal(), HeroRenderer.Pass.BASE);
         assertTrue(vertices.isEmpty(), "o shield desenhou com o braço escondido");
      } finally {
         EffectRenderState.current = null;
         HeroEffectPipeline.pop();
      }
   }

   /**
    * O model: o capacete da Arraia Negra (DCEU) lê o black_manta_helmet.tbl (2 cubos) e desenha os 2 cubos na cabeça com
    * a textura "helmet" na passada normal e "helmet_lights" na de brilho; sem a cabeça à mostra, nada.
    */
   @Test
   void modelEffectRendersTheTabulaModel() throws Exception {
      HeroIteration manta = HeroIteration.get("fiskheroes:black_manta_dceu");
      JSHeroRenderer js = JSHeroRenderer.READER.read(RESOURCES, manta.getRegistryName(), manta.getName());
      js.load(RESOURCES);
      HeroRendererJS renderer = new HeroRendererJS("fiskheroes", js);
      HeroEffectModel helmet = (HeroEffectModel)js.effects.stream().filter(HeroEffectModel.class::isInstance).findFirst().orElseThrow();
      ModelBipedMultiLayer model = new ModelBipedMultiLayer(ModelBipedMultiLayer.createLayer().bakeRoot());
      List<RenderType> types = new ArrayList<>();
      int[] vertices = new int[1];
      MultiBufferSource buffers = type -> {
         types.add(type);
         return new VertexConsumer() {
            @Override
            public VertexConsumer addVertex(float x, float y, float z) {
               vertices[0]++;
               return this;
            }

            @Override
            public VertexConsumer setColor(int r, int g, int b, int a) {
               return this;
            }

            @Override
            public VertexConsumer setUv(float u, float v) {
               return this;
            }

            @Override
            public VertexConsumer setUv1(int u, int v) {
               return this;
            }

            @Override
            public VertexConsumer setUv2(int u, int v) {
               return this;
            }

            @Override
            public VertexConsumer setNormal(float x, float y, float z) {
               return this;
            }
         };
      };

      HeroEffectPipeline.State state = HeroEffectPipeline.push();
      try {
         EffectAccess.contextualize(helmet, renderer);
         renderer.renderSlot = SlotType.HELMET.ordinal();
         helmet.render();
         List<HeroEffectRenderer> queue = state.get(SlotType.HELMET.ordinal());
         assertEquals(1, queue.size(), "o capacete não entrou na fila (o .tbl não carregou?)");
         EffectRenderState.current = new EffectRenderState(new PoseStack(), buffers, 0, 0).reset(false, null);
         renderer.renderEffects(queue, model, null, SlotType.HELMET.ordinal(), HeroRenderer.Pass.BASE);
         assertEquals(2 * 6 * 4, vertices[0], "2 cubos de 6 faces");
         EffectRenderState.current.reset(true, null);
         renderer.renderEffects(queue, model, null, SlotType.HELMET.ordinal(), HeroRenderer.Pass.GLOW);
         ResourceLocation base = ResourceLocation.parse("fiskheroes:textures/heroes/black_manta_dceu_helmet.png");
         ResourceLocation lights = ResourceLocation.parse("fiskheroes:textures/heroes/black_manta_dceu_helmet_lights.png");
         assertEquals(List.of(SHRenderTypes.heroEffect(base, false, false, false, true, false), SHRenderTypes.heroEffect(lights, true, false, false, true, false)), List.copyOf(new java.util.LinkedHashSet<>(types)));

         vertices[0] = 0;
         model.head.visible = false;
         EffectRenderState.current.reset(false, null);
         renderer.renderEffects(queue, model, null, SlotType.HELMET.ordinal(), HeroRenderer.Pass.BASE);
         assertEquals(0, vertices[0], "o capacete desenhou com a cabeça escondida");
      } finally {
         EffectRenderState.current = null;
         HeroEffectPipeline.pop();
      }
   }

   /**
    * As animações dos modelos do Tabula (model.bindAnimation): o .fsk de cada um carrega e toda variável de cubo
    * ({cubo_rotX}...) acha o cubo no .tbl (o mk46 do Homem de Ferro, a garra do Dr. Octopus, a mochila da Arraia Negra e
    * o sombrero do Señor Cactus).
    */
   @Test
   void modelAnimationsFindTheirCubes() throws Exception {
      java.util.regex.Pattern cubeVar = java.util.regex.Pattern.compile("\\{(\\w+)_(?:rot|pos)[XYZ]\\}");
      String[][] pairs = {
         {"fiskheroes:mk46_helmet", "fiskheroes:mk46_helmet"},
         {"fiskheroes:ock_claw", "fiskheroes:ock_claw"},
         {"fiskheroes:black_manta_jetpack", "fiskheroes:mantapack_flight"},
         {"fiskheroes:sombrero", "fiskheroes:hat_tip_sombrero"}
      };

      for (String[] pair : pairs) {
         ModelHolder holder = new ModelHolder(pair[0]);
         ModelAnimationHolder anim = holder.bindAnimation(pair[1]);
         HolderAccess.load(holder, RESOURCES);
         assertNotNull(HolderAccess.get(anim), "a animação " + pair[1] + " não carregou");
         ResourceLocation id = ResourceLocation.parse(pair[1]);
         String fsk;
         try (java.io.InputStream in = RESOURCES.open(id.withPath("models/animations/" + id.getPath() + ".fsk"))) {
            fsk = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
         }

         java.util.regex.Matcher m = cubeVar.matcher(fsk);
         int count = 0;
         while (m.find()) {
            assertNotNull(holder.getModel(false).get(m.group(1)), pair[1] + ": o cubo " + m.group(1) + " não existe em " + pair[0]);
            count++;
         }

         assertTrue(count > 0, pair[1] + " não mexe em nenhum cubo");
      }
   }

   /**
    * O capacete do mk46 todo aberto (dado 1): a placa do queixo gira 90° em X e sobe 1,6 e avança 3,5 pixels; depois de
    * desenhado, o modelo volta à pose do .tbl. O deslocamento por cubo (getCubeOffset) da mochila da Arraia Negra acha
    * os cubos dos dois lados.
    */
   @Test
   void modelAnimationMovesTheCubes() throws Exception {
      ModelHolder holder = new ModelHolder("fiskheroes:mk46_helmet");
      holder.bindAnimation("fiskheroes:mk46_helmet").setData((entity, data) -> data.load(1.0));
      HolderAccess.load(holder, RESOURCES);
      AbstractTblModelRenderer plate = holder.getModel(false).get("faceplateB");
      float rotX = plate.rotateAngleX;
      float posY = plate.rotationPointY;
      float posZ = plate.rotationPointZ;
      holder.primeAndApply(null);
      assertEquals(rotX + (float)Math.PI / 2.0F, plate.rotateAngleX, 1.0E-4F);
      assertEquals(posY + 1.6F, plate.rotationPointY, 1.0E-4F);
      assertEquals(posZ + 3.5F, plate.rotationPointZ, 1.0E-4F);

      holder.getModel(false).render(new PoseStack(), NULL_CONSUMER, 0, 0, -1, 0.0625F);
      assertEquals(rotX, plate.rotateAngleX, 1.0E-6F, "o modelo não voltou à pose do .tbl depois do desenho");

      ModelHolder jetpack = new ModelHolder("fiskheroes:black_manta_jetpack");
      CubeOffset offset = jetpack.getCubeOffset("shape10", "shape13");
      HolderAccess.load(jetpack, RESOURCES);
      assertEquals("shape10", offset.getCube(false).boxName);
      assertEquals("shape13", offset.getCube(true).boxName);
   }


   /**
    * A capa (efeito cape, recursos MESH e CAPE_PHYSICS): os renderers que usam capa ligam a física (CapePhysicsHolder)
    * e a malha carrega. A capa do Visão com a malha lisa (cape_flat) desenha 14 colunas × 24 linhas de quads, na frente
    * e no verso (com a textura deslocada de 14/64), na fila dos translúcidos (opacidade 0,85), 1,5 bloco de comprimento, presa nas costas e inclinada 6°.
    */
   @Test
   void capeEffectDrawsTheMesh() throws Exception {
      HeroIteration vision = HeroIteration.get("fiskheroes:vision");
      JSHeroRenderer js = JSHeroRenderer.READER.read(RESOURCES, vision.getRegistryName(), vision.getName());
      js.load(RESOURCES);
      assertTrue(js.getTickables().stream().anyMatch(CapePhysicsHolder.class::isInstance), "a física da capa não entrou na fila de tick");
      HeroRendererJS renderer = new HeroRendererJS("fiskheroes", js);
      HeroEffectCape cape = (HeroEffectCape)js.effects.stream().filter(HeroEffectCape.class::isInstance).findFirst().orElseThrow();
      MeshHolder flat = new MeshHolder("fiskheroes:cape_flat");
      HolderAccess.load(flat, RESOURCES);
      cape.setMesh(flat);
      assertTrue(flat.isLoaded(), "a malha cape_flat não carregou");
      ModelBipedMultiLayer model = new ModelBipedMultiLayer(ModelBipedMultiLayer.createLayer().bakeRoot());
      List<float[]> vertices = new ArrayList<>();
      List<float[]> uvs = new ArrayList<>();
      MultiBufferSource buffers = type -> new VertexConsumer() {
         @Override
         public VertexConsumer addVertex(float x, float y, float z) {
            vertices.add(new float[]{x, y, z});
            return this;
         }

         @Override
         public VertexConsumer setColor(int r, int g, int b, int a) {
            return this;
         }

         @Override
         public VertexConsumer setUv(float u, float v) {
            uvs.add(new float[]{u, v});
            return this;
         }

         @Override
         public VertexConsumer setUv1(int u, int v) {
            return this;
         }

         @Override
         public VertexConsumer setUv2(int u, int v) {
            return this;
         }

         @Override
         public VertexConsumer setNormal(float x, float y, float z) {
            return this;
         }
      };

      HeroEffectPipeline.State state = HeroEffectPipeline.push();
      try {
         EffectAccess.contextualize(cape, renderer);
         renderer.renderSlot = SlotType.CHESTPLATE.ordinal();
         cape.render();
         // A capa do Visão é translúcida (opacity 0,85), então vai para a fila dos desenhados por último.
         List<HeroEffectRenderer> queue = state.getLast();
         assertEquals(1, queue.size(), "a capa não entrou na fila");
         EffectRenderState.current = new EffectRenderState(new PoseStack(), buffers, 0, 0).reset(false, null);
         renderer.renderEffects(queue, model, null, SlotType.CHESTPLATE.ordinal(), HeroRenderer.Pass.BASE);
         assertEquals(2 * 14 * 24 * 4, vertices.size(), "frente e verso de 14 × 24 quads");
         float minY = Float.MAX_VALUE;
         float maxY = -Float.MAX_VALUE;
         for (float[] v : vertices) {
            minY = Math.min(minY, v[1]);
            maxY = Math.max(maxY, v[1]);
         }

         assertEquals(1.5 * Math.cos(Math.toRadians(6.0)), maxY - minY, 1.0E-3, "o comprimento da capa");
         assertEquals(-0.02F, minY, 1.0E-3F, "a capa começa no alto das costas");
         float[] frontUv = uvs.get(0);
         float[] backUv = uvs.get(uvs.size() / 2 + 2); // o 1º vértice da frente é o 3º do verso (sentido invertido)
         assertEquals(frontUv[0] + 14.0F / 64.0F, backUv[0], 1.0E-6F, "o verso usa a textura deslocada");
         assertEquals(frontUv[1], backUv[1], 1.0E-6F);
      } finally {
         EffectRenderState.current = null;
         HeroEffectPipeline.pop();
      }
   }
   private static final VertexConsumer NULL_CONSUMER = new VertexConsumer() {
      @Override
      public VertexConsumer addVertex(float x, float y, float z) {
         return this;
      }

      @Override
      public VertexConsumer setColor(int r, int g, int b, int a) {
         return this;
      }

      @Override
      public VertexConsumer setUv(float u, float v) {
         return this;
      }

      @Override
      public VertexConsumer setUv1(int u, int v) {
         return this;
      }

      @Override
      public VertexConsumer setUv2(int u, int v) {
         return this;
      }

      @Override
      public VertexConsumer setNormal(float x, float y, float z) {
         return this;
      }
   };

   /** A maior distância em Y entre os vértices desenhados. */
   private static float spread(List<float[]> vertices) {
      float min = Float.MAX_VALUE;
      float max = -Float.MAX_VALUE;
      for (float[] v : vertices) {
         min = Math.min(min, v[1]);
         max = Math.max(max, v[1]);
      }

      return max - min;
   }

   /** Os Mixins de cliente das animações se aplicam (com defaultRequire = 1, uma injeção que não acha o alvo quebra aqui). */
   /** Fase 5, feixes e formas: todos os arquivos de models/beams e models/shapes carregam. */
   @Test
   void allBeamsAndShapesLoad() throws Exception {
      String[] beams = {"atom_booster", "atom_shrink", "charged_beam", "cold_beam", "crab_cannon", "energy_discharge", "energy_projection", "heat_vision",
         "lightning_cast", "line", "mysterio_beam", "mysterio_glyph", "mysterio_glyph_big", "repulsor_blast"};
      for (String name : beams) {
         JsonBeam beam = JsonBeam.READER.read(RESOURCES, ResourceLocation.fromNamespaceAndPath("fiskheroes", name));
         assertTrue(!beam.aspects.isEmpty(), name);
      }

      JsonBeam glyph = JsonBeam.READER.read(RESOURCES, ResourceLocation.parse("fiskheroes:mysterio_glyph"));
      assertEquals(List.of(BeamRendererLaser.class, BeamRendererLightning.class), glyph.aspects.stream().map(t -> t.renderer.getClass()).toList());
      assertEquals(0.5F, glyph.aspects.get(1).scale);
      assertEquals(0.8F, glyph.aspects.get(1).opacityStart);

      for (String name : new String[]{"eldritch_sword", "eldritch_sword_handle", "mysterio_eye", "mysterio_glyph", "mysterio_glyph2", "tao_mandala"}) {
         JsonShape shape = JsonShape.READER.read(RESOURCES, ResourceLocation.fromNamespaceAndPath("fiskheroes", name));
         assertTrue(!shape.shapes.isEmpty(), name);
      }

      JsonShape mandala = JsonShape.READER.read(RESOURCES, ResourceLocation.parse("fiskheroes:tao_mandala"));
      assertEquals(ShapeDataFormat.CIRCLES, mandala.dataFormat);
      assertEquals(11, mandala.shapes.size());
      assertEquals(360.0F, mandala.maxAngle);
      assertEquals((float)Math.toRadians(45.0), mandala.shapes.get(2).rotation[1], 1.0E-6F);
   }

   /**
    * A mandala do Doutor Estranho (forma tao_mandala com o feixe line): 290 lados nos 11 círculos, uma linha de GL por
    * lado, nos dois braços; só na passada de brilho, com a linha de 1,5 pixel aditiva.
    */
   @Test
   void linesEffectDrawsTheShapeWithTheBeam() throws Exception {
      HeroIteration strange = HeroIteration.get("fiskheroes:doctor_strange");
      JSHeroRenderer js = JSHeroRenderer.READER.read(RESOURCES, strange.getRegistryName(), strange.getName());
      js.load(RESOURCES);
      HeroRendererJS renderer = new HeroRendererJS("fiskheroes", js);
      HeroEffectLines spell = (HeroEffectLines)js.effects.stream().filter(HeroEffectLines.class::isInstance).findFirst().orElseThrow();
      ModelBipedMultiLayer model = new ModelBipedMultiLayer(ModelBipedMultiLayer.createLayer().bakeRoot());
      List<RenderType> types = new ArrayList<>();
      int[] vertices = new int[1];
      HeroEffectPipeline.State state = HeroEffectPipeline.push();
      try {
         EffectAccess.contextualize(spell, renderer);
         renderer.renderSlot = SlotType.CHESTPLATE.ordinal();
         spell.render();
         // o lines vai para a fila dos que desenham por último (shouldRenderLast)
         List<HeroEffectRenderer> queue = state.getLast();
         assertEquals(1, queue.size(), "a mandala não entrou na fila");
         EffectRenderState.current = new EffectRenderState(new PoseStack(), countingBuffers(types, vertices), 0, 0).reset(false, null);
         renderer.renderEffects(queue, model, null, SlotType.CHESTPLATE.ordinal(), HeroRenderer.Pass.BASE);
         assertEquals(0, vertices[0], "a mandala desenhou fora da passada de brilho");
         EffectRenderState.current.reset(true, null);
         renderer.renderEffects(queue, model, null, SlotType.CHESTPLATE.ordinal(), HeroRenderer.Pass.GLOW);
         assertEquals(290 * 2 * 2, vertices[0], "290 linhas de 2 vértices, nos dois braços");
         assertEquals(List.of(SHRenderTypes.beamLine(1.5F, true, true)), List.copyOf(new java.util.LinkedHashSet<>(types)));
      } finally {
         EffectRenderState.current = null;
         HeroEffectPipeline.pop();
      }
   }

   /**
    * As linhas de luz do peito do Átomo (feixe atom_shrink: laser com 26 camadas de brilho e sem núcleo): 3 linhas, dos
    * dois lados do corpo, 25 camadas de 12 quadrados cada, com a textura do feixe, aditivas, sem escrever profundidade.
    */
   @Test
   void laserBeamDrawsTheBloomLayers() throws Exception {
      HeroIteration atom = HeroIteration.get("fiskheroes:atom");
      JSHeroRenderer js = JSHeroRenderer.READER.read(RESOURCES, atom.getRegistryName(), atom.getName());
      js.load(RESOURCES);
      HeroRendererJS renderer = new HeroRendererJS("fiskheroes", js);
      HeroEffectLines chest = (HeroEffectLines)js.effects.stream().filter(HeroEffectLines.class::isInstance).findFirst().orElseThrow();
      ModelBipedMultiLayer model = new ModelBipedMultiLayer(ModelBipedMultiLayer.createLayer().bakeRoot());
      List<RenderType> types = new ArrayList<>();
      int[] vertices = new int[1];
      HeroEffectPipeline.State state = HeroEffectPipeline.push();
      try {
         EffectAccess.contextualize(chest, renderer);
         renderer.renderSlot = SlotType.CHESTPLATE.ordinal();
         chest.render();
         // o lines vai para a fila dos que desenham por último (shouldRenderLast)
         List<HeroEffectRenderer> queue = state.getLast();
         EffectRenderState.current = new EffectRenderState(new PoseStack(), countingBuffers(types, vertices), 0, 0).reset(true, null);
         renderer.renderEffects(queue, model, null, SlotType.CHESTPLATE.ordinal(), HeroRenderer.Pass.GLOW);
         assertEquals(3 * 2 * 25 * 48, vertices[0]);
         ResourceLocation beam = ResourceLocation.parse("fiskheroes:textures/entity/beam.png");
         assertEquals(List.of(SHRenderTypes.heroEffect(beam, true, true, false, false, true)), List.copyOf(new java.util.LinkedHashSet<>(types)));
      } finally {
         EffectRenderState.current = null;
         HeroEffectPipeline.pop();
      }
   }

   /** O raio do glifo do Mystério: 3 raios de 2 a 3 segmentos, 7 camadas cada, quadrados completos, sem núcleo. */
   @Test
   void lightningBeamDrawsWholeQuads() throws Exception {
      JsonBeam glyph = JsonBeam.READER.read(RESOURCES, ResourceLocation.parse("fiskheroes:mysterio_glyph"));
      BeamAspect lightning = glyph.aspects.get(1);
      List<RenderType> types = new ArrayList<>();
      int[] vertices = new int[1];
      PoseStack pose = new PoseStack();
      lightning.renderer.preRender(pose, true);
      lightning.renderer.render(pose, countingBuffers(types, vertices), null, new Vector2f(1.0F, 1.0F), lightning.scale, 1L, Vec3.ZERO, new Vec3(0.0, 0.0, 1.0),
         new Vec3(1.0, 1.0, 1.0), 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, 0.0625F / 16.0F, false, false, 0.0F);
      lightning.renderer.postRender(pose, true);
      assertTrue(pose.clear(), "a PoseStack não voltou ao começo");
      assertTrue(vertices[0] > 0, "o raio não desenhou");
      assertEquals(0, vertices[0] % 4, "quadrado incompleto");
   }

   private static MultiBufferSource countingBuffers(List<RenderType> types, int[] vertices) {
      return type -> {
         types.add(type);
         return new VertexConsumer() {
            @Override
            public VertexConsumer addVertex(float x, float y, float z) {
               vertices[0]++;
               return this;
            }

            @Override
            public VertexConsumer setColor(int r, int g, int b, int a) {
               return this;
            }

            @Override
            public VertexConsumer setUv(float u, float v) {
               return this;
            }

            @Override
            public VertexConsumer setUv1(int u, int v) {
               return this;
            }

            @Override
            public VertexConsumer setUv2(int u, int v) {
               return this;
            }

            @Override
            public VertexConsumer setNormal(float x, float y, float z) {
               return this;
            }
         };
      };
   }

   /**
    * Propriedades de feixe: o raio carregado do Visão (utils.bindBeam) vira uma propriedade de verdade, com a
    * constelação lida do JSON (um feixe na testa), a cor da joia, o feixe charged_beam e a âncora na cabeça.
    */
   @Test
   void beamPropertyBindsTheConstellation() throws Exception {
      HeroIteration vision = HeroIteration.get("fiskheroes:vision");
      JSHeroRenderer js = JSHeroRenderer.READER.read(RESOURCES, vision.getRegistryName(), vision.getName());
      js.load(RESOURCES);
      HeroRendererJS renderer = new HeroRendererJS("fiskheroes", js);
      RenderPropChargedBeam prop = renderer.getAnyProp(RenderPropChargedBeam.class);
      assertNotNull(prop, "o raio carregado do Visão ainda é stub");
      BeamRenderData data = PropAccess.toData(prop, EffectBeam.DEFAULT_DATA);
      assertEquals(1, data.getBeams().size());
      BeamConstlnHolder.Beam beam = data.getBeams().get(0);
      assertEquals(new Vector3f(0.0F, -6.15F, -4.0F), HolderAccess.getOffset(beam, false));
      assertEquals(new Vector3f(0.0F, -6.15F, 0.0F), HolderAccess.getOffset(beam, true));
      assertEquals(new Vector2f(1.0F, 0.5F), beam.size);
      assertEquals(0xFFFF6D, SHRenderHelper.getHex(data.getColor()));
      assertEquals(BodyPart.HEAD, data.getAnchor());
      assertTrue(data.hasAnchor());
      assertEquals(JsonBeam.READER.read(RESOURCES, ResourceLocation.parse("fiskheroes:charged_beam")), data.getBeamType());
   }

   /** A pilha de matrizes do Mocap dá o mesmo ponto que a PoseStack com as mesmas operações. */
   @Test
   void matrixMatchesPoseStack() {
      Matrix m = new Matrix();
      PoseStack pose = new PoseStack();
      for (com.fiskmods.heroes.client.animation.GLProxy gl : new com.fiskmods.heroes.client.animation.GLProxy[]{m, com.fiskmods.heroes.client.animation.GLProxy.render(pose)}) {
         gl.scale(-1.0, 1.0, -1.0);
         gl.rotate(30.0, 0.0, 1.0, 0.0);
         gl.translate(0.0, 1.41, 0.0);
         gl.rotate(-45.0, 1.0, 0.0, 0.0);
         gl.scale(-1.0, -1.0, 1.0);
      }

      Vector3f a = new Vector3f(0.1375F, -0.20625F, -0.25F);
      m.transform(a);
      org.joml.Vector4f b = pose.last().pose().transform(new org.joml.Vector4f(0.1375F, -0.20625F, -0.25F, 1.0F));
      assertEquals(b.x, a.x, 1.0E-5F);
      assertEquals(b.y, a.y, 1.0E-5F);
      assertEquals(b.z, a.z, 1.0E-5F);
   }

   @Test
   void animationMixinsApply() throws Exception {
      Class.forName("net.minecraft.client.renderer.entity.player.PlayerRenderer");
      Class.forName("net.minecraft.client.model.HumanoidModel");
   }

   private static HumanoidModel<?> model() {
      return new HumanoidModel<>(LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64).bakeRoot());
   }

   private static ResourceLocation texture(JSHeroRenderer js, SlotType slot) {
      return js.getResources().getResource(null, (ItemStack)null, js.texture.apply(JSPlayer.NULL, slot.name()));
   }

   private static boolean[] shown(JSHeroRenderer js, SlotType slot) {
      boolean[] b = new boolean[BodyPart.values().length];
      for (BodyPart part : BodyPart.values()) {
         b[part.ordinal()] = js.showModel[part.ordinal()][slot.ordinal()];
      }
      return b;
   }

   private static boolean[] parts(BodyPart... parts) {
      boolean[] b = new boolean[BodyPart.values().length];
      for (BodyPart part : parts) {
         b[part.ordinal()] = true;
      }
      return b;
   }

   /** Desenha o primeiro efeito do tipo dado no renderer do herói e devolve os vértices (as duas filas, na passada normal). */
   private static <T> List<float[]> renderFirstEffect(String hero, Class<T> type, SlotType slot, java.util.function.Consumer<T> setup) throws Exception {
      HeroIteration iter = HeroIteration.get(hero);
      JSHeroRenderer js = JSHeroRenderer.READER.read(RESOURCES, iter.getRegistryName(), iter.getName());
      js.load(RESOURCES);
      HeroRendererJS renderer = new HeroRendererJS("fiskheroes", js);
      T effect = type.cast(js.effects.stream().filter(type::isInstance).findFirst().orElseThrow(() -> new AssertionError(hero + " não tem " + type.getSimpleName())));
      setup.accept(effect);
      ModelBipedMultiLayer model = new ModelBipedMultiLayer(ModelBipedMultiLayer.createLayer().bakeRoot());
      List<float[]> vertices = new ArrayList<>();
      MultiBufferSource buffers = t -> new VertexConsumer() {
         @Override
         public VertexConsumer addVertex(float x, float y, float z) {
            vertices.add(new float[]{x, y, z});
            return this;
         }

         @Override
         public VertexConsumer setColor(int r, int g, int b, int a) {
            return this;
         }

         @Override
         public VertexConsumer setUv(float u, float v) {
            return this;
         }

         @Override
         public VertexConsumer setUv1(int u, int v) {
            return this;
         }

         @Override
         public VertexConsumer setUv2(int u, int v) {
            return this;
         }

         @Override
         public VertexConsumer setNormal(float x, float y, float z) {
            return this;
         }
      };

      HeroEffectPipeline.State state = HeroEffectPipeline.push();
      try {
         EffectAccess.contextualize((HeroEffectJS)effect, renderer);
         renderer.renderSlot = slot.ordinal();
         ((HeroEffectJS)effect).render();
         List<HeroEffectRenderer> queue = new ArrayList<>(state.get(slot.ordinal()));
         queue.addAll(state.getLast());
         assertEquals(1, queue.size(), type.getSimpleName() + " não entrou na fila");
         EffectRenderState.current = new EffectRenderState(new PoseStack(), buffers, 0, 0).reset(false, null);
         renderer.renderEffects(queue, model, null, slot.ordinal(), HeroRenderer.Pass.BASE);
         assertTrue(!EffectRenderState.current.cull, type.getSimpleName() + " não devolveu o cull");
         return vertices;
      } finally {
         EffectRenderState.current = null;
         HeroEffectPipeline.pop();
      }
   }

   private static float min(List<float[]> vertices, int axis) {
      float min = Float.MAX_VALUE;
      for (float[] v : vertices) {
         min = Math.min(min, v[axis]);
      }

      return min;
   }

   /** O peito da Canário Negro: 9 quads na base e 9 na segunda camada, que sai 1 pixel do corpo (e a camada, 10% maior). */
   @Test
   void chestEffectExtrudesFromTheBody() throws Exception {
      List<float[]> v = renderFirstEffect("fiskheroes:black_canary", HeroEffectChest.class, SlotType.CHESTPLATE, e -> {});
      assertEquals(2 * 9 * 4, v.size());
      assertEquals((-3.0F - 0.0F) / 16.0F * 1.1F, min(v, 2), 1.0E-4F, "a segunda camada sai 3 pixels à frente, 10% maior");
   }

   /** As orelhas (a gola do Doutor Estranho): um quad de cada lado. */
   @Test
   void earsEffectDrawsBothSides() throws Exception {
      List<float[]> v = renderFirstEffect("fiskheroes:doctor_strange", HeroEffectEars.class, SlotType.CHESTPLATE, e -> {});
      assertEquals(2 * 4, v.size());
      assertTrue(v.get(0)[0] < 0.0F && v.get(4)[0] > 0.0F, "uma orelha de cada lado");
   }

   /** As antenas do Tick: 8 segmentos que se curvam 90° para a frente. */
   @Test
   void antennaeEffectBendsForward() throws Exception {
      List<float[]> v = renderFirstEffect("fiskheroes:the_tick", HeroEffectAntennae.class, SlotType.HELMET, e -> {});
      assertEquals(8 * 4, v.size());
      float rise = 0.0F;
      for (int i = 1; i <= 8; i++) {
         rise += 0.0625F * (float)Math.cos(Math.toRadians(11.25 * i));
      }

      assertEquals(-0.5F - rise, min(v, 1), 1.0E-4F, "cada segmento já sai dobrado 90°/8 a mais que o anterior");
      assertTrue(min(v, 2) < -0.125F - 0.2F, "a ponta não foi para a frente");
   }

   /** O cabelo do Deadpool Elvis: a cabeça e o chapéu de novo, deslocados conforme o progresso. */
   @Test
   void openingMaskMovesTheHead() throws Exception {
      List<float[]> closed = renderFirstEffect("fiskheroes:deadpool_xmen/elvis", HeroEffectOpeningMask.class, SlotType.HELMET, e -> e.progress = 0.0F);
      assertEquals(2 * 6 * 4, closed.size(), "a cabeça e o chapéu");
      assertEquals(-8.55F / 16.0F, min(closed, 1), 1.0E-4F, "fechada, fica no lugar da cabeça (com o chapéu)");
      List<float[]> open = renderFirstEffect("fiskheroes:deadpool_xmen/elvis", HeroEffectOpeningMask.class, SlotType.HELMET, e -> e.progress = 1.0F);
      assertTrue(Math.abs(min(open, 1) - min(closed, 1)) > 0.1F, "aberta, não se mexeu");
   }

   /** A manopla do Crossbones: o braço direito de novo (com a L2), com a textura do efeito. */
   @Test
   void armOverlayRedrawsTheArm() throws Exception {
      List<float[]> v = renderFirstEffect("fiskheroes:crossbones", HeroEffectArmOverlay.class, SlotType.CHESTPLATE, e -> e.progress = 0.0F);
      assertEquals(2 * 6 * 4, v.size(), "o braço e a L2");
      ModelBipedMultiLayer model = new ModelBipedMultiLayer(ModelBipedMultiLayer.createLayer().bakeRoot());
      List<float[]> arm = new ArrayList<>();
      model.rightArm.render(new PoseStack(), new VertexConsumer() {
         @Override
         public VertexConsumer addVertex(float x, float y, float z) {
            arm.add(new float[]{x, y, z});
            return this;
         }

         @Override
         public VertexConsumer setColor(int r, int g, int b, int a) {
            return this;
         }

         @Override
         public VertexConsumer setUv(float u, float v) {
            return this;
         }

         @Override
         public VertexConsumer setUv1(int u, int v) {
            return this;
         }

         @Override
         public VertexConsumer setUv2(int u, int v) {
            return this;
         }

         @Override
         public VertexConsumer setNormal(float x, float y, float z) {
            return this;
         }
      }, 0, 0);
      for (int i = 0; i < v.size(); i++) {
         assertArrayEquals(arm.get(i), v.get(i), 1.0E-5F, "fechada, no lugar do braço direito");
      }
   }

   /** O traje planador do Homem-Aranha: um triângulo de cada lado, frente e verso, entre o braço e o corpo. */
   @Test
   void wingsuitSpansArmAndBody() throws Exception {
      List<float[]> v = renderFirstEffect("fiskheroes:spider_man", HeroEffectWingsuit.class, SlotType.CHESTPLATE, e -> e.unfold = 1.0F);
      assertEquals(2 * 2 * 4, v.size());
      assertTrue(v.stream().anyMatch(p -> Math.abs(p[0] + 0.25F) < 1.0E-4F && Math.abs(p[1] - 17.0F / 16.0F) < 1.0E-4F), "o ponto do corpo");
      // O braço direito fica em (-5, 2, 0), inclinado 0,1 rad em Z.
      org.joml.Vector3f shoulder = new org.joml.Matrix4f().translate(-5.0F / 16.0F, 2.0F / 16.0F, 0.0F).rotateZ(0.1F).transformPosition(new org.joml.Vector3f(1.0F / 16.0F, -1.0F / 16.0F, 0.0F));
      assertTrue(v.stream().anyMatch(p -> Math.abs(p[0] - shoulder.x) < 1.0E-4F && Math.abs(p[1] - shoulder.y) < 1.0E-4F), "o ombro direito");
   }

   /**
    * As asas do Falcão: 8 segmentos com a pena de cima e a de baixo, de cada lado (a esquerda primeiro). Sem entidade,
    * ficam na pose de repouso, nas costas; abertas, crescem 50% em volta da raiz; como escudo, só a direita se mexe.
    */
   @Test
   void wingsEffectFoldsOnTheBack() throws Exception {
      List<float[]> folded = renderFirstEffect("fiskheroes:falcon", HeroEffectWings.class, SlotType.CHESTPLATE, e -> e.unfold = 0.0F);
      assertEquals(2 * 8 * 2 * 4, folded.size());
      assertTrue(min(folded, 2) > 0.05F, "as asas não ficaram nas costas");
      List<float[]> open = renderFirstEffect("fiskheroes:falcon", HeroEffectWings.class, SlotType.CHESTPLATE, e -> e.unfold = 1.0F);
      float root = 2.0F / 16.0F; // a raiz fica 2 pixels para baixo do pescoço
      assertEquals((maxY(folded) - root) * 1.5F, maxY(open) - root, 1.0E-4F, "abertas, as asas crescem 50% em volta da raiz");
      List<float[]> shield = renderFirstEffect("fiskheroes:falcon", HeroEffectWings.class, SlotType.CHESTPLATE, e -> {
         e.unfold = 0.0F;
         e.shieldUnfold = 1.0F;
      });
      for (int i = 0; i < 64; i++) {
         assertArrayEquals(folded.get(i), shield.get(i), 1.0E-5F, "o escudo mexeu na asa esquerda");
      }

      assertTrue(java.util.stream.IntStream.range(64, 128).anyMatch(i -> folded.get(i)[0] != shield.get(i)[0] || folded.get(i)[2] != shield.get(i)[2]), "o escudo não mexeu na asa direita");
   }

   private static float maxY(List<float[]> vertices) {
      float max = -Float.MAX_VALUE;
      for (float[] v : vertices) {
         max = Math.max(max, v[1]);
      }

      return max;
   }

   /**
    * A opacidade (Visão intangível, forma de sombra): a Visão liga a propriedade, que sem entidade (timer 0) dá 1; o
    * valor do script vira float mesmo inteiro, e sem número fica 1. No desenho, ela multiplica o alfa de tudo e, abaixo
    * de 0,75, tira a escrita de profundidade fora da passada de brilho.
    */
   @Test
   void opacityPropertyFadesTheSuit() throws Exception {
      HeroIteration vision = HeroIteration.get("fiskheroes:vision");
      JSHeroRenderer js = JSHeroRenderer.READER.read(RESOURCES, vision.getRegistryName(), vision.getName());
      js.load(RESOURCES);
      HeroRendererJS renderer = new HeroRendererJS("fiskheroes", js);
      assertNotNull(renderer.getAnyProp(RenderPropOpacity.class), "a Visão não ligou a opacidade");
      assertEquals(1.0F, renderer.getOpacity(null, SlotType.CHESTPLATE.ordinal()), 1.0E-6F);

      RenderPropOpacity prop = new RenderPropOpacity();
      prop.setOpacity((e, layer) -> layer.equals("HELMET") ? 0.5 : 0);
      assertEquals(0.5F, PropAccess.getOpacity(prop, null, "HELMET"), 1.0E-6F);
      assertEquals(0.0F, PropAccess.getOpacity(prop, null, "BOOTS"), 1.0E-6F);
      prop = new RenderPropOpacity();
      prop.setOpacity((e, layer) -> null);
      assertEquals(1.0F, PropAccess.getOpacity(prop, null, "HELMET"), 1.0E-6F);

      ResourceLocation tex = ResourceLocation.parse("fiskheroes:textures/test.png");
      EffectRenderState state = new EffectRenderState(new PoseStack(), null, 0, 0).reset(false, tex);
      state.opacity = 0.5F;
      assertEquals(0x80, state.color() >>> 24 & 0xFF, 1, "o alfa não foi multiplicado pela opacidade");
      assertEquals(SHRenderTypes.heroEffect(tex, false, false, false, false, false), state.renderType(), "abaixo de 0,75 ainda escreve profundidade");
      state.reset(true, tex);
      assertEquals(SHRenderTypes.heroEffect(tex, true, false, false, true, false), state.renderType(), "a passada de brilho perdeu a profundidade");
      state.opacity = 0.8F;
      state.reset(false, tex);
      assertEquals(SHRenderTypes.heroEffect(tex, false, false, false, true, false), state.renderType());
   }

   /**
    * As propriedades forcefield, gravity_manipulation e livery: o Anti-Monitor liga o campo de força, que sem entidade
    * (shield_blocking_timer 0) fica com opacidade 0 e não desenha; a esfera 36x18 tem 36 * 18 quads. O Harbinger dá a
    * cor da gravidade e o Arsenal as pinturas da flecha e da aljava.
    */
   @Test
   void forcefieldGravityAndLiveryProperties() throws Exception {
      HeroRendererJS antiMonitor = load("fiskheroes:anti_monitor");
      RenderPropForcefield forcefield = antiMonitor.getAnyProp(RenderPropForcefield.class);
      assertNotNull(forcefield, "o Anti-Monitor não ligou o campo de força");
      assertTrue(!forcefield.shouldRender(null), "o campo de força desenha com o escudo baixado");
      assertEquals(0.0F, forcefield.opacity, 1.0E-6F);
      assertEquals(0xFFD3A8, forcefield.color.getHex());
      assertEquals(36 * 18 * 4, new ModelSphere(1.0F, 36, 18).vertexCount());

      RenderPropGravityManip gravity = load("fiskheroes:harbinger").getAnyProp(RenderPropGravityManip.class);
      assertNotNull(gravity, "o Harbinger não ligou a cor da gravidade");
      assertEquals(0x00A5FF, gravity.color.getHex());

      List<RenderPropLivery> liveries = load("fiskheroes:arsenal").getAllProps(RenderPropLivery.class);
      assertEquals(List.of("ARROW", "QUIVER"), liveries.stream().map(t -> t.weaponType).toList());
   }

   /**
    * A nuvem de fumaça (particle_cloud): o Obsidian liga a sombra (shadow_smoke), que carrega com o azul 1,2 vezes o
    * vermelho, e as três nuvens do mod são lidas. Nos dados, a night_vision tem os valores padrão.
    */
   @Test
   void particleCloudsLoadWithTheirColors() throws Exception {
      RenderPropCloud cloud = load("fiskheroes:obsidian").getAnyProp(RenderPropCloud.class);
      assertNotNull(cloud, "o Obsidian não ligou a nuvem de sombra");
      for (String key : List.of("fiskheroes:shadow_smoke", "fiskheroes:breach", "fiskheroes:telekinesis_monitor")) {
         JsonCloud json = JsonCloud.READER.read(RESOURCES, ResourceLocation.parse(key));
         assertEquals(3, json.color.length, key);
         assertEquals(10, json.fade, key);
      }

      JsonCloud shadow = JsonCloud.READER.read(RESOURCES, ResourceLocation.parse("fiskheroes:shadow_smoke"));
      ParticleColors colors = new ParticleColors(shadow.color, net.minecraft.util.RandomSource.create(0L));
      float red = colors.red(0.0F);
      assertTrue(red >= 0.1F && red <= 0.2F, "vermelho fora da faixa: " + red);
      assertEquals(red, colors.green(0.0F), 1.0E-6F, "o verde não segue o vermelho");
      assertEquals(red * 1.2F, colors.blue(0.0F), 1.0E-6F, "o azul não é 1,2 vezes o vermelho");
      JsonCloud tk = JsonCloud.READER.read(RESOURCES, ResourceLocation.parse("fiskheroes:telekinesis_monitor"));
      ParticleColors tkColors = new ParticleColors(tk.color, net.minecraft.util.RandomSource.create(0L));
      assertEquals(0xB8 / 255.0F, tkColors.green(0.0F), 1.0E-6F);
      assertEquals(0x4B / 255.0F, tkColors.green(1.0F), 1.0E-6F);
      assertEquals(1.0F, new RenderPropNightVision().factor, 1.0E-6F);
   }

   /**
    * Os 16 emissores de partículas carregam, com o tipo de cada partícula. O Falcão liga a fumaça dos propulsores (2
    * partículas SMOKE nas costas, só em 3ª pessoa); a fumaça do Mystério tem 1 partícula em 1ª pessoa e 6 em 3ª; as
    * do vanilla viram os tipos da 1.21 (o largeexplode é a EXPLOSION, o reddust é colorido); e o raio carregado do Visão
    * leva as partículas de impacto do feixe.
    */
   @Test
   void particleEmittersLoad() throws Exception {
      String[] keys = {
         "atom", "black_lightning", "black_manta_dceu", "black_manta_dceu_eyes", "cap_falcon", "falcon", "falcon_cw", "firestorm",
         "harbinger_glow", "impact_antimatter", "impact_charged_beam", "impact_energy_projection", "impact_heat_vision", "iron_man",
         "killer_frost_ice", "mysterio_smoke"
      };
      for (String key : keys) {
         JsonParticles json = JsonParticles.READER.read(RESOURCES, ResourceLocation.fromNamespaceAndPath("fiskheroes", key));
         assertTrue(!json.emitters.isEmpty(), key);
         for (ParticleEmitter emitter : json.emitters) {
            assertNotNull(emitter.constructor, key);
         }
      }

      RenderPropParticles falcon = load("fiskheroes:falcon").getAnyProp(RenderPropParticles.class);
      assertNotNull(falcon, "o Falcão não ligou as partículas");
      ParticleEmitter smoke = falcon.getParticles().emitters.get(0);
      assertEquals(SHParticleType.SMOKE, smoke.type);
      assertEquals(BodyPart.BODY, smoke.anchor);
      assertEquals(2, smoke.amount.get(false));
      assertArrayEquals(new float[]{0.0F, 5.0F, 2.25F}, smoke.offset.get(false));
      assertArrayEquals(new float[]{0.0F, -0.15F, -0.01F}, smoke.motion.get(false));
      assertTrue(smoke.condition.get(null, false), "a fumaça não sai em 3ª pessoa");
      assertTrue(!smoke.condition.get(null, true), "a fumaça sai em 1ª pessoa");

      ParticleEmitter mysterio = JsonParticles.READER.read(RESOURCES, ResourceLocation.parse("fiskheroes:mysterio_smoke")).emitters.get(0);
      assertEquals(1, mysterio.amount.get(true));
      assertEquals(6, mysterio.amount.get(false));
      assertArrayEquals(new float[]{0.0F, 2.0F, 0.0F}, mysterio.offset.get(true));

      ParticleEmitter eyes = JsonParticles.READER.read(RESOURCES, ResourceLocation.parse("fiskheroes:black_manta_dceu_eyes")).emitters.get(0);
      assertTrue(eyes.isRGB, "a fumaça de energia leva a cor na velocidade");
      assertTrue(eyes.mirror.get(null, false));

      JsonParticles impact = JsonParticles.READER.read(RESOURCES, ResourceLocation.parse("fiskheroes:impact_charged_beam"));
      assertEquals(null, impact.emitters.get(0).type);
      assertEquals(SHParticleType.SPARK, impact.emitters.get(1).type);
      assertEquals(40, impact.emitters.get(1).amount.get(false));
      assertEquals(net.minecraft.core.particles.ParticleTypes.EXPLOSION, ParticleEmitter.vanilla("largeexplode").apply(new float[3]));
      net.minecraft.core.particles.DustParticleOptions dust =
         (net.minecraft.core.particles.DustParticleOptions)ParticleEmitter.vanilla("reddust").apply(new float[]{0.0F, 0.5F, 0.25F});
      assertEquals(new Vector3f(1.0F, 0.5F, 0.25F), dust.getColor());

      RenderPropChargedBeam beam = load("fiskheroes:vision").getAnyProp(RenderPropChargedBeam.class);
      BeamRenderData data = PropAccess.toData(beam, EffectBeam.DEFAULT_DATA);
      assertEquals(impact.emitters.size(), data.getParticles().emitters.size());
      assertEquals(null, EffectBeam.DEFAULT_DATA.getParticles());
   }

   private static HeroRendererJS load(String hero) throws Exception {
      HeroIteration iter = HeroIteration.get(hero);
      JSHeroRenderer js = JSHeroRenderer.READER.read(RESOURCES, iter.getRegistryName(), iter.getName());
      js.load(RESOURCES);
      return new HeroRendererJS("fiskheroes", js);
   }

   /**
    * As 3 animações de asa (AnimationType.WING) carregam e preenchem o WingPair. No voo controlado, pairando parado
    * (dado 0 = 0), as asas ficam a 10° em X, -12° em Z e dobradas -10°.
    */
   @Test
   void wingAnimationsSetTheWings() throws Exception {
      for (String key : new String[]{"fiskheroes:wings/gliding", "fiskheroes:wings/controlled_gliding", "fiskheroes:wings/controlled_flight"}) {
         WingAnimationHolder holder = new WingAnimationHolder(key);
         HolderAccess.load(holder, RESOURCES);
         assertNotNull(HolderAccess.get(holder), key + " não carregou");
      }

      IAnimation<WingPair> anim = FskAnimation.read(RESOURCES, ResourceLocation.parse("fiskheroes:wings/controlled_flight"), AnimationType.WING);
      anim.init(new String[]{"motX", "motY", "motZ", "lookX", "lookY", "lookZ", "limbSwing", "limbSwingAmount", "ticks", "bodyYaw", "yaw", "pitch"});
      anim.setup(null);
      anim.prime(0.0F, 0.0F, 0.0F, 0.0F);
      for (int i = 0; i < 12; i++) {
         anim.set(i, i == 5 ? 1.0 : 0.0);
      }

      WingPair pair = new WingPair();
      anim.apply(pair);
      for (WingPair.Wing w : new WingPair.Wing[]{pair.right, pair.left}) {
         assertEquals(Math.toRadians(10.0), w.rotX, 1.0E-5);
         assertEquals(Math.toRadians(-12.0), w.rotZ, 1.0E-5);
         assertEquals(Math.toRadians(-10.0), w.flexZ, 1.0E-5);
      }
   }
}
