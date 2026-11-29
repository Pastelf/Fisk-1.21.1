package com.fiskmods.heroes.pack.exception;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class HeroPackDuplicateException extends HeroPackException {
   public final String domain;
   public final String location1;
   public final String location2;

   public HeroPackDuplicateException(String message, String domain, String location1, String location2) {
      super(message);
      this.domain = domain;
      this.location1 = location1;
      this.location2 = location2;
   }

   @Override
   public void logError(Consumer<Component> logger) {
      MutableComponent line1 = Component.translatable("commands.fiskheroes.reload.error", "");
      MutableComponent line2 = Component.translatable("commands.fiskheroes.reload.error.duplicate", this.domain, this.location1, this.location2);
      line1.withStyle(ChatFormatting.RED);
      line2.withStyle(ChatFormatting.RED);
      logger.accept(line1);
      logger.accept(line2);
   }
}
