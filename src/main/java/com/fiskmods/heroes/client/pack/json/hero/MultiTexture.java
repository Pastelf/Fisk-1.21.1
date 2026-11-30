package com.fiskmods.heroes.client.pack.json.hero;

import com.fiskmods.heroes.client.render.hero.HeroRenderer;

/**
 * Uma textura de efeito com a versão normal e a de brilho (passadas BASE e GLOW).
 * STUB(port): o read(JsonReader) era do formato antigo de renderer em JSON (JsonHeroRenderer), que nenhum herói do mod usa.
 */
public class MultiTexture {
   private String baseTexture;
   private String glowTexture;
   private boolean isModified;

   private MultiTexture(String base, String glow) {
      this.baseTexture = base;
      this.glowTexture = glow;
      this.isModified = true;
   }

   private MultiTexture() {
   }

   private MultiTexture(MultiTexture texture) {
      this.baseTexture = texture.baseTexture;
      this.glowTexture = texture.glowTexture;
      this.isModified = texture.isModified;
   }

   public void set(String base, String glow) {
      this.baseTexture = base;
      this.glowTexture = glow;
      this.isModified = true;
   }

   public void set(String base) {
      this.set(base, null);
   }

   public void set(MultiTexture texture) {
      this.set(texture.baseTexture, texture.glowTexture);
      this.isModified = texture.isModified;
   }

   public String get(int pass) {
      return pass == HeroRenderer.Pass.GLOW ? this.glowTexture : this.baseTexture;
   }

   public boolean hasTexture(int pass) {
      if (pass == HeroRenderer.Pass.OVERLAY) {
         pass = HeroRenderer.Pass.BASE;
      }

      return HeroRenderer.Pass.isTexturePass(pass) && this.get(pass) != null;
   }

   public boolean isModified() {
      return this.isModified;
   }

   public static MultiTexture empty() {
      return new MultiTexture();
   }

   public static MultiTexture undefined() {
      return new MultiTexture("missingno", null);
   }

   public static MultiTexture copy(MultiTexture texture) {
      return new MultiTexture(texture);
   }
}
