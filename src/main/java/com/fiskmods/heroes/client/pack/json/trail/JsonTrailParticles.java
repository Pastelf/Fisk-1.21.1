package com.fiskmods.heroes.client.pack.json.trail;

import java.io.IOException;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

public class JsonTrailParticles extends JsonConstantContainer {
   private final JsonConstant<String> texture = this.init("texture", String.class, "");
   private final JsonConstant<Float> motion = this.init("motion", Float.class, Float.valueOf(0.0F));
   private final JsonConstant<Float> speed = this.init("speed", Float.class, Float.valueOf(1.0F));
   private final JsonConstant<Integer> fade = this.init("fade", Integer.class, Integer.valueOf(10));
   private final JsonConstant<Integer> density = this.init("density", Integer.class, Integer.valueOf(6));
   private final JsonConstant<Float> differ = this.init("differ", Float.class, Float.valueOf(0.435F));
   private final JsonConstant<Float> opacity = this.init("opacity", Float.class, Float.valueOf(1.0F));
   private final JsonConstant<Float> scale = this.init("scale", Float.class, Float.valueOf(1.0F));
   private ResourceLocation textureLocation;

   /** Port: a textura carrega sozinha na 1.21 quando é usada (o original a carregava aqui, pelo SHResourceHandler.loadAndListen). */
   @Override
   public void postInit(JsonTrail trail) throws IOException {
      super.postInit(trail);
      String s = this.texture.get();
      this.textureLocation = s == null || s.isEmpty() ? MissingTextureAtlasSprite.getLocation() : ResourceLocation.parse(s);
   }

   public ResourceLocation getTexture() {
      return this.textureLocation;
   }

   public Float getMotion() {
      return this.motion.get();
   }

   public Float getSpeed() {
      return this.speed.get();
   }

   public Integer getFade() {
      return this.fade.get();
   }

   public Integer getDensity() {
      return this.density.get();
   }

   public Float getDiffer() {
      return this.differ.get();
   }

   public Float getOpacity() {
      return this.opacity.get();
   }

   public Float getScale() {
      return this.scale.get();
   }
}
