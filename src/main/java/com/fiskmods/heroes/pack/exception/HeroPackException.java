package com.fiskmods.heroes.pack.exception;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class HeroPackException extends Exception {
   public HeroPackException(String message, Exception e) {
      super(message, e);
   }

   public HeroPackException(String message) {
      super(message);
   }

   public void logError(Consumer<Component> logger) {
      logger.accept(Component.translatable("commands.fiskheroes.reload.error", this.getMessage()).withStyle(ChatFormatting.RED));
   }
}
