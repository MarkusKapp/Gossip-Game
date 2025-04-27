package ee.taltech.examplegame.server.Ai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * The type A star.
 */
public class AStar {

    private final int maxX;
    private final int maxY;
    private final int[][] grid;
    private final int[][] neighbours = {
        {-1, 0}, {0, -1}, {1, 0}, {0, 1},
        {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    /**
     * Instantiates a new A star.
     *
     * @param grid the grid
     */
    public AStar(int[][] grid) {
        this.grid = grid;
        this.maxX = grid[0].length;
        this.maxY = grid.length;
    }

    /**
     * The type Node.
     */
    public class Node {
        /**
         * The X.
         */
        public int x;

        /**
         * The Y.
         */
        public int y;

        /**
         * The G score.
         */
        int gScore;

        /**
         * The H score.
         */
        int hScore;

        /**
         * The Parent.
         */
        Node parent;

        /**
         * Instantiates a new Node.
         *
         * @param x the x
         * @param y the y
         */
        Node(int x, int y) {
            this.x = x;
            this.y = y;
            this.gScore = 0;
            this.hScore = 0;
            this.parent = null;
        }

        /**
         * Update h score.
         *
         * @param dstX the dst x
         * @param dstY the dst y
         */
        void updateHScore(int dstX, int dstY) {
            this.hScore = Math.abs(x - dstX) + Math.abs(y - dstY);
        }

        /**
         * Gets f score.
         *
         * @return the f score
         */
        int getFScore() {
            return this.gScore + this.hScore;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof AStar.Node node)) return false;
            return x == node.x && y == node.y;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(x + (y * maxX));
        }


    }

    /**
     * Find path list.
     *
     * @param srcX the src x
     * @param srcY the src y
     * @param dstX the dst x
     * @param dstY the dst y
     * @return the list
     */
    public List<Node> findPath(int srcX, int srcY, int dstX, int dstY) {

        srcX = srcX / 32;
        srcY = srcY / 32;

        // Sanity check to avoid crashes
        if (srcX < 0 || srcX >= maxX || srcY < 0 || srcY >= maxY ||
            dstX < 0 || dstX >= maxX || dstY < 0 || dstY >= maxY) {
            System.out.println("Invalid source or destination: src(" + srcX + "," + srcY + ") -> dst(" + dstX + "," + dstY + ")");
            return null;
        }

        List<Node> path = new ArrayList<>();
        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparing(Node::getFScore));
        Set<Node> closedSet = new HashSet<>();
        Node start = new Node(srcX, srcY);
        start.updateHScore(dstX, dstY);
        openSet.add(start);

        // Map to keep track of all nodes we've seen
        Node[][] allNodes = new Node[maxY][maxX];
        allNodes[srcY][srcX] = start;

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();

            if (current.x == dstX && current.y == dstY) {
                while (current != null) {
                    path.add(current);
                    current = current.parent;
                }
                Collections.reverse(path);
                return path;
            }

            closedSet.add(current);

            for (int[] dir : neighbours) {
                int x = current.x + dir[0];
                int y = current.y + dir[1];

                // Skip out-of-bounds or blocked tiles
                if (x < 0 || x >= maxX || y < 0 || y >= maxY || grid[y][x] == 1) {
                    continue;
                }

                // Diagonal movement check (ensure both adjacent tiles are walkable)
                if (dir[0] != 0 && dir[1] != 0) { // This is a diagonal move
                    if (grid[current.y][x] == 1 || grid[y][current.x] == 1) {
                        continue; // Blocked tile along the diagonal
                    }
                }

                Node neighbor = allNodes[y][x];
                if (neighbor == null) {
                    neighbor = new Node(x, y);
                    allNodes[y][x] = neighbor;
                }

                if (closedSet.contains(neighbor)) continue;

                int newGScore = current.gScore + 1;
                if (!openSet.contains(neighbor) || newGScore < neighbor.gScore) {
                    neighbor.gScore = newGScore;
                    neighbor.updateHScore(dstX, dstY);
                    neighbor.parent = current;
                    openSet.add(neighbor);
                }
            }
        }
        return null;
    }
}
