package com.fiskmods.heroes.common.hero;

import com.fiskmods.heroes.pack.HeroPack;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface HeroSupplier {
   String value();

   Class<? extends HeroPack> packClass() default HeroPack.class;
}
