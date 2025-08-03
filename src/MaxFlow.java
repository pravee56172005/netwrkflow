import java.util.*;

public class MaxFlow {
    private int V;
    private int[][] capacity;

    public MaxFlow(int vertices) {
        this.V = vertices;
        this.capacity = new int[V][V];
    }

    public void addEdge(int from, int to, int cap) {
        capacity[from][to] = cap;
    }

    private boolean bfs(int[][] residual, int s, int t, int[] parent) {
        boolean[] visited = new boolean[V];
        Queue<Integer> queue = new LinkedList<>();
        queue.add(s);
        visited[s] = true;
        parent[s] = -1;

        while (!queue.isEmpty()) {
            int u = queue.poll();
            for (int v = 0; v < V; v++) {
                if (!visited[v] && residual[u][v] > 0) {
                    queue.add(v);
                    parent[v] = u;
                    visited[v] = true;
                }
            }
        }
        return visited[t]; // Returns true if there's an augmenting path to sink
    }

    public int fordFulkerson(int s, int t) {
        int[][] residual = new int[V][V];
        for (int u = 0; u < V; u++)
            System.arraycopy(capacity[u], 0, residual[u], 0, V);

        int[] parent = new int[V];
        int maxFlow = 0;
        int flowPushesLogged = 0; // Counter for logged pushes

        while (bfs(residual, s, t, parent)) {
            int pathFlow = Integer.MAX_VALUE;
            for (int v = t; v != s; v = parent[v]) {
                pathFlow = Math.min(pathFlow, residual[parent[v]][v]);
            }

            if (flowPushesLogged < 20) {
                System.out.print("Push #" + (flowPushesLogged + 1) + ": Flow " + pathFlow + " along path ");
                List<Integer> path = new ArrayList<>();
                for (int v = t; v != s; v = parent[v]) {
                    path.add(v);
                }
                path.add(s);
                Collections.reverse(path);
                for (int i = 0; i < path.size(); i++) {
                    System.out.print(path.get(i));
                    if (i != path.size() - 1) {
                        System.out.print(" -> ");
                    }
                }
                System.out.println();
                flowPushesLogged++;
            }

            for (int v = t; v != s; v = parent[v]) {
                residual[parent[v]][v] -= pathFlow;
                residual[v][parent[v]] += pathFlow;
            }
            maxFlow += pathFlow;
        }
        return maxFlow;
    }

    public static MaxFlow parseNetworkFromFile(String filename) {
        try (Scanner scanner = new Scanner(new java.io.File(filename))) {
            int nodes = scanner.nextInt();
            MaxFlow network = new MaxFlow(nodes);
            while (scanner.hasNextInt()) {
                int from = scanner.nextInt();
                int to = scanner.nextInt();
                int cap = scanner.nextInt();
                network.addEdge(from, to, cap);

            }
            return network;
        } catch (Exception e) {
            System.err.println("Error reading file: " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {
        Scanner userInput = new Scanner(System.in);
        System.out.print("Enter benchmark filename (without .txt): ");
        String benchmarkName = userInput.nextLine();
        String filename = "benchmarks/" + benchmarkName + ".txt";

        MaxFlow network = parseNetworkFromFile(filename);
        if (network != null) {
            int source = 0;
            int sink = network.V - 1;
            System.out.println("Maximum Flow: " + network.fordFulkerson(source, sink));
        } else {
            System.err.println("File not found. Please check the filename and try again.");
        }
    }
}
