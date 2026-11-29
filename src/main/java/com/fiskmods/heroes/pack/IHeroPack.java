package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.augment.AugmentSet;
import com.fiskmods.heroes.common.hero.power.Power;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/** STUB(port): sem os nós/receitas do fabricator e sem as armas/configurações do FiskTag por enquanto. */
public interface IHeroPack {
   Map<ResourceLocation, Hero> getHeroes();

   Map<ResourceLocation, AugmentSet> getAugments();

   Map<ResourceLocation, Power> getPowers();
}
