package com.fiskmods.heroes.client.render;

import com.fiskmods.heroes.client.pack.js.hero.CapePhysicsHolder;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.AxisAngle4d;

/**
 * O estado da capa de uma entidade (ângulo, curva, abertura e tremulação), atualizado a cada tick do cliente pela física
 * do renderer (CapePhysicsHolder) e lido no desenho (HeroEffectCape) e pelos scripts.
 * Port: o Mocap.setup não recebe mais a posição (ela só servia para a teia); o Vec3 da 1.21 é imutável, então o
 * rotateAroundY virou o yRot (o do 1.7.10 girava no mesmo sentido). O renderYawOffset é o yBodyRot. O movimento é medido pela própria capa (lastPos).
 */
public class Cape {
   public static final Map<UUID, Cape> CAPES = new WeakHashMap<>();
   public static final Cape STILL = new Cape();
   public float angle;
   public float prevAngle;
   public float curve;
   public float prevCurve;
   public float flare;
   public float prevFlare;
   public float flutter;
   public float prevFlutter;
   public boolean wasUpdated;
   /** Port: a posição no tick anterior, para medir o movimento (ver o tick). */
   private Vec3 lastPos;

   public float getCurve() {
      return SHRenderHelper.interpolate(this.curve, this.prevCurve);
   }

   public float getFlare() {
      return SHRenderHelper.interpolate(this.flare, this.prevFlare);
   }

   public float getFlutter() {
      return SHRenderHelper.interpolate(this.flutter, this.prevFlutter);
   }

   /** O ângulo do corpo em volta de X (inclinado pelas animações e pelo planar), em graus, como o original o mede. */
   public static float getBodyAngle(LivingEntity entity, float scale, float partialTicks) {
      Matrix m = new Matrix();
      Mocap.setup(entity, m, scale, partialTicks);
      AxisAngle4d a = m.getAngle();
      return Mth.wrapDegrees((float)Math.toDegrees(a.angle * a.x) - 180.0F);
   }

   public void tick(LivingEntity entity, CapePhysicsHolder p) {
      this.prevAngle = this.angle;
      this.prevCurve = this.curve;
      this.prevFlare = this.flare;
      this.prevFlutter = this.flutter;
      this.wasUpdated = true;
      float scale = Vars.SCALE.get(entity);
      float bodyAngle = getBodyAngle(entity, scale, 1.0F);
      // Port: no 1.7.10 o tick START vinha antes de o prevPos ser atualizado, então pos − prevPos era o movimento do
      // último tick. Na 1.21 o setOldPosAndRot (xo = x) roda antes do tick da entidade, e o getCurrMotion aqui seria
      // sempre zero (a capa nunca abria ao correr); por isso a capa guarda a posição do tick anterior.
      Vec3 pos = entity.position();
      Vec3 m = this.lastPos != null ? pos.subtract(this.lastPos) : Vec3.ZERO;
      this.lastPos = pos;
      float heading = -((float)(Math.atan2(m.y, Math.sqrt(m.x * m.x + m.z * m.z)) * 180.0 / Math.PI));
      float speed = (float)m.length();
      this.angle = FiskMath.rotLerp(this.angle, heading + p.headingAngle - 6.0F, 0.4F * Math.min(speed / p.weight, 2.0F));
      this.flare = (float)(
         (double)this.flare
            + (Math.min((double)p.restFlare + (double)p.flareDegree * Math.log1p((double)(p.flareFactor * speed)), 1.0) * (double)p.maxFlare - (double)this.flare)
               / (double)p.flareElasticity
      );
      float angle0 = this.angle;
      this.angle = this.angle - (bodyAngle + p.restAngle);
      this.angle = this.angle + (Math.min(speed, 1.0F) - 1.0F) * this.angle / 14.0F * Mth.sqrt(p.weight);
      this.angle = this.angle + bodyAngle + p.restAngle;
      this.curve = Mth.clamp((angle0 - this.angle) / 3.0F, 0.0F, 1.0F) * (1.0F - Math.min(speed, 1.0F));
      m = m.yRot((float)Math.toRadians((double)entity.yBodyRot));
      float reverse = 1.0F - 0.9F * Mth.clamp(-((float)m.z) * 4.0F, 0.0F, 1.0F);
      this.angle -= bodyAngle;
      this.angle *= reverse;
      this.angle += bodyAngle;
      this.curve *= reverse;
      angle0 = this.angle;
      this.angle %= 360.0F;
      if (this.angle >= 180.0F) {
         this.angle -= 360.0F;
      }

      if (this.angle < -180.0F) {
         this.angle += 360.0F;
      }

      if (this.angle != angle0) {
         this.prevAngle = this.prevAngle + (this.angle - angle0);
      }

      if (this.angle < bodyAngle || Float.isNaN(this.angle)) {
         this.angle = bodyAngle;
      }

      this.flutter = (float)((double)this.flutter + (double)p.idleFlutter + (double)p.flutterSpeed * Math.log1p((double)(p.flutterFactor * speed)));
   }

   public static Cape get(Entity entity) {
      return entity == null ? STILL : CAPES.getOrDefault(entity.getUUID(), STILL);
   }
}
