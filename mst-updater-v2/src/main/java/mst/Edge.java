package mst;

public class Edge implements Comparable<Edge> {
    public final int u;
    public final int v;
    public final int w;

    public Edge(int u, int v, int w) {
        this.u = u;
        this.v = v;
        this.w = w;
    }

    @Override
    public int compareTo(Edge other) {
        return Integer.compare(this.w, other.w);
    }

    @Override
    public String toString() {
        return String.format("(%d -- %d, w=%d)", u, v, w);
    }

    @Override
    public int hashCode() {
        return u * 31 * 31 + v * 31 + w;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Edge)) return false;
        Edge e = (Edge) obj;
        return u == e.u && v == e.v && w == e.w;
    }
}
