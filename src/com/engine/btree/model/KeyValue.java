package com.engine.btree.model;

public class KeyValue {
    public final int key;
    public final String value;

    public KeyValue(int key, String value) {
        this.key = key;
        this.value = value;
    }

    @Override
    public String toString() {
        return "{" + key + ": '" + value + "'}";
    }
}