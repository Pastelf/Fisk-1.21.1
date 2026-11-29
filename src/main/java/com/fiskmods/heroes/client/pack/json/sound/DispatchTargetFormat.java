package com.fiskmods.heroes.client.pack.json.sound;

import com.fiskmods.heroes.common.equipment.Equipment;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.spell.Spell;
import io.netty.buffer.ByteBuf;
import java.util.function.Function;

public enum DispatchTargetFormat {
   // STUB(port): Hero ainda não é um IDispatchTarget (camada 5)
   SUIT(buf -> {
      throw new UnsupportedOperationException("Hero como alvo de som ainda não foi portado");
   }),
   MODIFIER(ModifierEntry::fromBytes),
   SPELL(Spell::fromBytes),
   EQUIPMENT(Equipment::fromBytes),
   INTEGRATED(buf -> {
      throw new IllegalArgumentException();
   }),
   // STUB(port): FiskTag fora do escopo; as constantes ficam para manter os ordinais
   WEAPON(buf -> {
      throw new UnsupportedOperationException("FiskTag fora do escopo do port");
   }),
   FISKTAG(buf -> {
      throw new UnsupportedOperationException("FiskTag fora do escopo do port");
   });

   private final Function<ByteBuf, IDispatchTarget> func;

   private DispatchTargetFormat(Function<ByteBuf, IDispatchTarget> f) {
      this.func = f;
   }

   public IDispatchTarget fromBytes(ByteBuf buf) {
      return this.func.apply(buf);
   }
}
