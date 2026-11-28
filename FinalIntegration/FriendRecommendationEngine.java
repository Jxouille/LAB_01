import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Final Integration Question
 * "Social Network Friend Recommendation & Analysis Engine"
 *
 * Combines the three exercises:
 *   - Exercise 1 (representation): adjacency LIST. Each user has a growable int array of
 *     friend ids. Memory O(V + E) instead of O(V^2) for a matrix.
 *   - Exercise 2 (DFS): connected components ("friendship circles") with an ITERATIVE DFS
 *     (explicit stack, no recursion limit), isolated users.
 *   - Exercise 3 (BFS): degrees of separation with BIDIRECTIONAL BFS, friend suggestions
 *     (friends-of-friends, top-k), users within k degrees, six-degrees distance distribution.
 *
 * Users are numbered 0 .. n-1.
 *
 * Every query stores the number of elementary operations it performed (one per adjacency
 * entry read) in lastOperations, so the operation estimates of the report can be checked.
 */
public class FriendRecommendationEngine {

    private static final int INITIAL_CAPACITY = 4;

    private final int n;
    private final int[][] adj;      // adj[u][0 .. deg[u]-1] = friends of u
    private final int[] deg;        // deg[u] = number of friends of u
    private long numEdges;
    private long lastOperations;

    public FriendRecommendationEngine(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Number of users must be >= 0");
        }
        this.n = n;
        this.adj = new int[n][];
        this.deg = new int[n];
    }

    // =================================================================
    // Graph representation (Exercise 1)
    // =================================================================

    /**
     * Adds a mutual friendship. Returns false (and changes nothing) for a self-loop
     * or a friendship that already exists.
     * Time: O(min(deg(u), deg(v))) for the duplicate check, O(1) amortized to insert.
     */
    public boolean addFriendship(int u, int v) {
        validate(u);
        validate(v);
        if (u == v || areFriends(u, v)) {
            return false;
        }
        append(u, v);
        append(v, u);
        numEdges++;
        return true;
    }

    private void append(int u, int v) {
        if (adj[u] == null) {
            adj[u] = new int[INITIAL_CAPACITY];
        } else if (deg[u] == adj[u].length) {
            adj[u] = Arrays.copyOf(adj[u], 2 * adj[u].length);   // grow like an ArrayList
        }
        adj[u][deg[u]++] = v;
    }

    /** Time: O(min(deg(u), deg(v))) - scans the shorter list. */
    public boolean areFriends(int u, int v) {
        validate(u);
        validate(v);
        int a = deg[u] <= deg[v] ? u : v;
        int b = (a == u) ? v : u;
        for (int i = 0; i < deg[a]; i++) {
            if (adj[a][i] == b) {
                return true;
            }
        }
        return false;
    }

    public int getDegree(int u) {
        validate(u);
        return deg[u];
    }

    public int getNumUsers() {
        return n;
    }

    public long getNumEdges() {
        return numEdges;
    }

    /** Number of adjacency entries read by the last query. */
    public long getLastOperations() {
        return lastOperations;
    }

    private void validate(int u) {
        if (u < 0 || u >= n) {
            throw new IllegalArgumentException("Unknown user: " + u);
        }
    }

    // =================================================================
    // Feature 1 - Friend suggestion (BFS limited to 2 levels)
    // =================================================================

    /** A recommended user with its number of mutual friends. */
    public static final class Recommendation {
        public final int user;
        public final int mutualFriends;

        Recommendation(int user, int mutualFriends) {
            this.user = user;
            this.mutualFriends = mutualFriends;
        }

        @Override
        public String toString() {
            return user + " (" + mutualFriends + " mutual)";
        }
    }

    /**
     * Friends-of-friends who are not already friends, ranked by number of mutual friends
     * (ties: smaller id first). Only levels 1 and 2 are explored and hash maps are used
     * instead of arrays of size n, so the cost does not depend on the size of the network.
     *
     * Time: O(d * d_avg + C log k)   (d = degree of s, C = number of candidates)
     *       = O(d^2) when friends have a similar degree.
     * Space: O(d + C)
     */
    public List<Recommendation> recommendFriends(int s, int k) {
        validate(s);
        lastOperations = 0;
        if (k <= 0) {
            return new ArrayList<>();
        }

        Set<Integer> friends = new HashSet<>();
        for (int i = 0; i < deg[s]; i++) {                 // level 1
            friends.add(adj[s][i]);
            lastOperations++;
        }

        Map<Integer, Integer> mutual = new HashMap<>();
        for (int i = 0; i < deg[s]; i++) {                 // level 1
            int w = adj[s][i];
            for (int j = 0; j < deg[w]; j++) {             // level 2
                int x = adj[w][j];
                lastOperations++;
                if (x != s && !friends.contains(x)) {
                    mutual.merge(x, 1, Integer::sum);
                }
            }
        }

        // Min-heap of size k: the root is the WORST of the current top-k
        PriorityQueue<Recommendation> heap = new PriorityQueue<>((a, b) ->
                a.mutualFriends != b.mutualFriends
                        ? Integer.compare(a.mutualFriends, b.mutualFriends)
                        : Integer.compare(b.user, a.user));
        for (Map.Entry<Integer, Integer> e : mutual.entrySet()) {
            heap.offer(new Recommendation(e.getKey(), e.getValue()));
            if (heap.size() > k) {
                heap.poll();                               // drop the worst
            }
        }

        List<Recommendation> result = new ArrayList<>(heap);
        result.sort((a, b) -> a.mutualFriends != b.mutualFriends
                ? Integer.compare(b.mutualFriends, a.mutualFriends)
                : Integer.compare(a.user, b.user));
        return result;
    }

    /**
     * All users within k degrees of s (s excluded) - depth-limited BFS.
     * Time: O(number of users and friendships within distance k), at most O(V + E).
     */
    public Set<Integer> friendsWithinKHops(int s, int k) {
        validate(s);
        lastOperations = 0;
        Map<Integer, Integer> dist = new HashMap<>();
        List<Integer> frontier = new ArrayList<>();
        dist.put(s, 0);
        frontier.add(s);

        for (int level = 0; level < k && !frontier.isEmpty(); level++) {
            List<Integer> next = new ArrayList<>();
            for (int u : frontier) {
                for (int j = 0; j < deg[u]; j++) {
                    int w = adj[u][j];
                    lastOperations++;
                    if (!dist.containsKey(w)) {
                        dist.put(w, level + 1);
                        next.add(w);
                    }
                }
            }
            frontier = next;
        }
        dist.remove(s);
        return new HashSet<>(dist.keySet());
    }

    // =================================================================
    // Feature 2 - Degrees of separation (bidirectional BFS)
    // =================================================================

    /**
     * Shortest friendship chain from s to t, or an empty list if there is none.
     *
     * Two BFS run at the same time, one from s and one from t. At each step the SMALLER
     * frontier is expanded by one full level. The search stops as soon as a user is reached
     * by both sides: this first meeting point is on a shortest path (if the two balls of
     * radius a-1 and b did not touch, no path of length <= a-1+b exists, so the distance
     * is >= a+b, and the meeting found gives a path of exactly a+b).
     *
     * Time: O(b^(d/2)) instead of O(b^d) for a normal BFS (b = average degree, d = distance),
     *       at most O(V + E).
     * Space: O(number of users visited)
     */
    public List<Integer> shortestPath(int s, int t) {
        validate(s);
        validate(t);
        lastOperations = 0;
        if (s == t) {
            return new ArrayList<>(List.of(s));
        }

        Map<Integer, Integer> parentF = new HashMap<>();  // forward side (from s)
        Map<Integer, Integer> parentB = new HashMap<>();  // backward side (from t)
        parentF.put(s, -1);
        parentB.put(t, -1);
        List<Integer> frontF = new ArrayList<>(List.of(s));
        List<Integer> frontB = new ArrayList<>(List.of(t));

        while (!frontF.isEmpty() && !frontB.isEmpty()) {
            boolean forward = frontF.size() <= frontB.size();
            List<Integer> front = forward ? frontF : frontB;
            Map<Integer, Integer> mine = forward ? parentF : parentB;
            Map<Integer, Integer> other = forward ? parentB : parentF;

            List<Integer> next = new ArrayList<>();
            for (int u : front) {
                for (int j = 0; j < deg[u]; j++) {
                    int w = adj[u][j];
                    lastOperations++;
                    if (!mine.containsKey(w)) {
                        mine.put(w, u);
                        if (other.containsKey(w)) {           // the two searches meet
                            return buildPath(w, parentF, parentB);
                        }
                        next.add(w);
                    }
                }
            }
            if (forward) {
                frontF = next;
            } else {
                frontB = next;
            }
        }
        return new ArrayList<>();                             // different components
    }

    /** s ... meet (following parentF backwards) then meet ... t (following parentB). */
    private List<Integer> buildPath(int meet, Map<Integer, Integer> parentF,
                                    Map<Integer, Integer> parentB) {
        List<Integer> path = new ArrayList<>();
        for (int v = meet; v != -1; v = parentF.get(v)) {
            path.add(v);
        }
        Collections.reverse(path);                            // s ... meet
        for (int v = parentB.get(meet); v != -1; v = parentB.get(v)) {
            path.add(v);                                      // ... t
        }
        return path;
    }

    /** Number of friendships on the shortest chain, -1 if there is no chain. */
    public int degreesOfSeparation(int s, int t) {
        List<Integer> path = shortestPath(s, t);
        return path.isEmpty() ? -1 : path.size() - 1;
    }

    // =================================================================
    // Feature 3 - Isolated users
    // =================================================================

    /** Users with no friends. No traversal needed. Time: O(V). */
    public List<Integer> findIsolatedUsers() {
        lastOperations = 0;
        List<Integer> isolated = new ArrayList<>();
        for (int u = 0; u < n; u++) {
            lastOperations++;
            if (deg[u] == 0) {
                isolated.add(u);
            }
        }
        return isolated;
    }

    // =================================================================
    // Feature 4 - Friendship circles (iterative DFS)
    // =================================================================

    /**
     * All connected components. Iterative DFS with an explicit stack: a chain of
     * 1,000,000 users cannot overflow the call stack. A user is marked when it is
     * pushed, so the stack never holds more than n users.
     * Time: O(V + E) - about |V| + 2|E| operations.   Space: O(V)
     */
    public List<int[]> findConnectedComponents() {
        lastOperations = 0;
        boolean[] visited = new boolean[n];
        int[] stack = new int[n];
        List<int[]> components = new ArrayList<>();

        for (int start = 0; start < n; start++) {
            lastOperations++;
            if (!visited[start]) {
                components.add(dfsComponent(start, visited, stack));
            }
        }
        return components;
    }

    /** The friendship circle of one user. Time: O(size of its component + its friendships). */
    public int[] getComponentOf(int u) {
        validate(u);
        lastOperations = 0;
        return dfsComponent(u, new boolean[n], new int[n]);
    }

    private int[] dfsComponent(int start, boolean[] visited, int[] stack) {
        int[] members = new int[INITIAL_CAPACITY];
        int size = 0;
        int top = 0;
        stack[top++] = start;
        visited[start] = true;

        while (top > 0) {
            int u = stack[--top];                             // pop
            if (size == members.length) {
                members = Arrays.copyOf(members, 2 * size);
            }
            members[size++] = u;
            for (int j = 0; j < deg[u]; j++) {
                int w = adj[u][j];
                lastOperations++;
                if (!visited[w]) {
                    visited[w] = true;
                    stack[top++] = w;                         // push
                }
            }
        }
        return Arrays.copyOf(members, size);
    }

    public List<Integer> getComponentSizes() {
        List<Integer> sizes = new ArrayList<>();
        for (int[] c : findConnectedComponents()) {
            sizes.add(c.length);
        }
        return sizes;
    }

    public int[] findLargestComponent() {
        int[] largest = new int[0];
        for (int[] c : findConnectedComponents()) {
            if (c.length > largest.length) {
                largest = c;
            }
        }
        return largest;
    }

    // =================================================================
    // Feature 5 - Six degrees verification (full BFS distance distribution)
    // =================================================================

    /** count[d] = number of users at distance d from the start user (start excluded). */
    public static final class DistanceDistribution {
        public final int[] count;
        public final int unreachable;

        DistanceDistribution(int[] count, int unreachable) {
            this.count = count;
            this.unreachable = unreachable;
        }

        public int maxDistance() {
            return count.length - 1;
        }

        /** Users reachable within d degrees. */
        public long reachableWithin(int d) {
            long total = 0;
            for (int i = 1; i <= Math.min(d, maxDistance()); i++) {
                total += count[i];
            }
            return total;
        }

        /** Fraction of the OTHER users that are within d degrees. */
        public double fractionWithin(int d) {
            long others = unreachable;
            for (int c : count) {
                others += c;
            }
            return others == 0 ? 1.0 : (double) reachableWithin(d) / others;
        }
    }

    /** Full BFS from s. Time: O(V + E).   Space: O(V) */
    public DistanceDistribution distanceDistribution(int s) {
        validate(s);
        lastOperations = 0;
        int[] dist = new int[n];
        Arrays.fill(dist, -1);
        int[] queue = new int[n];
        int head = 0;
        int tail = 0;
        dist[s] = 0;
        queue[tail++] = s;
        int maxDist = 0;

        while (head < tail) {
            int u = queue[head++];
            for (int j = 0; j < deg[u]; j++) {
                int w = adj[u][j];
                lastOperations++;
                if (dist[w] == -1) {
                    dist[w] = dist[u] + 1;
                    maxDist = Math.max(maxDist, dist[w]);
                    queue[tail++] = w;
                }
            }
        }

        int[] count = new int[maxDist + 1];
        int unreachable = 0;
        for (int v = 0; v < n; v++) {
            if (v == s) {
                continue;
            }
            if (dist[v] == -1) {
                unreachable++;
            } else {
                count[dist[v]]++;
            }
        }
        return new DistanceDistribution(count, unreachable);
    }

    /** True if every user of s's circle is within 6 degrees of s. */
    public boolean sixDegreesHolds(int s) {
        return distanceDistribution(s).maxDistance() <= 6;
    }

    // =================================================================
    // Memory estimates used in the report (question 1)
    // =================================================================

    /** Adjacency matrix with 1 bit per cell: V^2 / 8 bytes. */
    public static double matrixBytes(long users) {
        return (double) users * users / 8.0;
    }

    /** Adjacency linked list: V head pointers (8 B) + 2|E| nodes (val + next = 16 B). */
    public static double linkedListBytes(long users, double avgDegree) {
        return users * 8.0 + users * avgDegree * 16.0;
    }
}
