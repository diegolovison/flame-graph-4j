package com.github.diegolovison.tree;

import com.github.diegolovison.parser.FlameGraphData;

import java.util.ArrayList;
import java.util.List;

public class StackFrameNode {
    private final FlameGraphData data;
    private final List<StackFrameNode> children;
    private StackFrameNode parent;

    public StackFrameNode(FlameGraphData data) {
        this.data = data;
        this.children = new ArrayList<>();
    }

    public void addChild(StackFrameNode child) {
        this.children.add(child);
        child.parent = this;
    }

    public FlameGraphData getData() {
        return data;
    }

    public List<StackFrameNode> getChildren() {
        return children;
    }

    public StackFrameNode getParent() {
        return parent;
    }

    @Override
    public String toString() {
        return this.data.getTitle() + "(" + this.data.getWidth() + ")";
    }
}
