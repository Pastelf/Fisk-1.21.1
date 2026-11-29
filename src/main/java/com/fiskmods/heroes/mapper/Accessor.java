package com.fiskmods.heroes.mapper;

import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Accessor {
   String ACCESSORS = "JS Accessors";
   String EFFECTS = "JS Hero Renderer Effects";
   String PROPERTIES = "JS Hero Renderer Properties";
   String RESOURCES = "JS Renderer Resources";

   String value() default "JS Accessors";

   @Target({ElementType.METHOD, ElementType.FIELD})
   @Retention(RetentionPolicy.RUNTIME)
   public @interface Desc {
      String PHASE_EVAL = "\n\nCan only be invoked in global scope.";
      String PHASE_INIT = "\n\nCan only be invoked during the init() phase.";

      String value();
   }

   @Target({ElementType.METHOD, ElementType.FIELD})
   @Retention(RetentionPolicy.RUNTIME)
   public @interface ForceInclude {
   }

   @Target({ElementType.TYPE})
   @Retention(RetentionPolicy.RUNTIME)
   public @interface HasDefaultValue {
   }

   @Target({ElementType.METHOD, ElementType.FIELD})
   @Retention(RetentionPolicy.RUNTIME)
   public @interface Hide {
   }

   @Target({ElementType.METHOD})
   @Retention(RetentionPolicy.RUNTIME)
   public @interface ParamDescs {
      String[] value();
   }

   @Target({ElementType.METHOD})
   @Retention(RetentionPolicy.RUNTIME)
   public @interface ParamNames {
      String[] value();
   }

   @Repeatable(Accessor.ParamTypes.class)
   @Target({ElementType.METHOD})
   @Retention(RetentionPolicy.RUNTIME)
   public @interface ParamType {
      int index() default 0;

      String value();
   }

   @Target({ElementType.METHOD})
   @Retention(RetentionPolicy.RUNTIME)
   public @interface ParamTypes {
      Accessor.ParamType[] value();
   }
}
