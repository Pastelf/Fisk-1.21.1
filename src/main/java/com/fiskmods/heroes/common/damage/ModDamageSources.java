package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.damage.type.DamageType;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/**
 * As fontes de dano do mod.
 * Port: na 1.21 cada nome ("burn", "flyIntoPlayer"...) é um tipo de dano registrado por datapack, em
 * data/fiskheroes/damage_type/&lt;nome em snake_case&gt;.json (ver {@link #key}), com a mesma mensagem de morte
 * ("death.attack.fiskheroes." + nome) e as tags fixas de cada um. As flags que dependem da instância (fogo, explosão e
 * mágico pelo perfil de dano) continuam no ExtendedDamage.
 */
public enum ModDamageSources implements Function<Entity, EntityDamageSourceSH> {
   BURN("burn", t -> t.setIndirect().put(DamageType.FIRE, 1.0F).setProjectile()),
   COLLISION("flyIntoPlayer", t -> t.setIndirect()),
   ENERGY("energy", t -> t.setIndirect().put(DamageType.ENERGY, 1.0F).setProjectile()),
   PLASMA("plasma", t -> t.setIndirect().put(DamageType.ENERGY, 1.0F).setProjectile()),
   FREEZE("freeze.player", t -> t.setIndirect().put(DamageType.COLD, 1.0F).setDamageIsAbsolute().setProjectile()),
   LIGHTNING("lightning", t -> t.setIndirect().put(DamageType.ELECTRICITY, 1.0F).setProjectile()),
   REPULSOR("repulsor", t -> t.setIndirect().put(DamageType.ENERGY, 1.0F).setProjectile()),
   ENERGY_BLAST("energyBlast", t -> t.setIndirect().put(DamageType.ENERGY, 1.0F).setProjectile()),
   SOUND("sound", t -> t.setIndirect().put(DamageType.SOUND, 1.0F).setProjectile().setDamageIsAbsolute()),
   SPIKE("spike", t -> t.put(DamageType.CACTUS, 1.0F)),
   THORNS("thorns", t -> t.setIndirect().put(DamageType.CACTUS, 1.0F, DamageType.THORNS, 1.0F)),
   EARTH_CRACK("earthCrack", t -> t.setIndirect().put(DamageType.MAGIC, 1.0F)),
   ELDRITCH_WHIP("magic", t -> t.setIndirect().put(DamageType.MAGIC, 1.0F, DamageType.FIRE, 1.0F)),
   MAGIC("magic", t -> t.setIndirect().put(DamageType.MAGIC, 1.0F)),
   TREMOR("tremor", t -> t.setIndirect().put(DamageType.EXPLOSION, 1.0F)),
   EXPLOSION("explosion", t -> t.setIndirect().put(DamageType.EXPLOSION, 1.0F));

   // Port: eram DamageSources estáticos; na 1.21 o tipo de dano vem do mundo, então viraram fábricas (apply(level)).
   public static final Simple SUFFOCATE = new Simple("suffocate", t -> t.setDamageBypassesArmor());
   public static final Simple FLY_INTO_WALL = new Simple("flyInto", t -> t);
   public static final Simple BLACK_HOLE = new Simple("blackHole", t -> t.setDamageBypassesArmor().setDamageAllowedInCreativeMode());
   public static final Simple SNAKE = new Simple("snake", t -> t.setDamageIsAbsolute());
   public static final Simple DISINTEGRATE = new Simple("disintegrate", t -> t.setDamageBypassesArmor());
   public static final Simple HOT_OVEN = new Simple("hotOven", t -> t.setFireDamage());
   public static final Simple BULLET_PRESS = new Simple("bulletPress", t -> t.setDamageBypassesArmor().setDamageIsAbsolute());
   private final Function<Entity, EntityDamageSourceSH> func;

   // Artefato do decompilador corrigido: o construtor genérico com casts virou um UnaryOperator do tipo concreto.
   private ModDamageSources(String s, UnaryOperator<EntityDamageSourceSH> f) {
      this.func = entity -> f.apply(new EntityDamageSourceSH(s, entity));
   }

   @Override
   public EntityDamageSourceSH apply(Entity entity) {
      return this.func.apply(entity);
   }

   /** Port: o id do tipo de dano a partir do nome da 1.7.10 ("flyIntoPlayer" → fiskheroes:fly_into_player). */
   public static ResourceKey<net.minecraft.world.damagesource.DamageType> key(String s) {
      String path = s.replaceAll("([a-z])([A-Z])", "$1_$2").replace('.', '_').toLowerCase(Locale.ROOT);
      return ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(FiskHeroes.MODID, path));
   }

   public static Holder<net.minecraft.world.damagesource.DamageType> holder(Level level, String s) {
      return level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key(s));
   }

   // Port: as entidades e projéteis do mod ainda não existem (Fase 6); os parâmetros são Entity por enquanto.
   public static EntityDamageSourceIndirectSH causeBatarangDamage(Entity batarang, Entity entity) {
      return new EntityDamageSourceIndirectSH("batarang", batarang, entity).put(DamageType.SHURIKEN, 1.0F).setProjectile();
   }

   public static EntityDamageSourceIndirectSH causeThrowingStarDamage(Entity throwingStar, Entity entity) {
      return new EntityDamageSourceIndirectSH("throwingStar", throwingStar, entity).put(DamageType.SHURIKEN, 1.0F).setProjectile();
   }

   public static EntityDamageSourceIndirectSH causeFireballDamage(Entity fireball, Entity entity) {
      return new EntityDamageSourceIndirectSH("fireball", fireball, entity).put(DamageType.FIRE, 1.0F).setProjectile();
   }

   public static DamageSource causeShieldDamage(Entity shield, Entity entity) {
      return new EntityDamageSourceIndirectSH("thrownShield", shield, entity).setProjectile();
   }

   public static DamageSource causeCarrowDamage(Entity arrow, Entity entity) {
      return new EntityDamageSourceIndirectSH("carrow", arrow, entity).setProjectile();
   }

   public static DamageSource causePufferfishDamage(Entity arrow, Entity entity) {
      return new EntityDamageSourceIndirectSH("pufferfish", arrow, entity).setProjectile();
   }

   public static EntityDamageSourceIndirectSH causeLaserDamage(Entity laser, Entity entity) {
      return new EntityDamageSourceIndirectSH("laser", laser, entity).put(DamageType.ENERGY, 1.0F).setProjectile().setDamageIsAbsolute();
   }

   public static EntityDamageSourceIndirectSH causeIcicleDamage(Entity icicle, Entity entity) {
      return new EntityDamageSourceIndirectSH("icicle", icicle, entity).inherit(DamageProfiles.ICICLE).setProjectile();
   }

   public static EntityDamageSourceIndirectSH causeSpikeDamage(Entity spike, Entity entity) {
      return new EntityDamageSourceIndirectSH("spike", spike, entity).inherit(DamageProfiles.SPIKE).setProjectile();
   }

   public static EntityDamageSourceIndirectSH causeBulletDamage(Entity drone, Entity entity) {
      return new EntityDamageSourceIndirectSH("bullet", drone, entity).put(DamageType.BULLET, 1.0F).setProjectile();
   }

   // STUB(port): causeBulletDamage(SimulatedProjectile, Entity) e o DamageSourceProjectile entram com os projéteis
   // simulados (armas, Fase 6).

   public static EntityDamageSourceIndirectSH causeTentacleDamage(Entity tentacle, Entity entity) {
      return new EntityDamageSourceIndirectSH("jab", tentacle, entity).inherit(DamageProfiles.TENTACLE_JAB).setProjectile();
   }

   public static EntityDamageSourceIndirectSH causeWebDamage(Entity web, Entity entity) {
      return new EntityDamageSourceIndirectSH("web", web, entity).inherit(DamageProfiles.IMPACT_WEB).setProjectile();
   }

   /** Port: recebia a FreezeExplosion (Fase 6); agora o mundo e quem pôs o explosivo. */
   public static DamageSource causeFreezeExplosionDamage(Level level, @Nullable Entity placedBy) {
      return placedBy != null
         ? new EntityDamageSourceSH("explosion.player", placedBy).inherit(DamageProfiles.COLD_BALL).setIndirect()
         : new DamageSourceSH(level, "explosion").inherit(DamageProfiles.COLD_BALL).setIndirect();
   }

   /** Port: recebia a EntityGrenade (Fase 6); agora a granada e quem a jogou. */
   public static DamageSource causeGrenadeExplosionDamage(Entity grenade, @Nullable Entity thrower) {
      return thrower != null
         ? new EntityDamageSourceIndirectSH("explosion.player", grenade, thrower).inherit(DamageProfiles.GRENADE).setIndirect()
         : new DamageSourceSH(grenade.level(), "explosion").inherit(DamageProfiles.GRENADE).setIndirect();
   }

   /** Uma fonte sem entidade, criada no mundo de quem leva o dano. */
   public static class Simple implements Function<Level, DamageSourceSH> {
      private final String name;
      private final UnaryOperator<DamageSourceSH> setup;

      public Simple(String name, UnaryOperator<DamageSourceSH> setup) {
         this.name = name;
         this.setup = setup;
      }

      @Override
      public DamageSourceSH apply(Level level) {
         return this.setup.apply(new DamageSourceSH(level, this.name));
      }
   }
}
