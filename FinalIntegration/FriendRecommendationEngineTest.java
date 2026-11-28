import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Final Integration - Test set for FriendRecommendationEngine (normal cases + edge cases).
 *
 *     javac FriendRecommendationEngine.java FriendRecommendationEngineTest.java
 *     java FriendRecommendationEngineTest
 */
public class FriendRecommendationEngineTest {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(boolean condition, String name) {
        if (condition) {
            passed++;
            System.out.println("  [PASS] " + name);
        } else {
            failed++;
            System.out.println("  [FAIL] " + name);
        }
    }

    private static void checkThrows(Runnable code, String name) {
        try {
            code.run();
            check(false, name + " (no exception thrown)");
        } catch (IllegalArgumentException e) {
            check(true, name);
        }
    }

    /**
     *   0 --- 1 --- 3 --- 5 --- 6
     *   |     |     |
     *   2 --- 4 ----+          7 --- 8        9 (isolated)
     */
    private static FriendRecommendationEngine sample() {
        FriendRecommendationEngine e = new FriendRecommendationEngine(10);
        int[][] edges = {{0, 1}, {0, 2}, {1, 3}, {1, 4}, {2, 4}, {3, 4}, {3, 5}, {5, 6}, {7, 8}};
        for (int[] ed : edges) {
            e.addFriendship(ed[0], ed[1]);
        }
        return e;
    }

    /** Checks that a list is a real path: consecutive users are friends. */
    private static boolean isValidPath(FriendRecommendationEngine e, List<Integer> p, int s, int t) {
        if (p.isEmpty() || p.get(0) != s || p.get(p.size() - 1) != t) {
            return false;
        }
        for (int i = 0; i + 1 < p.size(); i++) {
            if (!e.areFriends(p.get(i), p.get(i + 1))) {
                return false;
            }
        }
        return true;
    }

    // ---------------------------------------------------------------
    static void testRepresentation() {
        System.out.println("Representation (adjacency list)");
        FriendRecommendationEngine e = sample();
        check(e.getNumUsers() == 10, "Number of users");
        check(e.getNumEdges() == 9, "Number of friendships");
        check(e.areFriends(0, 1) && e.areFriends(1, 0), "Friendship is mutual");
        check(!e.areFriends(0, 6), "Non-friends");
        check(e.getDegree(3) == 3, "Degree");
        check(!e.addFriendship(0, 1) && e.getNumEdges() == 9, "Edge: duplicate friendship rejected");
        check(!e.addFriendship(4, 4) && e.getDegree(4) == 3, "Edge: self-loop rejected");
        checkThrows(() -> e.addFriendship(0, 10), "Edge: unknown user rejected");
        checkThrows(() -> e.getDegree(-1), "Edge: negative id rejected");
        checkThrows(() -> new FriendRecommendationEngine(-5), "Edge: negative size rejected");

        // Growth of the internal arrays beyond the initial capacity
        FriendRecommendationEngine star = new FriendRecommendationEngine(101);
        for (int i = 1; i <= 100; i++) {
            star.addFriendship(0, i);
        }
        check(star.getDegree(0) == 100 && star.areFriends(0, 100), "Edge: hub with 100 friends (array growth)");
    }

    // ---------------------------------------------------------------
    static void testRecommendations() {
        System.out.println("Feature 1 - Friend suggestion");
        FriendRecommendationEngine e = sample();
        List<FriendRecommendationEngine.Recommendation> r = e.recommendFriends(4, 10);
        check(r.size() == 2 && r.get(0).user == 0 && r.get(0).mutualFriends == 2
              && r.get(1).user == 5 && r.get(1).mutualFriends == 1, "Ranked by mutual friends");
        check(e.recommendFriends(4, 1).size() == 1 && e.recommendFriends(4, 1).get(0).user == 0,
              "Top-k keeps the best");
        check(e.recommendFriends(4, 0).isEmpty(), "Edge: k = 0 -> empty");
        check(e.recommendFriends(9, 5).isEmpty(), "Edge: isolated user -> empty");
        for (FriendRecommendationEngine.Recommendation rec : e.recommendFriends(0, 10)) {
            check(rec.user != 0 && !e.areFriends(0, rec.user), "Never self / existing friend: " + rec.user);
        }

        // Operation count = d + sum of friends' degrees (here friends of 4: 1,2,3 -> 3 + 3+2+3)
        e.recommendFriends(4, 10);
        check(e.getLastOperations() == 3 + 3 + 2 + 3, "Operations = d + sum deg(friends)");

        // Ties -> smaller id first
        FriendRecommendationEngine tie = new FriendRecommendationEngine(5);
        tie.addFriendship(0, 1);
        tie.addFriendship(1, 4);
        tie.addFriendship(1, 2);
        tie.addFriendship(1, 3);
        List<FriendRecommendationEngine.Recommendation> t = tie.recommendFriends(0, 2);
        check(t.size() == 2 && t.get(0).user == 2 && t.get(1).user == 3, "Edge: ties broken by smaller id");

        System.out.println("Feature 1b - Users within k degrees");
        check(e.friendsWithinKHops(0, 2).equals(Set.of(1, 2, 3, 4)), "k = 2");
        check(e.friendsWithinKHops(0, 0).isEmpty(), "Edge: k = 0");
        check(e.friendsWithinKHops(0, 50).equals(Set.of(1, 2, 3, 4, 5, 6)), "Edge: k > diameter");
        check(e.friendsWithinKHops(9, 3).isEmpty(), "Edge: isolated user");
    }

    // ---------------------------------------------------------------
    static void testSeparation() {
        System.out.println("Feature 2 - Degrees of separation (bidirectional BFS)");
        FriendRecommendationEngine e = sample();
        List<Integer> p = e.shortestPath(0, 6);
        check(p.size() == 5 && isValidPath(e, p, 0, 6), "Path 0 -> 6 has 4 friendships and is valid");
        check(e.degreesOfSeparation(0, 6) == 4, "Degrees 0 -> 6 = 4");
        check(e.degreesOfSeparation(6, 0) == 4, "Symmetric");
        check(e.degreesOfSeparation(0, 1) == 1, "Direct friends = 1");
        check(e.shortestPath(3, 3).equals(List.of(3)), "Edge: s == t -> [s]");
        check(e.degreesOfSeparation(3, 3) == 0, "Edge: s == t -> 0");
        check(e.shortestPath(0, 8).isEmpty(), "Edge: other component -> empty path");
        check(e.degreesOfSeparation(0, 9) == -1, "Edge: isolated target -> -1");
        check(e.degreesOfSeparation(9, 0) == -1, "Edge: isolated start -> -1");

        // Odd and even lengths on a chain
        FriendRecommendationEngine chain = new FriendRecommendationEngine(8);
        for (int i = 0; i < 7; i++) {
            chain.addFriendship(i, i + 1);
        }
        check(chain.degreesOfSeparation(0, 7) == 7, "Edge: chain, odd distance");
        check(chain.degreesOfSeparation(1, 7) == 6, "Edge: chain, even distance");
        check(chain.shortestPath(0, 7).equals(List.of(0, 1, 2, 3, 4, 5, 6, 7)), "Edge: chain, full path");
    }

    /** Bidirectional BFS must give the same distances as a plain BFS on random graphs. */
    static void testAgainstPlainBfs() {
        System.out.println("Feature 2 - Cross-check with plain BFS on random graphs");
        Random rnd = new Random(42);
        int mismatches = 0;
        int invalidPaths = 0;
        int queries = 0;
        for (int g = 0; g < 30; g++) {
            int n = 20 + rnd.nextInt(80);
            int m = rnd.nextInt(3 * n);
            FriendRecommendationEngine e = new FriendRecommendationEngine(n);
            List<List<Integer>> ref = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                ref.add(new ArrayList<>());
            }
            for (int i = 0; i < m; i++) {
                int u = rnd.nextInt(n);
                int v = rnd.nextInt(n);
                if (e.addFriendship(u, v)) {
                    ref.get(u).add(v);
                    ref.get(v).add(u);
                }
            }
            for (int q = 0; q < 20; q++) {
                int s = rnd.nextInt(n);
                int t = rnd.nextInt(n);
                int expected = plainBfs(ref, s)[t];
                List<Integer> path = e.shortestPath(s, t);
                int got = path.isEmpty() ? -1 : path.size() - 1;
                queries++;
                if (got != expected) {
                    mismatches++;
                }
                if (expected != -1 && !isValidPath(e, path, s, t)) {
                    invalidPaths++;
                }
            }
        }
        check(mismatches == 0, queries + " random queries: same distance as plain BFS");
        check(invalidPaths == 0, queries + " random queries: every returned path is valid");
    }

    private static int[] plainBfs(List<List<Integer>> adj, int s) {
        int[] d = new int[adj.size()];
        Arrays.fill(d, -1);
        ArrayDeque<Integer> q = new ArrayDeque<>();
        d[s] = 0;
        q.add(s);
        while (!q.isEmpty()) {
            int u = q.poll();
            for (int w : adj.get(u)) {
                if (d[w] == -1) {
                    d[w] = d[u] + 1;
                    q.add(w);
                }
            }
        }
        return d;
    }

    // ---------------------------------------------------------------
    static void testIsolatedAndComponents() {
        System.out.println("Feature 3 - Isolated users");
        FriendRecommendationEngine e = sample();
        check(e.findIsolatedUsers().equals(List.of(9)), "Isolated user 9");
        check(new FriendRecommendationEngine(3).findIsolatedUsers().equals(List.of(0, 1, 2)),
              "Edge: no friendships -> everyone isolated");
        check(new FriendRecommendationEngine(0).findIsolatedUsers().isEmpty(), "Edge: empty network");

        System.out.println("Feature 4 - Friendship circles (iterative DFS)");
        List<int[]> comps = e.findConnectedComponents();
        check(comps.size() == 3, "3 components");
        check(e.getComponentSizes().equals(List.of(7, 2, 1)), "Sizes 7, 2, 1");
        check(e.findLargestComponent().length == 7, "Largest component has 7 users");
        int[] c = e.getComponentOf(5);
        Arrays.sort(c);
        check(Arrays.equals(c, new int[]{0, 1, 2, 3, 4, 5, 6}), "Component of user 5");
        check(Arrays.equals(e.getComponentOf(9), new int[]{9}), "Edge: isolated user is its own circle");
        e.findConnectedComponents();
        check(e.getLastOperations() == 10 + 2 * 9, "Operations = |V| + 2|E|");
        check(new FriendRecommendationEngine(0).findConnectedComponents().isEmpty(), "Edge: empty network");

        // Long chain of 200,000 users: a recursive DFS would overflow the call stack
        int big = 200_000;
        FriendRecommendationEngine chain = new FriendRecommendationEngine(big);
        for (int i = 0; i + 1 < big; i++) {
            chain.addFriendship(i, i + 1);
        }
        check(chain.findConnectedComponents().size() == 1, "Edge: 200,000-user chain, no stack overflow");
    }

    // ---------------------------------------------------------------
    static void testSixDegrees() {
        System.out.println("Feature 5 - Six degrees verification");
        FriendRecommendationEngine e = sample();
        FriendRecommendationEngine.DistanceDistribution d = e.distanceDistribution(0);
        check(Arrays.equals(d.count, new int[]{0, 2, 2, 1, 1}), "Counts per distance from 0");
        check(d.unreachable == 3, "Unreachable users (7, 8, 9)");
        check(d.maxDistance() == 4, "Max distance 4");
        check(d.reachableWithin(2) == 4, "4 users within 2 degrees");
        check(Math.abs(d.fractionWithin(6) - 6.0 / 9.0) < 1e-9, "Fraction within 6 degrees = 6/9");
        check(e.sixDegreesHolds(0), "Six degrees holds in the sample");

        FriendRecommendationEngine chain = new FriendRecommendationEngine(9);
        for (int i = 0; i < 8; i++) {
            chain.addFriendship(i, i + 1);
        }
        check(!chain.sixDegreesHolds(0), "Edge: chain of 9 users -> fails (distance 8)");
        check(chain.sixDegreesHolds(4), "Edge: from the middle of the chain -> holds (distance 4)");

        FriendRecommendationEngine.DistanceDistribution lone = new FriendRecommendationEngine(1).distanceDistribution(0);
        check(lone.maxDistance() == 0 && lone.unreachable == 0, "Edge: single user");
    }

    // ---------------------------------------------------------------
    static void testMemoryEstimates() {
        System.out.println("Question 1 - Memory estimates (1M users, average degree 150)");
        double matrix = FriendRecommendationEngine.matrixBytes(1_000_000);
        double list = FriendRecommendationEngine.linkedListBytes(1_000_000, 150);
        check(Math.abs(matrix - 1.25e11) < 1, "Matrix = 1.25 x 10^11 bytes (125 GB)");
        check(Math.abs(list - 2.408e9) < 1, "Linked list = 2.408 x 10^9 bytes (~2.41 GB)");
    }

    public static void main(String[] args) {
        testRepresentation();
        testRecommendations();
        testSeparation();
        testAgainstPlainBfs();
        testIsolatedAndComponents();
        testSixDegrees();
        testMemoryEstimates();

        System.out.println();
        System.out.println("Result: " + passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
