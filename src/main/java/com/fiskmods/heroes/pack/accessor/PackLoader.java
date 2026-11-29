package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.pack.js.JSExecutor;
import net.neoforged.fml.util.thread.EffectiveSide;
import java.util.List;
import java.util.stream.Collectors;
import javax.script.Bindings;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

@Accessor
public enum PackLoader {
   INSTANCE;

   @Accessor.Desc("Global bindings map which persists beyond heropack reloads. ONLY use this if you know what you are doing!")
   public final Bindings globals = JSExecutor.createBindings();

   @Accessor.ParamNames({"domain"})
   @Accessor.ParamDescs({"Domain of the HeroPack to check for"})
   @Accessor.Desc("Checks if a HeroPack using the specified domain is currently loaded.")
   public boolean isPackLoaded(String domain) {
      return HeroPackLoader.INSTANCE.getPack(domain) != null;
   }

   @Accessor.Desc("Gets a list of HeroPack domains currently loaded.")
   public List<String> getLoadedPacks() {
      return HeroPackLoader.INSTANCE.getPacks().stream().map(t -> t.domain).collect(Collectors.toList());
   }

   @Accessor.ParamNames({"obj"})
   @Accessor.Desc("Prints any string of text to the console for debugging purposes.")
   public void print(Object obj) {
      System.out.println(obj);
   }

   @Accessor.ParamNames({"obj"})
   @Accessor.Desc("Prints any string of text to the client chat. Note that this does NOT broadcast the message - it is client-only.")
   public void printChat(Object obj) {
      Player p = FiskHeroes.proxy.getPlayer();
      if (p != null) {
         p.sendSystemMessage(Component.literal(String.valueOf(obj)));
      }
   }

   @Accessor.Desc("Gets the logical side (not multiplayer/singleplayer!) on which this code is executed. Possible values are \"CLIENT\" and \"SERVER\". ONLY use this if you know what you are doing!")
   public String getSide() {
      return EffectiveSide.get().name(); // port: FMLCommonHandler.getEffectiveSide
   }

   @Accessor.ParamNames({"x", "y", "z"})
   public JSVector3 asVec3(double x, double y, double z) {
      return JSVector3.wrap(x, y, z);
   }

   @Accessor.ParamNames({"x", "y"})
   public JSVector2 asVec2(double x, double y) {
      return JSVector2.wrap(x, y);
   }

   @Accessor.ParamNames({"name"})
   @Accessor.ParamDescs({"The registry name of the item"})
   @Accessor.Desc("Gets the numerical id of a specified item. Returns 0 if the registry name is unknown.")
   public int getNumericalItemId(String name) {
      // Port: ID numérico do registro de itens da 1.21 (estável enquanto o jogo roda, como o do 1.7.10)
      ResourceLocation id = ResourceLocation.tryParse(name);
      return id != null && BuiltInRegistries.ITEM.containsKey(id) ? BuiltInRegistries.ITEM.getId(BuiltInRegistries.ITEM.get(id)) : 0;
   }
}
