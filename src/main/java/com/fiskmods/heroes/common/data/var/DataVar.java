package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.data.ClassType;
import com.fiskmods.heroes.common.data.DataRegistry;
import com.fiskmods.heroes.common.data.IDataHolder;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.predicate.DataPredicate;
import com.fiskmods.heroes.common.quiver.Quiver;
import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.pack.accessor.JSCoords;
import com.fiskmods.heroes.pack.accessor.JSItem;
import com.fiskmods.heroes.pack.accessor.JSQuiver;
import com.fiskmods.heroes.util.function.TriConsumer;
import com.google.common.base.Objects;
import net.neoforged.fml.LogicalSide;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;

public class DataVar<T> extends FiskRegistryEntry<DataVar<?>> {
   public static final DataRegistry REGISTRY = new DataRegistry();
   private static final Map<Class, BiFunction> ACCESSORS = new HashMap<>();
   final DataVar.IDataFactory<T> defaultValue;
   private Predicate<Entity> canSetE;
   private DataPredicate canSetH;
   protected ClassType<T> typeClass;
   protected int permissions = -1;
   protected int save;
   protected int reset;
   protected TriConsumer<Entity, T, T> changeListener;

   public static DataVar getDataFromName(String key) {
      return REGISTRY.getObject(key);
   }

   public static String getNameForData(DataVar value) {
      return REGISTRY.getNameForObject(value);
   }

   public static Object getJSWrappedDataValue(String key, Entity entity, Function<DataVar, Object> func) {
      return HeroPackLoader.loaded().get(() -> getJSWrappedDataValueUnsafe(key, entity, func)).orElse(null); // port: o decompilador tinha posto um cast (T) inválido
   }

   private static Object getJSWrappedDataValueUnsafe(String key, Entity entity, Function<DataVar, Object> func) {
      DataVar data = REGISTRY.getObject(key);
      if (data == null) {
         if (!"fiskheroes:shooting".equals(key)) {
            if ("fiskheroes:shooting_timer".equals(key)) {
               return Math.max(((Number)func.apply(Vars.HEAT_VISION_TIMER)).floatValue(), ((Number)func.apply(Vars.ENERGY_PROJECTION_TIMER)).floatValue());
            } else if ("fiskheroes:glide_flying_timer".equals(key)) {
               return func.apply(Vars.GLIDING_TIMER);
            } else if ("fiskheroes:ticks_since_gliding".equals(key)) {
               return (short)32767;
            } else if ("fiskheroes:ticks_gliding".equals(key)) {
               return 0;
            } else {
               throw new IllegalArgumentException(String.format("Unknown data variable: '%s'", key));
            }
         } else {
            return Vars.HEAT_VISION.get(entity) || Vars.ENERGY_PROJECTION.get(entity) || Vars.SONIC_WAVES.get(entity);
         }
      } else {
         return data.wrapJS(func.apply(data), entity);
      }
   }

   public static Object getDefaultDataValue(String key) {
      return HeroPackLoader.loaded().get(() -> getDefaultDataValueUnsafe(key)).orElse(null); // port: idem, cast (T) do decompilador
   }

   private static Object getDefaultDataValueUnsafe(String key) {
      DataVar data = REGISTRY.getObject(key);
      if (data == null) {
         if ("fiskheroes:shooting".equals(key)) {
            return false;
         } else if ("fiskheroes:shooting_timer".equals(key)) {
            return 0;
         } else if ("fiskheroes:glide_flying_timer".equals(key)) {
            return 0.0F;
         } else if ("fiskheroes:ticks_since_gliding".equals(key)) {
            return (short)32767;
         } else if ("fiskheroes:ticks_gliding".equals(key)) {
            return 0;
         } else {
            throw new IllegalArgumentException(String.format("Unknown data variable: '%s'", key));
         }
      } else {
         return data.getDefault();
      }
   }

   protected DataVar(DataVar.IDataFactory<T> defaultVal) {
      this.defaultValue = defaultVal;
   }

   protected DataVar(T defaultVal) {
      this(() -> defaultVal);
   }

   protected DataVar() {
      this((T)null); // port: o decompilador deixou this(null), ambíguo entre os dois construtores
   }

   protected DataVar revokePerms(LogicalSide side) {
      this.permissions = this.permissions & ~(1 << side.ordinal());
      return this;
   }

   protected DataVar pred(Predicate<Entity> p) {
      this.canSetE = p;
      return this;
   }

   protected DataVar pred2(DataPredicate p) {
      this.canSetH = p;
      return this;
   }

   protected DataVar save(int flags) {
      this.save |= flags;
      return this;
   }

   protected DataVar reset(int flags) {
      this.reset |= flags;
      return this;
   }

   protected DataVar saveAll() {
      this.save |= 3;
      return this;
   }

   protected DataVar revokePerms() {
      this.revokePerms(LogicalSide.CLIENT);
      this.revokePerms(LogicalSide.SERVER);
      return this;
   }

   protected DataVar setListener(TriConsumer<Entity, T, T> listener) {
      this.changeListener = listener;
      return this;
   }

   protected boolean hasFlag(int flags, int flag) {
      return (flags & flag) == flag;
   }

   public boolean shouldSaveNBT() {
      return this.hasFlag(this.save, 1);
   }

   public boolean shouldSyncBytes() {
      return this.hasFlag(this.save, 2);
   }

   public boolean shouldResetOnDeath() {
      return this.hasFlag(this.reset, 1);
   }

   public boolean shouldResetWithoutSuit() {
      return this.hasFlag(this.reset, 2);
   }

   public boolean shouldResetWithoutPredicate() {
      return this.hasFlag(this.reset, 4);
   }

   public boolean hasPerms(LogicalSide side) {
      return this.hasFlag(this.permissions, 1 << side.ordinal());
   }

   public Predicate<Entity> isValue(T value) {
      return e -> Objects.equal(value, this.get(e));
   }

   public T getDefault() {
      return this.defaultValue.construct();
   }

   public ClassType<T> getTypeClass() {
      return this.typeClass;
   }

   public boolean ofType(Class clazz) {
      return clazz.isAssignableFrom(this.typeClass.getType());
   }

   public Object wrapJS(T value, Entity entity) {
      return ACCESSORS.getOrDefault(this.typeClass.getType(), (t, e) -> t).apply(value, entity);
   }

   protected boolean validUpdate(Entity entity, T value) {
      return this.ofType(ItemStack.class) ? !stacksEqual((ItemStack)this.get(entity), (ItemStack)value) : !Objects.equal(value, this.get(entity));
   }

   /** Port: o ItemStack nulo do 1.7.10 equivale ao ItemStack.EMPTY. */
   private static boolean stacksEqual(ItemStack a, ItemStack b) {
      return ItemStack.matches(a == null ? ItemStack.EMPTY : a, b == null ? ItemStack.EMPTY : b);
   }

   public boolean legalUpdate(Entity entity) {
      return (this.canSetE == null || this.canSetE.test(entity)) && (this.canSetH == null || this.canSetH.test(entity, HeroTracker.iter(entity)));
   }

   public boolean legalUpdate(Entity entity, HeroIteration iter) {
      return (this.canSetE == null || this.canSetE.test(entity)) && (this.canSetH == null || this.canSetH.test(entity, iter));
   }

   public T get(Entity entity) {
      DataContainer c = DataContainer.get(entity);
      return c != null ? c.get(this) : this.getDefault();
   }

   private DataVar.DataResult setWithBypass(Entity entity, T value) {
      if (this.validUpdate(entity, value)) {
         DataContainer c = DataContainer.get(entity);
         if (c != null) {
            T prev = c.get(this);
            c.put(this, value);
            if (this.changeListener != null) {
               this.changeListener.accept(entity, prev, value);
            }

            return c.syncer.sync(entity, this);
         }
      }

      return DataVar.DataResult.NO_RESULT;
   }

   private DataVar.DataResult reset(Entity entity) {
      return this.setWithBypass(entity, this.getDefault());
   }

   public DataVar.DataResult set(Entity entity, T value) {
      return this.legalUpdate(entity) ? this.setWithBypass(entity, value) : DataVar.DataResult.NO_RESULT;
   }

   // Port: os casts (T)(Object) fazem o boxing que o decompilador tinha omitido
   public DataVar.DataResult incr(Entity entity, T value) {
      if (value instanceof Byte) {
         Byte a = (Byte)this.get(entity);
         Byte b = (byte)Mth.clamp(a + (Byte)value, -128, 127);
         return Objects.equal(a, b) ? DataVar.DataResult.NO_RESULT : this.set(entity, (T)b);
      } else if (value instanceof Short) {
         Short a = (Short)this.get(entity);
         Short b = (short)Mth.clamp(a + (Short)value, -32768, 32767);
         return Objects.equal(a, b) ? DataVar.DataResult.NO_RESULT : this.set(entity, (T)b);
      } else if (value instanceof Integer) {
         return this.set(entity, (T)(Object)((Integer)this.get(entity) + (Integer)value));
      } else if (value instanceof Long) {
         return this.set(entity, (T)(Object)((Long)this.get(entity) + (Long)value));
      } else if (value instanceof Float) {
         return this.set(entity, (T)(Object)((Float)this.get(entity) + (Float)value));
      } else if (value instanceof Double) {
         return this.set(entity, (T)(Object)((Double)this.get(entity) + (Double)value));
      } else if (value instanceof String) {
         return this.set(entity, (T)String.valueOf((String)this.get(entity) + (String)value));
      } else {
         throw new RuntimeException("Cannot increment a non-numerical data type unless a String!");
      }
   }

   public DataVar.DataResult clamp(Entity entity, T min, T max) {
      if (min instanceof Byte) {
         return this.set(entity, (T)(Object)((byte)Mth.clamp((Byte)this.get(entity), (Byte)min, (Byte)max)));
      } else if (min instanceof Short) {
         return this.set(entity, (T)(Object)((short)Mth.clamp((Short)this.get(entity), (Short)min, (Short)max)));
      } else if (min instanceof Integer) {
         return this.set(entity, (T)(Object)Mth.clamp((Integer)this.get(entity), (Integer)min, (Integer)max));
      } else if (min instanceof Long) {
         long l = (Long)this.get(entity);
         return this.set(entity, (T)(Object)(l < (Long)min ? (Long)min : (l > (Long)max ? (Long)max : l)));
      } else if (min instanceof Float) {
         return this.set(entity, (T)(Object)Mth.clamp((Float)this.get(entity), (Float)min, (Float)max));
      } else if (min instanceof Double) {
         return this.set(entity, (T)(Object)Mth.clamp((Double)this.get(entity), (Double)min, (Double)max));
      } else {
         throw new RuntimeException("Cannot clamp a non-numerical data type!");
      }
   }

   public boolean sync(Entity entity) {
      DataContainer c = DataContainer.get(entity);
      return c != null && c.sync(entity, this);
   }

   public void update(Entity entity) {
   }

   public static void onUpdate(Entity entity) {
      HeroIteration iter = null;
      boolean flag = false;
      if (entity instanceof LivingEntity && (iter = HeroTracker.iter((LivingEntity)entity)) == null) {
         flag = true;
      }

      for (DataVar data : REGISTRY) {
         data.update(entity);
         if (data.shouldResetWithoutPredicate() && !data.legalUpdate(entity, iter) || flag && data.shouldResetWithoutSuit()) {
            data.reset(entity);
         }
      }
   }

   public static void onDeath(Entity entity) {
      for (DataVar data : REGISTRY) {
         if (data.shouldResetOnDeath()) {
            data.reset(entity);
         }
      }
   }

   public static void onRemoveSuit(Entity entity) {
      for (DataVar data : REGISTRY) {
         if (data.shouldResetWithoutSuit()) {
            data.reset(entity);
         }
      }
   }

   public static boolean isTracking(Entity entity) {
      return entity instanceof Player || entity instanceof IDataHolder;
   }

   protected void init(ClassType<T> type, ResourceLocation name) {
      this.typeClass = type;
      REGISTRY.putObject(name.toString(), this);
   }

   public boolean isRegistered() {
      return true;
   }

   @Override
   public String toString() {
      return getNameForData(this);
   }

   public static <T> void registerJSAccessor(Class<T> type, BiFunction<T, Entity, Object> accessor) {
      ACCESSORS.put(type, accessor);
   }

   public static <T> void registerJSAccessor(Class<T> type, Function<T, Object> accessor) {
      ACCESSORS.put(type, (t, e) -> accessor.apply((T)t));
   }

   public static void init() {
      registerJSAccessor(DimensionalCoords.class, JSCoords::wrap);
      registerJSAccessor(ItemStack.class, JSItem::wrap);
      registerJSAccessor(Quiver.class, JSQuiver::wrap);
      registerJSAccessor(Hero.class, Hero::getName);

      for (Field field : Vars.class.getFields()) {
         if (DataVar.class.isAssignableFrom(field.getType())) {
            try {
               ((DataVar)field.get(null))
                  .init(ClassType.construct(field.getGenericType()).getParam(), ResourceLocation.fromNamespaceAndPath("fiskheroes", field.getName().toLowerCase(Locale.ROOT)));
            } catch (Exception var5) {
               var5.printStackTrace();
            }
         }
      }
   }

   public interface DataResult {
      DataVar.DataResult NO_SYNC = () -> {
      };
      DataVar.DataResult NO_RESULT = new DataVar.DataResult() {
         @Override
         public void syncInternal() {
         }

         @Override
         public DataVar.DataResult syncIf(BooleanSupplier pred) {
            return this;
         }

         @Override
         public boolean success() {
            return false;
         }
      };

      void syncInternal();

      default DataVar.DataResult sync() {
         this.syncInternal();
         return this;
      }

      default DataVar.DataResult syncIf(BooleanSupplier pred) {
         if (pred.getAsBoolean()) {
            this.sync();
         }

         return this;
      }

      default boolean success() {
         return true;
      }
   }

   public interface IDataFactory<T> {
      T construct();

      default boolean canEqual() {
         return true;
      }

      static <T> DataVar.IDataFactory<T> create(final Supplier<T> construct, final boolean canEqual) {
         return new DataVar.IDataFactory<T>() {
            @Override
            public T construct() {
               return construct.get();
            }

            @Override
            public boolean canEqual() {
               return canEqual;
            }
         };
      }
   }
}
