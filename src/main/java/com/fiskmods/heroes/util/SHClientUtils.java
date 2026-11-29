package com.fiskmods.heroes.util;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** STUB(port): só o movimento suavizado dos jogadores (usado pelos accessors de JS); o resto entra na Fase 5. */
public class SHClientUtils {
   private static final Map<Player, Vec3> PREV_MOTION = new WeakHashMap<>();

   /** Chamado no começo de cada tick do cliente para todos os jogadores do mundo (era no ClientRenderHandler). */
   public static void updatePrevMotion(Player player) {
      PREV_MOTION.put(player, getCurrMotion(player));
   }

   public static Vec3 getCurrMotion(Entity entity) {
      return new Vec3(entity.getX() - entity.xo, entity.getY() - entity.yo, entity.getZ() - entity.zo);
   }

   public static Vec3 getMotion(Entity entity) {
      Vec3 curr = getCurrMotion(entity);
      if (entity instanceof Player player) {
         Vec3 prev = PREV_MOTION.getOrDefault(player, curr);
         return new Vec3(
            SHRenderHelper.interpolate(curr.x, prev.x), SHRenderHelper.interpolate(curr.y, prev.y), SHRenderHelper.interpolate(curr.z, prev.z)
         );
      } else {
         return curr;
      }
   }
}
