package com.fiskmods.heroes.common.data;

import com.fiskmods.heroes.common.data.var.DataContainer;
import com.fiskmods.heroes.common.data.var.DataSyncer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.pack.HeroPackLoader;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.common.util.INBTSerializable;
import org.jetbrains.annotations.UnknownNullability;

/**
 * Dados por jogador (antes um IExtendedEntityProperties "FiskHeroesPlayer").
 * Agora é um Data Attachment ({@link SHAttachments#PLAYER_DATA}) copiado na morte.
 * O NBT guarda o mesmo conteúdo do composto "FiskHeroesPlayer" do original.
 * STUB(port): faltam fabricator, trajes de vaidade, coleção de flechas, PlayerSize e teias rápidas;
 * {@link #updateWornSuit()} volta com o ItemHeroArmor.
 */
public class SHPlayerData implements INBTSerializable<CompoundTag> {
   public static final String IDENTIFIER = "FiskHeroesPlayer";
   public DataContainer dataContainer = new DataContainer(DataSyncer.PLAYER);
   public HeroIteration wornSuit;
   public int rapidWebs;
   public Player player;

   public SHPlayerData(IAttachmentHolder holder) {
      if (holder instanceof Player p) {
         this.player = p;
      }
   }

   public static SHPlayerData getData(Player player) {
      return player.getData(SHAttachments.PLAYER_DATA);
   }

   public void updateWornSuit() {
      // STUB(port): lê a armadura (HeroTracker.getHeroIter), toca EQUIP/UNEQUIP e manda MessageUpdateWornSuit
   }

   public void onUpdate() {
      HeroPackLoader.loaded().ifPresent(this::onUpdateUnsafe);
   }

   private void onUpdateUnsafe() {
      if (Vars.SCALE.get(this.player) <= 0.0F) {
         Vars.SCALE.set(this.player, Float.valueOf(1.0F));
      }

      if (!this.player.level().isClientSide) {
         this.updateWornSuit();
         // STUB(port): flechas, conquista "spodermen", trajes de vaidade e critérios do fabricator
      }

      this.dataContainer.onUpdate(this.player);
   }

   @Override
   public @UnknownNullability CompoundTag serializeNBT(HolderLookup.Provider provider) {
      CompoundTag compound = new CompoundTag();
      compound.putBoolean("Saved", true);
      if (this.wornSuit != null) {
         compound.putString("CurrentSuit", this.wornSuit.getName());
      }

      compound.put("Data", this.dataContainer.writeToNBT(new CompoundTag(), provider));
      return compound;
   }

   @Override
   public void deserializeNBT(HolderLookup.Provider provider, CompoundTag compound) {
      if (compound.getBoolean("Saved")) {
         this.dataContainer = new DataContainer(DataSyncer.PLAYER);
         if (compound.contains("DataArray", Tag.TAG_COMPOUND)) {
            CompoundTag tag = new CompoundTag();
            tag.put("Array", compound.getCompound("DataArray"));
            this.dataContainer.readFromNBT(tag, provider);
         } else {
            this.dataContainer.readFromNBT(compound.getCompound("Data"), provider);
         }

         if (compound.contains("CurrentSuit", Tag.TAG_STRING)) {
            this.wornSuit = HeroIteration.get(compound.getString("CurrentSuit"));
         }
      }
   }

   /** Usado pelo copyHandler do attachment (antes, PlayerEvent.Clone): mantém tudo, como no original. */
   public void copy(SHPlayerData data) {
      this.dataContainer = data.dataContainer;
      this.wornSuit = data.wornSuit;
   }

   public HeroIteration getWornSuit() {
      return this.wornSuit;
   }
}
