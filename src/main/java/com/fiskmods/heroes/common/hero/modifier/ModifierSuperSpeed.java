package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.util.FiskServerUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ModifierSuperSpeed extends Modifier {
   public static final String KEY = "SUPER_SPEED";
   public static boolean speedChanged;

   public ModifierSuperSpeed() {
      this.setIcon(new ModifierIcon(t -> Vars.SPEEDING.get(t), 1, 0));
   }

   @Override
   public IntConsumer onScrollWheel(Player player, Hero hero, ModifierEntry entry) {
      return Vars.SPEEDING.get(player) && hero.isKeyPressed(player, "SUPER_SPEED") ? i -> this.onScrollWheel(player, hero, entry, i) : null;
   }

   public void onScrollWheel(Player player, Hero hero, ModifierEntry entry, int scroll) {
      speedChanged = true;
      Vars.SPEED.set(player, (byte)Mth.clamp(Vars.SPEED.get(player) + scroll, 1, SpeedsterHelper.getMaxSpeedSetting(player))).sync();
   }

   @Override
   public boolean canTakeDamage(LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      if (entity instanceof Player
         && Vars.SPEEDING.get(entity)
         && this.isActive(entity)
         && Vars.SPEED.get(entity) > 1
         && Vars.MOVING.get(entity)
         && !(attacker instanceof Player)
         && FiskServerUtils.isMeleeDamage(source)
         && RAND.nextInt(3) != 0) {
         if (entity.invulnerableTime == 0) {
            entity.invulnerableTime = 5;
         }

         return false;
      } else {
         return true;
      }
   }

   @Override
   public boolean isActive(LivingEntity entity) {
      return Vars.SPEED.get(entity) > 0 && !StatusEffect.has(entity, StatEffect.SPEED_DAMPENER);
   }

   /**
    * O speedster "gruda" no chão ao descer degraus e rampas: se estava no chão e não bateu em nada na vertical, desce
    * até {@code SHHelper.getStepDownHeight} blocos até achar chão. Para em líquidos, para não afundar correndo na água.
    * Port: no 1.7.10 era um gancho do coremod em Entity.moveEntity, que mexia no boundingBox; aqui o MixinEntity chama
    * isto no fim de Entity.collide, com o movimento pedido e o resultado das colisões, e devolve o novo movimento.
    * O {@code field_70135_K} do original (sempre true para entidades comuns) não existe mais e o ramo dele saiu.
    */
   public static Vec3 moveEntityStepDown(Entity entity, Vec3 movement, Vec3 collided) {
      if (collided.y != movement.y || !(movement.y < 0.0) || !entity.onGround() || !(entity instanceof LivingEntity)) {
         return collided;
      }

      float height = SHHelper.getStepDownHeight(entity);
      if (height > 0.0F) {
         AABB box = entity.getBoundingBox().move(collided);
         double y = Shapes.collide(Direction.Axis.Y, box, getCollidingBoundingBoxes(entity, box.expandTowards(0.0, (double)(-height), 0.0)), (double)(-height));
         if (y > (double)(-height)) {
            return collided.add(0.0, y, 0.0);
         }
      }

      return collided;
   }

   private static List<VoxelShape> getCollidingBoundingBoxes(Entity entity, AABB aabb) {
      List<VoxelShape> list = new ArrayList<>();
      Level world = entity.level();
      int minX = Mth.floor(aabb.minX);
      int maxX = Mth.floor(aabb.maxX + 1.0);
      int minY = Mth.floor(aabb.minY);
      int maxY = Mth.floor(aabb.maxY + 1.0);
      int minZ = Mth.floor(aabb.minZ);
      int maxZ = Mth.floor(aabb.maxZ + 1.0);
      CollisionContext context = CollisionContext.of(entity);
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

      for (int x = minX; x < maxX; x++) {
         for (int z = minZ; z < maxZ; z++) {
            if (world.hasChunkAt(pos.set(x, 64, z))) {
               for (int y = maxY - 1; y >= minY; y--) {
                  pos.set(x, y, z);
                  BlockState state = world.getBlockState(pos);
                  // Port: era "block instanceof BlockLiquid"; na 1.21 o líquido também pode estar num bloco com água.
                  if (!state.getFluidState().isEmpty()) {
                     break;
                  }

                  VoxelShape shape = state.getCollisionShape(world, pos, context);
                  if (!shape.isEmpty()) {
                     list.add(shape.move((double)x, (double)y, (double)z));
                  }
               }
            }
         }
      }

      double d = 0.25;

      for (Entity entity1 : world.getEntities(entity, aabb.inflate(d))) {
         // Port: getBoundingBox()/getCollisionBox(entity) do 1.7.10 (barcos, carrinhos) viram canBeCollidedWith/canCollideWith.
         if ((entity1.canBeCollidedWith() || entity.canCollideWith(entity1)) && entity1.getBoundingBox().intersects(aabb)) {
            list.add(Shapes.create(entity1.getBoundingBox()));
         }
      }

      return list;
   }
}
