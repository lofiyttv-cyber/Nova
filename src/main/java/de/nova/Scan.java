package de.nova;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Chunk-Reihenfolge: immer die nächsten zuerst */
public final class Scan {
    private static List<int[]> offsets = new ArrayList<>();
    private static int radius = -1;

    public static List<int[]> offsets(int r) {
        if (r != radius) {
            radius = r;
            offsets = new ArrayList<>();
            for (int x = -r; x <= r; x++)
                for (int z = -r; z <= r; z++) offsets.add(new int[]{x, z});
            offsets.sort(Comparator.comparingInt(o -> o[0] * o[0] + o[1] * o[1]));
        }
        return offsets;
    }
}
