package com.engine.btree.storage;

import com.engine.btree.model.BTreeNode;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

public class PageSerializer {
    public static final int PAGE_SIZE = 4096; // Standard 4KB Page Size
    public static final int MAX_STRING_LEN = 32; // Fixed byte-width per value string

    /**
     * Packs a BTreeNode into a 4096-byte array.
     */
    public static byte[] serialize(BTreeNode node, int M) {
        ByteBuffer buffer = ByteBuffer.allocate(PAGE_SIZE);

        // 1. Header
        buffer.put((byte) (node.isLeaf ? 1 : 0));
        buffer.putInt(node.numKeys);
        buffer.putInt(node.pageId);

        // 2. Keys
        for (int i = 0; i < M - 1; i++) {
            buffer.putInt(node.keys[i]);
        }

        // 3. Values (fixed-size 32-byte slots)
        for (int i = 0; i < M - 1; i++) {
            byte[] strBytes = new byte[MAX_STRING_LEN];
            if (node.values[i] != null) {
                byte[] raw = node.values[i].getBytes(StandardCharsets.UTF_8);
                System.arraycopy(raw, 0, strBytes, 0, Math.min(raw.length, MAX_STRING_LEN));
            }
            buffer.put(strBytes);
        }

        // 4. Children Page IDs
        for (int i = 0; i < M; i++) {
            int childPageId = (node.children[i] != null) ? node.children[i].pageId : -1;
            buffer.putInt(childPageId);
        }

        return buffer.array();
    }

    /**
     * Unpacks a 4096-byte array back into a BTreeNode and extracts child page IDs.
     */
    public static DeserializedPage deserialize(byte[] data, int M) {
        ByteBuffer buffer = ByteBuffer.wrap(data);

        boolean isLeaf = buffer.get() == 1;
        int numKeys = buffer.getInt();
        int pageId = buffer.getInt();

        BTreeNode node = new BTreeNode(M, isLeaf);
        node.numKeys = numKeys;
        node.pageId = pageId;

        // Keys
        for (int i = 0; i < M - 1; i++) {
            node.keys[i] = buffer.getInt();
        }

        // Values
        for (int i = 0; i < M - 1; i++) {
            byte[] strBytes = new byte[MAX_STRING_LEN];
            buffer.get(strBytes);
            String str = new String(strBytes, StandardCharsets.UTF_8).trim();
            node.values[i] = str.isEmpty() ? null : str;
        }

        // Child Page IDs
        int[] childPageIds = new int[M];
        for (int i = 0; i < M; i++) {
            childPageIds[i] = buffer.getInt();
        }

        return new DeserializedPage(node, childPageIds);
    }

    public static class DeserializedPage {
        public final BTreeNode node;
        public final int[] childPageIds;

        public DeserializedPage(BTreeNode node, int[] childPageIds) {
            this.node = node;
            this.childPageIds = childPageIds;
        }
    }
}