import re, sys, os
IMPORTS = {
 'net.minecraft.entity.Entity': 'net.minecraft.world.entity.Entity',
 'net.minecraft.entity.EntityLivingBase': 'net.minecraft.world.entity.LivingEntity',
 'net.minecraft.entity.player.EntityPlayer': 'net.minecraft.world.entity.player.Player',
 'net.minecraft.entity.player.EntityPlayerMP': 'net.minecraft.server.level.ServerPlayer',
 'net.minecraft.item.ItemStack': 'net.minecraft.world.item.ItemStack',
 'net.minecraft.item.Item': 'net.minecraft.world.item.Item',
 'net.minecraft.nbt.NBTTagCompound': 'net.minecraft.nbt.CompoundTag',
 'net.minecraft.nbt.NBTBase': 'net.minecraft.nbt.Tag',
 'net.minecraft.nbt.NBTTagList': 'net.minecraft.nbt.ListTag',
 'net.minecraft.nbt.NBTTagString': 'net.minecraft.nbt.StringTag',
 'net.minecraft.util.ResourceLocation': 'net.minecraft.resources.ResourceLocation',
 'net.minecraft.util.MathHelper': 'net.minecraft.util.Mth',
 'net.minecraft.util.StatCollector': 'net.minecraft.locale.Language',
 'net.minecraft.util.DamageSource': 'net.minecraft.world.damagesource.DamageSource',
 'net.minecraft.util.Vec3': 'net.minecraft.world.phys.Vec3',
 'net.minecraft.util.AxisAlignedBB': 'net.minecraft.world.phys.AABB',
 'net.minecraft.world.World': 'net.minecraft.world.level.Level',
 'cpw.mods.fml.relauncher.Side': 'net.neoforged.fml.LogicalSide',
 'cpw.mods.fml.common.gameevent.TickEvent.Phase': 'com.fiskmods.heroes.util.Phase',
}
CODE = [
 (r'\bEntityLivingBase\b', 'LivingEntity'),
 (r'\bEntityPlayerMP\b', 'ServerPlayer'),
 (r'\bEntityPlayer\b', 'Player'),
 (r'\bNBTTagCompound\b', 'CompoundTag'),
 (r'\bNBTTagList\b', 'ListTag'),
 (r'\bNBTTagString\b', 'StringTag'),
 (r'\bNBTBase\b', 'Tag'),
 (r'\bMathHelper\.clamp_(int|float|double)\b', 'Mth.clamp'),
 (r'\bMathHelper\b', 'Mth'),
 (r'\bAxisAlignedBB\b', 'AABB'),
 (r'\bWorld\b', 'Level'),
 (r'\.worldObj\.isRemote\b', '.level().isClientSide'),
 (r'\bworldObj\.isRemote\b', 'level().isClientSide'),
 (r'\.worldObj\b', '.level()'),
 (r'\bisEntityAlive\b', 'isAlive'),
 (r'\.setByte\(', '.putByte('), (r'\.setBoolean\(', '.putBoolean('), (r'\.setInteger\(', '.putInt('),
 (r'\.setString\(', '.putString('), (r'\.setFloat\(', '.putFloat('), (r'\.setDouble\(', '.putDouble('),
 (r'\.setShort\(', '.putShort('), (r'\.setLong\(', '.putLong('), (r'\.setTag\(', '.put('),
 (r'\.getInteger\(', '.getInt('), (r'\.getTagList\(', '.getList('), (r'\.tagCount\(\)', '.size()'),
 (r'\.appendTag\(', '.add('), (r'\.getCompoundTagAt\(', '.getCompound('), (r'\.hasKey\(', '.contains('),
 (r'\.getCompoundTag\(', '.getCompound('), (r'\.getKeySet\(\)', '.getAllKeys()'), (r'\.hasNoTags\(\)', '.isEmpty()'),
 (r'\.getTag\(', '.get('), (r'\.getStringTagAt\(', '.getString('),
 (r'new ResourceLocation\(', 'ResourceLocation.fromNamespaceAndPath('),
 (r'\.getResourceDomain\(\)', '.getNamespace()'), (r'\.getResourcePath\(\)', '.getPath()'),
 (r'\.getEntityId\(\)', '.getId()'), (r'\.getEntityByID\(', '.getEntity('), (r'\.setDead\(\)', '.discard()'),
 (r'\bSide\.CLIENT\b', 'LogicalSide.CLIENT'), (r'\bSide\.SERVER\b', 'LogicalSide.SERVER'), (r'\(Side side\)', '(LogicalSide side)'),
 (r'\.ticksExisted\b', '.tickCount'), (r'\.getHeldItem\(\)', '.getMainHandItem()'),
 (r'\.isSneaking\(\)', '.isShiftKeyDown()'), (r'\.onGround\b(?!\()', '.onGround()'),
 (r'\bStatCollector\.translateToLocal\(', 'Language.getInstance().getOrDefault('),
 (r'\bStatCollector\.canTranslate\(', 'Language.getInstance().has('),
]
def port(src):
    def imp(m):
        name = m.group(1)
        return 'import ' + IMPORTS.get(name, name) + ';'
    src = re.sub(r'^import ([\w.]+);', imp, src, flags=re.M)
    for a, b in CODE:
        src = re.sub(a, b, src)
    return src
if __name__ == '__main__':
    src = open(sys.argv[1], encoding='utf-8').read()
    out = port(src)
    os.makedirs(os.path.dirname(sys.argv[2]), exist_ok=True)
    open(sys.argv[2], 'w', encoding='utf-8').write(out)
