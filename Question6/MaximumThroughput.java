import java.util.*;


//   Question 6 – Question 3(b): Maximum Throughput via Edmonds-Karp
 
//   Edmonds-Karp (BFS-based Ford-Fulkerson) repeatedly finds the shortest
//   augmenting path in the residual graph and pushes flow equal to the
//   bottleneck capacity. Terminates when no augmenting path exists.
//   Min-cut is found by BFS on the final residual graph from the source.
 
//   Time Complexity:  O(V * E^2)
//   Space Complexity: O(V^2)
 
//   Result: Max flow KTM -> BS = 23 trucks/hour
//           Min cut = {JA->BS(5), JB->BS(12), PH->BS(6)}, capacity = 23


public class MaximumThroughput {

    static final String[] NODES = {"KTM", "JA", "JB", "PH", "BS"};
    static final int KTM=0, JA=1, JB=2, PH=3, BS=4, V=5;
    static int[][] capacity = new int[V][V];

    static void buildGraph() {
        capacity[KTM][JA] = 10; capacity[KTM][JB] = 15;
        capacity[JA][KTM] = 10; capacity[JA][PH]  =  8; capacity[JA][BS] =  5;
        capacity[JB][KTM] = 15; capacity[JB][JA]  =  4; capacity[JB][BS] = 12;
        capacity[PH][JA]  =  8; capacity[PH][BS]  =  6;
        capacity[BS][JA]  =  5; capacity[BS][JB]  = 12; capacity[BS][PH] =  6;
    }

    static int[] bfs(int[][] residual, int source, int sink) {
        int[] parent = new int[V];
        Arrays.fill(parent, -1);
        parent[source] = source;
        Queue<Integer> queue = new LinkedList<>();
        queue.add(source);
        while (!queue.isEmpty()) {
            int u = queue.poll();
            for (int v = 0; v < V; v++) {
                if (parent[v] == -1 && residual[u][v] > 0) {
                    parent[v] = u;
                    if (v == sink) return parent;
                    queue.add(v);
                }
            }
        }
        return null;
    }

    static int edmondsKarp(int source, int sink) {
        int[][] residual = new int[V][V];
        for (int u = 0; u < V; u++)
            for (int v = 0; v < V; v++)
                residual[u][v] = capacity[u][v];

        int maxFlow = 0, iter = 1;
        int[] parent;

        while ((parent = bfs(residual, source, sink)) != null) {
            // Find bottleneck
            int pathFlow = Integer.MAX_VALUE;
            for (int v = sink; v != source; v = parent[v])
                pathFlow = Math.min(pathFlow, residual[parent[v]][v]);

            // Print augmenting path
            List<Integer> path = new ArrayList<>();
            for (int v = sink; v != source; v = parent[v]) path.add(0, v);
            path.add(0, source);
            System.out.print("Iteration " + iter++ + ": ");
            for (int i = 0; i < path.size(); i++) {
                System.out.print(NODES[path.get(i)]);
                if (i < path.size() - 1) System.out.print(" -> ");
            }
            System.out.println("  | flow pushed: " + pathFlow);

            // Update residual graph
            for (int v = sink; v != source; v = parent[v]) {
                int u = parent[v];
                residual[u][v] -= pathFlow;
                residual[v][u] += pathFlow;
            }
            maxFlow += pathFlow;
        }

        // Print final edge flows
        System.out.println("\nFinal edge flows:");
        System.out.printf("%-10s %-10s %-10s %-10s%n", "From", "To", "Capacity", "Flow");
        System.out.println("-".repeat(42));
        for (int u = 0; u < V; u++)
            for (int v = 0; v < V; v++)
                if (capacity[u][v] > 0)
                    System.out.printf("%-10s %-10s %-10d %-10d%n",
                        NODES[u], NODES[v], capacity[u][v], capacity[u][v] - residual[u][v]);

        // Identify min cut via BFS on residual
        boolean[] reachable = new boolean[V];
        Queue<Integer> q = new LinkedList<>();
        q.add(source); reachable[source] = true;
        while (!q.isEmpty()) {
            int u = q.poll();
            for (int v = 0; v < V; v++)
                if (!reachable[v] && residual[u][v] > 0) { reachable[v] = true; q.add(v); }
        }

        System.out.println("\nMin-Cut edges (S -> T):");
        int cutCap = 0;
        for (int u = 0; u < V; u++)
            for (int v = 0; v < V; v++)
                if (reachable[u] && !reachable[v] && capacity[u][v] > 0) {
                    System.out.printf("  %s -> %s  capacity: %d%n", NODES[u], NODES[v], capacity[u][v]);
                    cutCap += capacity[u][v];
                }

        System.out.println("Min-Cut capacity = " + cutCap);
        System.out.println("Max-Flow = Min-Cut = " + maxFlow + "  (Max-Flow Min-Cut Theorem verified)");
        return maxFlow;
    }

    public static void main(String[] args) {
        buildGraph();
        System.out.println("Edmonds-Karp: KTM -> BS");
        System.out.println("=".repeat(50));
        int result = edmondsKarp(KTM, BS);
        System.out.println("\nMaximum throughput = " + result + " trucks/hour");
    }
}