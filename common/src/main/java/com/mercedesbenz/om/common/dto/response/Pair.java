package com.mercedesbenz.om.common.dto.response;

import java.util.Map.Entry;

public record Pair<K, V>(K key, V value) {

    public Pair(K key, V value) {
        this.key = key;
        this.value = value;
    }

    public Pair(Entry<K, V> entry) {
        this(entry.getKey(), entry.getValue());
    }
}
