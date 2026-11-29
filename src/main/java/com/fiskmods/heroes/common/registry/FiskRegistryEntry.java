package com.fiskmods.heroes.common.registry;

import com.google.common.reflect.TypeToken;
import net.minecraft.resources.ResourceLocation;

/** Entrada dos registros internos (heróis, poderes, modifiers, DataVars...). */
public class FiskRegistryEntry<T> {
    @SuppressWarnings("unchecked")
    public final FiskDelegate<T> delegate = new FiskDelegate<>((T) this, (Class<T>) getClass());
    private ResourceLocation registryName = null;
    private String registryNameString = null;
    @SuppressWarnings("serial")
    private final TypeToken<T> token = new TypeToken<T>(getClass()) {
    };

    @SuppressWarnings("unchecked")
    public final T setRegistryName(String name) {
        if (registryNameString != null && !registryNameString.equals(name)) {
            throw new IllegalStateException("Attempted to set registry name with existing registry name! New: " + name + " Old: " + registryNameString);
        }
        delegate.setName(name);
        registryNameString = name;
        // Port: no 1.7.10 qualquer texto servia de nome; na 1.21 o ResourceLocation recusa maiúsculas, e os nomes das
        // regras (ex.: "fiskheroes:cactus_recruitment.cooldownTime") precisam ficar iguais. O texto é a referência;
        // o ResourceLocation fica null quando o nome não é válido nele.
        registryName = ResourceLocation.tryParse(name);
        return (T) this;
    }

    public final T setRegistryName(ResourceLocation name) {
        return setRegistryName(name.toString());
    }

    public final T setRegistryName(String domain, String name) {
        return setRegistryName(domain + ":" + name);
    }

    public final ResourceLocation getRegistryName() {
        return registryName;
    }

    public final String getRegistryNameString() {
        return registryNameString;
    }

    public final String getDomain() {
        int i = registryNameString.indexOf(':');
        return i < 0 ? "minecraft" : registryNameString.substring(0, i);
    }

    @SuppressWarnings("unchecked")
    public final Class<T> getRegistryType() {
        return (Class<T>) token.getRawType();
    }

    @Override
    public String toString() {
        return delegate.name();
    }
}
