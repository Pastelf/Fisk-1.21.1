package com.fiskmods.heroes.client.pack.js.hero;

import java.util.HashMap;
import java.util.Map;
import org.openjdk.nashorn.api.scripting.AbstractJSObject;

/**
 * STUB(port): objeto neutro devolvido por createResource, createEffect e bindProperty enquanto os recursos (modelos,
 * formas, partículas, rastros, eventos de animação...; as animações já são AnimationHolder), os efeitos (HeroEffectJS)
 * e as propriedades (HeroRenderProp) dos renderers não são portados (Fase 5). Aceita qualquer chamada e qualquer atribuição, para que o init() e o render()
 * dos 130 scripts de renderer rodem sem erro: chamar um método devolve o próprio objeto (as chamadas encadeadas do
 * tipo {@code .setData(...).priority = -10} continuam valendo) e os campos atribuídos ficam guardados.
 * Cada tipo deixa de passar por aqui conforme for portado.
 */
public class StubResource extends AbstractJSObject {
   public final String kind;
   public final String key;
   private final Map<String, Object> members = new HashMap<>();

   public StubResource(String kind, String key) {
      this.kind = kind;
      this.key = key;
   }

   @Override
   public Object getMember(String name) {
      return this.members.containsKey(name) ? this.members.get(name) : this;
   }

   @Override
   public boolean hasMember(String name) {
      return true;
   }

   @Override
   public void setMember(String name, Object value) {
      this.members.put(name, value);
   }

   @Override
   public void removeMember(String name) {
      this.members.remove(name);
   }

   @Override
   public boolean isFunction() {
      return true;
   }

   @Override
   public Object call(Object thiz, Object... args) {
      return this;
   }

   /** Em contas (por exemplo {@code physics.getFlare(entity) * (1 - f)}) vale 0. */
   @Override
   public double toNumber() {
      return 0.0;
   }

   @Override
   public Object getDefaultValue(Class<?> hint) {
      return hint == String.class ? this.toString() : (Object)0.0;
   }

   @Override
   public String getClassName() {
      return "StubResource";
   }

   @Override
   public String toString() {
      return "StubResource[" + this.kind + " " + this.key + "]";
   }
}
