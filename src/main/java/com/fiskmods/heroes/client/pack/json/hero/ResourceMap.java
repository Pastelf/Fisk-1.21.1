package com.fiskmods.heroes.client.pack.json.hero;

import com.fiskmods.heroes.client.pack.json.JsonObjectReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * As texturas de um renderer, por nome (as do loadTextures), com as compostas (.tx.json, ResourceVarTx).
 * STUB(port): o SHResourceHandler.listen (recarregar as texturas quando o arquivo muda) fica para depois.
 */
public class ResourceMap {
   private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   private final String textureDir;
   private final JsonObjectReader<ResourceVarTx> reader;
   private Map<String, IResourceVar> resources = new HashMap<>();

   public ResourceMap(String textureDir) {
      this.textureDir = textureDir;
      this.reader = ResourceVarTx.getReader(textureDir);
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

   public IResourceVar getResourceVar(String key) {
      return this.resources.get(key);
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

   /**
    * Lê as texturas compostas (.tx.json) e registra as geradas.
    * Port: as texturas simples carregam sozinhas na 1.21 (era o load(TextureManager) de cada uma).
    */
   public void load(ResourceProvider manager) throws IOException {
      for (Map.Entry<String, IResourceVar> e : this.resources.entrySet()) {
         if (e.getValue() instanceof ResourceVar var && var.path.endsWith(".tx.json")) {
            ResourceLocation location = ResourceLocation.parse(var.path.substring(0, var.path.length() - 5));
            e.setValue(this.reader.read(manager, location));
         }
      }

      this.resources.values().removeIf(t -> t == null); // Port: uma composta sem "texture" quebrava o original
      for (IResourceVar resource : this.resources.values()) {
         if (resource instanceof ResourceVarTx tx) {
            tx.load(manager);
         }
      }
   }
}
