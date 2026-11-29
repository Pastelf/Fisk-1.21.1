package com.fiskmods.heroes.util;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.fml.ModLoadingContext;
import org.joml.Vector3f;

/**
 * Utilitários gerais do lado servidor.
 * STUB(port): faltam getStackFrom, dropItems, isMeleeDamage/isProjectileDamage (dependem de ExtendedDamage),
 * hasAchievement (conquistas viram advancements na Fase 6) e isWeapon. Entram quando forem usados.
 */
public class FiskServerUtils {
   public static String getActiveModId() {
      return ModLoadingContext.get().getActiveNamespace();
   }

   public static String getActiveModName() {
      String id = getActiveModId();
      return ModList.get() == null ? id : ModList.get().getModContainerById(id).map(t -> t.getModInfo().getDisplayName()).orElse("Minecraft");
   }

   public static ItemStack getStackInSlot(Player player, int slot) {
      return slot >= 0 && slot < player.getInventory().getContainerSize() ? player.getInventory().getItem(slot) : ItemStack.EMPTY;
   }

   public static boolean canEntityEdit(Entity entity, BlockPos pos, Direction side, ItemStack heldItem) {
      if (entity instanceof Player player) {
         return player.mayUseItemAt(pos, side, heldItem);
      } else {
         return entity instanceof LivingEntity && entity.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
      }
   }

   public static LivingEntity getAttacker(DamageSource source) {
      return source.getEntity() instanceof LivingEntity living ? living : null;
   }

   public static boolean isMagicDamage(DamageSource source) {
      return source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC);
   }

   public static boolean isEntityLookingAt(LivingEntity observer, Entity entity, double accuracy) {
      Vec3 look = observer.getLookAngle().normalize();
      Vec3 diff = new Vec3(
         entity.getX() - observer.getX(),
         entity.getBoundingBox().minY + (double)(entity.getBbHeight() / 2.0F) - (observer.getY() + (double)observer.getEyeHeight()),
         entity.getZ() - observer.getZ()
      );
      double d0 = diff.length();
      double d1 = look.dot(diff.normalize());
      return d1 > 1.0 - accuracy / d0;
   }

   public static boolean isEntityLookingAt(LivingEntity observer, Entity entity) {
      return isEntityLookingAt(observer, entity, 0.5) && observer.hasLineOfSight(entity);
   }

   public static <T> T nonNull(T[] iter) {
      for (T t : iter) {
         if (t != null) {
            return t;
         }
      }

      return null;
   }

   public static <T> T nonNull(Iterable<T> iter) {
      for (T t : iter) {
         if (t != null) {
            return t;
         }
      }

      return null;
   }

   @SuppressWarnings("unchecked")
   public static <T> T nonNull(Iterable<?> iter, Class<T> filter) {
      for (Object obj : iter) {
         if (filter.isInstance(obj)) {
            return (T)obj;
         }
      }

      return null;
   }

   public static <T> T get(T[] array, int index) {
      return array[Math.abs(index) % array.length];
   }

   public static <T> T get(List<T> list, int index) {
      return list.get(Math.abs(index) % list.size());
   }

   /** Reescrito à mão a partir do bytecode (o Vineflower não decompilou este método). */
   @SuppressWarnings("unchecked")
   public static <E extends Enum<?>> E cycle(E e, int amount) {
      return (E)get(e.getClass().getEnumConstants(), e.ordinal() + amount);
   }

   public static <E extends Enum<?>> E cycle(E e) {
      return cycle(e, 1);
   }

   public static boolean getAsBoolean(Object obj, boolean defValue) {
      return obj instanceof Boolean
         ? (Boolean)obj
         : (obj instanceof String ? String.valueOf(obj).equals("true") : (obj instanceof Number ? ((Number)obj).doubleValue() > 0.0 : defValue));
   }

   /** Port: javax.vecmath.Point3f não existe mais; o JOML do Minecraft ocupa o lugar. */
   public static boolean isZero(Vector3f p) {
      return p.x == 0.0F && p.y == 0.0F && p.z == 0.0F;
   }
}
