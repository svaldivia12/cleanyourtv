package com.gathin.tvhome;

/** show_stats' storage figure from the /data volume. */
final class StorageInfo {
    private StorageInfo() {}

    /**
     * Storage usage as {used, total} in GB from the volume's free and total bytes, e.g. "4.9 / 8.0 GB".
     * Used over total so the line reads as a load against a known whole, like the memory figure. Free is
     * held between 0 and the total, so a figure the volume reports out of range never makes used negative
     * or larger than the whole. Null when the volume reports no total, and the line leaves Storage out.
     */
    static double[] usedOfTotalGb(long freeBytes, long totalBytes) {
        if (totalBytes <= 0) return null;
        long free = Math.max(0, Math.min(freeBytes, totalBytes));
        return new double[]{gb(totalBytes - free), gb(totalBytes)};
    }

    private static double gb(long bytes) {
        return bytes / (1024.0 * 1024 * 1024);
    }
}
