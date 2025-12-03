import javax.swing.*;
import java.awt.*;
import java.awt.geom.Line2D;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.List;

/**
 * SimpleKruskalMST.java
 *
 * Single-file MST program with:
 *  - Edge class
 *  - DisjointSet (Union-Find) class
 *  - Graph helpers to build from (1) adjacency LISTS and (2) adjacency MATRIX
 *  - Kruskal's algorithm (greedy by weight)
 *  - Prim's algorithm (priority-queue version)
 *  - Optional Java Swing GUI to visualize the MST
 *  - Pretty TABLE output + CSV export for results
 *  - NEW: prints an adjacency-matrix-style table of the MST with a..f headers
 *
 * Usage (console):
 *   javac SimpleKruskalMST.java
 *   java SimpleKruskalMST                 # runs Kruskal on example graphs
 *   java SimpleKruskalMST prim            # runs Prim on example graphs
 *
 * GUI:
 *   java SimpleKruskalMST gui             # open GUI for Kruskal (example 1)
 *   java SimpleKruskalMST prim gui        # open GUI for Prim (example 1)
 */
public class SimpleKruskalMST {

    /* ---------------------------- Edge ---------------------------- */
    static final class Edge implements Comparable<Edge> {
        final int src, dest, weight;
        Edge(int s, int d, int w) { this.src=s; this.dest=d; this.weight=w; }
        @Override public int compareTo(Edge o) { return Integer.compare(this.weight, o.weight); }
        @Override public String toString() { return String.format("(%s-%s : %d)", label(src), label(dest), weight); }
        String endpoints(){ return label(src) + "-" + label(dest); }
    }

    static String label(int v){ return String.valueOf((char)('A'+v)); }
    static String labelLower(int v){ return String.valueOf((char)('a'+v)); }

    /* ------------------------- Disjoint Set ----------------------- */
    static final class DisjointSet {
        private final int[] parent;
        private final int[] rank;
        DisjointSet(int n) {
            parent = new int[n];
            rank = new int[n];
            for (int i=0;i<n;i++){ parent[i]=i; rank[i]=0; }
        }
        int find(int x){
            if (parent[x]!=x) parent[x]=find(parent[x]);
            return parent[x];
        }
        boolean union(int a, int b){
            int ra = find(a), rb = find(b);
            if (ra==rb) return false;
            if (rank[ra]<rank[rb]) parent[ra]=rb;
            else if (rank[ra]>rank[rb]) parent[rb]=ra;
            else { parent[rb]=ra; rank[ra]++; }
            return true;
        }
    }

    /* --------------------------- Graph ---------------------------- */
    static final class Graph {
        final int n;                 // number of vertices (0..n-1)
        final List<Edge> edges;      // undirected edges

        Graph(int n, List<Edge> edges){
            this.n = n;
            this.edges = edges;
        }

        /** Build from adjacency LIST: for each u -> list of (v,w). Undirected:
         * add only one of (u,v) and (v,u); duplicates are ignored.
         */
        static Graph fromAdjacencyList(int n, Map<Integer, List<int[]>> adj){
            List<Edge> out = new ArrayList<>();
            boolean[][] seen = new boolean[n][n];
            for (Map.Entry<Integer, List<int[]>> e : adj.entrySet()){
                int u = e.getKey();
                for (int[] vw : e.getValue()){
                    int v = vw[0], w = vw[1];
                    if (u<0||u>=n||v<0||v>=n) throw new IllegalArgumentException("vertex out of range");
                    if (!seen[u][v] && !seen[v][u]){
                        out.add(new Edge(u,v,w));
                        seen[u][v]=seen[v][u]=true;
                    }
                }
            }
            return new Graph(n, out);
        }

        /** Build from adjacency MATRIX (n x n). Non-positive or Integer.MAX_VALUE means no edge.
         * Only reads upper triangle (u<v) to avoid duplicates on undirected graph.
         */
        static Graph fromAdjacencyMatrix(int[][] m){
            int n = m.length;
            for (int[] row : m) if (row.length!=n) throw new IllegalArgumentException("matrix must be square");
            List<Edge> out = new ArrayList<>();
            for (int u=0; u<n; u++){
                for (int v=u+1; v<n; v++){
                    int w = m[u][v];
                    if (w>0 && w < Integer.MAX_VALUE){
                        out.add(new Edge(u,v,w));
                    }
                }
            }
            return new Graph(n, out);
        }

        /** Kruskal's algorithm: returns MST edges. */
        List<Edge> kruskal(){
            ArrayList<Edge> sorted = new ArrayList<>(edges);
            Collections.sort(sorted);
            DisjointSet ds = new DisjointSet(n);
            ArrayList<Edge> mst = new ArrayList<>();
            for (Edge e : sorted){
                if (ds.union(e.src, e.dest)){
                    mst.add(e);
                    if (mst.size()==n-1) break;
                }
            }
            return mst;
        }

        /** Prim's algorithm (binary heap), starting at vertex 0. */
        List<Edge> prim(){
            if (n==0) return Collections.emptyList();
            // Build adjacency list from edges
            List<int[]>[] adj = new ArrayList[n];
            for (int i=0;i<n;i++) adj[i] = new ArrayList<>();
            for (Edge e : edges){
                adj[e.src].add(new int[]{e.dest, e.weight});
                adj[e.dest].add(new int[]{e.src, e.weight});
            }

            boolean[] in = new boolean[n];
            ArrayList<Edge> mst = new ArrayList<>();
            PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[2]));
            int start = 0;
            in[start] = true;
            for (int[] vw : adj[start]) pq.add(new int[]{start, vw[0], vw[1]}); // (u,v,w)

            while (!pq.isEmpty() && mst.size() < n-1){
                int[] t = pq.poll();
                int u = t[0], v = t[1], w = t[2];
                if (in[v]) continue;
                in[v] = true;
                mst.add(new Edge(u, v, w));
                for (int[] vw : adj[v]){
                    if (!in[vw[0]]) pq.add(new int[]{v, vw[0], vw[1]});
                }
            }
            return mst;
        }

        int totalWeight(List<Edge> es){
            int sum=0; for (Edge e: es) sum += e.weight; return sum;
        }
    }

    /* ------------------------- GUI (Swing) ------------------------ */
    static final class GraphPanel extends JPanel {
        final Graph graph;
        final List<Edge> mst;
        final Point[] positions;
        GraphPanel(Graph g, List<Edge> mst){
            this.graph = g;
            this.mst = mst;
            this.positions = circleLayout(g.n, 220);
            setPreferredSize(new Dimension(620, 620));
            setBackground(Color.WHITE);
        }
        static Point[] circleLayout(int n, int radius){
            Point[] p = new Point[n];
            int cx=310, cy=310;
            for (int i=0;i<n;i++){
                double ang = 2*Math.PI * i / n - Math.PI/2;
                int x = cx + (int)(radius * Math.cos(ang));
                int y = cy + (int)(radius * Math.sin(ang));
                p[i] = new Point(x,y);
            }
            return p;
        }
        @Override protected void paintComponent(Graphics g){
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Draw all edges (light gray)
            g2.setStroke(new BasicStroke(1.2f));
            g2.setColor(new Color(200,200,200));
            for (Edge e : graph.edges){
                Point a = positions[e.src], b = positions[e.dest];
                g2.draw(new Line2D.Double(a.x, a.y, b.x, b.y));
                int lx = (a.x + b.x)/2, ly = (a.y + b.y)/2;
                g2.drawString(String.valueOf(e.weight), lx, ly);
            }

            // Draw MST edges (thicker, colored)
            g2.setStroke(new BasicStroke(3.0f));
            g2.setColor(new Color(33, 150, 243)); // blue
            for (Edge e : mst){
                Point a = positions[e.src], b = positions[e.dest];
                g2.draw(new Line2D.Double(a.x, a.y, b.x, b.y));
            }

            // Draw vertices
            for (int i=0;i<graph.n;i++){
                Point p = positions[i];
                int r = 16;
                g2.setColor(new Color(76,175,80)); // green
                g2.fillOval(p.x-r, p.y-r, 2*r, 2*r);
                g2.setColor(Color.BLACK);
                String label = label(i);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(label, p.x - fm.stringWidth(label)/2, p.y - r - 4);
            }
        }
    }

    static void showGUI(Graph g, List<Edge> mst){
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("MST Visualization");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new GraphPanel(g, mst));
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }

    /* -------------------------- Table/CSV ------------------------- */
    static void printTable(String title, List<Edge> mst, Graph g){
        String line = "----------------------------------------";
        System.out.println("\n" + title);
        System.out.println(line);
        System.out.printf("%-5s %-10s %s%n", "#", "Edge", "Weight");
        System.out.println(line);
        int i=1, total=0;
        for (Edge e : mst){
            System.out.printf("%-5d %-10s %d%n", i++, e.endpoints(), e.weight);
            total += e.weight;
        }
        System.out.println(line);
        System.out.printf("%-16s %d%n", "Total", total);
    }

    /** New: print an adjacency-matrix-like table of the MST with lowercase headers. */
    static void printMatrixTable(String title, int n, List<Edge> mst){
        int[][] mat = new int[n][n];
        for (Edge e : mst){
            mat[e.src][e.dest] = e.weight;
            mat[e.dest][e.src] = e.weight;
        }
        System.out.println("\n" + title);
        // header
        System.out.print("      "); // left margin before headers
        for (int j=0;j<n;j++) System.out.printf("%5s", labelLower(j));
        System.out.println();
        // rows
        for (int i=0;i<n;i++){
            System.out.printf("%-5s", labelLower(i));
            for (int j=0;j<n;j++){
                String cell = mat[i][j]==0 ? "." : String.valueOf(mat[i][j]);
                System.out.printf("%5s", cell);
            }
            System.out.println();
        }
    }

    static void saveCSV(String filename, List<Edge> mst, Graph g){
        try (FileWriter fw = new FileWriter(filename)) {
            fw.write("index,src,dest,weight\n");
            int i=1;
            int total=0;
            for (Edge e : mst){
                fw.write(i++ + "," + label(e.src) + "," + label(e.dest) + "," + e.weight + "\n");
                total += e.weight;
            }
            fw.write("total,,," + total + "\n");
            System.out.println("Saved CSV: " + filename);
        } catch (IOException ex) {
            System.err.println("Could not write CSV: " + ex.getMessage());
        }
    }

    /* ---------------------------- MAIN ---------------------------- */
    public static void main(String[] args) {
        boolean usePrim = (args.length > 0 && args[0].equalsIgnoreCase("prim")) ||
                (args.length > 1 && args[1].equalsIgnoreCase("prim"));
        boolean showGui = (args.length > 0 && args[0].equalsIgnoreCase("gui")) ||
                (args.length > 1 && args[1].equalsIgnoreCase("gui"));

        // ===== Example 1: Build from adjacency LISTS =====
        int n1 = 6; // A..F
        Map<Integer, List<int[]>> adj = new HashMap<>();
        for (int i=0;i<n1;i++) adj.put(i, new ArrayList<>());
        add(adj, 0,1,3); // A-B
        add(adj, 0,2,1); // A-C
        add(adj, 1,2,7); // B-C
        add(adj, 1,3,5); // B-D
        add(adj, 2,3,4); // C-D
        add(adj, 2,4,2); // C-E
        add(adj, 3,4,6); // D-E
        add(adj, 3,5,8); // D-F
        add(adj, 4,5,9); // E-F

        Graph g1 = Graph.fromAdjacencyList(n1, adj);
        List<Edge> mst1 = usePrim ? g1.prim() : g1.kruskal();
        String algo = usePrim ? "Prim" : "Kruskal";
        printTable(algo + " MST (Adjacency List)", mst1, g1);
        printMatrixTable(algo + " MST Matrix (Adjacency List)", g1.n, mst1);
        saveCSV("mst_list_" + algo.toLowerCase() + ".csv", mst1, g1);

        // ===== Example 2: Build from adjacency MATRIX =====
        int[][] M = {
                {0, 3, 1, 0, 0, 0},
                {3, 0, 7, 5, 0, 0},
                {1, 7, 0, 4, 2, 0},
                {0, 5, 4, 0, 6, 8},
                {0, 0, 2, 6, 0, 9},
                {0, 0, 0, 8, 9, 0},
        };

        if (showGui) {
            showGUI(g1, mst1);  // visualize example 1 by default
        }
    }

    /* -------------------------- Utilities ------------------------- */
    static void add(Map<Integer, List<int[]>> adj, int u, int v, int w){
        adj.get(u).add(new int[]{v,w});
        adj.get(v).add(new int[]{u,w});
    }
}
