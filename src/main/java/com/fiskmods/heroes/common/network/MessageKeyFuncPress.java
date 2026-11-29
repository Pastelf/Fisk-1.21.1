package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import java.util.function.Predicate;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Cliente → servidor (e servidor → dimensão): uma tecla ligada por hero.addKeyBindFunc foi apertada. */
public class MessageKeyFuncPress implements CustomPacketPayload {
   public static final Type<MessageKeyFuncPress> TYPE = new Type<>(FiskHeroes.id("key_func_press"));
   public static final StreamCodec<RegistryFriendlyByteBuf, MessageKeyFuncPress> STREAM_CODEC = StreamCodec.ofMember(MessageKeyFuncPress::toBytes, MessageKeyFuncPress::new);
   private final int id;
   private final String key;

   public MessageKeyFuncPress(Player player, String key) {
      this.id = player.getId();
      this.key = key;
   }

   private MessageKeyFuncPress(RegistryFriendlyByteBuf buf) {
      this.id = buf.readInt();
      this.key = buf.readUtf();
   }

   public void toBytes(RegistryFriendlyByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeUtf(this.key);
   }

   @Override
   public Type<MessageKeyFuncPress> type() {
      return TYPE;
   }

   public static void handle(MessageKeyFuncPress msg, IPayloadContext context) {
      Player clientPlayer = context.player();
      if (context.flow().getReceptionSide().isClient()) {
         Entity entity = clientPlayer.level().getEntity(msg.id);
         if (entity instanceof Player sender && sender != clientPlayer) {
            tryListen(sender, msg.key);
         }
      } else if (tryListen(clientPlayer, msg.key)) {
         // Port: como no MessageInteraction, o remetente no servidor é sempre o próprio jogador da conexão.
         SHNetworkManager.sendToDimension(new MessageKeyFuncPress(clientPlayer, msg.key), clientPlayer.level());
      }
   }

   private static boolean tryListen(Player player, String key) {
      Hero hero = HeroTracker.get(player);
      Predicate<Player> p;
      return hero != null && (p = hero.getKeyBindFuncs().get(key)) != null ? p.test(player) : false;
   }
}
