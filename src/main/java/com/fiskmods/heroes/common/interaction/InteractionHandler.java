package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.key.*;

public class InteractionHandler {
   public static void register() {
      // STUB(port): interações de poder ainda não portadas (Fase 4): InteractionBatfish, InteractionRepulsor, InteractionFireball, InteractionIcicleShoot, InteractionEarthquake, InteractionGroundSmash, InteractionCactusSummon, InteractionSpikeBurst, InteractionEquipment, InteractionLightning, InteractionEnergyBolt, InteractionEnergyBlast, InteractionEnergyDischarge, InteractionWebSwing, InteractionColdBall.
      // Os ids mudam em relação ao original, mas só precisam bater entre cliente e servidor do mesmo build.
      Interaction.register(new KeyPressMaskOpen());
      Interaction.register(new KeyPressEquipWeapon());
      Interaction.register(new KeyReleaseToggleSpeed());
      Interaction.register(new KeyPressShapeShift());
      Interaction.register(new KeyPressShapeShiftReset());
      Interaction.register(new KeyReleaseEquipment());
      Interaction.register(new KeyPressMiniaturizeSuit());
      Interaction.register(new KeyPressSpikeRing());
      Interaction.register(new KeyPressSpodermen());
      Interaction.register(new KeyPressSentryMode());
      Interaction.register(new KeyPressShadowDome());
      Interaction.register(new KeyPressTeleport());
      Interaction.register(new KeyPressSpellMenu());
      Interaction.register(new KeyPressFunc());
      Interaction.register(new KeyPressTentacles());
      Interaction.register(new KeyPressTentacleGrab());
      Interaction.register(new KeyPressTentacleJab("TENTACLE_JAB", 0));
      Interaction.register(new KeyPressTentacleJab("TENTACLE_STRIKE", 8));
      Interaction.register(new KeyReleaseTentacleStrike());
      Interaction.register(new KeyPressWebZip());
      Interaction.register(new KeyPressReload());
      Interaction.register(new KeyPressToggleOptional(Modifier.SHIELD, "SHIELD", Vars.SHIELD));
      Interaction.register(new KeyPressToggleOptional(Modifier.BLADE, "BLADE", Vars.BLADE));
      Interaction.register(new KeyPressToggleOptional(Modifier.INVISIBILITY, "INVISIBILITY", Vars.INVISIBLE));
      Interaction.register(new KeyPressToggleHover());
      Interaction.register(new KeyPressToggleOptional(Modifier.CHARGED_PUNCH, "CHARGED_PUNCH", Vars.PUNCHMODE));
      Interaction.register(new KeyPressIntangibility());
      Interaction.register(new KeyPressShadowForm());
      Interaction.register(new KeyPressToggleOptional(Modifier.SLOW_MOTION, "SLOW_MOTION", Vars.SLOW_MOTION));
      Interaction.register(new KeyPressTransform());
      Interaction.register(new KeyPressToggleOptional(Modifier.WEB_SWINGING, "WEB_SWINGING", Vars.WEB_SWINGING));
      Interaction.register(new KeyPressChargedBeam());
      Interaction.register(new KeyPressToggleOptional(Modifier.ENERGY_MANIPULATION, "CHARGE_ENERGY", Vars.ENERGY_CHARGING));
      Interaction.register(new KeyPressToggleOptional(Modifier.ENERGY_PROJECTION, "ENERGY_PROJECTION", Vars.ENERGY_PROJECTION));
      Interaction.register(new KeyPressToggleOptional(Modifier.GRAVITY_MANIPULATION, "GRAVITY_MANIPULATION", Vars.GRAVITY_MANIP));
      Interaction.register(new KeyPressToggleOptional(Modifier.HEAT_VISION, "HEAT_VISION", Vars.HEAT_VISION));
      Interaction.register(new KeyPressToggleOptional(Modifier.SONIC_WAVES, "SONIC_WAVES", Vars.SONIC_WAVES));
      Interaction.register(new KeyPressToggleOptional(Modifier.CRYO_CHARGE, "CHARGE_ICE", Vars.CRYO_CHARGING));
   }
}
