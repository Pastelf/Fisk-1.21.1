package com.fiskmods.heroes.client.render.hero;

import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import java.io.IOException;
import javax.script.ScriptException;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Renderer de traje feito por um script de renderers/heroes/.
 * STUB(port): só textura, partes visíveis, ícones e o render() do script. O baú de 1º de abril (HeroEffectChest),
 * o pipeline de efeitos (postRenderBody/postRenderArm), as propriedades, o tick do cliente e as animações entram nas
 * próximas camadas da Fase 5.
 */
public class HeroRendererJS extends HeroRenderer {
   private final JSHeroRenderer js;
   private Exception caughtException;
   private long lastWarning;

   public HeroRendererJS(String domain, JSHeroRenderer js) {
      super(domain);
      this.js = js;
   }

   @Override
   public void loadTextures(ResourceProvider manager) throws IOException {
      this.js.load(manager);
   }

   @Override
   public ResourceLocation getResource(Entity entity, ItemStack stack, String key) {
      return this.js.getResources().getResource(entity, stack, key);
   }

   @Override
   public ResourceLocation getTexture(ItemStack stack, Entity entity, int slot) {
      return this.js.texture != null
         ? (this.defaultTex[slot][0] = this.js.getResources().getResource(entity, stack, this.js.texture.apply(JSEntity.wrap(entity), SlotType.values()[slot].name())))
         : null;
   }

   @Override
   public ResourceLocation getLightsTexture(Entity entity, int slot) {
      return this.js.lights != null
         ? (this.defaultTex[slot][1] = this.js.getResources().getResource(entity, slot, this.js.lights.apply(JSEntity.wrap(entity), SlotType.values()[slot].name())))
         : null;
   }

   @Override
   public String[] getItemIcons() {
      return this.js.itemIcons;
   }

   @Override
   public boolean showModel(BodyPart part, int slot) {
      return this.js.showModel[part.ordinal()][slot];
   }

   @Override
   public boolean fixHatLayer(Player player, int slot) {
      return this.js.fixHatLayer[slot];
   }

   /**
    * Chama o render() do script. Port: o slot vem como parâmetro (no original era o model.armorSlot do modelo
    * compartilhado). Se o script der erro, ele para de rodar e o erro aparece no chat a cada segundo (no original, a cada 20 ticks do onClientTick).
    */
   public void preRender(Entity entity, int slot, boolean hand) {
      if (this.caughtException != null) {
         long now = System.currentTimeMillis();
         if (now - this.lastWarning >= 1000L) {
            this.lastWarning = now;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
               mc.player.displayClientMessage(Component.literal("Exception caught while executing Hero Renderer:").withStyle(ChatFormatting.RED), false);
               mc.player.displayClientMessage(Component.literal(String.valueOf(this.caughtException.getLocalizedMessage())).withStyle(ChatFormatting.RED), false);
            }
         }
      } else {
         try {
            this.js.getScript().invoke("render", JSEntity.wrap(entity), SlotType.values()[slot].name(), hand);
         } catch (ScriptException | NoSuchMethodException e) {
            this.caughtException = e;
            e.printStackTrace();
         }
      }
   }

   /** Usado pelos testes. */
   public JSHeroRenderer getScript() {
      return this.js;
   }
}
