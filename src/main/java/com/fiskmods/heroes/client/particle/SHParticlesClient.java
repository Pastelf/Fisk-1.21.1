package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Criar partículas no cliente.
 * Port: o construtor de cada tipo (que era uma lambda no SHParticleType) é o {@link #create}. A distância até a câmera
 * é medida da posição da câmera (no 1.7.10, a do renderViewEntity, que no jogador era a dos olhos). A configuração de
 * partículas da 1.21 (Todas, Reduzidas, Mínimas) é a mesma do particleSetting (0, 1, 2). O FX_LAYERS/LAYER_SH e o
 * bindParticleTextures (a camada própria do coremod) viraram os tipos de render ({@link SHParticleRenderTypes}); o
 * getParticlesInWorld (contar as partículas das camadas) não tem uso no núcleo e ficou de fora.
 */
public final class SHParticlesClient {
   /** Port: lido a cada uso (nos testes de unidade o Minecraft pode não existir quando a classe carrega). */
   private static Minecraft mc() {
      return Minecraft.getInstance();
   }

   private SHParticlesClient() {
   }

   /** A partícula de cada tipo; null para os que ainda não criam nada. */
   static Particle create(SHParticleType type, ClientLevel w, double x, double y, double z, double mx, double my, double mz) {
      return switch (type) {
         case FLAME -> new EntitySHFlameFX(w, x, y, z, mx, my, mz);
         case SHORT_FLAME -> new EntitySHShortFlameFX(w, x, y, z, mx, my, mz);
         case FREEZE_RAY -> new EntitySHFreezeRayFX(w, x, y, z, mx, my, mz);
         case QUANTUM_PARTICLE -> new EntitySHQuantumParticleFX(w, x, y, z, mx, my, mz);
         case BLUE_FLAME -> new EntitySHBlueFlameFX(w, x, y, z, mx, my, mz);
         case FREEZE_SMOKE -> new EntitySHFreezeSmokeFX(w, x, y, z, mx, my, mz);
         case THICK_SMOKE -> new EntitySHThickSmokeFX(w, x, y, z, mx, my, mz);
         case SUBATOMIC_CHARGE -> new EntitySHSubatomicChargeFX(w, x, y, z, mx, my, mz);
         case SHADOW_SMOKE -> new EntitySHShadowSmokeFX(w, x, y, z, mx, my, mz);
         case ETERNIUM_AURA -> new EntitySHEterniumAuraFX(w, x, y, z, mx, my, mz);
         case SPARK -> new EntitySHSparkFX(w, x, y, z, mx, my, mz);
         case BULLET_SPARK -> new EntitySHBulletSparkFX(w, x, y, z, mx, my, mz);
         case SMOKE -> new EntitySHFlightSmokeFX(w, x, y, z, mx, my, mz);
         case SMOKE_SMALL -> new EntitySHFlightSmokeFX.Small(w, x, y, z, mx, my, mz);
         case CRYO_SMOKE -> new EntitySHCryoSmokeFX(w, x, y, z, mx, my, mz);
         case ENERGY_SMOKE -> new EntitySHEnergySmokeFX(w, x, y, z, mx, my, mz);
         case FIREWORK_BACKGROUND -> new EntitySHFireworkBackgroundFX(w, x, y, z, mx, my, mz);
         case DWARF_STAR_ENERGY -> new EntitySHDwarfStarEnergyFX(w, x, y, z, mx, my, mz);
         case FLAME_BALL -> new EntitySHFlameBallFX(w, x, y, z, mx, my, mz);
         case BIG_SMOKE -> new EntitySHBigSmokeFX(w, x, y, z, mx, my, mz);
         case MYSTERIO_SMOKE -> new EntitySHMysterioSmokeFX(w, x, y, z, mx, my, mz);
         case BARRIER -> null; // STUB(port): EntitySHBarrierFX, a barreira do FiskTag (fora do escopo)
      };
   }

   public static Particle spawnParticleClient(SHParticleType type, double x, double y, double z, double motionX, double motionY, double motionZ, double maxDistance) {
      if (mc() != null && mc().getCameraEntity() != null && mc().level != null) {
         ParticleStatus particleSetting = mc().options.particles().get();
         if (type == SHParticleType.QUANTUM_PARTICLE) {
            particleSetting = ParticleStatus.ALL;
         }

         if (particleSetting == ParticleStatus.DECREASED && mc().level.random.nextInt(3) == 0) {
            particleSetting = ParticleStatus.MINIMAL;
         }

         maxDistance = Math.min((double)(mc().options.getEffectiveRenderDistance() * 16), maxDistance);
         boolean flag = type != SHParticleType.QUANTUM_PARTICLE;
         if (distanceSq(x, y, z) > maxDistance * maxDistance && flag) {
            return null;
         }

         if (particleSetting == ParticleStatus.MINIMAL) {
            return null;
         }

         try {
            Particle particle = create(type, mc().level, x, y, z, motionX, motionY, motionZ);
            if (particle != null) {
               mc().particleEngine.add(particle);
            }

            return particle;
         } catch (Exception e) {
            e.printStackTrace();
         }
      }

      return null;
   }

   public static Particle spawnParticleClient(SHParticleType type, double x, double y, double z, double motionX, double motionY, double motionZ) {
      return spawnParticleClient(type, x, y, z, motionX, motionY, motionZ, 64.0);
   }

   public static Particle spawnParticleClient(Particle particle, double maxDistance) {
      if (mc() != null && mc().getCameraEntity() != null && mc().level != null) {
         ParticleStatus particleSetting = mc().options.particles().get();
         if (particleSetting == ParticleStatus.DECREASED && mc().level.random.nextInt(3) == 0) {
            particleSetting = ParticleStatus.MINIMAL;
         }

         Vec3 pos = particle.getPos();
         if (distanceSq(pos.x, pos.y, pos.z) > maxDistance * maxDistance) {
            return null;
         } else if (particleSetting == ParticleStatus.MINIMAL) {
            return null;
         } else {
            mc().particleEngine.add(particle);
            return particle;
         }
      } else {
         return null;
      }
   }

   public static Particle spawnParticleClient(Particle particle) {
      return spawnParticleClient(particle, (double)Math.min(mc().options.getEffectiveRenderDistance() * 16, 64));
   }

   /**
    * Uma partícula do vanilla (os emissores com {@code minecraft:nome}).
    * Port: era o RenderGlobal.doSpawnParticle do 1.7.10, com o mesmo limite de 16 blocos e a configuração de partículas;
    * a partícula vem do ParticleEngine (o LevelRenderer.addParticle da 1.21 não devolve a partícula, e o emissor muda a
    * escala dela).
    */
   public static Particle spawnVanilla(Level world, ParticleOptions options, double x, double y, double z, double motionX, double motionY, double motionZ) {
      if (world instanceof ClientLevel && mc() != null && mc().getCameraEntity() != null) {
         ParticleStatus particleSetting = mc().options.particles().get();
         if (particleSetting == ParticleStatus.DECREASED && mc().level.random.nextInt(3) == 0) {
            particleSetting = ParticleStatus.MINIMAL;
         }

         if (distanceSq(x, y, z) > 256.0 || particleSetting == ParticleStatus.MINIMAL) {
            return null;
         }

         return mc().particleEngine.createParticle(options, x, y, z, motionX, motionY, motionZ);
      }

      return null;
   }

   /** Era o RenderPropParticles.scale(EntityFX, float): o multipleParticleScaleBy virou o Particle.scale. */
   public static void scale(Object particle, float scale) {
      if (particle instanceof Particle p) {
         p.scale(scale);
      }
   }

   public static void spawnCloudSmoke(Level world, ParticleColor[] color, double x, double y, double z, double motionX, double motionY, double motionZ) {
      if (world instanceof ClientLevel level) {
         mc().particleEngine.add(new EntitySHCloudSmokeFX(level, color, x, y, z, motionX, motionY, motionZ));
      }
   }

   /** A câmera em 1ª pessoa (era o gameSettings.thirdPersonView == 0). */
   public static boolean isFirstPerson() {
      return mc().options.getCameraType().isFirstPerson();
   }

   /**
    * Um quadro da folha de partículas do vanilla do 1.7.10, pelo índice: de 0 a 7, a fumaça genérica (generic_N).
    * Port: na 1.21 cada quadro é um sprite do atlas de partículas.
    */
   public static TextureAtlasSprite vanillaSprite(int index) {
      return vanillaSprite("generic_" + index);
   }

   /** Um sprite do atlas de partículas do vanilla ({@code flame}, {@code flash}...). */
   public static TextureAtlasSprite vanillaSprite(String name) {
      // o atlas de partículas é do ParticleEngine (registrado no TextureManager), não dos modelos (getTextureAtlas)
      TextureAtlas atlas = (TextureAtlas)mc().getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES);
      return atlas.getSprite(ResourceLocation.withDefaultNamespace(name));
   }

   private static double distanceSq(double x, double y, double z) {
      return mc().gameRenderer.getMainCamera().getPosition().distanceToSqr(x, y, z);
   }
}
