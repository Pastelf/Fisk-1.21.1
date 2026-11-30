package com.fiskmods.heroes.util;

import com.fiskmods.heroes.common.config.GriefRules;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Derreter blocos com os feixes de calor (visão de calor, projeção de energia, raio carregado...).
 * STUB(port): a camada de gelo (ICEL) e o gelo rachado (FROST) são blocos do mod (iceLayer, frostedIce) e entram com os
 * blocos, na Fase 6.
 */
public interface Griefing {
   int ICEL = 1;
   int FROST = 2;
   int ICE = 4;
   int SMELT = 8;
   int TEMP = 3;
   int ICES = 7;
   int ALL = 15;

   static void melt(Level level, BlockPos pos, int flags) {
      if (!level.isClientSide) {
         BlockState state = level.getBlockState(pos);
         if ((flags & ICE) != 0 && state.is(Blocks.ICE)) {
            // Port: o isHellWorld virou o ultraWarm do tipo de dimensão.
            if (level.dimensionType().ultraWarm()) {
               level.removeBlock(pos, false);
            } else {
               level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
            }
         } else if ((flags & SMELT) != 0) {
            BlockState result = SHHelper.getSmeltingResult(level, state);
            if (result != null) {
               level.setBlock(pos, result, 3);
            }
         }
      }
   }

   static void melt(Level level, BlockHitResult mop, GriefRules rule, int griefFlags, int flags) {
      melt(level, mop.getBlockPos(), rule.get() ? griefFlags : flags);
   }
}
