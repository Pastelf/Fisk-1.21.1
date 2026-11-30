package com.fiskmods.heroes.util;

import com.fiskmods.heroes.common.damage.type.ExtendedDamage;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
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
 * STUB(port): faltam dropItems e hasAchievement (conquistas viram advancements na Fase 6). Entram quando forem usados.
 */
public class FiskServerUtils {
   public static String getActiveModId() {
      return ModLoadingContext.get().getActiveNamespace();
   }

   public static String getActiveModName() {
      String id = getActiveModId();
      return ModList.get() == null ? id : ModList.get().getModContainerById(id).map(t -> t.getModInfo().getDisplayName()).orElse("Minecraft");
   }

   public static ItemStack getStackFrom(Object obj) {
      if (obj instanceof Item item) {
         return new ItemStack(item);
      } else if (obj instanceof Block block) {
         return new ItemStack(block);
      } else if (obj instanceof ItemStack stack) {
         return stack;
      } else {
         return obj instanceof String ? getStackFrom((String)obj) : null;
      }
   }

   /**
    * "modid:item", "modid:item@meta" ou "modid:item{nbt}".
    * Port: sem metadata na 1.21 (o @meta é ignorado); o NBT vai para o componente minecraft:custom_data.
    * Item que não existe (ainda) devolve null, como no original.
    */
   public static ItemStack getStackFrom(String s) {
      if (s == null || s.isEmpty()) {
         return null;
      } else {
         CompoundTag tag = null;
         int i = s.indexOf('{');
         if (i > -1) {
            String s1 = s.substring(i);
            s = s.substring(0, i);
            tag = SaveHelper.fromJson(s1);
         }

         if ((i = s.indexOf('@')) > -1) {
            s = s.substring(0, i);
         }

         ResourceLocation id = ResourceLocation.tryParse(s);
         Item item = id != null ? BuiltInRegistries.ITEM.getOptional(id).orElse(null) : null;
         if (item != null && item != Items.AIR) {
            ItemStack stack = new ItemStack(item);
            if (tag != null && !tag.isEmpty()) {
               stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            }

            return stack;
         } else {
            return null;
         }
      }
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

   /** Port: o isMagicDamage da 1.7.10 era uma flag; aqui é o mágico do vanilla ou a fração MAGIC das fontes do mod. */
   public static boolean isMagicDamage(DamageSource source) {
      if (source instanceof IExtendedDamage<?> extended) {
         return extended.isMagicDamage();
      }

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

   /**
    * Port: o getEquipmentInSlot(int) da 1.7.10 (0 = mão, 1 = botas, 2 = calças, 3 = peitoral, 4 = capacete).
    * Devolve ItemStack.EMPTY para slot vazio ou inválido.
    */
   public static ItemStack getEquipmentInSlot(LivingEntity entity, int slot) {
      return switch (slot) {
         case 0 -> entity.getMainHandItem();
         case 1 -> entity.getItemBySlot(EquipmentSlot.FEET);
         case 2 -> entity.getItemBySlot(EquipmentSlot.LEGS);
         case 3 -> entity.getItemBySlot(EquipmentSlot.CHEST);
         case 4 -> entity.getItemBySlot(EquipmentSlot.HEAD);
         default -> ItemStack.EMPTY;
      };
   }

   /** Som pelo nome ("fiskheroes:..."); se não estiver registrado, cria um evento solto com esse id. */
   public static SoundEvent getSoundEvent(String name) {
      ResourceLocation id = ResourceLocation.tryParse(name);
      if (id == null) {
         return null;
      }
      return BuiltInRegistries.SOUND_EVENT.getOptional(id).orElseGet(() -> SoundEvent.createVariableRangeEvent(id));
   }

   /**
    * Port: era EntityList.getEntityString, que dava os nomes da 1.7.10 ("Zombie", "PigZombie"). Na 1.21 o nome é o
    * id do tipo da entidade ("minecraft:zombie").
    */
   public static String getEntityName(Entity entity) {
      return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
   }

   /** Se o item dá dano de ataque (era o modificador attackDamage do item). */
   public static boolean isWeapon(ItemStack stack) {
      return stack != null && !stack.isEmpty() && stack.getAttributeModifiers().modifiers().stream()
         .anyMatch(t -> t.attribute().is(Attributes.ATTACK_DAMAGE) && t.modifier().amount() > 0.0);
   }

   /**
    * Port: além do critério do original (marcado como corpo a corpo, ou com atacante e sem ser mágico, explosão,
    * projétil, fogo nem indireto pelo ExtendedDamage), quem bateu tem que ser quem causou o dano: na 1.21 há fontes
    * indiretas do vanilla que não são projétil nem fogo (as presas do Evocador, por exemplo).
    */
   public static boolean isMeleeDamage(DamageSource source) {
      return ExtendedDamage.isMelee(source)
         || source.getEntity() != null
            && !isMagicDamage(source)
            && !source.is(DamageTypeTags.IS_EXPLOSION)
            && !source.is(DamageTypeTags.IS_PROJECTILE)
            && !source.is(DamageTypeTags.IS_FIRE)
            && !ExtendedDamage.isIndirect(source)
            && source.getDirectEntity() == source.getEntity();
   }

   public static boolean isProjectileDamage(DamageSource source) {
      return source.is(DamageTypeTags.IS_PROJECTILE) && !ExtendedDamage.isIndirect(source);
   }
}
