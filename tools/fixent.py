"""Troca acessos de campo da Entity 1.7.10 pelos métodos da 1.21 (só leituras óbvias). Uso: fixent.py arquivos..."""
import re, sys
R = [
 (r'(\w+(?:\.\w+)*?)\.posX - \1\.prevPosX', r'\1.getX() - \1.xo'),
 (r'(\w+(?:\.\w+)*?)\.posY - \1\.prevPosY', r'\1.getY() - \1.yo'),
 (r'(\w+(?:\.\w+)*?)\.posZ - \1\.prevPosZ', r'\1.getZ() - \1.zo'),
 (r'\.prevPosX\b(?!\s*\()', '.xo'), (r'\.prevPosY\b(?!\s*\()', '.yo'), (r'\.prevPosZ\b(?!\s*\()', '.zo'),
 (r'\.posX\b(?!\s*=[^=])(?!\s*\()', '.getX()'), (r'\.posY\b(?!\s*=[^=])(?!\s*\()', '.getY()'), (r'\.posZ\b(?!\s*=[^=])(?!\s*\()', '.getZ()'),
 (r'\.motionX\b(?!\s*[-+*/]?=[^=])(?!\s*\()', '.getDeltaMovement().x'),
 (r'\.motionY\b(?!\s*[-+*/]?=[^=])(?!\s*\()', '.getDeltaMovement().y'),
 (r'\.motionZ\b(?!\s*[-+*/]?=[^=])(?!\s*\()', '.getDeltaMovement().z'),
 (r'\.prevRotationYawHead\b(?!\s*\()', '.yHeadRotO'), (r'\.rotationYawHead\b(?!\s*=[^=])(?!\s*\()', '.getYHeadRot()'),
 (r'\.prevRotationYaw\b(?!\s*\()', '.yRotO'), (r'\.prevRotationPitch\b(?!\s*\()', '.xRotO'),
 (r'\.rotationYaw\b(?!\s*=[^=])(?!\s*\()', '.getYRot()'), (r'\.rotationPitch\b(?!\s*=[^=])(?!\s*\()', '.getXRot()'),
 (r'\.prevRenderYawOffset\b(?!\s*\()', '.yBodyRotO'), (r'\.renderYawOffset\b(?!\s*\()', '.yBodyRot'),
 (r'\.prevSwingProgress\b(?!\s*\()', '.oAttackAnim'), (r'\.swingProgress\b(?!\s*\()', '.attackAnim'),
 (r'\.isSwingInProgress\b(?!\s*\()', '.swinging'),
 (r'\.boundingBox\b(?!\s*\()', '.getBoundingBox()'),
 (r'\.getAir\(\)', '.getAirSupply()'), (r'\.isBurning\(\)', '.isOnFire()'),
 (r'\.isEntityInvulnerable\(\)', '.isInvulnerable()'), (r'\.isWet\(\)', '.isInWaterRainOrBubble()'),
 (r'\.getCommandSenderName\(\)', '.getName().getString()'), (r'\.getUniqueID\(\)', '.getUUID()'),
 (r'\.isChild\(\)', '.isBaby()'), (r'\.isEntityAlive\(\)', '.isAlive()'),
 (r'\.getEyeHeight\(\)', '.getEyeHeight()'), (r'\.isSneaking\(\)', '.isShiftKeyDown()'),
 (r'\.isOnLadder\(\)', '.onClimbable()'), (r'\.ridingEntity\b(?!\s*\()', '.getVehicle()'),
 (r'\.riddenByEntity\b(?!\s*\()', '.getFirstPassenger()'), (r'\.hurtResistantTime\b(?!\s*\()', '.invulnerableTime'),
 (r'\.getAge\(\)', '.getAge()'), (r'\.fallDistance\b(?!\s*\()', '.fallDistance'),
 (r'\.isAirBorne\b(?!\s*\()', '.hasImpulse'), (r'\.dimension\b(?!\s*\()', '.level().dimension()'),
 (r'\.canEntityBeSeen\(', '.hasLineOfSight('), (r'\.getTotalArmorValue\(\)', '.getArmorValue()'),
 (r'\.getAbsorptionAmount\(\)', '.getAbsorptionAmount()'), (r'\.getHeldItem\(\)', '.getMainHandItem()'),
 (r'\.capabilities\.isFlying\b', '.getAbilities().flying'), (r'\.capabilities\.isCreativeMode\b', '.getAbilities().instabuild'),
 (r'\.getFoodStats\(\)', '.getFoodData()'), (r'\.getRNG\(\)', '.getRandom()'),
 (r'\.getEntityId\(\)', '.getId()'), (r'Mth\.floor_double\(', 'Mth.floor('), (r'Mth\.clamp_int\(', 'Mth.clamp('), (r'Mth\.clamp_float\(', 'Mth.clamp('), (r'\.worldObj\b(?!\s*\()', '.level()'),
 (r'FMLCommonHandler\.instance\(\)\.getSide\(\)\.isClient\(\)', 'FMLEnvironment.dist.isClient()'),
 (r'ClientRenderHandler\.renderTick\b', 'FiskHeroes.proxy.getRenderTick()'),
 (r'\s*@SideOnly\(LogicalSide\.CLIENT\)\n', '\n'), (r'\s*@SideOnly\(Side\.CLIENT\)\n', '\n'),
]
for p in sys.argv[1:]:
    s = open(p).read(); o = s
    for a, b in R: s = re.sub(a, b, s)
    s = s.replace('import cpw.mods.fml.relauncher.SideOnly;\n', '').replace('import cpw.mods.fml.relauncher.Side;\n', '')
    s = s.replace('import cpw.mods.fml.common.FMLCommonHandler;\n', 'import net.neoforged.fml.loading.FMLEnvironment;\n')
    s = s.replace('import com.fiskmods.heroes.common.event.ClientRenderHandler;\n', 'import com.fiskmods.heroes.FiskHeroes;\n' if 'import com.fiskmods.heroes.FiskHeroes;' not in s else '')
    if s != o: open(p, 'w').write(s)
