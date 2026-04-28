package implement;
 
import refactor.DisjointSet;
import refactor.Edge;
import refactor.StaticGraph;
import refactor.Vertex;
import refactor.VertexDistance;
 
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
 
/**
 * Your implementation of various different graph algorithms.
 */
public class GraphAlgorithms {
 
    /**
     * Performs a breadth-first search (BFS) on the input graph, starting at
     * the parameterized starting vertex.
     *
     * @param <T>   the type of data stored in the vertices
     * @param start the starting vertex
     * @param graph the graph to search
     * @return a list of vertices visited in BFS order
     * @throws IllegalArgumentException if start or graph is null, or start
     *                                  is not in the graph
     */
    public static <T> List<Vertex<T>> bfs(Vertex<T> start, StaticGraph<T> graph) {
        if (start == null || graph == null) {
            throw new IllegalArgumentException("Start vertex and graph cannot be null");
        }
        if (!graph.getVertices().contains(start)) {
            throw new IllegalArgumentException("Start vertex does not exist in the graph");
        }
 
        List<Vertex<T>> result = new ArrayList<>();
        Queue<Vertex<T>> queue = new LinkedList<>();
        Set<Vertex<T>> visited = new HashSet<>();
 
        queue.add(start);
        visited.add(start);
 
        while (!queue.isEmpty()) {
            Vertex<T> current = queue.poll();
            result.add(current);
 
            List<VertexDistance<T>> neighbors = graph.getNeighbors(current);
 
            neighbors.sort(Comparator.comparing(vd -> vd.vertex().data().toString()));
 
            for (VertexDistance<T> neighbor : neighbors) {
                Vertex<T> neighborVertex = neighbor.vertex();
                if (!visited.contains(neighborVertex)) {
                    visited.add(neighborVertex);
                    queue.add(neighborVertex);
                }
            }
        }
 
        return result;
    }
 
    /**
     * Performs a depth-first search (DFS) on the input graph, starting at
     * the parameterized starting vertex.
     *
     * @param <T>   the type of data stored in the vertices
     * @param start the starting vertex
     * @param graph the graph to search
     * @return a list of vertices visited in DFS order
     * @throws IllegalArgumentException if start or graph is null, or start
     *                                  is not in the graph
     */
    public static <T> List<Vertex<T>> dfs(Vertex<T> start, StaticGraph<T> graph) {
        if (start == null || graph == null) {
            throw new IllegalArgumentException("Start vertex and graph cannot be null");
        }
        if (!graph.getVertices().contains(start)) {
            throw new IllegalArgumentException("Start vertex does not exist in the graph");
        }
 
        List<Vertex<T>> result = new ArrayList<>();
        Set<Vertex<T>> visited = new HashSet<>();
 
        dfs(start, graph, visited, result);
 
        return result;
    }
 
    /**
     * Recursive helper method for DFS.
     *
     * @param <T>  the type of data stored in the vertices
     * @param curr the current vertex being visited
     * @param g    the graph being searched
     * @param vSet the set of already-visited vertices
     * @param list the list accumulating visited vertices in order
     */
    private static <T> void dfs(Vertex<T> curr, StaticGraph<T> g,
                                 Set<Vertex<T>> vSet, List<Vertex<T>> list) {
        vSet.add(curr);
        list.add(curr);
 
        List<VertexDistance<T>> neighbors = g.getNeighbors(curr);
 
        neighbors.sort(Comparator.comparing(vd -> vd.vertex().data().toString()));
 
        for (VertexDistance<T> neighbor : neighbors) {
            Vertex<T> neighborVertex = neighbor.vertex();
            if (!vSet.contains(neighborVertex)) {
                dfs(neighborVertex, g, vSet, list);
            }
        }
    }
 
    /**
     * Finds the single-source shortest distance using Dijkstra's algorithm.
     *
     * @param <T>   the type of data stored in the vertices
     * @param start the starting vertex
     * @param graph the graph to search
     * @return a map from each vertex to its shortest distance from start
     * @throws IllegalArgumentException if start or graph is null, or start
     *                                  is not in the graph
     */
    public static <T> Map<Vertex<T>, Integer> dijkstras(Vertex<T> start,
                                                        StaticGraph<T> graph) {
        if (start == null || graph == null) {
            throw new IllegalArgumentException("Start vertex and graph cannot be null");
        }
        if (!graph.getVertices().contains(start)) {
            throw new IllegalArgumentException("Start vertex does not exist in the graph");
        }
 
        Map<Vertex<T>, Integer> distances = new HashMap<>();
        PriorityQueue<VertexDistance<T>> pq = new PriorityQueue<>(
            Comparator.comparingInt(VertexDistance::distance)
        );
        Set<Vertex<T>> visited = new HashSet<>();
 
        for (Vertex<T> vertex : graph.getVertices()) {
            distances.put(vertex, Integer.MAX_VALUE);
        }
 
        distances.put(start, 0);
        pq.add(new VertexDistance<>(start, 0));
 
        while (!pq.isEmpty() && visited.size() < graph.getVertexCount()) {
            VertexDistance<T> current = pq.poll();
            Vertex<T> currentVertex = current.vertex();
 
            if (visited.contains(currentVertex)) {
                continue;
            }
 
            visited.add(currentVertex);
 
            List<VertexDistance<T>> neighbors = graph.getNeighbors(currentVertex);
            for (VertexDistance<T> neighbor : neighbors) {
                Vertex<T> neighborVertex = neighbor.vertex();
                int newDistance = distances.get(currentVertex) + neighbor.distance();
 
                if (!visited.contains(neighborVertex) && newDistance < distances.get(neighborVertex)) {
                    distances.put(neighborVertex, newDistance);
                    pq.add(new VertexDistance<>(neighborVertex, newDistance));
                }
            }
        }
 
        return distances;
    }
 
    /**
     * Runs Prim's algorithm to find Minimum Spanning Tree.
     *
     * @param <T>   the type of data stored in the vertices
     * @param start the starting vertex
     * @param graph the graph to search
     * @return a set of edges forming the MST, or null if no MST exists
     * @throws IllegalArgumentException if start or graph is null, or start
     *                                  is not in the graph
     */
    public static <T> Set<Edge<T>> prims(Vertex<T> start, StaticGraph<T> graph) {
        if (start == null || graph == null) {
            throw new IllegalArgumentException("Start vertex and graph cannot be null");
        }
        if (!graph.getVertices().contains(start)) {
            throw new IllegalArgumentException("Start vertex does not exist in the graph");
        }
 
        Set<Edge<T>> mst = new HashSet<>();
        Set<Vertex<T>> visited = new HashSet<>();
        PriorityQueue<Edge<T>> pq = new PriorityQueue<>(Comparator.comparingInt(Edge::weight));
 
        visited.add(start);
 
        List<VertexDistance<T>> startNeighbors = graph.getNeighbors(start);
        for (VertexDistance<T> neighbor : startNeighbors) {
            pq.add(new Edge<>(start, neighbor.vertex(), neighbor.distance()));
        }
 
        while (!pq.isEmpty() && visited.size() < graph.getVertexCount()) {
            Edge<T> currentEdge = pq.poll();
            Vertex<T> u = currentEdge.u();
            Vertex<T> v = currentEdge.v();
 
            Vertex<T> nextVertex;
            if (visited.contains(u) && !visited.contains(v)) {
                nextVertex = v;
            } else if (visited.contains(v) && !visited.contains(u)) {
                nextVertex = u;
            } else {
                continue;
            }
 
            visited.add(nextVertex);
            mst.add(currentEdge);
 
            List<VertexDistance<T>> nextNeighbors = graph.getNeighbors(nextVertex);
            for (VertexDistance<T> neighbor : nextNeighbors) {
                pq.add(new Edge<>(nextVertex, neighbor.vertex(), neighbor.distance()));
            }
        }
 
        if (visited.size() != graph.getVertexCount()) {
            return null;
        }
 
        return mst;
    }
 
    /**
     * Runs Kruskal's algorithm to find Minimum Spanning Tree.
     *
     * @param <T>   the type of data stored in the vertices
     * @param graph the graph to search
     * @return a set of edges forming the MST, or null if no MST exists
     * @throws IllegalArgumentException if graph is null
     */
    public static <T> Set<Edge<T>> kruskals(StaticGraph<T> graph) {
        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null");
        }
 
        Set<Edge<T>> mst = new HashSet<>();
        DisjointSet<Vertex<T>> disjointSet = new DisjointSet<>();
        PriorityQueue<Edge<T>> pq = new PriorityQueue<>(Comparator.comparingInt(Edge::weight));
 
        for (Vertex<T> vertex : graph.getVertices()) {
            disjointSet.find(vertex);
        }
 
        pq.addAll(graph.getEdges());
 
        while (!pq.isEmpty() && mst.size() < graph.getVertexCount() - 1) {
            Edge<T> currentEdge = pq.poll();
            Vertex<T> u = currentEdge.u();
            Vertex<T> v = currentEdge.v();
 
            if (disjointSet.find(u) != disjointSet.find(v)) {
                mst.add(currentEdge);
                disjointSet.union(u, v);
            }
        }
 
        if (mst.size() != graph.getVertexCount() - 1) {
            return null;
        }
 
        return mst;
    }
}
 