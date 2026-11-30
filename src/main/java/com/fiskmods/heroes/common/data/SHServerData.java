package com.fiskmods.heroes.common.data;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.event.TickrateHandler;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/**
 * Port: era o FiskHeroesCore.getDataForWriting/readData, que gravava os dados do mod no level.dat. Na 1.21 vira um
 * SavedData do Overworld ({@code data/fiskheroes.dat}).
 * STUB(port): por enquanto só o TickrateHandler; LegacyHeroManager e RuleHandler entram quando forem portados.
 */
public class SHServerData extends SavedData {
   public static final String NAME = FiskHeroes.MODID;
   private static final SavedData.Factory<SHServerData> FACTORY = new SavedData.Factory<>(SHServerData::new, SHServerData::load);
   private static SHServerData instance;

   private static SHServerData load(CompoundTag tag, HolderLookup.Provider provider) {
      TickrateHandler.INSTANCE.readFromNBT(tag);
      FiskHeroes.LOGGER.info("Loading server data");
      return new SHServerData();
   }

   @Override
   public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
      TickrateHandler.INSTANCE.writeToNBT(tag);
      return tag;
   }

   public static void markDirty() {
      if (instance != null) {
         instance.setDirty();
      }
   }

   public enum Events {
      INSTANCE;

      @SubscribeEvent
      public void onServerStarting(ServerStartingEvent event) {
         MinecraftServer server = event.getServer();
         TickrateHandler.INSTANCE.forceSlow = 0.0F;
         instance = server.overworld().getDataStorage().computeIfAbsent(FACTORY, NAME);
      }

      @SubscribeEvent
      public void onServerStopped(ServerStoppedEvent event) {
         instance = null;
      }
   }
}
