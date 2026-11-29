package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.common.entity.attribute.IAttributeProfile;
import com.fiskmods.heroes.mapper.Accessor;

@Accessor
public class JSAttributeProfile {
   private final IAttributeProfile profile;

   private JSAttributeProfile(IAttributeProfile profile) {
      this.profile = profile;
   }

   public static JSAttributeProfile wrap(IAttributeProfile profile) {
      return new JSAttributeProfile(profile);
   }

   @Accessor.ParamNames({"key", "value", "operator"})
   public void addAttribute(String key, double value, int operator) {
      this.profile.addAttribute(key, value, operator);
   }

   public void inheritDefaults() {
      this.profile.inheritDefaults();
   }

   public void revokeAugments() {
      this.profile.revokeAugments();
   }
}
