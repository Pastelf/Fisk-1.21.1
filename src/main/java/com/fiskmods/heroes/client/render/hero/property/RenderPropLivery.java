package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.mapper.Accessor;

/** A pintura que o traje dá a uma arma. STUB(port): só os dados; quem os lê é o LiveryRenderer das armas (Fase 6). */
public class RenderPropLivery extends HeroRenderProp {
   public final MultiTexture texture = MultiTexture.empty();
   @Accessor.Desc("The weapon type to which the livery should apply.")
   public String weaponType;
}
