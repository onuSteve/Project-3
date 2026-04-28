package refactor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A concrete implementation of a mutable, undirected, weighted graph.
 * Uses an adjacency list representation.
 */
public class Graph<T> extends MutableGraph<T> {
    private final Map<Vertex<T>, List<VertexDistance<T>>> adjList;
    
    /**
     * Constructor for a Graph.
     * Takes in a set of vertices and edges and initializes the graph.
     * 
     * @param vertices the set of vertices to initialize the graph with
     * @param edges the set of edges to initialize the graph with
     * @throws IllegalArgumentException if vertices or edges is null, or if any edge
     *         references a vertex not in the vertex set, or if any edge is a self-loop
     */
    public Graph(Set<Vertex<T>> vertices, Set<Edge<T>> edges) {
        super(vertices, edges);
        this.adjList = new HashMap<>();
        
        for (Vertex<T> vertex : vertices) {
            adjList.put(vertex, new ArrayList<>());
        }
        
        for (Edge<T> edge : edges) {
            if (edge.u().equals(edge.v())) {
                throw new IllegalArgumentException("Self-looping edges are not allowed");
            }
            
            if (!vertices.contains(edge.u()) || !vertices.contains(edge.v())) {
                throw new IllegalArgumentException("Edge references vertex not in vertex set");
            }
            
            adjList.get(edge.u()).add(new VertexDistance<>(edge.v(), edge.weight()));
            adjList.get(edge.v()).add(new VertexDistance<>(edge.u(), edge.weight()));
        }
    }
    
    @Override
    public Map<Vertex<T>, List<VertexDistance<T>>> getAdjList() {
        return adjList;
    }
    
    @Override
    public List<VertexDistance<T>> getNeighbors(Vertex<T> vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("Vertex cannot be null");
        }
        if (!adjList.containsKey(vertex)) {
            throw new IllegalArgumentException("Vertex does not exist in the graph");
        }
        return adjList.get(vertex);
    }
    
    @Override
    public void addVertex(Vertex<T> vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("Vertex cannot be null");
        }
        if (vertices.contains(vertex)) {
            throw new IllegalArgumentException("Vertex already exists in the graph");
        }
        
        vertices.add(vertex);
        adjList.put(vertex, new ArrayList<>());
    }
    
    @Override
    public void removeVertex(Vertex<T> vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("Vertex cannot be null");
        }
        if (!vertices.contains(vertex)) {
            throw new IllegalArgumentException("Vertex does not exist in the graph");
        }
        
        Set<Edge<T>> edgesToRemove = new HashSet<>();
        for (Edge<T> edge : edges) {
            if (edge.u().equals(vertex) || edge.v().equals(vertex)) {
                edgesToRemove.add(edge);
            }
        }
        
        for (Edge<T> edge : edgesToRemove) {
            removeEdge(edge);
        }
        
        vertices.remove(vertex);
        
        adjList.remove(vertex);
    }
    
    @Override
    public void addEdge(Edge<T> edge) {
        if (edge == null) {
            throw new IllegalArgumentException("Edge cannot be null");
        }
        if (edges.contains(edge)) {
            throw new IllegalArgumentException("Edge already exists in the graph");
        }
        if (edge.u().equals(edge.v())) {
            throw new IllegalArgumentException("Self-looping edges are not allowed");
        }
        
        if (!vertices.contains(edge.u())) {
            addVertex(edge.u());
        }
        if (!vertices.contains(edge.v())) {
            addVertex(edge.v());
        }
        
        edges.add(edge);
        
        adjList.get(edge.u()).add(new VertexDistance<>(edge.v(), edge.weight()));
        adjList.get(edge.v()).add(new VertexDistance<>(edge.u(), edge.weight()));
    }
    
    @Override
    public void removeEdge(Edge<T> edge) {
        if (edge == null) {
            throw new IllegalArgumentException("Edge cannot be null");
        }
        if (!edges.contains(edge)) {
            throw new IllegalArgumentException("Edge does not exist in the graph");
        }
        
        edges.remove(edge);
        
        removeFromAdjList(edge.u(), edge.v());
        removeFromAdjList(edge.v(), edge.u());
    }
    
    /**
     * Helper method to remove a specific neighbor from a vertex's adjacency list.
     * 
     * @param fromVertex the vertex whose adjacency list to modify
     * @param toVertex the neighbor vertex to remove
     */
    private void removeFromAdjList(Vertex<T> fromVertex, Vertex<T> toVertex) {
        List<VertexDistance<T>> neighbors = adjList.get(fromVertex);
        neighbors.removeIf(vd -> vd.vertex().equals(toVertex));
    }
}