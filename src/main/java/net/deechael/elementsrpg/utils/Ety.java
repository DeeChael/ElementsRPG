package net.deechael.elementsrpg.utils;

import java.util.AbstractMap;
import java.util.Map;

public final class Ety {

    public static <K, V> Map.Entry<K, V> of(final K key, final V value) {
        return new AbstractMap.SimpleImmutableEntry<>(key, value);
    }

    private Ety() {
    }

}
