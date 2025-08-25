import java.util.*;

class Node {
    Pair root;
    List<Pair> pointsSortedByY;
    Node left, right, auxTree;

    Node(Pair pt) {
        this.root = pt;
        this.pointsSortedByY = new ArrayList<>();
        this.pointsSortedByY.add(pt);
    }
}

class Pair {
    int x, y;
    Pair(int x, int y) {
        this.x = x;
        this.y = y;
    }
}

class PointDatabase {
    private Node root;

    PointDatabase(List<Pair> points) {
        points.sort(Comparator.comparingInt(p -> p.x));
        this.root = buildXTree(points);
    }

    private List<Pair> mergeByY(List<Pair> left, List<Pair> right) {
        List<Pair> merged = new ArrayList<>();
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            if (left.get(i).y < right.get(j).y)
                merged.add(left.get(i++));
            else
                merged.add(right.get(j++));
        }
        while (i < left.size()) merged.add(left.get(i++));
        while (j < right.size()) merged.add(right.get(j++));
        return merged;
    }

    private Node buildYTree(List<Pair> pointsSortedByY) {
        if (pointsSortedByY.isEmpty()) return null;
        int mid = pointsSortedByY.size() / 2;
        Node node = new Node(pointsSortedByY.get(mid));

        List<Pair> left = pointsSortedByY.subList(0, mid);
        List<Pair> right = pointsSortedByY.subList(mid + 1, pointsSortedByY.size());

        node.left = buildYTree(new ArrayList<>(left));
        node.right = buildYTree(new ArrayList<>(right));
        return node;
    }

    private Node buildXTree(List<Pair> pointsSortedByX) {
        if (pointsSortedByX.isEmpty()) return null;
        int mid = (pointsSortedByX.size() - 1) / 2;
        Node node = new Node(pointsSortedByX.get(mid));

        List<Pair> left = pointsSortedByX.subList(0, mid);
        List<Pair> right = pointsSortedByX.subList(mid + 1, pointsSortedByX.size());

        node.left = buildXTree(new ArrayList<>(left));
        node.right = buildXTree(new ArrayList<>(right));

        List<Pair> mergedY = new ArrayList<>();
        if (node.left != null) mergedY.addAll(node.left.pointsSortedByY);
        if (node.right != null) mergedY = mergeByY(mergedY, node.right.pointsSortedByY);
        mergedY.add(node.root);
        mergedY.sort(Comparator.comparingInt(p -> p.y));

        node.pointsSortedByY = mergedY;
        node.auxTree = buildYTree(node.pointsSortedByY);
        return node;
    }

    private void searchYTree(Node node, int yMin, int yMax, List<Pair> result) {
        if (node == null) return;
        if (yMin <= node.root.y && node.root.y <= yMax)
            result.add(node.root);
        if (node.left != null && yMin <= node.root.y)
            searchYTree(node.left, yMin, yMax, result);
        if (node.right != null && node.root.y <= yMax)
            searchYTree(node.right, yMin, yMax, result);
    }

    private void searchXTree(Node node, int xMin, int xMax, int yMin, int yMax, List<Pair> result) {
        if (node == null) return;
        if (node.root.x < xMin) {
            searchXTree(node.right, xMin, xMax, yMin, yMax, result);
        } else if (node.root.x > xMax) {
            searchXTree(node.left, xMin, xMax, yMin, yMax, result);
        } else {
            if (yMin <= node.root.y && node.root.y <= yMax)
                result.add(node.root);
            if (node.left != null) {
                if (xMin <= node.left.root.x) {
                    searchYTree(node.left.auxTree, yMin, yMax, result);
                } else {
                    searchXTree(node.left, xMin, xMax, yMin, yMax, result);
                }
            }
            if (node.right != null) {
                if (node.right.root.x <= xMax) {
                    searchYTree(node.right.auxTree, yMin, yMax, result);
                } else {
                    searchXTree(node.right, xMin, xMax, yMin, yMax, result);
                }
            }
        }
    }

    public List<Pair> searchNearby(Pair q, int d) {
        List<Pair> result = new ArrayList<>();
        int xMin = q.x - d, xMax = q.x + d;
        int yMin = q.y - d, yMax = q.y + d;
        searchXTree(root, xMin, xMax, yMin, yMax, result);
        return result;
    }
}

public class Main {
    public static void main(String[] args) {
        List<Pair> points = Arrays.asList(
                new Pair(38, 26), new Pair(43, 24), new Pair(5, 25),
                new Pair(30, 2), new Pair(29, 7), new Pair(37, 16),
                new Pair(51, 15), new Pair(40, 23), new Pair(23, 20),
                new Pair(8, 49), new Pair(34, 45), new Pair(42, 12),
                new Pair(32, 39), new Pair(17, 19), new Pair(12, 4)
        );

        PointDatabase db = new PointDatabase(new ArrayList<>(points));
        List<Pair> result = db.searchNearby(new Pair(20, 40), 20);

        System.out.println("near by point --> ");
        for (Pair pt : result) {
            System.out.println("(" + pt.x + ", " + pt.y + ")");
        }
    }
}