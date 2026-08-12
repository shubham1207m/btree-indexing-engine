package com.engine.btree.storage;

import com.engine.btree.model.BTreeNode;
import com.engine.btree.tree.BTree;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.HashMap;
import java.util.Map;

public class DiskManager {
    private final String dbFilePath;
    private int nextPageId = 0;

    public DiskManager(String dbFilePath) {
        this.dbFilePath = dbFilePath;
    }

    /**
     * Traverses in-memory B-Tree, assigns Page IDs, and writes 4KB pages to binary file.
     */
    public int saveTree(BTree tree, int M) throws IOException {
        File file = new File(dbFilePath);
        if (file.exists()) {
            file.delete();
        }

        nextPageId = 0;
        assignPageIds(tree.getRoot());

        try (RandomAccessFile fileStore = new RandomAccessFile(dbFilePath, "rw")) {
            writeNodeRecursive(tree.getRoot(), fileStore, M);
        }

        return tree.getRoot().pageId; // Root Page ID
    }

    private void assignPageIds(BTreeNode node) {
        if (node == null) return;
        node.pageId = nextPageId++;
        if (!node.isLeaf) {
            for (int i = 0; i <= node.numKeys; i++) {
                if (node.children[i] != null) {
                    assignPageIds(node.children[i]);
                }
            }
        }
    }

    private void writeNodeRecursive(BTreeNode node, RandomAccessFile fileStore, int M) throws IOException {
        if (node == null) return;

        byte[] pageData = PageSerializer.serialize(node, M);
        long offset = (long) node.pageId * PageSerializer.PAGE_SIZE;
        fileStore.seek(offset);
        fileStore.write(pageData);

        if (!node.isLeaf) {
            for (int i = 0; i <= node.numKeys; i++) {
                if (node.children[i] != null) {
                    writeNodeRecursive(node.children[i], fileStore, M);
                }
            }
        }
    }

    /**
     * Reads database binary file from disk and reconstructs B-Tree in RAM.
     */
    public BTree loadTree(int rootPageId, int M) throws IOException {
        Map<Integer, PageSerializer.DeserializedPage> pageMap = new HashMap<>();

        try (RandomAccessFile fileStore = new RandomAccessFile(dbFilePath, "r")) {
            long totalPages = fileStore.length() / PageSerializer.PAGE_SIZE;
            byte[] buffer = new byte[PageSerializer.PAGE_SIZE];

            for (int id = 0; id < totalPages; id++) {
                fileStore.seek((long) id * PageSerializer.PAGE_SIZE);
                fileStore.readFully(buffer);
                PageSerializer.DeserializedPage deserialized = PageSerializer.deserialize(buffer, M);
                pageMap.put(deserialized.node.pageId, deserialized);
            }
        }

        // Re-link child pointers from page IDs
        for (PageSerializer.DeserializedPage dp : pageMap.values()) {
            if (!dp.node.isLeaf) {
                for (int i = 0; i < M; i++) {
                    int childId = dp.childPageIds[i];
                    if (childId != -1 && pageMap.containsKey(childId)) {
                        dp.node.children[i] = pageMap.get(childId).node;
                    }
                }
            }
        }

        BTree restoredTree = new BTree(M);
        restoredTree.setRootForTesting(pageMap.get(rootPageId).node);
        return restoredTree;
    }
}