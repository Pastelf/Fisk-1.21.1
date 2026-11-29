package com.fiskmods.heroes.pack.exception;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class HeroPackVersionException extends HeroPackException {
   public final String packName;
   public final String version;
   public final int format;

   public HeroPackVersionException(String message, String packName, String version, int format) {
      super(message);
      this.packName = packName;
      this.version = version;
      this.format = format;
   }

   @Override
   public void logError(Consumer<Component> logger) {
      MutableComponent line1 = Component.translatable("commands.fiskheroes.reload.error", "");
      MutableComponent line2 = Component.translatable("commands.fiskheroes.reload.error.version", this.packName, this.version);
      line1.withStyle(ChatFormatting.RED);
      line2.withStyle(ChatFormatting.RED);
      logger.accept(line1);
      logger.accept(line2);
   }
}
