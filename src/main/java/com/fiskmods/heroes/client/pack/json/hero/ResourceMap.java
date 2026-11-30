package com.fiskmods.heroes.client.pack.json.hero;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * As texturas de um renderer, por nome (as do loadTextures).
 * STUB(port): as texturas compostas (.tx.json, ResourceVarTx) ainda não são lidas; uma entrada dessas fica sem
 * textura (o traje usa o modelo do vanilla) até elas entrarem. O SHResourceHandler.listen (recarregar as texturas
 * quando o arquivo muda) também fica para depois.
 */
public class ResourceMap {
   private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   private final String textureDir;
   private Map<String, IResourceVar> resources = new HashMap<>();

   public ResourceMap(String textureDir) {
      this.textureDir = textureDir;
   }

   public ResourceMap copy() {
      ResourceMap map = new ResourceMap(this.textureDir);
      map.resources.putAll(this.resources);
      return map;
   }

   public ResourceLocation getResource(Entity entity, ItemStack stack, String key) {
      return key != null && this.resources.containsKey(key) ? this.resources.get(key).get(entity, stack) : null;
   }

   /** Port: era getEquipmentInSlot(4 - slot). */
   public ResourceLocation getResource(Entity entity, int slot, String key) {
      ItemStack stack = ItemStack.EMPTY;
      if (entity instanceof LivingEntity living) {
         stack = living.getItemBySlot(SLOTS[slot]);
      }

      return this.getResource(entity, stack, key);
   }

   public Set<String> getResourceKeys() {
      return this.resources.keySet();
   }

   public void put(String key, IResourceVar value) {
      this.resources.put(key, value);
   }

   public void inherit(ResourceMap parent) {
      Map<String, IResourceVar> map = this.resources;
      this.resources = new HashMap<>(parent.resources);
      this.resources.putAll(map);
   }

   /** Port: tira as texturas compostas (.tx.json), que ainda não são lidas. As outras carregam sozinhas na 1.21. */
   public void load() {
      this.resources.values().removeIf(t -> t instanceof ResourceVar var && var.path.endsWith(".tx.json"));
   }
}
