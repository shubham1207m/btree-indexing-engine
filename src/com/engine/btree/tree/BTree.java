package com.engine.btree.tree;

import com.engine.btree.model.BTreeNode;
import com.engine.btree.model.KeyValue;

import java.util.ArrayList;
import java.util.List;

public class BTree {
    private BTreeNode root;
    private final int M; // B-Tree Order

    public BTree(int M) {
        if (M < 3) {
            throw new IllegalArgumentException("B-Tree Order M must be at least 3.");
        }
        this.M = M;
        this.root = new BTreeNode(M, true);
    }

    public BTreeNode getRoot() {
        return root;
    }

    /**
     * Exact Point Lookup - O(log_M N)
     */
    public KeyValue search(int key) {
        return searchRecursive(this.root, key);
    }

    private KeyValue searchRecursive(BTreeNode node, int key) {
        int i = node.findKeyIndex(key);

        if (i < node.numKeys && node.keys[i] == key) {
            return new KeyValue(node.keys[i], node.values[i]);
        }

        if (node.isLeaf) {
            return null;
        }

        return searchRecursive(node.children[i], key);
    }

    /**
     * Range Query Engine - O(log_M N + K)
     * Returns all KeyValue pairs where minKey <= key <= maxKey in sorted order.
     */
    public List<KeyValue> rangeSearch(int minKey, int maxKey) {
        List<KeyValue> result = new ArrayList<>();
        if (minKey > maxKey) {
            return result;
        }
        rangeSearchRecursive(this.root, minKey, maxKey, result);
        return result;
    }

    private void rangeSearchRecursive(BTreeNode node, int minKey, int maxKey, List<KeyValue> result) {
        int i = 0;

        // Skip keys strictly smaller than minKey
        while (i < node.numKeys && node.keys[i] < minKey) {
            i++;
        }

        // Descend into child prior to current key (keys inside children[i] might be >= minKey)
        if (!node.isLeaf) {
            rangeSearchRecursive(node.children[i], minKey, maxKey, result);
        }

        // Collect matching keys and traverse corresponding right subtrees
        while (i < node.numKeys && node.keys[i] <= maxKey) {
            result.add(new KeyValue(node.keys[i], node.values[i]));
            i++;

            if (!node.isLeaf) {
                rangeSearchRecursive(node.children[i], minKey, maxKey, result);
            }
        }
    }

    /**
     * Public Insertion Entry Point - O(log_M N)
     */
    public void insert(int key, String value) {
        BTreeNode r = this.root;

        if (r.numKeys == M - 1) {
            BTreeNode newRoot = new BTreeNode(M, false);
            this.root = newRoot;
            newRoot.children[0] = r;
            splitChild(newRoot, 0, r);
            insertNonFull(newRoot, key, value);
        } else {
            insertNonFull(r, key, value);
        }
    }

    private void insertNonFull(BTreeNode node, int key, String value) {
        int i = node.numKeys - 1;

        if (node.isLeaf) {
            while (i >= 0 && node.keys[i] > key) {
                node.keys[i + 1] = node.keys[i];
                node.values[i + 1] = node.values[i];
                i--;
            }
            node.keys[i + 1] = key;
            node.values[i + 1] = value;
            node.numKeys++;
        } else {
            while (i >= 0 && node.keys[i] > key) {
                i--;
            }
            i++;

            if (node.children[i].numKeys == M - 1) {
                splitChild(node, i, node.children[i]);
                if (key > node.keys[i]) {
                    i++;
                }
            }
            insertNonFull(node.children[i], key, value);
        }
    }

    private void splitChild(BTreeNode parent, int i, BTreeNode y) {
        int mid = (M - 1) / 2;

        BTreeNode z = new BTreeNode(M, y.isLeaf);
        z.numKeys = (M - 1) - mid - 1;

        for (int j = 0; j < z.numKeys; j++) {
            z.keys[j] = y.keys[mid + 1 + j];
            z.values[j] = y.values[mid + 1 + j];
            y.keys[mid + 1 + j] = 0;
            y.values[mid + 1 + j] = null;
        }

        if (!y.isLeaf) {
            for (int j = 0; j <= z.numKeys; j++) {
                z.children[j] = y.children[mid + 1 + j];
                y.children[mid + 1 + j] = null;
            }
        }

        y.numKeys = mid;

        for (int j = parent.numKeys; j >= i + 1; j--) {
            parent.children[j + 1] = parent.children[j];
        }
        parent.children[i + 1] = z;

        for (int j = parent.numKeys - 1; j >= i; j--) {
            parent.keys[j + 1] = parent.keys[j];
            parent.values[j + 1] = parent.values[j];
        }

        parent.keys[i] = y.keys[mid];
        parent.values[i] = y.values[mid];
        parent.numKeys++;

        y.keys[mid] = 0;
        y.values[mid] = null;
    }

    public void setRootForTesting(BTreeNode root) {
        this.root = root;
    }
}