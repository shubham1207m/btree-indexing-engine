package com.engine.btree.model;

public class BTreeNode {
    public final int M;              // Branching factor / Order of tree
    public boolean isLeaf;           // True if leaf node
    public int numKeys;              // Current count of keys
    public int pageId = -1;          // Disk Page ID (-1 if not yet assigned)
    public int[] keys;               // Array of keys
    public String[] values;          // Array of values
    public BTreeNode[] children;     // Array of child node references

    public BTreeNode(int M, boolean isLeaf) {
        this.M = M;
        this.isLeaf = isLeaf;
        this.numKeys = 0;
        this.keys = new int[M - 1];
        this.values = new String[M - 1];
        this.children = new BTreeNode[M];
    }

    public int findKeyIndex(int key) {
        int idx = 0;
        while (idx < numKeys && keys[idx] < key) {
            idx++;
        }
        return idx;
    }
}