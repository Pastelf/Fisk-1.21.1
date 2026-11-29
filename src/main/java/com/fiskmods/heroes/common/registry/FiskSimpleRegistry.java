package com.fiskmods.heroes.common.registry;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.ImmutableSet;
import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Registro interno simples, recarregável junto com os heropacks.
 * No 1.7.10 estendia o {@code RegistrySimple} do vanilla; como ele não existe mais, o mapa é próprio.
 * Não é um registro do Minecraft (heróis e poderes mudam a cada reload de heropack).
 */
public class FiskSimpleRegistry<T extends FiskRegistryEntry<T>> implements Iterable<T> {
    protected final Map<String, Object> registryObjects = createUnderlyingMap();
    @SuppressWarnings("unchecked")
    protected final Map<Object, String> nameLookup = registryObjects instanceof BiMap<?, ?> bi ? ((BiMap<String, Object>) bi).inverse() : null;
    private final String defaultDomain;
    private final String defaultKey;
    private T defaultValue;

    public FiskSimpleRegistry(String domain, String key) {
        this.defaultDomain = domain;
        this.defaultKey = namespace(key);
    }

    protected Map<String, Object> createUnderlyingMap() {
        return HashBiMap.create();
    }

    public T getDefaultValue() {
        return defaultValue;
    }

    @SuppressWarnings("unchecked")
    public void registerAll(String domain, Class<?> c, Class<? super T> type) {
        for (Field field : c.getFields()) {
            if (type.isAssignableFrom(field.getType())) {
                try {
                    putObject(domain + ":" + field.getName().toLowerCase(Locale.ROOT), (T) field.get(null));
                } catch (Exception e) {
                    org.slf4j.LoggerFactory.getLogger(FiskSimpleRegistry.class).error("Falha ao registrar {}.{}", c.getSimpleName(), field.getName(), e);
                }
            }
        }
    }

    public void registerAll(Class<?> c, Class<? super T> type) {
        registerAll(defaultDomain, c, type);
    }

    public void putObject(String key, T value) {
        key = namespace(key);
        if (defaultKey != null && key.equals(defaultKey)) {
            defaultValue = value;
        }
        value.setRegistryName(key);
        registryObjects.put(key, value);
    }

    @SuppressWarnings("unchecked")
    public T getObject(String key) {
        return castDefault((T) registryObjects.get(namespace(key)));
    }

    public String getNameForObject(T value) {
        return nameLookup != null ? nameLookup.get(value) : value.delegate.name();
    }

    public boolean containsKey(String key) {
        return registryObjects.containsKey(namespace(key));
    }

    public boolean containsValue(T value) {
        return registryObjects.containsValue(value);
    }

    @SuppressWarnings("unchecked")
    @Override
    public Iterator<T> iterator() {
        return (Iterator<T>) (Iterator<?>) registryObjects.values().iterator();
    }

    protected String namespace(String key) {
        return key != null && key.indexOf(':') == -1 ? defaultDomain + ":" + key : key;
    }

    public Set<String> getKeys() {
        return registryObjects.keySet();
    }

    @SuppressWarnings("unchecked")
    public ImmutableSet<T> getValues() {
        return (ImmutableSet<T>) (ImmutableSet<?>) ImmutableSet.copyOf(registryObjects.values());
    }

    @SuppressWarnings("unchecked")
    public Set<String> getKeys(Predicate<T> p) {
        return registryObjects.entrySet().stream().filter(e -> p.test((T) e.getValue())).map(Entry::getKey).collect(Collectors.toSet());
    }

    public int size() {
        return registryObjects.size();
    }

    public T castDefault(T value) {
        return value == null ? getDefaultValue() : value;
    }
}
