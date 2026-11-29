package com.fiskmods.heroes.common.interaction;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;

public abstract class Interaction {
   public static final List<Interaction> REGISTRY = new ArrayList<>();
   public static final TargetPoint TARGET_NONE = new TargetPoint(Level.OVERWORLD, 0.0, 0.0, 0.0, 0.0);
   public static final TargetPoint TARGET_ALL = null;
   private int id;

   public static void register(Interaction interaction) {
      interaction.id = REGISTRY.size();
      REGISTRY.add(interaction);
   }

   public static Interaction getInteraction(int id) {
      // Port: o original fazia REGISTRY.get(id) direto; um id vindo da rede fora da faixa derrubava a conexão.
      return id >= 0 && id < REGISTRY.size() ? REGISTRY.get(id) : null;
   }

   public abstract boolean listen(Player var1, Player var2, InteractionInfo var3, LogicalSide var4);

   public abstract void receive(Player var1, Player var2, InteractionInfo var3, LogicalSide var4);

   public boolean tryListen(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      if (this.listen(sender, clientPlayer, info, side)) {
         this.receive(sender, clientPlayer, info, side);
         return true;
      } else {
         return false;
      }
   }

   public boolean syncWithServer() {
      return true;
   }

   public TargetPoint getTargetPoint(Player player, InteractionInfo info) {
      return new TargetPoint(player.level().dimension(), player.getX(), player.getY(), player.getZ(), 32.0);
   }

   public int id() {
      return this.id;
   }

   /** Port: substitui o NetworkRegistry.TargetPoint do FML 1.7.10. */
   public record TargetPoint(ResourceKey<Level> dimension, double x, double y, double z, double range) {
   }
}
