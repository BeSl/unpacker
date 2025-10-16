package com.yourcompany.v8unpack.util;

import com.yourcompany.v8unpack.model.BlockHeader;
import com.yourcompany.v8unpack.model.FileHeader;

public final class V8BlockReader {

    private V8BlockReader() {}

    public static byte[] readBlockData(byte[] fileBytes, int blockHeaderOffset) {
        if (blockHeaderOffset < 0 || blockHeaderOffset + BlockHeader.getSize() > fileBytes.length) return new byte[0];

        int dataSize = httoi(fileBytes, blockHeaderOffset + 2); // after EOL 0D,0A
        byte[] out = new byte[Math.max(0, dataSize)];
        if (dataSize <= 0) return out;

        int readInBytes = 0;
        int headerOffset = blockHeaderOffset;
        while (readInBytes < dataSize && headerOffset >= 0 && headerOffset + BlockHeader.getSize() <= fileBytes.length) {
            // quick header sanity
            if (!isValidHeader(fileBytes, headerOffset)) break;

            int pageSize = httoi(fileBytes, headerOffset + 2 + 8 + 1); // after data_size_hex and space1
            int nextPageAddr = httoi(fileBytes, headerOffset + 2 + 8 + 1 + 8 + 1); // after page_size_hex and space2

            int bytesToRead = Math.min(pageSize, dataSize - readInBytes);
            int dataStart = headerOffset + BlockHeader.getSize();
            int dataEnd = Math.min(fileBytes.length, dataStart + bytesToRead);
            if (dataStart < 0 || dataStart > fileBytes.length || dataStart > dataEnd) break;
            if (dataEnd > dataStart) {
                System.arraycopy(fileBytes, dataStart, out, readInBytes, dataEnd - dataStart);
                readInBytes += (dataEnd - dataStart);
            }

            if (nextPageAddr != FileHeader.FF_SIGNATURE) {
                headerOffset = nextPageAddr;
            } else {
                break;
            }
        }
        return out;
    }

    private static boolean isValidHeader(byte[] data, int off) {
        if (off + BlockHeader.getSize() > data.length) return false;
        return data[off] == (byte) BlockHeader.EOL_0D &&
               data[off + 1] == (byte) BlockHeader.EOL_0A &&
               data[off + 2 + 8] == (byte) BlockHeader.SPACE &&
               data[off + 2 + 8 + 1 + 8] == (byte) BlockHeader.SPACE &&
               data[off + 2 + 8 + 1 + 8 + 1 + 8] == (byte) BlockHeader.SPACE &&
               data[off + BlockHeader.getSize() - 2] == (byte) BlockHeader.EOL2_0D &&
               data[off + BlockHeader.getSize() - 1] == (byte) BlockHeader.EOL2_0A;
    }

    private static int httoi(byte[] data, int off) {
        int val = 0;
        for (int i = 0; i < 8; i++) {
            int idx = off + i;
            if (idx >= data.length) break;
            int c = Character.toLowerCase((char) data[idx]);
            int d;
            if (c >= '0' && c <= '9') d = c - '0';
            else if (c >= 'a' && c <= 'f') d = 10 + (c - 'a');
            else break;
            val = (val << 4) | d;
        }
        return val;
    }
}


