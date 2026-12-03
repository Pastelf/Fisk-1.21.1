package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.js.hero.CachedColor;
import com.fiskmods.heroes.mapper.Accessor;

/**
 * As cores dos feitiços do traje (Doutor Estranho...).
 * STUB(port): só os dados; quem os lê são os feitiços (Fase 6). O Effect (o formato antigo de renderer em JSON) não
 * foi portado, como nas outras propriedades.
 */
public class RenderPropSpellcasting extends HeroRenderProp {
   @Accessor.Desc("The generic spell color for this suit, used for things like UI elements.")
   public CachedColor colorGeneric = new CachedColor(true);
   @Accessor.Desc("The color to use for the earth crack spell when wearing this suit.")
   public CachedColor colorEarthCrack = new CachedColor(true);
   @Accessor.Desc("The color to use for the atmospheric spell when wearing this suit.")
   public CachedColor colorAtmosphere = new CachedColor(true);
   @Accessor.Desc("The color to use for the whip spell when wearing this suit.")
   public CachedColor colorWhip = new CachedColor(true);
}
