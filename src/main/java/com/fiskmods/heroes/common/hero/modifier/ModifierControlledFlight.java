package com.fiskmods.heroes.common.hero.modifier;


public class ModifierControlledFlight extends Modifier {
   private final ToggleInputJump toggle = new ToggleInputJump();
   private final ToggleInput toggleRollR = new ToggleInput(t -> t.strafe() < 0.0F);
   private final ToggleInput toggleRollL = new ToggleInput(t -> t.strafe() > 0.0F);

   // STUB(port): comportamento ainda não portado: onUpdate, roll, shouldDisable, moveEntityWithHeading, handleHovering, handleBoost
}
