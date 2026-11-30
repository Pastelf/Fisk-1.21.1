package com.fiskmods.heroes.client;

import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.RenderPropCameraShake;
import com.fiskmods.heroes.common.RandFunc;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHClientUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * Giros extras da câmera do jogador.
 * Port: era o orient(GLProxy, float), chamado pelo transformer no começo do orientCamera; aqui é o
 * ViewportEvent.ComputeCameraAngles, e cada glRotate em torno de Z, Y e X virou uma soma no roll, no yaw e no pitch
 * (para os poucos graus do tremor dá no mesmo).
 * STUB(port): a câmera do voo (FlightMouseManager), o recuo das armas (GunEffectManager), a câmera de ponta-cabeça ao
 * escalar paredes (WallCrawling) e na descida pela teia (WEB_RAPPEL_TIMER) entram com esses sistemas.
 */
public class CameraHandler {
   public static void orient(ViewportEvent.ComputeCameraAngles event) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player == null) {
         return;
      }

      HeroIteration iter = HeroTracker.iter(player);
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, player);

         for (RenderPropCameraShake shake : renderer.getProps(RenderPropCameraShake.class, player)) {
            float[] angles = getShake(shake, SHClientUtils.getMotion(player).length(), player.tickCount);
            if (angles != null) {
               event.setRoll(event.getRoll() + angles[0]);
               event.setYaw(event.getYaw() + angles[1]);
               event.setPitch(event.getPitch() + angles[2]);
            }
         }
      }
   }

   /** Os três giros (em Z, Y e X, em graus) de um tremor, ou null se ele está parado. */
   public static float[] getShake(RenderPropCameraShake shake, double vel, int ticks) {
      if (shake.factor > 0.0F) {
         float f = (float)((double)shake.factor * Math.pow(vel, (double)shake.intensity));
         RandFunc.INSTANCE.set((long)ticks);
         return new float[]{
            (1.0F - RandFunc.INSTANCE.next() * 2.0F) * f, (1.0F - RandFunc.INSTANCE.next() * 2.0F) * f, (1.0F - RandFunc.INSTANCE.next() * 2.0F) * f
         };
      }

      return null;
   }
}
