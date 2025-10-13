package com.github.diegolovison.parser;

import java.util.Objects;

public class FlameGraphData {

    private final long level;
    private final long left;
    private final long width;
    private final String color;
    private final String title;
    private final String details;

    public FlameGraphData(long level, long left, long width, String color, String title, String details) {
        this.level = level;
        this.left = left;
        this.width = width;
        this.color = color;
        this.title = title;
        this.details = Objects.requireNonNullElse(details, "");
    }

    public long getLevel() { return level; }
    public long getLeft() { return left; }
    public long getWidth() { return width; }
    public String getTitle() { return title; }
    public String getDetails() { return details; }

    @Override
    public String toString() {
        return String.format(
                "{ level: %d, left: %d, width: %d, color: '%s', title: '%s', details: '%s' }",
                level, left, width, color, title, details
        );
    }
}
