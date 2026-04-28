package apply;
 
import implement.GraphAlgorithms;
import refactor.DisjointSet;
import refactor.Edge;
import refactor.MutableGraph;
import refactor.StaticGraph;
import refactor.Vertex;
import refactor.VertexDistance;
 
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
 
/**
 * Implementation of the WaddleWorks city planning application.
 */
public class WaddleWorks implements StaticWaddleWorks {
 
    private final MutableGraph<Intersection> roads;
    private final MutableGraph<Building> grid;
    private final DisjointSet<Intersection> neighborhoods;
    private int neighborhoodCount;
 
    /**
     * Constructor for WaddleWorks.
     *
     * @param roads the initial road network graph
     * @param grid  the initial electrical grid graph
     * @throws IllegalArgumentException if either graph is null or the grid
     *                                  is not fully connected, or a building's
     *                                  closest intersection is not in the road graph
     */
    public WaddleWorks(MutableGraph<Intersection> roads, MutableGraph<Building> grid) {
        if (roads == null || grid == null) {
            throw new IllegalArgumentException("Road and grid graphs cannot be null");
        }
 
        this.roads = roads;
        this.grid = grid;
        this.neighborhoods = new DisjointSet<>();
 
        for (Vertex<Intersection> vertex : roads.getVertices()) {
            neighborhoods.find(vertex.data());
        }
        for (Edge<Intersection> edge : roads.getEdges()) {
            neighborhoods.union(edge.u().data(), edge.v().data());
        }
 
        this.neighborhoodCount = neighborhoods.getRoots().size();
 
        validateGridConnectivity();
        validateBuildingIntersections();
    }
 
    /**
     * Validates that the grid graph is fully connected.
     *
     * @throws IllegalArgumentException if the grid is not fully connected
     */
    private void validateGridConnectivity() {
        Set<Vertex<Building>> vertices = grid.getVertices();
        if (vertices.size() <= 1) {
            return;
        }
 
        Vertex<Building> start = vertices.iterator().next();
        Set<Vertex<Building>> visited = new HashSet<>();
        Queue<Vertex<Building>> queue = new LinkedList<>();
 
        queue.add(start);
        visited.add(start);
 
        while (!queue.isEmpty()) {
            Vertex<Building> current = queue.poll();
            for (VertexDistance<Building> neighbor : grid.getNeighbors(current)) {
                if (!visited.contains(neighbor.vertex())) {
                    visited.add(neighbor.vertex());
                    queue.add(neighbor.vertex());
                }
            }
        }
 
        if (visited.size() != vertices.size()) {
            throw new IllegalArgumentException("Grid graph must be fully connected");
        }
    }
 
    /**
     * Validates that all buildings with a non-null closest intersection
     * have that intersection present in the road graph.
     *
     * @throws IllegalArgumentException if any building's closest intersection
     *                                  is not in the road graph
     */
    private void validateBuildingIntersections() {
        for (Vertex<Building> vertex : grid.getVertices()) {
            Building building = vertex.data();
            Intersection closest = building.closest();
            if (closest != null) {
                Vertex<Intersection> intersectionVertex = new Vertex<>(closest);
                if (!roads.containsVertex(intersectionVertex)) {
                    throw new IllegalArgumentException(
                        "Building's closest intersection not in road graph");
                }
            }
        }
    }
 
    @Override
    public boolean addRoad(Intersection a, Intersection b, int duration) {
        if (a == null || b == null) {
            throw new IllegalArgumentException("Intersections cannot be null");
        }
        if (duration < 0) {
            throw new IllegalArgumentException("Duration cannot be negative");
        }
 
        Vertex<Intersection> vertexA = new Vertex<>(a);
        Vertex<Intersection> vertexB = new Vertex<>(b);
 
        boolean aExists = roads.containsVertex(vertexA);
        boolean bExists = roads.containsVertex(vertexB);
 
        boolean connectsNeighborhoods = false;
        if (aExists && bExists) {
            Intersection rootA = neighborhoods.find(a);
            Intersection rootB = neighborhoods.find(b);
            connectsNeighborhoods = !rootA.equals(rootB);
        }
 
        if (!aExists) {
            neighborhoods.find(a);
        }
        if (!bExists) {
            neighborhoods.find(b);
        }
 
        Edge<Intersection> edge = new Edge<>(vertexA, vertexB, duration);
        roads.addEdge(edge);
 
        if (connectsNeighborhoods) {
            neighborhoods.union(a, b);
            neighborhoodCount = neighborhoods.getRoots().size();
            return true;
        }
 
        neighborhoods.union(a, b);
        neighborhoodCount = neighborhoods.getRoots().size();
 
        return false;
    }
 
    @Override
    public void addWire(Building a, Building b, int length) {
        if (a == null || b == null) {
            throw new IllegalArgumentException("Buildings cannot be null");
        }
        if (length < 0) {
            throw new IllegalArgumentException("Length cannot be negative");
        }
 
        if (a.closest() != null && !roads.containsVertex(new Vertex<>(a.closest()))) {
            throw new IllegalArgumentException(
                "Building's closest intersection not in road graph");
        }
        if (b.closest() != null && !roads.containsVertex(new Vertex<>(b.closest()))) {
            throw new IllegalArgumentException(
                "Building's closest intersection not in road graph");
        }
 
        Vertex<Building> vertexA = new Vertex<>(a);
        Vertex<Building> vertexB = new Vertex<>(b);
 
        int currentSize = grid.getVertexCount();
        boolean aExists = grid.containsVertex(vertexA);
        boolean bExists = grid.containsVertex(vertexB);
 
        if (currentSize >= 1 && !aExists && !bExists) {
            throw new IllegalArgumentException(
                "Adding this wire would create a disconnected component in the grid");
        }
 
        Edge<Building> edge = new Edge<>(vertexA, vertexB, length);
        grid.addEdge(edge);
    }
 
    @Override
    public int getNeighborhoodCount() {
        return neighborhoodCount;
    }
 
    @Override
    public Map<Intersection, Set<Intersection>> getNeighborhoodsByConnections(int i, int j) {
        if (i < 0 || j < 0) {
            throw new IllegalArgumentException("Bounds cannot be negative");
        }
        if (i > j) {
            throw new IllegalArgumentException("Lower bound cannot exceed upper bound");
        }
 
        Map<Intersection, Set<Intersection>> result = new HashMap<>();
 
        for (Intersection root : neighborhoods.getRoots()) {
            result.put(root, new HashSet<>());
        }
 
        for (Vertex<Intersection> vertex : roads.getVertices()) {
            Intersection intersection = vertex.data();
            Intersection root = neighborhoods.find(intersection);
            int degree = roads.getNeighbors(vertex).size();
            if (degree >= i && degree <= j) {
                result.get(root).add(intersection);
            }
        }
 
        return result;
    }
 
    @Override
    public int getMinBetween(Building from, Building to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Buildings cannot be null");
        }
 
        Vertex<Building> fromVertex = new Vertex<>(from);
        Vertex<Building> toVertex = new Vertex<>(to);
 
        if (!grid.containsVertex(fromVertex) || !grid.containsVertex(toVertex)) {
            throw new IllegalArgumentException("Buildings must exist in the grid graph");
        }
 
        Intersection fromClosest = from.closest();
        Intersection toClosest = to.closest();
 
        if (fromClosest == null || toClosest == null) {
            throw new IllegalArgumentException(
                "Buildings must have a non-null closest intersection");
        }
 
        Vertex<Intersection> startVertex = new Vertex<>(fromClosest);
        Vertex<Intersection> endVertex = new Vertex<>(toClosest);
 
        if (!roads.containsVertex(startVertex) || !roads.containsVertex(endVertex)) {
            return -1;
        }
 
        Map<Vertex<Intersection>, Integer> dist = new HashMap<>();
        Queue<Vertex<Intersection>> queue = new LinkedList<>();
 
        queue.add(startVertex);
        dist.put(startVertex, 0);
 
        while (!queue.isEmpty()) {
            Vertex<Intersection> current = queue.poll();
            int currentDist = dist.get(current);
 
            if (current.equals(endVertex)) {
                return currentDist;
            }
 
            for (VertexDistance<Intersection> neighbor : roads.getNeighbors(current)) {
                if (!dist.containsKey(neighbor.vertex())) {
                    dist.put(neighbor.vertex(), currentDist + 1);
                    queue.add(neighbor.vertex());
                }
            }
        }
 
        return -1;
    }
 
    @Override
    public List<Intersection> calculateRoute(Building from, Building to,
                                              Set<Intersection.Type> avoid) {
        if (from == null || to == null || avoid == null) {
            throw new IllegalArgumentException("Arguments cannot be null");
        }
 
        Vertex<Building> fromVertex = new Vertex<>(from);
        Vertex<Building> toVertex = new Vertex<>(to);
 
        if (!grid.containsVertex(fromVertex) || !grid.containsVertex(toVertex)) {
            throw new IllegalArgumentException("Buildings must exist in the grid graph");
        }
 
        Intersection startIntersection = from.closest();
        Intersection endIntersection = to.closest();
 
        if (startIntersection == null || endIntersection == null) {
            throw new IllegalArgumentException(
                "Buildings must have a non-null closest intersection");
        }
 
        Vertex<Intersection> start = new Vertex<>(startIntersection);
        Vertex<Intersection> end = new Vertex<>(endIntersection);
 
        if (!roads.containsVertex(start) || !roads.containsVertex(end)) {
            return null;
        }
 
        Map<Vertex<Intersection>, int[]> best = new HashMap<>();

        PriorityQueue<RouteState> pq = new PriorityQueue<>((x, y) -> {
            if (x.badCount != y.badCount) {
                return x.badCount - y.badCount;
            }
            return x.duration - y.duration;
        });
 
        Map<Vertex<Intersection>, Vertex<Intersection>> prev = new HashMap<>();
 
        int startBad = avoid.contains(startIntersection.type()) ? 1 : 0;
        best.put(start, new int[]{startBad, 0});
        pq.add(new RouteState(startBad, 0, start));
        prev.put(start, null);
 
        while (!pq.isEmpty()) {
            RouteState curr = pq.poll();
            Vertex<Intersection> currVertex = curr.vertex;
            int[] currBest = best.get(currVertex);
 
            if (curr.badCount > currBest[0]
                || (curr.badCount == currBest[0] && curr.duration > currBest[1])) {
                continue;
            }
 
            if (currVertex.equals(end)) {
                break;
            }
 
            for (VertexDistance<Intersection> neighbor : roads.getNeighbors(currVertex)) {
                Vertex<Intersection> nbv = neighbor.vertex();
                int addBad = avoid.contains(nbv.data().type()) ? 1 : 0;
                int newBad = curr.badCount + addBad;
                int newDur = curr.duration + neighbor.distance();
 
                int[] nbBest = best.get(nbv);
                if (nbBest == null
                    || newBad < nbBest[0]
                    || (newBad == nbBest[0] && newDur < nbBest[1])) {
                    best.put(nbv, new int[]{newBad, newDur});
                    prev.put(nbv, currVertex);
                    pq.add(new RouteState(newBad, newDur, nbv));
                }
            }
        }
 
        if (!best.containsKey(end)) {
            return null;
        }
 
        List<Intersection> path = new ArrayList<>();
        Vertex<Intersection> cur = end;
        while (cur != null) {
            path.add(0, cur.data());
            cur = prev.get(cur);
        }
 
        return path;
    }
 
    @Override
    public Building getBestPowerSite(List<Building> candidates) {
        if (candidates == null || candidates.isEmpty()) {
            throw new IllegalArgumentException("Candidates list cannot be null or empty");
        }
 
        Building best = null;
        double minAverageDistance = Double.MAX_VALUE;
 
        for (Building candidate : candidates) {
            Vertex<Building> candidateVertex = new Vertex<>(candidate);
            if (!grid.containsVertex(candidateVertex)) {
                throw new IllegalArgumentException("Candidate not in grid graph");
            }
 
            Map<Vertex<Building>, Integer> distances = GraphAlgorithms.dijkstras(
                candidateVertex, grid);
 
            long sum = 0;
            int count = 0;
            for (int dist : distances.values()) {
                if (dist != Integer.MAX_VALUE) {
                    sum += dist;
                    count++;
                }
            }
 
            double average = count == 0 ? Double.MAX_VALUE : (double) sum / count;
            if (average < minAverageDistance) {
                minAverageDistance = average;
                best = candidate;
            }
        }
 
        return best;
    }
 
    @Override
    public double consolidateGrid() {
        Set<Edge<Building>> mst = GraphAlgorithms.kruskals(grid);
 
        if (mst == null) {
            return 0.0;
        }
 
        long totalBefore = 0;
        for (Edge<Building> edge : grid.getEdges()) {
            totalBefore += edge.weight();
        }
 
        if (totalBefore == 0) {
            return 0.0;
        }
 
        Set<Edge<Building>> toRemove = new HashSet<>(grid.getEdges());
        toRemove.removeAll(mst);
        for (Edge<Building> edge : toRemove) {
            grid.removeEdge(edge);
        }
 
        long totalAfter = 0;
        for (Edge<Building> edge : grid.getEdges()) {
            totalAfter += edge.weight();
        }
 
        return (double) (totalBefore - totalAfter) / totalBefore;
    }
 
    @Override
    public StaticGraph<Intersection> getRoads() {
        return roads;
    }
 
    @Override
    public StaticGraph<Building> getGrid() {
        return grid;
    }
 
    /**
     * Helper class representing a state in the calculateRoute priority queue.
     */
    private static class RouteState {
        private final int badCount;
        private final int duration;
        private final Vertex<Intersection> vertex;
 
        /**
         * Constructs a RouteState with the given parameters.
         *
         * @param badCount the number of avoided-type intersections so far
         * @param duration the total duration so far
         * @param vertex   the current intersection vertex
         */
        RouteState(int badCount, int duration, Vertex<Intersection> vertex) {
            this.badCount = badCount;
            this.duration = duration;
            this.vertex = vertex;
        }
    }
}
 