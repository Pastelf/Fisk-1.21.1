package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.js.hero.IconHolder;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.FiskMath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Vector2f;

/** A chama dos propulsores (Homem de Ferro, Falcão, Arraia Negra...): fogo cruzado que cresce com a velocidade. */
public class HeroEffectBooster extends AbstractHeroEffectPositioned {
   private static final ResourceLocation[] VANILLA_FIRE = {
      ResourceLocation.withDefaultNamespace("block/fire_0"), ResourceLocation.withDefaultNamespace("block/fire_1")
   };
   private IconHolder iconHolder;
   private final Vector2f size = new Vector2f(2.0F, 4.0F);
   @Accessor.Desc("How far extended the flame is. 1.0 is fully extended.")
   public float progress = 1.0F;
   public float opacity = 1.0F;
   @Accessor.Desc("How much the width of the flame varies with time.")
   public float flutter = 1.0F;
   @Accessor.Desc("How much the length of the flame varies with speed.")
   public float speedScale = 1.0F;

   public HeroEffectBooster() {
      super(BodyPart.BODY);
   }

   @Accessor.ParamNames({"icon"})
   @Accessor.ParamDescs({"The icon resource object"})
   @Accessor.Desc("Sets the icon to use when rendering the flame.")
   public HeroEffectJS setIcon(Object obj) {
      this.iconHolder = obj instanceof IconHolder icon ? icon : null;
      return this;
   }

   @Accessor.ParamNames({"x", "y"})
   @Accessor.ParamDescs({"The X-component of the flame's size", "The Y-component of the flame's size"})
   @Accessor.Desc("Sets the base size of the flame.")
   public HeroEffectJS setSize(float x, float y) {
      this.size.set(x, y);
      return this;
   }

   @Override
   public void render() {
      if (this.progress > 0.0F && this.opacity > 0.0F) {
         super.render();
      }
   }

   @Override
   protected boolean shouldRenderLast() {
      return this.opacity < 1.0F || this.speedScale > 0.0F;
   }

   @Override
   protected HeroEffectRenderer createRenderer() {
      return new HeroEffectBooster.Renderer(this);
   }

   private static class Renderer extends AbstractHeroEffectPositioned.Renderer {
      private final IconHolder iconHolder;
      private final Vector2f size;
      private final float progress;
      private final float opacity;
      private final float flutter;
      private final float speedScale;

      public Renderer(HeroEffectBooster effect) {
         super(effect);
         this.iconHolder = effect.iconHolder;
         this.size = new Vector2f(effect.size);
         this.progress = effect.progress;
         this.opacity = effect.opacity;
         this.flutter = effect.flutter;
         this.speedScale = effect.speedScale;
      }

      @Override
      protected boolean canRenderPass(int pass) {
         return pass == GLOW;
      }

      /** Era o HolderAccess.bindIcons: os sprites do ícone no atlas de blocos, ou o fogo do vanilla sem eles. */
      private TextureAtlasSprite[] getIcons() {
         TextureAtlas atlas = Minecraft.getInstance().getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS);
         ResourceLocation[] names = this.iconHolder != null ? this.iconHolder.getSprites() : null;
         if (names != null) {
            TextureAtlasSprite[] sprites = {atlas.getSprite(names[0]), atlas.getSprite(names[1])};
            if (!isMissing(sprites[0]) && !isMissing(sprites[1])) {
               return sprites;
            }
         }

         return new TextureAtlasSprite[]{atlas.getSprite(VANILLA_FIRE[0]), atlas.getSprite(VANILLA_FIRE[1])};
      }

      private static boolean isMissing(TextureAtlasSprite sprite) {
         return sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation());
      }

      @Override
      protected void render(HeroRendererJS renderer, ModelBipedMultiLayer model, Entity entity, int pass, float scale, boolean hand) {
         EffectRenderState s = state();
         if (this.opacity < 0.6F) {
            s.depthMask = false;
         }

         this.pushTexture();
         TextureAtlasSprite[] l = this.getIcons();
         s.texture = TextureAtlas.LOCATION_BLOCKS;
         double d = Math.sin((entity.tickCount + FiskHeroes.proxy.getRenderTick()) * 3.0F) / 15.0;
         double vel = 0.0;
         if (this.speedScale > 0.0F) {
            double dx = entity.xo - entity.getX();
            double dy = entity.yo - entity.getY();
            double dz = entity.zo - entity.getZ();
            vel = Mth.clamp(Math.sqrt(dx * dx + dy * dy + dz * dz), 0.0, 8.0) * this.speedScale;
         }

         float mult = FiskMath.curve(this.progress);
         mult = (float)(mult * (vel * 2.0 + this.size.y));
         mult = (float)(mult - d / 3.0);
         d = (1.0 + d * this.flutter) * this.size.x * scale;
         s.alpha = this.opacity * Math.max(0.6F, 1.0F - (float)vel / 5.0F);
         float f5 = -((float)d);
         float scaleY = mult;
         this.renderAll(
            model,
            entity,
            pass,
            scale,
            hand,
            mirrored -> SHRenderHooks.renderFire(s.pose, s.buffers.getBuffer(s.renderType()), s.packedLight(), s.overlay, s.color(), l[0], l[1], f5, scaleY)
         );
         s.depthMask = true;
         s.setColor(1.0F, 1.0F, 1.0F, 1.0F);
         this.popTexture();
      }
   }
}
