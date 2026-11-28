import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

/**
 * Exercise 3: Graph Traversals - BFS for Shortest Path Analysis
 *
 * Undirected social network stored as adjacency linked lists
 * (course structure: Vertex record {val, next}, Lgraph array of heads).
 * Users are numbered 0 .. n-1. Each list is kept in ascending order.
 */
public class SocialGraphBFS {

    // ---------------------------------------------------------------
    // Data structures
    // ---------------------------------------------------------------
    // Vertex : Record { val: Element, next: Pvertex }
    private static class Vertex {
        int val;
        Vertex next;

        Vertex(int val, Vertex next) {
            this.val = val;
            this.next = next;
        }
    }

    private final int n;            // number of users
    private final Vertex[] lgraph;  // Lgraph : array[0..n-1] of Pvertex

    // Working tables used by the algorithms
    private final boolean[] visited;
    private final int[] dist;       // -1 = not reached yet
    private final int[] parent;     // -1 = no parent (null)

    public SocialGraphBFS(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Number of users must be >= 0");
        }
        this.n = n;
        this.lgraph = new Vertex[n];
        this.visited = new boolean[n];
        this.dist = new int[n];
        this.parent = new int[n];
    }

    // ---------------------------------------------------------------
    // Graph construction
    // ---------------------------------------------------------------
    /** Friendship is mutual: insert v in u's list and u in v's list. */
    public void addFriendship(int u, int v) {
        validate(u);
        validate(v);
        if (u == v) {
            return;                 // no self-loops
        }
        lgraph[u] = insertSorted(lgraph[u], v);
        lgraph[v] = insertSorted(lgraph[v], u);
    }

    /** Throws an exception if u is not a valid user id (0 .. n-1). */
    private void validate(int u) {
        if (u < 0 || u >= n) {
            throw new IllegalArgumentException("Unknown user: " + u);
        }
    }

    public int getNumUsers() {
        return n;
    }

    /** Insert val in ascending order, ignoring duplicates. Returns the new head. */
    private Vertex insertSorted(Vertex head, int val) {
        if (head == null || val < head.val) {
            return new Vertex(val, head);
        }
        Vertex p = head;
        while (p.next != null && p.next.val < val) {
            p = p.next;
        }
        if (p.val != val && (p.next == null || p.next.val != val)) {
            p.next = new Vertex(val, p.next);
        }
        return head;
    }

    // ---------------------------------------------------------------
    // Part A - Basic BFS using a queue
    // ---------------------------------------------------------------
    public List<Integer> bfs(int s) {
        validate(s);
        Queue<Integer> q = new ArrayDeque<>();
        List<Integer> l = new ArrayList<>();    // users in BFS order
        for (int i = 0; i < n; i++) {
            visited[i] = false;
        }

        visited[s] = true;
        q.add(s);
        while (!q.isEmpty()) {
            int v = q.poll();
            l.add(v);                           // process(v)
            Vertex p = lgraph[v];               // head of v's neighbour list
            while (p != null) {
                int w = p.val;                  // get the neighbour vertex
                if (!visited[w]) {
                    q.add(w);
                    visited[w] = true;
                }
                p = p.next;                     // get the next neighbour
            }
        }
        return l;
    }
    // Time: O(V + E)   Space: O(V)

    // ---------------------------------------------------------------
    // Part B - BFS with distance tracking
    // ---------------------------------------------------------------
    /** dist[v] replaces visited[v]: dist[v] = -1 means "not visited". */
    public int[] bfsDistances(int s) {
        validate(s);
        Queue<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            dist[i] = -1;
        }

        dist[s] = 0;
        q.add(s);
        while (!q.isEmpty()) {
            int v = q.poll();
            for (Vertex p = lgraph[v]; p != null; p = p.next) {
                int w = p.val;
                if (dist[w] == -1) {
                    dist[w] = dist[v] + 1;      // one level further than v
                    q.add(w);
                }
            }
        }
        return dist.clone();                    // copy, so later calls don't overwrite it
    }
    // Time: O(V + E)   Space: O(V)

    // ---------------------------------------------------------------
    // Part C - Shortest path between two users
    // ---------------------------------------------------------------
    /** parent[w] = the vertex from which w was discovered. */
    public List<Integer> shortestPath(int s, int t) {
        validate(s);
        validate(t);
        Queue<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            visited[i] = false;
            parent[i] = -1;
        }

        visited[s] = true;
        q.add(s);
        while (!q.isEmpty()) {
            int v = q.poll();
            if (v == t) {                       // target reached: stop
                return buildPath(t);
            }
            for (Vertex p = lgraph[v]; p != null; p = p.next) {
                int w = p.val;
                if (!visited[w]) {
                    visited[w] = true;
                    parent[w] = v;
                    q.add(w);
                }
            }
        }
        return new ArrayList<>();               // no path between s and t
    }

    private List<Integer> buildPath(int t) {
        List<Integer> path = new ArrayList<>();
        int v = t;
        while (v != -1) {                       // follow parents back to s
            path.add(0, v);                     // insert at head
            v = parent[v];
        }
        return path;
    }
    // Time: O(V + E)   Space: O(V)

    // ---------------------------------------------------------------
    // Part D - Degrees of separation
    // ---------------------------------------------------------------
    public int degreesOfSeparation(int s, int t) {
        validate(s);
        validate(t);
        int[] d = bfsDistances(s);
        return d[t];                            // -1 if there is no path
    }
    // Time: O(V + E)   Space: O(V)

    // ---------------------------------------------------------------
    // Part E - All users within k hops
    // ---------------------------------------------------------------
    public Set<Integer> friendsWithinKHops(int s, int k) {
        validate(s);
        Queue<Integer> q = new ArrayDeque<>();
        Set<Integer> r = new HashSet<>();       // result
        for (int i = 0; i < n; i++) {
            dist[i] = -1;
        }

        dist[s] = 0;
        q.add(s);
        while (!q.isEmpty()) {
            int v = q.poll();
            if (dist[v] < k) {                  // do not go beyond level k
                for (Vertex p = lgraph[v]; p != null; p = p.next) {
                    int w = p.val;
                    if (dist[w] == -1) {
                        dist[w] = dist[v] + 1;
                        r.add(w);
                        q.add(w);
                    }
                }
            }
        }
        return r;                               // s itself is not included
    }
    // Time: O(V + E) worst case (less when k is small)   Space: O(V)

    // ===============================================================
    // Traversal-based analytics
    // ===============================================================

    // ---------------------------------------------------------------
    // Average degrees of separation (all pairs of connected users)
    // ---------------------------------------------------------------
    public double averageDegreesOfSeparation() {
        long total = 0;
        long pairs = 0;
        for (int s = 0; s < n; s++) {           // one BFS per user
            int[] d = bfsDistances(s);
            for (int v = 0; v < n; v++) {
                if (v != s && d[v] != -1) {     // only connected pairs
                    total += d[v];
                    pairs++;
                }
            }
        }
        if (pairs == 0) {
            return 0;
        }
        return (double) total / pairs;
    }
    // Time: O(V * (V + E))   Space: O(V)

    // ---------------------------------------------------------------
    // Distance distribution from a user
    // ---------------------------------------------------------------
    /** Result of distanceDistribution: count[d] = users at distance d. */
    public static class DistanceDistribution {
        public final int[] count;
        public final int unreachable;

        DistanceDistribution(int[] count, int unreachable) {
            this.count = count;
            this.unreachable = unreachable;
        }
    }

    public DistanceDistribution distanceDistribution(int s) {
        validate(s);
        int[] count = new int[n];               // count[0..n-1], all 0
        int unreachable = 0;

        int[] d = bfsDistances(s);
        for (int v = 0; v < n; v++) {
            if (v != s) {
                if (d[v] == -1) {
                    unreachable++;
                } else {
                    count[d[v]]++;
                }
            }
        }
        return new DistanceDistribution(count, unreachable);
    }
    // Time: O(V + E)   Space: O(V)

    // ---------------------------------------------------------------
    // Friend recommendations (friends-of-friends not already friends)
    // ---------------------------------------------------------------
    /** mutual[x] = number of mutual friends between s and x. */
    public List<Integer> recommendFriends(int s, int maxRec) {
        validate(s);
        int[] mutual = new int[n];              // all 0
        boolean[] isFriend = new boolean[n];    // all false
        for (Vertex p = lgraph[s]; p != null; p = p.next) {   // level 1 = friends
            isFriend[p.val] = true;
        }

        for (Vertex p = lgraph[s]; p != null; p = p.next) {          // level 1
            for (Vertex r = lgraph[p.val]; r != null; r = r.next) {  // level 2
                int x = r.val;
                if (x != s && !isFriend[x]) {
                    mutual[x]++;
                }
            }
        }

        List<Integer> c = new ArrayList<>();    // candidates
        for (int v = 0; v < n; v++) {
            if (mutual[v] > 0) {
                c.add(v);
            }
        }
        // Sort by mutual friends, descending (ties: smaller id first)
        c.sort((a, b) -> mutual[b] != mutual[a] ? mutual[b] - mutual[a] : a - b);
        int limit = Math.max(0, Math.min(maxRec, c.size()));   // maxRec <= 0 -> empty list
        return new ArrayList<>(c.subList(0, limit));
    }
    // Time: O(V + sum of deg(w) for w friend of s + C log C)   Space: O(V)
}
