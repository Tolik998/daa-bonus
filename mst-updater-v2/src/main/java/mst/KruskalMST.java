package mst;

import java.util.*;

public class KruskalMST {
    public static List<Edge> computeMST(int n, List<Edge> edges) {
        List<Edge> sorted = new ArrayList<>(edges);
        Collections.sort(sorted);
        UnionFind uf = new UnionFind(n);
        List<Edge> mst = new ArrayList<>();
        for (Edge e : sorted) {
            if (uf.union(e.u, e.v)) {
                mst.add(e);
                if (mst.size() == n - 1) break;
            }
        }
        if (mst.size() != n - 1)
            throw new IllegalStateException("Graph is not connected; MST cannot be formed.");
        return mst;
    }

    public static int totalWeight(List<Edge> edges) {
        int sum = 0;
        for (Edge e : edges) sum += e.w;
        return sum;
    }
}
