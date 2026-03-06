import java.util.*;

//   Question 6 – Question 2(b): Safest Path using Adapted Dijkstra's

//  Transformation: w'(e) = -log(p(e))
//  Converts the max-product problem into min-sum so Dijkstra's applies.
//  All weights >= 0, restoring the monotonicity guarantee.

 
//  Time Complexity:  O((V + E) log V)
//   pace Complexity: O(V + E)

public class AlgorithmAdaptation {

    static final String[] NODES = {"KTM", "JA", "JB", "PH", "BS"};
    static final int KTM = 0, JA = 1, JB = 2, PH = 3, BS = 4, V = 5;
    static double[][] prob = new double[V][V];

    static void buildGraph() {
        for (double[] row : prob) Arrays.fill(row, 0.0);
        // Safety probabilities from assignment
        prob[KTM][JA] = 0.90;  prob[KTM][JB] = 0.80;
        prob[JA][KTM] = 0.90;  prob[JA][PH]  = 0.95;  prob[JA][BS] = 0.70;
        prob[JB][KTM] = 0.80;  prob[JB][JA]  = 0.60;  prob[JB][BS] = 0.90;
        prob[PH][JA]  = 0.95;  prob[PH][BS]  = 0.85;
        prob[BS][JA]  = 0.70;  prob[BS][JB]  = 0.90;  prob[BS][PH] = 0.85;
    }

    static double[] safestPath(int source) {
        double[] dist = new double[V];
        int[]    prev = new int[V];
        Arrays.fill(dist, Double.MAX_VALUE);
        Arrays.fill(prev, -1);
        dist[source] = 0.0;

        // Min-heap on transformed distance
        PriorityQueue<double[]> pq = new PriorityQueue<>(
            Comparator.comparingDouble(a -> a[0])
        );
        pq.offer(new double[]{0.0, source});

        while (!pq.isEmpty()) {
            double[] cur = pq.poll();
            double d = cur[0];
            int u = (int) cur[1];
            if (d > dist[u]) continue; // stale entry

            for (int v = 0; v < V; v++) {
                if (prob[u][v] == 0.0) continue;
                double w = -Math.log(prob[u][v]); // w'(e) = -log(p(e))
                if (dist[u] + w < dist[v]) {       // RELAX
                    dist[v] = dist[u] + w;
                    prev[v] = u;
                    pq.offer(new double[]{dist[v], v});
                }
            }
        }
        return dist;
    }

    static String buildPath(int[] prev, int source, int target) {
        if (target == source) return NODES[source];
        if (prev[target] == -1) return "unreachable";
        List<String> path = new ArrayList<>();
        for (int v = target; v != -1; v = prev[v]) path.add(0, NODES[v]);
        return String.join(" -> ", path);
    }

    public static void main(String[] args) {
        buildGraph();

        System.out.println("============================================================");
        System.out.println("  Safest Path from KTM using Adapted Dijkstra's Algorithm  ");
        System.out.println("  Weight Transformation: w'(e) = -log(p(e))                ");
        System.out.println("============================================================");

        double[] dist = safestPath(KTM);
        int[] prev = new int[V];
        // Rebuild prev for path display
        double[] distCheck = new double[V];
        int[]    prevCheck = new int[V];
        Arrays.fill(distCheck, Double.MAX_VALUE);
        Arrays.fill(prevCheck, -1);
        distCheck[KTM] = 0.0;
        PriorityQueue<double[]> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a[0]));
        pq.offer(new double[]{0.0, KTM});
        while (!pq.isEmpty()) {
            double[] cur = pq.poll();
            double d = cur[0]; int u = (int) cur[1];
            if (d > distCheck[u]) continue;
            for (int v = 0; v < V; v++) {
                if (prob[u][v] == 0.0) continue;
                double w = -Math.log(prob[u][v]);
                if (distCheck[u] + w < distCheck[v]) {
                    distCheck[v] = distCheck[u] + w;
                    prevCheck[v] = u;
                    pq.offer(new double[]{distCheck[v], v});
                }
            }
        }

        System.out.printf("%-6s -> %-6s | %-10s | %-8s | %s%n",
            "From", "To", "Safety", "w' sum", "Path");
        System.out.println("-".repeat(62));
        for (int v = 0; v < V; v++) {
            double safety = (distCheck[v] == Double.MAX_VALUE) ? 0 : Math.exp(-distCheck[v]);
            System.out.printf("%-6s -> %-6s | %-10.4f | %-8.4f | %s%n",
                NODES[KTM], NODES[v], safety,
                distCheck[v] == Double.MAX_VALUE ? 0 : distCheck[v],
                buildPath(prevCheck, KTM, v));
        }

        System.out.println("\nVerification (manual calculation):");
        System.out.printf("  KTM -> JA -> PH : 0.90 x 0.95 = %.4f%n", 0.90 * 0.95);
        System.out.printf("  KTM -> JB -> BS : 0.80 x 0.90 = %.4f%n", 0.80 * 0.90);
        System.out.printf("  KTM -> JA -> BS : 0.90 x 0.70 = %.4f%n", 0.90 * 0.70);
    }
}