package com.fiskmods.heroes.common.event;

import com.fiskmods.heroes.client.keybinds.KeyBindTranslator;
import com.fiskmods.heroes.client.keybinds.SHKeyBinds;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.interaction.InteractionType;
import com.fiskmods.heroes.util.SHClientUtils;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.lwjgl.glfw.GLFW;

/** Só do cliente; registrado no barramento do jogo pelo FiskHeroesClient. */
public enum ClientInputHandler {
   INSTANCE;

   private final Minecraft mc = Minecraft.getInstance();
   public static boolean blockKeyPresses;
   private Hero currentHero;
   private long systemTime;
   private boolean[] pressed;
   private int[] timePressed;

   public Hero getCurrentHero() {
      return this.currentHero;
   }

   /** Era KeyInputEvent; o InputEvent.Key da NeoForge também vem depois de as KeyMappings serem atualizadas. */
   @SubscribeEvent
   public void onKeyPress(InputEvent.Key event) {
      // Port: Keyboard.isKeyDown(61) era o F3 do LWJGL2.
      if (this.mc.screen == null && this.mc.player != null && !InputConstants.isKeyDown(this.mc.getWindow().getWindow(), GLFW.GLFW_KEY_F3)) {
         if (this.pressed == null) {
            this.pressed = new boolean[SHKeyBinds.KEY_MAPPINGS.length];
         }

         for (int i = 0; i < SHKeyBinds.KEY_MAPPINGS.length; i++) {
            if (SHKeyBinds.KEY_MAPPINGS[i].isDown() && !this.pressed[i]) {
               this.pressed[i] = true;
               InteractionType.KEY_PRESS.interact(this.mc.player, false);
               break;
            }
         }
      }
   }

   /**
    * Era onMouse(MouseEvent): a roda do mouse vai para o poder (por exemplo, o nível de velocidade do Flash com a tecla
    * de supervelocidade apertada) em vez de trocar o item da hotbar.
    * Port: o MouseEvent da 1.7.10 também trazia os botões, que o original repassava às KeyBindings antes de cancelar;
    * o MouseScrollingEvent da 1.21 é só a roda.
    */
   @SubscribeEvent
   public void onMouseScroll(InputEvent.MouseScrollingEvent event) {
      if (this.mc.screen == null && this.mc.player != null) {
         IntConsumer c = null;
         // STUB(port): itens com IScrollAction (Fase 6) vinham antes do herói.
         if (this.currentHero != null) {
            c = this.currentHero.onScrollWheel(this.mc.player);
         }
         // STUB(port): ClientEventHandlerFT.onScrollWheel (FiskTag) vinha depois.

         if (c != null) {
            long l = System.currentTimeMillis() - this.systemTime;
            // STUB(port): o limite escalava com TickrateHandler.clientTickrate (câmera lenta, camada 4); por enquanto 20.
            if ((float)l <= 200.0F * (20.0F / 20.0F)) {
               int i = (int)Math.signum(event.getScrollDeltaY());
               if (i != 0) {
                  c.accept(i);
               }
            }

            event.setCanceled(true);
         }
      }
   }

   // STUB(port): comportamento ainda não portado: onPlayerInteract (cliques viram InteractionType) depende de itens,
   // IDualItem e dos Interaction* de clique.

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent.Post event) {
      Player player = event.getEntity();
      if (player.level().isClientSide && player == this.mc.player) {
         HeroIteration iter = HeroTracker.iter(player);
         if (iter == null || !iter.hero.getFuncBoolean(player, "canAim", false)) {
            Vars.AIMING.set(player, false).sync();
         } else {
            // STUB(port): o ramo das armas do FiskTag (FTHelper.hasNewWeaponControls) fica de fora com o FiskTag.
            Vars.AIMING.set(player, iter.hero.isKeyPressed(player, "AIM")).sync();
         }
         // STUB(port): comportamento ainda não portado: fim do golpe de IDualItem (onSwingEnd).
      }
   }

   /** Port: no original era o começo do tick no ClientRenderHandler; guarda o movimento anterior de cada jogador. */
   @SubscribeEvent
   public void onClientTickPre(ClientTickEvent.Pre event) {
      if (this.mc.level != null) {
         for (Player player : this.mc.level.players()) {
            SHClientUtils.updatePrevMotion(player);
         }
      }
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent.Post event) {
      if (this.mc.screen == null && this.mc.player != null) {
         if (this.timePressed == null) {
            this.timePressed = new int[SHKeyBinds.KEY_MAPPINGS.length];
         }

         if (this.pressed == null) {
            this.pressed = new boolean[SHKeyBinds.KEY_MAPPINGS.length];
         }

         for (int i = 0; i < SHKeyBinds.KEY_MAPPINGS.length; i++) {
            if (!SHKeyBinds.KEY_MAPPINGS[i].isDown()) {
               if (this.timePressed[i] > 0) {
                  InteractionType.KEY_RELEASE.interact(this.mc.player, this.timePressed[i], i, false);
               }

               this.timePressed[i] = 0;
               this.pressed[i] = false;
            } else if (++this.timePressed[i] == 10) {
               InteractionType.KEY_HOLD.interact(this.mc.player, false);
            }
         }
      }

      if (this.mc.player == null) {
         blockKeyPresses = false;
         this.currentHero = null;
      } else {
         this.currentHero = HeroTracker.get(this.mc.player);
         blockKeyPresses = this.currentHero != null && StatusEffect.has(this.mc.player, StatEffect.TUTRIDIUM_POISON);
         // STUB(port): comportamento ainda não portado: EQUIPPED_TACHYON_DEVICE_SLOT, EQUIPPED_QUIVER_SLOT e
         // FLIGHT_ANIMATION (dependem de itens e do voo da Fase 4).
         // Port: no original o translate ficava no ClientEventHandler, também no fim do tick do cliente.
         KeyBindTranslator.translate(this.mc.player);
      }

      this.systemTime = System.currentTimeMillis();
      // STUB(port): comportamento ainda não portado: a fase START (golpe da mão secundária e alcance estendido).
   }
}
