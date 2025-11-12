package mst;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class MSTUpdater {

    static class Graph {
        int n;
        List<Edge> edges = new ArrayList<>();
    }

    static Graph readGraph(String path) throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(path));
        Graph g = new Graph();
        String[] nm = lines.get(0).trim().split("\\s+");
        g.n = Integer.parseInt(nm[0]);
        int m = Integer.parseInt(nm[1]);
        for (int i = 1; i <= m; i++) {
            String[] parts = lines.get(i).trim().split("\\s+");
            int u = Integer.parseInt(parts[0]);
            int v = Integer.parseInt(parts[1]);
            int w = Integer.parseInt(parts[2]);
            g.edges.add(new Edge(u, v, w));
        }
        return g;
    }

    static Map<Integer, List<Edge>> buildAdj(int n, List<Edge> edges) {
        Map<Integer, List<Edge>> adj = new HashMap<>();
        for (int i = 1; i <= n; i++) adj.put(i, new ArrayList<>());
        for (Edge e : edges) {
            adj.get(e.u).add(e);
            adj.get(e.v).add(new Edge(e.v, e.u, e.w));
        }
        return adj;
    }

    static Set<Integer> componentFrom(int start, Map<Integer, List<Edge>> adj) {
        Set<Integer> seen = new HashSet<>();
        Deque<Integer> dq = new ArrayDeque<>();
        dq.add(start);
        seen.add(start);
        while (!dq.isEmpty()) {
            int u = dq.poll();
            for (Edge e : adj.getOrDefault(u, List.of())) {
                if (!seen.contains(e.v)) {
                    seen.add(e.v);
                    dq.add(e.v);
                }
            }
        }
        return seen;
    }

    static Edge findBestCrossEdge(List<Edge> allEdges, Set<Integer> compA, Set<Integer> compB, Edge removed) {
        Edge best = null;
        for (Edge e : allEdges) {
            boolean isRemoved =
                (e.u == removed.u && e.v == removed.v && e.w == removed.w) ||
                (e.u == removed.v && e.v == removed.u && e.w == removed.w);
            if (isRemoved) continue;
            boolean aToB = compA.contains(e.u) && compB.contains(e.v);
            boolean bToA = compA.contains(e.v) && compB.contains(e.u);
            if (aToB || bToA) {
                if (best == null || e.w < best.w) best = e;
            }
        }
        return best;
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 1 || args.length > 2) {
            System.out.println("Usage: java -jar mst-updater-1.0-jar-with-dependencies.jar <graph-file> [edgeIndexToRemove]\n" +
                    "If edgeIndexToRemove is omitted, the first MST edge (index 1) will be removed.\n" +
                    "Graph file format:\n" +
                    "n m\\n then m lines of 'u v w' (1-based vertices).");
            return;
        }
        String path = args[0];
        Graph g = readGraph(path);
        List<Edge> mst = KruskalMST.computeMST(g.n, g.edges);
        System.out.println("MST edges (index: edge):");
        for (int i = 0; i < mst.size(); i++) {
            System.out.printf("%2d: %s%n", i + 1, mst.get(i));
        }
        System.out.println("Total weight: " + KruskalMST.totalWeight(mst));

        int idxToRemove = (args.length == 2) ? Integer.parseInt(args[1]) : 1;
        if (idxToRemove < 1 || idxToRemove > mst.size()) {
            throw new IllegalArgumentException("edgeIndexToRemove must be in [1, " + mst.size() + "]");
        }
        Edge toRemove = mst.get(idxToRemove - 1);
        System.out.println("\nRemoving edge: " + toRemove);
        List<Edge> remaining = new ArrayList<>(mst);
        remaining.remove(idxToRemove - 1);

        Map<Integer, List<Edge>> adj = buildAdj(g.n, remaining);
        int start = 1;
        Set<Integer> compA = componentFrom(start, adj);
        Set<Integer> compB = new HashSet<>();
        for (int v = 1; v <= g.n; v++) if (!compA.contains(v)) compB.add(v);

        System.out.println("Component A: " + compA.stream().sorted().collect(Collectors.toList()));
        System.out.println("Component B: " + compB.stream().sorted().collect(Collectors.toList()));

        Edge replacement = findBestCrossEdge(g.edges, compA, compB, toRemove);
        if (replacement == null) {
            System.out.println("No replacement edge found that reconnects the components. The original graph may be disconnected.");
            return;
        }
        System.out.println("\nReplacement edge chosen: " + replacement);

        remaining.add(replacement);
        System.out.println("\nNew MST edges:");
        for (Edge e : remaining) System.out.println("  " + e);
        System.out.println("New total weight: " + KruskalMST.totalWeight(remaining));
    }
}
