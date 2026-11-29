package com.fiskmods.heroes.client.pack.json.sound;

public enum SoundTrigger {
   APPLY,
   BEAM_AMBIENT(true),
   BLOCK_START,
   BLOCK_STOP,
   BOOST,
   BOOST_STOP,
   CAST,
   CAST_FAIL,
   CATCH,
   CHARGE,
   CHARGED,
   CLOSE,
   DEFLECT,
   DISABLE,
   DISARM,
   DISMOUNT,
   DISSOLVE,
   DIVE,
   ENABLE,
   ENTER,
   EQUIP,
   EXIT,
   FORM,
   GRAB,
   GROW,
   GROW_STOP,
   HEAL,
   IMPACT,
   IMPACT_BLOCK,
   IMPACT_ENTITY,
   INFLICT,
   LEAP,
   MOUNT,
   MOVE,
   OPEN,
   RECOVER,
   RECRUIT,
   RELEASE,
   ROLL,
   SHOOT,
   SHOOT_STOP,
   SHRINK,
   SHRINK_STOP,
   SPRINT,
   START,
   STOP,
   SWING,
   SWITCH,
   TAKEOFF,
   TELEPORT,
   THROW,
   TIMEOUT,
   UNEQUIP,
   USE,
   WAVE,
   ANCHOR,
   UNANCHOR,
   JAB_START,
   JAB_IMPACT,
   GRAB_START,
   GRAB_IMPACT,
   STRIKE_START,
   STRIKE_CHARGED,
   STRIKE_IMPACT,
   MASK_OPEN,
   MASK_CLOSE,
   AIM_START,
   AIM_STOP,
   STEP,
   LAND,
   JUMP,
   PUNCH,
   HURT,
   WEAPON_EQUIP,
   WEAPON_UNEQUIP,
   SCOPE_START,
   SCOPE_STOP,
   RELOAD,
   MATCH_START,
   MATCH_END,
   MATCH_VICTORY,
   MATCH_DEFEAT,
   MATCH_DRAW,
   JOHN_WICK,
   POINT_ENTER,
   POINT_EXIT,
   POINT_CAPTURE,
   POINT_CONTEST,
   POINT_AMBIENT,
   SHIELD_AMBIENT;

   public static final SoundTrigger[] TOGGLE = new SoundTrigger[]{ENABLE, DISABLE};
   public static final SoundTrigger[] AIMING = new SoundTrigger[]{AIM_START, AIM_STOP};
   public static final SoundTrigger[] SHOOTS = new SoundTrigger[]{SHOOT, SHOOT_STOP};
   public static final SoundTrigger[] SHOOT_ONLY = new SoundTrigger[]{SHOOT, null};
   public static final SoundTrigger[] BOOSTS = new SoundTrigger[]{BOOST, BOOST_STOP};
   public static final SoundTrigger[] BLOCK = new SoundTrigger[]{BLOCK_START, BLOCK_STOP};
   public static final SoundTrigger[] BEAM_CHARGE = new SoundTrigger[]{CHARGE, SHOOT_STOP};
   public static final SoundTrigger[] GRABS = new SoundTrigger[]{GRAB, RELEASE};
   public final boolean isBeam;

   private SoundTrigger(boolean beam) {
      this.isBeam = beam;
   }

   private SoundTrigger() {
      this(false);
   }

   // STUB(port): data(IDispatchTarget) volta junto com o SoundDispatcher (sons dos heropacks)
}
