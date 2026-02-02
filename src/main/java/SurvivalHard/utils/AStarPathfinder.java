package SurvivalHard.utils;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.*;

public final class AStarPathfinder {

    private AStarPathfinder() {
    }

    private static class Node implements Comparable<Node> {
        final int x;
        final int z;
        final int y; // surface Y this node occupies
        double g; // cost from start
        double h; // heuristic to goal
        Node parent;

        Node(int x, int z, int y) {

            this.x = x;
            this.z = z;
            this.y = y;
        }

        double f() {
            return g + h;
        }

        @Override
        public int compareTo(Node other) {
            return Double.compare(this.f(), other.f());
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Node))
                return false;
            Node node = (Node) o;
            return x == node.x && z == node.z;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, z);
        }
    }

    private static final int MAX_DROP_BLOCKS = 6; // how far downward we may search for ground

    private static int findSurfaceY(World world, int x, int z, int baseY) {
        int y = baseY;
        int minY = Math.max(world.getMinHeight() + 1, baseY - MAX_DROP_BLOCKS);
        for (; y >= minY; y--) {
            Block cur = world.getBlockAt(x, y, z);
            Block below = world.getBlockAt(x, y - 1, z);
            if (!cur.getType().isSolid() && below.getType().isSolid()) {
                return y;
            }
        }
        return -1;
    }

    public static List<Location> findPath(Location start, Location goal, int maxExpandedNodes) {
        if (start == null || goal == null)
            return Collections.emptyList();
        World world = start.getWorld();
        if (world == null || !world.equals(goal.getWorld()))
            return Collections.emptyList();

        // Block coordinates for start/goal
        int sx = start.getBlockX();
        int sz = start.getBlockZ();
        int gx = goal.getBlockX();
        int gz = goal.getBlockZ();

        int baseY = start.getBlockY();

        int startSurface = findSurfaceY(world, sx, sz, baseY);
        int goalSurface = findSurfaceY(world, gx, gz, baseY);
        if (startSurface == -1 || goalSurface == -1)
            return Collections.emptyList();

        Node startNode = new Node(sx, sz, startSurface);
        Node goalNode = new Node(gx, gz, goalSurface);

        PriorityQueue<Node> open = new PriorityQueue<>();
        Map<Node, Double> gScore = new HashMap<>();
        Set<Node> closed = new HashSet<>();

        startNode.g = 0;
        startNode.h = heuristic(sx, sz, gx, gz);
        open.add(startNode);
        gScore.put(startNode, 0.0);

        int expanded = 0;
        Node foundGoal = null;

        while (!open.isEmpty() && expanded < maxExpandedNodes) {
            Node current = open.poll();
            if (current.equals(goalNode)) {
                foundGoal = current;
                break;
            }
            closed.add(current);
            expanded++;

            // Explore neighbours (8-directional movement)
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0)
                        continue;

                    int nx = current.x + dx;
                    int nz = current.z + dz;

                    int surfaceY = findSurfaceY(world, nx, nz, baseY);
                    if (surfaceY == -1)
                        continue; // no ground found within drop range

                    Node neighbour = new Node(nx, nz, surfaceY);
                    if (closed.contains(neighbour))
                        continue;

                    double verticalCost = Math.abs(surfaceY - current.y) * 1.2; // discourage steep jumps
                    double tentativeG = current.g + ((dx != 0 && dz != 0) ? 1.414 : 1.0) + verticalCost;
                    Double recordedG = gScore.get(neighbour);
                    if (recordedG == null || tentativeG < recordedG) {
                        neighbour.parent = current;
                        neighbour.g = tentativeG;
                        neighbour.h = heuristic(nx, nz, gx, gz);
                        gScore.put(neighbour, tentativeG);
                        open.add(neighbour);
                    }
                }
            }
        }

        if (foundGoal == null) {
            // We either did not reach the goal within the expansion limit or no path exists
            return Collections.emptyList();
        }

        // Reconstruct path from goal to start
        List<Location> path = new LinkedList<>();
        Node current = foundGoal;
        while (current != null) {
            Location loc = new Location(world, current.x + 0.5, current.y + 0.1, current.z + 0.5);
            path.add(0, loc); // add to front to reverse order
            current = current.parent;
        }

        return path;
    }

    private static double heuristic(int x1, int z1, int x2, int z2) {
        int dx = x1 - x2;
        int dz = z1 - z2;
        return Math.sqrt(dx * dx + dz * dz);
    }
}