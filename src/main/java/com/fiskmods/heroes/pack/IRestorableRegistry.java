package com.fiskmods.heroes.pack;

public interface IRestorableRegistry {
   void inject(ReloadContainer var1);

   void reset();

   void restore();
}
