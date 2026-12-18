package com.gathin.tvhome;

import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class StorageInfoTest {
    private static final long GB = 1024L * 1024 * 1024;

    @Test public void usedIsTheTotalMinusTheFreeFigure() {
        double[] storage = StorageInfo.usedOfTotalGb(3L * GB, 8L * GB);
        assertArrayEquals(new double[]{5.0, 8.0}, storage, 0.001);
    }

    @Test public void aFullDiskStillShowsTheWholeAsBothFigures() {
        // The old line hid a full volume, because free was 0 and formatting returned "".
        assertArrayEquals(new double[]{8.0, 8.0}, StorageInfo.usedOfTotalGb(0, 8L * GB), 0.001);
    }

    @Test public void freeBeyondTheTotalLeavesNothingUsed() {
        assertArrayEquals(new double[]{0.0, 8.0}, StorageInfo.usedOfTotalGb(9L * GB, 8L * GB), 0.001);
    }

    @Test public void negativeFreeIsTreatedAsNone() {
        assertArrayEquals(new double[]{8.0, 8.0}, StorageInfo.usedOfTotalGb(-1, 8L * GB), 0.001);
    }

    @Test public void aVolumeWithoutATotalLeavesTheLineOut() {
        assertNull(StorageInfo.usedOfTotalGb(GB, 0));
        assertNull(StorageInfo.usedOfTotalGb(GB, -1));
    }

    @Test public void aFractionalGigabyteKeepsOneDecimalOfRoom() {
        double[] storage = StorageInfo.usedOfTotalGb(GB / 10, GB * 3 / 2);
        assertEquals(1.4, storage[0], 0.001);
        assertEquals(1.5, storage[1], 0.001);
    }
}
