package com.fiskmods.heroes.pack.exception;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class HeroPackMinVersionException extends HeroPackException {
   public final String packName;
   public final String version;

   public HeroPackMinVersionException(String message, String packName, String version) {
      super(message);
      this.packName = packName;
      this.version = version;
   }

   @Override
   public void logError(Consumer<Component> logger) {
      MutableComponent line1 = Component.translatable("commands.fiskheroes.reload.error", "");
      MutableComponent line2 = Component.translatable("commands.fiskheroes.reload.error.version.min", this.packName, this.version);
      line1.withStyle(ChatFormatting.RED);
      line2.withStyle(ChatFormatting.RED);
      logger.accept(line1);
      logger.accept(line2);
   }
}
