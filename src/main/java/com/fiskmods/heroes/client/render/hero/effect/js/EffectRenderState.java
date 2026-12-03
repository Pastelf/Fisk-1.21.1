package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.render.SHRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;

/**
 * Port: o estado de GL que os efeitos do original mexiam à mão (textura ligada, cor e alfa, máscara e teste de
 * profundidade, mistura aditiva, cull, textura ligada/desligada, luz cheia). Na 1.21 cada combinação vira um
 * RenderType (SHRenderTypes.heroEffect); os efeitos mudam este estado como mudavam o GL, e o "runnable" de cada
 * efeito desenha o modelo com o estado do momento.
 */
public final class EffectRenderState {
   /** O estado do efeito sendo desenhado agora (no original, o próprio GL). Só na thread de render. */
   public static EffectRenderState current;

   public final PoseStack pose;
   public final MultiBufferSource buffers;
   public final int light;
   public final int overlay;
   /** Passada de brilho: luz cheia e sem sombreado (no original, GL_LIGHTING desligado e lightmap no máximo). */
   public boolean glow;
   public ResourceLocation texture;
   public float red = 1.0F;
   public float green = 1.0F;
   public float blue = 1.0F;
   public float alpha = 1.0F;
   public boolean depthMask = true;
   /**
    * A opacidade do traje (a propriedade opacity), que multiplica o alfa de tudo o que a peça desenha; o reset não a
    * mexe. Port: era o SHRenderHelper.setAlpha(getAlpha() * mult) do HeroRenderer.preRender. Abaixo de 0,75, as
    * passadas que não são de brilho desenham sem escrever profundidade (o glDepthMask(false) do original).
    */
   public float opacity = 1.0F;
   /** glDepthFunc(GL_EQUAL): só desenha em cima do que já está ali (o próprio traje). */
   public boolean depthEqual;
   /** glBlendFunc(GL_SRC_ALPHA, GL_ONE) no lugar do (GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA). */
   public boolean additive;
   /** GL_TEXTURE_2D ligado. Desligado, o modelo sai numa cor só (textura branca). */
   public boolean textured = true;
   public boolean cull;

   public EffectRenderState(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
      this.pose = pose;
      this.buffers = buffers;
      this.light = light;
      this.overlay = overlay;
   }

   /** Volta ao estado do começo de uma passada, como o original deixava o GL entre um efeito e outro. */
   public EffectRenderState reset(boolean glow, ResourceLocation texture) {
      this.glow = glow;
      this.texture = texture;
      this.red = this.green = this.blue = this.alpha = 1.0F;
      this.depthMask = true;
      this.depthEqual = false;
      this.additive = false;
      this.textured = true;
      this.cull = false;
      return this;
   }

   public void setColor(int rgb, float alpha) {
      this.setColor((rgb >> 16 & 0xFF) / 255.0F, (rgb >> 8 & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F, alpha);
   }

   public void setColor(float red, float green, float blue, float alpha) {
      this.red = red;
      this.green = green;
      this.blue = blue;
      this.alpha = alpha;
   }

   public RenderType renderType() {
      ResourceLocation tex = this.textured && this.texture != null ? this.texture : SHRenderTypes.whiteTexture();
      boolean depth = this.depthMask && (this.glow || this.opacity >= 0.75F);
      return SHRenderTypes.heroEffect(tex, this.glow, this.additive, this.depthEqual, depth, this.cull);
   }

   public int color() {
      return FastColor.ARGB32.colorFromFloat(Math.max(0.0F, Math.min(this.alpha * this.opacity, 1.0F)), this.red, this.green, this.blue);
   }

   public int packedLight() {
      return this.glow ? LightTexture.FULL_BRIGHT : this.light;
   }

   /** Desenha as partes visíveis do modelo com o estado atual (o renderBody/renderArm do original). */
   public void renderModel(HumanoidModel<?> model) {
      if (this.alpha * this.opacity > 0.0F) {
         model.renderToBuffer(this.pose, this.buffers.getBuffer(this.renderType()), this.packedLight(), this.overlay, this.color());
      }
   }

   /**
    * Desenha os cubos da parte (e os filhos visíveis) com a pose dela zerada, e depois a devolve: era o zerar o
    * rotateAngle/rotationPoint e chamar r.render(scale) depois do r.postRender(scale) (opening_mask, arm_overlay).
    */
   public void renderPartFlat(ModelPart r) {
      if (this.alpha * this.opacity > 0.0F) {
         PartPose saved = r.storePose();
         r.setPos(0.0F, 0.0F, 0.0F);
         r.setRotation(0.0F, 0.0F, 0.0F);
         r.render(this.pose, this.buffers.getBuffer(this.renderType()), this.packedLight(), this.overlay, this.color());
         r.loadPose(saved);
      }
   }
}
