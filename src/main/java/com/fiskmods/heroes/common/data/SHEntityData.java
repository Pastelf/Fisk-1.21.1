package com.fiskmods.heroes.common.data;

import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.hero.Hero;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.common.util.INBTSerializable;
import org.jetbrains.annotations.UnknownNullability;

/**
 * Dados por entidade viva (antes um IExtendedEntityProperties "FiskHeroesEntity").
 * Agora é um Data Attachment ({@link SHAttachments#ENTITY_DATA}).
 * STUB(port): faltam as flechas presas na entidade, a atualização dos efeitos, a temperatura e a lentidão das teias
 * (onUpdate); por enquanto só guarda e grava os efeitos e a temperatura.
 */
public class SHEntityData implements INBTSerializable<CompoundTag> {
   public static final String IDENTIFIER = "FiskHeroesEntity";
   public List<StatusEffect> activeEffects = new ArrayList<>();
   public float temperature = 36.0F;
   public float webSlowness;
   public Hero prevHero;
   private LivingEntity living;

   public SHEntityData(IAttachmentHolder holder) {
      if (holder instanceof LivingEntity e) {
         this.living = e;
      }
   }

   public static SHEntityData getData(LivingEntity entity) {
      return entity.getData(SHAttachments.ENTITY_DATA);
   }

   @Override
   public @UnknownNullability CompoundTag serializeNBT(HolderLookup.Provider provider) {
      CompoundTag compound = new CompoundTag();
      compound.putFloat("Temperature", this.temperature);
      if (!this.activeEffects.isEmpty()) {
         ListTag list = new ListTag();

         for (StatusEffect effect : this.activeEffects) {
            list.add(effect.writeToNBT());
         }

         compound.put("Effects", list);
      }

      return compound;
   }

   @Override
   public void deserializeNBT(HolderLookup.Provider provider, CompoundTag compound) {
      if (compound.contains("Effects", Tag.TAG_LIST)) {
         ListTag nbttaglist = compound.getList("Effects", Tag.TAG_COMPOUND);
         this.activeEffects.clear();

         for (int i = 0; i < nbttaglist.size(); i++) {
            StatusEffect effect = StatusEffect.readFromNBT(nbttaglist.getCompound(i));
            if (effect != null) {
               this.activeEffects.add(effect);
            }
         }
      }

      if (compound.contains("Temperature")) {
         this.temperature = compound.getFloat("Temperature");
      }
   }

   public void copy(SHEntityData props) {
      this.activeEffects = props.activeEffects;
      this.temperature = props.temperature;
   }
}
