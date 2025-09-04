package com.github.diegolovison.pathmap;

import com.github.diegolovison.tree.StackFrameNode;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class PathMap {

    public static final String SEP = "->";

    public static Map<String, StackFrameNode> buildPathMap(List<StackFrameNode> roots) {
        Map<String, StackFrameNode> pathMap = new HashMap<>();
        for (StackFrameNode root : roots) {
            recursiveBuildMap(root, pathMap);
        }
        return pathMap;
    }

    private static void recursiveBuildMap(StackFrameNode node, Map<String, StackFrameNode> pathMap) {
        pathMap.put(getCanonicalPath(node), node);
        for (StackFrameNode child : node.getChildren()) {
            recursiveBuildMap(child, pathMap);
        }
    }

    private static String getCanonicalPath(StackFrameNode node) {
        LinkedList<String> pathParts = new LinkedList<>();
        StackFrameNode current = node;
        while (current != null) {
            pathParts.addFirst(current.getData().getTitle());
            current = current.getParent();
        }
        return String.join(SEP, pathParts);
    }
}
