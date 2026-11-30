package com.fiskmods.heroes.client.pack.json.shape;

import com.fiskmods.heroes.util.function.QuadConsumer;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import java.util.function.BiConsumer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;

/** Um formato dos dados das formas: como ler cada forma e como transformá-la em segmentos (início, fim, tamanho, semente). */
public interface IShapeFormat {
   float[] read(JsonReader in) throws IOException;

   /**
    * Port: no original cada formato desenhava as linhas direto em GL_LINE_STRIP (só o HeroEffectSpell, do formato antigo
    * em JSON que nenhum herói do mod usa, chamava). As contas eram as mesmas do renderLines com escala 1, então aqui
    * fica isso, entregando cada segmento a quem desenha.
    */
   default void render(JsonShape shape, Entity entity, float mult, float ticks, BiConsumer<Vec3, Vec3> line) {
      this.renderLines(shape, entity, 1.0F, mult, ticks, (src, dst, size, seed) -> line.accept(src, dst));
   }

   default void renderLines(JsonShape shape, Entity entity, float scale, float mult, float ticks, QuadConsumer<Vec3, Vec3, Vector2f, Long> func) {
   }
}
