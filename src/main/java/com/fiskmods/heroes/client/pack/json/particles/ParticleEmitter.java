package com.fiskmods.heroes.client.pack.json.particles;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.particle.ParticleConstructor;
import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.google.common.collect.ImmutableMap;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.FastColor;
import org.joml.Vector3f;

/**
 * Uma partícula de um emissor: o tipo (do mod ou do vanilla, {@code minecraft:nome}), a parte do corpo onde sai, a
 * quantidade, o deslocamento e a velocidade, com as variações aleatórias e a condição.
 * Port: as partículas do vanilla eram criadas pelo nome do 1.7.10 (RenderGlobal.doSpawnParticle); os nomes viraram os
 * tipos da 1.21 ({@link #VANILLA}), lidos ao carregar. Nas coloridas (reddust e mobSpell) a velocidade é a cor, como no
 * original. O construtor não cita as classes de partícula (o servidor dos GameTests carrega os emissores): quem cria a
 * partícula é o {@link SHParticlesClient}.
 * STUB(port): as partículas de item e de bloco (iconcrack_, blockcrack_, blockdust_), que pedem os ids numéricos.
 */
public class ParticleEmitter {
   private static final Pattern PATTERN = Pattern.compile("reddust|^mobSpell(?:|Ambient)_(\\d*\\.\\d+|\\d+)$");
   /** Os nomes do 1.7.10 que os heropacks usam, nos tipos da 1.21. */
   private static final Map<String, ParticleOptions> VANILLA = ImmutableMap.<String, ParticleOptions>builder()
      .put("explode", ParticleTypes.POOF)
      .put("largeexplode", ParticleTypes.EXPLOSION)
      .put("hugeexplosion", ParticleTypes.EXPLOSION_EMITTER)
      .put("fireworksSpark", ParticleTypes.FIREWORK)
      .put("bubble", ParticleTypes.BUBBLE)
      .put("splash", ParticleTypes.SPLASH)
      .put("wake", ParticleTypes.FISHING)
      .put("suspended", ParticleTypes.UNDERWATER)
      .put("depthsuspend", ParticleTypes.UNDERWATER)
      .put("townaura", ParticleTypes.MYCELIUM)
      .put("crit", ParticleTypes.CRIT)
      .put("magicCrit", ParticleTypes.ENCHANTED_HIT)
      .put("smoke", ParticleTypes.SMOKE)
      .put("largesmoke", ParticleTypes.LARGE_SMOKE)
      .put("spell", ParticleTypes.EFFECT)
      .put("instantSpell", ParticleTypes.INSTANT_EFFECT)
      .put("witchMagic", ParticleTypes.WITCH)
      .put("dripWater", ParticleTypes.DRIPPING_WATER)
      .put("dripLava", ParticleTypes.DRIPPING_LAVA)
      .put("angryVillager", ParticleTypes.ANGRY_VILLAGER)
      .put("happyVillager", ParticleTypes.HAPPY_VILLAGER)
      .put("note", ParticleTypes.NOTE)
      .put("portal", ParticleTypes.PORTAL)
      .put("enchantmenttable", ParticleTypes.ENCHANT)
      .put("flame", ParticleTypes.FLAME)
      .put("lava", ParticleTypes.LAVA)
      .put("cloud", ParticleTypes.CLOUD)
      .put("snowballpoof", ParticleTypes.ITEM_SNOWBALL)
      .put("snowshovel", ParticleTypes.ITEM_SNOWBALL)
      .put("slime", ParticleTypes.ITEM_SLIME)
      .put("heart", ParticleTypes.HEART)
      .build();
   public final ParticleConstructor constructor;
   public final BodyPart anchor;
   public final PerspectiveArg<Integer> amount = new PerspectiveArg<>(1, JsonReader::nextInt);
   public final PerspectiveArg<float[]> offset = new PerspectiveArg<>(new float[3], JsonHelper::readArray3f);
   public final PerspectiveArg<float[]> motion = new PerspectiveArg<>(new float[3], JsonHelper::readArray3f);
   public final PerspectiveArg<float[]> randOffset = new PerspectiveArg<>(new float[3], JsonHelper::readArray3f);
   public final PerspectiveArg<float[]> randMotion = new PerspectiveArg<>(new float[3], JsonHelper::readArray3f);
   public final PerspectiveBoolean condition = new PerspectiveBoolean(true);
   public final PerspectiveBoolean mirror = new PerspectiveBoolean(false);
   public final PerspectiveBoolean lockFPYaw = new PerspectiveBoolean(false);
   public final boolean isRGB;
   /** O tipo do mod, ou null se a partícula é do vanilla. */
   public final SHParticleType type;

   private ParticleEmitter(JsonReader in) throws IOException {
      BodyPart part = null;
      String s = null;
      double maxDist = 64.0;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            JsonToken next = in.peek();
            if (name.equals("type") && next == JsonToken.STRING) {
               s = in.nextString();
               continue;
            }

            if (name.equals("anchor") && next == JsonToken.STRING) {
               part = BodyPart.getOrDefault(in.nextString(), null);
               continue;
            }

            if (name.equals("maxDistance") && next == JsonToken.NUMBER) {
               maxDist = in.nextDouble();
               continue;
            }

            switch (name) {
               case "amount":
                  this.amount.read(in, next);
                  continue;
               case "offset":
                  this.offset.read(in, next);
                  continue;
               case "motion":
                  this.motion.read(in, next);
                  continue;
               case "randOffset":
                  this.randOffset.read(in, next);
                  continue;
               case "randMotion":
                  this.randMotion.read(in, next);
                  continue;
               case "condition":
                  this.condition.read(in, next);
                  continue;
               case "mirror":
                  this.mirror.read(in, next);
                  continue;
               case "lockFPYaw":
                  this.lockFPYaw.read(in, next);
                  continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      this.anchor = part;

      if (s != null && s.startsWith("minecraft:")) {
         String s1 = s.substring(10);
         this.type = null;
         this.isRGB = PATTERN.matcher(s1).matches();
         Function<float[], ParticleOptions> options = vanilla(s1);
         if (options == null) {
            throw new IOException(String.format("Unknown particle type: %s", s));
         }

         boolean rgb = this.isRGB;
         this.constructor = (w, x, y, z, mx, my, mz) -> SHParticlesClient.spawnVanilla(
            w, options.apply(new float[]{(float)mx, (float)my, (float)mz}), x, y, z, rgb ? 0.0 : mx, rgb ? 0.0 : my, rgb ? 0.0 : mz
         );
      } else {
         SHParticleType type;
         try {
            type = SHParticleType.valueOf(s);
         } catch (Exception e) {
            throw new IOException(String.format("Unknown particle type: %s", s));
         }

         double dist = maxDist;
         this.type = type;
         this.isRGB = type.isRGB;
         this.constructor = (w, x, y, z, mx, my, mz) -> SHParticlesClient.spawnParticleClient(type, x, y, z, mx, my, mz, dist);
      }
   }

   /** As opções da partícula do vanilla; nas coloridas, a partir da cor (a velocidade do emissor). Null se o nome não existe. */
   public static Function<float[], ParticleOptions> vanilla(String name) {
      if (name.equals("reddust")) {
         // Port: como o EntityReddustFX, vermelho 0 vira 1 (o padrão é o pó vermelho)
         return c -> new DustParticleOptions(new Vector3f(c[0] == 0.0F ? 1.0F : c[0], c[1], c[2]), 1.0F);
      }

      Matcher m = PATTERN.matcher(name);
      if (m.matches()) {
         // Port: o número do mobSpell_N é a opacidade (o mobSpellAmbient do 1.7.10 era 0,15)
         float alpha = Float.parseFloat(m.group(1));
         return c -> ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, color(alpha, c));
      }

      if (name.equals("mobSpell") || name.equals("mobSpellAmbient")) {
         float alpha = name.equals("mobSpell") ? 1.0F : 0.15F;
         return c -> ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, color(alpha, c));
      }

      ParticleOptions options = VANILLA.get(name);
      return options != null ? c -> options : null;
   }

   private static int color(float alpha, float[] c) {
      return FastColor.ARGB32.colorFromFloat(clamp(alpha), clamp(c[0]), clamp(c[1]), clamp(c[2]));
   }

   private static float clamp(float f) {
      return Math.max(0.0F, Math.min(f, 1.0F));
   }

   public static ParticleEmitter read(JsonReader in) throws IOException {
      return new ParticleEmitter(in);
   }
}
