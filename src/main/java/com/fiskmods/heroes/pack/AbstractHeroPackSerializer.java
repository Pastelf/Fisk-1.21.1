package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.common.hero.augment.AugmentSet;
import com.fiskmods.heroes.common.hero.power.Power;
import com.fiskmods.heroes.pack.js.ExternalFileMap;

/**
 * Lista dos loaders de objetos dos heropacks, na ordem em que rodam.
 * STUB(port): a serialização dos packs para mandar ao cliente (sync com o servidor) fica pra depois;
 * por enquanto só a tabela LOADERS e o gancho putData.
 */
public abstract class AbstractHeroPackSerializer {
   static final IHeroPackObjectLoader[] LOADERS = new IHeroPackObjectLoader[9];

   abstract void putData(byte index, Object key, Object value);

   static {
      // 0: heropack.json; 5 e 6: nós e receitas do fabricator; 7 e 8: FiskTag (STUB(port))
      LOADERS[1] = new HeroPackExtLoader("Hero External", "heroes", (byte)1, ExternalFileMap::heroes);
      LOADERS[2] = new HeroPackHeroLoader();
      LOADERS[3] = new HeroPackObjectLoader<>(AugmentSet.class, new AugmentSet.Adapter(), "Augment Set", "augments", (byte)3, IHeroPack::getAugments);
      LOADERS[4] = new HeroPackObjectLoader<>(Power.class, new Power.Adapter(), "Power", "powers", (byte)4, IHeroPack::getPowers);
   }
}
