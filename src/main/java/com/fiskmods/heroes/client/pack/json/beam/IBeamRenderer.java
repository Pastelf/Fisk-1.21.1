package com.fiskmods.heroes.client.pack.json.beam;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;

/**
 * Um aspecto de feixe (laser, raio, linha) que sabe se desenhar de src até dst.
 * Port: o desenho recebe a PoseStack e o MultiBufferSource no lugar da matriz e do estado globais do GL; o pré e o
 * pós-render só mexem na PoseStack (o estado de GL que eles ligavam virou o RenderType de cada camada). O Point2f virou
 * o Vector2f do JOML. O MC (Minecraft.getMinecraft()) virou o {@link #ambientOcclusion()}, o único uso dele.
 */
public interface IBeamRenderer {
   default void render(
      PoseStack pose,
      MultiBufferSource buffers,
      Entity anchor,
      Vector2f size,
      float beamScale,
      Long seed,
      Vec3 src,
      Vec3 dst,
      Vec3 color,
      float opacity0,
      float opacity1,
      float scale0,
      float scale1,
      float time,
      float scale,
      boolean isClientPlayer,
      boolean isFirstPerson,
      float partialTicks
   ) {
      this.render(
         pose,
         buffers,
         anchor,
         size.x * beamScale,
         size.y * beamScale,
         beamScale,
         seed,
         src,
         dst,
         color,
         opacity0,
         opacity1,
         scale0,
         scale1,
         time,
         scale,
         isClientPlayer,
         isFirstPerson,
         partialTicks
      );
   }

   void render(
      PoseStack pose,
      MultiBufferSource buffers,
      Entity anchor,
      float width,
      float height,
      float beamScale,
      Long seed,
      Vec3 src,
      Vec3 dst,
      Vec3 color,
      float opacity0,
      float opacity1,
      float scale0,
      float scale1,
      float time,
      float scale,
      boolean isClientPlayer,
      boolean isFirstPerson,
      float partialTicks
   );

   void preRender(PoseStack pose, boolean isAlreadyLit);

   void postRender(PoseStack pose, boolean isAlreadyLit);

   void read(JsonReader in, String name, JsonToken next) throws IOException;

   /**
    * Port: o ambientOcclusion do 1.7.10 ia de 0 a 2 (padrão 2) e dava o número de camadas do brilho; na 1.21 é
    * ligado/desligado. Sem o jogo aberto (testes), vale o padrão.
    */
   static int ambientOcclusion() {
      Minecraft mc = Minecraft.getInstance();
      return mc == null || mc.options.ambientOcclusion().get() ? 2 : 0;
   }

   /** Port: o ticksExisted da entidade, com 0 sem entidade (testes). */
   static int ticksExisted(Entity entity) {
      return entity != null ? entity.tickCount : 0;
   }
}
