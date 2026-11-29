package com.fiskmods.heroes.common.registry;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Registro interno com IDs numéricos (usados para sincronizar pela rede). */
public class FiskRegistryNumerical<T extends FiskRegistryEntry<T>> extends FiskSimpleRegistry<T> {
    /** Substitui o ObjectIntIdentityMap do 1.7.10. */
    protected final Map<T, Integer> idByObject = new IdentityHashMap<>();
    protected final List<T> objectById = new ArrayList<>();
    protected int nextId = -1;

    public FiskRegistryNumerical(String domain, String key) {
        super(domain, key);
    }

    @Override
    public void putObject(String key, T value) {
        if (containsKey(key)) {
            addObject(getIDForObject(value), key, value);
        } else {
            addObject(++nextId, key, value);
        }
    }

    public void addObject(int id, String key, T value) {
        idByObject.put(value, id);
        while (objectById.size() <= id) {
            objectById.add(null);
        }
        objectById.set(id, value);
        super.putObject(key, value);
    }

    public int getIDForObject(T value) {
        Integer id = idByObject.get(value);
        return id == null ? -1 : id;
    }

    public T getObjectById(int id) {
        return castDefault(id >= 0 && id < objectById.size() ? objectById.get(id) : null);
    }

    public boolean containsId(int id) {
        return id >= 0 && id < objectById.size() && objectById.get(id) != null;
    }

    @Override
    public Iterator<T> iterator() {
        return objectById.stream().filter(Objects::nonNull).iterator();
    }

    public T lookup(String key) {
        if (containsKey(key)) {
            return getObject(key);
        }
        try {
            int id = Integer.parseInt(key);
            if (containsId(id)) {
                return getObjectById(id);
            }
        } catch (NumberFormatException ignored) {
        }
        return null;
    }
}
