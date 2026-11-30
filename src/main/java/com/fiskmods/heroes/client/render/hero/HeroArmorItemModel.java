package com.fiskmods.heroes.client.render.hero;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.item.ModItems;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;

/**
 * Os ícones dos trajes no inventário: cada herói mostra o ícone que o renderer pede para a peça (setItemIcons, com
 * "%s" sendo o id da iteração), de textures/item/heroes/.
 * Port: no 1.7.10 o ItemHeroArmor registrava um IIcon por iteração (registerIcons, num atlas próprio, o
 * HeroTextureMap) e o getIconIndex escolhia pelo item. Na 1.21 o modelo de cada item é fixo, então cada ícone tem um
 * modelo de item (models/item/heroes/, "item/generated"), carregado à parte (RegisterAdditional), e o modelo das 4
 * peças troca para o do herói na hora de desenhar (ItemOverrides.resolve). Os ícones vão para o atlas de itens da
 * 1.21 (por isso a pasta virou item/, no singular). Sem ícone, fica o da armadura de ferro.
 * STUB(port): os ícones dos heropacks da pasta fiskheroes/ (precisam do resource pack próprio).
 */
public class HeroArmorItemModel extends BakedModelWrapper<BakedModel> {
   private static final String ICON_DIR = "item/heroes/";
   /** Os modelos dos ícones por nome (o_heroi_1), refeitos a cada reload de recursos. */
   private static final Map<String, BakedModel> ICONS = new HashMap<>();

   private final int slot;
   private final ItemOverrides overrides = new ItemOverrides() {
      @Override
      public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
         BakedModel icon = getIcon(stack, HeroArmorItemModel.this.slot);
         return icon != null ? icon : HeroArmorItemModel.this.originalModel.getOverrides().resolve(model, stack, level, entity, seed);
      }
   };

   public HeroArmorItemModel(BakedModel original, int slot) {
      super(original);
      this.slot = slot;
   }

   @Override
   public ItemOverrides getOverrides() {
      return this.overrides;
   }

   /** O nome do ícone que o renderer pede para a peça desta iteração, ou null. */
   public static String getIconName(HeroIteration iter, int slot) {
      String s = HeroRenderer.get(iter, null).getItemIcons()[slot];
      return s != null ? String.format(s, iter.getRegistryName().getPath()) : null;
   }

   private static BakedModel getIcon(ItemStack stack, int slot) {
      HeroIteration iter = HeroTracker.getHeroIterFromArmor(stack);
      String name = iter != null ? getIconName(iter, slot) : null;
      return name != null ? ICONS.get(name) : null;
   }

   private static ModelResourceLocation iconModel(String name) {
      return ModelResourceLocation.standalone(FiskHeroes.id(ICON_DIR + name));
   }

   /** Carrega o modelo de cada ícone que existe em models/item/heroes/. */
   public static void registerAdditional(ModelEvent.RegisterAdditional event) {
      Minecraft.getInstance()
         .getResourceManager()
         .listResources("models/" + ICON_DIR.substring(0, ICON_DIR.length() - 1), path -> path.getPath().endsWith(".json"))
         .keySet()
         .stream()
         .filter(path -> path.getNamespace().equals(FiskHeroes.MODID))
         .forEach(path -> event.register(iconModel(iconName(path))));
   }

   /** Guarda os ícones e põe o modelo que escolhe o ícone nas 4 peças de traje. */
   public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
      Map<ModelResourceLocation, BakedModel> models = event.getModels();
      ICONS.clear();
      for (Map.Entry<ModelResourceLocation, BakedModel> e : models.entrySet()) {
         ResourceLocation id = e.getKey().id();
         if (ModelResourceLocation.STANDALONE_VARIANT.equals(e.getKey().variant()) && id.getNamespace().equals(FiskHeroes.MODID) && id.getPath().startsWith(ICON_DIR)) {
            ICONS.put(id.getPath().substring(ICON_DIR.length()), e.getValue());
         }
      }

      for (var piece : ModItems.heroArmor) {
         ModelResourceLocation location = ModelResourceLocation.inventory(piece.getId());
         BakedModel original = models.get(location);
         if (original != null && piece.get() instanceof ItemHeroArmor item) {
            models.put(location, new HeroArmorItemModel(original, item.armorType));
         }
      }
   }

   /** models/item/heroes/o_heroi_1.json → o_heroi_1 */
   private static String iconName(ResourceLocation path) {
      String s = path.getPath().substring(("models/" + ICON_DIR).length());
      return s.substring(0, s.length() - ".json".length());
   }
}
