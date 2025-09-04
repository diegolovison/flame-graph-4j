package com.github.diegolovison.parser;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FlameGraphGenerator {

    private static final int[][] PALETTE = {
            {0xb2e1b2, 20, 20, 20}, {0x50e150, 30, 30, 30}, {0x50cccc, 30, 30, 30},
            {0xe15a5a, 30, 40, 40}, {0xc8c83c, 30, 30, 10}, {0xe17d00, 30, 30, 0},
            {0xcce880, 20, 20, 20},
    };

    private final String[] CPOOL;
    private int level0;
    private int left0;
    private int width0;
    private final List<List<FlameGraphData>> levels;
    private final Random random = new Random();

    public FlameGraphGenerator(String[] cpool) {
        this.CPOOL = cpool;
        this.levels = new ArrayList<>();
    }

    private String getColor(int[] p) {
        double v = random.nextDouble();
        int colorVariant = ((int)(p[1] * v) << 16) | ((int)(p[2] * v) << 8) | ((int)(p[3] * v));
        return String.format("#%06x", p[0] + colorVariant);
    }

    public void f(int key, int level, int left, int width, Boolean inln, String c1, Integer integer) {
        this.level0 = level;
        this.left0 += left;
        if (width != 0) {
            this.width0 = width;
        }
        StringBuilder detailsBuilder = new StringBuilder();
        if (integer != null) detailsBuilder.append(", int=").append(integer);
        if (c1 != null) detailsBuilder.append(", c1='").append(c1).append("'");
        if (inln != null) detailsBuilder.append(", inln=").append(inln);

        String details = detailsBuilder.length() > 0 ? detailsBuilder.substring(2) : "";
        String title = CPOOL[(key >>> 3)];
        levels().add(new FlameGraphData(this.level0, this.left0, this.width0, getColor(PALETTE[key & 7]), title, details));
    }

    private List<FlameGraphData> levels() {
        if (this.level0 == this.levels.size()) {
            int new_capacity = this.levels.size() * 2;
            if (new_capacity == 0) {
                new_capacity = 1;
            }
            for (int i = 0; i < new_capacity; i++) {
                this.levels.add(new ArrayList<>());
            }
        }
        return this.levels.get(this.level0);
    }

    public void u(int key, int width, Boolean inln, String c1, Integer integer) {
        f(key, this.level0 + 1, 0, width, inln, c1, integer);
    }

    public void n(int key, int width, Boolean inln, String c1, Integer integer) {
        f(key, this.level0, this.width0, width, inln, c1, integer);
    }

    public List<List<FlameGraphData>> getLevels() {
        return levels;
    }
}
