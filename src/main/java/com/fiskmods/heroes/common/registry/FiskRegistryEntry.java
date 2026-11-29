package com.fiskmods.heroes.common.registry;

import com.google.common.reflect.TypeToken;
import net.minecraft.resources.ResourceLocation;

/** Entrada dos registros internos (heróis, poderes, modifiers, DataVars...). */
public class FiskRegistryEntry<T> {
    @SuppressWarnings("unchecked")
    public final FiskDelegate<T> delegate = new FiskDelegate<>((T) this, (Class<T>) getClass());
    private ResourceLocation registryName = null;
    @SuppressWarnings("serial")
    private final TypeToken<T> token = new TypeToken<T>(getClass()) {
    };

    @SuppressWarnings("unchecked")
    public final T setRegistryName(String name) {
        if (getRegistryName() != null && !getRegistryName().toString().equals(name)) {
            throw new IllegalStateException("Attempted to set registry name with existing registry name! New: " + name + " Old: " + getRegistryName());
        }
        delegate.setName(name);
        registryName = ResourceLocation.parse(name);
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

    public final String getDomain() {
        return registryName.getNamespace();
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
