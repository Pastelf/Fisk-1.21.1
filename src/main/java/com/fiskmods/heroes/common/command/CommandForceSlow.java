package com.fiskmods.heroes.common.command;

import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.network.MessageForceSlow;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * /forceslow &lt;quantidade&gt; (-2 a 2): força a câmera lenta para todo mundo. 0 desliga.
 * Port: o CommandBase/CommandSH do 1.7.10 vira um comando Brigadier; o nível 3 (PERM_OPPLAYER) continua.
 */
public class CommandForceSlow {
   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(
         Commands.literal("forceslow")
            .requires(s -> s.hasPermission(3))
            .then(Commands.argument("amount", DoubleArgumentType.doubleArg(-2.0, 2.0)).executes(ctx -> execute(ctx.getSource(), DoubleArgumentType.getDouble(ctx, "amount"))))
      );
   }

   private static int execute(CommandSourceStack source, double arg) {
      float amount = (float)arg;
      int i = Math.round(amount * 100.0F);
      amount = (float)i * 0.01F;
      if (TickrateHandler.getForceSlow() != amount) {
         TickrateHandler.setForceSlow(amount);
         SHNetworkManager.sendToAll(new MessageForceSlow(amount));
         Component component = Component.translatable("commands.forceslow.success." + (i > 0 ? "on" : "off"))
            .withStyle(i > 0 ? ChatFormatting.GREEN : ChatFormatting.RED);
         source.getServer()
            .getPlayerList()
            .broadcastSystemMessage(
               Component.translatable("commands.forceslow.success", component, Math.round(amount * 100.0F)).withStyle(ChatFormatting.GOLD), false
            );
      }

      return 1;
   }
}
