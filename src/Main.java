package com.engine.btree;

import com.engine.btree.model.KeyValue;
import com.engine.btree.storage.DiskManager;
import com.engine.btree.tree.BTree;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        System.out.println("=== DAY 9: B-Tree Engine (Phase 4 Page Serialization & File Persistence) ===");

        int orderM = 4;
        String dbPath = "btree_index.db";
        BTree originalTree = new BTree(orderM);

        System.out.println("\n--- 1. Building In-Memory B-Tree ---");
        int[] keys = {10, 20, 30, 40, 50, 60, 70, 80, 90, 100};
        for (int k : keys) {
            originalTree.insert(k, "UserRecord-" + k);
        }
        System.out.println("Inserted " + keys.length + " records into original tree.");

        System.out.println("\n--- 2. Serializing & Writing 4KB Pages to Disk File ('" + dbPath + "') ---");
        DiskManager diskManager = new DiskManager(dbPath);
        int rootPageId = diskManager.saveTree(originalTree, orderM);

        File file = new File(dbPath);
        System.out.printf("Tree saved successfully! Binary File Size: %d bytes (%d pages)\n",
                file.length(), file.length() / 4096);

        System.out.println("\n--- 3. Deserializing & Reconstructing B-Tree from Binary File ---");
        BTree restoredTree = diskManager.loadTree(rootPageId, orderM);
        System.out.println("Tree successfully loaded back into memory from disk.");

        System.out.println("\n--- 4. Verifying Point Searches on Restored Tree ---");
        testSearch(restoredTree, 30);
        testSearch(restoredTree, 70);
        testSearch(restoredTree, 99); // Non-existent

        System.out.println("\n--- 5. Verifying Range Query [25 to 85] on Restored Tree ---");
        List<KeyValue> rangeResult = restoredTree.rangeSearch(25, 85);
        for (KeyValue kv : rangeResult) {
            System.out.println("Restored Range Item: " + kv);
        }

        // Cleanup
        if (file.exists()) {
            file.deleteOnExit();
        }
    }

    private static void testSearch(BTree tree, int key) {
        KeyValue res = tree.search(key);
        if (res != null) {
            System.out.println("RESTORED LOOKUP: Found key " + key + " -> Value: " + res.value);
        } else {
            System.out.println("RESTORED LOOKUP: Key " + key + " NOT FOUND");
        }
    }
}