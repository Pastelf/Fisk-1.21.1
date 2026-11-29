package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.interaction.Interaction;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Cliente → servidor (e servidor → outros clientes): uma interação que o jogador disparou. */
public class MessageInteraction implements CustomPacketPayload {
   public static final Type<MessageInteraction> TYPE = new Type<>(FiskHeroes.id("interaction"));
   public static final StreamCodec<RegistryFriendlyByteBuf, MessageInteraction> STREAM_CODEC = StreamCodec.ofMember(MessageInteraction::toBytes, MessageInteraction::new);
   private final int id;
   private final Interaction interaction;
   private final InteractionInfo info;

   public MessageInteraction(Player player, Interaction interaction, InteractionInfo info) {
      this.id = player.getId();
      this.interaction = interaction;
      this.info = info;
   }

   private MessageInteraction(RegistryFriendlyByteBuf buf) {
      this.id = buf.readInt();
      this.interaction = Interaction.getInteraction(buf.readByte() & 255);
      this.info = new InteractionInfo(buf);
   }

   public void toBytes(RegistryFriendlyByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeByte(this.interaction.id());
      this.info.toBytes(buf);
   }

   @Override
   public Type<MessageInteraction> type() {
      return TYPE;
   }

   public static void handle(MessageInteraction msg, IPayloadContext context) {
      if (msg.interaction == null) {
         return;
      }

      Player clientPlayer = context.player();
      if (context.flow().getReceptionSide().isClient()) {
         Entity entity = clientPlayer.level().getEntity(msg.id);
         if (entity instanceof Player sender && sender != clientPlayer) {
            msg.interaction.tryListen(sender, clientPlayer, msg.info, LogicalSide.CLIENT);
         }
      } else {
         // Port: o original aceitava qualquer id de entidade vindo do cliente; aqui o remetente é sempre quem mandou.
         Player sender = clientPlayer;
         if (msg.interaction.tryListen(sender, clientPlayer, msg.info, LogicalSide.SERVER)) {
            Interaction.TargetPoint target = msg.interaction.getTargetPoint(sender, msg.info);
            MessageInteraction relay = new MessageInteraction(sender, msg.interaction, msg.info);
            if (target == null) {
               SHNetworkManager.sendToDimension(relay, sender.level());
            } else if (target.range() > 0.0) {
               SHNetworkManager.sendToAllAround(relay, sender.level(), target);
            }
         }
      }
   }
}
