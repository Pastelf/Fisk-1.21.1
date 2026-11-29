package com.fiskmods.heroes.common.registry;

import java.util.Objects;

/**
 * Referência por nome a uma entrada dos registros internos do mod.
 * No 1.7.10 implementava o {@code RegistryDelegate} do FML, que não existe mais; aqui é independente.
 */
public class FiskDelegate<T> {
    private T referant;
    private String name;
    private final Class<T> type;

    public FiskDelegate(T referant, Class<T> type) {
        this.referant = referant;
        this.type = type;
    }

    public T get() {
        return referant;
    }

    public String name() {
        return name;
    }

    public Class<T> type() {
        return type;
    }

    void changeReference(T newTarget) {
        this.referant = newTarget;
    }

    void setName(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof FiskDelegate<?> other && Objects.equals(other.name, name);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(name);
    }
}
