package com.github.diegolovison.parser;

import java.util.Objects;

public class FlameGraphData {

    private final int level;
    private final int left;
    private final int width;
    private final String color;
    private final String title;
    private final String details;

    public FlameGraphData(int level, int left, int width, String color, String title, String details) {
        this.level = level;
        this.left = left;
        this.width = width;
        this.color = color;
        this.title = title;
        this.details = Objects.requireNonNullElse(details, "");
    }

    public int getLevel() { return level; }
    public int getLeft() { return left; }
    public int getWidth() { return width; }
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
