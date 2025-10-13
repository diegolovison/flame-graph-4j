package com.github.diegolovison.tree;

import com.github.diegolovison.parser.FlameGraphData;

import java.util.*;

public class FlameGraphStackTreeBuilder {

    public List<StackFrameNode> buildTree(List<List<FlameGraphData>> levels) {
        if (levels == null || levels.isEmpty()) {
            return Collections.emptyList();
        }

        List<StackFrameNode> roots = new ArrayList<>();
        Map<FlameGraphData, StackFrameNode> frameDataToNodeMap = new HashMap<>();

        // Process level 0 to find all root nodes
        List<FlameGraphData> levelZeroFrames = levels.get(0);
        if(levelZeroFrames != null){
            for (FlameGraphData frameData : levelZeroFrames) {
                StackFrameNode rootNode = new StackFrameNode(frameData);
                roots.add(rootNode);
                frameDataToNodeMap.put(frameData, rootNode);
            }
        }

        // Process subsequent levels to build the tree
        for (int level = 1; level < levels.size(); level++) {
            List<FlameGraphData> currentLevelFrames = levels.get(level);
            List<FlameGraphData> parentLevelFrames = levels.get(level - 1);

            if (currentLevelFrames.isEmpty()) continue;

            for (FlameGraphData childFrameData : currentLevelFrames) {
                FlameGraphData parentFrameData = findParent(childFrameData, parentLevelFrames);
                if (parentFrameData != null) {
                    StackFrameNode parentNode = frameDataToNodeMap.get(parentFrameData);
                    if (parentNode != null) {
                        StackFrameNode childNode = new StackFrameNode(childFrameData);
                        parentNode.addChild(childNode);
                        frameDataToNodeMap.put(childFrameData, childNode);
                    } else {
                        System.err.println("Warning: Could not find parent node for frame at level " + level + ": " + parentFrameData);
                    }
                } else {
                    System.err.println("Warning: Could not find parent for frame at level " + level + ": " + childFrameData);
                }
            }
        }
        return roots;
    }

    private FlameGraphData findParent(FlameGraphData child, List<FlameGraphData> potentialParents) {
        if (potentialParents == null) return null;

        long childLeft = child.getLeft();
        long childRight = child.getLeft() + child.getWidth();

        for (FlameGraphData parentCandidate : potentialParents) {
            long parentLeft = parentCandidate.getLeft();
            long parentRight = parentCandidate.getLeft() + parentCandidate.getWidth();

            if (parentLeft <= childLeft && parentRight >= childRight) {
                return parentCandidate;
            }
        }
        return null; // No parent found
    }
}
